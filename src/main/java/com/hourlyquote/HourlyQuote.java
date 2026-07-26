package com.hourlyquote;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class HourlyQuote extends JavaPlugin {

    private List<String> quotes = new ArrayList<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadQuotes();
        startHourlyTask();
        getLogger().info("HourlyQuote has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("HourlyQuote has been disabled!");
    }

    private void loadQuotes() {
        quotes.clear();
        File quotesFile = new File(getDataFolder(), "quotes.txt");

        if (!quotesFile.exists()) {
            getDataFolder().mkdirs();
            saveResource("quotes.txt", false);
        }

        try (BufferedReader reader = Files.newBufferedReader(quotesFile.toPath(), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    quotes.add(trimmed);
                }
            }
        } catch (IOException e) {
            getLogger().severe("Failed to load quotes.txt: " + e.getMessage());
        }

        getLogger().info("Loaded " + quotes.size() + " quotes.");
    }

    private void startHourlyTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                sendQuotesToAllPlayers();
            }
        }.runTaskTimer(this, 20L * 60 * 60, 20L * 60 * 60);
    }

    private void sendQuotesToAllPlayers() {
        if (quotes.isEmpty()) {
            getLogger().warning("No quotes loaded! Add quotes to plugins/HourlyQuote/quotes.txt");
            return;
        }

        for (Player player : getServer().getOnlinePlayers()) {
            String randomQuote = quotes.get(ThreadLocalRandom.current().nextInt(quotes.size()));
            player.sendMessage(randomQuote);
        }
    }
}
