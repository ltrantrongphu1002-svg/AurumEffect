package com.aurum.armor;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/** Shared armor item helpers. */
public final class AurumUtil {
    private AurumUtil() {}

    /** Returns Custom Model Data, or -1 when the item is empty or has no CMD. */
    public static int getCMD(ItemStack item) {
        if (item == null || item.getType().isAir()) return -1;
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasCustomModelData()) return -1;
        return meta.getCustomModelData();
    }
}
