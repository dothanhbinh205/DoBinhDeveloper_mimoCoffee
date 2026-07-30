package com.example.mimo_coffee.services;

import com.example.mimo_coffee.dtos.userDto.ChangePassDto;
import com.example.mimo_coffee.dtos.userDto.ChangeRoleDto;
import com.example.mimo_coffee.dtos.userDto.UserProfileDto;

public interface UserService {
  UserProfileDto updateProfile(UserProfileDto userProfileDto);

  void updatePass(ChangePassDto changePassDto);

  void updateRole(ChangeRoleDto changeRoleDto);
}
