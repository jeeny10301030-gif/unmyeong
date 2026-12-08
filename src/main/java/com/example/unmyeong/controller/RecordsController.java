package com.example.unmyeong.controller;

import com.example.unmyeong.domain.HitResult;
import com.example.unmyeong.exception.HitCheckNotAllowedException;
import com.example.unmyeong.security.LoginMember;
import com.example.unmyeong.service.GroupService;
import com.example.unmyeong.service.RecordsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/**
 * 기록
 *  GET  /records?month=2026-11&type=all&page=1   목록 + 월별 적중률
 *  POST /records/tarot/{id}/check                적중 체크 (result=HIT|SO_SO|MISS)
 *  POST /records/gunghap/{id}/remove             궁합을 기록에서 빼기
 *  POST /records/group/{id}/remove               그룹 궁합 기록 빼기 (그룹·점수는 그대로)
 * 처리 뒤에는 보던 화면(같은 달·필터·페이지)으로 돌아간다.
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/records")
public class RecordsController {

    private final RecordsService recordsService;
    private final GroupService groupService;
    private final Clock clock;

    @GetMapping
    public String list(@AuthenticationPrincipal LoginMember login,
                       @RequestParam(required = false) String month,
                       @RequestParam(defaultValue = "all") String type,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        model.addAttribute("menuRecords", true);
        model.addAttribute("records", recordsService.getPage(login.getId(), parseMonth(month), type, page));
        return "records";
    }

    @PostMapping("/tarot/{id}/check")
    public String check(@AuthenticationPrincipal LoginMember login, @PathVariable Long id,
                        @RequestParam HitResult result,
                        @RequestParam(required = false) String month,
                        @RequestParam(defaultValue = "all") String type,
                        @RequestParam(defaultValue = "1") int page,
                        RedirectAttributes redirect) {
        try {
            recordsService.check(login.getId(), id, result);
            redirect.addFlashAttribute("notice", "적중 체크를 저장했어요 · " + result.getLabel());
        } catch (HitCheckNotAllowedException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return back(month, type, page);
    }

    @PostMapping("/gunghap/{id}/remove")
    public String remove(@AuthenticationPrincipal LoginMember login, @PathVariable Long id,
                         @RequestParam(required = false) String month,
                         @RequestParam(defaultValue = "all") String type,
                         @RequestParam(defaultValue = "1") int page,
                         RedirectAttributes redirect) {
        recordsService.removeGunghap(login.getId(), id);
        redirect.addFlashAttribute("notice", "궁합을 기록에서 뺐어요. 결과는 궁합 화면 주소로 다시 볼 수 있어요.");
        return back(month, type, page);
    }

    @PostMapping("/group/{id}/remove")
    public String removeGroup(@AuthenticationPrincipal LoginMember login, @PathVariable Long id,
                              @RequestParam(required = false) String month,
                              @RequestParam(defaultValue = "all") String type,
                              @RequestParam(defaultValue = "1") int page,
                              RedirectAttributes redirect) {
        groupService.removeRecord(login.getId(), id);
        redirect.addFlashAttribute("notice", "그룹 궁합을 기록에서 뺐어요. 그룹 화면에서 다시 저장할 수 있어요.");
        return back(month, type, page);
    }

    private String back(String month, String type, int page) {
        String m = parseMonth(month).toString(); // 2026-11
        String t = RecordsService.TYPES.contains(type) ? type : "all";
        return "redirect:/records?month=" + m + "&type=" + t + "&page=" + Math.max(page, 1);
    }

    /** "2026-11" → YearMonth. 없거나 잘못된 값이면 이번 달 */
    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) return YearMonth.now(clock);
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException e) {
            return YearMonth.now(clock);
        }
    }
}
