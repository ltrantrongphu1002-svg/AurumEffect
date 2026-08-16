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
        footRingAngle = (footRingAngle + 10) % 360;
        handRingAngle = (handRingAngle + 22) % 360;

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
            spawnFootRing(player, Particle.END_ROD);
            spawnWings(player, Particle.END_ROD);
        } else if (netherSet) {
            spawnFootRing(player, Particle.SOUL_FIRE_FLAME);
            spawnWings(player, Particle.SOUL_FIRE_FLAME);
        }
    }

    private void spawnFootRing(Player player, Particle particle) {
        Location base = player.getLocation();
        int points = 12;
        for (int i = 0; i < points; i++) {
            double angle = Math.toRadians((i * (360.0 / points)) + footRingAngle);
            double x = Math.cos(angle) * 0.9;
            double z = Math.sin(angle) * 0.9;
            Location point = base.clone().add(x, 0.1, z);
            player.getWorld().spawnParticle(particle, point, 1, 0, 0, 0, 0);
        }
    }

    /**
     * Ve canh dang hinh QUAT (fan) nhieu "long vu" toa ra tu vai,
     * thay vi 1 duong cong don gian.
     */
    private void spawnWings(Player player, Particle particle) {
        Location loc = player.getLocation();
        Vector right = AurumUtil.getRightVector(loc);
        Vector up = new Vector(0, 1, 0);
        Location shoulder = AurumUtil.behind(loc, 0.25).add(0, 1.3, 0);

        int feathers = 4;      // so long vu moi ben canh
        int segments = 3;      // so diem tren moi long vu

        for (int side = -1; side <= 1; side += 2) { // -1 = trai, 1 = phai
            for (int f = 0; f < feathers; f++) {
                // Goc toa dan tu gan than ra ngoai, huong len tren (dang xoe canh)
                double angleDeg = -10 + (f * 18); // -10, 8, 26, 44 do
                double angle = Math.toRadians(angleDeg);

                Vector dir = right.clone().multiply(side * Math.cos(angle))
                        .add(up.clone().multiply(Math.sin(angle)));
                dir.normalize();

                double featherLength = 0.5 + (f * 0.18);

                for (int s = 1; s <= segments; s++) {
                    double t = s / (double) segments;
                    Location point = shoulder.clone().add(dir.clone().multiply(featherLength * t));
                    player.getWorld().spawnParticle(particle, point, 1, 0, 0, 0, 0);
                }
            }
        }
    }

    // ==========================================
    // VONG TRON QUANH TAY KHI CAM DUNG CU/VU KHI AURUM
    // ==========================================
    private void handleHeldTool(Player player) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        int cmd = AurumUtil.getCMD(hand);

        if (AurumCMD.isOverworldTool(cmd)) {
            spawnHandRing(player, Particle.END_ROD);
        } else if (AurumCMD.isNetherTool(cmd)) {
            spawnHandRing(player, Particle.SOUL_FIRE_FLAME);
        }
    }

    /**
     * Vong tron nho, luon quay mat ve phia nguoi choi (tinh theo mat phang
     * right/up thay vi truc X/Y co dinh cua the gioi) -> khong bi lech
     * khi nguoi choi xoay huong nhin.
     */
    private void spawnHandRing(Player player, Particle particle) {
        Location loc = player.getLocation();
        Vector right = AurumUtil.getRightVector(loc);
        Vector up = new Vector(0, 1, 0);

        Location base = AurumUtil.inFront(loc, 0.5).add(0, 1.2, 0);

        int points = 6;
        double radius = 0.2; // thu nho lai (truoc la 0.35)
        for (int i = 0; i < points; i++) {
            double angle = Math.toRadians((i * (360.0 / points)) + handRingAngle);
            Vector offset = right.clone().multiply(Math.cos(angle) * radius)
                    .add(up.clone().multiply(Math.sin(angle) * radius));
            Location point = base.clone().add(offset);
            player.getWorld().spawnParticle(particle, point, 1, 0, 0, 0, 0);
        }
    }
}
