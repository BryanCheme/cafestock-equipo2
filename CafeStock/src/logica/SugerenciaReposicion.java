package logica;

import java.time.LocalDate;
import java.util.List;
import modelo.Venta;

public class SugerenciaReposicion {

    public static int calcularSugerencia(int unidadesUltimos7Dias, int diasHastaPedido, int stockActual) {
        return Math.max(0, (int) Math.ceil(unidadesUltimos7Dias * diasHastaPedido / 7.0) - stockActual);
    }

    public static int calcularSugerenciaPorRango(
            List<Venta> ventas,
            LocalDate inicio,
            LocalDate fin,
            int diasHastaPedido,
            int stockActual
    ) {
        int suma = 0;

        for (Venta v : ventas) {
            LocalDate fechaVenta = LocalDate.parse(v.getFecha());

            if (!fechaVenta.isBefore(inicio) && !fechaVenta.isAfter(fin)) {
                suma += v.getCantidad();
            }
        }

        return calcularSugerencia(suma, diasHastaPedido, stockActual);
    }
}