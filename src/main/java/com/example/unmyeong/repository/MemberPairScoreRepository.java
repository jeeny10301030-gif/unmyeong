package com.example.unmyeong.repository;

import com.example.unmyeong.domain.MemberPairScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MemberPairScoreRepository extends JpaRepository<MemberPairScore, Long> {

    /** lowId < highId 로 넘길 것 */
    Optional<MemberPairScore> findByMemberLowIdAndMemberHighId(Long lowId, Long highId);

    /** 그룹 멤버들 사이의 점수를 한 번에 */
    List<MemberPairScore> findByMemberLowIdInAndMemberHighIdIn(Collection<Long> lowIds, Collection<Long> highIds);

    /** 마이 페이지에서 사주가 바뀌면: 이 회원이 들어간 쌍 점수를 모두 지운다 (그룹 화면을 열 때 새 사주로 다시 계산된다) */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from MemberPairScore p where p.memberLow.id = :memberId or p.memberHigh.id = :memberId")
    int deleteAllInvolving(@Param("memberId") Long memberId);
}
