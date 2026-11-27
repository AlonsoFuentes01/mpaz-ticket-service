package cl.mpaz.mpaz_ticket_service;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TicketRevisionServiceTest {

    @Test
    void listarParaRevision_devuelveLosReportesDelEstadoSolicitado() {
        TicketRepository repositorio = mock(TicketRepository.class);
        var pendientes = List.of(new TicketRevision(1L, "Mobiliario", "Sala 2", "Mesa rota", "PENDIENTE", false));
        when(repositorio.listarParaRevision("PENDIENTE")).thenReturn(pendientes);

        assertEquals(pendientes, new TicketService(repositorio).listarParaRevision("PENDIENTE"));
    }

    @Test
    void aceptar_aplicaLaTransicionAlTicketPendiente() {
        TicketRepository repositorio = mock(TicketRepository.class);
        when(repositorio.marcarRevisado(1L)).thenReturn(1);

        new TicketService(repositorio).aceptar(1L);

        verify(repositorio).marcarRevisado(1L);
    }

    @Test
    void aceptar_rechazaUnaSegundaRevision() {
        TicketRepository repositorio = mock(TicketRepository.class);
        when(repositorio.existsById(1L)).thenReturn(true);
        var servicio = new TicketService(repositorio);

        var error = assertThrows(ResponseStatusException.class, () -> servicio.aceptar(1L));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }
}
