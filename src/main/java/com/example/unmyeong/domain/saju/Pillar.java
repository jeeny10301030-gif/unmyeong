package com.example.unmyeong.domain.saju;

/**
 * 기둥(柱) 하나 = 천간 1글자 + 지지 1글자. 예) 甲子
 * DB에는 "甲子"처럼 한자 두 글자로 저장한다 (PillarConverter).
 */
public record Pillar(Cheongan stem, Jiji branch) {

    /**
     * 60갑자 순번(0=甲子, 1=乙丑, … 59=癸亥)으로 만들기.
     * 천간은 10개, 지지는 12개씩 돌기 때문에 순번 하나로 둘 다 정해진다.
     */
    public static Pillar ofSexagenary(int index) {
        int i = Math.floorMod(index, 60);
        return new Pillar(Cheongan.of(i), Jiji.of(i));
    }

    /** "甲子" → Pillar */
    public static Pillar fromHanja(String text) {
        if (text == null || text.length() != 2) {
            throw new IllegalArgumentException("기둥은 한자 두 글자여야 합니다: " + text);
        }
        return new Pillar(Cheongan.fromHanja(text.substring(0, 1)), Jiji.fromHanja(text.substring(1, 2)));
    }

    public String hanja() {
        return stem.getHanja() + branch.getHanja();
    }

    public String korean() {
        return stem.getKorean() + branch.getKorean();
    }

    @Override
    public String toString() {
        return hanja();
    }
}
