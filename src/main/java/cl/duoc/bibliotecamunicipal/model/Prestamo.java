package cl.duoc.bibliotecamunicipal.model;

import java.time.LocalDate;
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

    public static final List<String> ESTADOS = List.of("Solicitado", "Prestado", "Devuelto");


    public Prestamo(String codigo, String titulo, int anioPublicacion,
                    LocalDate fechaPrestamo,int diasPrestamo,
                    String estado, Socio socio) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.anioPublicacion = anioPublicacion;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = null;
        this.diasPrestamo = diasPrestamo;
        this.estado = estado;
        this.socio = socio;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public int getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(int anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = socio;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(LocalDate fechaPrestamo) {
        this.fechaPrestamo = fechaPrestamo;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDate fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public int getDiasPrestamo() {
        return diasPrestamo;
    }

    public void setDiasPrestamo(int diasPrestamo) {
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
            this.fechaDevolucion = LocalDate.now();
        }
    }
}
