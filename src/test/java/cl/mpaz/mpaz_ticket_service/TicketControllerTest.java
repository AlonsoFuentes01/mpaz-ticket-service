package cl.mpaz.mpaz_ticket_service;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TicketControllerTest {

    @Test
    void crearTicket_responde201ConNumeroYEstado() throws Exception {
        TicketService servicio = mock(TicketService.class);
        Ticket ticket = mock(Ticket.class);

        when(ticket.getId()).thenReturn(1L);
        when(ticket.getEstado()).thenReturn("PENDIENTE");
        when(servicio.crearTicket("Infraestructura", "Sala 4", "La puerta no cierra", null))
                .thenReturn(ticket);

        MockMvc mvc = MockMvcBuilders
                .standaloneSetup(new TicketController(servicio))
                .build();

        mvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoria": "Infraestructura",
                                  "ubicacion": "Sala 4",
                                  "descripcion": "La puerta no cierra"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numero").value(1))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.fotoAdjunta").value(false));
    }
}