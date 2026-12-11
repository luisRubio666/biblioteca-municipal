package cl.duoc.bibliotecamunicipal.repository;

import cl.duoc.bibliotecamunicipal.dao.PersistenciaException;
import cl.duoc.bibliotecamunicipal.dao.PrestamoDAO;
import cl.duoc.bibliotecamunicipal.dao.PrestamoJdbcDAO;
import cl.duoc.bibliotecamunicipal.model.Prestamo;
import cl.duoc.bibliotecamunicipal.model.PrestamoLibro;
import cl.duoc.bibliotecamunicipal.model.PrestamoRevista;
import cl.duoc.bibliotecamunicipal.model.PrestamoTesis;
import cl.duoc.bibliotecamunicipal.model.Renovable;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class PrestamoRepository {

    private final PrestamoDAO prestamoDAO;

    public PrestamoRepository() {
        this.prestamoDAO = new PrestamoJdbcDAO();
    }

    public PrestamoRepository(PrestamoDAO prestamoDAO) {
        this.prestamoDAO = prestamoDAO;
    }

    public void registrarPrestamo(Prestamo prestamo) throws PersistenciaException {
        if (prestamo == null || prestamo.getCodigo() == null || prestamo.getCodigo().trim().isEmpty()) {
            throw new IllegalArgumentException("El préstamo y su código son obligatorios.");
        }
        if (prestamo.getSocio() == null) {
            throw new IllegalArgumentException("El préstamo debe tener un socio asociado.");
        }
        if (prestamoDAO.buscarPorCodigo(prestamo.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un préstamo con el código " + prestamo.getCodigo() + ".");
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
        return prestamoDAO.listar();
    }

    public List<Prestamo> buscarPorSocio(String rut) throws PersistenciaException {
        if (rut == null || rut.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return prestamoDAO.buscarPorSocio(rut.trim());
    }

    public void actualizarPrestamo(Prestamo prestamo) throws PersistenciaException {
        if (prestamo == null || prestamo.getCodigo() == null || prestamo.getCodigo().trim().isEmpty()) {
            throw new IllegalArgumentException("El préstamo y su código son obligatorios.");
        }
        if (prestamoDAO.buscarPorCodigo(prestamo.getCodigo()) == null) {
            throw new IllegalArgumentException("No se encontró un préstamo con el código " + prestamo.getCodigo() + ".");
        }
        prestamoDAO.actualizar(prestamo);
    }

    public void eliminarPrestamo(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar un código válido.");
        }
        if (prestamoDAO.buscarPorCodigo(codigo) == null) {
            throw new IllegalArgumentException("No se encontró un préstamo con el código " + codigo + ".");
        }
        prestamoDAO.eliminar(codigo);
    }

    // --- Lógica de negocio y polimorfismo ---

    public void avanzarEstado(String codigo) throws PersistenciaException {
        Prestamo prestamo = buscarPorCodigo(codigo);
        if (prestamo == null) {
            throw new IllegalArgumentException("No se encontró el préstamo con código " + codigo + ".");
        }
        prestamo.avanzarEstado();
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
            throw new IllegalStateException("Solo se pueden renovar préstamos en estado 'Prestado'.");
        }
        if (!(prestamo instanceof Renovable)) {
            throw new UnsupportedOperationException(
                    "Los préstamos de tipo " + prestamo.getTipo() + " no admiten renovación."
            );
        }

        Renovable renovable = (Renovable) prestamo;
        if (renovable.getRenovacionesRestantes() <= 0) {
            throw new IllegalStateException("El préstamo ya alcanzó el máximo de renovaciones permitidas.");
        }

        renovable.renovar();
        prestamoDAO.actualizar(prestamo);
    }

    public List<Prestamo> filtrarPorTipo(String tipo) throws PersistenciaException {
        if (tipo == null || tipo.trim().isEmpty() || "Todos".equalsIgnoreCase(tipo)) {
            return listarTodos();
        }
        return listarTodos().stream()
                .filter(p -> p.getTipo().equalsIgnoreCase(tipo.trim()))
                .collect(Collectors.toList());
    }

    public List<Prestamo> filtrarPorEstado(String estado) throws PersistenciaException {
        if (estado == null || estado.trim().isEmpty() || "Todos".equalsIgnoreCase(estado)) {
            return listarTodos();
        }
        return listarTodos().stream()
                .filter(p -> p.getEstado().equalsIgnoreCase(estado.trim()))
                .collect(Collectors.toList());
    }

    public List<PrestamoLibro> listarLibros() throws PersistenciaException {
        return listarTodos().stream()
                .filter(p -> p instanceof PrestamoLibro)
                .map(p -> (PrestamoLibro) p)
                .collect(Collectors.toList());
    }

    public List<PrestamoRevista> listarRevistas() throws PersistenciaException {
        return listarTodos().stream()
                .filter(p -> p instanceof PrestamoRevista)
                .map(p -> (PrestamoRevista) p)
                .collect(Collectors.toList());
    }

    public List<PrestamoTesis> listarTesis() throws PersistenciaException {
        return listarTodos().stream()
                .filter(p -> p instanceof PrestamoTesis)
                .map(p -> (PrestamoTesis) p)
                .collect(Collectors.toList());
    }
}