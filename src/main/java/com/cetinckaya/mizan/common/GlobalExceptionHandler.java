package com.cetinckaya.mizan.common;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {


    /*
    @ExceptionHandler(X.class): "X tipinde bir exception controller'dan kaçarsa bu metodu çağır."
    Parametre: yakalanan exception'ın kendisi. Mesajı ex.getMessage() ile alırsın.
    Dönüş: ProblemDetail. Spring bunu JSON'a çevirir ve içindeki status'u HTTP koduna yazar.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleBadRequest(IllegalArgumentException ex) {
        /*
        ProblemDetail'in statik bir fabrika metodu var: forStatusAndDetail(status, detail).
        Status olarak HttpStatus.BAD_REQUEST, detail olarak exception'ın mesajı.
         */
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleIllegalState(IllegalStateException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,"Request conflicts with existing data");
    }

}
