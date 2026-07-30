package com.example.mimo_coffee.exceptions;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler  {
  @ExceptionHandler(AuthException.class)
  public ResponseEntity<?> handlAuthException(AuthException ex){
    return ResponseEntity.status(ex.getStatus())
    .body(Map.of(
      "error", ex.getStatus().getReasonPhrase(),
      "message", ex.getMessage()));
  }
}
