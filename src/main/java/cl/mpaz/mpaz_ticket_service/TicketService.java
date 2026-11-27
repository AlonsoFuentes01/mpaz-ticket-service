package cl.mpaz.mpaz_ticket_service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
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

    public List<TicketRevision> listarParaRevision(String estado) {
        return ticketRepository.listarParaRevision(estado);
    }

    @Transactional
    public void aceptar(Long numero) {
        if (ticketRepository.marcarRevisado(numero) != 0) return;
        if (!ticketRepository.existsById(numero)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El ticket no existe");
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT, "El ticket ya fue revisado");
    }

    public Optional<Ticket> buscarPorNumero(Long numero) {
        return ticketRepository.findById(numero);
    }
}