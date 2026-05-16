package ru.jules.trashclear.model;

import org.bukkit.inventory.ItemStack;
import java.util.ArrayList;
import java.util.List;

public class TrashBackup {
    private final List<ItemStack> items;
    private final long timestamp;

    public TrashBackup(List<ItemStack> items) {
        this.items = new ArrayList<>(items);
        this.timestamp = System.currentTimeMillis();
    }

    public List<ItemStack> getItems() {
        return items;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void removeItem(ItemStack item) {
        items.remove(item);
    }
}
