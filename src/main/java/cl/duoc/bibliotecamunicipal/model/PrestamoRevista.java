package cl.duoc.bibliotecamunicipal.model;

import java.time.LocalDate;
import java.util.List;

public class PrestamoRevista extends Prestamo implements Renovable{
    public static final String TIPO = "Revista";
    public static final double COSTO_BASE_DIA = 150;
    private static final double MONTO_MULTA_DIA = 300;
    private static final int MAX_RENOVACIONES = 1;
    private static final int DIAS_POR_RENOVACION = 7;
    private int numeroEdicion;
    private String periodicidad;
    private int renovaciones;

    public static final List<String> PERIODICIDADES = List.of("Semanal", "Mensual", "Anual");


    public PrestamoRevista(String codigo, String titulo, int anioPublicacion, LocalDate fechaPrestamo, int diasPrestamo,
                           String estado, Socio socio, int numeroEdicion, String periodicidad, int renovaciones) {
        super(codigo, titulo, anioPublicacion, fechaPrestamo, diasPrestamo, estado, socio);
        setNumeroEdicion(numeroEdicion);
        setPeriodicidad(periodicidad);
        this.renovaciones = validarRenovaciones(renovaciones);
    }

    public int getNumeroEdicion() {
        return numeroEdicion;
    }

    public void setNumeroEdicion(int numeroEdicion) {
        if (numeroEdicion < 1 || numeroEdicion > 999) {
            throw new IllegalArgumentException("El número de edición debe estar entre 1 y 999.");
        }
        this.numeroEdicion = numeroEdicion;
    }

    public String getPeriodicidad() {
        return periodicidad;
    }

    public void setPeriodicidad(String periodicidad) {
        if (periodicidad == null || !PERIODICIDADES.contains(periodicidad)) {
            throw new IllegalArgumentException(
                    "Periodicidad inválida. Debe ser una de: " + PERIODICIDADES);
        }
        this.periodicidad = periodicidad;
    }

    public int getRenovaciones() {
        return renovaciones;
    }

    private int validarRenovaciones(int renovaciones) {
        if (renovaciones < 0 || renovaciones > MAX_RENOVACIONES) {
            throw new IllegalArgumentException(
                    "Las renovaciones deben estar entre 0 y " + MAX_RENOVACIONES + ".");
        }
        return renovaciones;
    }

    @Override
    public void renovar() {
        if (isEstadoFinal()) {
            throw new IllegalStateException("Un préstamo devuelto no puede renovarse.");
        }
        if (getRenovacionesRestantes() <= 0) {
            throw new IllegalStateException(
                    "La revista ya alcanzó el máximo de renovaciones (" + MAX_RENOVACIONES + ").");
        }
        setDiasPrestamo(getDiasPrestamo() + DIAS_POR_RENOVACION);
        renovaciones++;
    }

    @Override
    public int getRenovacionesRestantes() {
        return MAX_RENOVACIONES - renovaciones;
    }

    @Override
    public double calcularCosto() {
        return getDiasPrestamo() * COSTO_BASE_DIA;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return "Edición " + numeroEdicion +  " | " + "Periodicidad" + periodicidad;
    }

    @Override
    public double calcularMulta() {
        return getDiasAtraso() * MONTO_MULTA_DIA;
    }
}
