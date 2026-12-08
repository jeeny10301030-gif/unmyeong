package com.example.unmyeong.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** 마이 페이지 비밀번호 변경 폼. 화면에 다시 그릴 때 비밀번호 칸은 채우지 않는다 */
@Getter
@Setter
public class PasswordChangeRequest {

    @NotBlank(message = "지금 비밀번호를 입력해 주세요.")
    private String currentPassword;

    // 가입과 같은 규칙. 빈 칸도 @Size 에서 걸리므로 @NotBlank 는 두지 않는다 (메시지 두 개 방지)
    @NotNull(message = "새 비밀번호를 입력해 주세요.")
    @Size(min = 8, max = 64, message = "비밀번호는 8자 이상 64자 이하로 입력해 주세요.")
    private String newPassword;

    private String newPasswordConfirm;

    @AssertTrue(message = "새 비밀번호와 확인이 서로 달라요.")
    public boolean isConfirmMatches() {
        return newPassword == null || newPassword.equals(newPasswordConfirm);
    }
}
