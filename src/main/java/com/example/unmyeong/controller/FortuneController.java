package com.example.unmyeong.controller;

import com.example.unmyeong.domain.FortuneSection;
import com.example.unmyeong.exception.NotFoundException;
import com.example.unmyeong.security.LoginMember;
import com.example.unmyeong.service.FortuneService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 신년운세 (AI 풀이)
 *  GET  /fortune         화면. 저장된 항목은 바로, 없는 항목은 "쓰는 중" 카드
 *  POST /fortune/{항목}   한 항목 만들기 (화면의 스크립트가 부른다). 카드 HTML 조각을 돌려준다
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/fortune")
public class FortuneController {

    private final FortuneService fortuneService;

    @GetMapping
    public String page(@AuthenticationPrincipal LoginMember login, Model model) {
        model.addAttribute("menuSaju", true);
        model.addAttribute("fortune", fortuneService.page(login.getId()));
        return "fortune";
    }

    @PostMapping("/{key}")
    public String generate(@AuthenticationPrincipal LoginMember login, @PathVariable String key, Model model) {
        FortuneSection section = FortuneSection.fromKey(key)
                .orElseThrow(() -> new NotFoundException("없는 운세 항목입니다: " + key));
        model.addAttribute("section", fortuneService.generate(login.getId(), section));
        return "fortune-card";
    }
}
