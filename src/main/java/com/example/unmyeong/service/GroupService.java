package com.example.unmyeong.service;

import com.example.unmyeong.domain.*;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.dto.GroupPageView;
import com.example.unmyeong.dto.GunghapResultView;
import com.example.unmyeong.exception.GroupActionException;
import com.example.unmyeong.exception.NotFoundException;
import com.example.unmyeong.repository.*;
import com.example.unmyeong.service.saju.GunghapScore;
import com.example.unmyeong.service.saju.GunghapScorer;
import com.example.unmyeong.service.saju.SajuCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import java.util.random.RandomGenerator;

/**
 * 그룹 궁합 (CLAUDE.md 규칙 5)
 *  - 초대 코드로 참여. 그룹 정보·궁합표는 멤버만 볼 수 있다 (아니면 404)
 *  - 멤버의 "저장된 사주"로 쌍 점수를 자동 계산·저장. (작은 회원 ID, 큰 회원 ID) 한 쌍만
 *  - 내 기록에는 "기록에 저장"을 눌러야 남는다 (GroupRecord)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupService {

    /** 궁합표 칸 색 구간 */
    static final int GOOD_FROM = 75;
    static final int NORMAL_FROM = 50;

    private static final String[] AVATAR_STYLES = {
            "background: #4A6E57; color: #FFFFFF",
            "background: #2F3D34; color: #E6D8C3",
            "background: #C2A68C; color: #2F3D34",
            "background: #FBFAF6; color: #2F3D34"};
    private static final Map<Ohaeng, String> OHAENG_BAR = Map.of(
            Ohaeng.WOOD, "#5D866C", Ohaeng.FIRE, "#A5533A", Ohaeng.EARTH, "#C2A68C",
            Ohaeng.METAL, "#DCCBB2", Ohaeng.WATER, "#4F6E8C");

    private final FriendGroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final MemberPairScoreRepository pairScoreRepository;
    private final GroupRecordRepository groupRecordRepository;
    private final MemberRepository memberRepository;
    private final SajuCalculator sajuCalculator;
    private final InterpretationService interpretationService;
    private final GunghapViewFactory gunghapViewFactory;
    private final RandomGenerator random;
    private final Clock clock;

    // ===== 만들기 · 참여 =====

    /** 새 그룹 (만든 사람이 그룹장이자 첫 멤버) */
    @Transactional
    public Long create(Long memberId, String name) {
        Member me = memberRepository.getReferenceById(memberId);
        String code;
        int tries = 0;
        do {
            code = InviteCodes.generate(random);
            if (++tries > 20) throw new IllegalStateException("초대 코드를 만들지 못했습니다");
        } while (groupRepository.existsByInviteCode(code));

        FriendGroup group = groupRepository.save(FriendGroup.create(name, code, me));
        groupMemberRepository.save(GroupMember.of(group, me));
        return group.getId();
    }

    /**
     * 초대 코드로 참여하고, 기존 멤버 각각과의 쌍 점수를 계산해 저장한다.
     * 이미 멤버면 아무것도 하지 않고 그 그룹 id를 돌려준다.
     * @throws GroupActionException 없는 코드, 인원 초과
     */
    @Transactional
    public JoinResult join(Long memberId, String rawCode) {
        FriendGroup group = groupRepository.findByInviteCode(InviteCodes.normalize(rawCode))
                .orElseThrow(() -> new GroupActionException("초대 코드를 찾을 수 없어요. 코드를 다시 확인해 주세요."));
        if (groupMemberRepository.existsByGroupIdAndMemberId(group.getId(), memberId)) {
            return new JoinResult(group.getId(), false);
        }
        if (groupMemberRepository.countByGroupId(group.getId()) >= FriendGroup.MAX_MEMBERS) {
            throw new GroupActionException("이 그룹은 이미 " + FriendGroup.MAX_MEMBERS + "명이 모두 찼어요.");
        }
        groupMemberRepository.save(GroupMember.of(group, memberRepository.getReferenceById(memberId)));
        ensurePairScores(members(group.getId()));
        return new JoinResult(group.getId(), true);
    }

    /** @param joined 새로 참여했으면 true, 원래 멤버였으면 false */
    public record JoinResult(Long groupId, boolean joined) {
    }

    // ===== 화면 =====

    /** 내 첫 그룹 (없으면 빈 값) → /group 에서 그 그룹으로 이동 */
    public Optional<Long> firstGroupId(Long memberId) {
        return groupMemberRepository.findByMemberIdOrderByJoinedAtAscIdAsc(memberId).stream()
                .findFirst().map(gm -> gm.getGroup().getId());
    }

    /** 그룹이 하나도 없을 때 화면용: 왼쪽 목록만 */
    public List<GroupPageView.GroupLink> myGroups(Long memberId, Long selectedId) {
        List<GroupPageView.GroupLink> links = new ArrayList<>();
        for (GroupMember gm : groupMemberRepository.findByMemberIdOrderByJoinedAtAscIdAsc(memberId)) {
            FriendGroup g = gm.getGroup();
            links.add(new GroupPageView.GroupLink(g.getId(), g.getName(),
                    (int) groupMemberRepository.countByGroupId(g.getId()), g.getId().equals(selectedId)));
        }
        return links;
    }

    /**
     * 그룹 화면. 빠진 쌍 점수가 있으면 여기서 채운다
     * (거의 동시에 두 명이 참여하면 서로를 못 보고 지나갈 수 있어서) → 쓰기 트랜잭션
     */
    @Transactional
    public GroupPageView getPage(Long memberId, Long groupId) {
        FriendGroup group = findMyGroup(memberId, groupId);
        List<Member> members = members(groupId);
        Map<String, MemberPairScore> pairs = ensurePairScores(members);

        // 궁합표: 위쪽 칸만 점수, 최고·최저 한 쌍에 표시
        List<MemberPairScore> all = new ArrayList<>(pairs.values());
        MemberPairScore best = all.stream().max(Comparator.comparingInt(MemberPairScore::getTotalScore)).orElse(null);
        MemberPairScore worst = all.stream().min(Comparator.comparingInt(MemberPairScore::getTotalScore)).orElse(null);
        boolean showBadges = all.size() >= 2 && best != null && best.getTotalScore() != worst.getTotalScore();

        List<GroupPageView.MatrixRow> rows = new ArrayList<>();
        for (int i = 0; i < members.size(); i++) {
            boolean lastRow = i == members.size() - 1;
            List<GroupPageView.Cell> cells = new ArrayList<>();
            for (int j = 0; j < members.size(); j++) {
                if (i == j) {
                    cells.add(GroupPageView.Cell.builder().self(true).lower(false).score(false).lastRow(lastRow).build());
                } else if (j < i) {
                    cells.add(GroupPageView.Cell.builder().self(false).lower(true).score(false).lastRow(lastRow).build());
                } else {
                    MemberPairScore p = pairs.get(key(members.get(i).getId(), members.get(j).getId()));
                    int v = p.getTotalScore();
                    cells.add(GroupPageView.Cell.builder()
                            .self(false).lower(false).score(true)
                            .value(v)
                            .chipStyle(chipStyle(v))
                            .tierLabel(tierLabel(v))
                            .best(showBadges && p == best)
                            .worst(showBadges && p == worst)
                            .url("/group/" + groupId + "/pair/" + members.get(i).getId() + "/" + members.get(j).getId())
                            .lastRow(lastRow)
                            .build());
                }
            }
            rows.add(new GroupPageView.MatrixRow(members.get(i).getName(), lastRow, cells));
        }

        // 그룹 오행: 멤버 원국 글자를 모두 더한다
        Map<Ohaeng, Integer> total = new EnumMap<>(Ohaeng.class);
        for (Ohaeng o : Ohaeng.values()) total.put(o, 0);
        for (Member m : members) sajuOf(m).ohaengCounts().forEach((o, c) -> total.merge(o, c, Integer::sum));
        Ohaeng strong = Collections.max(total.entrySet(), Map.Entry.comparingByValue()).getKey();
        Ohaeng weak = weakest(total);
        boolean balanced = total.get(strong).equals(total.get(weak));

        Integer average = all.isEmpty() ? null
                : (int) Math.round(all.stream().mapToInt(MemberPairScore::getTotalScore).average().orElse(0));

        List<GroupPageView.OhaengShare> shares = new ArrayList<>();
        for (Ohaeng o : Ohaeng.values()) {
            shares.add(new GroupPageView.OhaengShare(o.getKorean() + " " + o.getHanja(), total.get(o), OHAENG_BAR.get(o)));
        }

        List<GroupPageView.Avatar> avatars = new ArrayList<>();
        for (int i = 0; i < members.size(); i++) {
            String name = members.get(i).getName();
            avatars.add(new GroupPageView.Avatar(name.substring(0, 1), name, AVATAR_STYLES[i % AVATAR_STYLES.length], i == 0));
        }

        return GroupPageView.builder()
                .groups(myGroups(memberId, groupId))
                .id(group.getId())
                .name(group.getName())
                .inviteCode(group.getInviteCode())
                .ownerName(group.getOwner().getName())
                .memberCount(members.size())
                .avatars(avatars)
                .headers(members.stream().map(Member::getName).toList())
                .rows(rows)
                .hasPairs(!all.isEmpty())
                .ohaeng(shares)
                .strongest("가장 강한 기운 · " + strong.getKorean() + " " + strong.getHanja())
                .weakest(balanced ? null : "가장 부족한 기운 · " + weak.getKorean() + " " + weak.getHanja())
                .ohaengSummary(ohaengSummary(strong, weak, balanced))
                .summary(average == null
                        ? "멤버가 들어오면 궁합표와 총평이 채워져요. 초대 코드를 친구에게 보내 보세요."
                        : interpretationService.text(InterpretationCategory.GROUP_SUMMARY, GunghapViewFactory.summaryCode(average)))
                .averageScore(average)
                .saved(groupRecordRepository.findByMemberIdAndGroupId(memberId, groupId).isPresent())
                .build();
    }

    /** 두 멤버의 풀이 화면 (보는 사람과 두 사람 모두 그 그룹 멤버여야 한다) */
    @Transactional
    public GunghapResultView pair(Long memberId, Long groupId, Long aId, Long bId) {
        FriendGroup group = findMyGroup(memberId, groupId);
        if (aId.equals(bId)
                || !groupMemberRepository.existsByGroupIdAndMemberId(groupId, aId)
                || !groupMemberRepository.existsByGroupIdAndMemberId(groupId, bId)) {
            throw new NotFoundException("그룹 멤버 쌍이 아닙니다");
        }
        Member a = memberRepository.findById(aId).orElseThrow(() -> new NotFoundException("회원 없음"));
        Member b = memberRepository.findById(bId).orElseThrow(() -> new NotFoundException("회원 없음"));
        MemberPairScore p = ensurePairScores(List.of(a, b)).get(key(aId, bId));

        return gunghapViewFactory.build(null, a.getName() + " × " + b.getName() + " · " + group.getName(),
                GunghapViewFactory.Side.named(a.getName()), GunghapViewFactory.Side.named(b.getName()),
                sajuOf(a), sajuOf(b), p.scores(), false, false);
    }

    /** 그룹 화면의 "기록에 저장" (다시 누르면 지금 점수로 갱신) */
    @Transactional
    public void saveRecord(Long memberId, Long groupId) {
        FriendGroup group = findMyGroup(memberId, groupId);
        List<Member> members = members(groupId);
        if (members.size() < 2) {
            throw new GroupActionException("멤버가 2명 이상일 때 기록에 저장할 수 있어요.");
        }
        Collection<MemberPairScore> pairs = ensurePairScores(members).values();
        int average = (int) Math.round(pairs.stream().mapToInt(MemberPairScore::getTotalScore).average().orElse(0));
        LocalDateTime now = LocalDateTime.now(clock);

        groupRecordRepository.findByMemberIdAndGroupId(memberId, groupId).ifPresentOrElse(
                r -> r.update(average, members.size(), now),
                () -> groupRecordRepository.save(GroupRecord.of(memberRepository.getReferenceById(memberId), group,
                        average, members.size(), now)));
    }

    /** 기록 화면에서 그룹 궁합 기록 빼기 (그룹과 점수는 그대로) */
    @Transactional
    public void removeRecord(Long memberId, Long recordId) {
        GroupRecord record = groupRecordRepository.findByIdAndMemberId(recordId, memberId)
                .orElseThrow(() -> new NotFoundException("그룹 기록이 없습니다: " + recordId));
        groupRecordRepository.delete(record);
    }

    // ===== 쌍 점수 =====

    /**
     * 멤버들 사이에 아직 없는 쌍 점수를 계산해 저장하고, 모든 쌍을 돌려준다 (key = "작은ID-큰ID").
     */
    Map<String, MemberPairScore> ensurePairScores(List<Member> members) {
        List<Long> ids = members.stream().map(Member::getId).toList();
        Map<String, MemberPairScore> map = new HashMap<>();
        for (MemberPairScore p : pairScoreRepository.findByMemberLowIdInAndMemberHighIdIn(ids, ids)) {
            map.put(key(p.getMemberLow().getId(), p.getMemberHigh().getId()), p);
        }
        LocalDateTime now = LocalDateTime.now(clock);
        for (int i = 0; i < members.size(); i++) {
            for (int j = i + 1; j < members.size(); j++) {
                Member a = members.get(i);
                Member b = members.get(j);
                String k = key(a.getId(), b.getId());
                if (map.containsKey(k)) continue;
                Member low = a.getId() < b.getId() ? a : b;
                Member high = low == a ? b : a;
                GunghapScore s = GunghapScorer.score(sajuOf(low), sajuOf(high));
                map.put(k, pairScoreRepository.save(MemberPairScore.of(low, high,
                        s.dayMasterScore(), s.ohaengScore(), s.branchScore(), now)));
            }
        }
        return map;
    }

    static String key(Long a, Long b) {
        return Math.min(a, b) + "-" + Math.max(a, b);
    }

    // ===== 그룹 오행 · 칸 색 =====

    /** 가장 적은 오행 (같으면 목화토금수 순서로 앞의 것) */
    static Ohaeng weakest(Map<Ohaeng, Integer> total) {
        Ohaeng weak = Ohaeng.WOOD;
        for (Ohaeng o : Ohaeng.values()) {
            if (total.get(o) < total.get(weak)) weak = o;
        }
        return weak;
    }

    /** "실행력(목)은 넘치지만 마무리(금)가 약한 모임" — 낱말은 data.sql GROUP_TRAIT */
    String ohaengSummary(Ohaeng strong, Ohaeng weak, boolean balanced) {
        if (balanced) {
            return "다섯 기운이 고르게 모인 모임";
        }
        String s = interpretationService.text(InterpretationCategory.GROUP_TRAIT, strong.name());
        String w = interpretationService.text(InterpretationCategory.GROUP_TRAIT, weak.name());
        // 조사는 괄호 앞 낱말 기준: 실행력(목)은 / 마무리(금)가
        return s + "(" + strong.getKorean() + ")" + (KoreanText.hasFinalConsonant(s) ? "은" : "는") + " 넘치지만 "
                + w + "(" + weak.getKorean() + ")" + (KoreanText.hasFinalConsonant(w) ? "이" : "가") + " 약한 모임";
    }

    static String chipStyle(int score) {
        if (score >= GOOD_FROM) return "background: #4A6E57; color: #FFFFFF";
        if (score >= NORMAL_FROM) return "background: #E6D8C3";
        return "background: #FBFAF6; border: 1px solid #A5533A";
    }

    static String tierLabel(int score) {
        if (score >= GOOD_FROM) return "잘 맞음";
        if (score >= NORMAL_FROM) return "보통";
        return "노력 필요";
    }

    // ===== 조회 =====

    private FriendGroup findMyGroup(Long memberId, Long groupId) {
        if (!groupMemberRepository.existsByGroupIdAndMemberId(groupId, memberId)) {
            throw new NotFoundException("그룹이 없거나 멤버가 아닙니다: " + groupId);
        }
        return groupRepository.findById(groupId).orElseThrow(() -> new NotFoundException("그룹 없음: " + groupId));
    }

    private List<Member> members(Long groupId) {
        return groupMemberRepository.findByGroupIdOrderByJoinedAtAscIdAsc(groupId).stream()
                .map(GroupMember::getMember).toList();
    }

    /** 규칙 5: 멤버의 저장된 사주 (혹시 비어 있으면 그 자리에서 계산) */
    private Saju sajuOf(Member member) {
        Saju saju = member.getSaju();
        return saju != null ? saju
                : sajuCalculator.calculate(member.getBirthDate(), member.getCalendarType(), member.getBirthTime());
    }
}
