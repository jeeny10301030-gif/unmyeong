package com.example.unmyeong.service;

import com.example.unmyeong.exception.InvalidImageException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

/**
 * 관리자가 올린 카드 이미지 저장.
 *  - 저장 위치: app.upload-dir (기본 ./uploads) 아래 tarot/ 폴더. 소스 폴더 밖이라 서버를 다시 켜도 남는다
 *  - 주소: /uploads/tarot/임의이름.png (WebConfig 에서 이 폴더를 연결)
 *  - PNG·JPG·WEBP, 2MB 이하만. 확장자뿐 아니라 파일 앞부분(매직 넘버)으로 진짜 이미지인지 확인한다
 *  - 파일 이름은 새로 만든다 (올린 이름을 그대로 쓰면 ../ 같은 경로 조작이나 덮어쓰기 위험)
 */
@Slf4j
@Service
public class ImageStorageService {

    public static final long MAX_BYTES = 2 * 1024 * 1024;
    private static final String URL_PREFIX = "/uploads/tarot/";
    private static final Map<String, String> EXT_BY_TYPE = Map.of("png", "png", "jpg", "jpg", "jpeg", "jpg", "webp", "webp");

    private final Path tarotDir;

    public ImageStorageService(@Value("${app.upload-dir:./uploads}") String uploadDir) {
        this.tarotDir = Path.of(uploadDir).toAbsolutePath().normalize().resolve("tarot");
    }

    /**
     * @return 화면에서 쓸 주소 (/uploads/tarot/…)
     * @throws InvalidImageException 이미지가 아니거나 너무 큼
     */
    public String saveTarotImage(MultipartFile file) {
        if (file.getSize() > MAX_BYTES) {
            throw new InvalidImageException("이미지는 2MB 이하만 올릴 수 있어요.");
        }
        String ext = extension(file.getOriginalFilename());
        if (!EXT_BY_TYPE.containsKey(ext)) {
            throw new InvalidImageException("PNG, JPG, WEBP 이미지만 올릴 수 있어요.");
        }
        byte[] head = new byte[12];
        int read;
        try (InputStream in = file.getInputStream()) {
            read = in.readNBytes(head, 0, head.length);
        } catch (IOException e) {
            throw new InvalidImageException("이미지를 읽지 못했어요. 다시 올려 주세요.");
        }
        String actual = detect(head, read);
        if (actual == null || !actual.equals(EXT_BY_TYPE.get(ext))) {
            throw new InvalidImageException("이미지 파일이 아니거나 확장자와 내용이 달라요.");
        }

        String fileName = UUID.randomUUID() + "." + actual;
        try {
            Files.createDirectories(tarotDir);
            file.transferTo(tarotDir.resolve(fileName));
        } catch (IOException e) {
            throw new IllegalStateException("이미지를 저장하지 못했습니다: " + tarotDir, e);
        }
        return URL_PREFIX + fileName;
    }

    /** 예전 이미지 지우기 (우리가 저장한 파일일 때만). 실패해도 화면 동작에는 지장 없음 */
    public void deleteIfStored(String url) {
        if (url == null || !url.startsWith(URL_PREFIX)) return;
        Path target = tarotDir.resolve(url.substring(URL_PREFIX.length())).normalize();
        if (!target.startsWith(tarotDir)) return; // 폴더 밖은 절대 지우지 않는다
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            log.warn("예전 카드 이미지를 지우지 못했습니다: {}", target);
        }
    }

    /** 파일 앞부분으로 실제 형식 판단 */
    static String detect(byte[] h, int n) {
        if (n >= 8 && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G') return "png";
        if (n >= 3 && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) return "jpg";
        if (n >= 12 && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P') return "webp";
        return null;
    }

    private static String extension(String name) {
        if (name == null) return "";
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase();
    }
}
