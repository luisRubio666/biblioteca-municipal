package cl.duoc.bibliotecamunicipal.controller;

import cl.duoc.bibliotecamunicipal.dao.PersistenciaException;
import cl.duoc.bibliotecamunicipal.model.*;
import cl.duoc.bibliotecamunicipal.repository.PrestamoRepository;
import cl.duoc.bibliotecamunicipal.repository.SocioRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class FormularioPrestamoController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtDias;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Socio> cmbSocio;
    @FXML private Button btnNuevoSocio;

    @FXML private TitledPane panelLibro;
    @FXML private TextField txtLibroPaginas;
    @FXML private ComboBox<String> cmbLibroGenero;

    @FXML private TitledPane panelRevista;
    @FXML private TextField txtRevistaEdicion;
    @FXML private ComboBox<String> cmbRevistaPeriodicidad;

    @FXML private TitledPane panelTesis;
    @FXML private ComboBox<String> cmbTesisNivel;
    @FXML private TextField txtTesisPaginas;

    private PrestamoRepository prestamoRepository;
    private SocioRepository socioRepository;
    private Prestamo prestamoEnEdicion;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Libro", "Revista", "Tesis"));
        cmbLibroGenero.setItems(FXCollections.observableArrayList(PrestamoLibro.GENEROS));
        cmbRevistaPeriodicidad.setItems(FXCollections.observableArrayList(PrestamoRevista.PERIODICIDADES));
        cmbTesisNivel.setItems(FXCollections.observableArrayList(PrestamoTesis.NIVELES));

        cmbTipo.valueProperty().addListener((obs, anterior, nuevoTipo) -> actualizarPanelesPorTipo(nuevoTipo));
    }

    private void actualizarPanelesPorTipo(String tipo) {
        panelLibro.setDisable(!"Libro".equals(tipo));
        panelRevista.setDisable(!"Revista".equals(tipo));
        panelTesis.setDisable(!"Tesis".equals(tipo));
    }
}
