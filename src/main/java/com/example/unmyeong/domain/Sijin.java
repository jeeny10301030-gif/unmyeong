package com.example.unmyeong.domain;

/**
 * 태어난 시(12시진). 가입 화면의 선택지와 같은 순서.
 * 사주 계산에서는 ordinal()이 시지(자=0 … 해=11) 순서와 같다.
 */
public enum Sijin {
    JA("자시", "23:30–01:29"),
    CHUK("축시", "01:30–03:29"),
    IN("인시", "03:30–05:29"),
    MYO("묘시", "05:30–07:29"),
    JIN("진시", "07:30–09:29"),
    SA("사시", "09:30–11:29"),
    O("오시", "11:30–13:29"),
    MI("미시", "13:30–15:29"),
    SIN("신시", "15:30–17:29"),
    YU("유시", "17:30–19:29"),
    SUL("술시", "19:30–21:29"),
    HAE("해시", "21:30–23:29");

    private final String koreanName;
    private final String timeRange;

    Sijin(String koreanName, String timeRange) {
        this.koreanName = koreanName;
        this.timeRange = timeRange;
    }

    /** 화면 표시용: "자시 (23:30–01:29)" */
    public String getLabel() {
        return koreanName + " (" + timeRange + ")";
    }
}
