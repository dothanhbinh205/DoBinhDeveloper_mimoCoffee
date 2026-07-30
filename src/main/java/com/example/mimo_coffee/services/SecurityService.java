package com.example.mimo_coffee.services;

import com.example.mimo_coffee.dtos.tokenDto.LoginRequest;
import com.example.mimo_coffee.dtos.tokenDto.RefreshTokenResponse;
import com.example.mimo_coffee.dtos.userDto.UserDto;
import com.example.mimo_coffee.dtos.userDto.VerifyOtpDto;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface SecurityService {
  RefreshTokenResponse login(LoginRequest loginRequest);

  void logout(HttpServletRequest request, HttpServletResponse response);

  RefreshTokenResponse refreshToken(String refreshToken);

  boolean addUserAndVerify(VerifyOtpDto verifyOtpDto);

  void createPendingRegister(UserDto userDto);
}
