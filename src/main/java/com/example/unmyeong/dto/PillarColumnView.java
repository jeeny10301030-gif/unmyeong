package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Value;

/** 메인 "내 사주 원국"의 기둥 한 칸 (시주·일주·월주·년주) */
@Value
@Builder
public class PillarColumnView {
    String label;        // "시주", "일주(나)" …
    Boolean me;          // 일주(나) 칸이면 true → 초록 배경
    Boolean empty;       // 시간 모름 → 점선 칸
    String stemHanja;    // 戊
    String stemDesc;     // 무 · 양토
    String stemColor;    // 오행 글자색
    String branchHanja;  // 辰
    String branchDesc;   // 진 · 양토
    String branchColor;
    String stemSipSeong;   // 십성 (일간 기준). 일주(나)의 천간은 "나(일간)"
    String branchSipSeong; // 지지 십성 (지장간 정기 기준)
}
