package com.example.mimo_coffee.services.Impl;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.example.mimo_coffee.dtos.userDto.ChangePassDto;
import com.example.mimo_coffee.dtos.userDto.ChangeRoleDto;
import com.example.mimo_coffee.dtos.userDto.LoginRequest;
import com.example.mimo_coffee.dtos.userDto.UserDto;
import com.example.mimo_coffee.dtos.userDto.UserProfileDto;
import com.example.mimo_coffee.dtos.userDto.VerifyOtpDto;
import com.example.mimo_coffee.entitis.User;
import com.example.mimo_coffee.repository.UserRepository;
import com.example.mimo_coffee.services.EmailService;
import com.example.mimo_coffee.services.UserService;
import com.example.mimo_coffee.utils.OtpGenerator;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tools.jackson.databind.ObjectMapper;

@Service
public class UserServiceImpl implements UserService {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Autowired
  private EmailService emailService;

  @Autowired
  private OtpGenerator otpGenerator;

  @Autowired
  private StringRedisTemplate redisTemplate;

  @Autowired
  private ObjectMapper objectMapper;

  @Override
  public String login(LoginRequest loginRequest) {
    Optional<User> userOptional = userRepository.findByEmail(loginRequest.getEmail());

    if (userOptional.isEmpty()) {
      return "Email nay khong ton tại";
    }

    User user = userOptional.get();

    if (passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {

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
    
      Authentication authentication = new UsernamePasswordAuthenticationToken(
        user.getEmail(), null, Collections.singletonList(new SimpleGrantedAuthority(roleName))
      );
      
      SecurityContextHolder.getContext().setAuthentication(authentication);

      HttpSession session = ((ServletRequestAttributes)RequestContextHolder.currentRequestAttributes()).getRequest().getSession(true);

      session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());

      session.setAttribute("SPRING_SECURITY_CONTEXT_KEY", authentication);

      return "Login successful" + user.getUserName();
    } else {
      return "The password is incorrect!";
    }
  }
  
  @Override
  public void logout(HttpServletRequest request, HttpServletResponse response){
      Authentication auth = SecurityContextHolder.getContext().getAuthentication();
      if(auth != null){
        new SecurityContextLogoutHandler().logout(request, response, auth);
      }
  }

  //Nhận Form Đăng ký -> Gửi OTP & Lưu tạm thông tin vào Redis
  @Override
  public void createPendingRegister(UserDto userDto){
       String otp = otpGenerator.generateOtp();
       emailService.sendOtpEmail(userDto.getEmail(), otp);

       redisTemplate.opsForValue().set("OTP_" + userDto.getEmail(), otp, 3, TimeUnit.MINUTES);
       
       try{
       String userJson = objectMapper.writeValueAsString(userDto);
       redisTemplate.opsForValue().set("USER_" + userDto.getEmail(), userJson, 3, TimeUnit.MINUTES);
       }catch(Exception e){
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
