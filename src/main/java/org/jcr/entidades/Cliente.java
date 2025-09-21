package org.jcr.entidades;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clientes")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true, exclude = {"pasaporte", "reservas"})
@EqualsAndHashCode(callSuper = true)
public class Cliente extends Persona implements Serializable {

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "pasaporte_id", nullable = false, unique = true)
    private Pasaporte pasaporte;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ObraSocial obraSocial;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)

    private List<Reserva> reservas = new ArrayList<>();

    @Builder
    public Cliente(Long id, String nombre, String apellido,
                   Pasaporte pasaporte, ObraSocial obraSocial) {
        super(id, nombre, apellido);
        this.pasaporte = pasaporte;
        this.obraSocial = obraSocial;

    }

    public void agregarReserva(Reserva reserva) {
        if (reserva != null && !reservas.contains(reserva)) {
            reservas.add(reserva);
            reserva.setCliente(this);
        }
    }
}