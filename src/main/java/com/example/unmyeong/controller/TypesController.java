package com.example.unmyeong.controller;

import com.example.unmyeong.security.LoginMember;
import com.example.unmyeong.service.DayMasterTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** 일간 성격 유형 (로그인한 사람만). GET /types */
@Controller
@RequiredArgsConstructor
public class TypesController {

    private final DayMasterTypeService dayMasterTypeService;

    @GetMapping("/types")
    public String types(@AuthenticationPrincipal LoginMember login, Model model) {
        model.addAttribute("menuSaju", true);
        model.addAttribute("types", dayMasterTypeService.page(login.getId()));
        return "types";
    }
}
