package cl.motorfix.model;

/**
 * Clase padre ABSTRACTA: concepto general de un vehiculo atendido en MotorFix.
 * - No se puede instanciar directamente.
 * - Implementa la interfaz Facturable (deja calcularCostoTotal() para las hijas).
 * - Declara el metodo abstracto calcularDetalleServicio().
 */
public abstract class VehiculoEnServicio implements Facturable {

    private String patente;
    private String marca;
    private String modelo;
    private String duenoNombre;
    private String problemaReportado;
    private double costoEstimado;
    private String fechaLimite; // formato dd/MM/yyyy

    protected VehiculoEnServicio(String patente, String marca, String modelo, String duenoNombre,
                                 String problemaReportado, double costoEstimado, String fechaLimite) {
        this.patente = patente;
        this.marca = marca;
        this.modelo = modelo;
        this.duenoNombre = duenoNombre;
        this.problemaReportado = problemaReportado;
        this.costoEstimado = costoEstimado;
        this.fechaLimite = fechaLimite;
    }

    /** Cada hija redefine este metodo con su propio detalle (polimorfismo). */
    public abstract String calcularDetalleServicio();

    // Valores por defecto para la tabla; las hijas los redefinen.
    public String getTipoServicioMostrar() { return "General"; }
    public String getRepuestoStockMostrar() { return "-"; }
    public String getDisponibleTiendaMostrar() { return "-"; }

    public String getPatente() { return patente; }
    public void setPatente(String patente) { this.patente = patente; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getDuenoNombre() { return duenoNombre; }
    public void setDuenoNombre(String duenoNombre) { this.duenoNombre = duenoNombre; }
    public String getProblemaReportado() { return problemaReportado; }
    public void setProblemaReportado(String problemaReportado) { this.problemaReportado = problemaReportado; }
    public double getCostoEstimado() { return costoEstimado; }
    public void setCostoEstimado(double costoEstimado) { this.costoEstimado = costoEstimado; }
    public String getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(String fechaLimite) { this.fechaLimite = fechaLimite; }

    @Override
    public String toString() {
        return patente + " - " + marca + " " + modelo + " (" + duenoNombre + ")";
    }
}
