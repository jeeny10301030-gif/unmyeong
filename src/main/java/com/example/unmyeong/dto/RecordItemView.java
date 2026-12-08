package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Value;

/** 기록 목록의 한 칸 (타로 / 궁합 / 그룹 궁합) */
@Value
@Builder
public class RecordItemView {
    Boolean tarot;
    Boolean gunghap;
    Boolean group;

    // ===== 타로 =====
    Long drawId;
    String roman;
    String name;
    String orientation;      // 정방향 / 역방향
    Boolean reversed;
    String orientationColor; // 정방향 #7A5F45, 역방향 #A5533A
    String headline;
    Boolean waiting;         // 오늘 뽑은 카드 → "적중 체크는 내일 0시부터"
    Boolean checkable;       // 어제 이전 + 아직 체크 안 함 → 체크 버튼
    Boolean checked;         // 체크함 → 결과 표시 (+ 바꾸기)
    String prompt;           // 어제 카드, 맞았나요? / 이 카드, 맞았나요?
    String resultLabel;      // 맞았다 / 보통 / 틀렸다
    String resultStyle;      // 결과 표시 색 (CSS)
    Boolean hitPressed;
    Boolean soSoPressed;
    Boolean missPressed;

    // ===== 궁합 =====
    Long gunghapId;
    String relationLabel;
    String partnerName;
    Integer totalScore;
    String summary;

    // ===== 그룹 궁합 =====
    Long groupRecordId;
    Long groupId;
    String groupName;
    Integer averageScore;
    Integer memberCount;
}
