package cl.duoc.bibliotecamunicipal.repository;

import cl.duoc.bibliotecamunicipal.dao.PersistenciaException;
import cl.duoc.bibliotecamunicipal.dao.PrestamoDAO;
import cl.duoc.bibliotecamunicipal.model.Prestamo;
import cl.duoc.bibliotecamunicipal.model.PrestamoLibro;
import cl.duoc.bibliotecamunicipal.model.PrestamoRevista;
import cl.duoc.bibliotecamunicipal.model.Renovable;

import java.util.Collections;
import java.util.List;

public class PrestamoRepository {

    // --- Reglas de negocio ---
    public static final int MAX_PRESTAMOS_POR_SOCIO = 5;        // R2
    public static final int CAPACIDAD_LIBROS = 20;              // R3
    public static final int CAPACIDAD_REVISTAS = 10;            // R3
    public static final int CAPACIDAD_TESIS = 5;                // R3
    public static final int DESCUENTO_DESDE_PRESTAMOS = 3;      // R4
    public static final double PORCENTAJE_DESCUENTO = 10.0;     // R4

    private final PrestamoDAO prestamoDAO;

    public PrestamoRepository(PrestamoDAO prestamoDAO) {
        if (prestamoDAO == null) {
            throw new IllegalArgumentException("El DAO de préstamos no puede ser nulo.");
        }
        this.prestamoDAO = prestamoDAO;
    }

    // --- Operaciones básicas ---

    public void registrarPrestamo(Prestamo prestamo) throws PersistenciaException {
        if (prestamo == null) {
            throw new IllegalArgumentException("El préstamo es obligatorio.");
        }
        if (prestamo.getSocio() == null || prestamo.getSocio().getRut() == null) {
            throw new IllegalArgumentException("El socio del préstamo es obligatorio.");
        }
        if (prestamo.getDiasPrestamo() < 1 || prestamo.getDiasPrestamo() > Prestamo.DIAS_INICIALES_MAXIMOS) {
            throw new IllegalArgumentException("Los días de préstamo deben estar entre 1 y "
                    + Prestamo.DIAS_INICIALES_MAXIMOS + ".");
        }
        if (prestamoDAO.buscarPorCodigo(prestamo.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un préstamo con el código "
                    + prestamo.getCodigo() + ".");
        }

        List<Prestamo> existentes = listarTodos();

        // R2: límite de préstamos por socio (cuenta todos, sin importar su estado)
        if (contarPorSocio(prestamo.getSocio().getRut(), existentes) >= MAX_PRESTAMOS_POR_SOCIO) {
            throw new IllegalStateException("El socio ya tiene " + MAX_PRESTAMOS_POR_SOCIO
                    + " préstamos registrados; no se puede registrar otro.");
        }

        // R3: capacidad por tipo (no cuenta los devueltos)
        int capacidad = capacidadDelTipo(prestamo.getTipo());
        if (contarActivosPorTipo(prestamo.getTipo(), existentes) >= capacidad) {
            throw new IllegalStateException("Se alcanzó la capacidad de préstamos de tipo "
                    + prestamo.getTipo() + " (" + capacidad + ").");
        }

        prestamoDAO.guardar(prestamo);
    }

    public Prestamo buscarPorCodigo(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        return prestamoDAO.buscarPorCodigo(codigo.trim());
    }

    public List<Prestamo> listarTodos() throws PersistenciaException {
        List<Prestamo> lista = prestamoDAO.listar();
        return lista != null ? lista : Collections.emptyList();
    }

    public List<Prestamo> buscarPorSocio(String rut) throws PersistenciaException {
        if (rut == null || rut.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return prestamoDAO.buscarPorSocio(rut.trim());
    }

    public void actualizarPrestamo(Prestamo prestamo) throws PersistenciaException {
        if (prestamo == null) {
            throw new IllegalArgumentException("El préstamo es obligatorio.");
        }
        Prestamo existente = prestamoDAO.buscarPorCodigo(prestamo.getCodigo());
        if (existente == null) {
            throw new IllegalArgumentException("No se encontró un préstamo con el código "
                    + prestamo.getCodigo() + ".");
        }
        // R1: un préstamo devuelto no se edita
        if (existente.isEstadoFinal()) {
            throw new IllegalStateException("Un préstamo devuelto no puede editarse ni eliminarse.");
        }
        prestamoDAO.actualizar(prestamo);
    }

    public void eliminarPrestamo(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar un código válido.");
        }
        Prestamo existente = prestamoDAO.buscarPorCodigo(codigo.trim());
        if (existente == null) {
            throw new IllegalArgumentException("No se encontró un préstamo con el código " + codigo + ".");
        }
        // R1: un préstamo devuelto no se elimina
        if (existente.isEstadoFinal()) {
            throw new IllegalStateException("Un préstamo devuelto no puede editarse ni eliminarse.");
        }
        prestamoDAO.eliminar(existente.getCodigo());
    }

    // --- Cambios de estado y renovación ---

    public void avanzarEstado(String codigo) throws PersistenciaException {
        Prestamo prestamo = buscarPorCodigo(codigo);
        if (prestamo == null) {
            throw new IllegalArgumentException("No se encontró el préstamo con código " + codigo + ".");
        }
        prestamo.avanzarEstado();          // R1: lanza IllegalStateException si ya está devuelto
        prestamoDAO.actualizar(prestamo);
    }

    public void renovarPrestamo(String codigo) throws PersistenciaException {
        Prestamo prestamo = buscarPorCodigo(codigo);
        if (prestamo == null) {
            throw new IllegalArgumentException("No se encontró el préstamo con código " + codigo + ".");
        }
        if (prestamo.isEstadoFinal()) {
            throw new IllegalStateException("No se puede renovar un préstamo que ya fue devuelto.");
        }
        if (!"Prestado".equalsIgnoreCase(prestamo.getEstado())) {
            throw new IllegalStateException("Solo se pueden renovar préstamos en estado Prestado.");
        }
        if (!(prestamo instanceof Renovable)) {
            throw new IllegalStateException("Los préstamos de tipo " + prestamo.getTipo()
                    + " no admiten renovación.");
        }

        Renovable renovable = (Renovable) prestamo;
        renovable.renovar();               // el modelo valida el máximo de renovaciones
        prestamoDAO.actualizar(prestamo);
    }

    // --- Costos (R4) ---

    public int contarPorSocio(String rut, List<Prestamo> prestamos) {
        if (rut == null || prestamos == null) {
            return 0;
        }
        int total = 0;
        for (Prestamo p : prestamos) {
            if (p.getSocio() != null && p.getSocio().getRut() != null
                    && p.getSocio().getRut().trim().equalsIgnoreCase(rut.trim())) {
                total++;
            }
        }
        return total;
    }

    public double obtenerCosto(Prestamo prestamo, List<Prestamo> prestamos) {
        if (prestamo == null) {
            return 0.0;
        }
        String rut = (prestamo.getSocio() != null) ? prestamo.getSocio().getRut() : null;
        if (contarPorSocio(rut, prestamos) >= DESCUENTO_DESDE_PRESTAMOS) {
            return prestamo.calcularCosto(PORCENTAJE_DESCUENTO);
        }
        return prestamo.calcularCosto();
    }

    public double obtenerTotal(Prestamo prestamo, List<Prestamo> prestamos) {
        if (prestamo == null) {
            return 0.0;
        }
        return obtenerCosto(prestamo, prestamos) + prestamo.calcularMulta();
    }

    // --- Apoyo para R3 ---

    private int contarActivosPorTipo(String tipo, List<Prestamo> prestamos) {
        if (tipo == null || prestamos == null) {
            return 0;
        }
        int total = 0;
        for (Prestamo p : prestamos) {
            if (tipo.equalsIgnoreCase(p.getTipo()) && !p.isEstadoFinal()) {
                total++;
            }
        }
        return total;
    }

    private int capacidadDelTipo(String tipo) {
        if (PrestamoLibro.TIPO.equalsIgnoreCase(tipo)) {
            return CAPACIDAD_LIBROS;
        }
        if (PrestamoRevista.TIPO.equalsIgnoreCase(tipo)) {
            return CAPACIDAD_REVISTAS;
        }
        return CAPACIDAD_TESIS;
    }
}