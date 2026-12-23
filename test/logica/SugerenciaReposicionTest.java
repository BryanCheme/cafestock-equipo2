package logica;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import modelo.Venta;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SugerenciaReposicionTest {

    @Test
    public void calcularSugerenciaConPromedioSemanal() {
        int unidadesUltimos7Dias = 14;
        int diasHastaPedido = 5;
        int stockActual = 4;

        int sugerencia = SugerenciaReposicion.calcularSugerencia(
                unidadesUltimos7Dias,
                diasHastaPedido,
                stockActual
        );

        assertEquals(6, sugerencia);
    }
    @Test
    public void incluirHoyEnVentanaDeSieteDias() {
        List<Venta> ventas = Arrays.asList(
                new Venta(1, "2026-12-03", "P001", "Cafe Americano", 5, 15.00),
                new Venta(2, "2026-12-04", "P001", "Cafe Americano", 4, 12.00),
                new Venta(3, "2026-12-07", "P001", "Cafe Americano", 6, 18.00),
                new Venta(4, "2026-12-10", "P001", "Cafe Americano", 4, 12.00)
        );

        LocalDate inicio = LocalDate.of(2026, 12, 4);
        LocalDate fin = LocalDate.of(2026, 12, 10);

        int res = SugerenciaReposicion.calcularSugerenciaPorRango(ventas, inicio, fin, 5, 4);

        assertEquals(6, res);
    }

    @Test
    public void redondearSugerenciaHaciaArribaContandoDiasSinVentas() {

        List<Venta> ventas = Arrays.asList(
                new Venta(1, "2026-12-04", "P001", "Cafe Americano", 4, 12.00),
                new Venta(2, "2026-12-07", "P001", "Cafe Americano", 3, 9.00),
                new Venta(3, "2026-12-10", "P001", "Cafe Americano", 3, 9.00)
        );

        LocalDate inicio = LocalDate.of(2026, 12, 4);
        LocalDate fin = LocalDate.of(2026, 12, 10);


        int sugerencia = SugerenciaReposicion.calcularSugerenciaPorRango(ventas, inicio, fin, 3, 2);

        assertEquals(3, sugerencia);
    }


    @Test
    public void sugerirCeroCuandoElStockAlcanza() {
        int unidadesUltimos7Dias = 7;
        int diasHastaPedido = 3;
        int stockActual = 10;

        int sugerencia = SugerenciaReposicion.calcularSugerencia(
                unidadesUltimos7Dias,
                diasHastaPedido,
                stockActual
        );

        assertEquals(0, sugerencia);
    }


    @Test
    public void validarRangoDeUnoATreintaDias() {
        int r1 = SugerenciaReposicion.calcularSugerencia(14, 1, 0);
        int r30 = SugerenciaReposicion.calcularSugerencia(14, 30, 0);

        assertEquals(2, r1);
        assertEquals(60, r30);

        assertThrows(IllegalArgumentException.class, () -> SugerenciaReposicion.validarDias("0"));
        assertThrows(IllegalArgumentException.class, () -> SugerenciaReposicion.validarDias("31"));
        assertThrows(IllegalArgumentException.class, () -> SugerenciaReposicion.validarDias("abc"));
    }
}
