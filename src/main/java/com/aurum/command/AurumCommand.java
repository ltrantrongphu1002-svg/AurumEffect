package com.aurum.command;

import com.aurum.config.SelfWingMode;
import com.aurum.effects.AurumEffects;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AurumCommand implements CommandExecutor, TabCompleter {
    private final AurumEffects plugin;

    public AurumCommand(AurumEffects plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("aurum.admin")) {
                sender.sendMessage("§cBạn không có quyền aurum.admin.");
                return true;
            }
            plugin.reloadSettings();
            sender.sendMessage("§aĐã tải lại config.yml và khởi động lại lịch hiệu ứng.");
            return true;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("toggle")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Lệnh này chỉ dành cho người chơi.");
                return true;
            }
            if (!player.hasPermission("aurum.use")) {
                player.sendMessage("§cBạn không có quyền aurum.use.");
                return true;
            }
            toggle(player, args[1]);
            return true;
        }

        if ((args.length == 1 || args.length == 2) && args[0].equalsIgnoreCase("selfwings")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Lệnh này chỉ dành cho người chơi.");
                return true;
            }
            if (!player.hasPermission("aurum.use")) {
                player.sendMessage("§cBạn không có quyền aurum.use.");
                return true;
            }
            SelfWingMode mode = args.length == 1
                    ? plugin.getPreferences().selfWingMode(player.getUniqueId()).next()
                    : parseMode(args[1]);
            if (mode == null) {
                player.sendMessage("§eCách dùng: /aurum selfwings [full|reduced|hidden]");
                return true;
            }
            plugin.getPreferences().setSelfWingMode(player.getUniqueId(), mode);
            player.sendMessage("§aChế độ cánh của riêng bạn: §f" + mode.name().toLowerCase(Locale.ROOT));
            return true;
        }

        sender.sendMessage("§6AurumEffects §7| §e/aurum toggle wings|trail");
        sender.sendMessage("§6AurumEffects §7| §e/aurum selfwings [full|reduced|hidden]");
        sender.sendMessage("§6AurumEffects §7| §e/aurum reload");
        return true;
    }

    private void toggle(Player player, String effect) {
        switch (effect.toLowerCase(Locale.ROOT)) {
            case "wings" -> {
                boolean enabled = !plugin.getPreferences().wingsEnabled(player.getUniqueId());
                plugin.getPreferences().setWingsEnabled(player.getUniqueId(), enabled);
                player.sendMessage("§aCánh: " + (enabled ? "§ađã bật" : "§cđã tắt"));
            }
            case "trail" -> {
                boolean enabled = !plugin.getPreferences().trailEnabled(player.getUniqueId());
                plugin.getPreferences().setTrailEnabled(player.getUniqueId(), enabled);
                player.sendMessage("§aDấu chân: " + (enabled ? "§ađã bật" : "§cđã tắt"));
            }
            default -> player.sendMessage("§eCách dùng: /aurum toggle wings|trail");
        }
    }

    private SelfWingMode parseMode(String text) {
        try {
            return SelfWingMode.valueOf(text.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return matching(List.of("reload", "toggle", "selfwings"), args[0]);
        if (args.length == 2 && args[0].equalsIgnoreCase("toggle")) {
            return matching(List.of("wings", "trail"), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("selfwings")) {
            return matching(List.of("full", "reduced", "hidden"), args[1]);
        }
        return List.of();
    }

    private List<String> matching(List<String> candidates, String prefix) {
        String normalized = prefix.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String candidate : candidates) if (candidate.startsWith(normalized)) result.add(candidate);
        return result;
    }
}
