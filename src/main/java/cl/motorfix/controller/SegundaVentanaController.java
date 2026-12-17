package cl.motorfix.controller;

import cl.motorfix.exception.AccesoDatosException;
import cl.motorfix.exception.ValidacionException;
import cl.motorfix.model.Repuesto;
import cl.motorfix.model.VehiculoConRepuestos;
import cl.motorfix.model.VehiculoEnServicio;
import cl.motorfix.model.VehiculoReparacion;
import cl.motorfix.repository.RepuestoRepository;
import cl.motorfix.repository.VehiculoRepository;
import cl.motorfix.util.Alertas;
import cl.motorfix.util.Formato;
import cl.motorfix.util.Validador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Segunda ventana: buscar repuestos por modelo, registrar/editar vehiculos y registrar repuestos.
 * Recibe por constructor los repositorios, un callback para refrescar la ventana principal,
 * el vehiculo a editar (o null) y un modelo sugerido (o null).
 */
public class SegundaVentanaController {

    private static final String TIPO_REPARACION = "Reparación";
    private static final String TIPO_REPUESTO = "Venta de repuesto";

    private final VehiculoRepository vehiculoRepository;
    private final RepuestoRepository repuestoRepository;
    private final Runnable alActualizarDatos;
    private final VehiculoEnServicio vehiculoEnEdicion;
    private final String modeloSugerido;

    @FXML private TabPane tabPane;

    // Pestana 1: busqueda
    @FXML private TextField txtBuscarModelo;
    @FXML private CheckBox chkSoloDisponibles;
    @FXML private TableView<Repuesto> tablaRepuestos;
    @FXML private TableColumn<Repuesto, String> colRCodigo, colRNombre, colRModelos, colRStock, colRDisponible, colRPrecio;
    @FXML private Label lblResultados;

    // Pestana 2: vehiculo
    @FXML private TextField txtPatente, txtMarca, txtModelo, txtDueno, txtProblema, txtCosto, txtFecha;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private GridPane panelReparacion, panelRepuesto;
    @FXML private TextField txtTipoServicio, txtHoras;
    @FXML private ComboBox<Repuesto> cmbRepuesto;
    @FXML private Label lblInfoRepuesto;
    @FXML private Button btnGuardarVehiculo;

    // Pestana 3: repuesto
    @FXML private TextField txtRCodigo, txtRNombre, txtRModelos, txtRStock, txtRPrecio;
    @FXML private CheckBox chkRDisponible;

    public SegundaVentanaController(VehiculoRepository vehiculoRepository, RepuestoRepository repuestoRepository,
                                    Runnable alActualizarDatos, VehiculoEnServicio vehiculoEnEdicion,
                                    String modeloSugerido) {
        this.vehiculoRepository = vehiculoRepository;
        this.repuestoRepository = repuestoRepository;
        this.alActualizarDatos = alActualizarDatos;
        this.vehiculoEnEdicion = vehiculoEnEdicion;
        this.modeloSugerido = modeloSugerido;
    }

    @FXML
    public void initialize() {
        configurarTablaRepuestos();
        configurarFormularioVehiculo();
        buscarRepuestos("");
        recargarComboRepuestos();

        if (vehiculoEnEdicion != null) {
            prepararEdicion();
        } else if (modeloSugerido != null && !modeloSugerido.isBlank()) {
            txtBuscarModelo.setText(modeloSugerido); // dato recibido desde la ventana principal
        }
    }

    // ------------------------------------------------------------------ busqueda
    private void configurarTablaRepuestos() {
        colRCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colRNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colRModelos.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelosCompatiblesTexto()));
        colRStock.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getStock())));
        colRDisponible.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isDisponibleTienda() ? "Sí" : "No"));
        colRPrecio.setCellValueFactory(c -> new SimpleStringProperty(Formato.moneda(c.getValue().getPrecio())));
        tablaRepuestos.setPlaceholder(new Label("No hay repuestos para ese modelo"));

        txtBuscarModelo.textProperty().addListener((obs, anterior, nuevo) -> buscarRepuestos(nuevo));
        chkSoloDisponibles.selectedProperty().addListener((obs, anterior, nuevo) -> buscarRepuestos(txtBuscarModelo.getText()));
    }

    private void buscarRepuestos(String modelo) {
        try {
            boolean solo = chkSoloDisponibles.isSelected();
            List<Repuesto> lista;
            if (modelo == null || modelo.isBlank()) {
                lista = repuestoRepository.listar();
                if (solo) {
                    lista.removeIf(r -> !r.isDisponibleTienda() || r.getStock() <= 0);
                }
            } else {
                lista = repuestoRepository.buscarPorModelo(modelo, solo); // usa la sobrecarga
            }
            tablaRepuestos.setItems(FXCollections.observableArrayList(lista));
            lblResultados.setText(lista.size() + " repuesto(s) encontrado(s)");
        } catch (AccesoDatosException e) {
            Alertas.error(e.getMessage());
        }
    }

    // ------------------------------------------------------------------ formulario de vehiculo
    private void configurarFormularioVehiculo() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_REPARACION, TIPO_REPUESTO));
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> mostrarPanelSegunTipo(nuevo));
        cmbTipo.setValue(TIPO_REPARACION);

        cmbRepuesto.setConverter(new StringConverter<>() {
            @Override public String toString(Repuesto r) { return r == null ? "" : r.toString(); }
            @Override public Repuesto fromString(String texto) { return null; }
        });
        cmbRepuesto.valueProperty().addListener((obs, anterior, r) -> lblInfoRepuesto.setText(r == null ? "" :
                "Stock: " + r.getStock() + " | "
                        + (r.isDisponibleTienda() ? "Disponible en tienda" : "No disponible en tienda")
                        + " | Precio: " + Formato.moneda(r.getPrecio())));
    }

    private void mostrarPanelSegunTipo(String tipo) {
        boolean esReparacion = TIPO_REPARACION.equals(tipo);
        panelReparacion.setVisible(esReparacion);
        panelReparacion.setManaged(esReparacion);
        panelRepuesto.setVisible(!esReparacion);
        panelRepuesto.setManaged(!esReparacion);
    }

    private void recargarComboRepuestos() {
        try {
            cmbRepuesto.setItems(FXCollections.observableArrayList(repuestoRepository.listar()));
        } catch (AccesoDatosException e) {
            Alertas.error(e.getMessage());
        }
    }

    /** Modo edicion: rellena el formulario con el vehiculo recibido y bloquea patente y tipo. */
    private void prepararEdicion() {
        VehiculoEnServicio v = vehiculoEnEdicion;
        txtPatente.setText(v.getPatente());
        txtPatente.setDisable(true);
        txtMarca.setText(v.getMarca());
        txtModelo.setText(v.getModelo());
        txtDueno.setText(v.getDuenoNombre());
        txtProblema.setText(v.getProblemaReportado());
        txtCosto.setText(String.valueOf(v.getCostoEstimado()));
        txtFecha.setText(v.getFechaLimite());
        cmbTipo.setDisable(true);

        if (v instanceof VehiculoReparacion r) {
            cmbTipo.setValue(TIPO_REPARACION);
            txtTipoServicio.setText(r.getTipoServicio());
            txtHoras.setText(String.valueOf(r.getHorasManoObra()));
        } else if (v instanceof VehiculoConRepuestos c) {
            cmbTipo.setValue(TIPO_REPUESTO);
            for (Repuesto repuesto : cmbRepuesto.getItems()) {
                if (repuesto.getCodigo().equals(c.getCodigoRepuesto())) {
                    cmbRepuesto.setValue(repuesto);
                }
            }
        }
        btnGuardarVehiculo.setText("Actualizar vehículo");
        tabPane.getSelectionModel().select(1);
    }

    @FXML
    private void guardarVehiculo() {
        try {
            boolean edicion = vehiculoEnEdicion != null;
            String patente = edicion ? vehiculoEnEdicion.getPatente()
                    : Validador.requerido(txtPatente.getText(), "Patente").toUpperCase();
            String dueno = Validador.requerido(txtDueno.getText(), "Dueño");
            String marca = Validador.requerido(txtMarca.getText(), "Marca");
            String modelo = Validador.requerido(txtModelo.getText(), "Modelo");
            String problema = Validador.requerido(txtProblema.getText(), "Problema reportado");
            double costo = Validador.decimalPositivo(txtCosto.getText(), "Costo estimado");
            String fecha = Validador.fecha(txtFecha.getText());

            if (!edicion && vehiculoRepository.existe(patente)) {
                throw new ValidacionException("Ya existe un vehículo registrado con la patente " + patente + ".");
            }

            VehiculoEnServicio vehiculo;
            if (TIPO_REPARACION.equals(cmbTipo.getValue())) {
                String tipoServicio = Validador.requerido(txtTipoServicio.getText(), "Tipo de servicio");
                int horas = Validador.enteroNoNegativo(txtHoras.getText(), "Horas de mano de obra");
                vehiculo = new VehiculoReparacion(patente, marca, modelo, dueno, problema, costo, fecha,
                        tipoServicio, horas);
            } else {
                Repuesto repuesto = cmbRepuesto.getValue();
                if (repuesto == null) {
                    throw new ValidacionException("Debe seleccionar un repuesto del catálogo.");
                }
                vehiculo = new VehiculoConRepuestos(patente, marca, modelo, dueno, problema, costo, fecha, repuesto);
            }

            if (edicion) {
                vehiculoRepository.actualizar(vehiculo);
            } else {
                vehiculoRepository.registrar(vehiculo);
            }
            alActualizarDatos.run(); // refresca la tabla de la ventana principal
            Alertas.info("Vehículo " + patente + (edicion ? " actualizado" : " registrado") + " correctamente.\n"
                    + vehiculo.calcularDetalleServicio());

            if (edicion) {
                tabPane.getScene().getWindow().hide();
            } else {
                limpiarFormularioVehiculo();
            }
        } catch (ValidacionException e) {
            Alertas.advertencia(e.getMessage());
        } catch (AccesoDatosException e) {
            Alertas.error(e.getMessage());
        }
    }

    private void limpiarFormularioVehiculo() {
        for (TextField campo : new TextField[]{txtPatente, txtMarca, txtModelo, txtDueno, txtProblema,
                txtCosto, txtFecha, txtTipoServicio, txtHoras}) {
            campo.clear();
        }
        cmbRepuesto.setValue(null);
    }

    // ------------------------------------------------------------------ formulario de repuesto
    @FXML
    private void guardarRepuesto() {
        try {
            String codigo = Validador.requerido(txtRCodigo.getText(), "Código").toUpperCase();
            String nombre = Validador.requerido(txtRNombre.getText(), "Nombre");
            String textoModelos = Validador.requerido(txtRModelos.getText(), "Modelos compatibles");
            int stock = Validador.enteroNoNegativo(txtRStock.getText(), "Stock");
            double precio = Validador.decimalPositivo(txtRPrecio.getText(), "Precio");

            List<String> modelos = Arrays.stream(textoModelos.split(","))
                    .map(String::trim)
                    .filter(m -> !m.isEmpty())
                    .distinct()
                    .collect(Collectors.toList());
            if (modelos.isEmpty()) {
                throw new ValidacionException("Indique al menos un modelo compatible.");
            }
            if (repuestoRepository.existe(codigo)) {
                throw new ValidacionException("Ya existe un repuesto con el código " + codigo + ".");
            }

            repuestoRepository.registrar(new Repuesto(codigo, nombre, modelos, stock,
                    chkRDisponible.isSelected(), precio));
            Alertas.info("Repuesto " + codigo + " registrado correctamente.");
            for (TextField campo : new TextField[]{txtRCodigo, txtRNombre, txtRModelos, txtRStock, txtRPrecio}) {
                campo.clear();
            }
            chkRDisponible.setSelected(true);
            buscarRepuestos(txtBuscarModelo.getText());
            recargarComboRepuestos();
        } catch (ValidacionException e) {
            Alertas.advertencia(e.getMessage());
        } catch (AccesoDatosException e) {
            Alertas.error(e.getMessage());
        }
    }
}
