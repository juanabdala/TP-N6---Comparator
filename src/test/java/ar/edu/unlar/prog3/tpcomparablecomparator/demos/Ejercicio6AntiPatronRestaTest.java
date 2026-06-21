package ar.edu.unlar.prog3.tpcomparablecomparator.demos;

import ar.edu.unlar.prog3.tpcomparablecomparator.model.Estudiante;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Ejercicio 6: test que prueba, con JUnit 5, que el "truco de la resta"
 * produce un orden incorrecto con Integer.MAX_VALUE y -1, y que
 * Integer.compare() lo soluciona.
 */
class Ejercicio6AntiPatronRestaTest {

    @Test
    void laRestaTramposaRompeElContratoPorOverflow() {
        Estudiante edadMaxima = new Estudiante("LU-2024-099", "Edad Extrema Max", 7.0,
                Integer.MAX_VALUE, 10);
        Estudiante edadNegativa = new Estudiante("LU-2024-098", "Edad Extrema Neg", 7.0,
                -1, 10);

        // edadMaxima.getEdad() (2147483647) es claramente MAYOR que
        // edadNegativa.getEdad() (-1), por lo que compare(edadMaxima, edadNegativa)
        // debería devolver un valor POSITIVO (edadMaxima va después).
        // Probamos compare() de forma directa y determinística (en vez de
        // confiar en list.sort() con 2 elementos, cuyo orden interno de
        // comparación depende de la implementación de TimSort).
        int resultado = Ejercicio6_AntiPatronRestaDemo.restaTramposa
                .compare(edadMaxima, edadNegativa);

        assertTrue(resultado < 0,
                "Este assert documenta el bug: el resultado debería ser positivo "
                        + "(2147483647 > -1), pero el overflow de la resta produce "
                        + "un valor negativo, rompiendo el contrato de Comparator");
    }

    @Test
    void integerCompareRespetaElContrato() {
        Estudiante edadMaxima = new Estudiante("LU-2024-099", "Edad Extrema Max", 7.0,
                Integer.MAX_VALUE, 10);
        Estudiante edadNegativa = new Estudiante("LU-2024-098", "Edad Extrema Neg", 7.0,
                -1, 10);

        int resultado = Ejercicio6_AntiPatronRestaDemo.comparatorCorregido
                .compare(edadMaxima, edadNegativa);

        // Con Integer.compare() el resultado es correctamente POSITIVO:
        // edadMaxima (2147483647) va después de edadNegativa (-1).
        assertTrue(resultado > 0);

        // Y al ordenar una lista completa, el orden ascendente es el esperado.
        List<Estudiante> lista = new ArrayList<>(List.of(edadMaxima, edadNegativa));
        lista.sort(Ejercicio6_AntiPatronRestaDemo.comparatorCorregido);
        assertEquals("Edad Extrema Neg", lista.get(0).getNombre());
        assertEquals("Edad Extrema Max", lista.get(1).getNombre());
    }
}
