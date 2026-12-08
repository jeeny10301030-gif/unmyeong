package com.example.unmyeong.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** 새 그룹 만들기 */
@Getter
@Setter
public class GroupCreateRequest {

    @NotBlank(message = "그룹 이름을 입력해 주세요.")
    @Size(max = 20, message = "그룹 이름은 20자 이하로 입력해 주세요.")
    private String name;

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }
}
