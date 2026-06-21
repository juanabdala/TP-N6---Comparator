package ar.edu.unlar.prog3.tpcomparablecomparator.demos;

import ar.edu.unlar.prog3.tpcomparablecomparator.model.Estudiante;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class Ejercicio4_ComparatorsDemo {

    public static void main(String[] args) {
        List<Estudiante> lista = datosDePrueba();

        // 1) Lambda explícita: ordena por cantidadMateriasAprobadas ascendente.
        //    Se usa Integer.compare() en lugar de la resta (e1 - e2) para
        //    evitar el anti-patrón de overflow (ver Ejercicio 6).
        Comparator<Estudiante> porMateriasAprobadas =
                (e1, e2) -> Integer.compare(e1.getCantidadMateriasAprobadas(),
                        e2.getCantidadMateriasAprobadas());

        System.out.println("=== Ordenado por cantidadMateriasAprobadas (lambda explícita, asc) ===");
        List<Estudiante> copia1 = new ArrayList<>(lista);
        copia1.sort(porMateriasAprobadas);
        copia1.forEach(System.out::println);

        // 2) Comparator.comparing() + method reference: nombre alfabético.
        Comparator<Estudiante> porNombre = Comparator.comparing(Estudiante::getNombre);

        System.out.println();
        System.out.println("=== Ordenado por nombre (Comparator.comparing + method reference) ===");
        List<Estudiante> copia2 = new ArrayList<>(lista);
        copia2.sort(porNombre);
        copia2.forEach(System.out::println);

        // 3) Comparator.comparing() + method reference: edad ascendente.
        Comparator<Estudiante> porEdad = Comparator.comparing(Estudiante::getEdad);

        System.out.println();
        System.out.println("=== Ordenado por edad (Comparator.comparing + method reference, asc) ===");
        List<Estudiante> copia3 = new ArrayList<>(lista);
        copia3.sort(porEdad);
        copia3.forEach(System.out::println);
    }

    static List<Estudiante> datosDePrueba() {
        List<Estudiante> lista = new ArrayList<>();
        lista.add(new Estudiante("LU-2024-001", "Martín Quiroga", 8.5, 22, 18));
        lista.add(new Estudiante("LU-2024-002", "Valeria Díaz", 8.5, 20, 15));
        lista.add(new Estudiante("LU-2024-003", "Facundo Castro", 7.2, 24, 22));
        lista.add(new Estudiante("LU-2024-004", "Camila Torres", 9.1, 21, 24));
        lista.add(new Estudiante("LU-2024-005", "Lucas González", 9.1, 23, 24));
        lista.add(new Estudiante("LU-2024-006", "Agustina López", 6.8, 19, 10));
        lista.add(new Estudiante("LU-2024-007", "Nahuel Herrera", 7.5, 22, 14));
        lista.add(new Estudiante("LU-2024-008", "Florencia Ríos", 8.9, 25, 20));
        lista.add(new Estudiante("LU-2024-009", "Tomás Sosa", 6.5, 20, 12));
        lista.add(new Estudiante("LU-2024-010", "Lucía Fernández", 7.8, 21, 16));
        return lista;
    }
}
