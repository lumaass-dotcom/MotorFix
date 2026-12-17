package cl.motorfix.model;

/** Hija: vehiculo que ingresa por una reparacion (se cobra mano de obra). */
public class VehiculoReparacion extends VehiculoEnServicio {

    /** Valor de la hora de mano de obra (supuesto del caso, ajustable). */
    public static final double VALOR_HORA_MANO_OBRA = 15000;

    private String tipoServicio;
    private int horasManoObra;

    public VehiculoReparacion(String patente, String marca, String modelo, String duenoNombre,
                              String problemaReportado, double costoEstimado, String fechaLimite,
                              String tipoServicio, int horasManoObra) {
        super(patente, marca, modelo, duenoNombre, problemaReportado, costoEstimado, fechaLimite);
        this.tipoServicio = tipoServicio;
        this.horasManoObra = horasManoObra;
    }

    @Override
    public double calcularCostoTotal() {
        return getCostoEstimado() + horasManoObra * VALOR_HORA_MANO_OBRA;
    }

    @Override
    public String calcularDetalleServicio() {
        return "Reparación de " + tipoServicio + " | " + horasManoObra + " h de mano de obra"
                + " | Problema: " + getProblemaReportado()
                + " | Total: $" + (long) calcularCostoTotal();
    }

    @Override
    public String getTipoServicioMostrar() { return tipoServicio; }

    public String getTipoServicio() { return tipoServicio; }
    public void setTipoServicio(String tipoServicio) { this.tipoServicio = tipoServicio; }
    public int getHorasManoObra() { return horasManoObra; }
    public void setHorasManoObra(int horasManoObra) { this.horasManoObra = horasManoObra; }
}
