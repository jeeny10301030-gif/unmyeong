package com.example.unmyeong.domain.saju;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 사주 원국 = 년·월·일·시 네 기둥.
 * 태어난 시를 모르면 hour가 null → 6글자 분석.
 */
public record Saju(Pillar year, Pillar month, Pillar day, Pillar hour) {

    public boolean hasHour() {
        return hour != null;
    }

    /** 일간(日干) = 나를 나타내는 글자. 궁합·일진 해석의 기준 */
    public Cheongan dayMaster() {
        return day.stem();
    }

    /** 시주가 있으면 8글자, 없으면 6글자 */
    public int letterCount() {
        return hasHour() ? 8 : 6;
    }

    /** 년·월·일·(시) 순서의 기둥 목록 */
    public List<Pillar> pillars() {
        List<Pillar> list = new ArrayList<>(List.of(year, month, day));
        if (hasHour()) list.add(hour);
        return Collections.unmodifiableList(list);
    }

    /** 오행 분포: 기둥마다 천간 1 + 지지 1 씩 센다. 없는 오행은 0 */
    public Map<Ohaeng, Integer> ohaengCounts() {
        Map<Ohaeng, Integer> counts = new EnumMap<>(Ohaeng.class);
        for (Ohaeng o : Ohaeng.values()) counts.put(o, 0);
        for (Pillar p : pillars()) {
            counts.merge(p.stem().getOhaeng(), 1, Integer::sum);
            counts.merge(p.branch().getOhaeng(), 1, Integer::sum);
        }
        return counts;
    }

    /** 예) "甲子 丙寅 戊辰 (시주 없음)" */
    @Override
    public String toString() {
        return year + " " + month + " " + day + " " + (hasHour() ? hour.toString() : "(시주 없음)");
    }
}
