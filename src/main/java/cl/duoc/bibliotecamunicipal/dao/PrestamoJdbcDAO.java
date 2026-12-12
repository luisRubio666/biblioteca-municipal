package cl.duoc.bibliotecamunicipal.dao;

import cl.duoc.bibliotecamunicipal.conexion.ConexionBD;
import cl.duoc.bibliotecamunicipal.model.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;

public class PrestamoJdbcDAO implements PrestamoDAO{
    private static final String SELECT_PRESTAMO =
            "SELECT p.codigo, p.tipo, p.titulo, p.anio_publicacion, " +
                    "p.fecha_prestamo, p.fecha_devolucion, p.dias_prestamo, p.estado, " +
                    "s.rut AS rut_socio, s.nombre AS nombre_socio, s.telefono AS telefono_socio, " +
                    "pl.paginas AS libro_paginas, pl.genero AS libro_genero, pl.renovaciones AS libro_renovaciones, " +
                    "pr.numero_edicion AS revista_edicion, pr.periodicidad AS revista_periodicidad, " +
                    "pr.renovaciones AS revista_renovaciones, " +
                    "pt.nivel AS tesis_nivel, pt.paginas AS tesis_paginas " +
                    "FROM prestamo p " +
                    "INNER JOIN socio s ON p.rut_socio = s.rut " +
                    "LEFT JOIN prestamo_libro pl ON p.codigo = pl.codigo " +
                    "LEFT JOIN prestamo_revista pr ON p.codigo = pr.codigo " +
                    "LEFT JOIN prestamo_tesis pt ON p.codigo = pt.codigo ";

    @Override
    public void guardar(Prestamo prestamo) throws PersistenciaException {
        String sqlPrestamo = "INSERT INTO prestamo (codigo, tipo, titulo, anio_publicacion, " +
                "fecha_prestamo, fecha_devolucion, dias_prestamo, estado, rut_socio) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection()){
            conexion.setAutoCommit(false);
           try (PreparedStatement ps = conexion.prepareStatement(sqlPrestamo)) {
               ps.setString(1, prestamo.getCodigo());
               ps.setString(2, prestamo.getTipo());
               ps.setString(3, prestamo.getTitulo());
               ps.setInt(4, prestamo.getAnioPublicacion());
               ps.setDate(5, java.sql.Date.valueOf(prestamo.getFechaPrestamo()));
               if (prestamo.getFechaDevolucion() != null) {
                   ps.setDate(6, java.sql.Date.valueOf(prestamo.getFechaDevolucion()));
               } else {
                   ps.setNull(6, java.sql.Types.DATE);
               }
               ps.setInt(7, prestamo.getDiasPrestamo());
               ps.setString(8, prestamo.getEstado());
               ps.setString(9, prestamo.getSocio().getRut());
               ps.executeUpdate();

               if (PrestamoLibro.TIPO.equals(prestamo.getTipo())) {
                   String sqlLibro = "INSERT INTO prestamo_libro (codigo, paginas, genero, renovaciones) " +
                           "VALUES (?, ?, ?, ?)";
                   try (PreparedStatement psLibro = conexion.prepareStatement(sqlLibro)) {
                       PrestamoLibro pl = (PrestamoLibro) prestamo;
                       psLibro.setString(1, pl.getCodigo());
                       psLibro.setInt(2, pl.getPaginas());
                       psLibro.setString(3, pl.getGenero());
                       psLibro.setInt(4, pl.getRenovaciones());
                       psLibro.executeUpdate();
                   }
               } else if (PrestamoRevista.TIPO.equals(prestamo.getTipo())) {
                   String sqlRevista = "INSERT INTO prestamo_revista (codigo, numero_edicion, periodicidad, renovaciones) " +
                           "VALUES (?, ?, ?, ?)";
                   try (PreparedStatement psRevista = conexion.prepareStatement(sqlRevista)) {
                       PrestamoRevista pr = (PrestamoRevista) prestamo;
                       psRevista.setString(1, pr.getCodigo());
                       psRevista.setInt(2, pr.getNumeroEdicion());
                       psRevista.setString(3, pr.getPeriodicidad());
                       psRevista.setInt(4, pr.getRenovaciones());
                       psRevista.executeUpdate();
                   }
               } else if (PrestamoTesis.TIPO.equals(prestamo.getTipo())) {
                   String sqlTesis = "INSERT INTO prestamo_tesis (codigo, nivel, paginas) " +
                           "VALUES (?, ?, ?)";
                   try (PreparedStatement psTesis = conexion.prepareStatement(sqlTesis)) {
                       PrestamoTesis pt = (PrestamoTesis) prestamo;
                       psTesis.setString(1, pt.getCodigo());
                       psTesis.setString(2, pt.getNivel());
                       psTesis.setInt(3, pt.getPaginas());
                       psTesis.executeUpdate();
                   }
               } else {
                   throw new SQLException("Tipo de préstamo desconocido, no se puede registrar.");
               }
               conexion.commit();
           } catch (SQLException e) {
               conexion.rollback();
               throw e;
           }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el préstamo en la base de datos: " , e);
        }
    }

    @Override
    public Prestamo buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SELECT_PRESTAMO + "WHERE p.codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearPrestamoDesdeFila(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar préstamo por código: " + codigo, e);
        }

        return null;
    }

    @Override
    public List<Prestamo> listar() throws PersistenciaException {
        String sql = SELECT_PRESTAMO + "ORDER BY p.codigo";

        List<Prestamo> prestamos = new ArrayList<>();

        try(Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(sql);

            ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                prestamos.add(crearPrestamoDesdeFila(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron mostrar los prestamos existentes" +
                    "  desde la base de datos " + e.getMessage(), e);
        }
        return prestamos;
    }

    @Override
    public void actualizar(Prestamo prestamo) throws PersistenciaException {
        String sqlPrestamo = "UPDATE prestamo SET titulo = ?, anio_publicacion = ?, " +
                "fecha_prestamo = ?, fecha_devolucion = ?, dias_prestamo = ?, estado = ? " +
                "WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);

            try (PreparedStatement ps = conexion.prepareStatement(sqlPrestamo)) {
                ps.setString(1, prestamo.getTitulo());
                ps.setInt(2, prestamo.getAnioPublicacion());
                ps.setDate(3, java.sql.Date.valueOf(prestamo.getFechaPrestamo()));
                if (prestamo.getFechaDevolucion() != null) {
                    ps.setDate(4, java.sql.Date.valueOf(prestamo.getFechaDevolucion()));
                } else {
                    ps.setNull(4, java.sql.Types.DATE);
                }
                ps.setInt(5, prestamo.getDiasPrestamo());
                ps.setString(6, prestamo.getEstado());
                ps.setString(7, prestamo.getCodigo());

                int filasPrestamos = ps.executeUpdate();
                if (filasPrestamos <= 0) {
                    throw new PersistenciaException("No se puede actualizar el préstamo, no existe el registro");
                }

                if (PrestamoLibro.TIPO.equals(prestamo.getTipo())) {
                    String sqlLibro = "UPDATE prestamo_libro SET paginas = ?, genero = ?, renovaciones = ? WHERE codigo = ?";
                    try (PreparedStatement psLibro = conexion.prepareStatement(sqlLibro)) {
                        PrestamoLibro pl = (PrestamoLibro) prestamo;

                        psLibro.setInt(1, pl.getPaginas());
                        psLibro.setString(2, pl.getGenero());
                        psLibro.setInt(3, pl.getRenovaciones());
                        psLibro.setString(4, pl.getCodigo());
                        int filasLibro = psLibro.executeUpdate();

                        if (filasLibro <= 0){
                            throw new PersistenciaException("EL Libro no se puede actualizar, no existe el registro");
                        }
                    }
                } else if (PrestamoRevista.TIPO.equals(prestamo.getTipo())) {
                    String sqlRevista = "UPDATE prestamo_revista SET numero_edicion = ?, periodicidad = ?, renovaciones = ? WHERE codigo = ?";
                    try (PreparedStatement psRevista = conexion.prepareStatement(sqlRevista)) {
                        PrestamoRevista pr = (PrestamoRevista) prestamo;

                        psRevista.setInt(1, pr.getNumeroEdicion());
                        psRevista.setString(2, pr.getPeriodicidad());
                        psRevista.setInt(3, pr.getRenovaciones());
                        psRevista.setString(4, pr.getCodigo());
                        int filasRevistas = psRevista.executeUpdate();

                        if (filasRevistas == 0){
                            throw new PersistenciaException("La revista no se puede actualizar, no existe el registro");
                        }
                    }
                } else if (PrestamoTesis.TIPO.equals(prestamo.getTipo())) {
                    String sqlTesis = "UPDATE prestamo_tesis SET nivel = ?, paginas = ? WHERE codigo = ? ";
                    try (PreparedStatement psTesis = conexion.prepareStatement(sqlTesis)) {
                        PrestamoTesis pt = (PrestamoTesis) prestamo;


                        psTesis.setString(1, pt.getNivel());
                        psTesis.setInt(2, pt.getPaginas());
                        psTesis.setString(3, pt.getCodigo());
                        int filasTesis = psTesis.executeUpdate();

                        if (filasTesis <= 0){
                            throw new PersistenciaException("La tesis no se puede actualizar, el registro no existe");
                        }
                    }
                } else {
                    throw new SQLException("Tipo de préstamo desconocido, no se puede registrar.");
                }

                conexion.commit();
            } catch (SQLException | PersistenciaException e) {
                conexion.rollback();
                throw e;
            }
        } catch (PersistenciaException e) {
            throw e;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el préstamo" +
                    " en la base de datos" + e.getMessage(), e);
        }

    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sqlPrestamo = "DELETE FROM  prestamo  WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sqlPrestamo)) {
            ps.setString(1, codigo);


            int filasPrestamos = ps.executeUpdate();
            if (filasPrestamos <= 0){
                throw new PersistenciaException("No se puede eliminar el prestamos, no existe el registro");
            }
        } catch (PersistenciaException e) {
            throw e;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el préstamo en la base de datos " + e.getMessage(), e);
        }

    }

    @Override
    public List<Prestamo> buscarPorSocio(String rut) throws PersistenciaException {
        List<Prestamo> prestamos = new ArrayList<>();

        String sql = SELECT_PRESTAMO + "WHERE s.rut = ? ORDER BY p.codigo";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    prestamos.add(crearPrestamoDesdeFila(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar préstamos por RUT: " + e.getMessage(), e);
        }

        return prestamos;
    }

    /**
     * Método auxiliar del DAO: convierte la fila actual del ResultSet
     * en la instancia concreta de Prestamo correspondiente (libro, revista o tesis).
     */
    private Prestamo crearPrestamoDesdeFila(ResultSet rs) throws SQLException, PersistenciaException {
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        int anioPublicacion = rs.getInt("anio_publicacion");
        LocalDate fechaPrestamos = rs.getDate("fecha_prestamo").toLocalDate();
        Date sqlFechaDev = rs.getDate("fecha_devolucion");
        LocalDate fechaDevolucion = (sqlFechaDev != null) ? sqlFechaDev.toLocalDate() : null;
        int diasPrestamo = rs.getInt("dias_prestamo");
        String estado = rs.getString("estado");
        Socio socio = new Socio(
                rs.getString("rut_socio"),
                rs.getString("nombre_socio"),
                rs.getString("telefono_socio")
        );

        Prestamo prestamo;
        if (PrestamoLibro.TIPO.equals(tipo)) {
            prestamo = new PrestamoLibro(
                    codigo,
                    rs.getString("titulo"),
                    anioPublicacion,
                    fechaPrestamos,
                    diasPrestamo,
                    estado,
                    socio,
                    rs.getInt("libro_paginas"),
                    rs.getString("libro_genero"),
                    rs.getInt("libro_renovaciones")
            );
        } else if (PrestamoRevista.TIPO.equals(tipo)) {
            prestamo = new PrestamoRevista(
                    codigo,
                    rs.getString("titulo"),
                    anioPublicacion,
                    fechaPrestamos,
                    diasPrestamo,
                    estado,
                    socio,
                    rs.getInt("revista_edicion"),
                    rs.getString("revista_periodicidad"),
                    rs.getInt("revista_renovaciones")
            );
        } else if (PrestamoTesis.TIPO.equals(tipo)) {
            prestamo = new PrestamoTesis(
                    codigo,
                    rs.getString("titulo"),
                    anioPublicacion,
                    fechaPrestamos,
                    diasPrestamo,
                    estado,
                    socio,
                    rs.getString("tesis_nivel"),
                    rs.getInt("tesis_paginas")
            );
        } else {
            throw new PersistenciaException("Tipo de prestamo no existe");
        }
        if (fechaDevolucion != null) {
            prestamo.setFechaDevolucion(fechaDevolucion);
        }
        return prestamo;
    }
}