package cl.mpaz.mpaz_ticket_service;

import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReservasServiceTest {
    private final EspacioCompartidoRepository espacios = mock(EspacioCompartidoRepository.class);
    private final ReservaEspacioRepository reservas = mock(ReservaEspacioRepository.class);
    private final ReservasService servicio = new ReservasService(espacios, reservas);
    private final LocalDate fecha = LocalDate.now(ZoneId.of("America/Santiago"))
            .with(java.time.temporal.TemporalAdjusters.next(DayOfWeek.MONDAY));
    private final LocalTime inicio = LocalTime.of(9, 0);
    private final LocalTime termino = LocalTime.of(10, 0);

    private ReservasService.Solicitud solicitud(LocalDate dia, LocalTime fin, int asistentes) {
        return new ReservasService.Solicitud(1L, dia, inicio, fin, "Taller", "5° básico", asistentes);
    }

    @Test
    void creaSolicitudPendienteYConsultaCatalogo() {
        var espacio = new EspacioCompartido(1, "Biblioteca", 20);
        when(espacios.bloquear(1L)).thenReturn(Optional.of(espacio));
        when(espacios.findAllByOrderById()).thenReturn(List.of(espacio));
        when(reservas.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
        assertEquals("Biblioteca", servicio.espacios().getFirst().nombre());
        var creada = servicio.solicitar(solicitud(fecha, termino, 15), "docente");
        assertEquals(ReservaEspacio.Estado.PENDIENTE, creada.estado());
        assertEquals("docente", creada.solicitante());
    }

    @Test
    void validaFechaHorarioCapacidadYSuperposicion() {
        when(espacios.bloquear(1L)).thenReturn(Optional.of(new EspacioCompartido(1, "Biblioteca", 20)));
        assertEquals(400, estado(() -> servicio.solicitar(solicitud(fecha.minusWeeks(2), termino, 15), "docente")));
        assertEquals(400, estado(() -> servicio.solicitar(solicitud(fecha, inicio, 15), "docente")));
        assertEquals(400, estado(() -> servicio.solicitar(solicitud(fecha, termino, 21), "docente")));
        when(reservas.existsByEspacioIdAndFechaAndInicioLessThanAndTerminoGreaterThanAndEstadoNot(
                1L, fecha, termino, inicio, ReservaEspacio.Estado.RECHAZADA)).thenReturn(true);
        assertEquals(409, estado(() -> servicio.solicitar(solicitud(fecha, termino, 15), "docente")));
        verify(reservas, never()).save(any());
    }

    @Test
    void consultaSegunPerfil() {
        servicio.consultar("docente", false);
        servicio.consultar("inspector", true);
        verify(reservas).findBySolicitanteOrderByIdDesc("docente");
        verify(reservas).findAllByOrderByIdDesc();
    }

    @Test
    void rechazaConJustificacionYAceptaOtraSolicitud() {
        var pendiente = new ReservaEspacio();
        pendiente.estado = ReservaEspacio.Estado.PENDIENTE;
        when(reservas.bloquear(1L)).thenReturn(Optional.of(pendiente));
        when(reservas.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
        assertEquals(400, estado(() -> servicio.resolver(1L, new ReservasService.Decision(false, " "), "inspector")));
        var rechazada = servicio.resolver(1L, new ReservasService.Decision(false, "Cupo reservado"), "inspector");
        assertEquals(ReservaEspacio.Estado.RECHAZADA, rechazada.estado());
        assertEquals("Cupo reservado", rechazada.justificacion());
        assertEquals(409, estado(() -> servicio.resolver(1L, new ReservasService.Decision(true, null), "inspector")));

        var otra = new ReservaEspacio();
        otra.estado = ReservaEspacio.Estado.PENDIENTE;
        when(reservas.bloquear(2L)).thenReturn(Optional.of(otra));
        assertEquals(ReservaEspacio.Estado.ACEPTADA,
                servicio.resolver(2L, new ReservasService.Decision(true, null), "inspector").estado());
    }

    @Test
    void consultaSoloHorariosQueSiguenOcupados() {
        var reserva = new ReservaEspacio();
        reserva.inicio = inicio;
        reserva.termino = termino;
        when(reservas.findByEspacioIdAndFechaAndEstadoNotOrderByInicio(1L, fecha, ReservaEspacio.Estado.RECHAZADA))
                .thenReturn(List.of(reserva));
        assertEquals(List.of(new ReservasService.Horario(inicio, termino)), servicio.ocupados(1L, fecha));
    }

    private int estado(org.junit.jupiter.api.function.Executable accion) {
        return assertThrows(ResponseStatusException.class, accion).getStatusCode().value();
    }
}
