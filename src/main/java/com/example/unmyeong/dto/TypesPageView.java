package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

/** 일간 성격 유형 화면 (/types) */
@Value
@Builder
public class TypesPageView {
    /** 나의 유형 */
    TypeCard me;
    /** 나와 잘 맞는 유형 (운명의 짝·조력자·라이벌) */
    List<Relation> relations;
    /** 10가지 유형 전체 (甲 → 癸) */
    List<TypeCard> all;
    /** 내 그룹 친구들의 유형 (나 제외, 중복 제외) */
    List<Friend> friends;
    boolean hasFriends;
    boolean hasGroups;

    @Value
    @Builder
    public static class TypeCard {
        String key;            // GAP … GYE (화면 안 링크 #type-GAP)
        String hanja;          // 丙
        String korean;         // 병
        String elementText;    // 양의 화(火)
        String color;          // 오행 글자색 (디자인 토큰)
        String name;           // 태양형
        String summary;
        String trait;
        List<String> strengths;
        String caution;
        String love;
        boolean mine;
    }

    @Value
    @Builder
    public static class Relation {
        String label;          // 운명의 짝
        String why;            // 천간합: 서로 끌어당겨 하나가 되는 사이
        String key;
        String hanja;
        String name;
    }

    @Value
    @Builder
    public static class Friend {
        String name;
        String key;
        String hanja;
        String typeName;
        String sipSeongText;   // 나에게 정재
        String badge;          // 운명의 짝 / 같은 유형 / 나의 조력자 / 라이벌 (없으면 null)
    }
}
