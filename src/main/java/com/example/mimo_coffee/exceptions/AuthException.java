package com.example.mimo_coffee.exceptions;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public class AuthException extends RuntimeException {
    private final HttpStatus status;

    public AuthException(String message, HttpStatus status){
      super(message);
      this.status = status;
    }
}
