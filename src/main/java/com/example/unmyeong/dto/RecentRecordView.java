package com.example.unmyeong.dto;

import lombok.Value;

/** 메인 "최근 기록" 한 줄 */
@Value
public class RecentRecordView {
    String label;      // 타로 · XVII 별 (정)
    String dateText;   // 11.25
    String dotColor;   // 타로 #4A6E57, 궁합 #C2A68C, 그룹 #2F3D34
    String url;
}
