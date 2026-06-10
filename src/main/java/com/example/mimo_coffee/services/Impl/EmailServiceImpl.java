package com.example.mimo_coffee.services.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.example.mimo_coffee.services.EmailService;

@Service
public class EmailServiceImpl implements EmailService {

  @Autowired
  private JavaMailSender mailSender;

  @Override
  public void sendOtpEmail(String toEmail, String otp) {
    SimpleMailMessage message = new SimpleMailMessage();
    message.setTo(toEmail);
    message.setSubject("MIMO APP - MÃ XÁC THỰC ĐĂNG KÝ");
    message.setText("Mã OTP đăng ký tài khoản của bạn là: " + otp
        + "\nMã này có hiệu lực trong 5 phút. Vui lòng không chia sẻ cho bất kỳ ai.");

    mailSender.send(message);
  }
}
