package cl.duoc.bibliotecamunicipal.controller;

import cl.duoc.bibliotecamunicipal.dao.PersistenciaException;
import cl.duoc.bibliotecamunicipal.model.Socio;
import cl.duoc.bibliotecamunicipal.repository.SocioRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.util.Optional;

public class FormularioSocioController {

    @FXML
    private Label lblTituloFormulario;

    @FXML
    private TextField txtRut;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtTelefono;

    @FXML
    private Button btnLimpiar;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnActualizar;

    @FXML
    private Button btnEliminar;

    @FXML
    private Button btnCancelar;

    @FXML
    private TableView<Socio> tblSocios;

    @FXML
    private TableColumn<Socio, String> colRut;

    @FXML
    private TableColumn<Socio, String> colNombre;

    @FXML
    private TableColumn<Socio, String> colTelefono;

    private final SocioRepository socioRepository = new SocioRepository();
    private final ObservableList<Socio> listaSocios = FXCollections.observableArrayList();
    private Socio socioSeleccionado;

    @FXML
    public void initialize() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rutFormateado"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));

        tblSocios.setItems(listaSocios);

        tblSocios.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                seleccionarSocio(actual);
            }
        });

        cargarSocios();
    }

    private void cargarSocios() {
        try {
            listaSocios.setAll(socioRepository.listarTodos());
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al cargar socios: " + e.getMessage());
        }
    }

    private void seleccionarSocio(Socio socio) {
        this.socioSeleccionado = socio;
        txtRut.setText(socio.getRut());
        txtNombre.setText(socio.getNombre());
        txtTelefono.setText(socio.getTelefono());

        // El RUT no se puede modificar al actualizar
        txtRut.setDisable(true);
        btnGuardar.setDisable(true);
        btnActualizar.setDisable(false);
        btnEliminar.setDisable(false);
    }

    @FXML
    private void onGuardar() {
        try {
            String rut = txtRut.getText();
            String nombre = txtNombre.getText();
            String telefono = txtTelefono.getText();

            Socio nuevoSocio = new Socio(rut, nombre, telefono);
            socioRepository.registrarSocio(nuevoSocio);

            mostrarMensaje("Socio registrado correctamente.");
            limpiarFormulario();
            cargarSocios();
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al guardar socio: " + e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        if (socioSeleccionado == null) {
            mostrarMensaje("Seleccione un socio de la tabla para actualizar.");
            return;
        }

        try {
            String rut = socioSeleccionado.getRut();
            String nombre = txtNombre.getText();
            String telefono = txtTelefono.getText();

            Socio socioActualizado = new Socio(rut, nombre, telefono);
            socioRepository.actualizarSocio(socioActualizado);

            mostrarMensaje("Socio actualizado correctamente.");
            limpiarFormulario();
            cargarSocios();
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al actualizar socio: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        if (socioSeleccionado == null) {
            mostrarMensaje("Seleccione un socio de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Está seguro de eliminar al socio " + socioSeleccionado.getNombre()
                + " (" + socioSeleccionado.getRut() + ")?");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                socioRepository.eliminarSocio(socioSeleccionado.getRut());
                mostrarMensaje("Socio eliminado correctamente.");
                limpiarFormulario();
                cargarSocios();
            } catch (IllegalArgumentException | IllegalStateException e) {
                mostrarMensaje(e.getMessage());
            } catch (PersistenciaException e) {
                mostrarMensaje("Error al eliminar socio: " + e.getMessage());
            }
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
    }

    private void limpiarFormulario() {
        socioSeleccionado = null;
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();

        txtRut.setDisable(false);
        btnGuardar.setDisable(false);
        btnActualizar.setDisable(true);
        btnEliminar.setDisable(true);
        tblSocios.getSelectionModel().clearSelection();
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    private void mostrarMensaje(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Socios");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}