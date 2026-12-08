package com.example.unmyeong.dto;

import lombok.Value;

/** 메인 "오행 분포"의 육각형 하나 */
@Value
public class OhaengView {
    String hanja;    // 木
    String korean;   // 목
    Integer count;
    String color;    // 육각형 배경색 (금은 빈칸이라 사용 안 함)
    Boolean hollow;  // 금(金): 디자인 토큰상 색 대신 빈칸(테두리)으로 그린다
}
