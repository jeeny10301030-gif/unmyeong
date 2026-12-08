package com.example.unmyeong.exception;

/** 그룹 참여·저장 등이 안 될 때 (메시지를 그대로 화면에 보여 준다) */
public class GroupActionException extends RuntimeException {

    public GroupActionException(String message) {
        super(message);
    }
}
