package cl.motorfix.repository;

import cl.motorfix.dao.VehiculoDAO;
import cl.motorfix.exception.AccesoDatosException;
import cl.motorfix.model.VehiculoEnServicio;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REPOSITORY: punto unico de acceso para el controlador. Usa la INTERFAZ VehiculoDAO (no conoce MySQL)
 * y mantiene una coleccion temporal (LinkedHashMap patente -> vehiculo) sincronizada con la base de datos.
 * Se eligio un Map porque la patente es unica y las busquedas por patente son O(1), manteniendo el orden de carga.
 */
public class VehiculoRepository {

    private final VehiculoDAO dao;
    private final Map<String, VehiculoEnServicio> vehiculos = new LinkedHashMap<>();

    public VehiculoRepository(VehiculoDAO dao) {
        this.dao = dao;
    }

    /** Recarga la coleccion desde la base de datos. */
    public void cargar() throws AccesoDatosException {
        List<VehiculoEnServicio> desdeBD = dao.listarTodos();
        vehiculos.clear();
        for (VehiculoEnServicio v : desdeBD) {
            vehiculos.put(v.getPatente(), v);
        }
    }

    public List<VehiculoEnServicio> listar() {
        return new ArrayList<>(vehiculos.values());
    }

    public boolean existe(String patente) {
        return vehiculos.containsKey(patente);
    }

    public void registrar(VehiculoEnServicio vehiculo) throws AccesoDatosException {
        dao.insertar(vehiculo);
        vehiculos.put(vehiculo.getPatente(), vehiculo);
    }

    public void actualizar(VehiculoEnServicio vehiculo) throws AccesoDatosException {
        dao.actualizar(vehiculo);
        vehiculos.put(vehiculo.getPatente(), vehiculo);
    }

    public void eliminar(String patente) throws AccesoDatosException {
        dao.eliminar(patente);
        Iterator<Map.Entry<String, VehiculoEnServicio>> it = vehiculos.entrySet().iterator();
        while (it.hasNext()) {
            if (it.next().getKey().equals(patente)) {
                it.remove();
            }
        }
    }

    /** Suma (con un ciclo) el costo total de todos los vehiculos: usa polimorfismo en calcularCostoTotal(). */
    public double calcularTotalEstimado() {
        double total = 0;
        for (VehiculoEnServicio v : vehiculos.values()) {
            total += v.calcularCostoTotal();
        }
        return total;
    }

    public int cantidad() {
        return vehiculos.size();
    }
}
