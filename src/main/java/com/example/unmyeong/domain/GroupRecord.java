package com.example.unmyeong.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 그룹 궁합을 "내 기록"에 남긴 것 (그룹 화면의 "기록에 저장", 규칙 5).
 * 점수는 member_pair_score 에 이미 저장돼 있고, 이것은 기록 화면에 보여 주기 위한 표시다.
 * 저장할 때의 평균 점수와 인원을 함께 남긴다 (이후 멤버가 늘어도 기록은 그때 모습).
 */
@Entity
@Table(name = "group_record",
        uniqueConstraints = @UniqueConstraint(name = "uk_group_record", columnNames = {"member_id", "group_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GroupRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private FriendGroup group;

    @Column(name = "average_score", nullable = false)
    private int averageScore;

    @Column(name = "member_count", nullable = false)
    private int memberCount;

    /** 마지막으로 "기록에 저장"을 누른 때 */
    @Column(name = "saved_at", nullable = false)
    private LocalDateTime savedAt;

    public static GroupRecord of(Member member, FriendGroup group, int averageScore, int memberCount, LocalDateTime now) {
        GroupRecord r = new GroupRecord();
        r.member = member;
        r.group = group;
        r.update(averageScore, memberCount, now);
        return r;
    }

    /** 다시 저장하면 지금 점수로 갱신 */
    public void update(int averageScore, int memberCount, LocalDateTime now) {
        this.averageScore = averageScore;
        this.memberCount = memberCount;
        this.savedAt = now;
    }
}
