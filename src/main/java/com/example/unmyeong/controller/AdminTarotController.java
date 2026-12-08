package com.example.unmyeong.controller;

import com.example.unmyeong.domain.TarotCard;
import com.example.unmyeong.dto.TarotCardForm;
import com.example.unmyeong.exception.InvalidImageException;
import com.example.unmyeong.service.AdminTarotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * 관리자 타로 카드 관리 (/admin/** 는 ROLE_ADMIN 만 — SecurityConfig)
 *  GET  /admin/tarot?q=&page=&edit={id}   목록 (+ 오른쪽 수정 칸)
 *  GET  /admin/tarot?new                  목록 (+ 오른쪽 추가 칸)
 *  POST /admin/tarot/{id}                 수정 (이미지 포함, multipart)
 *  POST /admin/tarot                      추가 (선택 기능)
 * 카드 삭제는 없다 (규칙 6).
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/tarot")
public class AdminTarotController {

    private final AdminTarotService adminTarotService;

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(defaultValue = "1") int page,
                       @RequestParam(required = false) Long edit,
                       @RequestParam(name = "new", required = false) String isNew,
                       Model model) {
        if (edit != null) {
            TarotCard card = adminTarotService.get(edit);
            return render(q, page, card, adminTarotService.formOf(card), Map.of(), model);
        }
        if (isNew != null) {
            return render(q, page, null, new TarotCardForm(), Map.of(), model);
        }
        return render(q, page, null, null, Map.of(), model);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") TarotCardForm form, BindingResult bindingResult,
                         @RequestParam(required = false) MultipartFile image,
                         @RequestParam(required = false) String q,
                         @RequestParam(defaultValue = "1") int page,
                         Model model, RedirectAttributes redirect) {
        TarotCard card = adminTarotService.get(id);
        if (bindingResult.hasErrors()) {
            return render(q, page, card, form, toErrorMap(bindingResult), model);
        }
        try {
            adminTarotService.update(id, form, image);
        } catch (InvalidImageException e) {
            return render(q, page, card, form, Map.of("image", e.getMessage()), model);
        }
        redirect.addFlashAttribute("notice", card.getRoman() + " " + form.getName() + " 카드가 수정되었습니다");
        return "redirect:" + listUrl(q, page);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") TarotCardForm form, BindingResult bindingResult,
                         @RequestParam(required = false) MultipartFile image,
                         @RequestParam(required = false) String q,
                         @RequestParam(defaultValue = "1") int page,
                         Model model, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return render(q, page, null, form, toErrorMap(bindingResult), model);
        }
        TarotCard card;
        try {
            card = adminTarotService.create(form, image);
        } catch (InvalidImageException e) {
            return render(q, page, null, form, Map.of("image", e.getMessage()), model);
        }
        redirect.addFlashAttribute("notice", card.getRoman() + " " + card.getName() + " 카드를 추가했습니다");
        return "redirect:/admin/tarot?page=999"; // 새 카드는 맨 뒤 → 마지막 페이지 (넘치는 번호는 마지막으로 맞춰진다)
    }

    /**
     * @param card 수정 중인 카드 (추가면 null)
     * @param form 오른쪽 칸 입력값 (null이면 오른쪽 칸 대신 안내)
     */
    private String render(String q, int page, TarotCard card, TarotCardForm form, Map<String, String> errors, Model model) {
        var list = adminTarotService.list(q, page, card == null ? null : card.getId());
        model.addAttribute("list", list);
        model.addAttribute("errors", errors);
        if (form != null) {
            Map<String, Object> panel = new HashMap<>();
            panel.put("isNew", card == null);
            panel.put("title", card == null
                    ? "카드 추가 · 새 번호 " + adminTarotService.nextNumber()
                    : "카드 수정 · " + card.getRoman() + " " + card.getName());
            panel.put("action", card == null ? "/admin/tarot" : "/admin/tarot/" + card.getId());
            panel.put("roman", card == null ? "" : card.getRoman());
            panel.put("imageUrl", card == null ? null : card.getDisplayImage());
            // "기본 그림으로" 체크칸은 관리자가 올린 이미지가 있을 때만
            panel.put("uploaded", card != null && card.getImagePath() != null);
            panel.put("cancelUrl", listUrl(list.getQ(), list.getPage()));
            panel.put("hasErrors", !errors.isEmpty());
            model.addAttribute("panel", panel);
            model.addAttribute("form", form);
        }
        return "admin/tarot";
    }

    private static String listUrl(String q, int page) {
        return "/admin/tarot?page=" + Math.max(page, 1)
                + (q == null || q.isBlank() ? "" : "&q=" + java.net.URLEncoder.encode(q.trim(), java.nio.charset.StandardCharsets.UTF_8));
    }

    private static Map<String, String> toErrorMap(BindingResult bindingResult) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError e : bindingResult.getFieldErrors()) {
            errors.putIfAbsent(e.getField(), e.isBindingFailure() ? "입력 형식이 올바르지 않습니다." : e.getDefaultMessage());
        }
        return errors;
    }
}
