package com.example.unmyeong.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.List;

/**
 * 타로 카드 (메이저 아르카나 22장, data.sql로 처음 등록).
 * 관리자(⑨)가 이름·이미지·키워드·해석을 고칠 수 있으므로 data.sql은 "없을 때만" 넣는다.
 *
 * 해석 문장 작성 규칙: 첫 문장이 결과 화면의 큰 "한 줄 메시지", 나머지가 자세한 해석이 된다.
 *   예) "희망이 다시 반짝이는 날. 지쳤던 마음이 회복되고 …"
 */
@Entity
@Table(name = "tarot_card",
        uniqueConstraints = @UniqueConstraint(name = "uk_tarot_card_number", columnNames = "card_number"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TarotCard {

    private static final int[] ROMAN_VALUES = {100, 90, 50, 40, 10, 9, 5, 4, 1};
    private static final String[] ROMAN_SYMBOLS = {"C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 카드 번호 0(바보) ~ 21(세계) */
    @Column(name = "card_number", nullable = false)
    private int number;

    @Column(nullable = false, length = 20)
    private String name;

    /** 쉼표로 구분 (예: "희망, 회복, 영감") */
    @Column(nullable = false, length = 100)
    private String keywords;

    @Column(name = "upright_meaning", nullable = false, length = 1000)
    private String uprightMeaning;

    @Column(name = "reversed_meaning", nullable = false, length = 1000)
    private String reversedMeaning;

    /** 카드 이미지 주소. 없으면 화면에서 기본 카드 그림(번호·이름·문양)을 보여 준다 */
    @Column(name = "image_path", length = 255)
    private String imagePath;

    /** 관리자가 카드를 추가할 때 (선택 기능). 번호는 지금 가장 큰 번호 + 1 */
    public static TarotCard create(int number, String name, String keywords, String uprightMeaning, String reversedMeaning) {
        TarotCard c = new TarotCard();
        c.number = number;
        c.update(name, keywords, uprightMeaning, reversedMeaning);
        return c;
    }

    /** 관리자 수정 (규칙 6: 해석·키워드·이름). 번호는 바꾸지 않는다 */
    public void update(String name, String keywords, String uprightMeaning, String reversedMeaning) {
        this.name = name;
        this.keywords = keywords;
        this.uprightMeaning = uprightMeaning;
        this.reversedMeaning = reversedMeaning;
    }

    /** 기본 그림이 있는 마지막 번호 (메이저 아르카나 0~21) */
    public static final int LAST_DEFAULT_IMAGE_NUMBER = 21;

    /**
     * 화면에 보여 줄 이미지 주소.
     *  1. 관리자가 올린 이미지가 있으면 그것 (/uploads/…)
     *  2. 없으면 1909년 라이더-웨이트-스미스 원본 그림 (/images/tarot/major-00.jpg, 퍼블릭 도메인. docs/tarot-images.md)
     *  3. 관리자가 추가한 22번 이후 카드는 기본 그림이 없다 → null (화면이 번호·문양 그림을 그린다)
     */
    public String getDisplayImage() {
        if (imagePath != null) return imagePath;
        if (number >= 0 && number <= LAST_DEFAULT_IMAGE_NUMBER) return "/images/tarot/major-%02d.jpg".formatted(number);
        return null;
    }

    /** 이미지 바꾸기. null이면 기본 카드 그림으로 */
    public void changeImage(String imagePath) {
        this.imagePath = imagePath;
    }

    /** 화면 표시용 로마 숫자 (0은 그대로 "0", 추가한 카드 22번 이후도 계산) */
    public String getRoman() {
        return toRoman(number);
    }

    static String toRoman(int n) {
        if (n <= 0 || n >= 400) return String.valueOf(n);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ROMAN_VALUES.length; i++) {
            while (n >= ROMAN_VALUES[i]) {
                sb.append(ROMAN_SYMBOLS[i]);
                n -= ROMAN_VALUES[i];
            }
        }
        return sb.toString();
    }

    public List<String> keywordList() {
        return Arrays.stream(keywords.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public String meaning(boolean reversed) {
        return reversed ? reversedMeaning : uprightMeaning;
    }
}
