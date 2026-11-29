package cl.mpaz.mpaz_ticket_service;

import java.time.*;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

interface ReservaEspacioRepository extends JpaRepository<ReservaEspacio, Long> {
    List<ReservaEspacio> findBySolicitanteOrderByIdDesc(String solicitante);
    List<ReservaEspacio> findAllByOrderByIdDesc();
    List<ReservaEspacio> findByEspacioIdAndFechaAndEstadoNotOrderByInicio(
            Long espacioId, LocalDate fecha, ReservaEspacio.Estado excluido);

    boolean existsByEspacioIdAndFechaAndInicioLessThanAndTerminoGreaterThanAndEstadoNot(
            Long espacioId, LocalDate fecha, LocalTime termino, LocalTime inicio, ReservaEspacio.Estado excluido);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from ReservaEspacio r where r.id = :id")
    Optional<ReservaEspacio> bloquear(@Param("id") Long id);
}

interface EspacioCompartidoRepository extends JpaRepository<EspacioCompartido, Long> {
    List<EspacioCompartido> findAllByOrderById();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from EspacioCompartido e where e.id = :id")
    Optional<EspacioCompartido> bloquear(@Param("id") Long id);
}
