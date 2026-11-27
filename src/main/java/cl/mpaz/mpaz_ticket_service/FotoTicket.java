package cl.mpaz.mpaz_ticket_service;

import java.util.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class FotoTicket {

    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final int MAX_BASE64 = 4 * ((MAX_BYTES + 2) / 3);

    private FotoTicket() {
    }

    static void validar(String fotoBase64) {
        if (fotoBase64 == null) return;
        if (fotoBase64.length() > MAX_BASE64) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La foto supera 2 MB");
        }

        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(fotoBase64);
        } catch (IllegalArgumentException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La foto debe estar en Base64", error);
        }

        if (bytes.length > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La foto supera 2 MB");
        }

        boolean jpeg = bytes.length >= 3
                && bytes[0] == (byte) 0xff && bytes[1] == (byte) 0xd8 && bytes[2] == (byte) 0xff;
        boolean png = bytes.length >= 8
                && bytes[0] == (byte) 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4e && bytes[3] == 0x47
                && bytes[4] == 0x0d && bytes[5] == 0x0a && bytes[6] == 0x1a && bytes[7] == 0x0a;

        if (!jpeg && !png) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Adjunta una imagen JPG o PNG");
        }
    }
}
