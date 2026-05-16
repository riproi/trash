package ru.jules.trashclear.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import ru.jules.trashclear.TrashClear;
import ru.jules.trashclear.config.ConfigManager;
import ru.jules.trashclear.gui.BackupGUI;
import ru.jules.trashclear.model.TrashBackup;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TrashCommand implements CommandExecutor, TabCompleter {
    private final TrashClear plugin;

    public TrashCommand(TrashClear plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sender.sendMessage(plugin.getConfigManager().getMessage("usage"));
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "restore" -> handleRestore(sender, args);
            case "dump" -> handleDump(sender, args);
            case "forceclear" -> handleForceClear(sender);
            case "reload" -> handleReload(sender);
            default -> sender.sendMessage(plugin.getConfigManager().getMessage("usage"));
        }

        return true;
    }

    private void handleRestore(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return;
        if (!player.hasPermission("trash.restore")) {
            player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return;
        }

        int index = 1;
        if (args.length > 1) {
            try {
                index = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage(plugin.getConfigManager().getMessage("backup-not-found"));
                return;
            }
        }

        Optional<TrashBackup> backup = plugin.getTrashManager().getBackup(index);
        if (backup.isPresent()) {
            player.openInventory(new BackupGUI(plugin, backup.get(), index, 0).getInventory());
        } else {
            player.sendMessage(plugin.getConfigManager().getMessage("backup-not-found"));
        }
    }

    private void handleDump(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return;
        if (!player.hasPermission("trash.dump")) {
            player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return;
        }

        int index = 1;
        if (args.length > 1) {
            try {
                index = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage(plugin.getConfigManager().getMessage("backup-not-found"));
                return;
            }
        }

        Optional<TrashBackup> backup = plugin.getTrashManager().getBackup(index);
        if (backup.isPresent()) {
            for (ItemStack item : backup.get().getItems()) {
                if (item != null) {
                    player.getWorld().dropItem(player.getLocation(), item);
                }
            }
            plugin.getTrashManager().clearBackup(index);
            player.sendMessage(plugin.getConfigManager().getMessage("dumped",
                    new ConfigManager.Tag("index", String.valueOf(index))));
        } else {
            player.sendMessage(plugin.getConfigManager().getMessage("backup-not-found"));
        }
    }

    private void handleForceClear(CommandSender sender) {
        if (!sender.hasPermission("trash.admin")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return;
        }

        sender.sendMessage(plugin.getConfigManager().getMessage("force-cleared"));
        plugin.getClearTask().forceClear();
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("trash.admin")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return;
        }
        plugin.getConfigManager().load();
        plugin.getClearTask().resetTimer();
        sender.sendMessage(plugin.getConfigManager().getMessage("reloaded"));
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> subs = new ArrayList<>(List.of("restore", "dump", "forceclear", "reload"));
            return subs.stream().filter(s -> s.startsWith(args[0].toLowerCase())).collect(Collectors.toList());
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("restore") || args[0].equalsIgnoreCase("dump"))) {
            int historySize = plugin.getTrashManager().getHistory().size();
            return IntStream.rangeClosed(1, historySize)
                    .mapToObj(String::valueOf)
                    .filter(s -> s.startsWith(args[1]))
                    .collect(Collectors.toList());
        }
        return List.of();
    }
}
