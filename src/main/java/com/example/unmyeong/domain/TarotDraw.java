package com.example.unmyeong.domain;

import com.example.unmyeong.exception.HitCheckNotAllowedException;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 하루 한 장 뽑은 타로 (뽑는 즉시 내 기록에 자동 저장).
 * (회원, 날짜) 한 쌍은 한 번만 → DB UNIQUE 제약으로도 막는다 (규칙 2: 하루 1회).
 */
@Entity
@Table(name = "tarot_draw",
        uniqueConstraints = @UniqueConstraint(name = "uk_tarot_draw_member_date", columnNames = {"member_id", "draw_date"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TarotDraw {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id", nullable = false)
    private TarotCard card;

    /** true = 역방향 */
    @Column(name = "is_reversed", nullable = false)
    private boolean reversed;

    /** 뽑은 날 (한국 시간 기준 날짜) */
    @Column(name = "draw_date", nullable = false)
    private LocalDate drawDate;

    @Column(name = "drawn_at", nullable = false)
    private LocalDateTime drawnAt;

    /** 적중 체크 결과. null = 아직 체크 안 함 */
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // DB ENUM 타입 대신 글자 칸: 값을 추가해도 기존 DB와 충돌하지 않게
    @Column(name = "hit_result", length = 10)
    private HitResult hitResult;

    @Column(name = "checked_at")
    private LocalDateTime checkedAt;

    public static TarotDraw create(Member member, TarotCard card, boolean reversed, LocalDateTime now) {
        TarotDraw d = new TarotDraw();
        d.member = member;
        d.card = card;
        d.reversed = reversed;
        d.drawDate = now.toLocalDate();
        d.drawnAt = now;
        return d;
    }

    /** 적중 체크는 뽑은 다음 날 0시부터 (당일은 불가, 규칙 3) */
    public boolean canCheck(LocalDate today) {
        return drawDate.isBefore(today);
    }

    /**
     * 적중 체크 / 변경 (체크한 뒤에도 바꿀 수 있다)
     * @throws HitCheckNotAllowedException 뽑은 당일 (화면에서 버튼을 숨겨도 서버에서 한 번 더 막는다)
     */
    public void check(HitResult result, LocalDateTime now) {
        if (!canCheck(now.toLocalDate())) {
            throw new HitCheckNotAllowedException();
        }
        this.hitResult = result;
        this.checkedAt = now;
    }
}
