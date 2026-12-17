package cl.motorfix.dao;

import cl.motorfix.exception.AccesoDatosException;
import cl.motorfix.model.Repuesto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Implementacion CONCRETA del DAO de repuestos sobre MySQL (JDBC + sentencias parametrizadas). */
public class RepuestoDAOMySQL implements RepuestoDAO {

    private static final String SELECT_BASE =
            "SELECT r.codigo, r.nombre, r.stock, r.disponible_tienda, r.precio FROM repuesto r";

    @Override
    public List<Repuesto> listarTodos() throws AccesoDatosException {
        return consultar(SELECT_BASE + " ORDER BY r.nombre", null);
    }

    @Override
    public List<Repuesto> buscarPorModelo(String modelo) throws AccesoDatosException {
        String sql = SELECT_BASE
                + " WHERE r.codigo IN (SELECT m.codigo_repuesto FROM repuesto_modelo m WHERE LOWER(m.modelo) LIKE ?)"
                + " ORDER BY r.nombre";
        return consultar(sql, "%" + modelo.trim().toLowerCase() + "%");
    }

    @Override
    public Optional<Repuesto> buscarPorCodigo(String codigo) throws AccesoDatosException {
        List<Repuesto> lista = consultar(SELECT_BASE + " WHERE r.codigo = ?", codigo);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    @Override
    public void insertar(Repuesto repuesto) throws AccesoDatosException {
        String sqlRepuesto = "INSERT INTO repuesto (codigo, nombre, stock, disponible_tienda, precio) VALUES (?,?,?,?,?)";
        String sqlModelo = "INSERT INTO repuesto_modelo (codigo_repuesto, modelo) VALUES (?,?)";
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false); // transaccion: o se guarda todo o nada
            try (PreparedStatement ps = con.prepareStatement(sqlRepuesto)) {
                ps.setString(1, repuesto.getCodigo());
                ps.setString(2, repuesto.getNombre());
                ps.setInt(3, repuesto.getStock());
                ps.setBoolean(4, repuesto.isDisponibleTienda());
                ps.setDouble(5, repuesto.getPrecio());
                verificarFilas(ps.executeUpdate(), "insertar el repuesto " + repuesto.getCodigo());
            }
            try (PreparedStatement ps = con.prepareStatement(sqlModelo)) {
                for (String modelo : repuesto.getModelosCompatibles()) {
                    ps.setString(1, repuesto.getCodigo());
                    ps.setString(2, modelo.trim());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            con.commit();
        } catch (SQLException | AccesoDatosException e) {
            deshacer(con);
            if (e instanceof AccesoDatosException) {
                throw (AccesoDatosException) e;
            }
            throw new AccesoDatosException("Error al insertar el repuesto: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(con);
        }
    }

    // ---------------- apoyo ----------------

    private List<Repuesto> consultar(String sql, String parametro) throws AccesoDatosException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            Map<String, List<String>> modelos = cargarModelos(con);
            List<Repuesto> lista = new ArrayList<>();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                if (parametro != null) {
                    ps.setString(1, parametro);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String codigo = rs.getString("codigo");
                        lista.add(new Repuesto(
                                codigo,
                                rs.getString("nombre"),
                                modelos.getOrDefault(codigo, new ArrayList<>()),
                                rs.getInt("stock"),
                                rs.getBoolean("disponible_tienda"),
                                rs.getDouble("precio")));
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al consultar repuestos: " + e.getMessage(), e);
        }
    }

    /** Devuelve codigo -> lista de modelos compatibles. */
    private Map<String, List<String>> cargarModelos(Connection con) throws SQLException {
        Map<String, List<String>> mapa = new HashMap<>();
        String sql = "SELECT codigo_repuesto, modelo FROM repuesto_modelo ORDER BY modelo";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mapa.computeIfAbsent(rs.getString("codigo_repuesto"), k -> new ArrayList<>())
                        .add(rs.getString("modelo"));
            }
        }
        return mapa;
    }

    private void verificarFilas(int filas, String operacion) throws AccesoDatosException {
        if (filas != 1) {
            throw new AccesoDatosException("No se pudo " + operacion + " (filas afectadas: " + filas + ").");
        }
    }

    private void deshacer(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ex) {
                System.err.println("No se pudo deshacer la transaccion: " + ex.getMessage());
            }
        }
    }
}
