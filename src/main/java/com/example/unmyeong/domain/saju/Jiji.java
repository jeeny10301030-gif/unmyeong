package com.example.unmyeong.domain.saju;

/**
 * 지지(땅의 12글자). ordinal() 0~11 = 자~해. 짝수 순번이 양(陽).
 * 시진(Sijin)과 순서가 같다.
 */
public enum Jiji {
    JA("子", "자", Ohaeng.WATER),
    CHUK("丑", "축", Ohaeng.EARTH),
    IN("寅", "인", Ohaeng.WOOD),
    MYO("卯", "묘", Ohaeng.WOOD),
    JIN("辰", "진", Ohaeng.EARTH),
    SA("巳", "사", Ohaeng.FIRE),
    O("午", "오", Ohaeng.FIRE),
    MI("未", "미", Ohaeng.EARTH),
    SIN("申", "신", Ohaeng.METAL),
    YU("酉", "유", Ohaeng.METAL),
    SUL("戌", "술", Ohaeng.EARTH),
    HAE("亥", "해", Ohaeng.WATER);

    private final String hanja;
    private final String korean;
    private final Ohaeng ohaeng;

    Jiji(String hanja, String korean, Ohaeng ohaeng) {
        this.hanja = hanja;
        this.korean = korean;
        this.ohaeng = ohaeng;
    }

    public String getHanja() { return hanja; }
    public String getKorean() { return korean; }
    public Ohaeng getOhaeng() { return ohaeng; }
    public boolean isYang() { return ordinal() % 2 == 0; }

    /**
     * 지장간의 정기(본기) = 이 지지를 대표하는 천간. 지지의 십성은 이것으로 정한다 (일반적인 만세력 방식).
     * 子·午·巳·亥는 지지 순번의 음양과 정기의 음양이 반대인 것에 주의 (예: 子는 양 순번이지만 정기 癸는 음수).
     */
    public Cheongan mainStem() {
        return switch (this) {
            case JA -> Cheongan.GYE;
            case CHUK, MI -> Cheongan.GI;
            case IN -> Cheongan.GAP;
            case MYO -> Cheongan.EUL;
            case JIN, SUL -> Cheongan.MU;
            case SA -> Cheongan.BYEONG;
            case O -> Cheongan.JEONG;
            case SIN -> Cheongan.GYEONG;
            case YU -> Cheongan.SIN;
            case HAE -> Cheongan.IM;
        };
    }

    public static Jiji of(int index) {
        return values()[Math.floorMod(index, 12)];
    }

    public static Jiji fromHanja(String hanja) {
        for (Jiji j : values()) {
            if (j.hanja.equals(hanja)) return j;
        }
        throw new IllegalArgumentException("지지가 아닙니다: " + hanja);
    }
}
