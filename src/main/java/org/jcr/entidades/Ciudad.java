package org.jcr.entidades;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "ciudades")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "hoteles")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Ciudad implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    @EqualsAndHashCode.Include
    private String nombre;

    @OneToMany(mappedBy = "ciudad", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Hotel> hoteles = new ArrayList<>();

    // Método de conveniencia para mantener sincronización bidireccional
    public void agregarHotel(Hotel hotel) {
        if (hotel != null && !hoteles.contains(hotel)) {
            hoteles.add(hotel);
            hotel.setCiudad(this);
        }
    }

    public void removerHotel(Hotel hotel) {
        if (hotel != null && hoteles.contains(hotel)) {
            hoteles.remove(hotel);
            hotel.setCiudad(null);
        }
    }
}