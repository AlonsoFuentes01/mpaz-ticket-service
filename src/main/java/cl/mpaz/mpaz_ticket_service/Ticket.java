package cl.mpaz.mpaz_ticket_service;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String categoria;
    private String ubicacion;
    private String descripcion;
    private String estado;

    public Ticket(String categoria, String ubicacion, String descripcion) {
        this.categoria = categoria;
        this.ubicacion = ubicacion;
        this.descripcion = descripcion;
        this.estado = "PENDIENTE";
    }

    public Long getId() {
        return id;
    }

    public String getEstado() {
        return estado;
    }
}