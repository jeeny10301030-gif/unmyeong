package com.example.unmyeong.controller;

import com.example.unmyeong.security.LoginMember;
import com.example.unmyeong.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** 메인(내 사주 대시보드). 로그인한 사람만 들어온다 (SecurityConfig) */
@Controller
@RequiredArgsConstructor
public class MainController {

    private final DashboardService dashboardService;

    @GetMapping("/")
    public String main(@AuthenticationPrincipal LoginMember login, Model model) {
        model.addAttribute("menuSaju", true);
        model.addAttribute("dashboard", dashboardService.getDashboard(login.getId()));
        return "main";
    }
}
