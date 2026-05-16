package ru.jules.trashclear;

import org.bukkit.plugin.java.JavaPlugin;

import ru.jules.trashclear.command.TrashCommand;
import ru.jules.trashclear.config.ConfigManager;
import ru.jules.trashclear.gui.GUIListener;
import ru.jules.trashclear.manager.TrashManager;
import ru.jules.trashclear.task.ClearTask;

public class TrashClear extends JavaPlugin {
    private ConfigManager configManager;
    private TrashManager trashManager;
    private ClearTask clearTask;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.trashManager = new TrashManager();

        this.clearTask = new ClearTask(this);
        this.clearTask.runTaskTimer(this, 20L, 20L);

        getCommand("trash").setExecutor(new TrashCommand(this));
        getServer().getPluginManager().registerEvents(new GUIListener(this), this);

        getLogger().info("TrashClear enabled!");
    }

    @Override
    public void onDisable() {
        if (clearTask != null) {
            clearTask.cancel();
        }
        getLogger().info("TrashClear disabled!");
    }

    public ConfigManager getConfigManager() { return configManager; }
    public TrashManager getTrashManager() { return trashManager; }
    public ClearTask getClearTask() { return clearTask; }
}
