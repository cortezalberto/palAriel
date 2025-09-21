package org.jcr.entidades;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;

@Entity
@Table(name = "legajos")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "empleado")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Legajo implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    @EqualsAndHashCode.Include
    private String numero;

    @OneToOne(mappedBy = "legajo", fetch = FetchType.LAZY)
    private Empleado empleado;
}