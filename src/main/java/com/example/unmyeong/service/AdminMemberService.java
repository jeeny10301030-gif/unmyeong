package com.example.unmyeong.service;

import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.Role;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.dto.AdminMemberListView;
import com.example.unmyeong.repository.GroupMemberRepository;
import com.example.unmyeong.repository.GunghapRepository;
import com.example.unmyeong.repository.MemberCount;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.repository.TarotDrawRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 관리자 회원 목록 (조회 전용, CLAUDE.md 규칙 6).
 *  - 이름·이메일 검색, 최근 가입 순, 10명씩
 *  - 비밀번호는 다루지 않는다. 수정·삭제·권한 변경은 없다 (실수 한 번으로 회원 데이터가 망가질 수 있어서)
 *  - 회원별 타로·궁합·그룹 수는 한 페이지 회원을 묶어 쿼리 한 번씩으로 센다 (N+1 방지)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminMemberService {

    public static final int PAGE_SIZE = 10;
    private static final DateTimeFormatter JOINED = DateTimeFormatter.ofPattern("yyyy.MM.dd");

    private final MemberRepository memberRepository;
    private final TarotDrawRepository tarotDrawRepository;
    private final GunghapRepository gunghapRepository;
    private final GroupMemberRepository groupMemberRepository;

    public AdminMemberListView list(String q, int page) {
        String keyword = q == null ? "" : q.trim();
        Sort newestFirst = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

        // 페이지 번호가 범위를 넘으면 마지막 페이지로 맞춘다
        Page<Member> result = find(keyword, PageRequest.of(Math.max(page, 1) - 1, PAGE_SIZE, newestFirst));
        if (result.getTotalPages() > 0 && result.getNumber() >= result.getTotalPages()) {
            result = find(keyword, PageRequest.of(result.getTotalPages() - 1, PAGE_SIZE, newestFirst));
        }
        List<Member> members = result.getContent();
        List<Long> ids = members.stream().map(Member::getId).toList();

        Map<Long, Long> tarot = ids.isEmpty() ? Map.of() : toMap(tarotDrawRepository.countByMemberIds(ids));
        Map<Long, Long> gunghap = ids.isEmpty() ? Map.of() : toMap(gunghapRepository.countByMemberIds(ids));
        Map<Long, Long> groups = ids.isEmpty() ? Map.of() : toMap(groupMemberRepository.countByMemberIds(ids));

        List<AdminMemberListView.Row> rows = new ArrayList<>();
        for (Member m : members) {
            Pillar day = m.getDayPillar();
            rows.add(AdminMemberListView.Row.builder()
                    .id(m.getId())
                    .name(m.getName())
                    .email(m.getEmail())
                    .admin(m.getRole() == Role.ADMIN)
                    .joinedText(m.getCreatedAt() == null ? "-" : m.getCreatedAt().format(JOINED))
                    .dayPillarText(day == null ? "계산 전" : day.hanja() + "(" + day.korean() + ")")
                    .letterText(m.getBirthTime() == null ? "6글자" : "8글자")
                    .tarotCount(tarot.getOrDefault(m.getId(), 0L))
                    .gunghapCount(gunghap.getOrDefault(m.getId(), 0L))
                    .groupCount(groups.getOrDefault(m.getId(), 0L))
                    .build());
        }

        int current = result.getNumber() + 1;
        int totalPages = Math.max(1, result.getTotalPages());
        List<Map<String, Object>> pages = new ArrayList<>();
        for (int i = 1; i <= totalPages; i++) {
            pages.add(Map.of("number", i, "url", url(keyword, i), "current", i == current));
        }
        long total = result.getTotalElements();
        long from = total == 0 ? 0 : (long) result.getNumber() * PAGE_SIZE + 1;
        String summary = total == 0
                ? (keyword.isEmpty() ? "가입한 회원이 없어요" : "‘" + keyword + "’ 검색 결과가 없어요")
                : (keyword.isEmpty() ? "전체 " : "검색 결과 ") + total + "명 · " + PAGE_SIZE + "명씩 · "
                  + from + "–" + (from + members.size() - 1) + " 표시";

        return AdminMemberListView.builder()
                .rows(rows)
                .summary(summary)
                .pages(pages)
                .prevUrl(current > 1 ? url(keyword, current - 1) : null)
                .nextUrl(current < totalPages ? url(keyword, current + 1) : null)
                .q(keyword)
                .empty(total == 0)
                .totalMembers(memberRepository.count())
                .adminCount(memberRepository.countByRole(Role.ADMIN))
                .build();
    }

    private Page<Member> find(String keyword, Pageable pageable) {
        return keyword.isEmpty()
                ? memberRepository.findAll(pageable)
                : memberRepository.findByNameContainingOrEmailContaining(keyword, keyword, pageable);
    }

    private static Map<Long, Long> toMap(List<MemberCount> counts) {
        return counts.stream().collect(Collectors.toMap(MemberCount::getMemberId, MemberCount::getCnt));
    }

    private static String url(String keyword, int page) {
        return "/admin/members?page=" + page
                + (keyword.isEmpty() ? "" : "&q=" + URLEncoder.encode(keyword, StandardCharsets.UTF_8));
    }
}
