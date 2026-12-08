package com.example.unmyeong.controller;

import com.example.unmyeong.security.LoginMember;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * 모든 화면에 로그인 정보를 넣어 준다. (헤더의 "내 정보" 메뉴가 사용)
 *  - loginName  : 로그인한 회원 이름 (비로그인이면 없음)
 *  - loginAdmin : 관리자면 true
 */
@ControllerAdvice
public class LoginModelAdvice {

    @ModelAttribute
    public void addLoginInfo(@AuthenticationPrincipal LoginMember login, Model model) {
        if (login != null) {
            model.addAttribute("loginName", login.getName());
            model.addAttribute("loginAdmin", login.isAdmin());
        }
    }
}
