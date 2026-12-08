package com.example.unmyeong.service;

/** 한국어 조사 고르기 (이름 뒤에 이/가, 은/는 …) */
public final class KoreanText {

    private KoreanText() {
    }

    /** 마지막 글자에 받침이 있는가. 한글이 아니면 false */
    public static boolean hasFinalConsonant(String word) {
        if (word == null || word.isEmpty()) return false;
        char last = word.charAt(word.length() - 1);
        if (last < 0xAC00 || last > 0xD7A3) return false;
        return (last - 0xAC00) % 28 != 0;
    }

    /** 철수 + (이/가) → 철수가, 길동 → 길동이 */
    public static String withJosa(String word, String withFinal, String withoutFinal) {
        return word + (hasFinalConsonant(word) ? withFinal : withoutFinal);
    }
}
