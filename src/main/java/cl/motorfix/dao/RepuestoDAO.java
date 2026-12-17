package cl.motorfix.dao;

import cl.motorfix.exception.AccesoDatosException;
import cl.motorfix.model.Repuesto;

import java.util.List;
import java.util.Optional;

/** CONTRATO de acceso a datos de repuestos. */
public interface RepuestoDAO {
    List<Repuesto> listarTodos() throws AccesoDatosException;
    List<Repuesto> buscarPorModelo(String modelo) throws AccesoDatosException;
    Optional<Repuesto> buscarPorCodigo(String codigo) throws AccesoDatosException;
    void insertar(Repuesto repuesto) throws AccesoDatosException;
}
