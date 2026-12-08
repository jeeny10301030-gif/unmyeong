package com.example.unmyeong.exception;

/** 올린 파일이 허용하는 이미지가 아닐 때 (메시지를 그대로 화면에 보여 준다) */
public class InvalidImageException extends RuntimeException {

    public InvalidImageException(String message) {
        super(message);
    }
}
