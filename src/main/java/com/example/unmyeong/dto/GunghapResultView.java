package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

/** 궁합 결과 화면 값 묶음 (1:1 궁합, 그룹 멤버 쌍 공통). 템플릿 조각: layout/gunghap-result */
@Value
@Builder
public class GunghapResultView {
    Long id;
    String title;            // 홍길동 × 김철수 · 연인
    Integer totalScore;
    String summary;          // 한 줄 총평
    String dayMasterLine;    // 일간 무토(戊土) × 갑목(甲木) · 설명
    String scoreBreakdown;   // 일간 관계 40 · 오행 보완 25 · 일지 관계 30
    String leftLegend;       // 오행 비교 범례: "나" 또는 멤버 이름
    String rightLegend;      // "상대 (김철수)" 또는 멤버 이름
    List<OhaengBarView> ohaengBars;
    String complementText;   // 오행 보완 관계 문장
    String trait;            // 자세한 풀이 - 성향
    String flow;             // 자세한 풀이 - 관계의 흐름
    String caution;          // 자세한 풀이 - 조심할 점
    Boolean saved;           // 기록에 저장했는가
    Boolean actions;         // 1:1 궁합이면 true → 기록에 저장 / 결과 링크 복사 버튼
}
