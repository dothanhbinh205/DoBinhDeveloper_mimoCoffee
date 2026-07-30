package com.example.mimo_coffee.services.Impl;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.example.mimo_coffee.dtos.tokenDto.LoginRequest;
import com.example.mimo_coffee.dtos.tokenDto.RefreshTokenResponse;
import com.example.mimo_coffee.dtos.userDto.UserDto;
import com.example.mimo_coffee.dtos.userDto.VerifyOtpDto;
import com.example.mimo_coffee.entitis.RefreshToken;
import com.example.mimo_coffee.entitis.User;
import com.example.mimo_coffee.exceptions.AuthException;
import com.example.mimo_coffee.repository.RefreshTokenRepository;
import com.example.mimo_coffee.repository.UserRepository;
import com.example.mimo_coffee.security.JwtTokenProvider;
import com.example.mimo_coffee.services.EmailService;
import com.example.mimo_coffee.services.SecurityService;
import com.example.mimo_coffee.utils.OtpGenerator;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Service
@AllArgsConstructor
public class SecurityServiceImpl implements SecurityService {

  private final UserRepository userRepository;

  private final PasswordEncoder passwordEncoder;

  private final EmailService emailService;

  private final OtpGenerator otpGenerator;

  private final StringRedisTemplate redisTemplate;

  private final ObjectMapper objectMapper;

  private final RefreshTokenRepository refreshTokenRepository;

  private final JwtTokenProvider jwtTokenProvider;

  @Override
  public RefreshTokenResponse login(LoginRequest loginRequest) {
    Optional<User> userOptional = userRepository.findByEmail(loginRequest.getEmail());

    if (userOptional.isEmpty()) {
      throw new AuthException("Email nay khong ton tại", HttpStatus.NOT_FOUND);
    }

    User user = userOptional.get();

    if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
      throw new AuthException("The password is incorrect!", HttpStatus.UNAUTHORIZED);
    }

    String roleName;

    switch (user.getRoleId()) {
      case 1:
        roleName = "ROLE_USER";
        break;
      case 2:
        roleName = "ROLE_STAFF";
        break;
      case 3:
        roleName = "ROLE_ADMIN";
        break;
      default:
        roleName = "ROLE_USER";
        break;
    }

    Authentication authentication = new UsernamePasswordAuthenticationToken(user.getEmail(), null,
        Collections.singletonList(new SimpleGrantedAuthority(roleName)));

    SecurityContextHolder.getContext().setAuthentication(authentication);

    HttpSession session = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest()
        .getSession(true);

    session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
    session.setAttribute("SPRING_SECURITY_CONTEXT_KEY", authentication);

    String accessToken = jwtTokenProvider.generateAccessToken(user);
    String refreshTokenValue = UUID.randomUUID().toString();

    RefreshToken refreshToken = new RefreshToken();
    refreshToken.setToken(refreshTokenValue);
    refreshToken.setExpriyDate(LocalDateTime.now().plusDays(7));
    refreshToken.setUser(user);
    refreshTokenRepository.save(refreshToken);

    return new RefreshTokenResponse(accessToken, refreshTokenValue, "Bearer", 900L);
  }

  @Override
  public void logout(HttpServletRequest request, HttpServletResponse response) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null) {
      String email = auth.getName();
      Optional<User> userOptional = userRepository.findByEmail(email);
      if (userOptional.isPresent()) {
        refreshTokenRepository.findAll().stream()
            .filter(token -> token.getUser() != null && token.getUser().getId().equals(userOptional.get().getId()))
            .forEach(refreshTokenRepository::delete);
      }
      SecurityContextHolder.clearContext();
      new SecurityContextLogoutHandler().logout(request, response, auth);
    }
  }

  @Override
  public RefreshTokenResponse refreshToken(String refreshToken) {
    Optional<RefreshToken> refreshTokenOptional = refreshTokenRepository.findAll().stream()
        .filter(token -> token.getToken().equals(refreshToken)).findFirst();

    if (refreshTokenOptional.isEmpty()) {
      throw new AuthException("Invalid refresh token", HttpStatus.UNAUTHORIZED);
    }

    RefreshToken token = refreshTokenOptional.get();
    if (token.getExpriyDate().isBefore(LocalDateTime.now())) {
      refreshTokenRepository.delete(token);
      throw new AuthException("Refresh token expired", HttpStatus.UNAUTHORIZED);
    }

    User user = token.getUser();
    String newAccessToken = jwtTokenProvider.generateAccessToken(user);
    String newRefreshTokenValue = UUID.randomUUID().toString();

    token.setToken(newRefreshTokenValue);
    token.setExpriyDate(LocalDateTime.now().plusDays(7));
    refreshTokenRepository.save(token);

    return new RefreshTokenResponse(newAccessToken, newRefreshTokenValue, "Bearer", 900L);
  }

  @Override
  public void createPendingRegister(UserDto userDto) {
    String otp = otpGenerator.generateOtp();
    emailService.sendOtpEmail(userDto.getEmail(), otp);

    redisTemplate.opsForValue().set("OTP_" + userDto.getEmail(), otp, 3, TimeUnit.MINUTES);

    try {
      String userJson = objectMapper.writeValueAsString(userDto);
      redisTemplate.opsForValue().set("USER_" + userDto.getEmail(), userJson, 3, TimeUnit.MINUTES);
    } catch (Exception e) {
      throw new RuntimeException("JSON data packaging error:" + e.getMessage());
    }
  }

  @Override
  public boolean addUserAndVerify(VerifyOtpDto verifyOtpDto) {
    String systemOtp = redisTemplate.opsForValue().get("OTP_" + verifyOtpDto.getEmail());
    if (systemOtp == null || !systemOtp.equals(verifyOtpDto.getOtp())) {
      throw new IllegalArgumentException("The OTP code is incorrect or has expired.");
    }

    String userJson = redisTemplate.opsForValue().get("USER_" + verifyOtpDto.getEmail());
    if (userJson == null) {
      throw new IllegalStateException("Your registration has expired, please try again.");
    }

    UserDto userDto;
    try {
      userDto = objectMapper.readValue(userJson, UserDto.class);
    } catch (Exception e) {
      throw new RuntimeException("Error reading JSON data from Redis: " + e.getMessage());
    }

    String encodedPassword = passwordEncoder.encode(userDto.getPassword());
    int result = userRepository.saveUser(userDto.getUserName(), userDto.getEmail(), encodedPassword,
        userDto.getRoleId(), userDto.getAddress(), userDto.getPhone());

    if (result <= 0) {
      throw new RuntimeException("System error, unable to write data to the database.");
    }

    redisTemplate.delete("OTP_" + verifyOtpDto.getEmail());
    redisTemplate.delete("USER_" + verifyOtpDto.getEmail());

    return true;
  }
}
