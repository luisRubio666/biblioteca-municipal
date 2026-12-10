package cl.duoc.bibliotecamunicipal.dao;

import cl.duoc.bibliotecamunicipal.model.Socio;
import java.util.List;

public class PruebaDaoLocal{

    public static void main(String[] args) {
        SocioDAO dao = new SocioJdbcDAO();
        String rutPrueba = "9999999-9";

        try {
            // Limpieza previa por si se corrió antes
            try {
                dao.eliminar(rutPrueba);
            } catch (PersistenciaException ignored) {
            }

            // 1. Guardar
            Socio socio = new Socio(rutPrueba, "Ana Prueba", "911112999");
            dao.guardar(socio);
            System.out.println("1. OK: Socio guardado");

            // 2. Buscar por RUT existente
            Socio encontrado = dao.buscarPorRut(rutPrueba);
            System.out.println("2. OK: Buscado -> " + (encontrado != null ? encontrado.getNombre() : "null"));

            // 3. Listar
            List<Socio> lista = dao.listar();
            System.out.println("3. OK: Total socios listados -> " + lista.size());

            // 4. Actualizar
            Socio actualizado = new Socio(rutPrueba, "Ana Actualizada", "999998888");
            dao.actualizar(actualizado);
            Socio trasActualizar = dao.buscarPorRut(rutPrueba);
            System.out.println("4. OK: Actualizado -> " + trasActualizar.getNombre() + " | " + trasActualizar.getTelefono());

            // 5. Eliminar
            dao.eliminar(rutPrueba);
            Socio trasEliminar = dao.buscarPorRut(rutPrueba);
            System.out.println("5. OK: Eliminado (buscarPorRut ahora es) -> " + trasEliminar);

            // 6. Probar validaciones / errores esperados
            probarError("RUT vacío en eliminar", () -> dao.eliminar("   "));
            probarError("RUT inexistente en actualizar", () ->
                    dao.actualizar(new Socio("00000000-0", "No Existe", "000")));

        } catch (PersistenciaException e) {
            System.err.println("Error inesperado en prueba: " + e.getMessage());
        }
    }

    @FunctionalInterface
    interface AccionConError {
        void ejecutar() throws PersistenciaException;
    }

    private static void probarError(String descripcion, AccionConError accion) {
        try {
            accion.ejecutar();
            System.err.println("FALLÓ (se esperaba error): " + descripcion);
        } catch (PersistenciaException e) {
            System.out.println("OK error esperado (" + descripcion + "): " + e.getMessage());
        }
    }
}
