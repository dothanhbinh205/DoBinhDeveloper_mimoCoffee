package com.example.mimo_coffee.services;

import com.example.mimo_coffee.dtos.userDto.ChangePassDto;
import com.example.mimo_coffee.dtos.userDto.ChangeRoleDto;
import com.example.mimo_coffee.dtos.userDto.LoginRequest;
import com.example.mimo_coffee.dtos.userDto.UserDto;
import com.example.mimo_coffee.dtos.userDto.UserProfileDto;
import com.example.mimo_coffee.dtos.userDto.VerifyOtpDto;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface UserService {
  String login(LoginRequest loginRequest);

  void logout(HttpServletRequest request, HttpServletResponse response);

  boolean addUserAndVerify(VerifyOtpDto verifyOtpDto);

  UserProfileDto updateProfile(UserProfileDto userProfileDto);
  
  void updatePass(ChangePassDto changePassDto);

  void updateRole(ChangeRoleDto changeRoleDto);

  void createPendingRegister(UserDto userDto);
}
