package ar.edu.unlar.prog3.tpcomparablecomparator.demos;

import ar.edu.unlar.prog3.tpcomparablecomparator.model.Estudiante;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Ejercicio6_AntiPatronRestaDemo {

        static final Comparator<Estudiante> restaTramposa = (e1, e2) -> e1.getEdad() - e2.getEdad();

        static final Comparator<Estudiante> comparatorCorregido = (e1, e2) -> Integer.compare(e1.getEdad(),
                        e2.getEdad());

        public static void main(String[] args) {
                Estudiante edadMaxima = new Estudiante("LU-2024-099", "Edad Extrema Max", 7.0,
                                Integer.MAX_VALUE, 10);
                Estudiante edadNegativa = new Estudiante("LU-2024-098", "Edad Extrema Neg", 7.0,
                                -1, 10);

                System.out.println("Caso límite: edades " + Integer.MAX_VALUE + " y -1");
                System.out.println();

                int resultadoTramposo = restaTramposa.compare(edadMaxima, edadNegativa);
                System.out.println("=== Con el anti-patrón de la resta ===");
                System.out.println("restaTramposa.compare(edadMaxima, edadNegativa) = "
                                + resultadoTramposo);
                System.out.println(edadMaxima.getEdad() + " - (" + edadNegativa.getEdad() + ") = "
                                + edadMaxima.getEdad() + " + 1 = 2147483648 matemáticamente, "
                                + "pero como int se desborda (overflow) y el resultado real es "
                                + resultadoTramposo + " (NEGATIVO).");
                System.out.println("INCORRECTO: un resultado negativo le dice al sort que el "
                                + "estudiante de edad " + Integer.MAX_VALUE + " va ANTES que el de edad -1, "
                                + "cuando en realidad debería ir después (orden ascendente). "
                                + "El contrato de Comparator está roto.");

                System.out.println();

                int resultadoCorregido = comparatorCorregido.compare(edadMaxima, edadNegativa);
                System.out.println("=== Con Integer.compare() (corregido) ===");
                System.out.println("comparatorCorregido.compare(edadMaxima, edadNegativa) = "
                                + resultadoCorregido);
                System.out.println("CORRECTO: resultado POSITIVO, indica correctamente que el "
                                + "estudiante de edad " + Integer.MAX_VALUE + " va DESPUÉS del de edad -1.");

                System.out.println();
                System.out.println("=== Verificación ordenando una lista de 3 estudiantes ===");
                Estudiante edadMedia = new Estudiante("LU-2024-097", "Edad Media", 7.0, 20, 10);
                List<Estudiante> lista = new ArrayList<>(
                                List.of(edadMaxima, edadNegativa, edadMedia));
                lista.sort(comparatorCorregido);
                System.out.println("Orden ascendente correcto con Integer.compare():");
                lista.forEach(e -> System.out.println("  " + e.getNombre() + " -> edad " + e.getEdad()));
        }
}
