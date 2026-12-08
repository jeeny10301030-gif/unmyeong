package com.example.unmyeong.service;

import com.example.unmyeong.domain.CalendarType;
import com.example.unmyeong.domain.FriendGroup;
import com.example.unmyeong.domain.Gender;
import com.example.unmyeong.domain.GroupMember;
import com.example.unmyeong.domain.InterpretationCategory;
import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.saju.Cheongan;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.domain.saju.SipSeong;
import com.example.unmyeong.dto.TypesPageView;
import com.example.unmyeong.repository.GroupMemberRepository;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.service.saju.LunarCalendarConverter;
import com.example.unmyeong.service.saju.SajuCalculator;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/** 일간 성격 유형: 잘 맞는 유형 계산, 그룹 친구 목록, 문장 데이터 빠짐 확인 */
class DayMasterTypeServiceTest {

    private final MemberRepository memberRepository = mock(MemberRepository.class);
    private final GroupMemberRepository groupMemberRepository = mock(GroupMemberRepository.class);
    private final InterpretationService interpretationService = mock(InterpretationService.class);
    private final DayMasterTypeService service = new DayMasterTypeService(memberRepository, groupMemberRepository,
            interpretationService, new SajuCalculator(new LunarCalendarConverter()));

    @Test
    void 천간합_짝은_순번_차이_5() {
        assertThat(DayMasterTypeService.hapPartner(Cheongan.GAP)).isEqualTo(Cheongan.GI);      // 甲己
        assertThat(DayMasterTypeService.hapPartner(Cheongan.EUL)).isEqualTo(Cheongan.GYEONG);  // 乙庚
        assertThat(DayMasterTypeService.hapPartner(Cheongan.BYEONG)).isEqualTo(Cheongan.SIN);  // 丙辛
        assertThat(DayMasterTypeService.hapPartner(Cheongan.JEONG)).isEqualTo(Cheongan.IM);    // 丁壬
        assertThat(DayMasterTypeService.hapPartner(Cheongan.GYE)).isEqualTo(Cheongan.MU);      // 戊癸 (거꾸로도)
    }

    @Test
    void 조력자는_정인_라이벌은_겁재() {
        // 丙(양화): 정인 = 乙(음목), 겁재 = 丁(음화)
        assertThat(DayMasterTypeService.stemWith(Cheongan.BYEONG, SipSeong.JEONGIN)).isEqualTo(Cheongan.EUL);
        assertThat(DayMasterTypeService.stemWith(Cheongan.BYEONG, SipSeong.GEOPJAE)).isEqualTo(Cheongan.JEONG);
        // 甲(양목): 정인 = 癸(음수), 겁재 = 乙
        assertThat(DayMasterTypeService.stemWith(Cheongan.GAP, SipSeong.JEONGIN)).isEqualTo(Cheongan.GYE);
        assertThat(DayMasterTypeService.stemWith(Cheongan.GAP, SipSeong.GEOPJAE)).isEqualTo(Cheongan.EUL);
    }

    @Test
    void 화면_나의_유형과_잘_맞는_유형_그룹_친구() {
        when(interpretationService.text(any(), anyString())).thenAnswer(inv ->
                inv.getArgument(0) == InterpretationCategory.TYPE_STRENGTH ? "추진력, 리더십" : inv.getArgument(0) + ":" + inv.getArgument(1));

        Member me = member(1L, "나", "丙寅");        // 丙
        Member a = member(2L, "가람", "辛酉");       // 辛 = 丙의 천간합 짝
        Member b = member(3L, "나래", "丙午");       // 같은 유형
        Member c = member(4L, "다온", "庚申");       // 庚 = 丙에게 편재 (배지 없음)
        when(memberRepository.findById(1L)).thenReturn(Optional.of(me));
        FriendGroup g1 = group(10L), g2 = group(20L);
        when(groupMemberRepository.findByMemberIdOrderByJoinedAtAscIdAsc(1L))
                .thenReturn(List.of(GroupMember.of(g1, me), GroupMember.of(g2, me)));
        when(groupMemberRepository.findByGroupIdOrderByJoinedAtAscIdAsc(10L))
                .thenReturn(List.of(GroupMember.of(g1, me), GroupMember.of(g1, a), GroupMember.of(g1, b)));
        when(groupMemberRepository.findByGroupIdOrderByJoinedAtAscIdAsc(20L))
                .thenReturn(List.of(GroupMember.of(g2, a), GroupMember.of(g2, me), GroupMember.of(g2, c))); // a 는 두 그룹에 다 있음

        TypesPageView v = service.page(1L);

        assertThat(v.getMe().getHanja()).isEqualTo("丙");
        assertThat(v.getMe().getName()).isEqualTo("TYPE_NAME:BYEONG");
        assertThat(v.getMe().getElementText()).isEqualTo("양의 화(火)");
        assertThat(v.getMe().getStrengths()).containsExactly("추진력", "리더십");
        assertThat(v.getAll()).hasSize(10).filteredOn(TypesPageView.TypeCard::isMine).hasSize(1);
        assertThat(v.getRelations()).extracting(TypesPageView.Relation::getHanja).containsExactly("辛", "乙", "丁");

        // 나는 빼고, 두 그룹에 있는 가람은 한 번만, 먼저 만난 순서
        assertThat(v.getFriends()).extracting(TypesPageView.Friend::getName).containsExactly("가람", "나래", "다온");
        assertThat(v.getFriends()).extracting(TypesPageView.Friend::getBadge).containsExactly("운명의 짝", "같은 유형", null);
        assertThat(v.getFriends().get(2).getSipSeongText()).isEqualTo("나에게 편재");
        assertThat(v.isHasFriends()).isTrue();
        assertThat(v.isHasGroups()).isTrue();
    }

    @Test
    void 그룹이_없으면_친구_목록은_비어_있다() {
        when(interpretationService.text(any(), anyString())).thenReturn("");
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member(1L, "나", "丙寅")));
        when(groupMemberRepository.findByMemberIdOrderByJoinedAtAscIdAsc(1L)).thenReturn(List.of());

        TypesPageView v = service.page(1L);

        assertThat(v.isHasFriends()).isFalse();
        assertThat(v.isHasGroups()).isFalse();
        assertThat(v.getMe().getStrengths()).isEmpty();
    }

    @Test
    void data_sql_에_10유형_6항목_문장이_모두_있다() throws Exception {
        String sql = Files.readString(Path.of("src/main/resources/data.sql"), StandardCharsets.UTF_8);
        for (String category : List.of("TYPE_NAME", "TYPE_SUMMARY", "TYPE_TRAIT", "TYPE_STRENGTH", "TYPE_CAUTION", "TYPE_LOVE")) {
            for (Cheongan c : Cheongan.values()) {
                assertThat(sql).as(category + " " + c).containsPattern("\\('" + category + "',\\s*'" + c.name() + "',");
            }
        }
    }

    private static Member member(long id, String name, String dayPillar) {
        Member m = Member.create(name + "@test.local", "x", name, Gender.FEMALE, CalendarType.SOLAR, LocalDate.of(2004, 8, 15), null);
        m.applySaju(LocalDate.of(2004, 8, 15), new Saju(Pillar.fromHanja("甲申"), Pillar.fromHanja("壬申"), Pillar.fromHanja(dayPillar), null));
        ReflectionTestUtils.setField(m, "id", id);
        return m;
    }

    private static FriendGroup group(long id) {
        FriendGroup g = mock(FriendGroup.class);
        when(g.getId()).thenReturn(id);
        return g;
    }
}
