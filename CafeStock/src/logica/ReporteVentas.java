package logica;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.Venta;

public class ReporteVentas {

    private static final int LIMITE_TOP_PRODUCTOS = 5;
    private static final String MENSAJE_SIN_VENTAS = "No hay ventas en ese período";

    public static double calcularTotalPorRango(List<Venta> ventas, LocalDate fechaInicio, LocalDate fechaFin) {
        double total = 0.0;

        for (Venta venta : filtrarPorRango(ventas, fechaInicio, fechaFin)) {
            total += venta.getTotal();
        }

        return total;
    }

    public static List<String> obtenerTopCincoProductos(List<Venta> ventas, LocalDate fechaInicio, LocalDate fechaFin) {
        Map<String, Integer> unidadesPorCodigo = new HashMap<>();
        Map<String, String> nombrePorCodigo = new HashMap<>();

        for (Venta venta : filtrarPorRango(ventas, fechaInicio, fechaFin)) {
            unidadesPorCodigo.merge(venta.getCodigoProducto(), venta.getCantidad(), Integer::sum);
            nombrePorCodigo.put(venta.getCodigoProducto(), venta.getNombreProducto());
        }

        return ordenarPorUnidadesYNombre(unidadesPorCodigo, nombrePorCodigo);
    }

    public static String obtenerMensajeReporte(List<Venta> ventas, LocalDate fechaInicio, LocalDate fechaFin) {
        if (filtrarPorRango(ventas, fechaInicio, fechaFin).isEmpty()) {
            return MENSAJE_SIN_VENTAS;
        }

        return "";
    }

    private static List<Venta> filtrarPorRango(List<Venta> ventas, LocalDate fechaInicio, LocalDate fechaFin) {
        List<Venta> ventasEnRango = new ArrayList<>();

        for (Venta venta : ventas) {
            LocalDate fechaVenta = LocalDate.parse(venta.getFecha());

            if (!fechaVenta.isBefore(fechaInicio) && !fechaVenta.isAfter(fechaFin)) {
                ventasEnRango.add(venta);
            }
        }

        return ventasEnRango;
    }

    private static List<String> ordenarPorUnidadesYNombre(Map<String, Integer> unidadesPorCodigo,
                                                          Map<String, String> nombrePorCodigo) {
        List<String> codigos = new ArrayList<>(unidadesPorCodigo.keySet());
        codigos.sort((a, b) -> {
            int porUnidades = Integer.compare(unidadesPorCodigo.get(b), unidadesPorCodigo.get(a));
            return porUnidades != 0 ? porUnidades : nombrePorCodigo.get(a).compareToIgnoreCase(nombrePorCodigo.get(b));
        });

        return codigos.subList(0, Math.min(LIMITE_TOP_PRODUCTOS, codigos.size()));
    }
}