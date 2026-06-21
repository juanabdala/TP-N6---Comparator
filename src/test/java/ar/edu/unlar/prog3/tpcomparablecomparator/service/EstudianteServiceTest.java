package ar.edu.unlar.prog3.tpcomparablecomparator.service;

import ar.edu.unlar.prog3.tpcomparablecomparator.exception.CriterioOrdenamientoInvalidoException;
import ar.edu.unlar.prog3.tpcomparablecomparator.model.Estudiante;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests del EstudianteService. No requieren contexto de Spring: el service
 * no tiene dependencias, así que se instancia directamente con `new`.
 *
 * Incluye 4 tests parametrizados con @CsvSource (Ejercicio 10 - Opción B
 * cubierta también, además de la Opción A de orden multinivel ya
 * implementada en el service/controller).
 */
class EstudianteServiceTest {

    private EstudianteService service;
    private List<Estudiante> datos;

    @BeforeEach
    void setUp() {
        service = new EstudianteService();
        datos = new ArrayList<>();
        datos.add(new Estudiante("LU-2024-001", "Martín Quiroga", 8.5, 22, 18));
        datos.add(new Estudiante("LU-2024-002", "Valeria Díaz", 8.5, 20, 15));
        datos.add(new Estudiante("LU-2024-003", "Facundo Castro", 7.2, 24, 22));
        datos.add(new Estudiante("LU-2024-004", "Camila Torres", 9.1, 21, 24));
        datos.add(new Estudiante("LU-2024-005", "Lucas González", 9.1, 23, 24));
    }

    @ParameterizedTest
    @CsvSource({
            "promedio, asc, LU-2024-003",
            "promedio, desc, LU-2024-004",
            "edad,     asc, LU-2024-002",
            "edad,     desc, LU-2024-003"
    })
    void ordenarPorUnSoloCriterioParametrizado(String sortBy, String order, String legajoEsperadoPrimero) {
        List<Estudiante> resultado = service.ordenar(datos, sortBy, order);
        assertEquals(legajoEsperadoPrimero, resultado.get(0).getLegajo());
    }

    @Test
    void ordenarPorPromedioAscendenteDevuelveElDeMenorPromedioPrimero() {
        List<Estudiante> resultado = service.ordenar(datos, "promedio", "asc");
        assertEquals("Facundo Castro", resultado.get(0).getNombre());
    }

    @Test
    void ordenarPorPromedioDescendenteDesempataPorLegajo() {
        // Camila Torres (004) y Lucas González (005) empatan en promedio 9.1.
        // El tie-break por legajo (ascendente) debe poner 004 antes que 005.
        List<Estudiante> resultado = service.ordenar(datos, "promedio", "desc");
        assertEquals("LU-2024-004", resultado.get(0).getLegajo());
        assertEquals("LU-2024-005", resultado.get(1).getLegajo());
    }

    @Test
    void criterioInexistenteLanzaExcepcionConDatosDescriptivos() {
        CriterioOrdenamientoInvalidoException ex = assertThrows(
                CriterioOrdenamientoInvalidoException.class,
                () -> service.ordenar(datos, "colorFavorito", "asc"));

        assertEquals("colorFavorito", ex.getCriterioRecibido());
        assertEquals(List.of("promedio", "edad", "nombre", "materiasAprobadas", "legajo"),
                ex.getCriteriosAceptados());
    }

    @Test
    void ordenarMultinivelUsaElSegundoCriterioComoDesempate() {
        // promedio desc, edad asc: Camila (9.1, 21) y Lucas (9.1, 23) empatan
        // en promedio, así que desempata por edad ascendente -> Camila primero.
        List<Estudiante> resultado = service.ordenarMultinivel(
                datos, List.of("promedio", "edad"), List.of("desc", "asc"));

        assertEquals("LU-2024-004", resultado.get(0).getLegajo()); // Camila, edad 21
        assertEquals("LU-2024-005", resultado.get(1).getLegajo()); // Lucas, edad 23
    }

    @Test
    void ordenarMultinivelConSegundaDireccionInvertidaCambiaElDesempate() {
        // promedio desc, edad desc: ahora el desempate prioriza la mayor
        // edad -> Lucas (23) antes que Camila (21).
        List<Estudiante> resultado = service.ordenarMultinivel(
                datos, List.of("promedio", "edad"), List.of("desc", "desc"));

        assertEquals("LU-2024-005", resultado.get(0).getLegajo()); // Lucas, edad 23
        assertEquals("LU-2024-004", resultado.get(1).getLegajo()); // Camila, edad 21
    }
}
