package cl.duoc.bibliotecamunicipal.model;

public class Socio {
    private String rut;
    private String nombre;
    private String telefono;

    public Socio(String rut, String nombre, String telefono) {
        this.rut = validarRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    private String validarRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT no puede ser nulo ni estar vacío.");
        }
        String rutLimpio = rut.trim();
        if (!rutLimpio.matches("^\\d{7,8}-[\\dkK]$")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9.");
        }
        return rutLimpio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni estar vacío.");
        }
        String nombreLimpio = nombre.trim();
        if (nombreLimpio.length() < 2 || nombreLimpio.length() > 60) {
            throw new IllegalArgumentException("El nombre debe tener entre 2 y 60 caracteres.");
        }
        this.nombre = nombreLimpio;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return formatearRut(this.rut) + " - " + this.nombre;
    }

    public String getRutFormateado() {
        return formatearRut(this.rut);
    }

    public static String formatearRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            return "";
        }

        String limpio = rut.replaceAll("[^0-9kK]", "").toUpperCase();
        if (limpio.length() < 2) {
            return limpio;
        }

        String cuerpo = limpio.substring(0, limpio.length() - 1);
        String dv = limpio.substring(limpio.length() - 1);
        StringBuilder cuerpoFormateado = new StringBuilder();
        int contador = 0;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            cuerpoFormateado.insert(0, cuerpo.charAt(i));
            contador++;
            if (contador == 3 && i > 0) {
                cuerpoFormateado.insert(0, ".");
                contador = 0;
            }
        }

        return cuerpoFormateado + "-" + dv;
    }
}
