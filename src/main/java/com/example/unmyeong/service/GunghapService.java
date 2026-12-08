package com.example.unmyeong.service;

import com.example.unmyeong.domain.CalendarType;
import com.example.unmyeong.domain.Gunghap;
import com.example.unmyeong.domain.InterpretationCategory;
import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.saju.Cheongan;
import com.example.unmyeong.domain.saju.DayMasterRelation;
import com.example.unmyeong.domain.saju.BranchRelation;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.dto.*;
import com.example.unmyeong.exception.InvalidBirthDateException;
import com.example.unmyeong.exception.NotFoundException;
import com.example.unmyeong.repository.GunghapRepository;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.service.saju.GunghapScore;
import com.example.unmyeong.service.saju.GunghapScorer;
import com.example.unmyeong.service.saju.InvalidLunarDateException;
import com.example.unmyeong.service.saju.LunarCalendarConverter;
import com.example.unmyeong.service.saju.SajuCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** 1:1 궁합 (상대 직접 입력) */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GunghapService {

    private static final int MIN_YEAR = 1900;

    private final GunghapRepository gunghapRepository;
    private final MemberRepository memberRepository;
    private final SajuCalculator sajuCalculator;
    private final LunarCalendarConverter lunarCalendarConverter;
    private final GunghapViewFactory gunghapViewFactory;
    private final Clock clock;

    /**
     * 궁합 계산 후 자동 저장. 저장된 궁합 id를 돌려준다.
     * @throws InvalidBirthDateException 없는 날짜, 1900년 이전, 오늘 이후
     */
    @Transactional
    public Long create(Long memberId, GunghapRequest request) {
        Member me = findMember(memberId);
        Saju mySaju = sajuOf(me);

        LocalDate partnerSolar = toSolar(request.getCalendarType(), request.getBirthDate());
        Saju partnerSaju = sajuCalculator.calculateFromSolar(partnerSolar, request.resolvedBirthTime());
        GunghapScore score = GunghapScorer.score(mySaju, partnerSaju);

        Gunghap gunghap = Gunghap.create(me, request.getRelation(),
                request.getName(), request.getGender(), request.getCalendarType(),
                request.getBirthDate(), partnerSolar, request.resolvedBirthTime(),
                mySaju, partnerSaju,
                score.dayMasterScore(), score.ohaengScore(), score.branchScore());
        return gunghapRepository.save(gunghap).getId();
    }

    /** 저장된 궁합 결과 화면 (내 것만) */
    public GunghapPageData getPage(Long memberId, Long gunghapId) {
        Gunghap g = findMine(memberId, gunghapId);
        Saju mine = g.getMySaju();
        Saju partner = g.getPartnerSaju();
        GunghapResultView result = gunghapViewFactory.build(g.getId(),
                g.getMember().getName() + " × " + g.getPartnerName() + " · " + g.getRelation().getLabel(),
                GunghapViewFactory.Side.me(), GunghapViewFactory.Side.partner(g.getPartnerName()),
                mine, partner,
                new int[]{g.getDayMasterScore(), g.getOhaengScore(), g.getBranchScore()},
                g.isSavedToRecords(), true);

        GunghapRequest form = new GunghapRequest();
        form.setName(g.getPartnerName());
        form.setGender(g.getPartnerGender());
        form.setCalendarType(g.getPartnerCalendarType());
        form.setBirthDate(g.getPartnerBirthText());
        form.setBirthTime(g.getPartnerBirthTime());
        form.setBirthTimeUnknown(g.getPartnerBirthTime() == null);
        form.setRelation(g.getRelation());

        return new GunghapPageData(result, form, new MySajuCardView(g.getMember().getName(), miniPillars(mine)));
    }

    /** 입력 전 화면의 "나" 카드 (지금 내 사주) */
    public MySajuCardView myCard(Long memberId) {
        Member me = findMember(memberId);
        return new MySajuCardView(me.getName(), miniPillars(sajuOf(me)));
    }

    /** "기록에 저장" (여러 번 눌러도 같다) */
    @Transactional
    public void saveToRecords(Long memberId, Long gunghapId) {
        findMine(memberId, gunghapId).saveToRecords(); // 변경 감지로 UPDATE
    }

    /** 메인 "최근 궁합" */
    public Optional<RecentGunghapView> recent(Long memberId) {
        return gunghapRepository.findFirstByMemberIdOrderByCreatedAtDescIdDesc(memberId)
                .map(g -> new RecentGunghapView(g.getId(), g.getPartnerName(), g.getTotalScore(),
                        "일간 " + GunghapViewFactory.shortStem(g.getMyDay().stem()) + " × " + GunghapViewFactory.shortStem(g.getPartnerDay().stem())));
    }

    // ===== 날짜 =====

    /** "YYYY-MM-DD"(형식은 DTO에서 검사) → 양력 날짜. 음력이면 변환 */
    LocalDate toSolar(CalendarType calendarType, String text) {
        String[] parts = text.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int day = Integer.parseInt(parts[2]);
        if (year < MIN_YEAR) {
            throw new InvalidBirthDateException(MIN_YEAR + "년 이후 날짜만 입력할 수 있어요.");
        }

        LocalDate solar;
        if (calendarType == CalendarType.LUNAR) {
            try {
                solar = lunarCalendarConverter.toSolar(year, month, day);
            } catch (InvalidLunarDateException e) {
                throw new InvalidBirthDateException(e.getMessage());
            }
        } else {
            try {
                solar = LocalDate.of(year, month, day);
            } catch (DateTimeException e) {
                throw new InvalidBirthDateException("없는 날짜예요. 날짜를 다시 확인해 주세요.");
            }
        }
        if (!solar.isBefore(LocalDate.now(clock))) {
            throw new InvalidBirthDateException("생년월일은 오늘 이전 날짜여야 합니다.");
        }
        return solar;
    }

    // ===== 화면 조각 =====

    static List<MiniPillarView> miniPillars(Saju saju) {
        List<MiniPillarView> list = new ArrayList<>();
        list.add(saju.hasHour()
                ? mini(saju.hour(), false)
                : new MiniPillarView(true, false, null, null));
        list.add(mini(saju.day(), true));
        list.add(mini(saju.month(), false));
        list.add(mini(saju.year(), false));
        return list;
    }

    private static MiniPillarView mini(Pillar p, boolean me) {
        return new MiniPillarView(false, me, p.stem().getHanja(), p.branch().getHanja());
    }

    // ===== 조회 =====

    private Member findMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalStateException("로그인한 회원을 찾을 수 없습니다: " + memberId));
    }

    private Gunghap findMine(Long memberId, Long gunghapId) {
        return gunghapRepository.findByIdAndMemberId(gunghapId, memberId)
                .orElseThrow(() -> new NotFoundException("궁합 결과가 없습니다: " + gunghapId));
    }

    private Saju sajuOf(Member member) {
        Saju saju = member.getSaju();
        return saju != null ? saju
                : sajuCalculator.calculate(member.getBirthDate(), member.getCalendarType(), member.getBirthTime());
    }
}
