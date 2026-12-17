package cl.motorfix.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModeloTest {

    private final Repuesto bateria = new Repuesto("BAT-1", "Bateria", List.of("Hilux", "Ranger"), 5, true, 70000);
    private final Repuesto frenos = new Repuesto("FRE-1", "Frenos", List.of("Sentra"), 0, false, 30000);

    @Test
    void polimorfismoSobreColeccionDelTipoBase() {
        List<VehiculoEnServicio> lista = List.of(
                new VehiculoReparacion("AB1234", "Toyota", "Corolla", "Juan", "Ruido", 50000, "10/01/2027", "Frenos", 2),
                new VehiculoConRepuestos("CD5678", "Toyota", "Hilux", "Ana", "Bateria", 10000, "11/01/2027", bateria));
        assertTrue(lista.get(0).calcularDetalleServicio().startsWith("Reparación"));
        assertTrue(lista.get(1).calcularDetalleServicio().startsWith("Repuesto"));
        assertEquals("Frenos", lista.get(0).getTipoServicioMostrar());
        assertEquals("Venta de repuesto", lista.get(1).getTipoServicioMostrar());
    }

    @Test
    void costoTotalSegunTipo() {
        VehiculoReparacion r = new VehiculoReparacion("A", "m", "m", "d", "p", 50000, "10/01/2027", "Frenos", 2);
        assertEquals(80000, r.calcularCostoTotal(), 0.001);

        VehiculoConRepuestos disponible = new VehiculoConRepuestos("B", "m", "m", "d", "p", 10000, "10/01/2027", bateria);
        assertEquals(80000, disponible.calcularCostoTotal(), 0.001);

        VehiculoConRepuestos sinStock = new VehiculoConRepuestos("C", "m", "m", "d", "p", 10000, "10/01/2027", frenos);
        assertEquals(44000, sinStock.calcularCostoTotal(), 0.001); // (10000 + 30000) * 1.10
    }

    @Test
    void compatibilidadDeRepuestoPorModelo() {
        assertTrue(bateria.esCompatibleCon("hilux"));
        assertFalse(bateria.esCompatibleCon("Corolla"));
        assertFalse(bateria.esCompatibleCon("  "));
    }

    @Test
    void hijasSonFacturablesYHeredanDelPadre() {
        VehiculoReparacion r = new VehiculoReparacion("A", "m", "m", "d", "p", 1, "10/01/2027", "x", 0);
        assertTrue(r instanceof Facturable);
        assertTrue(r instanceof VehiculoEnServicio);
    }
}
