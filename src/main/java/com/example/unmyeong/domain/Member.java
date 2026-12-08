package com.example.unmyeong.domain;

import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.PillarConverter;
import com.example.unmyeong.domain.saju.Saju;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 회원. 이메일이 로그인 아이디다. */
@Entity
@Table(name = "member",
        uniqueConstraints = @UniqueConstraint(name = "uk_member_email", columnNames = "email"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA용 기본 생성자. 밖에서는 create()로 만든다.
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String email;

    /** BCrypt로 암호화된 비밀번호 (평문 저장 금지) */
    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 20)
    private String name;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // DB ENUM 타입 대신 글자 칸: 값을 추가해도 기존 DB와 충돌하지 않게
    @Column(nullable = false, length = 10)
    private Gender gender;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // DB ENUM 타입 대신 글자 칸: 값을 추가해도 기존 DB와 충돌하지 않게
    @Column(name = "calendar_type", nullable = false, length = 10)
    private CalendarType calendarType;

    /** 입력한 그대로의 생년월일 (음력이면 음력 날짜) */
    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    /** 태어난 시. null이면 "모름" → 시주 없이 6글자 분석 */
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // DB ENUM 타입 대신 글자 칸: 값을 추가해도 기존 DB와 충돌하지 않게
    @Column(name = "birth_time", length = 10)
    private Sijin birthTime;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // DB ENUM 타입 대신 글자 칸: 값을 추가해도 기존 DB와 충돌하지 않게
    @Column(nullable = false, length = 10)
    private Role role;

    // ===== 사주 원국 (가입할 때 계산해서 저장. 그룹 궁합 등에서 그대로 꺼내 쓴다) =====
    // DB에는 "甲子"처럼 한자 두 글자로 저장된다. 예전에 가입한 회원을 위해 null 허용 (SajuBackfillRunner가 채움)

    /** 양력 생년월일 (음력으로 가입했으면 변환한 날짜) */
    @Column(name = "solar_birth_date")
    private LocalDate solarBirthDate;

    @Convert(converter = PillarConverter.class)
    @Column(name = "year_pillar", length = 2)
    private Pillar yearPillar;

    @Convert(converter = PillarConverter.class)
    @Column(name = "month_pillar", length = 2)
    private Pillar monthPillar;

    @Convert(converter = PillarConverter.class)
    @Column(name = "day_pillar", length = 2)
    private Pillar dayPillar;

    /** 태어난 시 모름이면 null */
    @Convert(converter = PillarConverter.class)
    @Column(name = "hour_pillar", length = 2)
    private Pillar hourPillar;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 일반 회원(ROLE_USER) 생성. password는 이미 암호화된 값을 넘긴다. */
    public static Member create(String email, String encodedPassword, String name, Gender gender,
                                CalendarType calendarType, LocalDate birthDate, Sijin birthTime) {
        Member member = new Member();
        member.email = email;
        member.password = encodedPassword;
        member.name = name;
        member.gender = gender;
        member.calendarType = calendarType;
        member.birthDate = birthDate;
        member.birthTime = birthTime;
        member.role = Role.USER;
        return member;
    }

    /**
     * 관리자 계정 (AdminAccountInitializer 가 서버 시작 때 만든다).
     * 관리자도 메인 화면을 보므로 생년월일이 필요하다 → 임의의 날짜(1990-01-01, 시간 모름)
     */
    public static Member createAdmin(String email, String encodedPassword) {
        Member member = create(email, encodedPassword, "관리자", Gender.MALE, CalendarType.SOLAR,
                LocalDate.of(1990, 1, 1), null);
        member.role = Role.ADMIN;
        return member;
    }

    /**
     * 마이 페이지에서 내 정보 수정 (이메일·권한은 바꾸지 않는다).
     * 사주는 applySaju 로 따로 다시 저장한다.
     */
    public void updateProfile(String name, Gender gender, CalendarType calendarType, LocalDate birthDate, Sijin birthTime) {
        this.name = name;
        this.gender = gender;
        this.calendarType = calendarType;
        this.birthDate = birthDate;
        this.birthTime = birthTime;
    }

    /** 비밀번호 변경. 이미 암호화된 값을 넘긴다 */
    public void changePassword(String encodedPassword) {
        this.password = encodedPassword;
    }

    /** 계산한 사주를 저장한다 (가입할 때, 태어난 때를 바꿀 때) */
    public void applySaju(LocalDate solarBirthDate, Saju saju) {
        this.solarBirthDate = solarBirthDate;
        this.yearPillar = saju.year();
        this.monthPillar = saju.month();
        this.dayPillar = saju.day();
        this.hourPillar = saju.hour();
    }

    /** 저장된 사주. 아직 계산 전이면 null */
    public Saju getSaju() {
        if (dayPillar == null) return null;
        return new Saju(yearPillar, monthPillar, dayPillar, hourPillar);
    }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
