package ru.jules.trashclear.gui;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import ru.jules.trashclear.TrashClear;

public class GUIListener implements Listener {
    private final TrashClear plugin;

    public GUIListener(TrashClear plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof BackupGUI gui)) return;

        event.setCancelled(true);
        Player player = (Player) event.getWhoClicked();
        int slot = event.getRawSlot();

        if (slot >= 0 && slot < 45) {
            ItemStack item = event.getCurrentItem();
            if (item != null && item.getType() != Material.AIR) {
                // Try to give item to player
                if (gui.getBackup().getItems().contains(item)) {
                    gui.getBackup().removeItem(item);
                    player.getInventory().addItem(item).values().forEach(remaining ->
                        player.getWorld().dropItem(player.getLocation(), remaining));
                    gui.update();
                } else {
                    // Item already taken or changed? Refresh GUI
                    gui.update();
                }
            }
        } else if (slot == 45) {
            gui.prevPage();
        } else if (slot == 53) {
            gui.nextPage();
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof BackupGUI) {
            event.setCancelled(true);
        }
    }
}
