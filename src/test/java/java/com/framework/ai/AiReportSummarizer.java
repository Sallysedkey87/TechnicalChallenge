package java.com.framework.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.framework.core.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class AiReportSummarizer {

    private static final Logger log = LogManager.getLogger(AiReportSummarizer.class);
    private static final Path RESULTS_DIR = Paths.get("test-output/allure-results");
    private static final Path OUTPUT_FILE = Paths.get("test-output/ai-summary.md");
    private static final int MAX_DETAILED_RESULTS = 40;
    private static final int MAX_MESSAGE_LENGTH = 500;
    private static final int MAX_TRACE_LENGTH = 800;

    private AiReportSummarizer() {
    }

    public static void summarize() throws IOException, InterruptedException {
        List<TestResult> results = readResults();
        if (results.isEmpty()) {
            writeReport("No Allure results found - nothing to summarize.");
            return;
        }

        String apiKey = System.getenv("ANTHROPIC_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            writeReport(fallbackSummary(results) + "\n\n_AI analysis skipped: ANTHROPIC_API_KEY is not set._");
            log.warn("ANTHROPIC_API_KEY not set; wrote fallback summary without AI analysis");
            return;
        }

        String prompt = buildPrompt(results);
        String summary = callAnthropic(apiKey, prompt);
        writeReport(summary);
    }

    private static List<TestResult> readResults() throws IOException {
        List<TestResult> results = new ArrayList<>();
        if (!Files.isDirectory(RESULTS_DIR)) {
            return results;
        }

        ObjectMapper mapper = new ObjectMapper();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(RESULTS_DIR, "*-result.json")) {
            for (Path file : stream) {
                JsonNode root = mapper.readTree(file.toFile());
                String status = root.path("status").asText("unknown");
                String name = root.path("name").asText(file.getFileName().toString());
                JsonNode details = root.path("statusDetails");
                String message = details.path("message").asText("");
                String trace = details.path("trace").asText("");
                results.add(new TestResult(name, status, truncate(message, MAX_MESSAGE_LENGTH), truncate(trace, MAX_TRACE_LENGTH)));
            }
        }
        return results;
    }

    private static String truncate(String text, int maxLength) {
        return text.length() > maxLength ? text.substring(0, maxLength) + "...[truncated]" : text;
    }

    private static String fallbackSummary(List<TestResult> results) {
        long passed = results.stream().filter(r -> r.status().equals("passed")).count();
        long failed = results.stream().filter(r -> r.status().equals("failed") || r.status().equals("broken")).count();
        long skipped = results.stream().filter(r -> r.status().equals("skipped")).count();
        return "**" + results.size() + " tests** - " + passed + " passed, " + failed + " failed, " + skipped + " skipped.";
    }

    private static String buildPrompt(List<TestResult> results) {
        long passed = results.stream().filter(r -> r.status().equals("passed")).count();
        long failed = results.stream().filter(r -> r.status().equals("failed") || r.status().equals("broken")).count();
        long skipped = results.stream().filter(r -> r.status().equals("skipped")).count();

        StringBuilder sb = new StringBuilder();
        sb.append("You are analyzing the results of a Selenium/TestNG automation run: ")
                .append(results.size()).append(" tests total - ").append(passed).append(" passed, ")
                .append(failed).append(" failed/broken, ").append(skipped).append(" skipped.\n\n")
                .append("Write a short markdown report covering: an overall health summary of the run; ")
                .append("for any failures, likely root-cause clusters and whether each looks like a real ")
                .append("regression vs. an environment/flaky issue; and anything notable about the passing ")
                .append("tests (e.g. consistently slow areas, coverage gaps) if it's inferable from the names below. ")
                .append("If everything passed, keep it brief and just confirm suite health.\n\n");

        List<TestResult> sorted = results.stream()
                .sorted(Comparator.comparing(r -> r.status().equals("passed") ? 1 : 0))
                .toList();

        int limit = Math.min(sorted.size(), MAX_DETAILED_RESULTS);
        for (int i = 0; i < limit; i++) {
            TestResult r = sorted.get(i);
            sb.append("### ").append(r.name()).append(" (").append(r.status()).append(")\n");
            if (!r.message().isBlank()) {
                sb.append("Message: ").append(r.message()).append("\n");
            }
            if (!r.trace().isBlank()) {
                sb.append("Trace: ").append(r.trace()).append("\n");
            }
            sb.append("\n");
        }
        if (sorted.size() > MAX_DETAILED_RESULTS) {
            sb.append("...and ").append(sorted.size() - MAX_DETAILED_RESULTS).append(" more tests omitted for brevity.\n");
        }
        return sb.toString();
    }

    private static String callAnthropic(String apiKey, String prompt) throws IOException, InterruptedException {
        ObjectMapper mapper = new ObjectMapper();
        String model = ConfigReader.get("aiSummary.model", "claude-sonnet-5");

        var messages = mapper.createArrayNode();
        var userMessage = mapper.createObjectNode();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);
        messages.add(userMessage);

        var body = mapper.createObjectNode();
        body.put("model", model);
        body.put("max_tokens", 1024);
        body.set("messages", messages);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.anthropic.com/v1/messages"))
                .timeout(Duration.ofSeconds(60))
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body), StandardCharsets.UTF_8))
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Anthropic API call failed: HTTP " + response.statusCode() + " - " + response.body());
        }

        JsonNode root = mapper.readTree(response.body());
        StringBuilder text = new StringBuilder();
        for (JsonNode block : root.path("content")) {
            if ("text".equals(block.path("type").asText())) {
                text.append(block.path("text").asText());
            }
        }
        return text.toString();
    }

    private static void writeReport(String content) throws IOException {
        Files.createDirectories(OUTPUT_FILE.getParent());
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String report = "# AI Test Report Summary\n\nGenerated: " + timestamp + "\n\n" + content + "\n";
        Files.writeString(OUTPUT_FILE, report, StandardCharsets.UTF_8);
        log.info("AI report summary written to {}", OUTPUT_FILE.toAbsolutePath());
    }

    private record TestResult(String name, String status, String message, String trace) {
    }
}
