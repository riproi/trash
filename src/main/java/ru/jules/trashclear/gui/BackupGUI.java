package ru.jules.trashclear.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import ru.jules.trashclear.TrashClear;
import ru.jules.trashclear.config.ConfigManager;
import ru.jules.trashclear.model.TrashBackup;

import java.util.List;

public class BackupGUI implements InventoryHolder {
    private final TrashClear plugin;
    private final TrashBackup backup;
    private final int backupIndex;
    private int page;
    private final Inventory inventory;

    private static final int ITEMS_PER_PAGE = 45;

    public BackupGUI(TrashClear plugin, TrashBackup backup, int backupIndex, int page) {
        this.plugin = plugin;
        this.backup = backup;
        this.backupIndex = backupIndex;
        this.page = page;

        Component title = plugin.getConfigManager().getMessage("gui-title",
                new ConfigManager.Tag("index", String.valueOf(backupIndex)),
                new ConfigManager.Tag("page", String.valueOf(page + 1)));

        this.inventory = Bukkit.createInventory(this, 54, title);
        update();
    }

    public void update() {
        inventory.clear();
        List<ItemStack> items = backup.getItems();
        int totalPages = (int) Math.ceil((double) items.size() / ITEMS_PER_PAGE);
        if (totalPages == 0) totalPages = 1;

        int start = page * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, items.size());

        for (int i = start; i < end; i++) {
            inventory.setItem(i - start, items.get(i));
        }

        // Navigation bar
        ItemStack grayPane = createItem(Material.GRAY_STAINED_GLASS_PANE, Component.empty());
        for (int i = 45; i < 54; i++) {
            inventory.setItem(i, grayPane);
        }

        if (page > 0) {
            inventory.setItem(45, createItem(Material.LIME_STAINED_GLASS_PANE,
                    plugin.getConfigManager().getMessage("gui-back")));
        }

        inventory.setItem(49, createItem(Material.BOOK,
                plugin.getConfigManager().getMessage("gui-page-info",
                        new ConfigManager.Tag("current", String.valueOf(page + 1)),
                        new ConfigManager.Tag("total", String.valueOf(totalPages)))));

        if (end < items.size()) {
            inventory.setItem(53, createItem(Material.LIME_STAINED_GLASS_PANE,
                    plugin.getConfigManager().getMessage("gui-next")));
        }
    }

    private ItemStack createItem(Material material, Component name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }

    public void nextPage() {
        page++;
        update();
    }

    public void prevPage() {
        if (page > 0) {
            page--;
            update();
        }
    }

    public TrashBackup getBackup() { return backup; }
    public int getPage() { return page; }
    public int getBackupIndex() { return backupIndex; }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
