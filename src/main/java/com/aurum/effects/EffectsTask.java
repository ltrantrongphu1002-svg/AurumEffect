package com.aurum.effects;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class EffectsTask extends BukkitRunnable {

    private int footRingAngle = 0;
    private int handRingAngle = 0;

    @Override
    public void run() {
        footRingAngle = (footRingAngle + 12) % 360;
        handRingAngle = (handRingAngle + 25) % 360;

        for (Player player : org.bukkit.Bukkit.getOnlinePlayers()) {
            handleFullSet(player);
            handleHeldTool(player);
        }
    }

    // ==========================================
    // VONG TRON DUOI CHAN + CANH KHI MAC DU 4 MON GIAP CUNG BO
    // ==========================================
    private void handleFullSet(Player player) {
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

        if (overworldSet) {
            spawnFootRing(player, Particle.END_ROD, Particle.GLOW);
            spawnWings(player, Particle.END_ROD, Particle.GLOW);
        } else if (netherSet) {
            spawnFootRing(player, Particle.FLAME, Particle.LAVA);
            spawnWings(player, Particle.FLAME, Particle.LARGE_SMOKE);
        }
    }

    private void spawnFootRing(Player player, Particle mainParticle, Particle accentParticle) {
        Location base = player.getLocation();
        int points = 16;
        for (int i = 0; i < points; i++) {
            double angle = Math.toRadians((i * (360.0 / points)) + footRingAngle);
            double x = Math.cos(angle) * 1.0;
            double z = Math.sin(angle) * 1.0;
            Location point = base.clone().add(x, 0.1, z);
            player.getWorld().spawnParticle(mainParticle, point, 1, 0, 0, 0, 0);
            if (i % 4 == 0) {
                player.getWorld().spawnParticle(accentParticle, point, 1, 0, 0, 0, 0);
            }
        }
    }

    private void spawnWings(Player player, Particle mainParticle, Particle accentParticle) {
        Location eyeLoc = player.getEyeLocation();
        Vector right = AurumUtil.getRightVector(eyeLoc);
        Location backBase = AurumUtil.behind(player.getLocation(), 0.35);

        int pointsPerWing = 7;
        for (int i = 1; i <= pointsPerWing; i++) {
            double spread = i * 0.28;
            double wingRad = Math.toRadians((i - 4) * 15);
            double height = 1.3 + (Math.cos(wingRad) * 0.4);

            Location leftPoint = backBase.clone()
                    .add(right.clone().multiply(-spread))
                    .add(0, height, 0);
            Location rightPoint = backBase.clone()
                    .add(right.clone().multiply(spread))
                    .add(0, height, 0);

            player.getWorld().spawnParticle(mainParticle, leftPoint, 1, 0, 0, 0, 0);
            player.getWorld().spawnParticle(mainParticle, rightPoint, 1, 0, 0, 0, 0);
        }

        Location center = backBase.clone().add(0, 1.5, 0);
        player.getWorld().spawnParticle(accentParticle, center, 2, 0.05, 0.05, 0.05, 0);
    }

    // ==========================================
    // VONG TRON QUANH TAY KHI CAM DUNG CU/VU KHI AURUM
    // ==========================================
    private void handleHeldTool(Player player) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        int cmd = AurumUtil.getCMD(hand);

        if (AurumCMD.isOverworldTool(cmd)) {
            spawnHandRing(player, Particle.END_ROD, Particle.GLOW);
        } else if (AurumCMD.isNetherTool(cmd)) {
            spawnHandRing(player, Particle.FLAME, Particle.SOUL_FIRE_FLAME);
        }
    }

    private void spawnHandRing(Player player, Particle mainParticle, Particle accentParticle) {
        Location base = AurumUtil.inFront(player.getLocation(), 0.6).add(0, 1.1, 0);
        int points = 8;
        for (int i = 0; i < points; i++) {
            double angle = Math.toRadians((i * (360.0 / points)) + handRingAngle);
            double x = Math.cos(angle) * 0.35;
            double y = Math.sin(angle) * 0.35;
            Location point = base.clone().add(x, y, 0);
            player.getWorld().spawnParticle(mainParticle, point, 1, 0, 0, 0, 0);
            if (i % 4 == 0) {
                player.getWorld().spawnParticle(accentParticle, point, 1, 0, 0, 0, 0);
            }
        }
    }
}
