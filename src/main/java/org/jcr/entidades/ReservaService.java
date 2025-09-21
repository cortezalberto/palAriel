package org.jcr.entidades;




import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservaService {

    Reserva crearReserva(Cliente cliente, Habitacion habitacion,
                         LocalDate checkIn, LocalDate checkOut,
                         BigDecimal precio) throws ReservaException;

    List<Reserva> getReservasPorCliente(Cliente cliente);

    List<Reserva> getReservasPorHabitacion(Habitacion habitacion);

    List<Reserva> getReservasEntreFechas(LocalDate inicio, LocalDate fin);

    boolean isHabitacionDisponible(Habitacion habitacion,
                                   LocalDate checkIn, LocalDate checkOut);

    Optional<Reserva> findById(Long id);

    void cancelarReserva(Long reservaId) throws ReservaException;

    BigDecimal calcularIngresosTotales(LocalDate inicio, LocalDate fin);
}
