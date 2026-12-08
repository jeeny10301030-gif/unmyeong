package com.example.unmyeong.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 사주 해석 문장. 화면에서 수정하지 않고 data.sql로만 관리한다 (규칙 6: 사주·궁합 해석 수정은 제외).
 * (category, code) 한 쌍에 문장 하나.
 */
@Entity
@Table(name = "interpretation",
        uniqueConstraints = @UniqueConstraint(name = "uk_interpretation_category_code", columnNames = {"category", "code"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Interpretation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // DB ENUM 타입 대신 글자 칸: 값을 추가해도 기존 DB와 충돌하지 않게
    @Column(nullable = false, length = 30)
    private InterpretationCategory category;

    @Column(nullable = false, length = 20)
    private String code;

    @Column(nullable = false, length = 500)
    private String content;
}
