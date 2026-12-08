package com.example.unmyeong.domain;

/** 회원 권한. Spring Security에서는 "ROLE_" + name() 으로 쓴다. */
public enum Role {
    USER, ADMIN
}
