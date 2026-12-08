package com.example.unmyeong.repository;

import com.example.unmyeong.domain.FriendGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FriendGroupRepository extends JpaRepository<FriendGroup, Long> {

    Optional<FriendGroup> findByInviteCode(String inviteCode);

    boolean existsByInviteCode(String inviteCode);
}
