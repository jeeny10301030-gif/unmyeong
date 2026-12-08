package com.example.unmyeong.service;

import com.example.unmyeong.domain.TarotCard;
import com.example.unmyeong.dto.TarotCardForm;
import com.example.unmyeong.exception.InvalidImageException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** 관리자 카드 관리 규칙 (규칙 6) */
class AdminTarotRulesTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0, 0, 0, 0, 0, 0, 0};

    @TempDir
    Path uploadDir;

    @Test
    void 진짜_이미지만_저장하고_새_이름을_붙인다() throws Exception {
        ImageStorageService storage = new ImageStorageService(uploadDir.toString());

        String url = storage.saveTarotImage(new MockMultipartFile("image", "../../evil name.png", "image/png", PNG));

        assertThat(url).matches("/uploads/tarot/[0-9a-f-]{36}\\.png"); // 올린 이름(../)은 쓰지 않는다
        Path saved = uploadDir.resolve("tarot").resolve(url.substring("/uploads/tarot/".length()));
        assertThat(Files.exists(saved)).isTrue();

        storage.deleteIfStored(url);
        assertThat(Files.exists(saved)).isFalse();
    }

    @Test
    void 확장자만_png인_가짜_파일은_막는다() {
        ImageStorageService storage = new ImageStorageService(uploadDir.toString());

        assertThatThrownBy(() -> storage.saveTarotImage(new MockMultipartFile("image", "fake.png", "image/png", "hello".getBytes())))
                .isInstanceOf(InvalidImageException.class).hasMessageContaining("이미지 파일이 아니거나");
        assertThatThrownBy(() -> storage.saveTarotImage(new MockMultipartFile("image", "photo.png", "image/png", JPG)))
                .isInstanceOf(InvalidImageException.class); // 내용은 JPG인데 확장자는 PNG
        assertThatThrownBy(() -> storage.saveTarotImage(new MockMultipartFile("image", "doc.gif", "image/gif", PNG)))
                .isInstanceOf(InvalidImageException.class).hasMessageContaining("PNG, JPG, WEBP");
    }

    @Test
    void 용량_2MB_넘는_이미지는_막는다() { // 자바 메서드 이름은 숫자로 시작할 수 없다
        ImageStorageService storage = new ImageStorageService(uploadDir.toString());
        byte[] big = new byte[(int) ImageStorageService.MAX_BYTES + 1];
        System.arraycopy(PNG, 0, big, 0, PNG.length);

        assertThatThrownBy(() -> storage.saveTarotImage(new MockMultipartFile("image", "big.png", "image/png", big)))
                .isInstanceOf(InvalidImageException.class).hasMessageContaining("2MB");
    }

    @Test
    void 저장_폴더_밖의_파일은_지우지_않는다() throws Exception {
        Path outside = Files.writeString(uploadDir.resolve("keep.txt"), "keep");
        ImageStorageService storage = new ImageStorageService(uploadDir.toString());

        storage.deleteIfStored("/uploads/tarot/../keep.txt");
        storage.deleteIfStored("/images/keep.txt");

        assertThat(Files.exists(outside)).isTrue();
    }

    @Test
    void 로마_숫자는_추가한_카드_번호도_계산한다() {
        assertThat(TarotCard.create(0, "바보", "a", "b", "c").getRoman()).isEqualTo("0");
        assertThat(TarotCard.create(17, "별", "a", "b", "c").getRoman()).isEqualTo("XVII");
        assertThat(TarotCard.create(21, "세계", "a", "b", "c").getRoman()).isEqualTo("XXI");
        assertThat(TarotCard.create(22, "새 카드", "a", "b", "c").getRoman()).isEqualTo("XXII");
        assertThat(TarotCard.create(49, "새 카드", "a", "b", "c").getRoman()).isEqualTo("XLIX");
    }

    @Test
    void 키워드는_빈칸과_공백을_정리한다() {
        TarotCardForm form = new TarotCardForm();
        form.setKeywords(" 희망 ,회복,, 영감 ,");
        assertThat(form.getKeywords()).isEqualTo("희망, 회복, 영감");

        form.setKeywords(" , , ");
        assertThat(form.getKeywords()).isEmpty(); // → @NotBlank 에 걸린다
    }

    @Test
    void 목록의_해석은_30자까지만() {
        assertThat(AdminTarotService.shorten("가".repeat(31))).isEqualTo("가".repeat(30) + "…");
        assertThat(AdminTarotService.shorten("짧은 문장")).isEqualTo("짧은 문장");
        assertThat(AdminTarotService.shorten(" ")).isEmpty();
    }
}
