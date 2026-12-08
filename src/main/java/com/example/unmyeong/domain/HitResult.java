package com.example.unmyeong.domain;

/**
 * 타로 적중 체크 (CLAUDE.md 규칙 3)
 * 적중률 = 맞았다 ÷ 체크한 카드 수 (보통은 분모에만 포함)
 */
public enum HitResult {
    HIT("맞았다"),
    SO_SO("보통"),
    MISS("틀렸다");

    private final String label;

    HitResult(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
