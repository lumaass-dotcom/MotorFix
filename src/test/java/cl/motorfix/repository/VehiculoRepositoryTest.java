package cl.motorfix.repository;

import cl.motorfix.exception.AccesoDatosException;
import cl.motorfix.model.VehiculoReparacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VehiculoRepositoryTest {

    private VehiculoRepository repositorio;

    @BeforeEach
    void preparar() {
        repositorio = new VehiculoRepository(new VehiculoDAOEnMemoria());
    }

    private VehiculoReparacion vehiculo(String patente, int horas) {
        return new VehiculoReparacion(patente, "Toyota", "Corolla", "Juan", "Ruido", 50000, "10/01/2027", "Frenos", horas);
    }

    @Test
    void registraYDetectaExistencia() throws AccesoDatosException {
        repositorio.registrar(vehiculo("AB1234", 1));
        assertTrue(repositorio.existe("AB1234"));
        assertEquals(1, repositorio.cantidad());
    }

    @Test
    void eliminaDeLaColeccionYDelDAO() throws AccesoDatosException {
        repositorio.registrar(vehiculo("AB1234", 1));
        repositorio.eliminar("AB1234");
        assertFalse(repositorio.existe("AB1234"));
        assertThrows(AccesoDatosException.class, () -> repositorio.eliminar("AB1234"));
    }

    @Test
    void actualizaYCalculaTotalConPolimorfismo() throws AccesoDatosException {
        repositorio.registrar(vehiculo("AB1234", 1));   // 50000 + 15000 = 65000
        repositorio.registrar(vehiculo("CD5678", 2));   // 50000 + 30000 = 80000
        assertEquals(145000, repositorio.calcularTotalEstimado(), 0.001);
        repositorio.actualizar(vehiculo("AB1234", 3));  // 50000 + 45000 = 95000
        assertEquals(175000, repositorio.calcularTotalEstimado(), 0.001);
    }
}
