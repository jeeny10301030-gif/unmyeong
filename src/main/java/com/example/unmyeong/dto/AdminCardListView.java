package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.Map;

/** 관리자 카드 목록 */
@Value
@Builder
public class AdminCardListView {
    List<Row> rows;
    String summary;                       // 전체 22장 · 6장씩 · 1–6 표시
    List<Map<String, Object>> pages;      // number, url, current
    String prevUrl;
    String nextUrl;
    String q;                             // 검색어
    Integer page;
    Boolean empty;

    @Value
    @Builder
    public static class Row {
        Long id;
        String roman;
        String name;
        String uprightShort;              // 앞부분만 (30자)
        String reversedShort;
        Boolean uprightEmpty;             // 비어 있으면 "미입력"
        Boolean reversedEmpty;
        Boolean editing;                  // 지금 오른쪽에서 고치는 카드
        String editUrl;
        Boolean hasImage;
    }
}
