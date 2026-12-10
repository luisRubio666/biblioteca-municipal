package cl.duoc.bibliotecamunicipal.dao;
import cl.duoc.bibliotecamunicipal.model.Prestamo;
import java.util.List;

public interface PrestamoDAO {
    void guardar(Prestamo prestamo)
            throws PersistenciaException;

    Prestamo buscarPorCodigo(String codigo)
            throws PersistenciaException;

    List<Prestamo> listar()
            throws PersistenciaException;

    void actualizar(Prestamo prestamo)
            throws PersistenciaException;

    void eliminar(String codigo)
            throws PersistenciaException;

    List<Prestamo> buscarPorSocio(String rut)
            throws PersistenciaException;
}

