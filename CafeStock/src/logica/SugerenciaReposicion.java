package logica;

public class SugerenciaReposicion {

    public static int calcularSugerencia(int unidadesUltimos7Dias, int diasHastaPedido, int stockActual) {
        return (unidadesUltimos7Dias * diasHastaPedido) / 7 - stockActual;
    }
}