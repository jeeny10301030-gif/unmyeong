package com.example.unmyeong.domain.saju;

/** 천간(하늘의 10글자). ordinal() 0~9 = 갑~계. 짝수 순번이 양(陽). */
public enum Cheongan {
    GAP("甲", "갑", Ohaeng.WOOD),
    EUL("乙", "을", Ohaeng.WOOD),
    BYEONG("丙", "병", Ohaeng.FIRE),
    JEONG("丁", "정", Ohaeng.FIRE),
    MU("戊", "무", Ohaeng.EARTH),
    GI("己", "기", Ohaeng.EARTH),
    GYEONG("庚", "경", Ohaeng.METAL),
    SIN("辛", "신", Ohaeng.METAL),
    IM("壬", "임", Ohaeng.WATER),
    GYE("癸", "계", Ohaeng.WATER);

    private final String hanja;
    private final String korean;
    private final Ohaeng ohaeng;

    Cheongan(String hanja, String korean, Ohaeng ohaeng) {
        this.hanja = hanja;
        this.korean = korean;
        this.ohaeng = ohaeng;
    }

    public String getHanja() { return hanja; }
    public String getKorean() { return korean; }
    public Ohaeng getOhaeng() { return ohaeng; }
    public boolean isYang() { return ordinal() % 2 == 0; }

    /** 순번(0~9, 음수·10 이상도 알아서 돌려 맞춤)으로 찾기 */
    public static Cheongan of(int index) {
        return values()[Math.floorMod(index, 10)];
    }

    public static Cheongan fromHanja(String hanja) {
        for (Cheongan c : values()) {
            if (c.hanja.equals(hanja)) return c;
        }
        throw new IllegalArgumentException("천간이 아닙니다: " + hanja);
    }
}
