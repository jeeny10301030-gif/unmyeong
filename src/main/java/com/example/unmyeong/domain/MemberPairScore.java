package com.example.unmyeong.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 회원 두 명의 궁합 점수 (그룹 궁합표). CLAUDE.md 규칙 5:
 *  - 두 사람의 "저장된 사주"로 자동 계산·저장
 *  - (작은 회원 ID, 큰 회원 ID) 한 쌍만 저장 → A×B 와 B×A 가 따로 생기지 않는다
 *  - 그룹과 상관없이 두 사람에 대해 하나 (같은 두 사람이 다른 그룹에 있어도 같은 점수를 쓴다)
 */
@Entity
@Table(name = "member_pair_score",
        uniqueConstraints = @UniqueConstraint(name = "uk_member_pair", columnNames = {"member_low_id", "member_high_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberPairScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ID가 작은 쪽 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_low_id", nullable = false)
    private Member memberLow;

    /** ID가 큰 쪽 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_high_id", nullable = false)
    private Member memberHigh;

    @Column(name = "day_master_score", nullable = false) private int dayMasterScore;
    @Column(name = "ohaeng_score", nullable = false) private int ohaengScore;
    @Column(name = "branch_score", nullable = false) private int branchScore;
    @Column(name = "total_score", nullable = false) private int totalScore;

    @Column(name = "calculated_at", nullable = false)
    private LocalDateTime calculatedAt;

    /**
     * 두 회원을 어떤 순서로 넘겨도 (작은 ID, 큰 ID)로 맞춰 저장한다.
     * 점수는 low가 "왼쪽", high가 "오른쪽"일 때 값 (궁합 점수는 순서를 바꿔도 같다)
     */
    public static MemberPairScore of(Member a, Member b, int dayMasterScore, int ohaengScore, int branchScore,
                                     LocalDateTime now) {
        if (a.getId().equals(b.getId())) {
            throw new IllegalArgumentException("같은 회원끼리는 궁합 점수를 만들지 않습니다: " + a.getId());
        }
        MemberPairScore p = new MemberPairScore();
        boolean aIsLow = a.getId() < b.getId();
        p.memberLow = aIsLow ? a : b;
        p.memberHigh = aIsLow ? b : a;
        p.dayMasterScore = dayMasterScore;
        p.ohaengScore = ohaengScore;
        p.branchScore = branchScore;
        p.totalScore = dayMasterScore + ohaengScore + branchScore;
        p.calculatedAt = now;
        return p;
    }

    /** {일간, 오행 보완, 일지} */
    public int[] scores() {
        return new int[]{dayMasterScore, ohaengScore, branchScore};
    }
}
