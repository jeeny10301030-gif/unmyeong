package com.example.unmyeong.dto;

import lombok.Value;

import java.util.List;

/** 궁합 화면 왼쪽 "나" 카드 */
@Value
public class MySajuCardView {
    String name;
    List<MiniPillarView> pillars; // 시 · 일 · 월 · 년 순서
}
