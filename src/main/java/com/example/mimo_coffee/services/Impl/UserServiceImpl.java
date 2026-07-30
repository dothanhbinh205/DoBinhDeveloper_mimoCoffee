package com.example.mimo_coffee.services.Impl;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.mimo_coffee.dtos.userDto.ChangePassDto;
import com.example.mimo_coffee.dtos.userDto.ChangeRoleDto;
import com.example.mimo_coffee.dtos.userDto.UserProfileDto;
import com.example.mimo_coffee.entitis.User;
import com.example.mimo_coffee.repository.UserRepository;
import com.example.mimo_coffee.services.UserService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

  private final UserRepository userRepository;

  private final PasswordEncoder passwordEncoder;

  @Override
  public UserProfileDto updateProfile(UserProfileDto userProfileDto) {
    Optional<User> userOptional = userRepository.findById(userProfileDto.getId());
    if (userOptional.isEmpty()) {
      throw new RuntimeException("User not found");
    }
    User user = userOptional.get();
    int result = userRepository.updateProfile(user.getId(), userProfileDto.getUserName(), userProfileDto.getAddress(),
        userProfileDto.getPhone(), LocalDateTime.now());
    return result > 0 ? userProfileDto : null;
  }

  @Override
  public void updatePass(ChangePassDto changePassDto) {

    User user = userRepository.findById(changePassDto.getId())
        .orElseThrow(() -> new RuntimeException("User not found"));

    if (!changePassDto.getNewPassword().equals(changePassDto.getConfirmPassword())) {
      throw new RuntimeException("The two passwords are different");
    }

    boolean checkOldPass = passwordEncoder.matches(changePassDto.getOldPassword(), user.getPassword());

    if (!checkOldPass) {
      throw new RuntimeException("The old password was entered incorrectly.");
    }

    String encryptioNewPassword = passwordEncoder.encode(changePassDto.getNewPassword());

    userRepository.updatePass(user.getId(), encryptioNewPassword);

  }

  @Override
  public void updateRole(ChangeRoleDto changeRoleDto) {
    User user = userRepository.findById(changeRoleDto.getId())
        .orElseThrow(() -> new RuntimeException("User not found"));
    userRepository.updateRoleId(user.getId(), changeRoleDto.getRoleId());
  }

}
