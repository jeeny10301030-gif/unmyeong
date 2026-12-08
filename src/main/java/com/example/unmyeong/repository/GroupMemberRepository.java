package com.example.unmyeong.repository;

import com.example.unmyeong.domain.GroupMember;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {

    /** 내가 참여한 그룹들 (먼저 참여한 순서) */
    @EntityGraph(attributePaths = "group")
    List<GroupMember> findByMemberIdOrderByJoinedAtAscIdAsc(Long memberId);

    /** 그룹 멤버 (참여한 순서) */
    @EntityGraph(attributePaths = "member")
    List<GroupMember> findByGroupIdOrderByJoinedAtAscIdAsc(Long groupId);

    boolean existsByGroupIdAndMemberId(Long groupId, Long memberId);

    long countByGroupId(Long groupId);

    /** 관리자 회원 목록: 회원별 참여 그룹 수 */
    @Query("select gm.member.id as memberId, count(gm) as cnt from GroupMember gm where gm.member.id in :ids group by gm.member.id")
    List<MemberCount> countByMemberIds(@Param("ids") Collection<Long> ids);

    /** 마이 페이지 활동 요약: 참여한 그룹 수 */
    long countByMemberId(Long memberId);
}
