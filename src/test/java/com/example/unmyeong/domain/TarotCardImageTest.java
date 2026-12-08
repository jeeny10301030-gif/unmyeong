package com.example.unmyeong.domain;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/** 카드 이미지: 올린 이미지 → 1909년 원본 그림 → 없음(번호·문양 그림) */
class TarotCardImageTest {

    private TarotCard card(int number) {
        return TarotCard.create(number, "카드", "키워드", "정방향", "역방향");
    }

    @Test
    void 이미지를_올리지_않은_메이저_아르카나는_원본_그림() {
        assertThat(card(0).getDisplayImage()).isEqualTo("/images/tarot/major-00.jpg");
        assertThat(card(17).getDisplayImage()).isEqualTo("/images/tarot/major-17.jpg");
        assertThat(card(21).getDisplayImage()).isEqualTo("/images/tarot/major-21.jpg");
    }

    @Test
    void 관리자가_올린_이미지가_먼저() {
        TarotCard c = card(17);
        c.changeImage("/uploads/tarot/abc.png");
        assertThat(c.getDisplayImage()).isEqualTo("/uploads/tarot/abc.png");

        c.changeImage(null); // "기본 그림으로"
        assertThat(c.getDisplayImage()).isEqualTo("/images/tarot/major-17.jpg");
    }

    @Test
    void 관리자가_추가한_22번_이후_카드는_기본_그림이_없다() {
        assertThat(card(22).getDisplayImage()).isNull();
    }

    @Test
    void 원본_그림_파일_22장이_모두_있다() {
        for (int i = 0; i <= TarotCard.LAST_DEFAULT_IMAGE_NUMBER; i++) {
            Path file = Path.of("src/main/resources/static" + card(i).getDisplayImage());
            assertThat(file).as("카드 %d 그림", i).isRegularFile();
        }
    }
}
