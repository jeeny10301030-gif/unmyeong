package com.example.unmyeong.domain;

/**
 * 사주 해석 문장의 종류. 문장 내용은 data.sql(초기 SQL)로 관리한다 (CLAUDE.md 규칙 6).
 * code 칸에 들어가는 값도 함께 적어 둔다.
 */
public enum InterpretationCategory {
    // ===== 메인 (내 사주) =====
    /** 원국에 없는 오행. code = WOOD/FIRE/EARTH/METAL/WATER */
    OHAENG_MISSING,
    /** 3글자 이상으로 강한 오행. code = WOOD/… */
    OHAENG_STRONG,
    /** 비어 있지도, 몰리지도 않은 고른 분포. code = ALL */
    OHAENG_BALANCED,
    /** 오늘 일진이 비어 있던 오행을 채워 줄 때. code = WOOD/… */
    ILJIN_FILL,
    /** 오늘 일진의 천간과 내 일간의 관계. code = SAME/RESOURCE/OUTPUT/WEALTH/OFFICER (IljinRelation) */
    ILJIN_RELATION,

    // ===== 메인: 오늘의 운세 (점수 규칙: service/saju/TodayFortuneRules) =====
    /** 오늘 일진 천간의 십성에 따른 영역별 문장. code = BIGYEON/GEOPJAE/…/JEONGIN (SipSeong) */
    TODAY_TOTAL,
    TODAY_LOVE,
    TODAY_MONEY,
    TODAY_STUDY,
    /** 오늘 일진 지지와 내 일지의 관계 한 줄 조언. code = YUKHAP/SAMHAP/SAME/NORMAL/CHUNG (BranchRelation) */
    TODAY_BRANCH,

    // ===== 일간 성격 유형 (/types). code = GAP/EUL/…/GYE (Cheongan 이름) =====
    /** 유형 이름 (예: 태양형) */
    TYPE_NAME,
    /** 한 줄 소개 */
    TYPE_SUMMARY,
    /** 성격 (두세 문장) */
    TYPE_TRAIT,
    /** 강점 키워드 (쉼표로 구분) */
    TYPE_STRENGTH,
    /** 조심할 점 */
    TYPE_CAUTION,
    /** 연애 스타일 */
    TYPE_LOVE,

    // ===== 타로 결과 보충 (TarotService). 관리자가 추가한 22번 이후 카드는 문장이 없어서 화면에서 숨긴다 =====
    /** 카드 이야기 (1909년 원본 그림 속 상징). code = 카드 번호 "0" ~ "21" */
    TAROT_STORY,
    /** 주제별 해석. code = "번호_U"(정방향) / "번호_R"(역방향). 예: "19_U" */
    TAROT_LOVE,
    TAROT_STUDY,
    TAROT_MONEY,
    /** 오늘의 조언 한 가지. code = "번호_U" / "번호_R" */
    TAROT_ADVICE,

    // ===== 궁합 =====
    /** 한 줄 총평. code = HIGH(80 이상)/GOOD(65~79)/MID(50~64)/LOW(50 미만) */
    GUNGHAP_SUMMARY,
    /** 일간 관계 짧은 설명. code = HAP/SAENG/SAME/GEUK (DayMasterRelation) */
    GUNGHAP_DAY_MASTER,
    /** 자세한 풀이 - 성향. code = HAP/SAENG/SAME/GEUK */
    GUNGHAP_TRAIT,
    /** 자세한 풀이 - 관계의 흐름. code = YUKHAP/SAMHAP/SAME/NORMAL/CHUNG (BranchRelation) */
    GUNGHAP_FLOW,
    /** 자세한 풀이 - 조심할 점. code = CHUNG/GEUK/BOTH_MISSING/NONE */
    GUNGHAP_CAUTION,

    // ===== 그룹 =====
    /** 그룹 총평 (멤버 쌍 평균 점수 구간). code = HIGH/GOOD/MID/LOW (GunghapViewFactory.summaryCode 와 같은 구간) */
    GROUP_SUMMARY,
    /** 그룹 오행 요약에 쓰는 오행별 성격 낱말 (예: 목 → 실행력). code = WOOD/FIRE/EARTH/METAL/WATER */
    GROUP_TRAIT
}
