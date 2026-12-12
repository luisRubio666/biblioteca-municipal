package cl.duoc.bibliotecamunicipal.repository;

import cl.duoc.bibliotecamunicipal.dao.PersistenciaException;
import cl.duoc.bibliotecamunicipal.dao.PrestamoDAO;
import cl.duoc.bibliotecamunicipal.dao.PrestamoJdbcDAO;
import cl.duoc.bibliotecamunicipal.dao.SocioDAO;
import cl.duoc.bibliotecamunicipal.dao.SocioJdbcDAO;
import cl.duoc.bibliotecamunicipal.model.Prestamo;
import cl.duoc.bibliotecamunicipal.model.Socio;

import java.util.List;

public class SocioRepository {

    private final SocioDAO socioDAO;
    private final PrestamoDAO prestamoDAO;

    public SocioRepository() {
        this.socioDAO = new SocioJdbcDAO();
        this.prestamoDAO = new PrestamoJdbcDAO();
    }

    public SocioRepository(SocioDAO socioDAO, PrestamoDAO prestamoDAO) {
        this.socioDAO = socioDAO;
        this.prestamoDAO = prestamoDAO;
    }

    public void registrarSocio(Socio socio) throws PersistenciaException {
        if (socio == null || socio.getRut() == null || socio.getRut().trim().isEmpty()) {
            throw new IllegalArgumentException("El socio y su RUT son obligatorios.");
        }
        if (socioDAO.buscarPorRut(socio.getRut()) != null) {
            throw new IllegalArgumentException("Ya existe un socio registrado con el RUT " + socio.getRut() + ".");
        }
        socioDAO.guardar(socio);
    }

    public Socio buscarPorRut(String rut) throws PersistenciaException {
        if (rut == null || rut.trim().isEmpty()) {
            return null;
        }
        return socioDAO.buscarPorRut(rut.trim());
    }

    public List<Socio> listarTodos() throws PersistenciaException {
        return socioDAO.listar();
    }

    public void actualizarSocio(Socio socio) throws PersistenciaException {
        if (socio == null || socio.getRut() == null || socio.getRut().trim().isEmpty()) {
            throw new IllegalArgumentException("El socio y su RUT son obligatorios.");
        }
        if (socioDAO.buscarPorRut(socio.getRut()) == null) {
            throw new IllegalArgumentException("No se encontró un socio con el RUT " + socio.getRut() + ".");
        }
        socioDAO.actualizar(socio);
    }

    public void eliminarSocio(String rut) throws PersistenciaException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar un RUT válido.");
        }
        if (socioDAO.buscarPorRut(rut) == null) {
            throw new IllegalArgumentException("No se encontró un socio con el RUT " + rut + ".");
        }

        List<Prestamo> prestamosSocio = prestamoDAO.buscarPorSocio(rut);
        for (Prestamo p : prestamosSocio) {
            if (!p.isEstadoFinal()) {
                throw new IllegalStateException("No se puede eliminar el socio porque tiene préstamos activos o pendientes.");
            }
        }

        // Eliminar sus préstamos ya devueltos para liberar la llave foránea en MySQL
        for (Prestamo p : prestamosSocio) {
            prestamoDAO.eliminar(p.getCodigo());
        }

        socioDAO.eliminar(rut);
    }
}