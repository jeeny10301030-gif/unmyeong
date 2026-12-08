package com.example.unmyeong.dto;

import com.example.unmyeong.domain.CalendarType;
import com.example.unmyeong.domain.Gender;
import com.example.unmyeong.domain.Sijin;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 가입 폼 입력값.
 * 화면에서 다시 그릴 때도 이 객체를 그대로 쓰므로(form.xxx) 기본값을 넣어 둔다.
 */
@Getter
@Setter
public class SignupRequest {

    /** 사주 계산 표가 지원하는 가장 이른 해 */
    public static final int MIN_BIRTH_YEAR = 1900;

    @NotBlank(message = "이메일을 입력해 주세요.")
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    @Size(max = 100, message = "이메일은 100자 이하로 입력해 주세요.")
    private String email;

    // 빈 칸("")도 @Size에서 걸리므로 @NotBlank는 따로 두지 않는다 (메시지가 두 개 뜨는 것 방지)
    @NotNull(message = "비밀번호를 입력해 주세요.")
    @Size(min = 8, max = 64, message = "비밀번호는 8자 이상 64자 이하로 입력해 주세요.")
    private String password;

    @NotBlank(message = "이름(닉네임)을 입력해 주세요.")
    @Size(max = 20, message = "이름(닉네임)은 20자 이하로 입력해 주세요.")
    private String name;

    @NotNull(message = "성별을 선택해 주세요.")
    private Gender gender = Gender.MALE;

    @NotNull(message = "달력(양력/음력)을 선택해 주세요.")
    private CalendarType calendarType = CalendarType.SOLAR;

    @NotNull(message = "생년월일을 입력해 주세요.")
    @Past(message = "생년월일은 오늘 이전 날짜여야 합니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) // <input type="date">는 2000-01-31 형식으로 보낸다
    private LocalDate birthDate;

    /** "모름"이면 화면에서 select가 비활성화되어 값이 오지 않는다(null). */
    private Sijin birthTime;

    /** 체크박스는 체크 안 하면 아예 전송되지 않으므로 Boolean(null 가능)으로 받는다. 화면 기본값은 체크. */
    private Boolean birthTimeUnknown = true;

    private Boolean agreeTerms = false;

    // ===== 여러 칸을 함께 보는 검사 (화면에는 errors.메서드이름 으로 표시) =====

    @AssertTrue(message = MIN_BIRTH_YEAR + "년 이후 날짜만 입력할 수 있어요.")
    public boolean isBirthYearSupported() {
        return birthDate == null || birthDate.getYear() >= MIN_BIRTH_YEAR;
    }

    @AssertTrue(message = "태어난 시를 선택하거나 '모름'에 체크해 주세요.")
    public boolean isBirthTimeSelected() {
        return isTimeUnknown() || birthTime != null;
    }

    @AssertTrue(message = "이용약관 및 개인정보 수집·이용에 동의해 주세요.")
    public boolean isTermsAgreed() {
        return Boolean.TRUE.equals(agreeTerms);
    }

    /** 앞뒤 공백은 검증 전에 미리 지운다 (" a@b.com " 이 형식 오류로 걸리지 않게) */
    public void setEmail(String email) {
        this.email = email == null ? null : email.trim();
    }

    // ===== 서비스·화면용 도우미 =====

    public boolean isTimeUnknown() {
        return Boolean.TRUE.equals(birthTimeUnknown);
    }

    /** 저장할 시진. 모름이면 null */
    public Sijin resolvedBirthTime() {
        return isTimeUnknown() ? null : birthTime;
    }

    /** 이메일은 앞뒤 공백 제거 + 소문자로 저장한다 (A@x.com 과 a@x.com 을 같은 계정으로) */
    public String normalizedEmail() {
        return email == null ? null : email.trim().toLowerCase();
    }

    // Mustache는 getXxx()를 찾으므로 라디오·체크박스 checked 표시용 값을 get으로 열어 둔다
    public boolean getGenderFemale() { return gender == Gender.FEMALE; }
    public boolean getCalendarLunar() { return calendarType == CalendarType.LUNAR; }
    public boolean getTimeUnknownChecked() { return isTimeUnknown(); }
    public boolean getTermsChecked() { return isTermsAgreed(); }
    public String getBirthDateText() { return birthDate == null ? "" : birthDate.toString(); }
}
