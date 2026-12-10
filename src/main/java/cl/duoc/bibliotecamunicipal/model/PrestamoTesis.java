package cl.duoc.bibliotecamunicipal.model;

import java.time.LocalDate;
import java.util.List;

public class PrestamoTesis extends Prestamo{
    public static final String TIPO = "Tesis";

    private String nivel;
    private int paginas;

    public static final List<String> NIVELES = List.of ("Doctorado", "Pregrado", "Magíster");

    public PrestamoTesis(String codigo, String titulo, int anioPublicacion, LocalDate fechaPrestamo,
                         int diasPrestamo, String estado, Socio socio, String nivel, int paginas) {
        super(codigo, titulo, anioPublicacion, fechaPrestamo, diasPrestamo, estado, socio);
        this.nivel = nivel;
        this.paginas = paginas;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {
        this.paginas = paginas;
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
