package com.example.unmyeong.repository;

import com.example.unmyeong.domain.Gunghap;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface GunghapRepository extends JpaRepository<Gunghap, Long> {

    /** 본인 것만 찾는다 (남의 궁합 결과 id를 넣어도 비어 있음) */
    Optional<Gunghap> findByIdAndMemberId(Long id, Long memberId);

    /** 메인 "최근 궁합" */
    Optional<Gunghap> findFirstByMemberIdOrderByCreatedAtDescIdDesc(Long memberId);

    /** 기록에 저장한 궁합 중 기간 안의 것 (from 이상 to 미만, 최근부터) */
    List<Gunghap> findByMemberIdAndSavedToRecordsTrueAndCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDescIdDesc(
            Long memberId, LocalDateTime from, LocalDateTime to);

    /** 기록에 저장한 궁합 중 가장 오래된 것 */
    Optional<Gunghap> findFirstByMemberIdAndSavedToRecordsTrueOrderByCreatedAtAsc(Long memberId);

    /** 메인 "최근 기록" */
    List<Gunghap> findTop3ByMemberIdAndSavedToRecordsTrueOrderByCreatedAtDescIdDesc(Long memberId);

    /** 관리자 회원 목록: 회원별 궁합 본 횟수 (기록 저장 여부와 상관없이) */
    @Query("select g.member.id as memberId, count(g) as cnt from Gunghap g where g.member.id in :ids group by g.member.id")
    List<MemberCount> countByMemberIds(@Param("ids") Collection<Long> ids);

    /** 마이 페이지 활동 요약: 궁합 본 횟수 */
    long countByMemberId(Long memberId);
}
