package cl.mpaz.mpaz_ticket_service;

import java.time.*;
import java.util.List;
import jakarta.validation.constraints.*;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class ReservasService {
    private final EspacioCompartidoRepository espacios;
    private final ReservaEspacioRepository reservas;
    private final Clock reloj = Clock.system(ZoneId.of("America/Santiago"));

    ReservasService(EspacioCompartidoRepository espacios, ReservaEspacioRepository reservas) {
        this.espacios = espacios;
        this.reservas = reservas;
    }

    @Bean
    ApplicationRunner catalogoReservas() {
        return args -> {
            for (EspacioCompartido espacio : List.of(
                    new EspacioCompartido(1, "Laboratorio de computación", 30),
                    new EspacioCompartido(2, "Laboratorio de ciencias", 24),
                    new EspacioCompartido(3, "Biblioteca", 32),
                    new EspacioCompartido(4, "Sala sensorial", 10),
                    new EspacioCompartido(5, "Centro de Innovación CIEMP", 25),
                    new EspacioCompartido(6, "Sala de reuniones", 15),
                    new EspacioCompartido(7, "Huerto escolar", 20))) {
                if (!espacios.existsById(espacio.id)) {
                    espacios.save(espacio);
                }
            }
        };
    }

    List<Espacio> espacios() {
        return espacios.findAllByOrderById().stream()
                .map(e -> new Espacio(e.id, e.nombre, e.capacidad)).toList();
    }

    @Transactional
    Detalle solicitar(Solicitud datos, String solicitante) {
        LocalDate minimo = LocalDate.now(reloj).plusDays(1);
        while (esFinDeSemana(minimo)) {
            minimo = minimo.plusDays(1);
        }
        if (datos.fecha().isBefore(minimo) || esFinDeSemana(datos.fecha())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Selecciona un día hábil con al menos un día hábil de anticipación");
        }
        if (!datos.termino().isAfter(datos.inicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La hora de término debe ser posterior al inicio");
        }
        EspacioCompartido espacio = espacios.bloquear(datos.espacioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Espacio inexistente"));
        if (datos.participantes() > espacio.capacidad) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad supera la capacidad del espacio");
        }
        if (reservas.existsByEspacioIdAndFechaAndInicioLessThanAndTerminoGreaterThanAndEstadoNot(
                espacio.id, datos.fecha(), datos.termino(), datos.inicio(), ReservaEspacio.Estado.RECHAZADA)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El espacio ya tiene una solicitud en ese horario");
        }
        ReservaEspacio reserva = new ReservaEspacio();
        reserva.espacioId = espacio.id;
        reserva.fecha = datos.fecha();
        reserva.inicio = datos.inicio();
        reserva.termino = datos.termino();
        reserva.actividad = datos.actividad().trim();
        reserva.grupo = datos.grupo().trim();
        reserva.participantes = datos.participantes();
        reserva.solicitante = solicitante;
        reserva.creada = reloj.instant();
        reserva.estado = ReservaEspacio.Estado.PENDIENTE;
        return detalle(reservas.save(reserva));
    }

    List<Horario> ocupados(Long espacioId, LocalDate fecha) {
        return reservas.findByEspacioIdAndFechaAndEstadoNotOrderByInicio(
                espacioId, fecha, ReservaEspacio.Estado.RECHAZADA).stream()
                .map(r -> new Horario(r.inicio, r.termino)).toList();
    }

    record Horario(LocalTime inicio, LocalTime termino) {}

    List<Detalle> consultar(String usuario, boolean inspector) {
        return (inspector ? reservas.findAllByOrderByIdDesc() : reservas.findBySolicitanteOrderByIdDesc(usuario))
                .stream().map(this::detalle).toList();
    }

    @Transactional
    Detalle resolver(Long id, Decision decision, String inspector) {
        ReservaEspacio reserva = reservas.bloquear(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva inexistente"));
        if (reserva.estado != ReservaEspacio.Estado.PENDIENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La solicitud ya fue resuelta");
        }
        String justificacion = decision.justificacion();
        if (!decision.aceptada() && (justificacion == null || justificacion.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indica la justificación del rechazo");
        }
        reserva.estado = decision.aceptada() ? ReservaEspacio.Estado.ACEPTADA : ReservaEspacio.Estado.RECHAZADA;
        reserva.justificacion = decision.aceptada() ? null : justificacion.trim();
        reserva.inspector = inspector;
        reserva.resuelta = reloj.instant();
        return detalle(reservas.save(reserva));
    }

    private boolean esFinDeSemana(LocalDate fecha) {
        return fecha.getDayOfWeek().getValue() >= 6;
    }

    private Detalle detalle(ReservaEspacio r) {
        return new Detalle(r.id, r.espacioId, r.fecha, r.inicio, r.termino, r.solicitante,
                r.actividad, r.grupo, r.participantes, r.estado, r.justificacion, r.inspector, r.creada, r.resuelta);
    }

    record Espacio(Long id, String nombre, int capacidad) {}
    record Solicitud(@NotNull Long espacioId, @NotNull LocalDate fecha, @NotNull LocalTime inicio,
                     @NotNull LocalTime termino, @NotBlank @Size(max = 255) String actividad,
                     @NotBlank @Size(max = 255) String grupo, @Positive int participantes) {}
    record Decision(@NotNull Boolean aceptada, @Size(max = 255) String justificacion) {}
    record Detalle(Long id, Long espacioId, LocalDate fecha, LocalTime inicio, LocalTime termino,
                   String solicitante, String actividad, String grupo, int participantes,
                   ReservaEspacio.Estado estado, String justificacion, String inspector, Instant creada, Instant resuelta) {}
}
