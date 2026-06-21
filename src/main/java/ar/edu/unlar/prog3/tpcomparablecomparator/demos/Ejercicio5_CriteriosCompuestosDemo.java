package ar.edu.unlar.prog3.tpcomparablecomparator.demos;

import ar.edu.unlar.prog3.tpcomparablecomparator.model.Estudiante;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Ejercicio5_CriteriosCompuestosDemo {

        public static void main(String[] args) {
                List<Estudiante> lista = Ejercicio4_ComparatorsDemo.datosDePrueba();

                Comparator<Estudiante> porPromedioDesc = Comparator.comparingDouble(Estudiante::getPromedio).reversed();

                Comparator<Estudiante> promedioDescLuegoNombreAsc = porPromedioDesc
                                .thenComparing(Estudiante::getNombre);

                System.out.println("=== Promedio descendente, desempate por nombre ascendente ===");
                List<Estudiante> copia1 = new ArrayList<>(lista);
                copia1.sort(promedioDescLuegoNombreAsc);
                copia1.forEach(System.out::println);
                System.out.println("(Notar el desempate entre Camila Torres y Lucas González, " +
                                "ambos con promedio 9.1: gana el orden alfabético)");

                Comparator<Estudiante> porPromedioAsc = porPromedioDesc.reversed();

                System.out.println();
                System.out.println("=== Promedio ascendente (reversed() sobre el comparator descendente) ===");
                List<Estudiante> copia2 = new ArrayList<>(lista);
                copia2.sort(porPromedioAsc);
                copia2.forEach(System.out::println);

                Comparator<Estudiante> materiasDescLuegoNombreAsc = Comparator
                                .comparingInt(Estudiante::getCantidadMateriasAprobadas)
                                .reversed()
                                .thenComparing(Estudiante::getNombre);

                System.out.println();
                System.out.println("=== Materias aprobadas descendente, desempate por nombre ascendente ===");
                List<Estudiante> copia3 = new ArrayList<>(lista);
                copia3.sort(materiasDescLuegoNombreAsc);
                copia3.forEach(System.out::println);
                System.out.println("(Notar el desempate entre Camila Torres y Lucas González, " +
                                "ambos con 24 materias aprobadas)");
        }
}
