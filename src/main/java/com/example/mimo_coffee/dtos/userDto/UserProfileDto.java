package com.example.mimo_coffee.dtos.userDto;

import java.time.LocalDateTime;

import com.example.mimo_coffee.entitis.User;
import com.example.mimo_coffee.utils.ErrorCode;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileDto {
  
private Integer id;  
    
    @NotNull(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    @NotEmpty(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    private String userName;

    @NotNull(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    @NotEmpty(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    private String address;

    @NotNull(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    @NotEmpty(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    private String phone;

    private LocalDateTime updatedAt;
    
    public UserProfileDto(User entity) {
        this.id = entity.getId();
        this.userName = entity.getUserName();
        this.address = entity.getAddress();
        this.phone = entity.getPhone();
        this.updatedAt = entity.getUpdatedAt();
        
    }

    public interface New {
    }

    public interface Update {
    }
}
