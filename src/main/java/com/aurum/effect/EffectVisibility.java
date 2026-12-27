package com.aurum.effect;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

final class EffectVisibility {
    private EffectVisibility() {}

    static boolean eligibleWearer(Player player) {
        if (!player.isOnline() || player.isDead() || player.isInvisible()
                || player.getGameMode() == GameMode.SPECTATOR) return false;
        return !hasTrueVanishMetadata(player);
    }

    static List<Player> viewers(Player wearer, double maxDistance) {
        double limitSquared = maxDistance * maxDistance;
        List<Player> result = new ArrayList<>();
        for (Player viewer : wearer.getWorld().getPlayers()) {
            if (!viewer.isOnline() || !viewer.canSee(wearer)) continue;
            if (viewer.getLocation().distanceSquared(wearer.getLocation()) > limitSquared) continue;
            result.add(viewer);
        }
        return result;
    }

    static boolean hasTrueVanishMetadata(Player player) {
        // Common metadata flags used by vanish integrations. canSee() remains the
        // authoritative per-viewer check, because not every vanish plugin uses metadata.
        for (String key : List.of("vanished", "vanish", "essentials.vanished")) {
            if (player.hasMetadata(key)
                    && player.getMetadata(key).stream().anyMatch(value -> value.asBoolean())) {
                return true;
            }
        }
        return false;
    }
}
