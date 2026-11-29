package cl.mpaz.mpaz_ticket_service;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name = "reservas_espacios")
class ReservaEspacio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long espacioId;
    LocalDate fecha;
    LocalTime inicio;
    LocalTime termino;
    String solicitante;
    String actividad;
    String grupo;
    int participantes;
    @Enumerated(EnumType.STRING)
    Estado estado;
    String justificacion;
    String inspector;
    Instant creada;
    Instant resuelta;

    enum Estado { PENDIENTE, ACEPTADA, RECHAZADA }
}

@Entity
@Table(name = "espacios_compartidos")
class EspacioCompartido {
    @Id
    Long id;
    String nombre;
    int capacidad;

    EspacioCompartido() {}

    EspacioCompartido(long id, String nombre, int capacidad) {
        this.id = id;
        this.nombre = nombre;
        this.capacidad = capacidad;
    }
}
