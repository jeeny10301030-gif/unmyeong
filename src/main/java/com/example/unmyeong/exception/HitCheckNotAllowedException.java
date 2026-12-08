package com.example.unmyeong.exception;

/** 뽑은 당일 적중 체크를 시도할 때 (규칙 3: 다음 날 0시부터) */
public class HitCheckNotAllowedException extends RuntimeException {

    public HitCheckNotAllowedException() {
        super("적중 체크는 뽑은 다음 날 0시부터 할 수 있어요.");
    }
}
