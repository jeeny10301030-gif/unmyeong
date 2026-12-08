package com.example.unmyeong.controller;

import com.example.unmyeong.domain.Sijin;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 가입·마이 페이지 폼이 함께 쓰는 화면 도우미 */
final class FormSupport {

    private FormSupport() {
    }

    /** 태어난 시 select 옵션 (선택했던 값 유지) */
    static List<Map<String, Object>> sijinOptions(Sijin selected) {
        List<Map<String, Object>> options = new ArrayList<>();
        for (Sijin sijin : Sijin.values()) {
            options.add(Map.of(
                    "value", sijin.name(),
                    "label", sijin.getLabel(),
                    "selected", sijin == selected));
        }
        return options;
    }

    /**
     * 검증 오류를 {칸 이름: 메시지} 로 바꾼다. 한 칸에 오류가 여러 개면 첫 번째만 보여 준다.
     * 숫자·날짜·선택값 변환 실패(예: 날짜 칸에 "abc")는 영어 기본 메시지 대신 한국어로 바꾼다.
     */
    static Map<String, String> toErrorMap(BindingResult bindingResult) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : bindingResult.getFieldErrors()) {
            String message = error.isBindingFailure()
                    ? "입력 형식이 올바르지 않습니다."
                    : error.getDefaultMessage();
            errors.putIfAbsent(error.getField(), message);
        }
        return errors;
    }
}
