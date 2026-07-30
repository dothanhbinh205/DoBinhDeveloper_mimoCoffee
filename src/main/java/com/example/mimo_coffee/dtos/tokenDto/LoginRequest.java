package com.example.mimo_coffee.dtos.tokenDto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {
   
   @JsonProperty("email")
   private String email;
   @JsonProperty("password")
   private String password;
}
