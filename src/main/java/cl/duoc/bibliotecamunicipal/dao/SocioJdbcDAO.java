package cl.duoc.bibliotecamunicipal.dao;
import cl.duoc.bibliotecamunicipal.conexion.ConexionBD;
import cl.duoc.bibliotecamunicipal.model.Socio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SocioJdbcDAO implements SocioDAO {
    @Override
    public void guardar(Socio socio) throws PersistenciaException {
        String sql = "INSERT INTO socio (rut, nombre, telefono) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, socio.getRut());
            stmt.setString(2, socio.getNombre());
            stmt.setString(3, socio.getTelefono());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el socio en la base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public Socio buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre, telefono FROM socio WHERE rut = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, rut);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Socio(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono")
                    );
                }
            }
            return null;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el socio por RUT: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Socio> listar() throws PersistenciaException {
        String sql = "SELECT rut, nombre, telefono FROM socio ORDER BY nombre";
        List<Socio> socios = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Socio socio = new Socio(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );
                socios.add(socio);
            }
            return socios;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los socios: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Socio socio) throws PersistenciaException {
        if (socio == null) {
            throw new PersistenciaException("El socio no puede ser nulo.");
        }
        String sql = "UPDATE socio SET nombre = ?, telefono = ? WHERE rut = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, socio.getNombre());
            ps.setString(2, socio.getTelefono());
            ps.setString(3, socio.getRut());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró un socio con RUT " + socio.getRut() + " para actualizar.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el socio en la base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new PersistenciaException("El RUT del socio no puede estar vacío.");
        }
        String sql = "DELETE FROM socio WHERE rut = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, rut);

            int filas = stmt.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró un socio con RUT " + rut + " para eliminar.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el socio en la base de datos: " + e.getMessage(), e);
        }
    }
}

