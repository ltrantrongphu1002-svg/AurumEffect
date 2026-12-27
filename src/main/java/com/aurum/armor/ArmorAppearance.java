package com.aurum.armor;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.EquippableComponent;

import java.util.Objects;

/**
 * Applies the vanilla 1.21.4 equipment assets to Aurum armor.
 * Custom models are enabled only while every online player has loaded the pack.
 */
public final class ArmorAppearance {
    private ArmorAppearance() {}

    public static void apply(EntityEquipment equipment, boolean resourcePackReady) {
        if (equipment == null) return;

        equipment.setHelmet(apply(equipment.getHelmet(), AurumCMD.OW_HELMET,
                "overworld_armor", EquipmentSlot.HEAD, resourcePackReady));
        equipment.setChestplate(apply(equipment.getChestplate(), AurumCMD.OW_CHESTPLATE,
                "overworld_armor", EquipmentSlot.CHEST, resourcePackReady));
        equipment.setLeggings(apply(equipment.getLeggings(), AurumCMD.OW_LEGGINGS,
                "overworld_armor", EquipmentSlot.LEGS, resourcePackReady));
        equipment.setBoots(apply(equipment.getBoots(), AurumCMD.OW_BOOTS,
                "overworld_armor", EquipmentSlot.FEET, resourcePackReady));

        equipment.setHelmet(apply(equipment.getHelmet(), AurumCMD.NT_HELMET,
                "nether_armor", EquipmentSlot.HEAD, resourcePackReady));
        equipment.setChestplate(apply(equipment.getChestplate(), AurumCMD.NT_CHESTPLATE,
                "nether_armor", EquipmentSlot.CHEST, resourcePackReady));
        equipment.setLeggings(apply(equipment.getLeggings(), AurumCMD.NT_LEGGINGS,
                "nether_armor", EquipmentSlot.LEGS, resourcePackReady));
        equipment.setBoots(apply(equipment.getBoots(), AurumCMD.NT_BOOTS,
                "nether_armor", EquipmentSlot.FEET, resourcePackReady));
    }

    private static ItemStack apply(ItemStack item, int expectedCmd, String asset,
                                   EquipmentSlot slot, boolean resourcePackReady) {
        if (AurumUtil.getCMD(item) != expectedCmd) return item;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        EquippableComponent equippable = meta.getEquippable();
        NamespacedKey assetKey = new NamespacedKey("aurum", asset);
        NamespacedKey currentModel = equippable.getModel();

        // Never erase an unrelated model supplied by another item system.
        NamespacedKey desiredModel = resourcePackReady
                ? assetKey
                : (assetKey.equals(currentModel) ? null : currentModel);

        if (slot == equippable.getSlot() && Objects.equals(currentModel, desiredModel)) {
            return item;
        }

        equippable.setSlot(slot);
        equippable.setModel(desiredModel);
        meta.setEquippable(equippable);
        item.setItemMeta(meta);
        return item;
    }
}
