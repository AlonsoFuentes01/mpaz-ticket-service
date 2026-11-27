package cl.mpaz.mpaz_ticket_service;

import org.springframework.stereotype.Service;
import java.util.Optional;
@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public Ticket crearTicket(String categoria, String ubicacion, String descripcion, String fotoBase64) {
        FotoTicket.validar(fotoBase64);
        Ticket ticket = new Ticket(categoria, ubicacion, descripcion, fotoBase64);
        return ticketRepository.save(ticket);
    }

    public Optional<Ticket> buscarPorNumero(Long numero) {
        return ticketRepository.findById(numero);
    }
}