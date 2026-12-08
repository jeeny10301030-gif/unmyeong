package com.example.unmyeong.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * 없는 자료이거나 내 것이 아닌 자료 → 404 안내 화면.
 * (남의 자료를 "권한 없음"이 아니라 "없음"으로 보여 줘서, 그런 id가 있는지조차 알 수 없게 한다)
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
