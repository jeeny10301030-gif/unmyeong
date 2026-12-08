package com.example.unmyeong.repository;

import com.example.unmyeong.domain.GroupRecord;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface GroupRecordRepository extends JpaRepository<GroupRecord, Long> {

    Optional<GroupRecord> findByMemberIdAndGroupId(Long memberId, Long groupId);

    Optional<GroupRecord> findByIdAndMemberId(Long id, Long memberId);

    /** 기록 화면: 기간 안 (from 이상 to 미만) */
    @EntityGraph(attributePaths = "group")
    List<GroupRecord> findByMemberIdAndSavedAtGreaterThanEqualAndSavedAtLessThanOrderBySavedAtDesc(
            Long memberId, LocalDateTime from, LocalDateTime to);

    Optional<GroupRecord> findFirstByMemberIdOrderBySavedAtAsc(Long memberId);

    /** 메인 "최근 기록" */
    @EntityGraph(attributePaths = "group")
    List<GroupRecord> findTop3ByMemberIdOrderBySavedAtDesc(Long memberId);
}
