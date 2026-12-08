package com.example.unmyeong.service.fortune;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI 가 쓴 글 → 화면에 넣을 HTML.
 *
 * 안전 규칙: AI 의 글은 "믿을 수 없는 입력"으로 본다.
 *  1. 먼저 모든 글자를 HTML 이스케이프한다 (<script> 같은 것이 와도 글자로만 보인다)
 *  2. 그다음에 허용한 두 가지만 태그로 바꾼다: 빈 줄 → 문단(<p>), **굵게** → <strong>
 * 그래서 템플릿에서 {{{bodyHtml}}} (이스케이프 없이 출력)로 써도 안전하다.
 */
public final class FortuneText {

    private static final Pattern BOLD = Pattern.compile("\\*\\*(.+?)\\*\\*");
    /** "올해의 한마디: …" / "**올해의 한마디:** …" 등 */
    private static final Pattern HANMADI_LINE = Pattern.compile(
            "^[*\\s>]*" + FortunePrompt.HANMADI + "[*\\s]*[:：][*\\s]*(.+?)[*\\s]*$");

    private FortuneText() {
    }

    /** @param bodyHtml 본문 HTML, @param hanmadi 총운의 "올해의 한마디" (없으면 null) */
    public record Parsed(String bodyHtml, String hanmadi) {
    }

    public static Parsed parse(String raw) {
        String hanmadi = null;
        List<String> lines = new ArrayList<>();
        for (String line : raw.replace("\r\n", "\n").split("\n", -1)) {
            String trimmed = line.strip();
            Matcher m = HANMADI_LINE.matcher(trimmed);
            if (hanmadi == null && m.matches()) {
                hanmadi = m.group(1).replace("**", "").strip();
                continue;
            }
            if (trimmed.startsWith("#") || trimmed.equals("---")) continue; // 지시를 어기고 제목·구분선을 넣었을 때
            lines.add(trimmed);
        }

        StringBuilder html = new StringBuilder();
        for (String paragraph : String.join("\n", lines).split("\n\\s*\n")) {
            String p = paragraph.strip();
            if (p.isEmpty()) continue;
            String safe = BOLD.matcher(escape(p)).replaceAll("<strong>$1</strong>").replace("\n", "<br>");
            html.append("<p>").append(safe).append("</p>");
        }
        return new Parsed(html.toString(), hanmadi);
    }

    static String escape(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (char c : s.toCharArray()) {
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    /** 모델 ID → 화면 이름 ("claude-opus-5-5" → "Claude Opus 5.5"). 모르는 ID 는 그대로 */
    public static String modelLabel(String modelId) {
        Matcher m = Pattern.compile("claude-([a-z]+)-(\\d+)-(\\d+)").matcher(modelId);
        if (!m.matches()) return modelId;
        String family = m.group(1);
        return "Claude " + Character.toUpperCase(family.charAt(0)) + family.substring(1) + " " + m.group(2) + "." + m.group(3);
    }
}
