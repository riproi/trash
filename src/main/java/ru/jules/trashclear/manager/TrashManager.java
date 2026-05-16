package ru.jules.trashclear.manager;

import org.bukkit.inventory.ItemStack;
import ru.jules.trashclear.model.TrashBackup;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

public class TrashManager {
    private final LinkedList<TrashBackup> history = new LinkedList<>();
    private static final int MAX_HISTORY = 3;

    public void addBackup(List<ItemStack> items) {
        if (history.size() >= MAX_HISTORY) {
            history.removeLast();
        }
        history.addFirst(new TrashBackup(items));
    }

    public List<TrashBackup> getHistory() {
        return history;
    }

    public Optional<TrashBackup> getBackup(int index) {
        if (index < 1 || index > history.size()) {
            return Optional.empty();
        }
        return Optional.of(history.get(index - 1));
    }

    public void clearBackup(int index) {
        if (index >= 1 && index <= history.size()) {
            history.get(index - 1).getItems().clear();
        }
    }
}
