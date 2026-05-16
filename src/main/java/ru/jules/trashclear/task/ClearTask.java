package ru.jules.trashclear.task;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import ru.jules.trashclear.TrashClear;
import ru.jules.trashclear.config.ConfigManager;
import ru.jules.trashclear.util.TimeUtil;

import java.util.ArrayList;
import java.util.List;

public class ClearTask extends BukkitRunnable {
    private final TrashClear plugin;
    private long remainingSeconds;

    public ClearTask(TrashClear plugin) {
        this.plugin = plugin;
        this.remainingSeconds = plugin.getConfigManager().getIntervalSeconds();
    }

    @Override
    public void run() {
        if (remainingSeconds <= 0) {
            performClear();
            remainingSeconds = plugin.getConfigManager().getIntervalSeconds();
            return;
        }

        checkWarnings();
        remainingSeconds--;
    }

    private void checkWarnings() {
        if (plugin.getConfigManager().getWarningSeconds().contains(remainingSeconds)) {
            Bukkit.broadcast(plugin.getConfigManager().getMessage("warning",
                    new ConfigManager.Tag("time", TimeUtil.formatTime(remainingSeconds))));
        }
    }

    public void forceClear() {
        performClear();
        resetTimer();
    }

    public void resetTimer() {
        remainingSeconds = plugin.getConfigManager().getIntervalSeconds();
    }

    private void performClear() {
        List<ItemStack> collectedItems = new ArrayList<>();
        int maxItems = plugin.getConfigManager().getMaxItemsPerBackup();
        List<String> ignoredWorlds = plugin.getConfigManager().getIgnoredWorlds();

        int totalRemoved = 0;
        for (World world : Bukkit.getWorlds()) {
            if (ignoredWorlds.contains(world.getName())) continue;

            for (Item itemEntity : world.getEntitiesByClass(Item.class)) {
                if (collectedItems.size() < maxItems) {
                    collectedItems.add(itemEntity.getItemStack().clone());
                }
                itemEntity.remove();
                totalRemoved++;
            }
        }

        if (!collectedItems.isEmpty()) {
            plugin.getTrashManager().addBackup(collectedItems);
        }

        Bukkit.broadcast(plugin.getConfigManager().getMessage("cleared",
                new ConfigManager.Tag("count", String.valueOf(totalRemoved))));
    }
}
