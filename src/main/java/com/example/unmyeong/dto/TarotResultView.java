package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

/** 뽑은 타로 한 장의 화면 값 (타로 화면, 메인 화면에서 함께 쓴다) */
@Value
@Builder
public class TarotResultView {
    Long drawId;
    String roman;            // XVII
    String name;             // 별
    Boolean reversed;        // true면 카드 그림을 180도 뒤집는다 (규칙 1)
    String orientation;      // 정방향 / 역방향
    String headline;         // 해석의 첫 문장 = 한 줄 메시지
    String detail;           // 나머지 해석 (없으면 빈 글자)
    List<String> keywords;
    String imageUrl;         // 올린 이미지 → 1909년 원본 그림 → (22번 이후 추가 카드) null = 번호·문양 그림
    String drawnAtText;      // 11월 26일 14:32
    String cardLabel;        // 화면 읽기 프로그램용: "XVII 별 카드, 역방향이라 뒤집혀 표시됨"
    Boolean today;           // 오늘 뽑은 카드인가

    // ===== 결과 보충 (data.sql TAROT_*). 문장이 없는 카드(관리자가 추가한 22번 이후)는 빈 글자·빈 목록 → 화면에서 숨김 =====
    String story;            // 카드 이야기 (그림 속 상징)
    List<Topic> topics;      // 연애·학업·금전
    String advice;           // 오늘의 조언 한 가지
    String historyText;      // "처음 만난 카드예요" / "이 카드는 이번이 3번째예요"
    String previousText;     // "지난번 11월 20일 · 정방향 · 적중 체크: 맞았다" (처음이면 null)

    @Value
    @Builder
    public static class Topic {
        String label;        // 연애
        String text;
    }
}
