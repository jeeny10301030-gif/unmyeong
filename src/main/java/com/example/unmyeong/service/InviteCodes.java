package com.example.unmyeong.service;

import java.util.random.RandomGenerator;

/**
 * 그룹 초대 코드: "K7QM-3XPA" (영문 대문자·숫자 8자, 가운데 하이픈)
 * 헷갈리는 글자(0과 O, 1과 I)는 쓰지 않는다.
 */
public final class InviteCodes {

    static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private InviteCodes() {
    }

    public static String generate(RandomGenerator random) {
        StringBuilder sb = new StringBuilder(9);
        for (int i = 0; i < 8; i++) {
            if (i == 4) sb.append('-');
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    /**
     * 사람이 입력한 코드를 저장 형식으로 맞춘다.
     * 소문자·공백·하이픈 빠짐을 너그럽게 받는다: " k7qm3xpa " → "K7QM-3XPA"
     */
    public static String normalize(String input) {
        if (input == null) return "";
        String s = input.trim().toUpperCase().replace(" ", "").replace("-", "");
        return s.length() == 8 ? s.substring(0, 4) + "-" + s.substring(4) : s;
    }
}
