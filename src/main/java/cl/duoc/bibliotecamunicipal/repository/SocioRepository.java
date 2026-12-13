package cl.duoc.bibliotecamunicipal.repository;

import cl.duoc.bibliotecamunicipal.dao.*;
import cl.duoc.bibliotecamunicipal.model.*;

import java.util.List;

public class SocioRepository {

    private final SocioDAO socioDAO;
    private final PrestamoDAO prestamoDAO;

    public SocioRepository() {
        this.socioDAO = new SocioJdbcDAO();
        this.prestamoDAO = new PrestamoJdbcDAO();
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
        for (Prestamo p : prestamosSocio) {
            prestamoDAO.eliminar(p.getCodigo());
        }

        socioDAO.eliminar(rut);
    }
}