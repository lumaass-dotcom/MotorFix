package cl.motorfix.model;

import java.util.ArrayList;
import java.util.List;

/** Pieza del catalogo de la tienda. Un repuesto es compatible con varios modelos de vehiculo. */
public class Repuesto {

    private String codigo;
    private String nombre;
    private List<String> modelosCompatibles; // coleccion tipada
    private int stock;
    private boolean disponibleTienda;
    private double precio;

    public Repuesto(String codigo, String nombre, List<String> modelosCompatibles,
                    int stock, boolean disponibleTienda, double precio) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.modelosCompatibles = new ArrayList<>(modelosCompatibles);
        this.stock = stock;
        this.disponibleTienda = disponibleTienda;
        this.precio = precio;
    }

    /** true si el modelo indicado esta en la lista de compatibles (ignora mayusculas). */
    public boolean esCompatibleCon(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            return false;
        }
        for (String compatible : modelosCompatibles) {
            if (compatible.trim().equalsIgnoreCase(modelo.trim())) {
                return true;
            }
        }
        return false;
    }

    /** Modelos como texto para mostrar en la tabla: "Corolla, Yaris, Hilux". */
    public String getModelosCompatiblesTexto() {
        return String.join(", ", modelosCompatibles);
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public List<String> getModelosCompatibles() { return new ArrayList<>(modelosCompatibles); }
    public void setModelosCompatibles(List<String> modelos) { this.modelosCompatibles = new ArrayList<>(modelos); }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public boolean isDisponibleTienda() { return disponibleTienda; }
    public void setDisponibleTienda(boolean disponibleTienda) { this.disponibleTienda = disponibleTienda; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
