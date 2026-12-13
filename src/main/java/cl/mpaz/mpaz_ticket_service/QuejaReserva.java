package cl.mpaz.mpaz_ticket_service;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

@Entity
@Table(name = "quejas_reservas")
class QuejaReserva {
    @Id
    Long reservaId;

    @Column(nullable = false, length = 1000)
    String comentario;

    @Column(length = 1000)
    String respuesta;

    @Column(nullable = false)
    Instant creada;

    Instant respondida;
}

interface QuejaReservaRepository extends JpaRepository<QuejaReserva, Long> {
    List<QuejaReserva> findAllByOrderByCreadaDesc();
    List<QuejaReserva> findByReservaIdInOrderByCreadaDesc(List<Long> ids);
}
