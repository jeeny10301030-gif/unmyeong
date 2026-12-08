package com.example.unmyeong.domain;

import java.util.Arrays;
import java.util.Optional;

/**
 * 신년운세 항목. 항목마다 따로 AI 에게 요청하고, 어떤 모델을 쓸지는 application.properties 에서 항목별로 정한다.
 * (app.ai.model.{key} — 예: app.ai.model.love=claude-opus-5-5)
 */
public enum FortuneSection {

    TOTAL("total", "총운", "年",
            "한 해 전체의 흐름과 분위기. 올해 힘을 실으면 좋은 일과 조심하면 좋은 태도"),
    LOVE("love", "연애운", "戀",
            "썸·연애·이별 후 새 인연 등 연애 생활. 솔로와 연애 중인 사람 모두에게 맞는 조언"),
    STUDY("study", "학업·시험운", "學",
            "수업·시험 기간·과제·자격증 공부. 공부 습관과 집중법 위주로"),
    CAREER("career", "취업·진로운", "業",
            "진로 고민·인턴·대외활동·취업 준비. 방향 잡기와 준비 방법 위주로"),
    MONEY("money", "금전운", "財",
            "알바·용돈·소비·저축 습관. 돈을 얼마 번다는 단정 없이 돈을 대하는 태도 위주로"),
    RELATION("relation", "인간관계운", "人",
            "친구·동기·동아리·팀플·가족 관계. 갈등을 줄이고 관계를 깊게 하는 방법 위주로");

    /** URL·설정 키 (/fortune/love, app.ai.model.love) */
    private final String key;
    private final String label;
    /** 카드 머리에 쓰는 한자 한 글자 */
    private final String symbol;
    /** AI 에게 알려 주는 "이 항목에서 다룰 내용" */
    private final String focus;

    FortuneSection(String key, String label, String symbol, String focus) {
        this.key = key;
        this.label = label;
        this.symbol = symbol;
        this.focus = focus;
    }

    public String getKey() { return key; }
    public String getLabel() { return label; }
    public String getSymbol() { return symbol; }
    public String getFocus() { return focus; }

    /** 화면 제목: 총운만 "2027년 총운", 나머지는 이름 그대로 */
    public String title(int year) {
        return this == TOTAL ? year + "년 총운" : label;
    }

    public static Optional<FortuneSection> fromKey(String key) {
        return Arrays.stream(values()).filter(s -> s.key.equals(key)).findFirst();
    }
}
