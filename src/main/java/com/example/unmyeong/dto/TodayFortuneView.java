package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

/** 메인 "오늘의 운세" 카드 */
@Value
@Builder
public class TodayFortuneView {
    /** "오늘 일진 천간 甲(갑목)은 나에게 편인(偏印)" */
    String basisText;
    /** 십성 짧은 뜻 "남다른 배움 · 직관·연구" */
    String sipSeongMeaning;
    List<AreaRow> areas;
    /** 일지 관계 한 줄 조언 */
    String branchTip;

    String luckyColorName;
    String luckyColorHex;
    int luckyNumber;
    String luckyDirection;
    /** "내 원국에서 가장 약한 토(土) 기운을 채워 주는 쪽" */
    String luckyReason;

    @Value
    @Builder
    public static class AreaRow {
        String label;      // 총운
        int stars;         // 1~5
        String starText;   // ★★★★☆
        String message;
        boolean partnerStar; // 애정: 이성의 별이 뜬 날
    }
}
