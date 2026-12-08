package com.example.unmyeong.exception;

/** 이미 가입된 이메일로 가입하려 할 때 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException() {
        super("이미 가입된 이메일입니다.");
    }
}
