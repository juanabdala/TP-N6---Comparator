package ar.edu.unlar.prog3.tpcomparablecomparator.controller;

import ar.edu.unlar.prog3.tpcomparablecomparator.model.Estudiante;
import ar.edu.unlar.prog3.tpcomparablecomparator.repository.EstudianteRepository;
import ar.edu.unlar.prog3.tpcomparablecomparator.service.EstudianteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/**
 * Ejercicio 7: Endpoint REST de estudiantes ordenados.
 *
 * GET /api/estudiantes?sortBy=promedio&amp;order=asc
 *
 * El controller NO contiene lógica de selección de comparators (Ejercicio 8):
 * toda esa responsabilidad vive en EstudianteService. Acá solo se leen los
 * query params, se decide si es orden simple o multinivel (Ejercicio 10 -
 * Opción A, soportando listas separadas por coma) y se delega.
 */
@RestController
public class EstudianteController {

    private final EstudianteRepository repository;
    private final EstudianteService service;

    public EstudianteController(EstudianteRepository repository, EstudianteService service) {
        this.repository = repository;
        this.service = service;
    }

    @GetMapping("/api/estudiantes")
    public List<Estudiante> listarEstudiantes(
            @RequestParam(name = "sortBy", defaultValue = "promedio") String sortBy,
            @RequestParam(name = "order", defaultValue = "asc") String order) {

        List<Estudiante> estudiantes = repository.findAll();

        // Ejercicio 10 - Opción A: si sortBy/order traen comas, es orden
        // multinivel. Si no, es el caso simple del Ejercicio 7.
        if (sortBy.contains(",")) {
            List<String> sortByList = Arrays.asList(sortBy.split(","));
            List<String> orderList = Arrays.asList(order.split(","));
            return service.ordenarMultinivel(estudiantes, sortByList, orderList);
        }

        return service.ordenar(estudiantes, sortBy, order);
    }
}
