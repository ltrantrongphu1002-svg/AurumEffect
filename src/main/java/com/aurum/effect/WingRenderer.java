package com.aurum.effect;

import com.aurum.armor.ArmorSet;
import com.aurum.config.EffectConfig;
import com.aurum.config.SelfWingMode;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

final class WingRenderer {
    private static final Vector UP = new Vector(0, 1, 0);

    void render(Player wearer, ArmorSet set, long tick, EffectConfig config,
                SelfWingMode selfMode, boolean resourcePackEnabled) {
        if (!EffectVisibility.eligibleWearer(wearer) || wearer.isGliding()
                || wearer.isSleeping() || wearer.isInsideVehicle()) return;

        List<Player> allViewers = EffectVisibility.viewers(wearer, config.viewDistance());
        if (allViewers.isEmpty()) return;

        Location body = wearer.getLocation();
        double yaw = Math.toRadians(body.getYaw());
        Vector forward = new Vector(-Math.sin(yaw), 0, Math.cos(yaw));
        Vector right = UP.clone().crossProduct(forward).normalize();
        Vector back = forward.clone().multiply(-1);

        boolean sprinting = wearer.isSprinting();
        double flapSpeed = sprinting ? config.runFlapSpeed() : config.idleFlapSpeed();
        double amplitude = sprinting ? 0.34 : 0.20;
        double flap = Math.sin(tick * flapSpeed) * amplitude;

        double size = config.wingScale();
        double lateralScale = 1.0;
        double shoulderHeight = 1.37;
        if (wearer.isSneaking()) {
            shoulderHeight = 1.17;
            size *= 0.92;
            lateralScale *= 0.88;
        }
        if (wearer.isSwimming()) {
            shoulderHeight = 1.05;
            size *= 0.82;
            lateralScale *= 0.58;
        }

        Location shoulder = body.clone().add(back.clone().multiply(0.27))
                .add(0, shoulderHeight, 0);
        List<WingGeometry.Point> points = WingGeometry.points();
        int pairCount = points.size() / 2;
        int pairBudget = Math.max(1, config.maxParticlesPerPlayer() / 2);
        int budgetStride = (int) Math.ceil(pairCount / (double) pairBudget);
        int densityStride = (int) Math.ceil(1.0 / Math.min(1.0, config.featherDensity()));
        int stride = Math.max(1, Math.max(budgetStride, densityStride));
        int emitted = 0;

        for (int pair = 0; pair < pairCount && emitted + 1 < config.maxParticlesPerPlayer(); pair += stride) {
            for (int side = 0; side < 2 && emitted < config.maxParticlesPerPlayer(); side++) {
                int index = pair * 2 + side;
                WingGeometry.Point point = points.get(index);
                List<Player> recipients = recipientsForPoint(allViewers, wearer, selfMode,
                        config, index, resourcePackEnabled);
                if (recipients.isEmpty()) continue;

                double rotatedY = point.y() * Math.cos(flap) - point.z() * Math.sin(flap);
                double rotatedZ = point.y() * Math.sin(flap) + point.z() * Math.cos(flap);
                Vector offset = right.clone().multiply(point.x() * size * lateralScale)
                        .add(UP.clone().multiply(rotatedY * size))
                        .add(back.clone().multiply(rotatedZ * size));
                Location particleLocation = shoulder.clone().add(offset);

                spawnPoint(wearer, set, point, particleLocation, recipients, config);
                emitted++;
            }
        }
    }

    private List<Player> recipientsForPoint(List<Player> viewers, Player wearer,
                                             SelfWingMode selfMode, EffectConfig config,
                                             int pointIndex, boolean resourcePackEnabled) {
        List<Player> recipients = new ArrayList<>(viewers.size());
        for (Player viewer : viewers) {
            // Accepted clients see 3D wings; keep particles for the wearer as a subtle
            // first-person fallback and for viewers who have not loaded the pack.
            if (resourcePackEnabled && !viewer.equals(wearer) && viewer.hasResourcePack()) continue;

            double distanceSquared = viewer.getLocation().distanceSquared(wearer.getLocation());
            if (distanceSquared > config.viewDistance() * config.viewDistance()) continue;
            if (viewer.equals(wearer)) {
                double density = selfMode.density(config.selfWingDensity());
                if (density <= 0.0) continue;
                int selfStride = Math.max(1, (int) Math.ceil(1.0 / density));
                if ((pointIndex / 2) % selfStride != 0) continue;
            } else if (distanceSquared > 20 * 20 && (pointIndex / 2) % 2 != 0) {
                continue;
            } else if (distanceSquared > 12 * 12 && (pointIndex / 2) % 3 == 1) {
                continue;
            }
            recipients.add(viewer);
        }
        return recipients;
    }

    private void spawnPoint(Player wearer, ArmorSet set, WingGeometry.Point point,
                            Location location, List<Player> recipients, EffectConfig config) {
        World world = wearer.getWorld();
        if (set == ArmorSet.OVERWORLD) {
            Color base = color(config.overworldBase());
            Color highlight = color(config.overworldHighlight());
            if (point.layer() == 0) {
                Particle.DustTransition transition = new Particle.DustTransition(
                        base, highlight, point.accent() ? 1.05f : 0.82f);
                world.spawnParticle(Particle.DUST_COLOR_TRANSITION, recipients, wearer,
                        location.getX(), location.getY(), location.getZ(), 1,
                        0, 0, 0, 0.0, transition, false);
            } else if (point.accent()) {
                world.spawnParticle(Particle.END_ROD, recipients, wearer,
                        location.getX(), location.getY(), location.getZ(), 1,
                        0, 0, 0, 0.0, null, false);
            } else {
                Color tone = point.layer() == 1 ? highlight : base;
                Particle.DustOptions dust = new Particle.DustOptions(tone, 0.78f);
                world.spawnParticle(Particle.DUST, recipients, wearer,
                        location.getX(), location.getY(), location.getZ(), 1,
                        0, 0, 0, 0.0, dust, false);
            }
        } else {
            Color dark = color(config.netherBase());
            Color ember = color(config.netherHighlight());
            if (point.accent()) {
                Particle.DustOptions soulGlow = new Particle.DustOptions(color(config.netherEmber()), 0.9f);
                world.spawnParticle(Particle.DUST, recipients, wearer,
                        location.getX(), location.getY(), location.getZ(), 1,
                        0, 0, 0, 0.0, soulGlow, false);
                world.spawnParticle(Particle.SOUL_FIRE_FLAME, recipients, wearer,
                        location.getX(), location.getY(), location.getZ(), 1,
                        0, 0, 0, 0.0, null, false);
            } else if (point.layer() == 0) {
                Particle.DustTransition transition = new Particle.DustTransition(
                        dark, ember, 0.92f);
                world.spawnParticle(Particle.DUST_COLOR_TRANSITION, recipients, wearer,
                        location.getX(), location.getY(), location.getZ(), 1,
                        0, 0, 0, 0.0, transition, false);
            } else {
                Color tone = point.layer() == 1 ? ember : dark;
                Particle.DustOptions dust = new Particle.DustOptions(tone, 0.88f);
                world.spawnParticle(Particle.DUST, recipients, wearer,
                        location.getX(), location.getY(), location.getZ(), 1,
                        0, 0, 0, 0.0, dust, false);
            }
        }
    }

    private Color color(EffectConfig.Rgb rgb) {
        return Color.fromRGB(rgb.red(), rgb.green(), rgb.blue());
    }
}
