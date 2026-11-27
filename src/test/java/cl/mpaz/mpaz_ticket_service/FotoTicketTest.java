package cl.mpaz.mpaz_ticket_service;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FotoTicketTest {

    @Test
    void validar_aceptaJpegYFotoOpcional() {
        assertDoesNotThrow(() -> FotoTicket.validar("/9j/2Q=="));
        assertDoesNotThrow(() -> FotoTicket.validar(null));
    }

    @Test
    void validar_rechazaDatosQueNoSonImagen() {
        assertThrows(ResponseStatusException.class, () -> FotoTicket.validar("SG9sYQ=="));
    }

    @Test
    void validar_rechazaUnaImagenQueSuperaElLimite() {
        assertThrows(ResponseStatusException.class, () -> FotoTicket.validar("A".repeat(2_800_000)));
    }
}
