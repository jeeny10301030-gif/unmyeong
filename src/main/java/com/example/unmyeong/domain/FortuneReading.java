package com.example.unmyeong.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * AI 가 쓴 신년운세 한 항목 (예: 2027년 연애운).
 * 한 번 만들면 저장해 두고 다시 요청하지 않는다 → 비용은 (회원 × 해 × 항목) 한 번씩만.
 * (회원, 해, 항목) 한 쌍은 한 번만 → DB UNIQUE 제약으로도 막는다.
 * AI 호출이 실패하면 저장하지 않는다 (다음에 다시 시도할 수 있게).
 */
@Entity
@Table(name = "fortune_reading",
        uniqueConstraints = @UniqueConstraint(name = "uk_fortune_member_year_section",
                columnNames = {"member_id", "fortune_year", "section"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FortuneReading {

    /** 풀이 글 최대 길이. 지시문은 400~600자지만 넉넉하게 둔다 (MySQL VARCHAR) */
    public static final int MAX_CONTENT = 4000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    /** 몇 년 운세인지 (year 는 MySQL 예약어라 fortune_year) */
    @Column(name = "fortune_year", nullable = false)
    private int fortuneYear;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // DB ENUM 타입 대신 글자 칸: 값을 추가해도 기존 DB와 충돌하지 않게
    @Column(nullable = false, length = 20)
    private FortuneSection section;

    /** 이 글을 쓴 모델 ID (예: claude-opus-5-5). 화면의 "AI 생성" 표시에 쓴다 */
    @Column(nullable = false, length = 50)
    private String model;

    @Column(nullable = false, length = MAX_CONTENT)
    private String content;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public static FortuneReading create(Member member, int fortuneYear, FortuneSection section,
                                        String model, String content) {
        FortuneReading reading = new FortuneReading();
        reading.member = member;
        reading.fortuneYear = fortuneYear;
        reading.section = section;
        reading.model = model;
        reading.content = content.length() > MAX_CONTENT ? content.substring(0, MAX_CONTENT) : content;
        return reading;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
