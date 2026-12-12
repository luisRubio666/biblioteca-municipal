package cl.duoc.bibliotecamunicipal.model;

import java.time.LocalDate;
import java.util.List;

public class PrestamoTesis extends Prestamo{
    public static final String TIPO = "Tesis";
    public static final double COSTO_BASE_DIA = 600;
    private static final double RECARGO_DOCTORADO = 1000;
    private static final double MONTO_MULTA_DIA = 1000;
    public static final String NIVEL_DOCTORADO = "Doctorado";

    private String nivel;
    private int paginas;

    public static final List<String> NIVELES = List.of ("Doctorado", "Pregrado", "Magíster");
    public PrestamoTesis(String codigo, String titulo, int anioPublicacion, LocalDate fechaPrestamo,
                         int diasPrestamo, String estado, Socio socio, String nivel, int paginas) {
        super(codigo, titulo, anioPublicacion, fechaPrestamo, diasPrestamo, estado, socio);
        setNivel(nivel);
        setPaginas(paginas);
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        if (nivel == null || !NIVELES.contains(nivel)) {
            throw new IllegalArgumentException("Nivel inválido. Debe ser uno de: " + NIVELES);
        }
        this.nivel = nivel;
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {
        if (paginas < 1 || paginas > 1000) {
            throw new IllegalArgumentException("Las páginas de la tesis deben estar entre 1 y 1000.");
        }
        this.paginas = paginas;
    }

    @Override
    public double calcularCosto() {
        double costo = getDiasPrestamo() * COSTO_BASE_DIA;
        if (NIVEL_DOCTORADO.equals(nivel)) {
            costo = costo + RECARGO_DOCTORADO;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return "Nivel: " + nivel + " | " + "Paginas: " + paginas;
    }

    @Override
    public double calcularMulta() {
        return getDiasAtraso() * MONTO_MULTA_DIA;
    }
}
