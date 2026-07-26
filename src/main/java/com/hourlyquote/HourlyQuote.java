package com.hourlyquote;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class HourlyQuote extends JavaPlugin {

    private QuoteManager quoteManager;
    private WikiQuoteDownloader wikiQuoteDownloader;
    private BukkitRunnable quoteTask;

    @Override
    public void onEnable() {
        quoteManager = new QuoteManager(this);
        wikiQuoteDownloader = new WikiQuoteDownloader(this, quoteManager);

        HourlyQuoteCommand command = new HourlyQuoteCommand(this, quoteManager, wikiQuoteDownloader);
        getCommand("hourlyquote").setExecutor(command);
        getCommand("hourlyquote").setTabCompleter(command);

        quoteManager.loadQuotes();
        startQuoteTask();

        getLogger().info("HourlyQuote has been enabled!");
    }

    @Override
    public void onDisable() {
        if (quoteTask != null) {
            quoteTask.cancel();
        }
        getLogger().info("HourlyQuote has been disabled!");
    }

    public void startQuoteTask() {
        if (quoteTask != null) {
            quoteTask.cancel();
        }
        long seconds = quoteManager.getCooldownSeconds();
        long ticks = seconds * 20L;
        quoteTask = new BukkitRunnable() {
            @Override
            public void run() {
                sendQuotesToAllPlayers();
            }
        };
        quoteTask.runTaskTimer(this, ticks, ticks);
    }

    private void sendQuotesToAllPlayers() {
        Quote quote = quoteManager.getRandomQuote();
        if (quote == null) {
            getLogger().warning("No quotes loaded!");
            return;
        }

        for (Player player : getServer().getOnlinePlayers()) {
            player.sendMessage(quote.messagecontent);
        }
    }
}
