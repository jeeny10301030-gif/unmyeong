package com.example.unmyeong.service.saju;

import com.example.unmyeong.domain.saju.IljinRelation;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 사주를 "어떤 해석 문장을 고를지"로 바꾸는 규칙 모음. (문장 자체는 DB interpretation 표)
 * 상태가 없는 계산만 하므로 static 메서드로 둔다.
 */
public final class SajuReader {

    /** 이 개수 이상이면 "강한 오행" */
    public static final int STRONG_COUNT = 3;

    private SajuReader() {
    }

    /** 원국에 하나도 없는 오행 (목화토금수 순서) */
    public static List<Ohaeng> missing(Saju saju) {
        return saju.ohaengCounts().entrySet().stream()
                .filter(e -> e.getValue() == 0)
                .map(Map.Entry::getKey)
                .toList();
    }

    /** 가장 많은 오행. 3개 이상일 때만 (같으면 목화토금수 순서로 앞의 것) */
    public static Optional<Ohaeng> strongest(Saju saju) {
        return saju.ohaengCounts().entrySet().stream()
                .filter(e -> e.getValue() >= STRONG_COUNT)
                .max((a, b) -> a.getValue().equals(b.getValue())
                        ? Integer.compare(b.getKey().ordinal(), a.getKey().ordinal())
                        : Integer.compare(a.getValue(), b.getValue()))
                .map(Map.Entry::getKey);
    }

    /** 오늘 일진(천간 또는 지지)이 원국에 비어 있던 오행을 채워 주면 그 오행 */
    public static Optional<Ohaeng> filledByToday(Saju saju, Pillar today) {
        List<Ohaeng> missing = missing(saju);
        if (missing.contains(today.stem().getOhaeng())) return Optional.of(today.stem().getOhaeng());
        if (missing.contains(today.branch().getOhaeng())) return Optional.of(today.branch().getOhaeng());
        return Optional.empty();
    }

    /** 오늘 일진 천간과 내 일간의 관계 */
    public static IljinRelation relation(Saju saju, Pillar today) {
        return IljinRelation.of(today.stem().getOhaeng(), saju.dayMaster().getOhaeng());
    }
}
