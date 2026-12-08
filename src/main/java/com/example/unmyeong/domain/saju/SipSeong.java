package com.example.unmyeong.domain.saju;

/**
 * 십성(十星): 일간(나)을 기준으로 다른 글자가 어떤 관계인지 10가지로 나눈 것.
 *
 * 정하는 법
 *  1. 오행 관계 (IljinRelation 과 같은 다섯 갈래)
 *     같은 오행 → 비겁 / 내가 생함 → 식상 / 내가 극함 → 재성 / 나를 극함 → 관성 / 나를 생함 → 인성
 *  2. 음양이 나와 같으면 앞의 것(비견·식신·편재·편관·편인), 다르면 뒤의 것(겁재·상관·정재·정관·정인)
 *
 * 지지는 지장간의 정기(Jiji.mainStem)로 판단한다. 예) 丙 일간에게 子(정기 癸, 음수) = 정관
 */
public enum SipSeong {
    BIGYEON("비견", "比肩", "비겁", "나와 같은 힘 · 독립·경쟁"),
    GEOPJAE("겁재", "劫財", "비겁", "나와 겨루는 힘 · 승부욕·나눔"),
    SIKSIN("식신", "食神", "식상", "편안히 표현하는 힘 · 여유·재능"),
    SANGGWAN("상관", "傷官", "식상", "날카롭게 표현하는 힘 · 개성·말솜씨"),
    PYEONJAE("편재", "偏財", "재성", "크게 움직이는 재물 · 활동·기회"),
    JEONGJAE("정재", "正財", "재성", "차곡차곡 모으는 재물 · 성실·관리"),
    PYEONGWAN("편관", "偏官", "관성", "나를 몰아붙이는 힘 · 도전·압박"),
    JEONGGWAN("정관", "正官", "관성", "나를 바로 세우는 힘 · 규칙·평가"),
    PYEONIN("편인", "偏印", "인성", "남다른 배움 · 직관·연구"),
    JEONGIN("정인", "正印", "인성", "나를 돕는 배움 · 지원·안정");

    private final String korean;
    private final String hanja;
    /** 두 개씩 묶은 이름 (비겁·식상·재성·관성·인성) */
    private final String group;
    /** 화면에 덧붙이는 짧은 뜻 */
    private final String meaning;

    SipSeong(String korean, String hanja, String group, String meaning) {
        this.korean = korean;
        this.hanja = hanja;
        this.group = group;
        this.meaning = meaning;
    }

    public String getKorean() { return korean; }
    public String getHanja() { return hanja; }
    public String getGroup() { return group; }
    public String getMeaning() { return meaning; }

    /** 일간 me 에게 천간 other 는 무엇인가 */
    public static SipSeong of(Cheongan me, Cheongan other) {
        boolean sameYinYang = me.isYang() == other.isYang();
        return switch (IljinRelation.of(other.getOhaeng(), me.getOhaeng())) {
            case SAME -> sameYinYang ? BIGYEON : GEOPJAE;
            case OUTPUT -> sameYinYang ? SIKSIN : SANGGWAN;
            case WEALTH -> sameYinYang ? PYEONJAE : JEONGJAE;
            case OFFICER -> sameYinYang ? PYEONGWAN : JEONGGWAN;
            case RESOURCE -> sameYinYang ? PYEONIN : JEONGIN;
        };
    }

    /** 일간 me 에게 지지 branch 는 무엇인가 (정기 기준) */
    public static SipSeong of(Cheongan me, Jiji branch) {
        return of(me, branch.mainStem());
    }
}
