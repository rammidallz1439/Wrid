package com.wrid.app;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** Optional online spelling and grammar checking through LanguageTool's public API. */
public final class GrammarCheckService {
    private static final String ENDPOINT = "https://api.languagetool.org/v2/check";
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(12)).build();

    private GrammarCheckService() { }

    public record Issue(int offset, int length, String message, String original, List<String> suggestions) {
        @Override public String toString() {
            String suggestion = suggestions.isEmpty() ? "No suggestion" : String.join(", ", suggestions.subList(0, Math.min(3, suggestions.size())));
            return message + "\nText: “" + original + "”\nSuggestions: " + suggestion;
        }
    }

    public static List<Issue> check(String text, String language) throws Exception {
        if (text == null || text.isBlank()) return List.of();
        if (text.length() > 20000) throw new IllegalArgumentException("Please check a selection or chapter section under 20,000 characters.");
        String form = "text=" + URLEncoder.encode(text, StandardCharsets.UTF_8)
                + "&language=" + URLEncoder.encode(language == null || language.isBlank() ? "en-GB" : language, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder(URI.create(ENDPOINT))
                .timeout(Duration.ofSeconds(35))
                .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(form, StandardCharsets.UTF_8)).build();
        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) throw new IllegalStateException("The grammar service returned HTTP " + response.statusCode() + ".");
        JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
        JsonArray matches = root.getAsJsonArray("matches");
        List<Issue> issues = new ArrayList<>();
        for (JsonElement element : matches) {
            JsonObject match = element.getAsJsonObject();
            int offset = match.get("offset").getAsInt();
            int length = match.get("length").getAsInt();
            if (offset < 0 || length < 0 || offset + length > text.length()) continue;
            String message = match.has("message") ? match.get("message").getAsString() : "Writing suggestion";
            List<String> suggestions = new ArrayList<>();
            JsonArray replacements = match.getAsJsonArray("replacements");
            if (replacements != null) for (JsonElement replacement : replacements) {
                if (suggestions.size() == 5) break;
                String value = replacement.getAsJsonObject().get("value").getAsString();
                if (!value.isBlank()) suggestions.add(value);
            }
            issues.add(new Issue(offset, length, message, text.substring(offset, offset + length), List.copyOf(suggestions)));
        }
        return List.copyOf(issues);
    }
}
