package ar.edu.unlar.prog3.tpcomparablecomparator.demos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Ejercicio1_ErrorCompilacion {

    static class EstudianteSinComparable {
        private final String legajo;
        private final String nombre;
        private final double promedio;

        EstudianteSinComparable(String legajo, String nombre, double promedio) {
            this.legajo = legajo;
            this.nombre = nombre;
            this.promedio = promedio;
        }

        @Override
        public String toString() {
            return legajo + " - " + nombre + " (" + promedio + ")";
        }
    }

    public static void main(String[] args) {
        List<EstudianteSinComparable> lista = new ArrayList<>();
        lista.add(new EstudianteSinComparable("LU-2024-001", "Martín Quiroga", 8.5));
        lista.add(new EstudianteSinComparable("LU-2024-002", "Valeria Díaz", 8.5));
        lista.add(new EstudianteSinComparable("LU-2024-003", "Facundo Castro", 7.2));
        lista.add(new EstudianteSinComparable("LU-2024-004", "Camila Torres", 9.1));
        lista.add(new EstudianteSinComparable("LU-2024-005", "Lucas González", 9.1));

        System.out.println("Lista sin ordenar: " + lista);

        System.out.println("Para poder ordenar esta lista, la clase debe " +
                "implementar Comparable<T> (ver Ejercicio 2).");
    }
}
