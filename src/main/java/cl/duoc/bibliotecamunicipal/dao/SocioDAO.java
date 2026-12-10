package cl.duoc.bibliotecamunicipal.dao;
import cl.duoc.bibliotecamunicipal.model.Socio;
import java.util.List;

public interface SocioDAO {
    void guardar(Socio socio)
        throws PersistenciaException;
    Socio buscarPorRut(String rut)
        throws PersistenciaException;
    List<Socio> listar()
        throws PersistenciaException;
    void actualizar (Socio socio) throws PersistenciaException;
    void eliminar (String rut) throws PersistenciaException;


}
