package ar.edu.unlar.prog3.tpcomparablecomparator.service;

import ar.edu.unlar.prog3.tpcomparablecomparator.exception.CriterioOrdenamientoInvalidoException;
import ar.edu.unlar.prog3.tpcomparablecomparator.model.Estudiante;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class EstudianteService {

    private static final String ORDEN_DESCENDENTE = "desc";

    private final Map<String, Comparator<Estudiante>> estrategiasDeOrden;

    public EstudianteService() {
        Map<String, Comparator<Estudiante>> mapa = new LinkedHashMap<>();
        mapa.put("promedio", Comparator.comparingDouble(Estudiante::getPromedio));
        mapa.put("edad", Comparator.comparingInt(Estudiante::getEdad));
        mapa.put("nombre", Comparator.comparing(Estudiante::getNombre));
        mapa.put("materiasAprobadas", Comparator.comparingInt(Estudiante::getCantidadMateriasAprobadas));
        mapa.put("legajo", Comparator.comparing(Estudiante::getLegajo));
        this.estrategiasDeOrden = mapa;
    }

    public List<Estudiante> ordenar(List<Estudiante> lista, String sortBy, String order) {
        Comparator<Estudiante> comparator = construirComparatorIndividual(sortBy, order);
        Comparator<Estudiante> conTieBreak = comparator.thenComparing(Estudiante::getLegajo);

        List<Estudiante> resultado = new ArrayList<>(lista);
        resultado.sort(conTieBreak);
        return resultado;
    }

    public List<Estudiante> ordenarMultinivel(List<Estudiante> lista,
                                               List<String> sortByList,
                                               List<String> orderList) {
        if (sortByList == null || sortByList.isEmpty()) {
            throw new CriterioOrdenamientoInvalidoException("(vacío)", getCriteriosAceptados());
        }

        Comparator<Estudiante> comparatorCombinado = null;
        for (int i = 0; i < sortByList.size(); i++) {
            String sortBy = sortByList.get(i).trim();
            String order = (i < orderList.size()) ? orderList.get(i).trim() : "asc";

            Comparator<Estudiante> nivel = construirComparatorIndividual(sortBy, order);
            comparatorCombinado = (comparatorCombinado == null)
                    ? nivel
                    : comparatorCombinado.thenComparing(nivel);
        }

        Comparator<Estudiante> conTieBreakFinal = comparatorCombinado.thenComparing(Estudiante::getLegajo);

        List<Estudiante> resultado = new ArrayList<>(lista);
        resultado.sort(conTieBreakFinal);
        return resultado;
    }

    private Comparator<Estudiante> construirComparatorIndividual(String sortBy, String order) {
        Comparator<Estudiante> base = estrategiasDeOrden.get(sortBy);
        if (base == null) {
            throw new CriterioOrdenamientoInvalidoException(sortBy, getCriteriosAceptados());
        }
        return ORDEN_DESCENDENTE.equalsIgnoreCase(order) ? base.reversed() : base;
    }

    public List<String> getCriteriosAceptados() {
        return new ArrayList<>(estrategiasDeOrden.keySet());
    }
}
