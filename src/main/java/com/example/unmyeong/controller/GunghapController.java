package com.example.unmyeong.controller;

import com.example.unmyeong.domain.RelationType;
import com.example.unmyeong.domain.Sijin;
import com.example.unmyeong.dto.GunghapPageData;
import com.example.unmyeong.dto.GunghapRequest;
import com.example.unmyeong.dto.MySajuCardView;
import com.example.unmyeong.exception.InvalidBirthDateException;
import com.example.unmyeong.security.LoginMember;
import com.example.unmyeong.service.GunghapService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 궁합
 *  GET  /gunghap            입력 화면
 *  POST /gunghap            계산 + 자동 저장 → 결과 화면으로 이동
 *  GET  /gunghap/{id}       저장된 결과 (본인 것만, 아니면 404)
 *  POST /gunghap/{id}/save  "기록에 저장"
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/gunghap")
public class GunghapController {

    private final GunghapService gunghapService;

    @GetMapping
    public String form(@AuthenticationPrincipal LoginMember login, Model model) {
        return render(new GunghapRequest(), Map.of(), gunghapService.myCard(login.getId()), null, model);
    }

    @PostMapping
    public String create(@AuthenticationPrincipal LoginMember login,
                         @Valid @ModelAttribute("form") GunghapRequest form,
                         BindingResult bindingResult,
                         Model model) {
        MySajuCardView myCard = gunghapService.myCard(login.getId());
        if (bindingResult.hasErrors()) {
            return render(form, toErrorMap(bindingResult), myCard, null, model);
        }
        Long id;
        try {
            id = gunghapService.create(login.getId(), form);
        } catch (InvalidBirthDateException e) {
            return render(form, Map.of("birthDate", e.getMessage()), myCard, null, model);
        }
        return "redirect:/gunghap/" + id; // 새로고침해도 다시 계산·저장되지 않도록 결과 주소로 이동 (PRG)
    }

    @GetMapping("/{id}")
    public String result(@AuthenticationPrincipal LoginMember login, @PathVariable Long id, Model model) {
        GunghapPageData page = gunghapService.getPage(login.getId(), id);
        model.addAttribute("result", page.result());
        return render(page.form(), Map.of(), page.myCard(), page.result(), model);
    }

    @PostMapping("/{id}/save")
    public String saveToRecords(@AuthenticationPrincipal LoginMember login, @PathVariable Long id) {
        gunghapService.saveToRecords(login.getId(), id);
        return "redirect:/gunghap/" + id;
    }

    private String render(GunghapRequest form, Map<String, String> errors, MySajuCardView myCard,
                          Object result, Model model) {
        model.addAttribute("menuGunghap", true);
        model.addAttribute("form", form);
        model.addAttribute("errors", errors);
        model.addAttribute("hasErrors", !errors.isEmpty());
        model.addAttribute("myCard", myCard);
        if (result != null) model.addAttribute("result", result);
        model.addAttribute("sijinOptions", sijinOptions(form.getBirthTime()));
        model.addAttribute("relationOptions", relationOptions(form.getRelation()));
        return "gunghap";
    }

    private Map<String, String> toErrorMap(BindingResult bindingResult) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : bindingResult.getFieldErrors()) {
            errors.putIfAbsent(error.getField(),
                    error.isBindingFailure() ? "입력 형식이 올바르지 않습니다." : error.getDefaultMessage());
        }
        return errors;
    }

    private List<Map<String, Object>> sijinOptions(Sijin selected) {
        List<Map<String, Object>> options = new ArrayList<>();
        for (Sijin s : Sijin.values()) {
            options.add(Map.of("value", s.name(), "label", s.getLabel(), "selected", s == selected));
        }
        return options;
    }

    private List<Map<String, Object>> relationOptions(RelationType selected) {
        List<Map<String, Object>> options = new ArrayList<>();
        for (RelationType r : RelationType.values()) {
            options.add(Map.of("value", r.name(), "label", r.getLabel(), "selected", r == selected));
        }
        return options;
    }
}
