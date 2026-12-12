package logica;

import java.time.LocalDate;
import java.util.List;
import modelo.Venta;

public class ReporteVentas {

    public static double calcularTotalPorRango(List<Venta> ventas, LocalDate fechaInicio, LocalDate fechaFin) {
        double suma = 0.0;

        for (Venta v : ventas) {
            LocalDate fechaVenta = LocalDate.parse(v.getFecha());

            if (!fechaVenta.isBefore(fechaInicio) && !fechaVenta.isAfter(fechaFin)) {
                suma += v.getTotal();
            }
        }

        return suma;
    }
}