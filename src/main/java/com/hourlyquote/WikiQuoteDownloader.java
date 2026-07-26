package com.hourlyquote;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class WikiQuoteDownloader {

    private final JavaPlugin plugin;
    private final Gson gson;
    private final HttpClient httpClient;
    private final QuoteManager quoteManager;

    private static final int MAX_PAGES = 50;
    private static final int QUOTES_PER_PAGE = 20;

    public WikiQuoteDownloader(JavaPlugin plugin, QuoteManager quoteManager) {
        this.plugin = plugin;
        this.gson = new Gson();
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.quoteManager = quoteManager;
    }

    public void downloadQuotes(String language, org.bukkit.command.CommandSender sender) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                sender.sendMessage("§e[HourlyQuote] Downloading quotes for language: " + language + "...");

                List<String> pageTitles = getRandomPages(language, MAX_PAGES);
                sender.sendMessage("§e[HourlyQuote] Found " + pageTitles.size() + " pages to process...");

                List<Quote> allQuotes = new ArrayList<>();
                int processed = 0;

                for (String title : pageTitles) {
                    List<Quote> pageQuotes = getQuotesFromPage(language, title);
                    allQuotes.addAll(pageQuotes);
                    processed++;

                    if (processed % 10 == 0) {
                        sender.sendMessage("§e[HourlyQuote] Processed " + processed + "/" + pageTitles.size() + " pages...");
                    }

                    Thread.sleep(300);
                }

                for (int i = 0; i < allQuotes.size(); i++) {
                    allQuotes.get(i).messageid = i + 1;
                }

                quoteManager.saveWikiQuotes(language, allQuotes);

                sender.sendMessage("§a[HourlyQuote] Successfully downloaded " + allQuotes.size() + " quotes for " + language + "!");
                sender.sendMessage("§a[HourlyQuote] Saved to wikiquotes_" + language + ".json");

            } catch (Exception e) {
                plugin.getLogger().severe("Failed to download quotes: " + e.getMessage());
                sender.sendMessage("§c[HourlyQuote] Failed to download quotes: " + e.getMessage());
            }
        });
    }

    private List<String> getRandomPages(String language, int limit) throws Exception {
        String url = "https://" + language + ".wikiquote.org/w/api.php"
                + "?action=query&list=random"
                + "&rnlimit=" + limit
                + "&rnnamespace=0"
                + "&format=json"
                + "&utf8=1";

        String response = makeRequest(url);
        JsonObject json = gson.fromJson(response, JsonObject.class);

        List<String> titles = new ArrayList<>();
        if (json.has("query")) {
            JsonObject query = json.getAsJsonObject("query");
            if (query.has("random")) {
                JsonArray random = query.getAsJsonArray("random");
                for (JsonElement element : random) {
                    JsonObject page = element.getAsJsonObject();
                    if (page.has("title")) {
                        titles.add(page.get("title").getAsString());
                    }
                }
            }
        }

        return titles;
    }

    private List<Quote> getQuotesFromPage(String language, String pageTitle) throws Exception {
        String encodedTitle = java.net.URLEncoder.encode(pageTitle, "UTF-8");
        String url = "https://" + language + ".wikiquote.org/w/api.php"
                + "?action=parse"
                + "&page=" + encodedTitle
                + "&prop=wikitext"
                + "&format=json"
                + "&utf8=1";

        String response = makeRequest(url);
        JsonObject json = gson.fromJson(response, JsonObject.class);

        List<Quote> quotes = new ArrayList<>();

        if (json.has("parse")) {
            JsonObject parse = json.getAsJsonObject("parse");
            if (parse.has("wikitext")) {
                JsonObject wikitext = parse.getAsJsonObject("wikitext");
                if (wikitext.has("*")) {
                    String content = wikitext.get("*").getAsString();
                    quotes = parseQuotesFromWikitext(content, pageTitle);
                }
            }
        }

        return quotes;
    }

    private List<Quote> parseQuotesFromWikitext(String wikitext, String source) {
        List<Quote> quotes = new ArrayList<>();
        String[] lines = wikitext.split("\n");

        boolean inQuotesSection = false;

        for (String line : lines) {
            String trimmed = line.trim();

            if (trimmed.matches("(?i)==\\s*(quotes|sourced|citations?|zitate|citas?|citationi?|tsite)\\s*==")) {
                inQuotesSection = true;
                continue;
            }

            if (trimmed.startsWith("==") && !trimmed.startsWith("===") && inQuotesSection) {
                inQuotesSection = false;
                continue;
            }

            if (inQuotesSection) {
                if (trimmed.startsWith("* ") && !trimmed.startsWith("** ")) {
                    String quoteText = trimmed.substring(2);

                    quoteText = cleanWikiMarkup(quoteText);

                    if (quoteText.length() > 10 && quoteText.length() < 500) {
                        Quote quote = new Quote(0, quoteText + "\n— " + source);
                        quotes.add(quote);
                    }
                }
            }

            if (quotes.size() >= QUOTES_PER_PAGE) {
                break;
            }
        }

        return quotes;
    }

    private String cleanWikiMarkup(String text) {
        text = text.replaceAll("\\[\\[([^\\]|]*\\|)?([^\\]]*)\\]\\]", "$2");
        text = text.replaceAll("'''?", "");
        text = text.replaceAll("\\[\\d+\\]", "");
        text = text.replaceAll("<ref[^>]*>.*?</ref>", "");
        text = text.replaceAll("<ref[^/]*/?>", "");
        text = text.replaceAll("<[^>]+>", "");
        text = text.replaceAll("&amp;", "&");
        text = text.replaceAll("&lt;", "<");
        text = text.replaceAll("&gt;", ">");
        text = text.replaceAll("&quot;", "\"");
        text = text.replaceAll("&#160;", " ");
        text = text.replaceAll("\\s+", " ").trim();
        return text;
    }

    private String makeRequest(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "HourlyQuote/1.0 (Minecraft Spigot Plugin)")
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 429) {
            Thread.sleep(5000);
            return makeRequest(url);
        }

        if (response.statusCode() != 200) {
            throw new Exception("HTTP " + response.statusCode() + " for " + url);
        }

        return response.body();
    }
}
