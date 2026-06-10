package com.example.mimo_coffee.dtos.userDto;

import com.example.mimo_coffee.utils.AppConst;
import com.example.mimo_coffee.utils.ErrorCode;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChangeRoleDto {

  private Integer id;

  @NotNull(groups = { Update.class }, message = ErrorCode.CODE_ERROR_EMPTY_REQUIRED)
  @Min(value = AppConst.MIN_ROLE_ID, groups = {Update.class }, message = ErrorCode.CODE_ERROR_DATA_UNSUPPORTED)
  @Max(value = AppConst.MAX_ROLE_ID, groups = {Update.class }, message = ErrorCode.CODE_ERROR_DATA_UNSUPPORTED)
  private Integer roleId;

  public interface Update {
  }
}