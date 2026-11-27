package cl.mpaz.mpaz_ticket_service;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class TicketFotoIntegrationTest {

    @Autowired
    private TicketController controller;

    @Test
    void crearYConsultarTicket_confirmaFotoPersistida() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();
        String respuesta = mvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoria":"Infraestructura","ubicacion":"Sala 4",
                                 "descripcion":"Puerta rota","fotoBase64":"/9j/2Q=="}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fotoAdjunta").value(true))
                .andReturn().getResponse().getContentAsString();

        Number numero = JsonPath.read(respuesta, "$.numero");
        mvc.perform(get("/api/tickets/{numero}", numero))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fotoAdjunta").value(true));
    }

    @Test
    void crearTicket_rechazaAdjuntoInvalido() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();
        mvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoria":"Infraestructura","ubicacion":"Sala 4",
                                 "descripcion":"Puerta rota","fotoBase64":"SG9sYQ=="}
                                """))
                .andExpect(status().isBadRequest());
    }
}
