package cl.motorfix.repository;

import cl.motorfix.dao.VehiculoDAO;
import cl.motorfix.exception.AccesoDatosException;
import cl.motorfix.model.VehiculoEnServicio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** DAO falso (solo para pruebas): demuestra que el Repository funciona con CUALQUIER implementacion de la interfaz. */
class VehiculoDAOEnMemoria implements VehiculoDAO {

    private final Map<String, VehiculoEnServicio> almacen = new LinkedHashMap<>();

    @Override public List<VehiculoEnServicio> listarTodos() { return new ArrayList<>(almacen.values()); }
    @Override public Optional<VehiculoEnServicio> buscarPorPatente(String patente) { return Optional.ofNullable(almacen.get(patente)); }
    @Override public void insertar(VehiculoEnServicio v) { almacen.put(v.getPatente(), v); }
    @Override public void actualizar(VehiculoEnServicio v) throws AccesoDatosException {
        if (!almacen.containsKey(v.getPatente())) throw new AccesoDatosException("No existe " + v.getPatente());
        almacen.put(v.getPatente(), v);
    }
    @Override public void eliminar(String patente) throws AccesoDatosException {
        if (almacen.remove(patente) == null) throw new AccesoDatosException("No existe " + patente);
    }
}
