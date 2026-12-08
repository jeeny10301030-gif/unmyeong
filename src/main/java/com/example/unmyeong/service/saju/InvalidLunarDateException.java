package com.example.unmyeong.service.saju;

/** 음력에 없는 날짜 (예: 29일까지 있는 달의 30일) */
public class InvalidLunarDateException extends RuntimeException {

    public InvalidLunarDateException() {
        super("음력에 없는 날짜예요. 날짜를 다시 확인해 주세요.");
    }
}
