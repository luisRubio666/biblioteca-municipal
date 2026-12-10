package cl.duoc.bibliotecamunicipal.model;

import java.time.LocalDate;
import java.util.List;

public class PrestamoLibro extends Prestamo implements Renovable{
    public static final String TIPO = "Libro";
    private static final int MAX_RENOVACIONES = 2;
    private static final int DIAS_POR_RENOVACION = 7;

    private int paginas;
    private String genero;
    private int renovaciones;

    public static final List<String> GENEROS = List.of("Novela", "Ensayo", "Técnico", "Infantil");

    public PrestamoLibro(String codigo, String titulo, int anioPublicacion, LocalDate fechaPrestamo,
                         int diasPrestamo, String estado, Socio socio, int paginas,
                         String genero, int renovaciones) {
        super(codigo, titulo, anioPublicacion, fechaPrestamo, diasPrestamo, estado, socio);
        this.paginas = paginas;
        this.genero = genero;
        this.renovaciones = renovaciones;
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {
        this.paginas = paginas;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public int getRenovaciones() {
        return renovaciones;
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

    @Override
    public void renovar() {

    }

    @Override
    public int getRenovacionesRestantes() {
        return 0;
    }
}
