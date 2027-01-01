package com.balu.URL_Shortener.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    //401, Bad Request##
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<String> handleBadRequestException(Exception e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
    //401##

    //404, Not Found##
    @ExceptionHandler(UrlNotFoundException.class)
    public ResponseEntity<String> handleUrlNotFoundException(UrlNotFoundException e) {
        return ResponseEntity.notFound().build();
    }
    //404

    //410, Expired(gone)
    @ExceptionHandler(LinkExpiredException.class)
    public ResponseEntity<String> handleLinkExpiredException(LinkExpiredException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    //500, Server or Unhandled Exception##
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        return ResponseEntity.internalServerError().body("Internal Server Error");
    }
}
