package com.example.unmyeong.exception;

/** 비밀번호 변경: 지금 비밀번호가 맞지 않거나, 새 비밀번호가 지금 것과 같을 때 (메시지는 화면에 그대로 보여 준다) */
public class WrongPasswordException extends RuntimeException {

    /** 오류를 표시할 칸 (currentPassword / newPassword) */
    private final String field;

    public WrongPasswordException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
