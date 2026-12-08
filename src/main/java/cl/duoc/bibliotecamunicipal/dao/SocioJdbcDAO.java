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
}

