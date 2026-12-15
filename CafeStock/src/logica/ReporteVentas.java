package logica;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    public static List<String> obtenerTopCincoProductos(List<Venta> ventas, LocalDate fechaInicio, LocalDate fechaFin) {
        Map<String, Integer> unidadesPorProducto = new HashMap<>();

        for (Venta v : ventas) {
            LocalDate fechaVenta = LocalDate.parse(v.getFecha());

            if (!fechaVenta.isBefore(fechaInicio) && !fechaVenta.isAfter(fechaFin)) {
                unidadesPorProducto.merge(v.getCodigoProducto(), v.getCantidad(), Integer::sum);
            }
        }

        List<String> codigos = new ArrayList<>(unidadesPorProducto.keySet());
        codigos.sort((a, b) -> unidadesPorProducto.get(b) - unidadesPorProducto.get(a));

        return codigos.subList(0, Math.min(5, codigos.size()));
    }
}