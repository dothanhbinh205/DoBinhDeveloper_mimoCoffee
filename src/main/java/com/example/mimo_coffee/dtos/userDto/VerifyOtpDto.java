package com.example.mimo_coffee.dtos.userDto;

import com.example.mimo_coffee.utils.AppConst;
import com.example.mimo_coffee.utils.ErrorCode;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerifyOtpDto {

  @NotNull(message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
  @NotEmpty(message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
  @Pattern(regexp = AppConst.REGEX_EMAIL, message = ErrorCode.CODE_ERROR_DATA_UNSUPPORTED)
  private String email;
  
  @NotNull(message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
  private String otp;

}
