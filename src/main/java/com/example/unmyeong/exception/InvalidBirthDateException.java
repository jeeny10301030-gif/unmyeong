package com.example.unmyeong.exception;

/** 형식은 맞지만 실제로 없는 날짜, 범위를 벗어난 날짜 (메시지를 그대로 화면에 보여 준다) */
public class InvalidBirthDateException extends RuntimeException {

    public InvalidBirthDateException(String message) {
        super(message);
    }
}
