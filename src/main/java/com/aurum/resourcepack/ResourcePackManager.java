package com.aurum.resourcepack;

import com.aurum.AurumEffects;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/** Sends the optional Aurum skin pack and exposes a safe, server-wide ready gate. */
public final class ResourcePackManager implements Listener {
    private static final Pattern SHA1 = Pattern.compile("[0-9a-f]{40}");

    private final AurumEffects plugin;
    private boolean enabled;
    private boolean required;
    private String url = "";
    private String sha1 = "";
    private String prompt = "AurumEffects: load the custom armor skins and 3D wings.";

    public ResourcePackManager(AurumEffects plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
    }

    public void reloadAndSend() {
        FileConfiguration config = plugin.getConfig();
        enabled = config.getBoolean("resource-pack.enabled", false);
        required = config.getBoolean("resource-pack.required", false);
        url = config.getString("resource-pack.url", "").trim();
        sha1 = config.getString("resource-pack.sha1", "").trim().toLowerCase(Locale.ROOT);
        prompt = config.getString("resource-pack.prompt",
                "AurumEffects: load the custom armor skins and 3D wings.");

        if (enabled && (!url.startsWith("https://") || !SHA1.matcher(sha1).matches())) {
            plugin.getLogger().warning("Resource pack is enabled, but its HTTPS URL or SHA-1 is invalid. "
                    + "Automatic skin download is disabled; particle wings remain available.");
            enabled = false;
        }

        if (enabled) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                send(player);
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        send(event.getPlayer());
    }

    /**
     * Equipment metadata is broadcast to every viewer. Do not switch armor
     * models until all online clients can render the referenced equipment IDs.
     */
    public boolean isReadyForAllOnlinePlayers() {
        if (!enabled || Bukkit.getOnlinePlayers().isEmpty()) return false;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.isOnline() || !player.hasResourcePack()) return false;
        }
        return true;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isRequired() {
        return required;
    }

    private void send(Player player) {
        if (!enabled || player == null) return;

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline() || !enabled) return;
            try {
                Component message = prompt == null || prompt.isBlank()
                        ? null : Component.text(prompt);
                player.setResourcePack(url, sha1, required, message);
            } catch (IllegalArgumentException exception) {
                plugin.getLogger().warning("Could not send Aurum resource pack to "
                        + player.getName() + ": " + exception.getMessage());
            }
        }, 20L);
    }
}
