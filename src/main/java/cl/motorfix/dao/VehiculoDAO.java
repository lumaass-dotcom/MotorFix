package cl.motorfix.dao;

import cl.motorfix.exception.AccesoDatosException;
import cl.motorfix.model.VehiculoEnServicio;

import java.util.List;
import java.util.Optional;

/** CONTRATO de acceso a datos de vehiculos. No menciona JDBC ni MySQL. */
public interface VehiculoDAO {
    List<VehiculoEnServicio> listarTodos() throws AccesoDatosException;
    Optional<VehiculoEnServicio> buscarPorPatente(String patente) throws AccesoDatosException;
    void insertar(VehiculoEnServicio vehiculo) throws AccesoDatosException;
    void actualizar(VehiculoEnServicio vehiculo) throws AccesoDatosException;
    void eliminar(String patente) throws AccesoDatosException;
}
