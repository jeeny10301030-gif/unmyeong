package com.example.unmyeong.controller;

import com.example.unmyeong.dto.GroupCreateRequest;
import com.example.unmyeong.dto.GroupJoinRequest;
import com.example.unmyeong.exception.GroupActionException;
import com.example.unmyeong.security.LoginMember;
import com.example.unmyeong.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * 그룹
 *  GET  /group                         내 첫 그룹으로 이동 (없으면 만들기·참여 안내)
 *  GET  /group/{id}                    그룹 화면 (멤버만)
 *  POST /group                         새 그룹 만들기
 *  POST /group/join                    초대 코드로 참여 (그룹 화면, 메인 화면)
 *  POST /group/{id}/save               그룹 궁합을 내 기록에 저장
 *  GET  /group/{id}/pair/{a}/{b}       두 멤버 풀이
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/group")
public class GroupController {

    private final GroupService groupService;

    @GetMapping
    public String home(@AuthenticationPrincipal LoginMember login, Model model) {
        Optional<Long> first = groupService.firstGroupId(login.getId());
        if (first.isPresent()) {
            return "redirect:/group/" + first.get();
        }
        model.addAttribute("menuGroup", true);
        model.addAttribute("groups", groupService.myGroups(login.getId(), null));
        return "group";
    }

    @GetMapping("/{id}")
    public String view(@AuthenticationPrincipal LoginMember login, @PathVariable Long id, Model model) {
        model.addAttribute("menuGroup", true);
        var page = groupService.getPage(login.getId(), id);
        model.addAttribute("group", page);
        model.addAttribute("groups", page.getGroups()); // 왼쪽 목록 (그룹이 없을 때와 같은 이름으로)
        return "group";
    }

    @PostMapping
    public String create(@AuthenticationPrincipal LoginMember login,
                         @Valid @ModelAttribute GroupCreateRequest form, BindingResult bindingResult,
                         RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            redirect.addFlashAttribute("error", bindingResult.getFieldErrors().get(0).getDefaultMessage());
            return "redirect:/group";
        }
        Long id = groupService.create(login.getId(), form.getName());
        redirect.addFlashAttribute("notice", "‘" + form.getName() + "’ 그룹을 만들었어요. 초대 코드를 친구에게 보내 보세요.");
        return "redirect:/group/" + id;
    }

    /**
     * @param back 실패했을 때 돌아갈 곳 ("/" = 메인, 그 밖에는 그룹 화면). 다른 사이트로 보내지 않도록 두 가지만 허용
     */
    @PostMapping("/join")
    public String join(@AuthenticationPrincipal LoginMember login,
                       @Valid @ModelAttribute GroupJoinRequest form, BindingResult bindingResult,
                       @RequestParam(required = false) String back,
                       RedirectAttributes redirect) {
        String failTo = "/".equals(back) ? "redirect:/" : "redirect:/group";
        if (bindingResult.hasErrors()) {
            redirect.addFlashAttribute("joinError", bindingResult.getFieldErrors().get(0).getDefaultMessage());
            return failTo;
        }
        try {
            GroupService.JoinResult result = groupService.join(login.getId(), form.getCode());
            redirect.addFlashAttribute("notice", result.joined() ? "그룹에 참여했어요. 궁합표가 새로 계산됐어요." : "이미 참여한 그룹이에요.");
            return "redirect:/group/" + result.groupId();
        } catch (GroupActionException e) {
            redirect.addFlashAttribute("joinError", e.getMessage());
            return failTo;
        }
    }

    @PostMapping("/{id}/save")
    public String save(@AuthenticationPrincipal LoginMember login, @PathVariable Long id, RedirectAttributes redirect) {
        try {
            groupService.saveRecord(login.getId(), id);
            redirect.addFlashAttribute("notice", "그룹 궁합을 내 기록에 저장했어요.");
        } catch (GroupActionException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/group/" + id;
    }

    @GetMapping("/{id}/pair/{a}/{b}")
    public String pair(@AuthenticationPrincipal LoginMember login, @PathVariable Long id,
                       @PathVariable Long a, @PathVariable Long b, Model model) {
        model.addAttribute("menuGroup", true);
        model.addAttribute("groupId", id);
        model.addAttribute("result", groupService.pair(login.getId(), id, a, b));
        return "group-pair";
    }
}
