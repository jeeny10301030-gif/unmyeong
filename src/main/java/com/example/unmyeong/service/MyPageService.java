package com.example.unmyeong.service;

import com.example.unmyeong.domain.HitResult;
import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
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
import com.example.unmyeong.service.saju.SajuCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 마이 페이지
 *  - 내 정보 수정 (이름·성별·양음력·생년월일·태어난 시). 이메일은 바꾸지 않는다
 *  - 태어난 때가 바뀌어 사주가 달라지면: 바뀌기 전·후를 먼저 보여 주고, 확인해야 저장한다
 *      · 1:1 궁합 기록   → 그대로 (계산 당시 사주를 따로 저장해 두었다)
 *      · 그룹 쌍 점수    → 이 회원이 들어간 것 삭제 (그룹 화면을 열 때 새 사주로 다시 계산)
 *      · AI 신년운세     → 삭제 (사주 또는 성별이 바뀌면. 다시 들어오면 새로 만든다)
 *      · 타로 기록       → 그대로 (사주와 상관없음)
 *  - 비밀번호 변경 (지금 비밀번호 확인)
 *  - 활동 요약 (타로·적중률·궁합·그룹)
 * 회원 탈퇴와 이메일 변경은 지원하지 않는다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MyPageService {

    private static final DateTimeFormatter JOINED = DateTimeFormatter.ofPattern("yyyy.MM.dd");

    private final MemberRepository memberRepository;
    private final TarotDrawRepository tarotDrawRepository;
    private final GunghapRepository gunghapRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final MemberPairScoreRepository pairScoreRepository;
    private final FortuneReadingRepository fortuneReadingRepository;
    private final SajuCalculator sajuCalculator;
    private final PasswordEncoder passwordEncoder;

    // ===== 보기 =====

    public MyPageView view(Long memberId) {
        Member m = find(memberId);
        long checked = tarotDrawRepository.countByMemberIdAndHitResultIsNotNull(memberId);
        long hit = tarotDrawRepository.countByMemberIdAndHitResult(memberId, HitResult.HIT);

        return MyPageView.builder()
                .email(m.getEmail())
                .name(m.getName())
                .joinedText(m.getCreatedAt() == null ? "" : m.getCreatedAt().format(JOINED) + " 가입")
                .letterBadge(m.getBirthTime() == null
                        ? "태어난 시 모름 · 6글자"
                        : m.getBirthTime().getLabel().substring(0, 2) + " 출생 · 8글자")
                .pillars(cells(sajuOf(m), null))
                .tarotCount(tarotDrawRepository.countByMemberId(memberId))
                // 적중률 = 맞았다 ÷ 체크한 카드 수 (규칙 3, 기록 화면과 같은 계산)
                .hitRateText(checked == 0 ? "아직 체크한 카드가 없어요"
                        : Math.round(hit * 100.0 / checked) + "% (맞았다 " + hit + " / 체크 " + checked + ")")
                .gunghapCount(gunghapRepository.countByMemberId(memberId))
                .groupCount(groupMemberRepository.countByMemberId(memberId))
                .build();
    }

    /** 지금 회원 정보로 채운 "내 정보" 폼 */
    public ProfileUpdateRequest formOf(Long memberId) {
        return ProfileUpdateRequest.of(find(memberId));
    }

    // ===== 내 정보 수정 =====

    /**
     * @param needsConfirm 사주가 바뀌는데 아직 확인하지 않았다 → 저장하지 않았다. before/after 로 확인 화면을 그린다
     * @param saved        저장했다
     */
    public record ProfileResult(boolean needsConfirm, boolean saved,
                                List<MyPageView.PillarCell> before, List<MyPageView.PillarCell> after,
                                boolean sajuChanged, int deletedPairScores, int deletedFortunes, String email) {
    }

    /**
     * @throws InvalidLunarDateException 음력에 없는 날짜
     */
    @Transactional
    public ProfileResult updateProfile(Long memberId, ProfileUpdateRequest req) {
        Member m = find(memberId);

        // 새 사주 계산 (음력에 없는 날짜면 여기서 예외 → 아무것도 바꾸지 않는다)
        LocalDate newSolar = sajuCalculator.toSolar(req.getBirthDate(), req.getCalendarType());
        Saju newSaju = sajuCalculator.calculate(req.getBirthDate(), req.getCalendarType(), req.resolvedBirthTime());
        Saju oldSaju = m.getSaju();

        boolean sajuChanged = !Objects.equals(oldSaju, newSaju);
        boolean genderChanged = m.getGender() != req.getGender();

        if (sajuChanged && !req.isConfirmed()) {
            return new ProfileResult(true, false, cells(sajuOf(m), null), cells(newSaju, sajuOf(m)),
                    true, 0, 0, m.getEmail());
        }

        m.updateProfile(req.trimmedName(), req.getGender(), req.getCalendarType(), req.getBirthDate(), req.resolvedBirthTime());
        m.applySaju(newSolar, newSaju);

        // 아래 삭제 쿼리는 실행 전에 위 변경을 먼저 DB에 반영한다 (@Modifying flushAutomatically)
        int pairs = sajuChanged ? pairScoreRepository.deleteAllInvolving(memberId) : 0;
        int fortunes = (sajuChanged || genderChanged) ? fortuneReadingRepository.deleteAllOfMember(memberId) : 0;

        return new ProfileResult(false, true, null, null, sajuChanged, pairs, fortunes, m.getEmail());
    }

    // ===== 비밀번호 변경 =====

    /**
     * @return 로그인 정보를 새로 고칠 때 쓸 이메일
     * @throws WrongPasswordException 지금 비밀번호가 틀림 / 새 비밀번호가 지금과 같음
     */
    @Transactional
    public String changePassword(Long memberId, PasswordChangeRequest req) {
        Member m = find(memberId);
        if (!passwordEncoder.matches(req.getCurrentPassword(), m.getPassword())) {
            throw new WrongPasswordException("currentPassword", "지금 비밀번호가 맞지 않아요.");
        }
        if (passwordEncoder.matches(req.getNewPassword(), m.getPassword())) {
            throw new WrongPasswordException("newPassword", "지금과 다른 비밀번호를 입력해 주세요.");
        }
        m.changePassword(passwordEncoder.encode(req.getNewPassword()));
        return m.getEmail();
    }

    // ===== 도우미 =====

    private Member find(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalStateException("로그인한 회원을 찾을 수 없습니다: " + memberId));
    }

    /** 저장된 사주 (혹시 비어 있으면 그 자리에서 계산만) */
    private Saju sajuOf(Member m) {
        Saju saju = m.getSaju();
        return saju != null ? saju : sajuCalculator.calculate(m.getBirthDate(), m.getCalendarType(), m.getBirthTime());
    }

    /**
     * 화면 왼쪽부터 시주 · 일주(나) · 월주 · 년주 (메인 화면과 같은 순서)
     * @param compare 이것과 다른 기둥은 changed 표시 (확인 화면의 "바뀐 뒤" 쪽). null 이면 표시 안 함
     */
    static List<MyPageView.PillarCell> cells(Saju saju, Saju compare) {
        List<MyPageView.PillarCell> list = new ArrayList<>();
        list.add(cell("시주", saju.hour(), false, compare == null ? null : compare.hour(), compare != null));
        list.add(cell("일주(나)", saju.day(), true, compare == null ? null : compare.day(), compare != null));
        list.add(cell("월주", saju.month(), false, compare == null ? null : compare.month(), compare != null));
        list.add(cell("년주", saju.year(), false, compare == null ? null : compare.year(), compare != null));
        return list;
    }

    private static MyPageView.PillarCell cell(String label, Pillar p, boolean me, Pillar before, boolean comparing) {
        return MyPageView.PillarCell.builder()
                .label(label)
                .hanja(p == null ? "" : p.hanja())
                .korean(p == null ? "모름" : p.korean())
                .me(me)
                .empty(p == null)
                .changed(comparing && !Objects.equals(p, before))
                .build();
    }
}
