package cl.mpaz.mpaz_ticket_service;

public record TicketRevision(
        Long numero,
        String categoria,
        String ubicacion,
        String descripcion,
        String estado,
        boolean fotoAdjunta
) {
}
