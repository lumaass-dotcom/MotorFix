package cl.motorfix.model;

/**
 * Hija: vehiculo que requiere un repuesto de la tienda.
 * COLABORACION entre objetos: mantiene una referencia a un objeto Repuesto (asociacion),
 * y los datos del repuesto se consultan a traves de el (sin duplicarlos).
 */
public class VehiculoConRepuestos extends VehiculoEnServicio {

    /** Recargo por pedido especial cuando el repuesto no esta disponible en tienda (supuesto del caso). */
    public static final double RECARGO_PEDIDO_ESPECIAL = 0.10;

    private Repuesto repuesto;

    public VehiculoConRepuestos(String patente, String marca, String modelo, String duenoNombre,
                                String problemaReportado, double costoEstimado, String fechaLimite,
                                Repuesto repuesto) {
        super(patente, marca, modelo, duenoNombre, problemaReportado, costoEstimado, fechaLimite);
        this.repuesto = repuesto;
    }

    @Override
    public double calcularCostoTotal() {
        double total = getCostoEstimado() + repuesto.getPrecio();
        if (!repuesto.isDisponibleTienda()) {
            total = total * (1 + RECARGO_PEDIDO_ESPECIAL);
        }
        return total;
    }

    @Override
    public String calcularDetalleServicio() {
        String disponibilidad = repuesto.isDisponibleTienda()
                ? "disponible en tienda"
                : "NO disponible en tienda (recargo por pedido especial)";
        return "Repuesto " + repuesto.getNombre() + " (" + repuesto.getCodigo() + ") $" + (long) repuesto.getPrecio()
                + " | Stock: " + repuesto.getStock() + " | " + disponibilidad
                + " | Total: $" + (long) calcularCostoTotal();
    }

    @Override
    public String getTipoServicioMostrar() { return "Venta de repuesto"; }

    @Override
    public String getRepuestoStockMostrar() { return repuesto.getNombre() + " / " + repuesto.getStock(); }

    @Override
    public String getDisponibleTiendaMostrar() { return repuesto.isDisponibleTienda() ? "Sí" : "No"; }

    public Repuesto getRepuesto() { return repuesto; }
    public void setRepuesto(Repuesto repuesto) { this.repuesto = repuesto; }

    // Accesos directos con los nombres del caso de estudio (delegan en el objeto Repuesto)
    public String getCodigoRepuesto() { return repuesto.getCodigo(); }
    public String getNombreRepuesto() { return repuesto.getNombre(); }
    public int getStockDisponible() { return repuesto.getStock(); }
    public boolean isDisponibleEnTienda() { return repuesto.isDisponibleTienda(); }
    public double getPrecioRepuesto() { return repuesto.getPrecio(); }
}
