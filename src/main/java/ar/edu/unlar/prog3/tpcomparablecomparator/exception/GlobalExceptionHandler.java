package ar.edu.unlar.prog3.tpcomparablecomparator.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CriterioOrdenamientoInvalidoException.class)
    public ResponseEntity<ErrorResponse> manejarCriterioInvalido(
            CriterioOrdenamientoInvalidoException ex) {

        ErrorResponse body = new ErrorResponse(
                "Criterio de ordenamiento no válido",
                ex.getCriterioRecibido(),
                ex.getCriteriosAceptados()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
