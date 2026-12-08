package com.example.unmyeong.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** 초대 코드로 그룹 참여 (그룹 화면, 메인 화면 둘 다) */
@Getter
@Setter
public class GroupJoinRequest {

    @NotBlank(message = "초대 코드를 입력해 주세요.")
    @Size(max = 20, message = "초대 코드가 올바르지 않아요.")
    private String code;
}
