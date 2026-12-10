package cl.duoc.bibliotecamunicipal.model;

import java.time.LocalDate;
import java.util.List;

public class PrestamoRevista extends Prestamo implements Renovable{
    private static final int MAX_RENOVACIONES = 1;
    private static final int DIAS_POR_RENOVACION = 7;
    public static final String TIPO = "Revista";

    private int numeroEdicion;
    private String periodicidad;
    private int renovaciones;

    public static final List<String> PERIODICIDADES = List.of("Semanal", "Mensual", "Anual");


    public PrestamoRevista(String codigo, String titulo, int anioPublicacion, LocalDate fechaPrestamo, int diasPrestamo,
                           String estado, Socio socio, int numeroEdicion, String periodicidad, int renovaciones) {
        super(codigo, titulo, anioPublicacion, fechaPrestamo, diasPrestamo, estado, socio);
        this.numeroEdicion = numeroEdicion;
        this.periodicidad = periodicidad;
        this.renovaciones = renovaciones;
    }

    public int getNumeroEdicion() {
        return numeroEdicion;
    }

    public void setNumeroEdicion(int nro_edicion) {
        this.numeroEdicion = nro_edicion;
    }

    public String getPeriodicidad() {
        return periodicidad;
    }

    public void setPeriodicidad(String periodicidad) {
        this.periodicidad = periodicidad;
    }

    public int getRenovaciones() {
        return renovaciones;
    }

    @Override
    public void renovar() {

    }

    @Override
    public int getRenovacionesRestantes() {
        return 0;
    }

    @Override
    public double calcularCosto() {
        return 0;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return "";
    }
}
