package cl.mpaz.mpaz_ticket_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.security.user.password=clave-de-prueba")
class InspectorTicketIntegrationTest {

    @Autowired
    private WebApplicationContext contexto;
    @Autowired
    private TicketService servicio;

    @Test
    void listarPendientes_exigeClaveYDevuelveLosDatosDelReporte() throws Exception {
        Ticket ticket = servicio.crearTicket("Mobiliario", "Sala A", "Mesa rota", null);
        var mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();

        mvc.perform(get("/api/inspector/tickets/pendientes")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/inspector/tickets/pendientes")
                        .with(httpBasic("inspector", "clave-de-prueba")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.numero == " + ticket.getId() + ")].descripcion").value(
                        org.hamcrest.Matchers.contains("Mesa rota")));
    }

    @Test
    void aceptar_protegeLaAccionYCambiaElEstadoARevisado() throws Exception {
        Ticket ticket = servicio.crearTicket("Tecnología", "Sala B", "Proyector", null);
        var mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        String ruta = "/api/inspector/tickets/" + ticket.getId() + "/aceptar";

        mvc.perform(patch(ruta)).andExpect(status().isUnauthorized());
        mvc.perform(patch(ruta).with(httpBasic("inspector", "clave-de-prueba")))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/tickets/{numero}", ticket.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("REVISADO"));
        mvc.perform(patch(ruta).with(httpBasic("inspector", "clave-de-prueba")))
                .andExpect(status().isConflict());
    }

    @Test
    void listarHistorial_incluyePendientesYRevisados() throws Exception {
        Ticket pendiente = servicio.crearTicket("Historial", "Sala A", "Pendiente de prueba", null);
        Ticket revisado = servicio.crearTicket("Historial", "Sala B", "Revisado de prueba", null);
        servicio.aceptar(revisado.getId());
        var mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();

        mvc.perform(get("/api/inspector/tickets/historial")
                        .with(httpBasic("inspector", "clave-de-prueba")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.numero == " + pendiente.getId() + ")].estado").value(
                        org.hamcrest.Matchers.contains("PENDIENTE")))
                .andExpect(jsonPath("$[?(@.numero == " + revisado.getId() + ")].estado").value(
                        org.hamcrest.Matchers.contains("REVISADO")));
    }

    @Test
    void listarAceptados_soloIncluyeLosRevisados() throws Exception {
        Ticket pendiente = servicio.crearTicket("Aceptados", "Sala A", "Pendiente de prueba", null);
        Ticket revisado = servicio.crearTicket("Aceptados", "Sala B", "Revisado de prueba", null);
        servicio.aceptar(revisado.getId());
        var mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();

        mvc.perform(get("/api/inspector/tickets/aceptados")
                        .with(httpBasic("inspector", "clave-de-prueba")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.numero == " + pendiente.getId() + ")]").isEmpty())
                .andExpect(jsonPath("$[?(@.numero == " + revisado.getId() + ")].estado").value(
                        org.hamcrest.Matchers.contains("REVISADO")));
    }
}
