package cl.mpaz.mpaz_ticket_service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CrearTicketRequest(
        @NotBlank @Size(max = 255) String categoria,
        @NotBlank @Size(max = 255) String ubicacion,
        @NotBlank @Size(max = 255) String descripcion,
        String fotoBase64
) {
}