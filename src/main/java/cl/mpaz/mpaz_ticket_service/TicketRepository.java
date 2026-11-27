package cl.mpaz.mpaz_ticket_service;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("""
            select new cl.mpaz.mpaz_ticket_service.TicketRevision(
                t.id, t.categoria, t.ubicacion, t.descripcion, t.estado,
                case when t.fotoBase64 is not null then true else false end
            )
            from Ticket t where (:estado is null or t.estado = :estado) order by t.id desc
            """)
    List<TicketRevision> listarParaRevision(@Param("estado") String estado);

    @Modifying
    @Query("update Ticket t set t.estado = 'REVISADO' where t.id = :id and t.estado = 'PENDIENTE'")
    int marcarRevisado(@Param("id") Long id);
}