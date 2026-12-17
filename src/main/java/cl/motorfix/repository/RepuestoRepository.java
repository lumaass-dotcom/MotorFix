package cl.motorfix.repository;

import cl.motorfix.dao.RepuestoDAO;
import cl.motorfix.exception.AccesoDatosException;
import cl.motorfix.model.Repuesto;

import java.util.List;

public class RepuestoRepository {

    private final RepuestoDAO dao;

    public RepuestoRepository(RepuestoDAO dao) {
        this.dao = dao;
    }

    public List<Repuesto> listar() throws AccesoDatosException {
        return dao.listarTodos();
    }

    public List<Repuesto> buscarPorModelo(String modelo) throws AccesoDatosException {
        return dao.buscarPorModelo(modelo);
    }

    public List<Repuesto> buscarPorModelo(String modelo, boolean soloDisponibles) throws AccesoDatosException {
        List<Repuesto> lista = dao.buscarPorModelo(modelo);
        if (soloDisponibles) {
            lista.removeIf(r -> !r.isDisponibleTienda() || r.getStock() <= 0);
        }
        return lista;
    }

    public boolean existe(String codigo) throws AccesoDatosException {
        return dao.buscarPorCodigo(codigo).isPresent();
    }

    public void registrar(Repuesto repuesto) throws AccesoDatosException {
        dao.insertar(repuesto);
    }
}
