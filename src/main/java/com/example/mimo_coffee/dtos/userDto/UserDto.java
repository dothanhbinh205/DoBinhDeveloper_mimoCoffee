package com.example.mimo_coffee.dtos.userDto;

import java.time.LocalDateTime;

import com.example.mimo_coffee.entitis.User;
import com.example.mimo_coffee.utils.AppConst;
import com.example.mimo_coffee.utils.ErrorCode;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {
    
    private Integer id;  
    
    @NotNull(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    @NotEmpty(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    private String userName;

    @NotNull(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    @NotEmpty(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    @Pattern(regexp = AppConst.REGEX_EMAIL, message = ErrorCode.CODE_ERROR_DATA_UNSUPPORTED)
    private String email;
    
    @NotNull(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    @NotEmpty(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    private String password;

    @NotNull(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    @Min(value = AppConst.MIN_ROLE_ID, groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_DATA_UNSUPPORTED)
    @Max(value = AppConst.MAX_ROLE_ID, groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_DATA_UNSUPPORTED)
    private Integer roleId;

    @NotNull(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    @NotEmpty(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    private String address;

    @NotNull(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    @NotEmpty(groups = {New.class, Update.class}, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
    private String phone;


    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public UserDto(User entity) {
        this.id = entity.getId();
        this.userName = entity.getUserName();
        this.email = entity.getEmail();
        this.password = entity.getPassword();
        this.roleId = entity.getRoleId();
        this.address = entity.getAddress();
        this.phone = entity.getPhone();
        this.createdAt = entity.getCreatedAt();
        this.updatedAt = entity.getUpdatedAt();
    }

    public interface New {
    }

    public interface Update {
    }
}
