package com.example.unmyeong.dto;

import lombok.Value;

/** 궁합 "오행 비교" 막대 한 쌍 (나 / 상대) */
@Value
public class OhaengBarView {
    String label;          // "목 木"
    Integer myCount;
    Integer partnerCount;
    String myHeight;       // CSS height 값: "66%" 또는 0개면 "2px"
    String partnerHeight;
}
