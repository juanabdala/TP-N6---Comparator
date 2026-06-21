package ar.edu.unlar.prog3.tpcomparablecomparator.exception;

import java.util.List;

public class ErrorResponse {

    private final String error;
    private final String criterioRecibido;
    private final List<String> criteriosAceptados;

    public ErrorResponse(String error, String criterioRecibido, List<String> criteriosAceptados) {
        this.error = error;
        this.criterioRecibido = criterioRecibido;
        this.criteriosAceptados = criteriosAceptados;
    }

    public String getError() {
        return error;
    }

    public String getCriterioRecibido() {
        return criterioRecibido;
    }

    public List<String> getCriteriosAceptados() {
        return criteriosAceptados;
    }
}
