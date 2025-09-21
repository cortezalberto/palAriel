

// ===== CLASE PRINCIPAL =====

// 14. Main.java (Refactorizado)
package org.jcr;

import org.jcr.entidades.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    private static final Random RANDOM = new Random();
    private static final String PERSISTENCE_UNIT = "HotelPU";

    public static void main(String[] args) {
        LOGGER.info("=== INICIANDO SISTEMA DE GESTIÓN HOTELERA ===");

        EntityManagerFactory emf = null;
        try {
            emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
            Objects.requireNonNull(emf, "EntityManagerFactory no puede ser null");

            ejecutarPruebasCompletas(emf);

            LOGGER.info("=== SISTEMA EJECUTADO EXITOSAMENTE ===");

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error crítico en la aplicación", e);
            System.err.println("ERROR CRÍTICO: " + e.getMessage());
        } finally {
            if (emf != null && emf.isOpen()) {
                emf.close();
                LOGGER.info("EntityManagerFactory cerrado correctamente");
            }
        }
    }

    private static void ejecutarPruebasCompletas(EntityManagerFactory emf) {
        try (EntityManager em = emf.createEntityManager()) {
            Objects.requireNonNull(em, "EntityManager no puede ser null");

            ReservaManager reservaManager = new ReservaManager(em);

            // 1. Crear datos de prueba
            crearDatosDePrueba(em, reservaManager);

            // 2. Ejecutar consultas de verificación
            ejecutarConsultas(em, reservaManager);

            // 3. Probar actualizaciones
            probarActualizaciones(em);

            // 4. Probar validaciones
            probarValidaciones(em, reservaManager);

            // 5. Limpiar datos (opcional)
            // limpiarDatos(em);

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error durante la ejecución de pruebas", e);
            throw new RuntimeException("Fallo en las pruebas del sistema", e);
        }
    }

    private static void crearDatosDePrueba(EntityManager em, ReservaManager reservaManager) {
        try {
            em.getTransaction().begin();
            LOGGER.info("--- CREANDO DATOS DE PRUEBA ---");

            // Crear ciudades
            Ciudad mendoza = Ciudad.builder()
                    .nombre("Mendoza")
                    .build();
            em.persist(mendoza);

            Ciudad sanJuan = Ciudad.builder()
                    .nombre("San Juan")
                    .build();
            em.persist(sanJuan);

            // Crear hoteles
            Hotel hotelSolAndino = Hotel.builder()
                    .nombre("Sol Andino")
                    .ciudad(mendoza)
                    .build();
            mendoza.agregarHotel(hotelSolAndino);
            em.persist(hotelSolAndino);

            Hotel hotelCordillera = Hotel.builder()
                    .nombre("Cordillera Suites")
                    .ciudad(mendoza)
                    .build();
            mendoza.agregarHotel(hotelCordillera);
            em.persist(hotelCordillera);

            // Crear habitaciones
            Habitacion hab101 = Habitacion.builder()
                    .numero(101)
                    .tipo("Doble")
                    .hotel(hotelSolAndino)
                    .build();
            hotelSolAndino.agregarHabitacion(hab101);
            em.persist(hab101);

            Habitacion hab102 = Habitacion.builder()
                    .numero(102)
                    .tipo("Suite")
                    .hotel(hotelSolAndino)
                    .build();
            hotelSolAndino.agregarHabitacion(hab102);
            em.persist(hab102);

            // Crear clientes
            Cliente cliente1 = crearCliente(em, "Ana", "Gómez", ObraSocial.OSDE);
            Cliente cliente2 = crearCliente(em, "Carlos", "López", ObraSocial.PAMI);

            // Crear empleados
            crearEmpleado(em, "Juan", "Pérez", Cargos.ADMINISTRATIVO, hotelSolAndino);
            crearEmpleado(em, "María", "Rodríguez", Cargos.CONSERJE, hotelCordillera);

            em.getTransaction().commit();
            LOGGER.info("Datos básicos creados exitosamente");

            // Crear reservas en transacción separada
            em.getTransaction().begin();

            Reserva reserva1 = reservaManager.crearReserva(
                    cliente1, hab101,
                    LocalDate.now().plusDays(10),
                    LocalDate.now().plusDays(15),
                    new BigDecimal("250000.00")
            );

            Reserva reserva2 = reservaManager.crearReserva(
                    cliente2, hab102,
                    LocalDate.now().plusDays(20),
                    LocalDate.now().plusDays(25),
                    new BigDecimal("350000.00")
            );

            em.getTransaction().commit();
            LOGGER.info("Reservas creadas exitosamente");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
                LOGGER.log(Level.SEVERE, "Transacción rollback debido a error", e);
            }
            throw new RuntimeException("Error creando datos de prueba", e);
        }
    }

    private static Cliente crearCliente(EntityManager em, String nombre,
                                        String apellido, ObraSocial obraSocial) {

        Pasaporte pasaporte = Pasaporte.builder()
                .numero(generarNumeroPasaporte())
                .build();

        Cliente cliente = Cliente.builder()
                .nombre(nombre)
                .apellido(apellido)
                .pasaporte(pasaporte)
                .obraSocial(obraSocial)
                .build();

        em.persist(cliente);
        LOGGER.info("Cliente creado: " + cliente.getNombreCompleto());
        return cliente;
    }

    private static Empleado crearEmpleado(EntityManager em, String nombre,
                                          String apellido, Cargos cargo, Hotel hotel) {

        Legajo legajo = Legajo.builder()
                .numero(generarNumeroLegajo())
                .build();

        Empleado empleado = Empleado.builder()
                .nombre(nombre)
                .apellido(apellido)
                .cargo(cargo)
                .legajo(legajo)
                .hotel(hotel)
                .build();

        em.persist(empleado);
        hotel.agregarEmpleado(empleado);
        LOGGER.info("Empleado creado: " + empleado.getNombreCompleto() + " - " + cargo.getDescripcion());
        return empleado;
    }

    private static void ejecutarConsultas(EntityManager em, ReservaManager reservaManager) {
        LOGGER.info("--- EJECUTANDO CONSULTAS DE VERIFICACIÓN ---");

        // Consultar ciudades
        TypedQuery<Ciudad> ciudadQuery = em.createQuery("SELECT c FROM Ciudad c ORDER BY c.nombre", Ciudad.class);
        List<Ciudad> ciudades = ciudadQuery.getResultList();
        LOGGER.info("Ciudades encontradas: " + ciudades.size());
        ciudades.forEach(c -> LOGGER.info("Ciudad: " + c.getNombre() + " (ID: " + c.getId() + ")"));

        // Consultar hoteles por ciudad
        if (!ciudades.isEmpty()) {
            Ciudad mendoza = ciudades.stream()
                    .filter(c -> "Mendoza".equals(c.getNombre()))
                    .findFirst()

                    .orElse(null);

            if (mendoza != null) {
                TypedQuery<Hotel> hotelQuery = em.createQuery(
                        "SELECT h FROM Hotel h WHERE h.ciudad = :ciudad ORDER BY h.nombre", Hotel.class);
                hotelQuery.setParameter("ciudad", mendoza);
                List<Hotel> hoteles = hotelQuery.getResultList();
                LOGGER.info("Hoteles en Mendoza: " + hoteles.size());
                hoteles.forEach(h -> LOGGER.info("Hotel: " + h.getNombre() + " - Habitaciones: " + h.getHabitaciones().size()));
            }
        }

        // Consultar clientes
        TypedQuery<Cliente> clienteQuery = em.createQuery("SELECT c FROM Cliente c ORDER BY c.apellido", Cliente.class);
        List<Cliente> clientes = clienteQuery.getResultList();
        LOGGER.info("Clientes registrados: " + clientes.size());
        clientes.forEach(c -> LOGGER.info("Cliente: " + c.getNombreCompleto() + " - Obra Social: " + c.getObraSocial().getDescripcion()));

        // Consultar reservas
        if (!clientes.isEmpty()) {
            Cliente primerCliente = clientes.get(0);
            List<Reserva> reservasCliente = reservaManager.getReservasPorCliente(primerCliente);
            LOGGER.info("Reservas del cliente " + primerCliente.getNombreCompleto() + ": " + reservasCliente.size());
            reservasCliente.forEach(r -> LOGGER.info("Reserva: Habitación " + r.getHabitacion().getNumero() +
                    " del " + r.getCheckIn() + " al " + r.getCheckOut() + " - Precio: $" + r.getPrecio()));
        }

        // Verificar disponibilidad de habitaciones
        TypedQuery<Habitacion> habitacionQuery = em.createQuery("SELECT h FROM Habitacion h", Habitacion.class);
        List<Habitacion> habitaciones = habitacionQuery.getResultList();
        if (!habitaciones.isEmpty()) {
            Habitacion primeraHabitacion = habitaciones.get(0);
            boolean disponible = reservaManager.isHabitacionDisponible(
                    primeraHabitacion,
                    LocalDate.now().plusDays(30),
                    LocalDate.now().plusDays(35)
            );
            LOGGER.info("Habitación " + primeraHabitacion.getNumero() + " disponible para fechas futuras: " + disponible);
        }

        // Calcular ingresos totales
        BigDecimal ingresos = reservaManager.calcularIngresosTotales(
                LocalDate.now().minusDays(30),
                LocalDate.now().plusDays(60)
        );
        LOGGER.info("Ingresos totales proyectados: $" + ingresos);
    }

    private static void probarActualizaciones(EntityManager em) {
        try {
            LOGGER.info("--- PROBANDO ACTUALIZACIONES ---");

            em.getTransaction().begin();

            // Buscar un hotel para actualizar
            TypedQuery<Hotel> hotelQuery = em.createQuery("SELECT h FROM Hotel h WHERE h.nombre = :nombre", Hotel.class);
            hotelQuery.setParameter("nombre", "Sol Andino");
            List<Hotel> hoteles = hotelQuery.getResultList();

            if (!hoteles.isEmpty()) {
                Hotel hotel = hoteles.get(0);
                String nombreOriginal = hotel.getNombre();
                hotel.setNombre("Grand Sol Andino Resort");
                em.merge(hotel);

                em.getTransaction().commit();
                LOGGER.info("Hotel actualizado: '" + nombreOriginal + "' -> '" + hotel.getNombre() + "'");

                // Verificar actualización
                Hotel hotelActualizado = em.find(Hotel.class, hotel.getId());
                LOGGER.info("Verificación - Nombre actual: " + hotelActualizado.getNombre());
            } else {
                em.getTransaction().rollback();
                LOGGER.warning("No se encontró hotel para actualizar");
            }

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            LOGGER.log(Level.SEVERE, "Error durante actualización", e);
        }
    }

    private static void probarValidaciones(EntityManager em, ReservaManager reservaManager) {
        LOGGER.info("--- PROBANDO VALIDACIONES ---");

        try {
            // Buscar cliente y habitación para pruebas
            TypedQuery<Cliente> clienteQuery = em.createQuery("SELECT c FROM Cliente c", Cliente.class);
            TypedQuery<Habitacion> habitacionQuery = em.createQuery("SELECT h FROM Habitacion h", Habitacion.class);

            List<Cliente> clientes = clienteQuery.getResultList();
            List<Habitacion> habitaciones = habitacionQuery.getResultList();

            if (!clientes.isEmpty() && !habitaciones.isEmpty()) {
                Cliente cliente = clientes.get(0);
                Habitacion habitacion = habitaciones.get(0);

                // Probar reserva con fechas inválidas
                try {
                    em.getTransaction().begin();
                    reservaManager.crearReserva(
                            cliente, habitacion,
                            LocalDate.now().plusDays(15),  // Check-in después de check-out
                            LocalDate.now().plusDays(10),  // Check-out antes de check-in
                            new BigDecimal("100000.00")
                    );
                    em.getTransaction().commit();
                    LOGGER.warning("ERROR: Se permitió crear reserva con fechas inválidas");
                } catch (ReservaException e) {
                    if (em.getTransaction().isActive()) {
                        em.getTransaction().rollback();
                    }
                    LOGGER.info("CORRECTO: Validación de fechas funcionó - " + e.getMessage());
                }

                // Probar reserva con precio negativo
                try {
                    em.getTransaction().begin();
                    reservaManager.crearReserva(
                            cliente, habitacion,
                            LocalDate.now().plusDays(40),
                            LocalDate.now().plusDays(45),
                            new BigDecimal("-100.00")  // Precio negativo
                    );
                    em.getTransaction().commit();
                    LOGGER.warning("ERROR: Se permitió crear reserva con precio negativo");
                } catch (ReservaException e) {
                    if (em.getTransaction().isActive()) {
                        em.getTransaction().rollback();
                    }
                    LOGGER.info("CORRECTO: Validación de precio funcionó - " + e.getMessage());
                }

                // Probar conflicto de disponibilidad
                try {
                    em.getTransaction().begin();

                    // Primera reserva
                    LocalDate checkIn = LocalDate.now().plusDays(50);
                    LocalDate checkOut = LocalDate.now().plusDays(55);

                    reservaManager.crearReserva(cliente, habitacion, checkIn, checkOut, new BigDecimal("200000.00"));

                    // Segunda reserva con fechas que se superponen
                    if (clientes.size() > 1) {
                        Cliente otroCliente = clientes.get(1);
                        reservaManager.crearReserva(
                                otroCliente, habitacion,
                                checkIn.plusDays(2),  // Se superpone con la primera reserva
                                checkOut.plusDays(2),
                                new BigDecimal("200000.00")
                        );
                    }

                    em.getTransaction().commit();
                    LOGGER.warning("ERROR: Se permitieron reservas superpuestas");
                } catch (ReservaException e) {
                    if (em.getTransaction().isActive()) {
                        em.getTransaction().rollback();
                    }
                    LOGGER.info("CORRECTO: Validación de disponibilidad funcionó - " + e.getMessage());
                }

                // Probar cancelación de reserva
                try {
                    em.getTransaction().begin();

                    // Crear una reserva para cancelar
                    Reserva reservaParaCancelar = reservaManager.crearReserva(
                            cliente, habitacion,
                            LocalDate.now().plusDays(60),
                            LocalDate.now().plusDays(65),
                            new BigDecimal("150000.00")
                    );

                    em.getTransaction().commit();
                    LOGGER.info("Reserva creada para cancelación: ID=" + reservaParaCancelar.getId());

                    // Intentar cancelar la reserva
                    em.getTransaction().begin();
                    reservaManager.cancelarReserva(reservaParaCancelar.getId());
                    em.getTransaction().commit();

                    LOGGER.info("CORRECTO: Reserva cancelada exitosamente");

                } catch (ReservaException e) {
                    if (em.getTransaction().isActive()) {
                        em.getTransaction().rollback();
                    }
                    LOGGER.info("Error al cancelar reserva: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error durante pruebas de validación", e);
        }
    }

    private static void probarOperacionesAvanzadas(EntityManager em, ReservaManager reservaManager) {
        LOGGER.info("--- PROBANDO OPERACIONES AVANZADAS ---");

        try {
            // Probar consultas complejas con JOIN
            TypedQuery<Object[]> queryCompleja = em.createQuery(
                    "SELECT h.nombre, c.nombre, COUNT(r) as totalReservas, SUM(r.precio) as ingresoTotal " +
                            "FROM Hotel h " +
                            "JOIN h.ciudad c " +
                            "LEFT JOIN h.habitaciones hab " +
                            "LEFT JOIN hab.reservas r " +
                            "GROUP BY h.id, h.nombre, c.nombre " +
                            "ORDER BY ingresoTotal DESC", Object[].class);

            List<Object[]> resultados = queryCompleja.getResultList();
            LOGGER.info("=== REPORTE DE HOTELES ===");
            for (Object[] fila : resultados) {
                String nombreHotel = (String) fila[0];
                String nombreCiudad = (String) fila[1];
                Long totalReservas = (Long) fila[2];
                BigDecimal ingresoTotal = (BigDecimal) fila[3];

                LOGGER.info("Hotel: " + nombreHotel +
                        " | Ciudad: " + nombreCiudad +
                        " | Reservas: " + (totalReservas != null ? totalReservas : 0) +
                        " | Ingresos: $" + (ingresoTotal != null ? ingresoTotal : BigDecimal.ZERO));
            }

            // Probar consulta de habitaciones más demandadas
            TypedQuery<Object[]> queryHabitacionesPopulares = em.createQuery(
                    "SELECT h.numero, h.tipo, ho.nombre, COUNT(r) as totalReservas " +
                            "FROM Habitacion h " +
                            "JOIN h.hotel ho " +
                            "LEFT JOIN h.reservas r " +
                            "GROUP BY h.id, h.numero, h.tipo, ho.nombre " +
                            "ORDER BY totalReservas DESC", Object[].class);

            List<Object[]> habitacionesPopulares = queryHabitacionesPopulares.getResultList();
            LOGGER.info("=== HABITACIONES MÁS DEMANDADAS ===");
            for (Object[] fila : habitacionesPopulares) {
                Integer numero = (Integer) fila[0];
                String tipo = (String) fila[1];
                String hotel = (String) fila[2];
                Long totalReservas = (Long) fila[3];

                LOGGER.info("Habitación: " + numero +
                        " | Tipo: " + tipo +
                        " | Hotel: " + hotel +
                        " | Total Reservas: " + (totalReservas != null ? totalReservas : 0));
            }

            // Probar consulta de clientes frecuentes
            TypedQuery<Object[]> queryClientesFrecuentes = em.createQuery(
                    "SELECT c.nombre, c.apellido, c.obraSocial, COUNT(r) as totalReservas, SUM(r.precio) as gastoTotal " +
                            "FROM Cliente c " +
                            "LEFT JOIN c.reservas r " +
                            "GROUP BY c.id, c.nombre, c.apellido, c.obraSocial " +
                            "HAVING COUNT(r) > 0 " +
                            "ORDER BY totalReservas DESC, gastoTotal DESC", Object[].class);

            List<Object[]> clientesFrecuentes = queryClientesFrecuentes.getResultList();
            LOGGER.info("=== CLIENTES FRECUENTES ===");
            for (Object[] fila : clientesFrecuentes) {
                String nombre = (String) fila[0];
                String apellido = (String) fila[1];
                ObraSocial obraSocial = (ObraSocial) fila[2];
                Long totalReservas = (Long) fila[3];
                BigDecimal gastoTotal = (BigDecimal) fila[4];

                LOGGER.info("Cliente: " + nombre + " " + apellido +
                        " | Obra Social: " + obraSocial.getDescripcion() +
                        " | Reservas: " + totalReservas +
                        " | Gasto Total: $" + gastoTotal);
            }

            // Probar estadísticas por período
            LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
            LocalDate finMes = inicioMes.plusMonths(1).minusDays(1);

            BigDecimal ingresosMes = reservaManager.calcularIngresosTotales(inicioMes, finMes);
            LOGGER.info("=== ESTADÍSTICAS DEL MES ===");
            LOGGER.info("Período: " + inicioMes + " a " + finMes);
            LOGGER.info("Ingresos del mes: $" + ingresosMes);

            // Probar búsqueda de reservas por fechas
            LocalDate fechaInicio = LocalDate.now();
            LocalDate fechaFin = LocalDate.now().plusDays(90);

            List<Reserva> reservasEnPeriodo = reservaManager.getReservasEntreFechas(fechaInicio, fechaFin);
            LOGGER.info("Reservas encontradas en el período " + fechaInicio + " a " + fechaFin + ": " + reservasEnPeriodo.size());

            for (Reserva reserva : reservasEnPeriodo) {
                LOGGER.info("  - Reserva ID=" + reserva.getId() +
                        ", Cliente=" + reserva.getCliente().getNombreCompleto() +
                        ", Habitación=" + reserva.getHabitacion().getNumero() +
                        ", Fechas=" + reserva.getCheckIn() + " a " + reserva.getCheckOut() +
                        ", Días=" + reserva.getDiasEstadia() +
                        ", Precio=$" + reserva.getPrecio());
            }

        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error durante operaciones avanzadas", e);
        }
    }

    private static void probarIntegridadReferencial(EntityManager em) {
        LOGGER.info("--- PROBANDO INTEGRIDAD REFERENCIAL ---");

        try {
            // Crear datos adicionales para probar eliminación
            em.getTransaction().begin();

            Ciudad ciudadPrueba = Ciudad.builder()
                    .nombre("Ciudad de Prueba")
                    .build();
            em.persist(ciudadPrueba);

            Hotel hotelPrueba = Hotel.builder()
                    .nombre("Hotel de Prueba")
                    .ciudad(ciudadPrueba)
                    .build();
            ciudadPrueba.agregarHotel(hotelPrueba);
            em.persist(hotelPrueba);

            Habitacion habitacionPrueba = Habitacion.builder()
                    .numero(999)
                    .tipo("Prueba")
                    .hotel(hotelPrueba)
                    .build();
            hotelPrueba.agregarHabitacion(habitacionPrueba);
            em.persist(habitacionPrueba);

            em.getTransaction().commit();
            LOGGER.info("Datos de prueba creados para eliminación");

            // Contar entidades antes de eliminar
            Long hotelesAntes = em.createQuery("SELECT COUNT(h) FROM Hotel h WHERE h.ciudad = :ciudad", Long.class)
                    .setParameter("ciudad", ciudadPrueba)
                    .getSingleResult();

            Long habitacionesAntes = em.createQuery(
                            "SELECT COUNT(hab) FROM Habitacion hab WHERE hab.hotel.ciudad = :ciudad", Long.class)
                    .setParameter("ciudad", ciudadPrueba)
                    .getSingleResult();

            LOGGER.info("Antes de eliminar - Hoteles: " + hotelesAntes + ", Habitaciones: " + habitacionesAntes);

            // Eliminar la ciudad (debe eliminar en cascada)
            em.getTransaction().begin();
            Ciudad ciudadParaEliminar = em.find(Ciudad.class, ciudadPrueba.getId());
            if (ciudadParaEliminar != null) {
                em.remove(ciudadParaEliminar);
            }
            em.getTransaction().commit();

            LOGGER.info("Ciudad eliminada. Verificando eliminación en cascada...");

            // Verificar que se eliminaron las entidades relacionadas
            Long hotelesRestantes = em.createQuery(
                            "SELECT COUNT(h) FROM Hotel h WHERE h.nombre = :nombre", Long.class)
                    .setParameter("nombre", "Hotel de Prueba")
                    .getSingleResult();

            Long habitacionesRestantes = em.createQuery(
                            "SELECT COUNT(hab) FROM Habitacion hab WHERE hab.numero = :numero", Long.class)
                    .setParameter("numero", 999)
                    .getSingleResult();

            LOGGER.info("Después de eliminar - Hoteles restantes: " + hotelesRestantes +
                    ", Habitaciones restantes: " + habitacionesRestantes);

            if (hotelesRestantes == 0 && habitacionesRestantes == 0) {
                LOGGER.info("CORRECTO: Eliminación en cascada funcionó correctamente");
            } else {
                LOGGER.warning("ERROR: La eliminación en cascada no funcionó como se esperaba");
            }

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            LOGGER.log(Level.SEVERE, "Error durante prueba de integridad referencial", e);
        }
    }

    private static void mostrarResumenFinal(EntityManager em) {
        LOGGER.info("=== RESUMEN FINAL DEL SISTEMA ===");

        try {
            // Contar entidades finales
            Long totalCiudades = em.createQuery("SELECT COUNT(c) FROM Ciudad c", Long.class).getSingleResult();
            Long totalHoteles = em.createQuery("SELECT COUNT(h) FROM Hotel h", Long.class).getSingleResult();
            Long totalHabitaciones = em.createQuery("SELECT COUNT(hab) FROM Habitacion hab", Long.class).getSingleResult();
            Long totalClientes = em.createQuery("SELECT COUNT(c) FROM Cliente c", Long.class).getSingleResult();
            Long totalEmpleados = em.createQuery("SELECT COUNT(e) FROM Empleado e", Long.class).getSingleResult();
            Long totalReservas = em.createQuery("SELECT COUNT(r) FROM Reserva r", Long.class).getSingleResult();

            LOGGER.info("Estado final de la base de datos:");
            LOGGER.info("  - Ciudades: " + totalCiudades);
            LOGGER.info("  - Hoteles: " + totalHoteles);
            LOGGER.info("  - Habitaciones: " + totalHabitaciones);
            LOGGER.info("  - Clientes: " + totalClientes);
            LOGGER.info("  - Empleados: " + totalEmpleados);
            LOGGER.info("  - Reservas: " + totalReservas);

            // Calcular ingresos totales
            BigDecimal ingresosTotales = em.createQuery(
                            "SELECT COALESCE(SUM(r.precio), 0) FROM Reserva r", BigDecimal.class)
                    .getSingleResult();
            LOGGER.info("  - Ingresos totales: $" + ingresosTotales);

            // Mostrar reservas futuras
            Long reservasFuturas = em.createQuery(
                            "SELECT COUNT(r) FROM Reserva r WHERE r.checkIn > CURRENT_DATE", Long.class)
                    .getSingleResult();
            LOGGER.info("  - Reservas futuras: " + reservasFuturas);

            // Mostrar distribución de empleados por cargo
            TypedQuery<Object[]> cargoQuery = em.createQuery(
                    "SELECT e.cargo, COUNT(e) FROM Empleado e GROUP BY e.cargo ORDER BY e.cargo", Object[].class);
            List<Object[]> distribucionCargos = cargoQuery.getResultList();

            LOGGER.info("Distribución de empleados por cargo:");
            for (Object[] fila : distribucionCargos) {
                Cargos cargo = (Cargos) fila[0];
                Long cantidad = (Long) fila[1];
                LOGGER.info("  - " + cargo.getDescripcion() + ": " + cantidad);
            }

            // Mostrar distribución de clientes por obra social
            TypedQuery<Object[]> obraSocialQuery = em.createQuery(
                    "SELECT c.obraSocial, COUNT(c) FROM Cliente c GROUP BY c.obraSocial ORDER BY c.obraSocial", Object[].class);
            List<Object[]> distribucionObraSocial = obraSocialQuery.getResultList();

            LOGGER.info("Distribución de clientes por obra social:");
            for (Object[] fila : distribucionObraSocial) {
                ObraSocial obraSocial = (ObraSocial) fila[0];
                Long cantidad = (Long) fila[1];
                LOGGER.info("  - " + obraSocial.getDescripcion() + ": " + cantidad);
            }

            LOGGER.info("=== FIN DE PRUEBAS COMPLETAS ===");

        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error generando resumen final", e);
        }
    }

    private static String generarNumeroPasaporte() {
        return "AR-" + String.format("%06d", RANDOM.nextInt(1000000));
    }

    private static String generarNumeroLegajo() {
        return String.format("%04d", RANDOM.nextInt(10000));
    }

    // Método opcional para limpiar datos de prueba
    private static void limpiarDatos(EntityManager em) {
        try {
            LOGGER.info("--- LIMPIANDO DATOS DE PRUEBA ---");

            em.getTransaction().begin();

            // Eliminar en orden correcto (debido a las relaciones)
            em.createQuery("DELETE FROM Reserva").executeUpdate();
            em.createQuery("DELETE FROM Empleado").executeUpdate();
            em.createQuery("DELETE FROM Cliente").executeUpdate();
            em.createQuery("DELETE FROM Habitacion").executeUpdate();
            em.createQuery("DELETE FROM Hotel").executeUpdate();
            em.createQuery("DELETE FROM Ciudad").executeUpdate();
            em.createQuery("DELETE FROM Legajo").executeUpdate();
            em.createQuery("DELETE FROM Pasaporte").executeUpdate();

            em.getTransaction().commit();
            LOGGER.info("Datos de prueba eliminados correctamente");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            LOGGER.log(Level.SEVERE, "Error durante limpieza de datos", e);
        }
    }
}