package com.aurum.effects;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EntityEquipment;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Hieu ung hat rai duoi chan khi nguoi choi DI BO (chi khi dang mac
 * du bo giap Aurum). Co throttle de tranh spam qua nhieu hat.
 */
public class WalkListener implements Listener {

    private final Map<UUID, Long> lastSpawn = new HashMap<>();
    private static final long COOLDOWN_MS = 120;

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() == null) return;

        double dx = event.getTo().getX() - event.getFrom().getX();
        double dz = event.getTo().getZ() - event.getFrom().getZ();
        double horizontalMove = Math.sqrt(dx * dx + dz * dz);
        if (horizontalMove < 0.02) return; // dung yen thi bo qua

        Player player = event.getPlayer();
        if (!player.isOnGround()) return;

        long now = System.currentTimeMillis();
        Long last = lastSpawn.get(player.getUniqueId());
        if (last != null && (now - last) < COOLDOWN_MS) return;

        EntityEquipment eq = player.getEquipment();
        if (eq == null) return;

        int helmet = AurumUtil.getCMD(eq.getHelmet());
        int chest = AurumUtil.getCMD(eq.getChestplate());
        int legs = AurumUtil.getCMD(eq.getLeggings());
        int boots = AurumUtil.getCMD(eq.getBoots());

        boolean overworldSet = helmet == AurumCMD.OW_HELMET && chest == AurumCMD.OW_CHESTPLATE
                && legs == AurumCMD.OW_LEGGINGS && boots == AurumCMD.OW_BOOTS;
        boolean netherSet = helmet == AurumCMD.NT_HELMET && chest == AurumCMD.NT_CHESTPLATE
                && legs == AurumCMD.NT_LEGGINGS && boots == AurumCMD.NT_BOOTS;

        if (!overworldSet && !netherSet) return;

        Location feet = player.getLocation().add(0, 0.05, 0);

        if (overworldSet) {
            player.getWorld().spawnParticle(Particle.END_ROD, feet, 2, 0.15, 0.02, 0.15, 0);
        } else {
            player.getWorld().spawnParticle(Particle.FLAME, feet, 2, 0.15, 0.02, 0.15, 0);
            player.getWorld().spawnParticle(Particle.SMOKE, feet, 1, 0.1, 0.02, 0.1, 0);
        }

        lastSpawn.put(player.getUniqueId(), now);
    }
}
