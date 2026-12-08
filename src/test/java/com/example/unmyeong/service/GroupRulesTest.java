package com.example.unmyeong.service;

import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.MemberPairScore;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.service.saju.GunghapScorer;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** 그룹 규칙 (규칙 5) */
class GroupRulesTest {

    @Test
    void 쌍_점수는_순서와_상관없이_작은ID_큰ID로_저장() {
        Member m3 = member(3L);
        Member m7 = member(7L);

        MemberPairScore p = MemberPairScore.of(m7, m3, 40, 20, 30, LocalDateTime.now()); // 큰 쪽을 먼저 넘겨도

        assertThat(p.getMemberLow().getId()).isEqualTo(3L);
        assertThat(p.getMemberHigh().getId()).isEqualTo(7L);
        assertThat(p.getTotalScore()).isEqualTo(90);
        assertThat(GroupService.key(7L, 3L)).isEqualTo(GroupService.key(3L, 7L)).isEqualTo("3-7");
    }

    @Test
    void 자기_자신과는_쌍을_만들지_않는다() {
        Member m = member(5L);
        assertThatThrownBy(() -> MemberPairScore.of(m, m, 1, 1, 1, LocalDateTime.now()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 초대_코드는_헷갈리는_글자_없이_XXXX_XXXX() {
        SecureRandom random = new SecureRandom();
        for (int i = 0; i < 200; i++) {
            String code = InviteCodes.generate(random);
            assertThat(code).matches("[A-HJ-NP-Z2-9]{4}-[A-HJ-NP-Z2-9]{4}");
        }
    }

    @Test
    void 입력한_초대_코드는_너그럽게_맞춘다() {
        assertThat(InviteCodes.normalize(" k7qm3xpa ")).isEqualTo("K7QM-3XPA");
        assertThat(InviteCodes.normalize("K7QM-3XPA")).isEqualTo("K7QM-3XPA");
        assertThat(InviteCodes.normalize("k7qm - 3xpa")).isEqualTo("K7QM-3XPA");
    }

    @Test
    void 조사는_받침에_따라_고른다() {
        assertThat(KoreanText.withJosa("길동", "이", "가")).isEqualTo("길동이");
        assertThat(KoreanText.withJosa("철수", "이", "가")).isEqualTo("철수가");
        assertThat(KoreanText.hasFinalConsonant("실행력")).isTrue();
        assertThat(KoreanText.hasFinalConsonant("마무리")).isFalse();
    }

    @Test
    void 이름이_들어간_오행_보완_문장() {
        // 甲子 丙寅 戊辰 (금 없음) × 庚申 乙酉 癸酉 (화·토 없음)
        Saju a = new Saju(Pillar.fromHanja("甲子"), Pillar.fromHanja("丙寅"), Pillar.fromHanja("戊辰"), null);
        Saju b = new Saju(Pillar.fromHanja("庚申"), Pillar.fromHanja("乙酉"), Pillar.fromHanja("癸酉"), null);

        String named = GunghapViewFactory.complementText(GunghapScorer.score(a, b), "길동", "철수");
        String me = GunghapViewFactory.complementText(GunghapScorer.score(a, b), "나", "상대");

        assertThat(named).isEqualTo("길동에게 없는 금(金) 기운을 철수가, 철수에게 없는 화(火)·토(土) 기운을 길동이 채워 주는 구조입니다.");
        assertThat(me).isEqualTo("내게 없는 금(金) 기운을 상대가, 상대에게 없는 화(火)·토(土) 기운을 내가 채워 주는 구조입니다.");
    }

    @Test
    void 가장_부족한_오행과_궁합표_칸_색() {
        Map<Ohaeng, Integer> total = new EnumMap<>(Ohaeng.class);
        total.put(Ohaeng.WOOD, 5); total.put(Ohaeng.FIRE, 2); total.put(Ohaeng.EARTH, 4);
        total.put(Ohaeng.METAL, 1); total.put(Ohaeng.WATER, 1);
        assertThat(GroupService.weakest(total)).isEqualTo(Ohaeng.METAL); // 금·수 1개로 같으면 앞의 금

        assertThat(GroupService.tierLabel(75)).isEqualTo("잘 맞음");
        assertThat(GroupService.tierLabel(74)).isEqualTo("보통");
        assertThat(GroupService.tierLabel(50)).isEqualTo("보통");
        assertThat(GroupService.tierLabel(49)).isEqualTo("노력 필요");
    }

    private static Member member(Long id) {
        Member m = mock(Member.class);
        when(m.getId()).thenReturn(id);
        return m;
    }
}
