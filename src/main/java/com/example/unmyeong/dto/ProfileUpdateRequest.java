package com.example.unmyeong.dto;

import com.example.unmyeong.domain.CalendarType;
import com.example.unmyeong.domain.Gender;
import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.Sijin;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 마이 페이지 "내 정보" 수정 폼. 검사 규칙과 메시지는 가입 화면(SignupRequest)과 같다.
 * 이메일(로그인 아이디)은 바꾸지 않는다.
 */
@Getter
@Setter
public class ProfileUpdateRequest {

    @NotBlank(message = "이름(닉네임)을 입력해 주세요.")
    @Size(max = 20, message = "이름(닉네임)은 20자 이하로 입력해 주세요.")
    private String name;

    @NotNull(message = "성별을 선택해 주세요.")
    private Gender gender = Gender.MALE;

    @NotNull(message = "달력(양력/음력)을 선택해 주세요.")
    private CalendarType calendarType = CalendarType.SOLAR;

    @NotNull(message = "생년월일을 입력해 주세요.")
    @Past(message = "생년월일은 오늘 이전 날짜여야 합니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;

    /** "모름"이면 화면에서 select가 비활성화되어 값이 오지 않는다(null). */
    private Sijin birthTime;

    private Boolean birthTimeUnknown = false;

    /** 사주가 바뀌는 수정은 "바뀌기 전·후"를 보여 준 뒤 이 값이 true 로 다시 와야 저장한다 */
    private Boolean confirmSajuChange = false;

    @AssertTrue(message = SignupRequest.MIN_BIRTH_YEAR + "년 이후 날짜만 입력할 수 있어요.")
    public boolean isBirthYearSupported() {
        return birthDate == null || birthDate.getYear() >= SignupRequest.MIN_BIRTH_YEAR;
    }

    @AssertTrue(message = "태어난 시를 선택하거나 '모름'에 체크해 주세요.")
    public boolean isBirthTimeSelected() {
        return isTimeUnknown() || birthTime != null;
    }

    /** 지금 회원 정보로 채운 폼 (마이 페이지를 처음 열 때) */
    public static ProfileUpdateRequest of(Member m) {
        ProfileUpdateRequest r = new ProfileUpdateRequest();
        r.name = m.getName();
        r.gender = m.getGender();
        r.calendarType = m.getCalendarType();
        r.birthDate = m.getBirthDate();
        r.birthTime = m.getBirthTime();
        r.birthTimeUnknown = m.getBirthTime() == null;
        return r;
    }

    public boolean isTimeUnknown() {
        return Boolean.TRUE.equals(birthTimeUnknown);
    }

    public boolean isConfirmed() {
        return Boolean.TRUE.equals(confirmSajuChange);
    }

    /** 저장할 시진. 모름이면 null */
    public Sijin resolvedBirthTime() {
        return isTimeUnknown() ? null : birthTime;
    }

    public String trimmedName() {
        return name == null ? null : name.trim();
    }

    // Mustache 화면용 (라디오·체크박스 checked 표시, 확인 단계의 숨은 칸)
    public boolean getGenderFemale() { return gender == Gender.FEMALE; }
    public boolean getCalendarLunar() { return calendarType == CalendarType.LUNAR; }
    public boolean getTimeUnknownChecked() { return isTimeUnknown(); }
    public String getBirthDateText() { return birthDate == null ? "" : birthDate.toString(); }
    public String getBirthTimeValue() { return birthTime == null ? "" : birthTime.name(); }
}
