package cl.mpaz.mpaz_ticket_service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;

class TicketServiceTest {

    @Test
    void crearTicket_guardaConEstadoPendiente() {
        TicketRepository repositorio = mock(TicketRepository.class);
        when(repositorio.save(any(Ticket.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        TicketService servicio = new TicketService(repositorio);

        Ticket ticket = servicio.crearTicket(
                "Infraestructura", "Sala 4", "La puerta no cierra", null
        );

        assertEquals("PENDIENTE", ticket.getEstado());
        verify(repositorio).save(ticket);
    }

    @Test
    void crearTicket_guardaLaFotoAdjunta() {
        TicketRepository repositorio = mock(TicketRepository.class);
        when(repositorio.save(any(Ticket.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));
        TicketService servicio = new TicketService(repositorio);

        Ticket ticket = servicio.crearTicket("Infraestructura", "Sala 4", "Puerta rota", "/9j/2Q==");

        assertEquals(true, ticket.tieneFoto());
        verify(repositorio).save(ticket);
    }

    @Test
    void buscarPorNumero_devuelveElTicketEncontrado() {
        TicketRepository repositorio = mock(TicketRepository.class);
        Ticket ticket = new Ticket("Infraestructura", "Sala 4", "La puerta no cierra", null);
        when(repositorio.findById(1L)).thenReturn(Optional.of(ticket));

        TicketService servicio = new TicketService(repositorio);

        assertEquals(Optional.of(ticket), servicio.buscarPorNumero(1L));
    }
}