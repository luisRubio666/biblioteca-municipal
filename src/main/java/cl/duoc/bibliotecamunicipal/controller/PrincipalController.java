package cl.duoc.bibliotecamunicipal.controller;

import cl.duoc.bibliotecamunicipal.model.Prestamo;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PrincipalController {

    @FXML
    private Button btnAvanzarEstado;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnEliminar;

    @FXML
    private Button btnRegistrarPrestamo;


    @FXML
    private Button btnRegistrarSocio;

    @FXML
    private Button btnRenovar;

    @FXML
    private ComboBox<String> cmbFiltrarTipo;

    @FXML
    private TableColumn<Prestamo, String> colCodigo;

    @FXML
    private TableColumn<Prestamo, Double> colCosto;

    @FXML
    private TableColumn<Prestamo, String> colDetalle;

    @FXML
    private TableColumn<Prestamo, String> colEstado;

    @FXML
    private TableColumn<Prestamo, Double> colMulta;

    @FXML
    private TableColumn<Prestamo, String> colNombreSocio;

    @FXML
    private TableColumn<Prestamo, String> colTipo;

    @FXML
    private TableColumn<Prestamo, String> colTitulo;

    @FXML
    private TableColumn<Prestamo, String> colTotal;

    @FXML
    private Label lblTotalCobrar;

    @FXML
    private Label lblTotalPrestamos;

    @FXML
    private TableView<?> tblPrestamos;

    @FXML
    private TextField txtBuscar;

    @FXML
    private void initialize() {
        //  configurar columnas, filtros y estado inicial de la vista
    }

    // --- Acciones de navegación y operaciones ---

    @FXML
    private void onRegistrarPrestamo() {
        //  abrir vista formulario-prestamo
    }

    @FXML
    private void onRegistrarSocio() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/bibliotecamunicipal/view/formulario-socio-view.fxml"));
            Parent root = loader.load();

            Stage modal = new Stage();
            modal.setTitle("Registrar Nuevo Socio");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(btnRegistrarSocio.getScene().getWindow());
            modal.setScene(new Scene(root));
            modal.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void onEditar() {
        //  editar el préstamo seleccionado
    }

    @FXML
    private void onEliminar() {
        // eliminar el préstamo seleccionado
    }

    @FXML
    private void onAvanzarEstado() {
        //  avanzar el estado del préstamo seleccionado
    }

    @FXML
    private void onRenovar() {
        // renovar el préstamo seleccionado
    }

    // --- Métodos de apoyo ---

    private void actualizarResumen() {
        //  actualizar contadores y totales formateados con LOCALE_CL
    }

    private void mostrarMensaje(String mensaje) {
        //  mostrar mensaje informativo o de error en la vista
    }

}

