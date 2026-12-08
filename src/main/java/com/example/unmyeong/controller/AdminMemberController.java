package com.example.unmyeong.controller;

import com.example.unmyeong.service.AdminMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 관리자 회원 목록 (조회 전용). /admin/** 는 ROLE_ADMIN 만 — SecurityConfig
 *  GET /admin/members?q=&page=
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/members")
public class AdminMemberController {

    private final AdminMemberService adminMemberService;

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        model.addAttribute("menuMembers", true);
        model.addAttribute("list", adminMemberService.list(q, page));
        return "admin/members";
    }
}
