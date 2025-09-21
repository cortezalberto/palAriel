package org.jcr.entidades;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@RequiredArgsConstructor
public class ReservaManager implements ReservaService {

    private static final Logger LOGGER = Logger.getLogger(ReservaManager.class.getName());
    private final EntityManager entityManager;

    @Override
    public Reserva crearReserva(Cliente cliente, Habitacion habitacion,
                                LocalDate checkIn, LocalDate checkOut,
                                BigDecimal precio) throws ReservaException {

        Objects.requireNonNull(cliente, "Cliente no puede ser null");
        Objects.requireNonNull(habitacion, "Habitación no puede ser null");
        Objects.requireNonNull(checkIn, "Fecha de check-in no puede ser null");
        Objects.requireNonNull(checkOut, "Fecha de check-out no puede ser null");
        Objects.requireNonNull(precio, "Precio no puede ser null");

        validarReserva(checkIn, checkOut, precio);

        if (!isHabitacionDisponible(habitacion, checkIn, checkOut)) {
            throw new ReservaException(
                    "La habitación " + habitacion.getNumero() +
                            " no está disponible para las fechas solicitadas.");
        }

        Reserva reserva = Reserva.builder()
                .cliente(cliente)
                .habitacion(habitacion)
                .checkIn(checkIn)
                .checkOut(checkOut)
                .precio(precio)
                .build();

        entityManager.persist(reserva);

        // Mantener sincronización bidireccional
        cliente.agregarReserva(reserva);
        habitacion.agregarReserva(reserva);

        LOGGER.info(String.format("Reserva creada exitosamente: ID=%d, Cliente=%s, Habitación=%d",
                reserva.getId(), cliente.getNombreCompleto(), habitacion.getNumero()));

        return reserva;
    }

    private void validarReserva(LocalDate checkIn, LocalDate checkOut, BigDecimal precio)
            throws ReservaException {

        if (checkIn.isAfter(checkOut)) {
            throw new ReservaException("La fecha de check-in no puede ser posterior a check-out.");
        }

        if (checkIn.isBefore(LocalDate.now())) {
            throw new ReservaException("La fecha de check-in no puede ser en el pasado.");
        }

        if (precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReservaException("El precio debe ser mayor que cero.");
        }
    }

    @Override
    public boolean isHabitacionDisponible(Habitacion habitacion,
                                          LocalDate checkIn, LocalDate checkOut) {

        TypedQuery<Long> query = entityManager.createQuery(
                "SELECT COUNT(r) FROM Reserva r " +
                        "WHERE r.habitacion = :habitacion " +
                        "AND NOT (r.checkOut <= :checkIn OR r.checkIn >= :checkOut)",
                Long.class);

        query.setParameter("habitacion", habitacion);
        query.setParameter("checkIn", checkIn);
        query.setParameter("checkOut", checkOut);

        return query.getSingleResult() == 0;
    }

    @Override
    public List<Reserva> getReservasPorCliente(Cliente cliente) {
        TypedQuery<Reserva> query = entityManager.createQuery(
                "SELECT r FROM Reserva r WHERE r.cliente = :cliente ORDER BY r.checkIn DESC",
                Reserva.class);
        query.setParameter("cliente", cliente);
        return query.getResultList();
    }

    @Override
    public List<Reserva> getReservasPorHabitacion(Habitacion habitacion) {
        TypedQuery<Reserva> query = entityManager.createQuery(
                "SELECT r FROM Reserva r WHERE r.habitacion = :habitacion ORDER BY r.checkIn",
                Reserva.class);
        query.setParameter("habitacion", habitacion);
        return query.getResultList();
    }

    @Override
    public List<Reserva> getReservasEntreFechas(LocalDate inicio, LocalDate fin) {
        TypedQuery<Reserva> query = entityManager.createQuery(
                "SELECT r FROM Reserva r " +
                        "WHERE r.checkIn >= :inicio AND r.checkOut <= :fin " +
                        "ORDER BY r.checkIn",
                Reserva.class);
        query.setParameter("inicio", inicio);
        query.setParameter("fin", fin);
        return query.getResultList();
    }

    @Override
    public Optional<Reserva> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Reserva.class, id));
    }

    @Override
    public void cancelarReserva(Long reservaId) throws ReservaException {
        Optional<Reserva> reservaOpt = findById(reservaId);
        if (reservaOpt.isEmpty()) {
            throw new ReservaException("Reserva con ID " + reservaId + " no encontrada.");
        }

        Reserva reserva = reservaOpt.get();
        if (reserva.getCheckIn().isBefore(LocalDate.now().plusDays(1))) {
            throw new ReservaException("No se puede cancelar una reserva con menos de 24 horas de anticipación.");
        }

        entityManager.remove(reserva);
        LOGGER.info("Reserva cancelada: ID=" + reservaId);
    }

    @Override
    public BigDecimal calcularIngresosTotales(LocalDate inicio, LocalDate fin) {
        TypedQuery<BigDecimal> query = entityManager.createQuery(
                "SELECT COALESCE(SUM(r.precio), 0) FROM Reserva r " +
                        "WHERE r.checkIn >= :inicio AND r.checkOut <= :fin",
                BigDecimal.class);
        query.setParameter("inicio", inicio);
        query.setParameter("fin", fin);
        return query.getSingleResult();
    }
}
