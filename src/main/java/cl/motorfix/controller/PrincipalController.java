package cl.motorfix.controller;

import cl.motorfix.exception.AccesoDatosException;
import cl.motorfix.model.VehiculoEnServicio;
import cl.motorfix.repository.RepuestoRepository;
import cl.motorfix.repository.VehiculoRepository;
import cl.motorfix.util.Alertas;
import cl.motorfix.util.Formato;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

/** CONTROLADOR de la ventana principal. Solo habla con los Repository (nunca con el DAO). */
public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<VehiculoEnServicio> tabla;
    @FXML private TableColumn<VehiculoEnServicio, String> colPatente, colMarca, colModelo, colDueno, colProblema,
            colTipoServicio, colRepuestoStock, colDisponible, colCosto, colFecha;
    @FXML private Label lblEstado;
    @FXML private Label lblDetalle;

    private final VehiculoRepository vehiculoRepository;
    private final RepuestoRepository repuestoRepository;

    private final ObservableList<VehiculoEnServicio> datos = FXCollections.observableArrayList();
    private FilteredList<VehiculoEnServicio> filtrados;

    public PrincipalController(VehiculoRepository vehiculoRepository, RepuestoRepository repuestoRepository) {
        this.vehiculoRepository = vehiculoRepository;
        this.repuestoRepository = repuestoRepository;
    }

    /** Se ejecuta automaticamente cuando JavaFX termino de cargar el FXML e inyectar los @FXML. */
    @FXML
    public void initialize() {
        configurarColumnas();
        configurarTablaYFiltro();
        cargarDatos();
    }

    private void configurarColumnas() {
        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
        colDueno.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDuenoNombre()));
        colProblema.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProblemaReportado()));
        // Los metodos "Mostrar" son polimorficos: cada subtipo entrega su propio valor
        colTipoServicio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoServicioMostrar()));
        colRepuestoStock.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRepuestoStockMostrar()));
        colDisponible.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDisponibleTiendaMostrar()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(Formato.moneda(c.getValue().getCostoEstimado())));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaLimite()));
    }

    /**
     * ObservableList -> FilteredList -> SortedList -> TableView.
     * El listener del campo de texto cambia el predicado en cada tecla (escribir o borrar), sin boton "Buscar".
     */
    private void configurarTablaYFiltro() {
        filtrados = new FilteredList<>(datos, v -> true);
        SortedList<VehiculoEnServicio> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);
        tabla.setPlaceholder(new Label("No hay vehículos que coincidan"));

        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> {
            filtrados.setPredicate(v -> coincide(v, nuevo)); // texto vacio => todas las filas
            actualizarEstado();
        });

        tabla.getSelectionModel().selectedItemProperty().addListener((observable, anterior, v) ->
                lblDetalle.setText(v == null ? "" : v.calcularDetalleServicio())); // polimorfismo
    }

    private boolean coincide(VehiculoEnServicio v, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String t = texto.trim().toLowerCase();
        return contiene(v.getPatente(), t) || contiene(v.getMarca(), t) || contiene(v.getModelo(), t)
                || contiene(v.getDuenoNombre(), t) || contiene(v.getProblemaReportado(), t)
                || contiene(v.getTipoServicioMostrar(), t) || contiene(v.getRepuestoStockMostrar(), t);
    }

    private boolean contiene(String campo, String texto) {
        return campo != null && campo.toLowerCase().contains(texto);
    }

    /** Recarga desde la BD y refresca la tabla. La invoca tambien la segunda ventana (callback). */
    public void cargarDatos() {
        try {
            vehiculoRepository.cargar();
            datos.setAll(vehiculoRepository.listar());
            actualizarEstado();
        } catch (AccesoDatosException e) {
            Alertas.error(e.getMessage());
        }
    }

    private void actualizarEstado() {
        lblEstado.setText(filtrados.size() + " de " + datos.size() + " vehículo(s) mostrados  |  "
                + "Total estimado de todos los servicios: " + Formato.moneda(vehiculoRepository.calcularTotalEstimado()));
    }

    @FXML
    private void abrirRegistro() {
        VehiculoEnServicio seleccionado = tabla.getSelectionModel().getSelectedItem();
        // Se transfiere el modelo del vehiculo seleccionado para sugerir la busqueda de repuestos
        abrirSegundaVentana(null, seleccionado == null ? null : seleccionado.getModelo());
    }

    @FXML
    private void editarSeleccionado() {
        VehiculoEnServicio seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.advertencia("Seleccione un vehículo de la tabla para editarlo.");
            return;
        }
        abrirSegundaVentana(seleccionado, null);
    }

    @FXML
    private void eliminarSeleccionado() {
        VehiculoEnServicio seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.advertencia("Seleccione un vehículo de la tabla para eliminarlo.");
            return;
        }
        if (Alertas.confirmar("¿Eliminar el vehículo " + seleccionado.getPatente()
                + " de " + seleccionado.getDuenoNombre() + "?")) {
            try {
                vehiculoRepository.eliminar(seleccionado.getPatente());
                cargarDatos();
            } catch (AccesoDatosException e) {
                Alertas.error(e.getMessage());
            }
        }
    }

    @FXML
    private void limpiarBusqueda() {
        txtBuscar.clear();
    }

    /** Navegacion: abre la segunda ventana pasandole (por constructor) repositorios, callback y datos. */
    private void abrirSegundaVentana(VehiculoEnServicio vehiculoAEditar, String modeloSugerido) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/cl/motorfix/view/segunda_ventana.fxml"));
            cargador.setControllerFactory(tipo -> new SegundaVentanaController(
                    vehiculoRepository, repuestoRepository, this::cargarDatos, vehiculoAEditar, modeloSugerido));
            Parent raiz = cargador.load();

            Stage ventana = new Stage();
            ventana.setTitle(vehiculoAEditar == null ? "MotorFix - Repuestos y registro" : "MotorFix - Editar vehículo");
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.initModality(Modality.NONE);
            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(getClass().getResource("/cl/motorfix/view/estilos.css").toExternalForm());
            ventana.setScene(escena);
            ventana.show();
        } catch (IOException e) {
            Alertas.error("No se pudo abrir la ventana: " + e.getMessage());
        }
    }
}
