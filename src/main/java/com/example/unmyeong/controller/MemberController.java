package com.example.unmyeong.controller;

import com.example.unmyeong.dto.SignupRequest;
import com.example.unmyeong.exception.DuplicateEmailException;
import com.example.unmyeong.security.LoginMember;
import com.example.unmyeong.security.LoginSessionService;
import com.example.unmyeong.service.MemberService;
import com.example.unmyeong.service.saju.InvalidLunarDateException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;

@Controller
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final LoginSessionService loginSessionService;

    /** 로그인 전에 가려던 화면을 Spring Security가 세션에 기억해 둔 곳 */
    private final RequestCache requestCache = new HttpSessionRequestCache();

    /**
     * 로그인 화면. 로그인 처리(POST /login)는 Spring Security가 한다(SecurityConfig).
     * 실패하면 /login?error, 로그아웃하면 /login?logout 으로 돌아온다.
     */
    @GetMapping("/login")
    public String loginForm(@AuthenticationPrincipal LoginMember login,
                            @RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (login != null) {
            return "redirect:/"; // 이미 로그인한 사람은 메인으로
        }
        model.addAttribute("loginError", error != null);
        model.addAttribute("loggedOut", logout != null);
        return "login";
    }

    /** 가입 화면 */
    @GetMapping("/signup")
    public String signupForm(@AuthenticationPrincipal LoginMember login, Model model) {
        if (login != null) {
            return "redirect:/"; // 이미 회원이면 가입할 필요 없음
        }
        return renderSignup(new SignupRequest(), Map.of(), model);
    }

    /** 가입 처리 → 바로 로그인 → 원래 가려던 화면(없으면 메인)으로 */
    @PostMapping("/signup")
    public String signup(@AuthenticationPrincipal LoginMember login,
                         @Valid @ModelAttribute("form") SignupRequest form,
                         BindingResult bindingResult,
                         Model model,
                         HttpServletRequest request,
                         HttpServletResponse response) {
        if (login != null) {
            return "redirect:/";
        }
        if (bindingResult.hasErrors()) {
            return renderSignup(form, FormSupport.toErrorMap(bindingResult), model);
        }

        try {
            memberService.signup(form);
        } catch (DuplicateEmailException e) {
            return renderSignup(form, Map.of("email", e.getMessage()), model);
        } catch (InvalidLunarDateException e) {
            return renderSignup(form, Map.of("birthDate", e.getMessage()), model);
        }

        // 가입 직후 자동 로그인
        loginSessionService.login(form.normalizedEmail(), request, response);

        // 예: /gunghap → (로그인 화면) → 가입하기 → 가입 완료 후 /gunghap 으로 복귀
        SavedRequest savedRequest = requestCache.getRequest(request, response);
        if (savedRequest != null) {
            return "redirect:" + savedRequest.getRedirectUrl();
        }
        return "redirect:/";
    }

    /** 가입 화면을 그린다. 비밀번호는 보안상 다시 채워 주지 않는다. */
    private String renderSignup(SignupRequest form, Map<String, String> errors, Model model) {
        form.setPassword(null);
        model.addAttribute("form", form);
        model.addAttribute("errors", errors);
        model.addAttribute("hasErrors", !errors.isEmpty());
        model.addAttribute("sijinOptions", FormSupport.sijinOptions(form.getBirthTime()));
        return "signup";
    }
}
