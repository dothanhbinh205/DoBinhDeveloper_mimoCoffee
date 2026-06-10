package com.example.mimo_coffee.dtos.userDto;

import com.example.mimo_coffee.utils.ErrorCode;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangePassDto {

  private Integer id;

  @NotNull(groups = { New.class, Update.class }, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
  @NotEmpty(groups = { New.class, Update.class }, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
  private String oldPassword;

  @NotNull(groups = { New.class, Update.class }, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
  @NotEmpty(groups = { New.class, Update.class }, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
  private String newPassword;

  @NotNull(groups = { New.class, Update.class }, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
  @NotEmpty(groups = { New.class, Update.class }, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
  private String confirmPassword;
  
  public interface New{
  }

  public interface Update {
  }
}
