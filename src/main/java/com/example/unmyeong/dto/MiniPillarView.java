package com.example.unmyeong.dto;

import lombok.Value;

/** 궁합 화면 "나" 카드의 작은 기둥 한 칸 */
@Value
public class MiniPillarView {
    Boolean empty;  // 시간 모름 → 점선 "모름"
    Boolean me;     // 일주 → 초록
    String stem;
    String branch;
}
