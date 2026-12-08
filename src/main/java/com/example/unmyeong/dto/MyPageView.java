package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

/** 마이 페이지 위쪽: 내 계정, 사주 원국, 활동 요약 */
@Value
@Builder
public class MyPageView {
    String email;
    String name;
    String joinedText;          // 2026.11.26 가입
    String letterBadge;         // 오시 출생 · 8글자 / 태어난 시 모름 · 6글자
    List<PillarCell> pillars;   // 시주 · 일주(나) · 월주 · 년주

    long tarotCount;
    String hitRateText;         // 40% (맞았다 2 / 체크 5), 체크한 카드가 없으면 "아직 체크한 카드가 없어요"
    long gunghapCount;
    long groupCount;

    /** 기둥 한 칸 */
    @Value
    @Builder
    public static class PillarCell {
        String label;           // 시주, 일주(나) …
        String hanja;           // 丙寅 (모름이면 빈칸)
        String korean;          // 병인
        boolean me;             // 일주(나)
        boolean empty;          // 시간 모름
        boolean changed;        // 수정 확인 화면: 바뀐 기둥
    }
}
