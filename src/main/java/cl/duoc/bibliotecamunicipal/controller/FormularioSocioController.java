package cl.duoc.bibliotecamunicipal.controller;

import cl.duoc.bibliotecamunicipal.dao.PersistenciaException;
import cl.duoc.bibliotecamunicipal.model.Socio;
import cl.duoc.bibliotecamunicipal.repository.SocioRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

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
    private Button btnCancelar;

    @FXML
    private Button btnGuardar;

    private final SocioRepository socioRepository = new SocioRepository();

    @FXML
    private void onGuardar() {
        try {
            String rut = txtRut.getText();
            String nombre = txtNombre.getText();
            String telefono = txtTelefono.getText();

            Socio nuevoSocio = new Socio(rut, nombre, telefono);
            socioRepository.registrarSocio(nuevoSocio);

            mostrarMensaje("Socio registrado correctamente.");
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al guardar socio: " + e.getMessage());
        }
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