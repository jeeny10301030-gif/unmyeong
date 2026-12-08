package com.example.unmyeong.domain.saju;

/** 오행. 순서는 상생 순서(목→화→토→금→수→목)와 같다. */
public enum Ohaeng {
    WOOD("목", "木"),
    FIRE("화", "火"),
    EARTH("토", "土"),
    METAL("금", "金"),
    WATER("수", "水");

    private final String korean;
    private final String hanja;

    Ohaeng(String korean, String hanja) {
        this.korean = korean;
        this.hanja = hanja;
    }

    public String getKorean() { return korean; }
    public String getHanja() { return hanja; }

    /** 내가 생해 주는 오행 (목생화, 화생토, 토생금, 금생수, 수생목) */
    public Ohaeng generates() {
        return values()[(ordinal() + 1) % 5];
    }

    /** 내가 극하는 오행 (목극토, 토극수, 수극화, 화극금, 금극목) */
    public Ohaeng controls() {
        return values()[(ordinal() + 2) % 5];
    }
}
