package cl.mpaz.mpaz_ticket_service;

import jakarta.persistence.Column;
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

    @Column(columnDefinition = "text")
    private String fotoBase64;

    public Ticket(String categoria, String ubicacion, String descripcion, String fotoBase64) {
        this.categoria = categoria;
        this.ubicacion = ubicacion;
        this.descripcion = descripcion;
        this.estado = "PENDIENTE";
        this.fotoBase64 = fotoBase64;
    }

    public Long getId() {
        return id;
    }

    public boolean tieneFoto() {
        return fotoBase64 != null;
    }

    public String getEstado() {
        return estado;
    }
}