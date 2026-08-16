package com.aurum.effects;

import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

public final class AurumUtil {

    private AurumUtil() {}

    /**
     * Tra ve Custom Model Data cua item, hoac -1 neu khong co / item rong.
     */
    public static int getCMD(ItemStack item) {
        if (item == null || item.getType().isAir()) return -1;
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasCustomModelData()) return -1;
        return meta.getCustomModelData();
    }

    /**
     * Vector huong "phai" cua entity (vuong goc voi huong nhin, nam ngang).
     */
    public static Vector getRightVector(Location loc) {
        Vector direction = loc.getDirection().clone();
        direction.setY(0);
        if (direction.lengthSquared() == 0) direction = new Vector(0, 0, 1);
        direction.normalize();
        return direction.crossProduct(new Vector(0, 1, 0)).normalize();
    }

    /**
     * Vi tri phia sau entity theo huong nhin ngang, cach 1 khoang cho truoc.
     */
    public static Location behind(Location loc, double distance) {
        Vector direction = loc.getDirection().clone();
        direction.setY(0);
        if (direction.lengthSquared() == 0) direction = new Vector(0, 0, 1);
        direction.normalize();
        return loc.clone().subtract(direction.multiply(distance));
    }

    /**
     * Vi tri phia truoc entity theo huong nhin ngang, cach 1 khoang cho truoc.
     */
    public static Location inFront(Location loc, double distance) {
        Vector direction = loc.getDirection().clone();
        direction.setY(0);
        if (direction.lengthSquared() == 0) direction = new Vector(0, 0, 1);
        direction.normalize();
        return loc.clone().add(direction.multiply(distance));
    }
}
