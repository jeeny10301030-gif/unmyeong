package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Getter;

/**
 * 신년운세 한 항목 카드.
 * 상태는 셋 중 하나: ready(글 있음) / pending(아직 없음 → 화면이 열리면 바로 만들기 요청) / failed(만들기 실패 → 다시 시도 버튼)
 */
@Getter
@Builder
public class FortuneSectionView {
    /** URL 키 (/fortune/love) */
    private final String key;
    private final String title;
    private final String symbol;
    /** 총운 카드는 넓게 */
    private final boolean wide;

    private final boolean ready;
    private final boolean pending;
    private final boolean failed;

    /** 이스케이프를 마친 본문 HTML (FortuneText) */
    private final String bodyHtml;
    /** 총운의 "올해의 한마디" (없으면 null) */
    private final String hanmadi;
    /** "Claude Opus 5.5" */
    private final String modelLabel;
}
