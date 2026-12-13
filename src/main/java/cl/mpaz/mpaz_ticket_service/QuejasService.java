package cl.mpaz.mpaz_ticket_service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class QuejasService {
    private final ReservaEspacioRepository reservas;
    private final QuejaReservaRepository quejas;
    private final Clock reloj = Clock.system(ZoneId.of("America/Santiago"));

    QuejasService(ReservaEspacioRepository reservas, QuejaReservaRepository quejas) {
        this.reservas = reservas;
        this.quejas = quejas;
    }

    @Transactional(readOnly = true)
    List<Detalle> listar(String usuario, boolean inspector) {
        var visibles = inspector ? reservas.findAllByOrderByIdDesc()
                : reservas.findBySolicitanteOrderByIdDesc(usuario);
        var porId = visibles.stream().collect(java.util.stream.Collectors.toMap(r -> r.id, r -> r));
        if (porId.isEmpty()) return List.of();
        return quejas.findByReservaIdInOrderByCreadaDesc(List.copyOf(porId.keySet())).stream()
                .map(q -> detalle(porId.get(q.reservaId), q)).toList();
    }

    @Transactional
    Detalle crear(Long id, Mensaje datos, String usuario) {
        ReservaEspacio reserva = reservaBloqueada(id);
        if (!usuario.equals(reserva.solicitante)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada");
        }
        if (reserva.estado != ReservaEspacio.Estado.ACEPTADA ||
                LocalDateTime.of(reserva.fecha, reserva.termino).isAfter(LocalDateTime.now(reloj))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La reserva aceptada todavía no ha terminado");
        }
        if (quejas.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta reserva ya tiene una queja");
        }

        QuejaReserva queja = new QuejaReserva();
        queja.reservaId = id;
        queja.comentario = datos.texto().strip();
        queja.creada = reloj.instant();
        return detalle(reserva, quejas.save(queja));
    }

    @Transactional
    Detalle responder(Long id, Mensaje datos) {
        ReservaEspacio reserva = reservaBloqueada(id);
        QuejaReserva queja = quejas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Queja no encontrada"));
        if (queja.respondida != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta queja ya fue respondida");
        }

        queja.respuesta = datos.texto().strip();
        queja.respondida = reloj.instant();
        return detalle(reserva, queja);
    }

    private ReservaEspacio reservaBloqueada(Long id) {
        return reservas.bloquear(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
    }

    private Detalle detalle(ReservaEspacio reserva, QuejaReserva queja) {
        return new Detalle(
                reserva.id, reserva.espacioId, reserva.fecha, reserva.solicitante,
                queja.comentario, queja.respuesta, queja.creada, queja.respondida
        );
    }

    record Mensaje(@NotBlank @Size(max = 1000) String texto) {}
    record Detalle(Long reservaId, Long espacioId, LocalDate fecha, String solicitante,
                   String comentario, String respuesta, Instant creada, Instant respondida) {}
}
