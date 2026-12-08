package com.example.unmyeong.repository;

import com.example.unmyeong.domain.TarotDraw;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.unmyeong.domain.HitResult;
import java.util.Collection;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TarotDrawRepository extends JpaRepository<TarotDraw, Long> {

    /** 오늘 뽑은 카드 (카드 정보도 한 번에 가져온다) */
    @EntityGraph(attributePaths = "card")
    Optional<TarotDraw> findByMemberIdAndDrawDate(Long memberId, LocalDate drawDate);

    /** 본인 것만 */
    @EntityGraph(attributePaths = "card")
    Optional<TarotDraw> findByIdAndMemberId(Long id, Long memberId);

    /** 기간 안의 타로 기록 (최근 날짜부터) */
    @EntityGraph(attributePaths = "card")
    List<TarotDraw> findByMemberIdAndDrawDateBetweenOrderByDrawDateDesc(Long memberId, LocalDate from, LocalDate to);

    /** 가장 오래된 기록 (기간 선택 목록을 만들 때) */
    Optional<TarotDraw> findFirstByMemberIdOrderByDrawDateAsc(Long memberId);

    /** 메인 "최근 기록" */
    @EntityGraph(attributePaths = "card")
    List<TarotDraw> findTop3ByMemberIdOrderByDrawDateDesc(Long memberId);

    /** 관리자 회원 목록: 회원별 타로 기록 수 */
    @Query("select d.member.id as memberId, count(d) as cnt from TarotDraw d where d.member.id in :ids group by d.member.id")
    List<MemberCount> countByMemberIds(@Param("ids") Collection<Long> ids);

    /** 마이 페이지 활동 요약: 전체 타로 수 / 체크한 수 / 결과별 수 */
    long countByMemberId(Long memberId);

    long countByMemberIdAndHitResultIsNotNull(Long memberId);

    long countByMemberIdAndHitResult(Long memberId, HitResult hitResult);

    /** 타로 결과 "나와 이 카드의 기록": 같은 카드를 뽑은 날들 (최근부터) */
    List<TarotDraw> findByMemberIdAndCardIdOrderByDrawDateDesc(Long memberId, Long cardId);
}
