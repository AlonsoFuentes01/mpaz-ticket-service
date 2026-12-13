package cl.mpaz.mpaz_ticket_service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class QuejasServiceTest {
    @Autowired private ReservaEspacioRepository reservas;
    @Autowired private QuejasService servicio;

    @Test
    void crearYListarRespetaTitularYEvitaDuplicados() {
        ReservaEspacio reserva = reserva("autor@escuela.cl", -2, ReservaEspacio.Estado.ACEPTADA);
        var texto = new QuejasService.Mensaje("  La sala estaba sucia. ");
        assertEquals(404, estado(() -> servicio.crear(reserva.id, texto, "otro@escuela.cl")));
        assertEquals("La sala estaba sucia.", servicio.crear(reserva.id, texto, reserva.solicitante).comentario());
        assertEquals(409, estado(() -> servicio.crear(reserva.id, texto, reserva.solicitante)));
        assertTrue(servicio.listar("otro@escuela.cl", false).isEmpty());
        assertTrue(servicio.listar(reserva.solicitante, false).stream().anyMatch(q -> q.reservaId().equals(reserva.id)));
    }

    @Test
    void crearExigeReservaAceptadaYTerminada() {
        var texto = new QuejasService.Mensaje("Queja");
        ReservaEspacio futura = reserva("fecha@escuela.cl", 2, ReservaEspacio.Estado.ACEPTADA);
        ReservaEspacio rechazada = reserva("fecha@escuela.cl", -2, ReservaEspacio.Estado.RECHAZADA);
        assertEquals(409, estado(() -> servicio.crear(futura.id, texto, futura.solicitante)));
        assertEquals(409, estado(() -> servicio.crear(rechazada.id, texto, rechazada.solicitante)));
    }

    @Test
    void responderGuardaLaRespuestaYNoLaReemplaza() {
        ReservaEspacio reserva = reserva("respuesta@escuela.cl", -2, ReservaEspacio.Estado.ACEPTADA);
        assertEquals(404, estado(() -> servicio.responder(reserva.id, new QuejasService.Mensaje("Respuesta"))));
        servicio.crear(reserva.id, new QuejasService.Mensaje("Queja"), reserva.solicitante);
        assertNotNull(servicio.responder(reserva.id, new QuejasService.Mensaje("Se avisó a mantención.")).respondida());
        assertEquals(409, estado(() -> servicio.responder(reserva.id, new QuejasService.Mensaje("Otra respuesta"))));
        assertEquals("Se avisó a mantención.", servicio.listar(reserva.solicitante, false).getFirst().respuesta());
    }

    private ReservaEspacio reserva(String usuario, int dias, ReservaEspacio.Estado estado) {
        ReservaEspacio reserva = new ReservaEspacio();
        reserva.espacioId = 1L;
        reserva.fecha = LocalDate.now(ZoneId.of("America/Santiago")).plusDays(dias);
        reserva.inicio = LocalTime.of(9, 0);
        reserva.termino = LocalTime.of(10, 0);
        reserva.solicitante = usuario;
        reserva.estado = estado;
        return reservas.save(reserva);
    }

    private int estado(Runnable accion) {
        return assertThrows(ResponseStatusException.class, accion::run).getStatusCode().value();
    }
}
