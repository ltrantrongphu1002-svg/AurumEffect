package com.aurum.effect;

import com.aurum.armor.ArmorSet;
import com.aurum.config.EffectConfig;
import com.aurum.effects.AurumEffects;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityVelocityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Alternating, low-lifetime dust footsteps for a complete Aurum armor set. */
public final class WalkListener implements Listener {
    private static final Vector UP = new Vector(0, 1, 0);
    private final AurumEffects plugin;
    private final Map<UUID, TrailState> states = new HashMap<>();

    public WalkListener(AurumEffects plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (event instanceof PlayerTeleportEvent) return;
        if (event.getTo() == null) return;

        Player player = event.getPlayer();
        if (player.isInsideVehicle() || player.isDead() || player.isInvisible()
                || player.getGameMode() == org.bukkit.GameMode.SPECTATOR
                || EffectVisibility.hasTrueVanishMetadata(player)) return;

        TrailState state = states.computeIfAbsent(player.getUniqueId(), ignored -> new TrailState());
        long now = System.nanoTime();
        if (now < state.ignoreUntilNanos) return;

        Location from = event.getFrom();
        Location to = event.getTo();
        if (!player.isOnGround()) {
            state.airborne = true;
            state.peakY = Math.max(state.peakY, to.getY());
            return;
        }

        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        if (dx * dx + dz * dz < 0.0009) {
            if (state.airborne) {
                double fallHeight = state.peakY - to.getY();
                if (fallHeight >= 2.2) {
                    ArmorSet landedSet = ArmorSet.detect(player.getEquipment());
                    if (landedSet != null && plugin.getEffectConfig().trailEnabled()
                            && plugin.getPreferences().trailEnabled(player.getUniqueId())) {
                        spawnLanding(player, landedSet, plugin.getEffectConfig());
                    }
                }
                state.airborne = false;
                state.peakY = Double.NEGATIVE_INFINITY;
            }
            return;
        }

        EffectConfig config = plugin.getEffectConfig();
        if (!config.trailEnabled() || !plugin.getPreferences().trailEnabled(player.getUniqueId())) return;
        ArmorSet set = ArmorSet.detect(player.getEquipment());
        if (set == null) return;

        long cooldownNanos = config.trailCooldownTicks() * 50_000_000L;
        if (now - state.lastTrailNanos < cooldownNanos) return;

        Location foot = footLocation(player, state.nextLeftFoot);
        spawnTrail(player, set, foot, config, player.isSprinting() ? 1.05f : 0.78f);
        state.nextLeftFoot = !state.nextLeftFoot;
        state.lastTrailNanos = now;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVelocity(EntityVelocityEvent event) {
        if (event.getEntity() instanceof Player player) ignore(player, 8);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        ignore(event.getPlayer(), 12);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        states.remove(event.getPlayer().getUniqueId());
    }

    private void ignore(Player player, int ticks) {
        TrailState state = states.computeIfAbsent(player.getUniqueId(), ignored -> new TrailState());
        state.ignoreUntilNanos = System.nanoTime() + ticks * 50_000_000L;
        state.lastTrailNanos = System.nanoTime();
    }

    private Location footLocation(Player player, boolean left) {
        Location body = player.getLocation();
        double yaw = Math.toRadians(body.getYaw());
        Vector forward = new Vector(-Math.sin(yaw), 0, Math.cos(yaw));
        Vector right = UP.clone().crossProduct(forward).normalize();
        double side = left ? -0.115 : 0.115;
        return body.clone().add(right.multiply(side)).add(forward.multiply(-0.08))
                .add(0, 0.035, 0);
    }

    private void spawnTrail(Player wearer, ArmorSet set, Location location,
                            EffectConfig config, float size) {
        List<Player> viewers = EffectVisibility.viewers(wearer, config.viewDistance());
        if (viewers.isEmpty()) return;
        World world = wearer.getWorld();
        EffectConfig.Rgb rgb = set == ArmorSet.OVERWORLD
                ? config.overworldHighlight() : config.netherHighlight();
        Particle.DustOptions dust = new Particle.DustOptions(
                Color.fromRGB(rgb.red(), rgb.green(), rgb.blue()), size);
        world.spawnParticle(Particle.DUST, viewers, wearer,
                location.getX(), location.getY(), location.getZ(), 1,
                0.015, 0.005, 0.015, 0.0, dust, false);
    }

    private void spawnLanding(Player wearer, ArmorSet set, EffectConfig config) {
        Location location = wearer.getLocation().add(0, 0.04, 0);
        List<Player> viewers = EffectVisibility.viewers(wearer, config.viewDistance());
        if (viewers.isEmpty()) return;
        EffectConfig.Rgb rgb = set == ArmorSet.OVERWORLD
                ? config.overworldBase() : config.netherHighlight();
        Particle.DustOptions dust = new Particle.DustOptions(
                Color.fromRGB(rgb.red(), rgb.green(), rgb.blue()), 1.15f);
        wearer.getWorld().spawnParticle(Particle.DUST, viewers, wearer,
                location.getX(), location.getY(), location.getZ(), 4,
                0.14, 0.015, 0.14, 0.0, dust, false);
    }

    private static final class TrailState {
        private long lastTrailNanos;
        private long ignoreUntilNanos;
        private boolean nextLeftFoot = true;
        private boolean airborne;
        private double peakY = Double.NEGATIVE_INFINITY;
    }
}
