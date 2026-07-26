package com.hourlyquote;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class QuoteManager {

    private final JavaPlugin plugin;
    private final Gson gson;
    private final List<Quote> quotes = new ArrayList<>();
    private String language = "none";
    private long cooldownSeconds = 3600;

    public QuoteManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        loadConfig();
    }

    public void loadQuotes() {
        quotes.clear();

        if (language.equals("none")) {
            loadFromFile(new File(plugin.getDataFolder(), "quotes.json"));
        } else {
            loadFromFile(new File(plugin.getDataFolder(), "wikiquotes_" + language + ".json"));
            loadFromFile(new File(plugin.getDataFolder(), "quotes.json"));
        }

        plugin.getLogger().info("Loaded " + quotes.size() + " quotes for language: " + language);
    }

    private void loadFromFile(File file) {
        if (!file.exists()) {
            if (file.getName().equals("quotes.json")) {
                plugin.getDataFolder().mkdirs();
                plugin.saveResource("quotes.json", false);
            } else {
                plugin.getLogger().warning("Quote file not found: " + file.getName());
                return;
            }
        }

        try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            Type listType = new TypeToken<List<Quote>>(){}.getType();
            List<Quote> loaded = gson.fromJson(reader, listType);
            if (loaded != null) {
                for (Quote quote : loaded) {
                    if (quote.messagecontent != null && !quote.messagecontent.trim().isEmpty()) {
                        quotes.add(quote);
                    }
                }
            }
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to load " + file.getName() + ": " + e.getMessage());
        }
    }

    public void saveWikiQuotes(String lang, List<Quote> newQuotes) {
        File file = new File(plugin.getDataFolder(), "wikiquotes_" + lang + ".json");
        plugin.getDataFolder().mkdirs();

        try (Writer writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            gson.toJson(newQuotes, writer);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save wikiquotes_" + lang + ".json: " + e.getMessage());
        }
    }

    public Quote getRandomQuote() {
        if (quotes.isEmpty()) {
            return null;
        }
        return quotes.get(ThreadLocalRandom.current().nextInt(quotes.size()));
    }

    public void setLanguage(String lang) {
        this.language = lang;
        saveConfig();
        loadQuotes();
    }

    public String getLanguage() {
        return language;
    }

    public long getCooldownSeconds() {
        return cooldownSeconds;
    }

    public void setCooldownSeconds(long seconds) {
        this.cooldownSeconds = seconds;
        saveConfig();
    }

    public int getQuoteCount() {
        return quotes.size();
    }

    public Quote getQuoteById(int id) {
        for (Quote quote : quotes) {
            if (quote.messageid == id) {
                return quote;
            }
        }
        return null;
    }

    private void loadConfig() {
        File configFile = new File(plugin.getDataFolder(), "config.json");
        if (configFile.exists()) {
            try (Reader reader = Files.newBufferedReader(configFile.toPath(), StandardCharsets.UTF_8)) {
                PluginConfig config = gson.fromJson(reader, PluginConfig.class);
                if (config != null && config.language != null) {
                    this.language = config.language;
                }
                if (config != null && config.cooldownSeconds > 0) {
                    this.cooldownSeconds = config.cooldownSeconds;
                }
            } catch (IOException e) {
                plugin.getLogger().warning("Failed to load config.json: " + e.getMessage());
            }
        }
    }

    public void saveConfig() {
        plugin.getDataFolder().mkdirs();
        File configFile = new File(plugin.getDataFolder(), "config.json");
        PluginConfig config = new PluginConfig();
        config.language = this.language;
        config.cooldownSeconds = this.cooldownSeconds;

        try (Writer writer = Files.newBufferedWriter(configFile.toPath(), StandardCharsets.UTF_8)) {
            gson.toJson(config, writer);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save config.json: " + e.getMessage());
        }
    }

    public static class PluginConfig {
        public String language = "none";
        public long cooldownSeconds = 3600;
    }
}
