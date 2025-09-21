// 7. Empleado.java
package org.jcr.entidades;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;

@Entity
@Table(name = "empleados")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true, exclude = {"hotel", "legajo"})
@EqualsAndHashCode(callSuper = true)
public class Empleado extends Persona implements Serializable {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Cargos cargo;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "legajo_id", nullable = false, unique = true)
    private Legajo legajo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Hotel hotel;

    @Builder
    public Empleado(Long id, String nombre, String apellido,
                    Cargos cargo, Legajo legajo, Hotel hotel) {
        super(id, nombre, apellido);
        this.cargo = cargo;
        this.legajo = legajo;
        this.hotel = hotel;
    }
}