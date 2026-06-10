package com.example.mimo_coffee.utils;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

@Component
public class OtpGenerator {
    public String generateOtp(){
      SecureRandom secureRandom = new SecureRandom();
      int number = 100000 + secureRandom.nextInt(999999);
      return String.valueOf(number);
    }
}
