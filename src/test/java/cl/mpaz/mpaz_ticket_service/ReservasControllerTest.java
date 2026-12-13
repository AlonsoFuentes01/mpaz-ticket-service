package cl.mpaz.mpaz_ticket_service;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservasControllerTest {
    @Test
    void verificaSesionYPermisosEnElBackend() throws IOException {
        var servicio = mock(ReservasService.class);
        var usuarios = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        usuarios.createContext("/api/sesiones/actual", intercambio -> {
            try (intercambio) {
                String token = intercambio.getRequestHeaders().getFirst("Authorization");
                if (!"Bearer solicitante".equals(token)) {
                    intercambio.sendResponseHeaders(401, -1);
                    return;
                }
                byte[] json = """
                        {"usuario":"docente","rol":"SOLICITANTE"}
                        """.getBytes(StandardCharsets.UTF_8);
                intercambio.getResponseHeaders().set("Content-Type", "application/json");
                intercambio.sendResponseHeaders(200, json.length);
                intercambio.getResponseBody().write(json);
            }
        });
        usuarios.start();
        try {
            var api = new ReservasController(servicio, mock(QuejasService.class), "http://127.0.0.1:" + usuarios.getAddress().getPort());
            assertEquals(401, assertThrows(ResponseStatusException.class,
                    () -> api.listar(null)).getStatusCode().value());
            assertEquals(401, assertThrows(ResponseStatusException.class,
                    () -> api.listar("Bearer invalido")).getStatusCode().value());
            assertEquals(403, assertThrows(ResponseStatusException.class,
                    () -> api.resolver("Bearer solicitante", 1L,
                            new ReservasService.Decision(true, null))).getStatusCode().value());
            assertEquals(403, assertThrows(ResponseStatusException.class,
                    () -> api.responderQueja("Bearer solicitante", 1L,
                            new QuejasService.Mensaje("Respuesta"))).getStatusCode().value());
            api.listar("Bearer solicitante");
            verify(servicio).consultar("docente", false);
            verifyNoMoreInteractions(servicio);
        } finally {
            usuarios.stop(0);
        }
    }
}
