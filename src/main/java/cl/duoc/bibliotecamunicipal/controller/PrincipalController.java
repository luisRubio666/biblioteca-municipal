package cl.duoc.bibliotecamunicipal.controller;

import cl.duoc.bibliotecamunicipal.dao.PrestamoDAO;
import cl.duoc.bibliotecamunicipal.dao.PrestamoJdbcDAO;
import cl.duoc.bibliotecamunicipal.model.Prestamo;
import cl.duoc.bibliotecamunicipal.repository.PrestamoRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class PrincipalController {

    @FXML private ComboBox<String> cmbFiltrarTipo;

    @FXML private TableColumn<Prestamo, String> colCodigo;
    @FXML private TableColumn<Prestamo, String> colCosto;
    @FXML private TableColumn<Prestamo, String> colFechaPrestamo;
    @FXML private TableColumn<Prestamo, String> colEstado;
    @FXML private TableColumn<Prestamo, String> colMulta;
    @FXML private TableColumn<Prestamo, String> colNombreSocio;
    @FXML private TableColumn<Prestamo, String> colTipo;
    @FXML private TableColumn<Prestamo, String> colTitulo;
    @FXML private TableColumn<Prestamo, String> colTotal;

    @FXML private Label lblTotalCobrar;
    @FXML private Label lblTotalPrestamos;
    @FXML private TextField txtBuscar;
    @FXML private TableView<Prestamo> tblPrestamos;

    private static final Locale LOCALE_CL = new Locale("es", "CL");
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(LOCALE_CL);

    private final ObservableList<Prestamo> listaPrestamos = FXCollections.observableArrayList();
    private FilteredList<Prestamo> listaFiltrada;


    private final PrestamoRepository prestamoRepository;

    public PrincipalController() {

        PrestamoDAO daoReal = new PrestamoJdbcDAO();
        this.prestamoRepository = new PrestamoRepository(daoReal);

    }

    @FXML
    private void initialize() {
        configurarColumnas();
        listaFiltrada = new FilteredList<>(listaPrestamos, p -> true);
        tblPrestamos.setItems(listaFiltrada);
        configurarFiltros();
        cargarPrestamos();
        tblPrestamos.setRowFactory(tabla -> new TableRow<Prestamo>() {
            @Override
            protected void updateItem(Prestamo prestamo, boolean vacia) {
                super.updateItem(prestamo, vacia);
                getStyleClass().removeAll("fila-solicitado", "fila-prestado", "fila-devuelto");
                if (!vacia && prestamo != null) {
                    if ("Solicitado".equals(prestamo.getEstado())) {
                        getStyleClass().add("fila-solicitado");
                    } else if ("Prestado".equals(prestamo.getEstado())) {
                        getStyleClass().add("fila-prestado");

                    } else if ("Atrasado".equals(prestamo.getEstado())) {
                        getStyleClass().add("fila-atrasado");
                    }else {
                        getStyleClass().add("fila-devuelto");
                    }
                }
            }
        });
    }

    // --- Acciones de navegación y operaciones ---

    @FXML
    private void onRegistrarPrestamo() {
        abrirModal("/cl/duoc/bibliotecamunicipal/view/formulario-prestamo-view.fxml", "Registrar Préstamo", null);
        cargarPrestamos();
    }

    @FXML
    private void onRegistrarSocio() {
        abrirModal("/cl/duoc/bibliotecamunicipal/view/formulario-socio-view.fxml", "Registrar Socio", null);
    }

    @FXML
    private void onEditar() {
        Prestamo seleccionado = obtenerPrestamoSeleccionado();
        if (seleccionado == null) {
            return;
        }
        if (seleccionado.isEstadoFinal()) {
            mostrarAlerta("Operación no permitida", "Un préstamo devuelto no puede editarse.");
            return;
        }
        abrirModal("/cl/duoc/bibliotecamunicipal/view/formulario-prestamo-view.fxml", "Editar Préstamo", seleccionado);
        cargarPrestamos();
    }

    @FXML
    private void onEliminar() {
        Prestamo seleccionado = obtenerPrestamoSeleccionado();
        if (seleccionado == null) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Deseas eliminar el préstamo " + seleccionado.getCodigo() + "?");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                prestamoRepository.eliminarPrestamo(seleccionado.getCodigo());
                cargarPrestamos();
                mostrarMensaje("Préstamo eliminado correctamente.");
            } catch (Exception e) {
                mostrarAlerta("Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Prestamo seleccionado = obtenerPrestamoSeleccionado();
        if (seleccionado == null) {
            return;
        }

        try {
            prestamoRepository.avanzarEstado(seleccionado.getCodigo());
            cargarPrestamos();
            mostrarMensaje("Estado del préstamo actualizado correctamente.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarAlerta("Operación no permitida", e.getMessage());
        } catch (Exception e) {
            mostrarAlerta("Error del sistema", "No se pudo actualizar el estado del préstamo en la base de datos.");
        }
    }

    @FXML
    private void onRenovar() {
        Prestamo seleccionado = obtenerPrestamoSeleccionado();
        if (seleccionado == null) {
            return;
        }

        try {
            prestamoRepository.renovarPrestamo(seleccionado.getCodigo());
            cargarPrestamos();
            mostrarMensaje("Préstamo renovado correctamente.");
        } catch (Exception e) {
            mostrarAlerta("Error al renovar", e.getMessage());
        }
    }


    private void configurarColumnas() {
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colFechaPrestamo.setCellValueFactory(cellData -> {
            LocalDate fecha = cellData.getValue().getFechaPrestamo();
            String texto = (fecha != null) ? fecha.format(formatoFecha) : "-";
            return new SimpleStringProperty(texto);
        });
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colNombreSocio.setCellValueFactory(cellData -> {
            Prestamo p = cellData.getValue();
            String nombre = (p.getSocio() != null) ? p.getSocio().getNombre() : "";
            return new SimpleStringProperty(nombre);
        });

        colCosto.setCellValueFactory(cellData -> {
            double total = prestamoRepository.obtenerTotal(cellData.getValue(), listaPrestamos);
            return new SimpleStringProperty(formatoMoneda.format(total));
        });

        colMulta.setCellValueFactory(cellData -> {
            double multa = cellData.getValue().calcularMulta();
            return new SimpleStringProperty(formatoMoneda.format(multa));
        });

        colTotal.setCellValueFactory(cellData -> {
            double costo = prestamoRepository.obtenerTotal(cellData.getValue(), listaPrestamos);
            double multa = cellData.getValue().calcularMulta();
            double total = costo + multa;
            return new SimpleStringProperty(formatoMoneda.format(total));
        });
    }

    private void configurarFiltros() {
        cmbFiltrarTipo.setItems(FXCollections.observableArrayList("Todos", "Libro", "Revista", "Tesis"));
        cmbFiltrarTipo.getSelectionModel().selectFirst();

        cmbFiltrarTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void cargarPrestamos() {
        listaPrestamos.clear();
        try {
            List<Prestamo> desdeBD = prestamoRepository.listarTodos();
            if (desdeBD != null) {
                listaPrestamos.addAll(desdeBD);
            }
            tblPrestamos.refresh();
        } catch (Exception e) {
            mostrarAlerta("Error al cargar préstamos", e.getMessage());
        }
        aplicarFiltros();
    }

    private void aplicarFiltros() {
        String tipoSeleccionado = cmbFiltrarTipo.getValue();
        String textoBusqueda = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase(LOCALE_CL);

        listaFiltrada.setPredicate(prestamo -> {
            boolean coincideTipo = (tipoSeleccionado == null || "Todos".equalsIgnoreCase(tipoSeleccionado))
                    || prestamo.getTipo().equalsIgnoreCase(tipoSeleccionado);

            if (!coincideTipo) {
                return false;
            }

            if (textoBusqueda.isEmpty()) {
                return true;
            }

            String codigo = prestamo.getCodigo() != null ? prestamo.getCodigo().toLowerCase(LOCALE_CL) : "";
            String titulo = prestamo.getTitulo() != null ? prestamo.getTitulo().toLowerCase(LOCALE_CL) : "";
            String socio = (prestamo.getSocio() != null && prestamo.getSocio().getNombre() != null)
                    ? prestamo.getSocio().getNombre().toLowerCase(LOCALE_CL) : "";

            return codigo.contains(textoBusqueda) || titulo.contains(textoBusqueda) || socio.contains(textoBusqueda);
        });

        actualizarResumen();
    }

    private Prestamo obtenerPrestamoSeleccionado() {
        Prestamo seleccionado = tblPrestamos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un préstamo en la tabla primero.");
            return null;
        }
        return seleccionado;
    }

    private void abrirModal(String rutaFxml, String titulo, Prestamo prestamoAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent root = loader.load();
            Object controller = loader.getController();
            if (controller instanceof FormularioPrestamoController) {
                FormularioPrestamoController formCtrl = (FormularioPrestamoController) controller;
                formCtrl.setPrestamoRepository(prestamoRepository);
                if (prestamoAEditar != null) {
                    formCtrl.setPrestamoEditar(prestamoAEditar);
                }
            }

            Stage stage = new Stage();
            stage.setTitle(titulo);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error de navegación", "No se pudo abrir la ventana: " + titulo + "\n" + e.getMessage());
        }
    }

    private void actualizarResumen() {
        int totalPrestamos = listaFiltrada.size();
        double totalPorCobrar = 0.0;

        for (Prestamo p : listaFiltrada) {
            totalPorCobrar += prestamoRepository.obtenerTotal(p, listaPrestamos);
        }

        lblTotalPrestamos.setText(String.valueOf(totalPrestamos));
        lblTotalCobrar.setText(formatoMoneda.format(totalPorCobrar));
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarMensaje(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Biblioteca Municipal");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}