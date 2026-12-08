package com.example.unmyeong.service;

import com.example.unmyeong.domain.CalendarType;
import com.example.unmyeong.domain.Gender;
import com.example.unmyeong.domain.HitResult;
import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.Sijin;
import com.example.unmyeong.dto.MyPageView;
import com.example.unmyeong.dto.PasswordChangeRequest;
import com.example.unmyeong.dto.ProfileUpdateRequest;
import com.example.unmyeong.exception.WrongPasswordException;
import com.example.unmyeong.repository.FortuneReadingRepository;
import com.example.unmyeong.repository.GroupMemberRepository;
import com.example.unmyeong.repository.GunghapRepository;
import com.example.unmyeong.repository.MemberPairScoreRepository;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.repository.TarotDrawRepository;
import com.example.unmyeong.service.saju.InvalidLunarDateException;
import com.example.unmyeong.service.saju.LunarCalendarConverter;
import com.example.unmyeong.service.saju.SajuCalculator;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/** 마이 페이지: 내 정보 수정(사주 재계산 확인·연결 데이터 정리), 비밀번호 변경, 활동 요약 (DB 없이) */
class MyPageServiceTest {

    private final MemberRepository memberRepository = mock(MemberRepository.class);
    private final TarotDrawRepository tarotDrawRepository = mock(TarotDrawRepository.class);
    private final GunghapRepository gunghapRepository = mock(GunghapRepository.class);
    private final GroupMemberRepository groupMemberRepository = mock(GroupMemberRepository.class);
    private final MemberPairScoreRepository pairScoreRepository = mock(MemberPairScoreRepository.class);
    private final FortuneReadingRepository fortuneReadingRepository = mock(FortuneReadingRepository.class);
    private final SajuCalculator calculator = new SajuCalculator(new LunarCalendarConverter());
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4); // 테스트라 빠르게
    private final MyPageService service = new MyPageService(memberRepository, tarotDrawRepository, gunghapRepository,
            groupMemberRepository, pairScoreRepository, fortuneReadingRepository, calculator, encoder);

    private Member member;

    @BeforeEach
    void setUp() {
        member = Member.create("me@test.local", encoder.encode("old-pass-1"), "지민", Gender.FEMALE,
                CalendarType.SOLAR, LocalDate.of(2004, 8, 15), Sijin.O);
        member.applySaju(LocalDate.of(2004, 8, 15), calculator.calculate(LocalDate.of(2004, 8, 15), CalendarType.SOLAR, Sijin.O));
        ReflectionTestUtils.setField(member, "id", 1L);
        ReflectionTestUtils.setField(member, "createdAt", LocalDateTime.of(2026, 11, 26, 10, 0));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(pairScoreRepository.deleteAllInvolving(anyLong())).thenReturn(3);
        when(fortuneReadingRepository.deleteAllOfMember(anyLong())).thenReturn(6);
    }

    private ProfileUpdateRequest form(String name, Gender gender, LocalDate birth, Sijin time, boolean confirm) {
        ProfileUpdateRequest r = new ProfileUpdateRequest();
        r.setName(name);
        r.setGender(gender);
        r.setCalendarType(CalendarType.SOLAR);
        r.setBirthDate(birth);
        r.setBirthTime(time);
        r.setBirthTimeUnknown(time == null);
        r.setConfirmSajuChange(confirm);
        return r;
    }

    @Test
    void 이름만_바꾸면_확인_없이_저장하고_연결_데이터는_그대로() {
        MyPageService.ProfileResult r = service.updateProfile(1L,
                form("  새이름 ", Gender.FEMALE, LocalDate.of(2004, 8, 15), Sijin.O, false));

        assertThat(r.saved()).isTrue();
        assertThat(r.sajuChanged()).isFalse();
        assertThat(member.getName()).isEqualTo("새이름");
        verify(pairScoreRepository, never()).deleteAllInvolving(anyLong());
        verify(fortuneReadingRepository, never()).deleteAllOfMember(anyLong());
    }

    @Test
    void 사주가_바뀌는데_확인_전이면_저장하지_않고_바뀌기_전후를_돌려준다() {
        MyPageService.ProfileResult r = service.updateProfile(1L,
                form("지민", Gender.FEMALE, LocalDate.of(2004, 8, 16), Sijin.O, false));

        assertThat(r.needsConfirm()).isTrue();
        assertThat(r.saved()).isFalse();
        assertThat(member.getBirthDate()).isEqualTo(LocalDate.of(2004, 8, 15)); // 아직 그대로
        // 일주가 하루 밀린다: 丙寅 → 丁卯, 시주도 일간에 따라 바뀐다. 년·월주는 그대로
        assertThat(r.before().get(1).getHanja()).isEqualTo("丙寅");
        assertThat(r.after().get(1).getHanja()).isEqualTo("丁卯");
        assertThat(r.after().get(1).isChanged()).isTrue();
        assertThat(r.after().get(3).isChanged()).isFalse(); // 년주
        verifyNoInteractions(pairScoreRepository, fortuneReadingRepository);
    }

    @Test
    void 확인하면_새_사주로_저장하고_쌍_점수와_신년운세를_지운다() {
        MyPageService.ProfileResult r = service.updateProfile(1L,
                form("지민", Gender.FEMALE, LocalDate.of(2004, 8, 16), null, true));

        assertThat(r.saved()).isTrue();
        assertThat(r.sajuChanged()).isTrue();
        assertThat(member.getBirthTime()).isNull();
        assertThat(member.getSaju().hour()).isNull(); // 시간 모름 → 6글자
        assertThat(member.getDayPillar().hanja()).isEqualTo("丁卯");
        assertThat(r.deletedPairScores()).isEqualTo(3);
        assertThat(r.deletedFortunes()).isEqualTo(6);
        verify(pairScoreRepository).deleteAllInvolving(1L);
        verify(fortuneReadingRepository).deleteAllOfMember(1L);
    }

    @Test
    void 성별만_바꾸면_신년운세만_지운다() {
        MyPageService.ProfileResult r = service.updateProfile(1L,
                form("지민", Gender.MALE, LocalDate.of(2004, 8, 15), Sijin.O, false));

        assertThat(r.saved()).isTrue();
        assertThat(r.sajuChanged()).isFalse();
        verify(pairScoreRepository, never()).deleteAllInvolving(anyLong());
        verify(fortuneReadingRepository).deleteAllOfMember(1L);
    }

    @Test
    void 음력에_없는_날짜면_아무것도_바꾸지_않는다() {
        ProfileUpdateRequest f = form("지민", Gender.FEMALE, LocalDate.of(2023, 4, 30), Sijin.O, true);
        f.setCalendarType(CalendarType.LUNAR); // 2023년 음력 4월은 29일까지

        assertThatThrownBy(() -> service.updateProfile(1L, f)).isInstanceOf(InvalidLunarDateException.class);
        assertThat(member.getBirthDate()).isEqualTo(LocalDate.of(2004, 8, 15));
        verifyNoInteractions(pairScoreRepository, fortuneReadingRepository);
    }

    @Test
    void 비밀번호는_지금_비밀번호가_맞아야_바뀐다() {
        PasswordChangeRequest wrong = pw("틀린비번", "new-pass-2", "new-pass-2");
        assertThatThrownBy(() -> service.changePassword(1L, wrong))
                .isInstanceOf(WrongPasswordException.class)
                .hasMessage("지금 비밀번호가 맞지 않아요.");

        PasswordChangeRequest same = pw("old-pass-1", "old-pass-1", "old-pass-1");
        assertThatThrownBy(() -> service.changePassword(1L, same))
                .isInstanceOf(WrongPasswordException.class)
                .extracting("field").isEqualTo("newPassword");

        String email = service.changePassword(1L, pw("old-pass-1", "new-pass-2", "new-pass-2"));
        assertThat(email).isEqualTo("me@test.local");
        assertThat(encoder.matches("new-pass-2", member.getPassword())).isTrue(); // 암호화되어 저장
        assertThat(member.getPassword()).doesNotContain("new-pass-2");
    }

    @Test
    void 새_비밀번호_확인이_다르면_입력_검사에서_걸린다() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        assertThat(validator.validate(pw("old-pass-1", "new-pass-2", "new-pass-3")))
                .extracting(v -> v.getMessage()).contains("새 비밀번호와 확인이 서로 달라요.");
        assertThat(validator.validate(pw("old-pass-1", "short", "short")))
                .extracting(v -> v.getMessage()).contains("비밀번호는 8자 이상 64자 이하로 입력해 주세요.");
    }

    @Test
    void 활동_요약의_적중률은_맞았다_나누기_체크한_수() {
        when(tarotDrawRepository.countByMemberId(1L)).thenReturn(7L);
        when(tarotDrawRepository.countByMemberIdAndHitResultIsNotNull(1L)).thenReturn(5L);
        when(tarotDrawRepository.countByMemberIdAndHitResult(1L, HitResult.HIT)).thenReturn(2L);
        when(gunghapRepository.countByMemberId(1L)).thenReturn(4L);
        when(groupMemberRepository.countByMemberId(1L)).thenReturn(1L);

        MyPageView v = service.view(1L);

        assertThat(v.getTarotCount()).isEqualTo(7);
        assertThat(v.getHitRateText()).isEqualTo("40% (맞았다 2 / 체크 5)");
        assertThat(v.getGunghapCount()).isEqualTo(4);
        assertThat(v.getGroupCount()).isEqualTo(1);
        assertThat(v.getJoinedText()).isEqualTo("2026.11.26 가입");
        assertThat(v.getLetterBadge()).isEqualTo("오시 출생 · 8글자");
        assertThat(v.getPillars()).extracting(MyPageView.PillarCell::getHanja).containsExactly("甲午", "丙寅", "壬申", "甲申");
    }

    @Test
    void 체크한_카드가_없으면_적중률_대신_안내() {
        assertThat(service.view(1L).getHitRateText()).isEqualTo("아직 체크한 카드가 없어요");
    }

    private static PasswordChangeRequest pw(String now, String next, String again) {
        PasswordChangeRequest r = new PasswordChangeRequest();
        r.setCurrentPassword(now);
        r.setNewPassword(next);
        r.setNewPasswordConfirm(again);
        return r;
    }
}
