package com.example.unmyeong.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 그룹 (초대 코드로 참여). 표 이름 friend_group: GROUP 은 SQL 예약어라 피한다.
 */
@Entity
@Table(name = "friend_group",
        uniqueConstraints = @UniqueConstraint(name = "uk_friend_group_invite_code", columnNames = "invite_code"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FriendGroup {

    /** 한 그룹 최대 인원 (궁합표가 화면에 들어오도록) */
    public static final int MAX_MEMBERS = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String name;

    /** 예) K7QM-3XPA */
    @Column(name = "invite_code", nullable = false, length = 9)
    private String inviteCode;

    /** 그룹장 (만든 사람) */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Member owner;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public static FriendGroup create(String name, String inviteCode, Member owner) {
        FriendGroup g = new FriendGroup();
        g.name = name;
        g.inviteCode = inviteCode;
        g.owner = owner;
        return g;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
