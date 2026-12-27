package com.aurum.armor;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.EquippableComponent;

/**
 * Applies the 1.21.4 equipment asset to Aurum armor without changing its
 * material, enchantments, attributes, or legacy Custom Model Data value.
 */
public final class ArmorAppearance {
    private ArmorAppearance() {}

    public static void apply(EntityEquipment equipment) {
        if (equipment == null) return;

        equipment.setHelmet(apply(equipment.getHelmet(), AurumCMD.OW_HELMET,
                "overworld_armor", EquipmentSlot.HEAD));
        equipment.setChestplate(apply(equipment.getChestplate(), AurumCMD.OW_CHESTPLATE,
                "overworld_armor", EquipmentSlot.CHEST));
        equipment.setLeggings(apply(equipment.getLeggings(), AurumCMD.OW_LEGGINGS,
                "overworld_armor", EquipmentSlot.LEGS));
        equipment.setBoots(apply(equipment.getBoots(), AurumCMD.OW_BOOTS,
                "overworld_armor", EquipmentSlot.FEET));

        equipment.setHelmet(apply(equipment.getHelmet(), AurumCMD.NT_HELMET,
                "nether_armor", EquipmentSlot.HEAD));
        equipment.setChestplate(apply(equipment.getChestplate(), AurumCMD.NT_CHESTPLATE,
                "nether_armor", EquipmentSlot.CHEST));
        equipment.setLeggings(apply(equipment.getLeggings(), AurumCMD.NT_LEGGINGS,
                "nether_armor", EquipmentSlot.LEGS));
        equipment.setBoots(apply(equipment.getBoots(), AurumCMD.NT_BOOTS,
                "nether_armor", EquipmentSlot.FEET));
    }

    private static ItemStack apply(ItemStack item, int expectedCmd, String asset,
                                   EquipmentSlot slot) {
        if (AurumUtil.getCMD(item) != expectedCmd) return item;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        EquippableComponent equippable = meta.getEquippable();
        NamespacedKey assetKey = new NamespacedKey("aurum", asset);
        if (slot == equippable.getSlot() && assetKey.equals(equippable.getModel())) {
            return item;
        }

        equippable.setSlot(slot);
        equippable.setModel(assetKey);
        meta.setEquippable(equippable);
        item.setItemMeta(meta);
        return item;
    }
}
