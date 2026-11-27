package cl.mpaz.mpaz_ticket_service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inspector/tickets")
class InspectorTicketController {

    private final TicketService tickets;

    InspectorTicketController(TicketService tickets) {
        this.tickets = tickets;
    }

    @GetMapping("/pendientes")
    List<TicketRevision> listarPendientes() {
        return tickets.listarParaRevision("PENDIENTE");
    }

    @GetMapping("/historial")
    List<TicketRevision> listarHistorial() {
        return tickets.listarParaRevision(null);
    }

    @GetMapping("/aceptados")
    List<TicketRevision> listarAceptados() {
        return tickets.listarParaRevision("REVISADO");
    }

    @PatchMapping("/{numero}/aceptar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void aceptar(@PathVariable("numero") Long numero) {
        tickets.aceptar(numero);
    }
}
