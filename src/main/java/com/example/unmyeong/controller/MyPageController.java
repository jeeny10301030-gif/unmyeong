package com.example.unmyeong.controller;

import com.example.unmyeong.dto.PasswordChangeRequest;
import com.example.unmyeong.dto.ProfileUpdateRequest;
import com.example.unmyeong.exception.WrongPasswordException;
import com.example.unmyeong.security.LoginMember;
import com.example.unmyeong.security.LoginSessionService;
import com.example.unmyeong.service.MyPageService;
import com.example.unmyeong.service.saju.InvalidLunarDateException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/**
 * 마이 페이지 (로그인한 본인만)
 *  GET  /mypage            내 계정·사주·활동 요약 + 내 정보 폼 + 비밀번호 폼
 *  POST /mypage/profile    내 정보 저장. 사주가 바뀌면 먼저 "바뀌기 전·후" 확인 화면 → 확인하면 저장
 *  POST /mypage/password   비밀번호 변경
 * 저장 뒤에는 로그인 정보(헤더의 이름 등)를 새로 고친다.
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/mypage")
public class MyPageController {

    private final MyPageService myPageService;
    private final LoginSessionService loginSessionService;

    @GetMapping
    public String page(@AuthenticationPrincipal LoginMember login, Model model) {
        return render(login.getId(), myPageService.formOf(login.getId()), Map.of(), new PasswordChangeRequest(), Map.of(), model);
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal LoginMember login,
                                @Valid @ModelAttribute("profile") ProfileUpdateRequest profile, BindingResult bindingResult,
                                Model model, RedirectAttributes redirect,
                                HttpServletRequest request, HttpServletResponse response) {
        if (bindingResult.hasErrors()) {
            profile.setConfirmSajuChange(false);
            return render(login.getId(), profile, FormSupport.toErrorMap(bindingResult), new PasswordChangeRequest(), Map.of(), model);
        }

        MyPageService.ProfileResult result;
        try {
            result = myPageService.updateProfile(login.getId(), profile);
        } catch (InvalidLunarDateException e) {
            return render(login.getId(), profile, Map.of("birthDate", e.getMessage()), new PasswordChangeRequest(), Map.of(), model);
        }

        if (result.needsConfirm()) { // 사주가 바뀐다 → 저장하지 않고 확인 화면
            model.addAttribute("confirm", Map.of("before", result.before(), "after", result.after()));
            return render(login.getId(), profile, Map.of(), new PasswordChangeRequest(), Map.of(), model);
        }

        loginSessionService.login(result.email(), request, response); // 헤더의 이름을 새 이름으로
        String notice = "내 정보를 저장했어요.";
        if (result.sajuChanged()) {
            notice += " 사주를 새로 계산했어요. 그룹 궁합 점수와 신년운세는 다음에 열 때 새 사주로 다시 만들어져요.";
        } else if (result.deletedFortunes() > 0) {
            notice += " 성별이 바뀌어 신년운세는 다음에 열 때 다시 만들어져요.";
        }
        redirect.addFlashAttribute("notice", notice);
        return "redirect:/mypage";
    }

    @PostMapping("/password")
    public String changePassword(@AuthenticationPrincipal LoginMember login,
                                 @Valid @ModelAttribute("pw") PasswordChangeRequest pw, BindingResult bindingResult,
                                 Model model, RedirectAttributes redirect,
                                 HttpServletRequest request, HttpServletResponse response) {
        if (bindingResult.hasErrors()) {
            return render(login.getId(), myPageService.formOf(login.getId()), Map.of(), pw, FormSupport.toErrorMap(bindingResult), model);
        }
        String email;
        try {
            email = myPageService.changePassword(login.getId(), pw);
        } catch (WrongPasswordException e) {
            return render(login.getId(), myPageService.formOf(login.getId()), Map.of(), pw, Map.of(e.getField(), e.getMessage()), model);
        }
        loginSessionService.login(email, request, response); // 세션의 로그인 정보도 새 비밀번호 기준으로
        redirect.addFlashAttribute("notice", "비밀번호를 바꿨어요. 다음 로그인부터 새 비밀번호를 쓰세요.");
        return "redirect:/mypage";
    }

    /** 비밀번호 칸은 보안상 다시 채워 주지 않는다 */
    private String render(Long memberId, ProfileUpdateRequest profile, Map<String, String> profileErrors,
                          PasswordChangeRequest pw, Map<String, String> pwErrors, Model model) {
        pw.setCurrentPassword(null);
        pw.setNewPassword(null);
        pw.setNewPasswordConfirm(null);
        model.addAttribute("menuMypage", true);
        model.addAttribute("my", myPageService.view(memberId));
        model.addAttribute("profile", profile);
        model.addAttribute("profileErrors", profileErrors);
        model.addAttribute("profileHasErrors", !profileErrors.isEmpty());
        model.addAttribute("pwErrors", pwErrors);
        model.addAttribute("pwHasErrors", !pwErrors.isEmpty());
        model.addAttribute("sijinOptions", FormSupport.sijinOptions(profile.getBirthTime()));
        return "mypage";
    }
}
