package com.example.unmyeong.dto;

import lombok.Value;

/** 메인 "최근 궁합" */
@Value
public class RecentGunghapView {
    Long id;
    String partnerName;
    Integer totalScore;
    String dayMasterText; // 일간 무토 × 갑목
}
