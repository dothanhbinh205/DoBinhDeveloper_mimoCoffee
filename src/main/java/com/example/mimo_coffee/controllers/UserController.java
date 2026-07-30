package com.example.mimo_coffee.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.mimo_coffee.dtos.userDto.ChangePassDto;
import com.example.mimo_coffee.dtos.userDto.ChangeRoleDto;
import com.example.mimo_coffee.dtos.userDto.UserProfileDto;
import com.example.mimo_coffee.services.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

  @Autowired
  private UserService userService;

  @PatchMapping(value = "/updateProfile", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<?> updateProfile(
      @Validated(UserProfileDto.Update.class) @RequestBody UserProfileDto userProfileDto) {
    return new ResponseEntity<>(userService.updateProfile(userProfileDto), HttpStatus.OK);
  }

  @PatchMapping(value = "/updatePass", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<?> updatePass(@Validated(ChangePassDto.Update.class) @RequestBody ChangePassDto changePassDto) {
    userService.updatePass(changePassDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @PatchMapping(value = "/updateRoleId", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<?> updateRoleId(
      @Validated(ChangeRoleDto.Update.class) @RequestBody ChangeRoleDto changeRoleDto) {
    userService.updateRole(changeRoleDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
