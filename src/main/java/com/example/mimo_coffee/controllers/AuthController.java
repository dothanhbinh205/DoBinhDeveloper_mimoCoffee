package com.example.mimo_coffee.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.mimo_coffee.dtos.tokenDto.LoginRequest;
import com.example.mimo_coffee.dtos.tokenDto.RefreshTokenResponse;
import com.example.mimo_coffee.dtos.userDto.UserDto;
import com.example.mimo_coffee.dtos.userDto.VerifyOtpDto;
import com.example.mimo_coffee.services.SecurityService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  @Autowired
  private SecurityService securityService;

  @ResponseBody
  @PostMapping(value = "/login")
  public ResponseEntity<RefreshTokenResponse> handleLogin(@RequestBody LoginRequest loginRequest) {
    return new ResponseEntity<>(securityService.login(loginRequest), HttpStatus.OK);
  }

  @PostMapping(value = "/refresh")
  public ResponseEntity<RefreshTokenResponse> refresh(@RequestBody String refreshToken) {
    return new ResponseEntity<>(securityService.refreshToken(refreshToken), HttpStatus.OK);
  }

  @PostMapping(value = "/logout")
  public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
    securityService.logout(request, response);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/request-user", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<?> PendingRegister(@RequestBody UserDto userDto) {
    securityService.createPendingRegister(userDto);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/VerifyAndSave", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<?> addUserAndVerify(@RequestBody VerifyOtpDto verifyOtpDto) {
    return new ResponseEntity<>(securityService.addUserAndVerify(verifyOtpDto), HttpStatus.OK);
  }
}
