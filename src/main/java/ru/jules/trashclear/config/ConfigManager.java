package ru.jules.trashclear.config;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.FileConfiguration;
import ru.jules.trashclear.TrashClear;
import ru.jules.trashclear.util.TimeUtil;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

public class ConfigManager {
    private final TrashClear plugin;
    private long intervalSeconds;
    private List<Long> warningSeconds;
    private int maxItemsPerBackup;
    private List<String> ignoredWorlds;
    private final Map<String, String> messages = new HashMap<>();

    public ConfigManager(TrashClear plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        this.intervalSeconds = TimeUtil.parseToSeconds(config.getString("interval", "5m"));
        this.warningSeconds = config.getStringList("warnings").stream()
                .map(TimeUtil::parseToSeconds)
                .sorted((a, b) -> Long.compare(b, a)) // Descending order
                .collect(Collectors.toList());
        this.maxItemsPerBackup = config.getInt("max-items-per-backup", 540);
        this.ignoredWorlds = config.getStringList("ignored-worlds");

        if (config.getConfigurationSection("messages") != null) {
            for (String key : config.getConfigurationSection("messages").getKeys(false)) {
                messages.put(key, config.getString("messages." + key));
            }
        }
    }

    public Component getMessage(String key, Tag... tags) {
        String msg = messages.getOrDefault(key, "Missing message: " + key);
        if (key.equals("prefix")) return MiniMessage.miniMessage().deserialize(msg);

        String prefix = messages.getOrDefault("prefix", "");
        String fullMsg = prefix + msg;

        for (Tag tag : tags) {
            fullMsg = fullMsg.replace("<" + tag.key + ">", tag.value);
        }

        return MiniMessage.miniMessage().deserialize(fullMsg);
    }

    public record Tag(String key, String value) {}

    public long getIntervalSeconds() { return intervalSeconds; }
    public List<Long> getWarningSeconds() { return warningSeconds; }
    public int getMaxItemsPerBackup() { return maxItemsPerBackup; }
    public List<String> getIgnoredWorlds() { return ignoredWorlds; }
}
