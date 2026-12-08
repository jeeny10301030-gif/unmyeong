package com.example.unmyeong.service;

import com.example.unmyeong.domain.GroupMember;
import com.example.unmyeong.domain.InterpretationCategory;
import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.saju.Cheongan;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.domain.saju.SipSeong;
import com.example.unmyeong.dto.TypesPageView;
import com.example.unmyeong.repository.GroupMemberRepository;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.service.saju.SajuCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 일간 성격 유형 (/types). 일간(태어난 날의 천간) 10가지를 "태양형", "바다형" 같은 유형으로 보여 준다.
 *  - 유형 이름·설명 문장: data.sql 의 TYPE_* 해석 문장 (code = Cheongan 이름)
 *  - 잘 맞는 유형은 문장이 아니라 사주 규칙으로 계산한다
 *      운명의 짝    = 천간합 (甲己·乙庚·丙辛·丁壬·戊癸 = 순번 차이 5)
 *      든든한 조력자 = 나에게 정인인 천간 (나를 생해 주고 음양이 다름)
 *      함께 크는 라이벌 = 나에게 겁재인 천간 (같은 오행, 음양이 다름)
 *  - 내 그룹 친구들의 유형도 함께 보여 준다 (그룹 화면에서 이미 서로의 사주로 궁합을 보는 사이)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DayMasterTypeService {

    /** 오행 글자색 (디자인 토큰. 토는 밝은 카드 위 글자로 흐려서 금색 글자, 금은 보조 글자) */
    private static final Map<Ohaeng, String> TEXT_COLOR = Map.of(
            Ohaeng.WOOD, "#5D866C", Ohaeng.FIRE, "#A5533A", Ohaeng.EARTH, "#7A5F45",
            Ohaeng.METAL, "#5A5C52", Ohaeng.WATER, "#4F6E8C");

    private final MemberRepository memberRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final InterpretationService interpretationService;
    private final SajuCalculator sajuCalculator;

    public TypesPageView page(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalStateException("로그인한 회원을 찾을 수 없습니다: " + memberId));
        Cheongan me = dayMasterOf(member);

        List<TypesPageView.TypeCard> all = Arrays.stream(Cheongan.values())
                .map(c -> card(c, c == me))
                .toList();

        // 내가 속한 그룹들의 멤버 (나 제외, 여러 그룹에 같이 있으면 한 번만, 먼저 만난 순서)
        Map<Long, Member> friends = new LinkedHashMap<>();
        List<GroupMember> myGroups = groupMemberRepository.findByMemberIdOrderByJoinedAtAscIdAsc(memberId);
        for (GroupMember mine : myGroups) {
            for (GroupMember gm : groupMemberRepository.findByGroupIdOrderByJoinedAtAscIdAsc(mine.getGroup().getId())) {
                if (!gm.getMember().getId().equals(memberId)) {
                    friends.putIfAbsent(gm.getMember().getId(), gm.getMember());
                }
            }
        }

        return TypesPageView.builder()
                .me(all.get(me.ordinal()))
                .relations(relations(me))
                .all(all)
                .friends(friends.values().stream().map(f -> friend(me, f)).toList())
                .hasFriends(!friends.isEmpty())
                .hasGroups(!myGroups.isEmpty())
                .build();
    }

    /** 메인 화면 링크용 짧은 이름 ("丙 태양형") */
    public String shortLabel(Cheongan dayMaster) {
        return dayMaster.getHanja() + " " + text(InterpretationCategory.TYPE_NAME, dayMaster);
    }

    // ===== 잘 맞는 유형 (계산) =====

    /** 천간합 짝: 순번 차이가 5 (甲己, 乙庚, 丙辛, 丁壬, 戊癸) */
    static Cheongan hapPartner(Cheongan me) {
        return Cheongan.of(me.ordinal() + 5);
    }

    /** 나에게 이 십성인 천간 (10개 중 정확히 하나) */
    static Cheongan stemWith(Cheongan me, SipSeong sip) {
        return Arrays.stream(Cheongan.values()).filter(c -> SipSeong.of(me, c) == sip).findFirst().orElseThrow();
    }

    private List<TypesPageView.Relation> relations(Cheongan me) {
        List<TypesPageView.Relation> list = new ArrayList<>();
        list.add(relation("운명의 짝", "천간합 · 서로 끌어당겨 하나가 되는 사이", hapPartner(me)));
        list.add(relation("든든한 조력자", "정인 · 나를 북돋우고 채워 주는 기운", stemWith(me, SipSeong.JEONGIN)));
        list.add(relation("함께 크는 라이벌", "겁재 · 같은 기운끼리 자극을 주고받는 사이", stemWith(me, SipSeong.GEOPJAE)));
        return list;
    }

    private TypesPageView.Relation relation(String label, String why, Cheongan c) {
        return TypesPageView.Relation.builder()
                .label(label).why(why)
                .key(c.name()).hanja(c.getHanja())
                .name(text(InterpretationCategory.TYPE_NAME, c))
                .build();
    }

    private TypesPageView.Friend friend(Cheongan me, Member f) {
        Cheongan c = dayMasterOf(f);
        String badge = null;
        if (c == me) badge = "같은 유형";
        else if (c == hapPartner(me)) badge = "운명의 짝";
        else if (SipSeong.of(me, c) == SipSeong.JEONGIN) badge = "나의 조력자";
        else if (SipSeong.of(me, c) == SipSeong.GEOPJAE) badge = "라이벌";
        return TypesPageView.Friend.builder()
                .name(f.getName())
                .key(c.name()).hanja(c.getHanja())
                .typeName(text(InterpretationCategory.TYPE_NAME, c))
                .sipSeongText(c == me ? "나와 같은 일간" : "나에게 " + SipSeong.of(me, c).getKorean())
                .badge(badge)
                .build();
    }

    // ===== 카드 =====

    private TypesPageView.TypeCard card(Cheongan c, boolean mine) {
        String strengths = text(InterpretationCategory.TYPE_STRENGTH, c);
        return TypesPageView.TypeCard.builder()
                .key(c.name())
                .hanja(c.getHanja())
                .korean(c.getKorean())
                .elementText((c.isYang() ? "양" : "음") + "의 " + c.getOhaeng().getKorean() + "(" + c.getOhaeng().getHanja() + ")")
                .color(TEXT_COLOR.get(c.getOhaeng()))
                .name(text(InterpretationCategory.TYPE_NAME, c))
                .summary(text(InterpretationCategory.TYPE_SUMMARY, c))
                .trait(text(InterpretationCategory.TYPE_TRAIT, c))
                .strengths(strengths.isBlank() ? List.of() : Arrays.stream(strengths.split(",")).map(String::trim).toList())
                .caution(text(InterpretationCategory.TYPE_CAUTION, c))
                .love(text(InterpretationCategory.TYPE_LOVE, c))
                .mine(mine)
                .build();
    }

    private String text(InterpretationCategory category, Cheongan c) {
        return interpretationService.text(category, c.name());
    }

    /** 저장된 사주의 일간 (혹시 비어 있으면 그 자리에서 계산만) */
    private Cheongan dayMasterOf(Member m) {
        Saju saju = m.getSaju();
        return (saju != null ? saju
                : sajuCalculator.calculate(m.getBirthDate(), m.getCalendarType(), m.getBirthTime())).dayMaster();
    }
}
