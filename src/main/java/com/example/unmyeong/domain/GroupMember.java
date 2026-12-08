package com.example.unmyeong.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 그룹에 참여한 회원 (같은 그룹에 한 번만) */
@Entity
@Table(name = "group_member",
        uniqueConstraints = @UniqueConstraint(name = "uk_group_member", columnNames = {"group_id", "member_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GroupMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private FriendGroup group;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    public static GroupMember of(FriendGroup group, Member member) {
        GroupMember gm = new GroupMember();
        gm.group = group;
        gm.member = member;
        return gm;
    }

    @PrePersist
    void onCreate() {
        this.joinedAt = LocalDateTime.now();
    }
}
