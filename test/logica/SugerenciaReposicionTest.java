package logica;

import org.junit.jupiter.api.Test;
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
}