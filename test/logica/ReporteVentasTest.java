package logica;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import modelo.Venta;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ReporteVentasTest {

    @Test
    public void calcularTotalIncluyendoFechasLimite() {
        List<Venta> ventas = Arrays.asList(
                new Venta(1, "2026-12-01", "P001", "Cafe Americano", 1, 3.00),
                new Venta(2, "2026-12-03", "P002", "Capuchino", 1, 5.00)
        );

        LocalDate fechaInicio = LocalDate.of(2026, 12, 1);
        LocalDate fechaFin = LocalDate.of(2026, 12, 3);

        double total = ReporteVentas.calcularTotalPorRango(ventas, fechaInicio, fechaFin);

        assertEquals(8.00, total, 0.001);
    }

    @Test
    public void excluirVentasFueraDelRango() {
        List<Venta> ventas = Arrays.asList(
                new Venta(1, "2026-11-30", "P001", "Cafe Americano", 1, 10.00),
                new Venta(2, "2026-12-02", "P002", "Capuchino", 1, 4.50),
                new Venta(3, "2026-12-04", "P001", "Cafe Americano", 1, 12.00)
        );

        LocalDate fechaInicio = LocalDate.of(2026, 12, 1);
        LocalDate fechaFin = LocalDate.of(2026, 12, 3);

        double total = ReporteVentas.calcularTotalPorRango(ventas, fechaInicio, fechaFin);

        assertEquals(4.50, total, 0.001);
    }

    @Test
    public void ordenarTopCincoPorUnidades() {
        List<Venta> ventas = Arrays.asList(
                new Venta(1, "2026-12-01", "P006", "Te Verde", 1, 2.00),
                new Venta(2, "2026-12-01", "P002", "Capuchino", 9, 27.00),
                new Venta(3, "2026-12-02", "P004", "Mocachino", 4, 14.00),
                new Venta(4, "2026-12-02", "P001", "Cafe Americano", 7, 14.00),
                new Venta(5, "2026-12-02", "P001", "Cafe Americano", 5, 10.00),
                new Venta(6, "2026-12-03", "P003", "Latte", 7, 21.00),
                new Venta(7, "2026-12-03", "P005", "Expreso", 3, 4.50)
        );

        LocalDate fechaInicio = LocalDate.of(2026, 12, 1);
        LocalDate fechaFin = LocalDate.of(2026, 12, 3);

        List<String> topCinco = ReporteVentas.obtenerTopCincoProductos(ventas, fechaInicio, fechaFin);

        assertEquals(5, topCinco.size());
        assertEquals(Arrays.asList("P001", "P002", "P003", "P004", "P005"), topCinco);
    }


    @Test
    public void ordenarEmpatesAlfabeticamente() {
        List<Venta> ventas = Arrays.asList(
                new Venta(1, "2026-12-01", "P001", "Cafe", 3, 9.00),
                new Venta(2, "2026-12-02", "P002", "Azucar", 5, 5.00),
                new Venta(3, "2026-12-03", "P001", "Cafe", 2, 6.00)
        );

        LocalDate fechaInicio = LocalDate.of(2026, 12, 1);
        LocalDate fechaFin = LocalDate.of(2026, 12, 3);

        List<String> topCinco = ReporteVentas.obtenerTopCincoProductos(ventas, fechaInicio, fechaFin);


        assertEquals(Arrays.asList("P002", "P001"), topCinco);
    }
    @Test
    public void mostrarMenosDeCincoProductosCuandoHayPocosEnElPeriodo() {
        List<Venta> ventas = Arrays.asList(
                new Venta(1, "2026-12-01", "P001", "Cafe Americano", 2, 6.00),
                new Venta(2, "2026-12-02", "P002", "Capuchino", 1, 4.50)
        );

        LocalDate fechaInicio = LocalDate.of(2026, 12, 1);
        LocalDate fechaFin = LocalDate.of(2026, 12, 3);

        List<String> topProductos = ReporteVentas.obtenerTopCincoProductos(ventas, fechaInicio, fechaFin);

        assertEquals(2, topProductos.size());
        assertEquals(Arrays.asList("P001", "P002"), topProductos);
    }

    @Test
    public void manejarPeriodoSinVentas() {
        List<Venta> ventas = Arrays.asList();
        LocalDate fechaInicio = LocalDate.of(2026, 12, 1);
        LocalDate fechaFin = LocalDate.of(2026, 12, 3);

        assertEquals(0.00, ReporteVentas.calcularTotalPorRango(ventas, fechaInicio, fechaFin), 0.001);
        assertEquals("No hay ventas en ese período",
                ReporteVentas.obtenerMensajeReporte(ventas, fechaInicio, fechaFin));
    }
}