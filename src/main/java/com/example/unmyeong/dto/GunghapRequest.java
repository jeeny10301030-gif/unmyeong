package com.example.unmyeong.dto;

import com.example.unmyeong.domain.CalendarType;
import com.example.unmyeong.domain.Gender;
import com.example.unmyeong.domain.RelationType;
import com.example.unmyeong.domain.Sijin;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 궁합 상대 입력값 (상대는 회원이 아니어도 된다).
 * 생년월일은 화면 디자인대로 글자(YYYY-MM-DD)로 받는다 → 음력 2월 30일도 입력 가능.
 * 날짜가 실제로 있는지는 GunghapService에서 양력/음력에 맞춰 확인한다.
 */
@Getter
@Setter
public class GunghapRequest {

    @NotBlank(message = "상대 이름(닉네임)을 입력해 주세요.")
    @Size(max = 20, message = "이름(닉네임)은 20자 이하로 입력해 주세요.")
    private String name;

    @NotNull(message = "성별을 선택해 주세요.")
    private Gender gender = Gender.MALE;

    @NotNull(message = "달력(양력/음력)을 선택해 주세요.")
    private CalendarType calendarType = CalendarType.SOLAR;

    @NotBlank(message = "생년월일을 입력해 주세요.")
    // 빈칸은 @NotBlank 메시지만 나오도록 형식 검사에서는 빈 글자를 통과시킨다 (^$|)
    @Pattern(regexp = "^$|\\d{4}-\\d{2}-\\d{2}", message = "생년월일은 YYYY-MM-DD 형식으로 입력해 주세요. (예: 1995-03-15)")
    private String birthDate;

    /** "모름"이면 select가 비활성화되어 값이 오지 않는다(null) */
    private Sijin birthTime;

    /** 체크박스. 화면에 _birthTimeUnknown 표시가 있어 체크를 풀면 false로 들어온다 */
    private Boolean birthTimeUnknown = true;

    @NotNull(message = "관계를 선택해 주세요.")
    private RelationType relation = RelationType.LOVER;

    @AssertTrue(message = "태어난 시를 선택하거나 '모름'에 체크해 주세요.")
    public boolean isBirthTimeSelected() {
        return isTimeUnknown() || birthTime != null;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate == null ? null : birthDate.trim();
    }

    public boolean isTimeUnknown() {
        return Boolean.TRUE.equals(birthTimeUnknown);
    }

    public Sijin resolvedBirthTime() {
        return isTimeUnknown() ? null : birthTime;
    }

    // Mustache용 (checked / selected 표시)
    public boolean getGenderFemale() { return gender == Gender.FEMALE; }
    public boolean getCalendarLunar() { return calendarType == CalendarType.LUNAR; }
    public boolean getTimeUnknownChecked() { return isTimeUnknown(); }
}
