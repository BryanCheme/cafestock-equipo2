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
                new Venta(2, "2026-12-03", "P002", "Capuchino", 1, 5.00),
                new Venta(3, "2026-11-30", "P001", "Cafe Americano", 1, 10.00),
                new Venta(4, "2026-12-04", "P002", "Capuchino", 1, 10.00)
        );

        LocalDate fechaInicio = LocalDate.of(2026, 12, 1);
        LocalDate fechaFin = LocalDate.of(2026, 12, 3);

        double total = ReporteVentas.calcularTotalPorRango(ventas, fechaInicio, fechaFin);

        assertEquals(8.00, total, 0.001);
    }

    @Test
    public void excluirVentasFueraDelRango() {
        List<Venta> ventas = Arrays.asList(
                new Venta(1, "2026-11-30", "P001", "Cafe Americano", 1, 10.00), // Anterior (excluida)
                new Venta(2, "2026-12-02", "P002", "Capuchino", 1, 4.50),      // Dentro del rango (incluida)
                new Venta(3, "2026-12-04", "P001", "Cafe Americano", 1, 12.00)  // Posterior (excluida)
        );

        LocalDate fechaInicio = LocalDate.of(2026, 12, 1);
        LocalDate fechaFin = LocalDate.of(2026, 12, 3);

        double total = ReporteVentas.calcularTotalPorRango(ventas, fechaInicio, fechaFin);

        //solo debe sumarse la venta del 2 de diciembre ($4.50)
        assertEquals(4.50, total, 0.001);
    }
}