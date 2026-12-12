package cl.duoc.bibliotecamunicipal.model;

import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.List;

public abstract class Prestamo {
    private String codigo;
    private String titulo;
    private int anioPublicacion;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucion;
    private int diasPrestamo;
    private String estado;
    private Socio socio;

    public static final List<String> ESTADOS = List.of("Solicitado", "Prestado", "Atrasado", "Devuelto");
    public static final int DIAS_INICIALES_MAXIMOS = 30;
    public static final int DIAS_MAXIMOS = 60;


    public Prestamo(String codigo, String titulo, int anioPublicacion,
                    LocalDate fechaPrestamo,int diasPrestamo,
                    String estado, Socio socio) {
        this.codigo = validarCodigo(codigo);
        setTitulo(titulo);
        setAnioPublicacion(anioPublicacion);
        setFechaPrestamo(fechaPrestamo);
        setFechaDevolucion(null);
        setDiasPrestamo(diasPrestamo);
        setEstado(estado);
        setSocio(socio);
    }

    public String getCodigo() {
        return codigo;
    }

    private String validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código no puede ser nulo ni estar vacío");
        }
        String codigoLimpio = codigo.trim();
        if (!codigoLimpio.matches("^BIB-\\d{5}$")) {
            throw new IllegalArgumentException(
                    "El código debe tener el formato BIB-00001 (BIB- seguido de 5 dígitos)"
            );
        }
        return codigoLimpio;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()){
            throw new IllegalArgumentException("El titulo no puede ser nulo ni estar vacio ");
        }
        String tituloLimpio = titulo.trim();
        if (tituloLimpio.length()>100){
            throw new IllegalArgumentException("El titulo no puede tener mas de 100 caracteres");
        }
        this.titulo = tituloLimpio;
    }

    public int getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(int anioPublicacion) {
        int anioMinimo = 1450;
        int anioActual = Year.now().getValue();
        if (anioPublicacion < anioMinimo || anioPublicacion > anioActual){
            throw new IllegalArgumentException("El año de publicación debe ser entre:" +
                    anioMinimo +" y " + anioActual );
        }
        this.anioPublicacion = anioPublicacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new IllegalArgumentException(
                    "Estado inválido. Debe ser uno de: " + ESTADOS
            );
        }
        if ("Atrasado".equals(estado) && this.fechaPrestamo != null && getDiasAtraso() == 0) {
            throw new IllegalArgumentException(
                    "Un préstamo vigente o renovado sin días de atraso no puede marcarse como Atrasado."
            );
        }
        this.estado = estado;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        if (socio == null){
            throw new IllegalArgumentException("El socio no puede ser nulo");
        }
        this.socio = socio;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(LocalDate fechaPrestamo) {
        if (fechaPrestamo == null) {
            throw new IllegalArgumentException("La fecha de préstamo no puede ser nula");
        }

        if (fechaPrestamo.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de préstamo no puede ser futura");
        }
        this.fechaPrestamo = fechaPrestamo;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDate fechaDevolucion) {
        if (fechaDevolucion != null && this.fechaPrestamo != null
                && fechaDevolucion.isBefore(this.fechaPrestamo)) {
            throw new IllegalArgumentException(
                    "La fecha de devolución no puede ser anterior a la fecha de préstamo"
            );
        }
        this.fechaDevolucion = fechaDevolucion;
    }

    public int getDiasPrestamo() {
        return diasPrestamo;
    }

    public void setDiasPrestamo(int diasPrestamo) {
        if (diasPrestamo < 1 || diasPrestamo > DIAS_MAXIMOS) {
            throw new IllegalArgumentException(
                    "Los días de préstamo deben estar entre 1 y " + DIAS_MAXIMOS + ".");
        }
        this.diasPrestamo = diasPrestamo;
    }

    public abstract double calcularCosto();

    public  double calcularCosto(double porcentajeDescuento) {
        return calcularCosto() * (1 - porcentajeDescuento / 100);
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    public boolean isEstadoFinal() {
        return estado.equals(ESTADOS.get(ESTADOS.size() - 1));
    }

    public void avanzarEstado() {
        if (isEstadoFinal()) {
            throw new IllegalStateException("Un préstamo devuelto no puede avanzar de estado.");
        }
        this.estado = ESTADOS.get(ESTADOS.indexOf(estado) + 1);
        if (isEstadoFinal()) {
            setFechaDevolucion(LocalDate.now());
        }

    }

    public abstract double calcularMulta();

    public LocalDate getFechaVencimiento() {
        return fechaPrestamo.plusDays(diasPrestamo);
    }

    public int getDiasAtraso() {
        if ("Solicitado".equals(this.estado)) {
            return 0;
        }
        LocalDate fin = (fechaDevolucion != null) ? fechaDevolucion : LocalDate.now();
        long atraso = ChronoUnit.DAYS.between(getFechaVencimiento(), fin);
        return (int) Math.max(0, atraso);
    }
}
