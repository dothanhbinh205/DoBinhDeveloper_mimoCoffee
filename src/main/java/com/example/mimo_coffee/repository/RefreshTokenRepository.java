package com.example.mimo_coffee.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.mimo_coffee.entitis.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Integer>{
  

}
