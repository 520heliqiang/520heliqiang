package com.xl.copyright.portal.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 设置/修改登录密码请求
 */
@Data
public class UpdatePasswordRequest {

    /** 当前密码，首次设置时可为空 */
    private String currentPassword;

    /** 新密码 */
    @NotBlank(message = "新密码不能为空")
    @Pattern(regexp = "^\\S{8,20}$", message = "密码长度需为8-20位且不能包含空格")
    private String newPassword;
}
