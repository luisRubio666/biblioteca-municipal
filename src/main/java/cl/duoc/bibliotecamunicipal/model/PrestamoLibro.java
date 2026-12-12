package cl.duoc.bibliotecamunicipal.model;

import java.time.LocalDate;
import java.util.List;

public class PrestamoLibro extends Prestamo implements Renovable{
    public static final String TIPO = "Libro";
    public static final double COSTO_BASE_DIA = 300;
    private static final int MAX_RENOVACIONES = 2;
    private static final int DIAS_POR_RENOVACION = 7;
    private static final double MONTO_MULTA_DIA = 500;

    private int paginas;
    private String genero;
    private int renovaciones;

    public static final List<String> GENEROS = List.of("Novela", "Ensayo", "Técnico", "Infantil");
    public PrestamoLibro(String codigo, String titulo, int anioPublicacion, LocalDate fechaPrestamo,
                         int diasPrestamo, String estado, Socio socio, int paginas,
                         String genero, int renovaciones) {
        super(codigo, titulo, anioPublicacion, fechaPrestamo, diasPrestamo, estado, socio);
        setPaginas(paginas);
        setGenero(genero);
        this.renovaciones = validarRenovaciones(renovaciones);
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {
        if (paginas < 1 || paginas > 3000){
            throw new IllegalArgumentException("El número de páginas no pueden ser " +
                    "menor a 1 ni mayor a 3000 ");
        }
        this.paginas = paginas;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        if (genero == null || !GENEROS.contains(genero)) {
            throw new IllegalArgumentException(
                    "Género inválido. Debe ser uno de: " + GENEROS
            );
        }
        this.genero = genero;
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
    public double calcularCosto() {
       return getDiasPrestamo() * COSTO_BASE_DIA;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return "Paginas: " + paginas + "|" + "Genero Literairo: " + genero  ;
    }

    @Override
    public double calcularMulta() {
       return  getDiasAtraso() * MONTO_MULTA_DIA;

    }

    @Override
    public void renovar() {
        if (isEstadoFinal()) {
            throw new IllegalStateException("Un préstamo devuelto no puede renovarse.");
        }
        if (getRenovacionesRestantes() <= 0) {
            throw new IllegalStateException(
                    "El libro ya alcanzó el máximo de " + MAX_RENOVACIONES + " renovaciones.");
        }
        setDiasPrestamo(getDiasPrestamo() + DIAS_POR_RENOVACION);
        renovaciones++;
    }

    @Override
    public int getRenovacionesRestantes() {
        return MAX_RENOVACIONES - renovaciones;
    }
}
