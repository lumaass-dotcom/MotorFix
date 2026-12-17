package cl.motorfix.dao;

import cl.motorfix.exception.AccesoDatosException;
import cl.motorfix.model.Repuesto;
import cl.motorfix.model.VehiculoConRepuestos;
import cl.motorfix.model.VehiculoEnServicio;
import cl.motorfix.model.VehiculoReparacion;
import cl.motorfix.util.Validador;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementacion CONCRETA del DAO de vehiculos sobre MySQL.
 * Recibe por constructor el DAO de repuestos (inyeccion) para armar la asociacion VehiculoConRepuestos -> Repuesto.
 */
public class VehiculoDAOMySQL implements VehiculoDAO {

    private static final String SELECT_BASE =
            "SELECT v.patente, v.marca, v.modelo, v.dueno_nombre, v.problema_reportado, v.costo_estimado, "
          + "v.fecha_limite, vr.tipo_servicio, vr.horas_mano_obra, vp.codigo_repuesto "
          + "FROM vehiculo v "
          + "LEFT JOIN vehiculo_reparacion vr ON vr.patente = v.patente "
          + "LEFT JOIN vehiculo_repuesto vp ON vp.patente = v.patente";

    private final RepuestoDAO repuestoDAO;

    public VehiculoDAOMySQL(RepuestoDAO repuestoDAO) {
        this.repuestoDAO = repuestoDAO;
    }

    @Override
    public List<VehiculoEnServicio> listarTodos() throws AccesoDatosException {
        return consultar(SELECT_BASE + " ORDER BY v.fecha_limite, v.patente", null);
    }

    @Override
    public Optional<VehiculoEnServicio> buscarPorPatente(String patente) throws AccesoDatosException {
        List<VehiculoEnServicio> lista = consultar(SELECT_BASE + " WHERE v.patente = ?", patente);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    @Override
    public void insertar(VehiculoEnServicio v) throws AccesoDatosException {
        String sqlBase = "INSERT INTO vehiculo (patente, marca, modelo, dueno_nombre, problema_reportado, "
                + "costo_estimado, fecha_limite) VALUES (?,?,?,?,?,?,?)";
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false); // transaccion: tabla padre + tabla de la subclase
            try (PreparedStatement ps = con.prepareStatement(sqlBase)) {
                ps.setString(1, v.getPatente());
                ps.setString(2, v.getMarca());
                ps.setString(3, v.getModelo());
                ps.setString(4, v.getDuenoNombre());
                ps.setString(5, v.getProblemaReportado());
                ps.setDouble(6, v.getCostoEstimado());
                ps.setDate(7, Date.valueOf(LocalDate.parse(v.getFechaLimite(), Validador.FORMATO_FECHA)));
                verificarFilas(ps.executeUpdate(), "insertar el vehiculo " + v.getPatente());
            }
            if (v instanceof VehiculoReparacion r) {
                String sql = "INSERT INTO vehiculo_reparacion (patente, tipo_servicio, horas_mano_obra) VALUES (?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, r.getPatente());
                    ps.setString(2, r.getTipoServicio());
                    ps.setInt(3, r.getHorasManoObra());
                    verificarFilas(ps.executeUpdate(), "insertar el detalle de reparacion");
                }
            } else if (v instanceof VehiculoConRepuestos c) {
                String sql = "INSERT INTO vehiculo_repuesto (patente, codigo_repuesto) VALUES (?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, c.getPatente());
                    ps.setString(2, c.getCodigoRepuesto());
                    verificarFilas(ps.executeUpdate(), "insertar el repuesto asociado");
                }
            } else {
                throw new AccesoDatosException("Tipo de vehiculo no soportado: " + v.getClass().getSimpleName());
            }
            con.commit();
        } catch (SQLException | AccesoDatosException e) {
            deshacer(con);
            relanzar(e, "Error al insertar el vehiculo");
        } finally {
            ConexionBD.cerrarConexion(con);
        }
    }

    @Override
    public void actualizar(VehiculoEnServicio v) throws AccesoDatosException {
        String sqlBase = "UPDATE vehiculo SET marca = ?, modelo = ?, dueno_nombre = ?, problema_reportado = ?, "
                + "costo_estimado = ?, fecha_limite = ? WHERE patente = ?";
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sqlBase)) {
                ps.setString(1, v.getMarca());
                ps.setString(2, v.getModelo());
                ps.setString(3, v.getDuenoNombre());
                ps.setString(4, v.getProblemaReportado());
                ps.setDouble(5, v.getCostoEstimado());
                ps.setDate(6, Date.valueOf(LocalDate.parse(v.getFechaLimite(), Validador.FORMATO_FECHA)));
                ps.setString(7, v.getPatente());
                verificarFilas(ps.executeUpdate(), "actualizar el vehiculo " + v.getPatente());
            }
            if (v instanceof VehiculoReparacion r) {
                String sql = "UPDATE vehiculo_reparacion SET tipo_servicio = ?, horas_mano_obra = ? WHERE patente = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, r.getTipoServicio());
                    ps.setInt(2, r.getHorasManoObra());
                    ps.setString(3, r.getPatente());
                    verificarFilas(ps.executeUpdate(), "actualizar el detalle de reparacion");
                }
            } else if (v instanceof VehiculoConRepuestos c) {
                String sql = "UPDATE vehiculo_repuesto SET codigo_repuesto = ? WHERE patente = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, c.getCodigoRepuesto());
                    ps.setString(2, c.getPatente());
                    verificarFilas(ps.executeUpdate(), "actualizar el repuesto asociado");
                }
            }
            con.commit();
        } catch (SQLException | AccesoDatosException e) {
            deshacer(con);
            relanzar(e, "Error al actualizar el vehiculo");
        } finally {
            ConexionBD.cerrarConexion(con);
        }
    }

    @Override
    public void eliminar(String patente) throws AccesoDatosException {
        // ON DELETE CASCADE elimina tambien la fila de la subclase
        String sql = "DELETE FROM vehiculo WHERE patente = ?";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patente);
            verificarFilas(ps.executeUpdate(), "eliminar el vehiculo " + patente);
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al eliminar el vehiculo: " + e.getMessage(), e);
        }
    }

    // ---------------- apoyo ----------------

    private List<VehiculoEnServicio> consultar(String sql, String parametro) throws AccesoDatosException {
        Map<String, Repuesto> catalogo = new HashMap<>();
        for (Repuesto r : repuestoDAO.listarTodos()) {
            catalogo.put(r.getCodigo(), r);
        }
        List<VehiculoEnServicio> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setString(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs, catalogo));
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al consultar vehiculos: " + e.getMessage(), e);
        }
        return lista;
    }

    /** Convierte una fila en el objeto del modelo adecuado (hija segun las tablas que tengan datos). */
    private VehiculoEnServicio mapear(ResultSet rs, Map<String, Repuesto> catalogo)
            throws SQLException, AccesoDatosException {
        String patente = rs.getString("patente");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        String dueno = rs.getString("dueno_nombre");
        String problema = rs.getString("problema_reportado");
        double costo = rs.getDouble("costo_estimado");
        String fecha = rs.getDate("fecha_limite").toLocalDate().format(Validador.FORMATO_FECHA);

        String codigoRepuesto = rs.getString("codigo_repuesto");
        if (codigoRepuesto != null) {
            Repuesto repuesto = catalogo.get(codigoRepuesto);
            if (repuesto == null) {
                throw new AccesoDatosException("El repuesto " + codigoRepuesto + " no existe en el catalogo.");
            }
            return new VehiculoConRepuestos(patente, marca, modelo, dueno, problema, costo, fecha, repuesto);
        }
        return new VehiculoReparacion(patente, marca, modelo, dueno, problema, costo, fecha,
                rs.getString("tipo_servicio"), rs.getInt("horas_mano_obra"));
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

    private void relanzar(Exception e, String mensaje) throws AccesoDatosException {
        if (e instanceof AccesoDatosException ad) {
            throw ad;
        }
        throw new AccesoDatosException(mensaje + ": " + e.getMessage(), e);
    }
}
