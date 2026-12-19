package at.etwodigital.core.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DataAccessException;

@RestControllerAdvice
public class Errors {
    @ExceptionHandler(IllegalArgumentException.class) @ResponseStatus(org.springframework.http.HttpStatus.BAD_REQUEST)
    String invalid(IllegalArgumentException ex) { return ex.getMessage(); }

    @ExceptionHandler(DataAccessException.class) @ResponseStatus(org.springframework.http.HttpStatus.CONFLICT)
    String conflict() { return "Verknüpfungen prüfen und erneut versuchen."; }
}
