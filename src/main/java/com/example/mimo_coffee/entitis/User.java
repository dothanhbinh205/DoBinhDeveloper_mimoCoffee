package com.example.mimo_coffee.entitis;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.example.mimo_coffee.dtos.userDto.UserDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "users")
@AllArgsConstructor
@NoArgsConstructor
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;
  
  @Column(name = "user_name")
  private String userName;
  
  @Column(name = "email")
  private String email;

  @Column(name = "password")
  private String password;
  
  @Column(name = "role_id")
  private Integer roleId;
  
  @Column(name = "address")
  private String address;

  @Column(name = "phone")
  private String phone;
  
  @CreationTimestamp
  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at")
  private LocalDateTime updatedAt;
  
  public User(UserDto userDto) {
    this.userName = userDto.getUserName();
    this.email = userDto.getEmail();
    this.password = userDto.getPassword();
    this.roleId = userDto.getRoleId();
    this.address = userDto.getAddress();
    this.phone = userDto.getPhone();
    this.createdAt = userDto.getCreatedAt();
    this.updatedAt = userDto.getUpdatedAt();
  }

}
