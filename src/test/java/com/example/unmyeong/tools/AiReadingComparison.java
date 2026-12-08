package com.example.unmyeong.tools;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.example.unmyeong.domain.CalendarType;
import com.example.unmyeong.domain.Sijin;
import com.example.unmyeong.domain.saju.BranchRelation;
import com.example.unmyeong.domain.saju.Cheongan;
import com.example.unmyeong.domain.saju.IljinRelation;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.service.saju.LunarCalendarConverter;
import com.example.unmyeong.service.saju.SajuCalculator;
import com.example.unmyeong.service.saju.SajuReader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI 풀이 비교 도구 (앱 기능이 아니라 개발용).
 * 같은 사주·같은 지시문으로 Claude Opus 5.5 와 Haiku 5.5 의 풀이를 만들어 docs/ai-compare/ 에 저장한다.
 *
 * 실행: .\gradlew.bat compareAi
 *  - 환경 변수 ANTHROPIC_API_KEY 필요 (코드·파일에는 키를 쓰지 않는다)
 *  - 실제 요금이 나간다 (한 번 실행에 대략 수백 원 이하)
 */
public class AiReadingComparison {

    /** 비교할 모델 (모델 ID, 화면 이름, 입력/출력 100만 토큰당 달러 — 2026-11 기준 가격표) */
    private record Model(String id, String label, double inputPerMillion, double outputPerMillion) {
    }

    private static final List<Model> MODELS = List.of(
            new Model("claude-opus-5-5", "Claude Opus 5.5", 4.00, 20.00),
            new Model("claude-haiku-5-5", "Claude Haiku 5.5", 0.10, 0.50));

    private static final double WON_PER_DOLLAR = 1400; // 대략적인 환율 (비용 감 잡기용)
    private static final int TARGET_YEAR = 2027;

    /** 모든 모델에 똑같이 주는 지시문 */
    static final String SYSTEM_PROMPT = """
            너는 한국 대학생들에게 사주를 풀어 주는 작가다. 재미와 자기 성찰을 위한 콘텐츠를 쓴다.

            규칙
            - 아래 [사주 계산 결과]에 적힌 사실만 근거로 쓴다. 결과에 없는 사주 용어(십성, 신살, 용신 등)나 사실을 새로 지어내서 단정하지 않는다.
            - 구체적인 월·날짜를 근거 없이 단정하지 않는다.
            - 건강·돈·시험 결과를 겁주거나 장담하는 표현은 쓰지 않는다.
            - 친근한 존댓말(~해요)로, 대학생 생활(시험 기간, 팀플, 동아리, 알바, 썸·연애, 인턴·취업 준비)에 빗대 구체적으로 쓴다.
            - 각 항목에서 왜 그렇게 보는지 계산 결과의 어떤 부분 때문인지 한 번은 자연스럽게 밝힌다.

            형식 (마크다운, 아래 제목 6개를 이 순서로 정확히 사용)
            ## 2027년 총운
            ## 연애운
            ## 학업·시험운
            ## 취업·진로운
            ## 금전운
            ## 인간관계운
            각 항목은 400~600자. 마지막 줄에 그해를 한 문장으로 요약한 '올해의 한마디'를 쓴다.
            """;

    public static void main(String[] args) throws Exception {

        // 1) 예시 사주 계산: 가상의 대학생 (2004-08-15 양력, 오시, 여)
        SajuCalculator calculator = new SajuCalculator(new LunarCalendarConverter());
        LocalDate birth = LocalDate.of(2004, 8, 15);
        Saju saju = calculator.calculate(birth, CalendarType.SOLAR, Sijin.O);
        String facts = facts(saju, birth);
        // 콘솔은 Windows 에서 한글이 깨질 수 있으므로, 모델에 보낼 내용은 파일로 먼저 남긴다 (키 없이도 확인 가능)
        Path promptFile = Path.of("docs", "ai-compare", "prompt-" + TARGET_YEAR + ".md");
        Files.createDirectories(promptFile.getParent());
        Files.writeString(promptFile, "# 모델에 보내는 내용\n\n## 지시문 (system)\n\n```\n" + SYSTEM_PROMPT
                + "```\n\n## 사주 계산 결과 (user)\n\n```\n" + facts + "```\n", StandardCharsets.UTF_8);
        System.out.println("prompt file: " + promptFile.toAbsolutePath());

        // 키가 없으면 여기서 멈춘다 (위의 사주 계산 결과는 키 없이도 확인할 수 있다)
        if (System.getenv("ANTHROPIC_API_KEY") == null || System.getenv("ANTHROPIC_API_KEY").isBlank()) {
            System.err.println("""

                    ================================================================
                     환경 변수 ANTHROPIC_API_KEY 가 없습니다.
                     Windows "계정의 환경 변수 편집"에서 추가한 뒤,
                     새 PowerShell 창에서 .\\gradlew.bat --stop 후 다시 실행해 주세요.
                    ================================================================
                    """);
            System.exit(1);
        }

        // 2) 두 모델에 같은 요청
        AnthropicClient client = AnthropicOkHttpClient.fromEnv();
        StringBuilder report = new StringBuilder();
        List<String> summaryRows = new ArrayList<>();
        StringBuilder bodies = new StringBuilder();

        for (Model model : MODELS) {
            System.out.println("\n→ " + model.label() + " 요청 중… (Opus 는 수십 초 걸릴 수 있어요)");
            long start = System.nanoTime();
            try {
                Message response = client.messages().create(MessageCreateParams.builder()
                        .model(model.id())
                        .maxTokens(16000L)
                        .system(SYSTEM_PROMPT)
                        .outputConfig(OutputConfig.builder().effort(OutputConfig.Effort.MEDIUM).build())
                        .addUserMessage(facts)
                        .build());
                double seconds = (System.nanoTime() - start) / 1e9;

                String text = response.content().stream()
                        .flatMap(block -> block.text().stream())
                        .map(t -> t.text())
                        .collect(Collectors.joining("\n"));
                long in = response.usage().inputTokens();
                long out = response.usage().outputTokens(); // 생각(thinking) 토큰도 출력 요금에 포함된다
                double dollars = in / 1e6 * model.inputPerMillion() + out / 1e6 * model.outputPerMillion();
                String stop = response.stopReason().map(Object::toString).orElse("?");

                summaryRows.add(String.format("| %s | %.1f초 | %,d | %,d | 약 %,.0f원 | %,d자 | %s |",
                        model.label(), seconds, in, out, dollars * WON_PER_DOLLAR, text.length(), stop));
                bodies.append("\n---\n\n# ").append(model.label()).append("\n\n").append(text).append("\n");
                System.out.printf("  완료: %.1f초, 출력 %,d토큰, 약 %,.0f원%n", seconds, out, dollars * WON_PER_DOLLAR);
            } catch (Exception e) {
                summaryRows.add("| " + model.label() + " | 실패 | - | - | - | - | " + e.getClass().getSimpleName() + " |");
                bodies.append("\n---\n\n# ").append(model.label()).append("\n\n실패: ").append(e.getMessage()).append("\n");
                System.out.println("  실패: " + e.getMessage());
            }
        }

        // 3) 결과 파일
        report.append("# AI 사주 풀이 비교 (").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append(")\n\n")
                .append("같은 사주, 같은 지시문, 같은 effort(medium)로 두 모델에 요청한 결과입니다.\n\n")
                .append("| 모델 | 걸린 시간 | 입력 토큰 | 출력 토큰 | 대략 비용 | 글자 수 | 끝난 이유 |\n")
                .append("|---|---|---|---|---|---|---|\n")
                .append(String.join("\n", summaryRows)).append("\n\n")
                .append("비용은 2026-11 가격표와 1달러 ≈ ").append((int) WON_PER_DOLLAR).append("원으로 계산한 대략값입니다.\n\n")
                .append("<details><summary>모델에 보낸 사주 계산 결과</summary>\n\n```\n").append(facts).append("\n```\n</details>\n\n")
                .append("<details><summary>모델에 보낸 지시문</summary>\n\n```\n").append(SYSTEM_PROMPT).append("```\n</details>\n")
                .append(bodies);

        Path out = Path.of("docs", "ai-compare", "compare-" + TARGET_YEAR + ".md");
        Files.createDirectories(out.getParent());
        Files.writeString(out, report.toString(), StandardCharsets.UTF_8);
        System.out.println("\n결과 파일: " + out.toAbsolutePath());
    }

    /** 모델에 넘길 "사주 계산 결과" (우리 서버가 계산한 사실만) */
    static String facts(Saju saju, LocalDate birth) {
        Pillar year = SajuCalculator.yearPillar(TARGET_YEAR);
        Cheongan me = saju.dayMaster();
        Map<Ohaeng, Integer> counts = saju.ohaengCounts();
        String countText = counts.entrySet().stream()
                .map(e -> e.getKey().getKorean() + "(" + e.getKey().getHanja() + ") " + e.getValue())
                .collect(Collectors.joining(", "));
        List<Ohaeng> missing = SajuReader.missing(saju);
        String yearFill = year.stem().getOhaeng() == year.branch().getOhaeng()
                ? year.stem().getOhaeng().getKorean() : year.stem().getOhaeng().getKorean() + "·" + year.branch().getOhaeng().getKorean();

        return """
                [사주 계산 결과]
                - 성별: 여 / 생년월일: %s (양력) / 태어난 시: 오시(11:30~13:29)
                - 원국 (년·월·일·시): %s %s %s %s
                - 일간(나를 나타내는 글자): %s (%s의 %s)
                - 오행 분포 (8글자): %s
                - 없는 오행: %s
                - 가장 강한 오행: %s
                - %d년 세운(그해의 기둥): %s — 오행 %s
                - %d년 세운 천간 %s 와 내 일간 %s 의 관계: %s
                - %d년 세운 지지 %s 와 내 일지 %s 의 관계: %s
                - %d년 세운이 원국에 없는 오행을 채워 주는가: %s
                """.formatted(
                birth, saju.year(), saju.month(), saju.day(), saju.hour(),
                me.getHanja(), me.isYang() ? "양" : "음", me.getOhaeng().getKorean() + "(" + me.getOhaeng().getHanja() + ")",
                countText,
                missing.isEmpty() ? "없음" : missing.stream().map(o -> o.getKorean() + "(" + o.getHanja() + ")").collect(Collectors.joining(", ")),
                SajuReader.strongest(saju).map(o -> o.getKorean() + "(" + o.getHanja() + ")").orElse("두드러진 오행 없음 (3글자 이상인 오행 없음)"),
                TARGET_YEAR, year, yearFill,
                TARGET_YEAR, year.stem().getHanja(), me.getHanja(), relationText(IljinRelation.of(year.stem().getOhaeng(), me.getOhaeng())),
                TARGET_YEAR, year.branch().getHanja(), saju.day().branch().getHanja(), BranchRelation.of(year.branch(), saju.day().branch()).getLabel(),
                TARGET_YEAR, fills(missing, year));
    }

    private static String fills(List<Ohaeng> missing, Pillar year) {
        List<String> filled = new ArrayList<>();
        if (missing.contains(year.stem().getOhaeng())) filled.add(year.stem().getOhaeng().getKorean());
        if (missing.contains(year.branch().getOhaeng()) && !filled.contains(year.branch().getOhaeng().getKorean())) {
            filled.add(year.branch().getOhaeng().getKorean());
        }
        return filled.isEmpty() ? "아니오" : "예 (" + String.join("·", filled) + ")";
    }

    private static String relationText(IljinRelation r) {
        return switch (r) {
            case SAME -> "같은 오행 (비견·겁재 계열: 나와 같은 기운)";
            case RESOURCE -> "그해가 나를 생해 줌 (인성 계열: 도움·배움)";
            case OUTPUT -> "내가 그해를 생해 줌 (식상 계열: 표현·결과물)";
            case WEALTH -> "내가 그해를 극함 (재성 계열: 성과·돈·현실)";
            case OFFICER -> "그해가 나를 극함 (관성 계열: 규칙·책임·평가)";
        };
    }
}
