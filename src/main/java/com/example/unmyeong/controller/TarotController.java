package com.example.unmyeong.controller;

import com.example.unmyeong.dto.TarotResultView;
import com.example.unmyeong.security.LoginMember;
import com.example.unmyeong.service.TarotService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 오늘의 타로
 *  GET  /tarot       오늘 안 뽑았으면 고르기 화면(①②), 뽑았으면 결과(③ 방금 뽑음 / ④ 다시 방문)
 *  POST /tarot       뽑기 → /tarot 으로 이동 (새로고침해도 다시 뽑히지 않게)
 *  GET  /tarot/{id}  저장된 결과 (본인 것만. "결과 링크 복사", 기록 화면에서 사용)
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/tarot")
public class TarotController {

    /** 고르기 화면에 펼쳐 놓는 뒷면 카드 수 (메이저 아르카나 22장) */
    private static final int FAN_SIZE = 22;

    private final TarotService tarotService;

    @GetMapping
    public String today(@AuthenticationPrincipal LoginMember login, Model model) {
        model.addAttribute("menuTarot", true);
        Optional<TarotResultView> today = tarotService.today(login.getId());
        if (today.isPresent()) {
            model.addAttribute("result", today.get());
            // justDrawn 은 뽑은 직후 한 번만 (RedirectAttributes flash) → ③, 아니면 ④
            model.addAttribute("revisit", !model.containsAttribute("justDrawn"));
        } else {
            model.addAttribute("pickMode", true);
            model.addAttribute("fan", fanCards());
        }
        return "tarot";
    }

    @PostMapping
    public String draw(@AuthenticationPrincipal LoginMember login, RedirectAttributes redirect) {
        boolean already = tarotService.today(login.getId()).isPresent();
        try {
            tarotService.drawToday(login.getId());
        } catch (TarotService.AlreadyDrawnException e) {
            already = true;
        }
        if (!already) {
            redirect.addFlashAttribute("justDrawn", true);
        }
        return "redirect:/tarot";
    }

    @GetMapping("/{id}")
    public String saved(@AuthenticationPrincipal LoginMember login, @PathVariable Long id, Model model) {
        model.addAttribute("menuTarot", true);
        model.addAttribute("result", tarotService.get(login.getId(), id));
        model.addAttribute("revisit", true);
        return "tarot";
    }

    /** 부채꼴로 펼친 카드 22장: 가운데가 높고 양 끝이 기울어진다 */
    private List<Map<String, Object>> fanCards() {
        List<Map<String, Object>> cards = new ArrayList<>();
        double half = (FAN_SIZE - 1) / 2.0;
        for (int i = 0; i < FAN_SIZE; i++) {
            double t = (i - half) / half;              // -1 ~ 1
            long rotate = Math.round(t * 30);          // -30도 ~ 30도
            long lift = Math.round(t * t * 24);        // 양 끝일수록 아래로
            cards.add(Map.of("index", i, "no", i + 1, "rotate", rotate, "lift", lift));
        }
        return cards;
    }
}
