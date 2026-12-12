package cl.duoc.bibliotecamunicipal.controller;

import cl.duoc.bibliotecamunicipal.dao.SocioDAO;
import cl.duoc.bibliotecamunicipal.dao.SocioJdbcDAO;
import cl.duoc.bibliotecamunicipal.model.Prestamo;
import cl.duoc.bibliotecamunicipal.model.PrestamoLibro;
import cl.duoc.bibliotecamunicipal.model.PrestamoRevista;
import cl.duoc.bibliotecamunicipal.model.PrestamoTesis;
import cl.duoc.bibliotecamunicipal.model.Socio;
import cl.duoc.bibliotecamunicipal.repository.PrestamoRepository;
import cl.duoc.bibliotecamunicipal.repository.SocioRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class FormularioPrestamoController {

    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;
    @FXML private Button btnNuevoSocio;

    @FXML private ComboBox<String> cmbLibroGenero;
    @FXML private ComboBox<String> cmbRevistaPeriodicidad;
    @FXML private ComboBox<Socio> cmbSocio;
    @FXML private ComboBox<String> cmbTesisNivel;
    @FXML private ComboBox<String> cmbTipo;

    @FXML private Label lblTituloFormulario;

    @FXML private TitledPane panelLibro;
    @FXML private TitledPane panelRevista;
    @FXML private TitledPane panelTesis;

    @FXML private TextField txtAnio;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDias;
    @FXML private TextField txtLibroPaginas;
    @FXML private TextField txtRevistaEdicion;
    @FXML private TextField txtTesisPaginas;
    @FXML private TextField txtTitulo;

    private PrestamoRepository prestamoRepository;
    private Prestamo prestamoEditar;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Libro", "Revista", "Tesis"));
        cmbLibroGenero.setItems(FXCollections.observableArrayList(PrestamoLibro.GENEROS));
        cmbRevistaPeriodicidad.setItems(FXCollections.observableArrayList(PrestamoRevista.PERIODICIDADES));
        cmbTesisNivel.setItems(FXCollections.observableArrayList(PrestamoTesis.NIVELES));

        cmbTipo.valueProperty().addListener((obs, anterior, nuevoTipo) -> actualizarPanelesPorTipo(nuevoTipo));

        actualizarPanelesPorTipo(null);
        cargarSocios();
    }

    // --- Métodos llamados desde PrincipalController ---

    public void setPrestamoRepository(PrestamoRepository prestamoRepository) {
        this.prestamoRepository = prestamoRepository;
    }

    public void setPrestamoEditar(Prestamo prestamoEditar) {
        this.prestamoEditar = prestamoEditar;
        if (prestamoEditar != null) {
            if (lblTituloFormulario != null) {
                lblTituloFormulario.setText("Editar Préstamo");
            }
            cargarDatosEnFormulario(prestamoEditar);
        }
    }

    private void cargarDatosEnFormulario(Prestamo p) {
        txtCodigo.setText(p.getCodigo());
        txtCodigo.setDisable(true);

        txtTitulo.setText(p.getTitulo());
        txtAnio.setText(String.valueOf(p.getAnioPublicacion()));
        txtDias.setText(String.valueOf(p.getDiasPrestamo()));
        cmbSocio.setValue(p.getSocio());

        cmbTipo.setValue(p.getTipo());
        cmbTipo.setDisable(true);

        if (p instanceof PrestamoLibro) {
            PrestamoLibro libro = (PrestamoLibro) p;
            txtLibroPaginas.setText(String.valueOf(libro.getPaginas()));
            cmbLibroGenero.setValue(libro.getGenero());
        } else if (p instanceof PrestamoRevista) {
            PrestamoRevista revista = (PrestamoRevista) p;
            txtRevistaEdicion.setText(String.valueOf(revista.getNumeroEdicion()));
            cmbRevistaPeriodicidad.setValue(revista.getPeriodicidad());
        } else if (p instanceof PrestamoTesis) {
            PrestamoTesis tesis = (PrestamoTesis) p;
            cmbTesisNivel.setValue(tesis.getNivel());
            txtTesisPaginas.setText(String.valueOf(tesis.getPaginas()));
        }
    }

    // --- Acciones de navegación y operaciones ---

    @FXML
    private void onNuevoSocio() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/bibliotecamunicipal/view/formulario-socio.fxml"));
            Parent root = loader.load();

            Stage modal = new Stage();
            modal.setTitle("Nuevo Socio");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(btnNuevoSocio.getScene().getWindow());
            modal.setScene(new Scene(root));
            modal.showAndWait();

            cargarSocios();
        } catch (IOException e) {
            mostrarAlerta("Error de navegación", "Error al abrir vista de socio: " + e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        if (!validarFormulario()) {
            return;
        }
        if (prestamoRepository == null) {
            mostrarAlerta("Error interno", "No se ha inicializado el repositorio de préstamos.");
            return;
        }

        try {
            Prestamo prestamoConstruido = construirPrestamoDesdeFormulario();

            if (prestamoEditar == null) {
                prestamoRepository.registrarPrestamo(prestamoConstruido);
                mostrarMensaje("Préstamo registrado correctamente.");
            } else {
                prestamoRepository.actualizarPrestamo(prestamoConstruido);
                mostrarMensaje("Préstamo actualizado correctamente.");
            }

            cerrarVentana();
        } catch (Exception e) {
            mostrarAlerta("No se pudo guardar el préstamo", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    // --- Construcción y validación ---

    private Prestamo construirPrestamoDesdeFormulario() {
        String codigo = txtCodigo.getText().trim();
        String titulo = txtTitulo.getText().trim();
        int anioPublicacion = Integer.parseInt(txtAnio.getText().trim());
        int diasPrestamo = Integer.parseInt(txtDias.getText().trim());
        Socio socio = cmbSocio.getValue();
        String tipo = cmbTipo.getValue();

        // Si es nuevo, usa fecha actual, estado "Prestado" y 0 renovaciones.
        // Si se está editando, conserva los valores originales del préstamo.
        LocalDate fechaPrestamo = (prestamoEditar != null) ? prestamoEditar.getFechaPrestamo() : LocalDate.now();
        String estado = (prestamoEditar != null) ? prestamoEditar.getEstado() : "Prestado";

        if ("Libro".equals(tipo)) {
            int paginas = Integer.parseInt(txtLibroPaginas.getText().trim());
            String genero = cmbLibroGenero.getValue();
            int renovaciones = (prestamoEditar instanceof PrestamoLibro)
                    ? ((PrestamoLibro) prestamoEditar).getRenovaciones() : 0;

            return new PrestamoLibro(
                    codigo, titulo, anioPublicacion, fechaPrestamo,
                    diasPrestamo, estado, socio, paginas, genero, renovaciones
            );
        } else if ("Revista".equals(tipo)) {
            int numeroEdicion = Integer.parseInt(txtRevistaEdicion.getText().trim());
            String periodicidad = cmbRevistaPeriodicidad.getValue();
            int renovaciones = (prestamoEditar instanceof PrestamoRevista)
                    ? ((PrestamoRevista) prestamoEditar).getRenovaciones() : 0;

            return new PrestamoRevista(
                    codigo, titulo, anioPublicacion, fechaPrestamo,
                    diasPrestamo, estado, socio, numeroEdicion, periodicidad, renovaciones
            );
        } else {
            String nivel = cmbTesisNivel.getValue();
            int paginas = Integer.parseInt(txtTesisPaginas.getText().trim());

            return new PrestamoTesis(
                    codigo, titulo, anioPublicacion, fechaPrestamo,
                    diasPrestamo, estado, socio, nivel, paginas
            );
        }
    }

    private boolean validarFormulario() {
        if (txtCodigo.getText() == null || txtCodigo.getText().trim().isEmpty()
                || txtTitulo.getText() == null || txtTitulo.getText().trim().isEmpty()
                || txtAnio.getText() == null || txtAnio.getText().trim().isEmpty()
                || txtDias.getText() == null || txtDias.getText().trim().isEmpty()
                || cmbTipo.getValue() == null
                || cmbSocio.getValue() == null) {
            mostrarMensaje("Complete todos los campos obligatorios del préstamo.");
            return false;
        }

        try {
            Integer.parseInt(txtAnio.getText().trim());
            int dias = Integer.parseInt(txtDias.getText().trim());
            if (dias <= 0) {
                mostrarMensaje("Los días de préstamo deben ser mayores a cero.");
                return false;
            }
        } catch (NumberFormatException e) {
            mostrarMensaje("El año de publicación y los días deben ser valores numéricos.");
            return false;
        }

        String tipo = cmbTipo.getValue();
        try {
            if ("Libro".equals(tipo)) {
                if (txtLibroPaginas.getText() == null || txtLibroPaginas.getText().trim().isEmpty()
                        || cmbLibroGenero.getValue() == null) {
                    mostrarMensaje("Complete los datos específicos del libro.");
                    return false;
                }
                int paginas = Integer.parseInt(txtLibroPaginas.getText().trim());
                if (paginas < 1 || paginas > 3000) {
                    mostrarMensaje("Las páginas del libro deben estar entre 1 y 3000.");
                    return false;
                }
            } else if ("Revista".equals(tipo)) {
                if (txtRevistaEdicion.getText() == null || txtRevistaEdicion.getText().trim().isEmpty()
                        || cmbRevistaPeriodicidad.getValue() == null) {
                    mostrarMensaje("Complete los datos específicos de la revista.");
                    return false;
                }
                int edicion = Integer.parseInt(txtRevistaEdicion.getText().trim());
                if (edicion < 1 || edicion > 999) {
                    mostrarMensaje("El número de edición debe estar entre 1 y 999.");
                    return false;
                }
            } else if ("Tesis".equals(tipo)) {
                if (cmbTesisNivel.getValue() == null
                        || txtTesisPaginas.getText() == null || txtTesisPaginas.getText().trim().isEmpty()) {
                    mostrarMensaje("Complete los datos específicos de la tesis.");
                    return false;
                }
                int paginas = Integer.parseInt(txtTesisPaginas.getText().trim());
                if (paginas < 1 || paginas > 1000) {
                    mostrarMensaje("Las páginas de la tesis deben estar entre 1 y 1000.");
                    return false;
                }
            }
        } catch (NumberFormatException e) {
            mostrarMensaje("Los campos de páginas o edición deben ser numéricos.");
            return false;
        }

        return true;
    }

    private void cargarSocios() {
        try {
            SocioRepository socioRepository = new SocioRepository();
            List<Socio> socios = socioRepository.listarTodos(); // o listar() / obtenerTodos()
            cmbSocio.getItems().setAll(socios);
        } catch (Exception e) {
            mostrarAlerta("Error al cargar socios", e.getMessage());
        }
    }

    private void actualizarPanelesPorTipo(String tipo) {
        panelLibro.setDisable(!"Libro".equals(tipo));
        panelRevista.setDisable(!"Revista".equals(tipo));
        panelTesis.setDisable(!"Tesis".equals(tipo));
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    private void mostrarMensaje(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Préstamos");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}