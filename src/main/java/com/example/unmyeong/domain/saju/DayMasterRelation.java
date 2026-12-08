package com.example.unmyeong.domain.saju;

/**
 * 궁합: 두 사람 일간(日干)의 관계와 점수 (일간 관계 40점 만점)
 */
public enum DayMasterRelation {
    /** 천간합: 甲己 · 乙庚 · 丙辛 · 丁壬 · 戊癸 (순번 차이가 5) */
    HAP("천간합", 40),
    /** 상생: 한쪽이 다른 쪽을 생해 줌 */
    SAENG("상생", 34),
    /** 같은 오행 */
    SAME("같은 오행", 28),
    /** 상극: 한쪽이 다른 쪽을 극함 */
    GEUK("상극", 18);

    public static final int MAX_SCORE = 40;

    private final String label;
    private final int score;

    DayMasterRelation(String label, int score) {
        this.label = label;
        this.score = score;
    }

    public String getLabel() { return label; }
    public int getScore() { return score; }

    public static DayMasterRelation of(Cheongan a, Cheongan b) {
        // 천간합을 먼저 본다 (戊癸는 토극수이기도 하지만 합이 우선)
        if (Math.abs(a.ordinal() - b.ordinal()) == 5) return HAP;
        Ohaeng x = a.getOhaeng();
        Ohaeng y = b.getOhaeng();
        if (x == y) return SAME;
        if (x.generates() == y || y.generates() == x) return SAENG;
        return GEUK;
    }
}
