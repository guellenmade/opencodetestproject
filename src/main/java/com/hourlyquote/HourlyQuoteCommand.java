package com.hourlyquote;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class HourlyQuoteCommand implements CommandExecutor, TabCompleter {

    private final HourlyQuote plugin;
    private final QuoteManager quoteManager;
    private final WikiQuoteDownloader wikiQuoteDownloader;
    private final List<String> supportedLanguages = Arrays.asList(
            "en", "de", "fr", "es", "it", "pt", "ja", "zh",
            "ru", "pl", "nl", "sv", "ar", "uk", "cs", "fi",
            "no", "da", "hu", "ro", "tr", "ko", "id", "th"
    );

    public HourlyQuoteCommand(HourlyQuote plugin, QuoteManager quoteManager, WikiQuoteDownloader wikiQuoteDownloader) {
        this.plugin = plugin;
        this.quoteManager = quoteManager;
        this.wikiQuoteDownloader = wikiQuoteDownloader;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("hourlyquote.admin")) {
            sender.sendMessage("§cYou don't have permission to use this command.");
            return true;
        }

        if (args.length < 1) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "lang":
                return handleLangCommand(sender, args);
            case "reload":
                return handleReloadCommand(sender);
            case "status":
                return handleStatusCommand(sender);
            case "quotedownload":
                return handleDownloadCommand(sender, args);
            case "quote":
                return handleQuoteCommand(sender, args);
            case "cooldown":
                return handleCooldownCommand(sender, args);
            default:
                sendHelp(sender);
                return true;
        }
    }

    private boolean handleLangCommand(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /hourlyquote lang <language|none>");
            sender.sendMessage("§7Current language: §f" + quoteManager.getLanguage());
            sender.sendMessage("§7Supported languages: " + String.join(", ", supportedLanguages));
            return true;
        }

        String language = args[1].toLowerCase();

        if (!language.equals("none") && !supportedLanguages.contains(language)) {
            sender.sendMessage("§cUnknown language: " + language);
            sender.sendMessage("§7Supported languages: " + String.join(", ", supportedLanguages));
            return true;
        }

        if (!language.equals("none")) {
            File wikiFile = new File(plugin.getDataFolder(), "wikiquotes_" + language + ".json");
            if (!wikiFile.exists()) {
                sender.sendMessage("§cNo quotes downloaded for language: " + language);
                sender.sendMessage("§7Use /hourlyquote quotedownload " + language + " first.");
                return true;
            }
        }

        quoteManager.setLanguage(language);
        sender.sendMessage("§aLanguage set to: §f" + language);
        sender.sendMessage("§aLoaded " + quoteManager.getQuoteCount() + " quotes.");

        return true;
    }

    private boolean handleReloadCommand(CommandSender sender) {
        quoteManager.loadQuotes();
        sender.sendMessage("§aReloaded " + quoteManager.getQuoteCount() + " quotes.");
        return true;
    }

    private boolean handleQuoteCommand(CommandSender sender, String[] args) {
        if (quoteManager.getQuoteCount() == 0) {
            sender.sendMessage("§cNo quotes loaded!");
            return true;
        }

        Quote quote;
        if (args.length >= 2) {
            try {
                int id = Integer.parseInt(args[1]);
                quote = quoteManager.getQuoteById(id);
                if (quote == null) {
                    sender.sendMessage("§cNo quote found with ID: " + id);
                    return true;
                }
            } catch (NumberFormatException e) {
                sender.sendMessage("§cInvalid ID. Usage: /hourlyquote quote [id]");
                return true;
            }
        } else {
            quote = quoteManager.getRandomQuote();
        }

        for (Player player : plugin.getServer().getOnlinePlayers()) {
            player.sendMessage(quote.messagecontent);
        }
        return true;
    }

    private boolean handleCooldownCommand(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /hourlyquote cooldown <seconds>");
            sender.sendMessage("§7Current cooldown: §f" + quoteManager.getCooldownSeconds() + "s");
            return true;
        }

        try {
            long seconds = Long.parseLong(args[1]);
            if (seconds < 10) {
                sender.sendMessage("§cCooldown must be at least 10 seconds.");
                return true;
            }
            quoteManager.setCooldownSeconds(seconds);
            plugin.startQuoteTask();
            sender.sendMessage("§aCooldown set to " + seconds + " seconds. Task restarted.");
        } catch (NumberFormatException e) {
            sender.sendMessage("§cInvalid number. Usage: /hourlyquote cooldown <seconds>");
        }
        return true;
    }

    private boolean handleStatusCommand(CommandSender sender) {
        sender.sendMessage("§6=== HourlyQuote Status ===");
        sender.sendMessage("§7Language: §f" + quoteManager.getLanguage());
        sender.sendMessage("§7Cooldown: §f" + quoteManager.getCooldownSeconds() + "s");
        sender.sendMessage("§7Loaded quotes: §f" + quoteManager.getQuoteCount());

        File quotesFile = new File(plugin.getDataFolder(), "quotes.json");
        sender.sendMessage("§7quotes.json: §f" + (quotesFile.exists() ? "exists" : "not found"));

        for (String lang : supportedLanguages) {
            File wikiFile = new File(plugin.getDataFolder(), "wikiquotes_" + lang + ".json");
            if (wikiFile.exists()) {
                sender.sendMessage("§7wikiquotes_" + lang + ".json: §fexists");
            }
        }

        return true;
    }

    private boolean handleDownloadCommand(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /hourlyquote quotedownload <language>");
            sender.sendMessage("§7Supported languages: " + String.join(", ", supportedLanguages));
            return true;
        }

        String language = args[1].toLowerCase();

        if (!supportedLanguages.contains(language)) {
            sender.sendMessage("§cUnknown language: " + language);
            sender.sendMessage("§7Supported languages: " + String.join(", ", supportedLanguages));
            return true;
        }

        wikiQuoteDownloader.downloadQuotes(language, sender);
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6=== HourlyQuote Commands ===");
        sender.sendMessage("§f/hourlyquote quote [id] §7- Show a random or specific quote");
        sender.sendMessage("§f/hourlyquote cooldown <seconds> §7- Set the cooldown between quotes");
        sender.sendMessage("§f/hourlyquote lang <language|none> §7- Set plugin language");
        sender.sendMessage("§f/hourlyquote quotedownload <language> §7- Download WikiQuote quotes");
        sender.sendMessage("§f/hourlyquote reload §7- Reload quotes");
        sender.sendMessage("§f/hourlyquote status §7- Show plugin status");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("hourlyquote.admin")) {
            return new ArrayList<>();
        }

        if (args.length == 1) {
            return Arrays.asList("quote", "cooldown", "lang", "reload", "status", "quotedownload").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            String subCommand = args[0].toLowerCase();
            if (subCommand.equals("lang")) {
                List<String> langs = new ArrayList<>(supportedLanguages);
                langs.add("none");
                String prefix = args[1].toLowerCase();
                return langs.stream()
                        .filter(lang -> lang.startsWith(prefix))
                        .collect(Collectors.toList());
            }
            if (subCommand.equals("quotedownload")) {
                String prefix = args[1].toLowerCase();
                return supportedLanguages.stream()
                        .filter(lang -> lang.startsWith(prefix))
                        .collect(Collectors.toList());
            }
        }

        return new ArrayList<>();
    }
}
