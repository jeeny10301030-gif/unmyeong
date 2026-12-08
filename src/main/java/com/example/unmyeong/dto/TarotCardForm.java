package com.example.unmyeong.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 관리자 카드 수정·추가 입력값 (규칙 6: 해석·이미지·키워드 수정 필수).
 * 이미지 파일은 따로 MultipartFile 로 받는다 (AdminTarotController).
 */
@Getter
@Setter
public class TarotCardForm {

    @NotBlank(message = "카드 이름을 입력해 주세요.")
    @Size(max = 20, message = "카드 이름은 20자 이하로 입력해 주세요.")
    private String name;

    @NotBlank(message = "키워드를 하나 이상 입력해 주세요.")
    @Size(max = 100, message = "키워드는 모두 합쳐 100자 이하로 입력해 주세요.")
    private String keywords;

    @NotBlank(message = "정방향 해석을 입력해 주세요.")
    @Size(max = 1000, message = "정방향 해석은 1000자 이하로 입력해 주세요.")
    private String uprightMeaning;

    @NotBlank(message = "역방향 해석을 입력해 주세요.")
    @Size(max = 1000, message = "역방향 해석은 1000자 이하로 입력해 주세요.")
    private String reversedMeaning;

    /** 체크하면 올린 이미지를 지우고 기본 카드 그림으로 */
    private Boolean resetImage = false;

    public void setName(String v) { this.name = v == null ? null : v.trim(); }
    public void setUprightMeaning(String v) { this.uprightMeaning = v == null ? null : v.trim(); }
    public void setReversedMeaning(String v) { this.reversedMeaning = v == null ? null : v.trim(); }

    /** "희망 ,회복,, 영감 " → "희망, 회복, 영감" (빈 칸·앞뒤 공백 정리) */
    public void setKeywords(String v) {
        if (v == null) {
            this.keywords = null;
            return;
        }
        this.keywords = String.join(", ", java.util.Arrays.stream(v.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).toList());
    }

    public boolean getResetChecked() { return Boolean.TRUE.equals(resetImage); }
}
