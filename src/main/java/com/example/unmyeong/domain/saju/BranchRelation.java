package com.example.unmyeong.domain.saju;

/**
 * 궁합: 두 사람 일지(日支, 일주의 지지)의 관계와 점수 (일지 관계 30점 만점)
 */
public enum BranchRelation {
    /** 육합: 子丑 · 寅亥 · 卯戌 · 辰酉 · 巳申 · 午未 (순번 합이 12로 나눠 1) */
    YUKHAP("육합", 30),
    /** 삼합 같은 무리: 申子辰 · 亥卯未 · 寅午戌 · 巳酉丑 (순번을 4로 나눈 나머지가 같음) */
    SAMHAP("삼합", 26),
    /** 같은 지지 */
    SAME("같은 지지", 20),
    /** 특별한 관계 없음 */
    NORMAL("보통", 18),
    /** 충: 子午 · 丑未 · 寅申 · 卯酉 · 辰戌 · 巳亥 (순번 차이가 6) */
    CHUNG("충", 8);

    public static final int MAX_SCORE = 30;

    private final String label;
    private final int score;

    BranchRelation(String label, int score) {
        this.label = label;
        this.score = score;
    }

    public String getLabel() { return label; }
    public int getScore() { return score; }

    public static BranchRelation of(Jiji a, Jiji b) {
        int x = a.ordinal();
        int y = b.ordinal();
        if (x == y) return SAME;
        if ((x + y) % 12 == 1) return YUKHAP;
        if (Math.abs(x - y) == 6) return CHUNG;
        if (x % 4 == y % 4) return SAMHAP;
        return NORMAL;
    }
}
