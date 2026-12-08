package com.example.unmyeong.domain.saju;

/**
 * 오늘 일진의 천간 오행이 내 일간 오행과 어떤 관계인지 (십성을 다섯 갈래로 묶은 것).
 */
public enum IljinRelation {
    /** 같은 오행 (비겁) */
    SAME,
    /** 오늘이 나를 생해 줌 (인성) */
    RESOURCE,
    /** 내가 오늘을 생해 줌 (식상) */
    OUTPUT,
    /** 내가 오늘을 극함 (재성) */
    WEALTH,
    /** 오늘이 나를 극함 (관성) */
    OFFICER;

    public static IljinRelation of(Ohaeng today, Ohaeng me) {
        if (today == me) return SAME;
        if (today.generates() == me) return RESOURCE;
        if (me.generates() == today) return OUTPUT;
        if (me.controls() == today) return WEALTH;
        return OFFICER; // 남은 경우는 today.controls() == me 뿐이다
    }
}
