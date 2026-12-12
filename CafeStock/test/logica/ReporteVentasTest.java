package logica;

import java.time.LocalDate;
import java.util.List;
import modelo.Venta;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

class ReporteVentasTest {

    @Test
    void calcularTotalEntreFechas_incluyendoAmbasFechasLimite() {
        LocalDate fechaInicio = LocalDate.of(2026, 12, 1);
        LocalDate fechaFin = LocalDate.of(2026, 12, 3);

        Venta ventaDia1 = new Venta(1, fechaInicio.toString(), "CAF01", "Café pasado", 1, 3.00);
        Venta ventaDia3 = new Venta(2, fechaFin.toString(), "JUG01", "Jugo natural de mora", 1, 5.00);
        Venta ventaFueraDeRango = new Venta(3, "2026-12-04", "PAN01", "Pan de yuca", 2, 10.00);

        List<Venta> ventas = List.of(ventaDia1, ventaDia3, ventaFueraDeRango);
        double totalEsperado = 8.00;

        // Funcionalidad HU-A4 aún no implementada: falla en ejecución (en rojo) sin error de compilación
        fail("Pendiente de implementar cálculo de total entre fechas (" + fechaInicio + " a " + fechaFin + ") esperando $" + totalEsperado);
    }
}
