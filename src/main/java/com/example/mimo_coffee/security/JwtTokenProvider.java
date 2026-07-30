package com.example.mimo_coffee.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.example.mimo_coffee.entitis.User;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtTokenProvider {

  @Value("${app.jwt-secret}")
  private String jwtSecret;

  @Value("${app.time}")
  private long accessTokenExpiration;

  private SecretKey getSigningKey() {
    return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
  }

  public String generateAccessToken(User user) {
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + accessTokenExpiration);

    Map<String, Object> extraClaims = new HashMap<>();
    extraClaims.put("id", user.getId());
    extraClaims.put("userName", user.getUserName());
    extraClaims.put("email", user.getEmail());
    extraClaims.put("address", user.getAddress());
    extraClaims.put("password", user.getPassword());
    extraClaims.put("phone", user.getPhone());
    extraClaims.put("roleId", user.getRoleId());
    extraClaims.put("createdAt", user.getCreatedAt());
    extraClaims.put("updatedAt", user.getUpdatedAt());

    return Jwts.builder()
      .claims(extraClaims)
      .subject(user.getEmail())
      .issuedAt(now)
      .expiration(expiryDate)
      .signWith(getSigningKey())
      .compact();
  }

  public String getEmailWithToken(String token) {
    return Jwts.parser()
      .verifyWith(getSigningKey())
      .build()
      .parseSignedClaims(token)
      .getPayload()
      .getSubject();
  }

  public Boolean validateToken(String authToken){
      try {
        Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(authToken);
        return true;
      } catch (JwtException | IllegalArgumentException e) {
         return false;
      }
  }

}