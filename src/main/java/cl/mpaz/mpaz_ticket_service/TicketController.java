package cl.mpaz.mpaz_ticket_service;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/{numero}")
    public ResponseEntity<TicketCreado> buscarPorNumero(@PathVariable("numero") Long numero) {
        return ticketService.buscarPorNumero(numero)
                .map(ticket -> ResponseEntity.ok(
                        new TicketCreado(ticket.getId(), ticket.getEstado(), ticket.tieneFoto())
                ))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketCreado crearTicket(@Valid @RequestBody CrearTicketRequest solicitud) {
        Ticket ticket = ticketService.crearTicket(
                solicitud.categoria(),
                solicitud.ubicacion(),
                solicitud.descripcion(),
                solicitud.fotoBase64()
        );

        return new TicketCreado(ticket.getId(), ticket.getEstado(), ticket.tieneFoto());
    }

    public record TicketCreado(Long numero, String estado, boolean fotoAdjunta) {
    }
}