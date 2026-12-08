package com.example.unmyeong.repository;

import com.example.unmyeong.domain.FortuneReading;
import com.example.unmyeong.domain.FortuneSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FortuneReadingRepository extends JpaRepository<FortuneReading, Long> {

    /** 그해 이미 만든 항목들 (신년운세 화면) */
    List<FortuneReading> findByMemberIdAndFortuneYear(Long memberId, int fortuneYear);

    /** 한 항목 (이미 만들었는지 확인) */
    Optional<FortuneReading> findByMemberIdAndFortuneYearAndSection(Long memberId, int fortuneYear, FortuneSection section);

    /** 마이 페이지에서 사주·성별이 바뀌면: 옛 사주로 쓴 AI 신년운세를 지운다 (다시 들어오면 새로 만든다) */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from FortuneReading f where f.member.id = :memberId")
    int deleteAllOfMember(@Param("memberId") Long memberId);
}
