package com.example.mimo_coffee.utils;

public interface AppConst {

  public static final String REGEX_EMAIL = "^[\\w.-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$";
  
  int MAX_ROLE_ID = 3;
  int MIN_ROLE_ID = 1;

  public enum UserRole {
    ROLE_ADMIN, ROLE_USER
  }
}
