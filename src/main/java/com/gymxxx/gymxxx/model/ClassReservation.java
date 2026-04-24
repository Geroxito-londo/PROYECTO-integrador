package com.gymxxx.gymxxx.model;

import com.gymxxx.gymxxx.enums.ClassReservationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "class_reservations")
public class ClassReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "clase_grupal_id", nullable = false)
    private GroupClass claseGrupal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "miembro_id", nullable = false)
    private User miembro;

    @Column(name = "fecha_reserva", nullable = false)
    private LocalDateTime fechaReserva;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClassReservationStatus estado;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public GroupClass getClaseGrupal() {
        return claseGrupal;
    }

    public void setClaseGrupal(GroupClass claseGrupal) {
        this.claseGrupal = claseGrupal;
    }

    public User getMiembro() {
        return miembro;
    }

    public void setMiembro(User miembro) {
        this.miembro = miembro;
    }

    public LocalDateTime getFechaReserva() {
        return fechaReserva;
    }

    public void setFechaReserva(LocalDateTime fechaReserva) {
        this.fechaReserva = fechaReserva;
    }

    public ClassReservationStatus getEstado() {
        return estado;
    }

    public void setEstado(ClassReservationStatus estado) {
        this.estado = estado;
    }
}
