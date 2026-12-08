package com.example.unmyeong.service;

import com.example.unmyeong.domain.TarotCard;
import com.example.unmyeong.dto.AdminCardListView;
import com.example.unmyeong.dto.TarotCardForm;
import com.example.unmyeong.exception.NotFoundException;
import com.example.unmyeong.repository.TarotCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 관리자 타로 카드 관리 (CLAUDE.md 규칙 6)
 *  - 필수: 해석·이미지·키워드 수정 (이름도 함께)
 *  - 선택: 카드 추가
 *  - 제외: 카드 삭제 (지난 타로 기록이 카드를 가리키고 있어서 지우면 기록이 깨진다)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminTarotService {

    public static final int PAGE_SIZE = 6;
    private static final int SHORT = 30;

    private final TarotCardRepository tarotCardRepository;
    private final ImageStorageService imageStorageService;

    /** 목록 (이름 검색, 6장씩). editingId 카드는 줄 색을 바꾼다 */
    public AdminCardListView list(String q, int page, Long editingId) {
        String keyword = q == null ? "" : q.trim();
        List<TarotCard> cards = tarotCardRepository.findAllByOrderByNumberAsc().stream()
                .filter(c -> keyword.isEmpty() || c.getName().contains(keyword))
                .toList();

        int totalPages = Math.max(1, (cards.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int current = Math.min(Math.max(page, 1), totalPages);
        int from = Math.min((current - 1) * PAGE_SIZE, cards.size());
        int to = Math.min(current * PAGE_SIZE, cards.size());

        List<AdminCardListView.Row> rows = new ArrayList<>();
        for (TarotCard c : cards.subList(from, to)) {
            rows.add(AdminCardListView.Row.builder()
                    .id(c.getId())
                    .roman(c.getRoman())
                    .name(c.getName())
                    .uprightShort(shorten(c.getUprightMeaning()))
                    .reversedShort(shorten(c.getReversedMeaning()))
                    .uprightEmpty(isBlank(c.getUprightMeaning()))
                    .reversedEmpty(isBlank(c.getReversedMeaning()))
                    .editing(c.getId().equals(editingId))
                    .editUrl(url(keyword, current, "edit=" + c.getId()))
                    .hasImage(c.getImagePath() != null)
                    .build());
        }

        List<Map<String, Object>> pages = new ArrayList<>();
        for (int i = 1; i <= totalPages; i++) {
            pages.add(Map.of("number", i, "url", url(keyword, i, null), "current", i == current));
        }
        String summary = cards.isEmpty()
                ? (keyword.isEmpty() ? "등록된 카드가 없어요" : "‘" + keyword + "’ 검색 결과가 없어요")
                : (keyword.isEmpty() ? "전체 " : "검색 결과 ") + cards.size() + "장 · " + PAGE_SIZE + "장씩 · " + (from + 1) + "–" + to + " 표시";

        return AdminCardListView.builder()
                .rows(rows)
                .summary(summary)
                .pages(pages)
                .prevUrl(current > 1 ? url(keyword, current - 1, null) : null)
                .nextUrl(current < totalPages ? url(keyword, current + 1, null) : null)
                .q(keyword)
                .page(current)
                .empty(cards.isEmpty())
                .build();
    }

    public TarotCard get(Long id) {
        return tarotCardRepository.findById(id).orElseThrow(() -> new NotFoundException("카드 없음: " + id));
    }

    /** 수정 화면에 채울 값 */
    public TarotCardForm formOf(TarotCard card) {
        TarotCardForm form = new TarotCardForm();
        form.setName(card.getName());
        form.setKeywords(card.getKeywords());
        form.setUprightMeaning(card.getUprightMeaning());
        form.setReversedMeaning(card.getReversedMeaning());
        return form;
    }

    /**
     * 카드 수정. 이미지를 새로 올렸으면 바꾸고, "기본 그림으로" 체크면 지운다.
     * @throws com.example.unmyeong.exception.InvalidImageException 이미지가 아니거나 2MB 초과
     */
    @Transactional
    public TarotCard update(Long id, TarotCardForm form, MultipartFile image) {
        TarotCard card = get(id);
        String newImage = hasFile(image) ? imageStorageService.saveTarotImage(image) : null; // 검사에 실패하면 여기서 멈춘다
        card.update(form.getName(), form.getKeywords(), form.getUprightMeaning(), form.getReversedMeaning());
        if (newImage != null) {
            imageStorageService.deleteIfStored(card.getImagePath());
            card.changeImage(newImage);
        } else if (form.getResetChecked()) {
            imageStorageService.deleteIfStored(card.getImagePath());
            card.changeImage(null);
        }
        return card;
    }

    /** 카드 추가 (선택 기능). 번호는 지금 가장 큰 번호 + 1 */
    @Transactional
    public TarotCard create(TarotCardForm form, MultipartFile image) {
        String newImage = hasFile(image) ? imageStorageService.saveTarotImage(image) : null;
        TarotCard card = TarotCard.create(nextNumber(), form.getName(), form.getKeywords(),
                form.getUprightMeaning(), form.getReversedMeaning());
        card.changeImage(newImage);
        return tarotCardRepository.save(card);
    }

    public int nextNumber() {
        return tarotCardRepository.findAllByOrderByNumberAsc().stream()
                .mapToInt(TarotCard::getNumber).max().orElse(-1) + 1;
    }

    static String url(String q, int page, String extra) {
        StringBuilder sb = new StringBuilder("/admin/tarot?page=").append(page);
        if (q != null && !q.isEmpty()) sb.append("&q=").append(URLEncoder.encode(q, StandardCharsets.UTF_8));
        if (extra != null) sb.append("&").append(extra);
        return sb.toString();
    }

    static String shorten(String s) {
        if (isBlank(s)) return "";
        return s.length() <= SHORT ? s : s.substring(0, SHORT) + "…";
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static boolean hasFile(MultipartFile f) {
        return f != null && !f.isEmpty();
    }
}
