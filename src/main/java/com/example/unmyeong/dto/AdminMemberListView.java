package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.Map;

/** 관리자 회원 목록 (조회 전용) */
@Value
@Builder
public class AdminMemberListView {
    List<Row> rows;
    String summary;                       // 전체 12명 · 10명씩 · 1–10 표시
    List<Map<String, Object>> pages;      // number, url, current
    String prevUrl;
    String nextUrl;
    String q;                             // 검색어
    Boolean empty;
    long totalMembers;                    // 위쪽 요약: 전체 회원
    long adminCount;                      //            관리자

    @Value
    @Builder
    public static class Row {
        Long id;
        String name;
        String email;
        Boolean admin;                    // 관리자면 "관리자" 표시
        String joinedText;                // 2026.11.26
        String dayPillarText;             // 丙寅(병인), 계산 전이면 "계산 전"
        String letterText;                // 8글자 / 6글자
        long tarotCount;
        long gunghapCount;
        long groupCount;
    }
}
