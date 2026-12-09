package cl.duoc.bibliotecamunicipal.controller;

import cl.duoc.bibliotecamunicipal.model.PrestamoLibro;
import cl.duoc.bibliotecamunicipal.model.PrestamoRevista;
import cl.duoc.bibliotecamunicipal.model.PrestamoTesis;
import cl.duoc.bibliotecamunicipal.model.Socio;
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

public class FormularioPrestamoController {

    @FXML
    private Button btnCancelar;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnNuevoSocio;

    @FXML
    private ComboBox<String> cmbLibroGenero;

    @FXML
    private ComboBox<String> cmbRevistaPeriodicidad;

    @FXML
    private ComboBox<Socio> cmbSocio;

    @FXML
    private ComboBox<String> cmbTesisNivel;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private Label lblTituloFormulario;

    @FXML
    private TitledPane panelLibro;

    @FXML
    private TitledPane panelRevista;

    @FXML
    private TitledPane panelTesis;

    @FXML
    private TextField txtAnio;

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtDias;

    @FXML
    private TextField txtLibroPaginas;

    @FXML
    private TextField txtRevistaEdicion;

    @FXML
    private TextField txtTesisPaginas;

    @FXML
    private TextField txtTitulo;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Libro", "Revista", "Tesis"));
        cmbLibroGenero.setItems(FXCollections.observableArrayList(PrestamoLibro.GENEROS));
        cmbRevistaPeriodicidad.setItems(FXCollections.observableArrayList(PrestamoRevista.PERIODICIDADES));
        cmbTesisNivel.setItems(FXCollections.observableArrayList(PrestamoTesis.NIVELES));

        cmbTipo.valueProperty().addListener((obs, anterior, nuevoTipo) -> actualizarPanelesPorTipo(nuevoTipo));
    }

    // --- Acciones de navegación y operaciones ---

    @FXML
    private void onNuevoSocio() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/bibliotecamunicipal/view/formulario-socio-view.fxml"));
            Parent root = loader.load();

            Stage modal = new Stage();
            modal.setTitle("Nuevo Socio");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(btnNuevoSocio.getScene().getWindow());
            modal.setScene(new Scene(root));
            modal.showAndWait();

            cargarSocios();
        } catch (IOException e) {
            mostrarMensaje("Error al abrir vista formulario-socio: " + e.getMessage());
        }
    }

    // --- Métodos de apoyo ---

    private void cargarSocios() {
        // cargar lista de socios disponibles desde el repositorio cuando esté implementado
    }

    private void actualizarPanelesPorTipo(String tipo) {
        panelLibro.setDisable(!"Libro".equals(tipo));
        panelRevista.setDisable(!"Revista".equals(tipo));
        panelTesis.setDisable(!"Tesis".equals(tipo));
    }

    private void mostrarMensaje(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Préstamos");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}