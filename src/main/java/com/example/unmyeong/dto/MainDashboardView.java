package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

/** 메인(내 사주 대시보드) 화면에 필요한 값 묶음. 템플릿에서는 {{dashboard.xxx}} */
@Value
@Builder
public class MainDashboardView {
    String todayText;          // 2026년 11월 26일
    String todayPillarText;    // 임오(壬午)일
    String dayMasterText;      // 무토(戊土)
    String typeHanja;          // 일간 성격 유형 버튼 (/types): 丙
    String typeName;           //   태양형
    String typeSummary;        //   한 줄 소개
    String typeColor;          //   오행 글자색
    String iljinMessage;       // 오늘 일진 한 줄
    TodayFortuneView todayFortune; // 오늘의 운세 (총운·애정·금전·학업 + 행운 요소)
    String letterBadge;        // 태어난 시 모름 · 6글자 분석
    List<PillarColumnView> pillarColumns; // 시·일·월·년 순서 (화면 왼쪽부터)
    List<OhaengView> ohaeng;   // 목화토금수
    String ohaengMessage;      // 오행 해석 문장
    RecentGunghapView recentGunghap; // 최근 궁합 (없으면 null)
    TarotResultView todayTarot;      // 오늘 뽑은 타로 (안 뽑았으면 null)
    List<RecentRecordView> recentRecords; // 최근 기록 3개 (없으면 빈 목록)
}
