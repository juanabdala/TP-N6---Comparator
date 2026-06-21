package ar.edu.unlar.prog3.tpcomparablecomparator.exception;

import java.util.List;

public class CriterioOrdenamientoInvalidoException extends RuntimeException {

    private final String criterioRecibido;
    private final List<String> criteriosAceptados;

    public CriterioOrdenamientoInvalidoException(String criterioRecibido,
                                                   List<String> criteriosAceptados) {
        super("Criterio de ordenamiento no válido: " + criterioRecibido);
        this.criterioRecibido = criterioRecibido;
        this.criteriosAceptados = criteriosAceptados;
    }

    public String getCriterioRecibido() {
        return criterioRecibido;
    }

    public List<String> getCriteriosAceptados() {
        return criteriosAceptados;
    }
}
