package com.example.unmyeong.service;

import com.example.unmyeong.domain.CalendarType;
import com.example.unmyeong.domain.Gender;
import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.Role;
import com.example.unmyeong.domain.Sijin;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.dto.AdminMemberListView;
import com.example.unmyeong.repository.GroupMemberRepository;
import com.example.unmyeong.repository.GunghapRepository;
import com.example.unmyeong.repository.MemberCount;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.repository.TarotDrawRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** 관리자 회원 목록: 검색·페이지·회원별 개수 (DB 없이) */
class AdminMemberServiceTest {

    private final MemberRepository memberRepository = mock(MemberRepository.class);
    private final TarotDrawRepository tarotDrawRepository = mock(TarotDrawRepository.class);
    private final GunghapRepository gunghapRepository = mock(GunghapRepository.class);
    private final GroupMemberRepository groupMemberRepository = mock(GroupMemberRepository.class);
    private final AdminMemberService service =
            new AdminMemberService(memberRepository, tarotDrawRepository, gunghapRepository, groupMemberRepository);

    private Member member(long id, String name, boolean admin, Sijin time, boolean saju) {
        Member m = admin
                ? Member.createAdmin(name + "@test.local", "x")
                : Member.create(name + "@test.local", "x", name, Gender.FEMALE, CalendarType.SOLAR, LocalDate.of(2004, 8, 15), time);
        ReflectionTestUtils.setField(m, "id", id);
        ReflectionTestUtils.setField(m, "createdAt", LocalDateTime.of(2026, 11, 26, 15, 0));
        if (saju) {
            m.applySaju(LocalDate.of(2004, 8, 15), new Saju(Pillar.fromHanja("甲申"), Pillar.fromHanja("壬申"),
                    Pillar.fromHanja("丙寅"), time == null ? null : Pillar.fromHanja("甲午")));
        }
        return m;
    }

    private static MemberCount count(long memberId, long cnt) {
        return new MemberCount() {
            public Long getMemberId() { return memberId; }
            public long getCnt() { return cnt; }
        };
    }

    @Test
    void 회원별_개수를_한_번에_모아_행으로_만든다() {
        Member a = member(2L, "지민", false, Sijin.O, true);
        Member b = member(1L, "관리자", true, null, false);
        when(memberRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(a, b), PageRequest.of(0, 10), 2));
        when(tarotDrawRepository.countByMemberIds(anyCollection())).thenReturn(List.of(count(2L, 5)));
        when(gunghapRepository.countByMemberIds(anyCollection())).thenReturn(List.of(count(2L, 3), count(1L, 1)));
        when(groupMemberRepository.countByMemberIds(anyCollection())).thenReturn(List.of());
        when(memberRepository.count()).thenReturn(2L);
        when(memberRepository.countByRole(Role.ADMIN)).thenReturn(1L);

        AdminMemberListView view = service.list(null, 1);

        AdminMemberListView.Row r = view.getRows().get(0);
        assertThat(r.getName()).isEqualTo("지민");
        assertThat(r.getEmail()).isEqualTo("지민@test.local");
        assertThat(r.getAdmin()).isFalse();
        assertThat(r.getJoinedText()).isEqualTo("2026.11.26");
        assertThat(r.getDayPillarText()).isEqualTo("丙寅(병인)");
        assertThat(r.getLetterText()).isEqualTo("8글자");
        assertThat(r.getTarotCount()).isEqualTo(5);
        assertThat(r.getGunghapCount()).isEqualTo(3);
        assertThat(r.getGroupCount()).isZero();

        AdminMemberListView.Row admin = view.getRows().get(1);
        assertThat(admin.getAdmin()).isTrue();
        assertThat(admin.getDayPillarText()).isEqualTo("계산 전");
        assertThat(admin.getLetterText()).isEqualTo("6글자");
        assertThat(admin.getTarotCount()).isZero();

        assertThat(view.getSummary()).isEqualTo("전체 2명 · 10명씩 · 1–2 표시");
        assertThat(view.getTotalMembers()).isEqualTo(2);
        assertThat(view.getAdminCount()).isEqualTo(1);
        // 회원마다 따로 세지 않고 쿼리 한 번씩 (N+1 방지)
        verify(tarotDrawRepository, times(1)).countByMemberIds(anyCollection());
    }

    @Test
    void 검색어는_앞뒤_공백을_지우고_이름과_이메일_모두에서_찾는다() {
        when(memberRepository.findByNameContainingOrEmailContaining(eq("지민"), eq("지민"), any()))
                .thenReturn(Page.empty(PageRequest.of(0, 10)));

        AdminMemberListView view = service.list("  지민 ", 1);

        assertThat(view.getQ()).isEqualTo("지민");
        assertThat(view.getEmpty()).isTrue();
        assertThat(view.getSummary()).isEqualTo("‘지민’ 검색 결과가 없어요");
        verify(memberRepository, never()).findAll(any(Pageable.class));
        verifyNoInteractions(tarotDrawRepository); // 결과가 없으면 개수 쿼리도 안 한다
    }

    @Test
    void 범위를_넘는_페이지는_마지막_페이지로_맞춘다() {
        Member a = member(3L, "가", false, Sijin.O, true);
        when(memberRepository.findAll(any(Pageable.class))).thenAnswer(inv -> {
            Pageable p = inv.getArgument(0);
            return p.getPageNumber() == 1
                    ? new PageImpl<>(List.of(a), p, 11)
                    : new PageImpl<>(List.of(), p, 11);
        });

        AdminMemberListView view = service.list(null, 99);

        ArgumentCaptor<Pageable> pages = ArgumentCaptor.forClass(Pageable.class);
        verify(memberRepository, times(2)).findAll(pages.capture());
        assertThat(pages.getAllValues().get(1).getPageNumber()).isEqualTo(1); // 2페이지(0부터 1)
        assertThat(view.getSummary()).isEqualTo("전체 11명 · 10명씩 · 11–11 표시");
        assertThat(view.getPrevUrl()).isEqualTo("/admin/members?page=1");
        assertThat(view.getNextUrl()).isNull();
        // 최근 가입 순
        assertThat(pages.getValue().getSort().getOrderFor("createdAt").isDescending()).isTrue();
    }
}
