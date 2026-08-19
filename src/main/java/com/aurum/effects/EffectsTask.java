package com.aurum.effects;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

/**
 * Chi con giu lai hieu ung CANH khi mac du 4 mon giap cung bo.
 * Da bo han vong tron duoi chan va vong tron quanh tay theo yeu cau.
 */
public class EffectsTask extends BukkitRunnable {

    @Override
    public void run() {
        for (Player player : org.bukkit.Bukkit.getOnlinePlayers()) {
            handleFullSet(player);
        }
    }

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
            spawnWings(player, Particle.END_ROD);
        } else if (netherSet) {
            spawnWings(player, Particle.SOUL_FIRE_FLAME);
        }
    }

    /**
     * Canh dang QUAT nhieu long vu, moi long vu hoi CONG len o dau
     * (giong long chim that hon la duong thang cung).
     * So luong hat gio han vua phai de khong che tam nhin nguoi choi.
     */
    private void spawnWings(Player player, Particle particle) {
        Location loc = player.getLocation();
        Vector right = AurumUtil.getRightVector(loc);
        Vector up = new Vector(0, 1, 0);
        Location shoulder = AurumUtil.behind(loc, 0.25).add(0, 1.3, 0);

        int feathers = 4;       // so long vu moi ben canh
        int segments = 3;       // so diem tren moi long vu (it de khong roi mat)

        for (int side = -1; side <= 1; side += 2) { // -1 = trai, 1 = phai
            for (int f = 0; f < feathers; f++) {
                // Toa dan goc tu gan than ra ngoai, xoe len tren
                double angleDeg = -8 + (f * 20); // -8, 12, 32, 52 do
                double angle = Math.toRadians(angleDeg);

                Vector dir = right.clone().multiply(side * Math.cos(angle))
                        .add(up.clone().multiply(Math.sin(angle)));
                dir.normalize();

                double featherLength = 0.55 + (f * 0.2);

                for (int s = 1; s <= segments; s++) {
                    double t = s / (double) segments;
                    // Cong nhe len tren o cuoi long vu (t^2) cho tu nhien hon duong thang
                    double curveLift = 0.12 * (t * t);

                    Location point = shoulder.clone()
                            .add(dir.clone().multiply(featherLength * t))
                            .add(0, curveLift, 0);
                    player.getWorld().spawnParticle(particle, point, 1, 0, 0, 0, 0);
                }
            }
        }
    }
}
