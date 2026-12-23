package logica;

import java.time.LocalDate;
import java.util.List;
import modelo.Venta;

public class SugerenciaReposicion {

    private static final int DIAS_DE_LA_VENTANA = 7;
    private static final int MIN_DIAS_HASTA_PEDIDO = 1;
    private static final int MAX_DIAS_HASTA_PEDIDO = 30;

    public static int calcularSugerencia(int unidadesUltimos7Dias, int diasHastaPedido, int stockActual) {
        int unidadesNecesarias = calcularUnidadesNecesarias(unidadesUltimos7Dias, diasHastaPedido);

        return Math.max(0, unidadesNecesarias - stockActual);
    }

    public static int calcularSugerenciaPorRango(
            List<Venta> ventas,
            LocalDate inicio,
            LocalDate fin,
            int diasHastaPedido,
            int stockActual
    ) {
        int unidadesVendidas = sumarUnidadesVendidas(ventas, inicio, fin);

        return calcularSugerencia(unidadesVendidas, diasHastaPedido, stockActual);
    }

    public static void validarDias(String dias) {
        int valor = Integer.parseInt(dias);
        if (valor < MIN_DIAS_HASTA_PEDIDO || valor > MAX_DIAS_HASTA_PEDIDO) {
            throw new IllegalArgumentException("Los dias deben estar entre 1 y 30.");
        }
    }

    private static int calcularUnidadesNecesarias(int unidadesVendidas, int diasHastaPedido) {
        double totalProyectado = unidadesVendidas * diasHastaPedido;

        return (int) Math.ceil(totalProyectado / DIAS_DE_LA_VENTANA);
    }

    private static int sumarUnidadesVendidas(List<Venta> ventas, LocalDate inicio, LocalDate fin) {
        int suma = 0;

        for (Venta v : ventas) {
            if (estaEnRango(LocalDate.parse(v.getFecha()), inicio, fin)) {
                suma += v.getCantidad();
            }
        }

        return suma;
    }

    private static boolean estaEnRango(LocalDate fecha, LocalDate inicio, LocalDate fin) {
        return !fecha.isBefore(inicio) && !fecha.isAfter(fin);
    }
}