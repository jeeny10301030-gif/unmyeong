package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.Map;

/** 기록 화면 전체 값 */
@Value
@Builder
public class RecordsPageView {
    List<DateGroup> groups;               // 날짜별 묶음 (이 페이지 것만)
    Boolean empty;
    String emptyMessage;
    List<Map<String, Object>> filters;    // key, label, url, selected, dashed
    List<Map<String, Object>> monthOptions; // value(2026-11), label(2026년 11월), selected
    List<Map<String, Object>> pages;      // number, url, current
    String prevUrl;                       // 없으면 null
    String nextUrl;
    Boolean hasPages;
    String month;                         // 2026-11 (체크 후 같은 화면으로 돌아오기용)
    String type;
    Integer page;
    HitRate hitRate;
    List<MonthCard> monthCards;

    @Value
    public static class DateGroup {
        String label;                     // 11월 26일 · 오늘
        List<RecordItemView> items;
    }

    @Value
    @Builder
    public static class HitRate {
        String monthLabel;                // 11월
        String rateText;                  // 60% / -
        Integer checkedCount;
        Integer hit;
        Integer soSo;
        Integer miss;
        Boolean hasChecked;
    }

    @Value
    public static class MonthCard {
        Long drawId;
        String label;                     // 달 (역)
        String bandStyle;                 // 카드 아래 색 띠 (체크 결과). 미체크면 빈 글자
    }
}
