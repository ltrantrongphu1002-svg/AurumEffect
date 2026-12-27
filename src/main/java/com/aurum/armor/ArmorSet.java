package com.aurum.armor;

import com.aurum.effects.AurumCMD;
import com.aurum.effects.AurumUtil;
import org.bukkit.inventory.EntityEquipment;

/** Identifies a complete, matching four-piece Aurum armor set. */
public enum ArmorSet {
    OVERWORLD(AurumCMD.OW_HELMET, AurumCMD.OW_CHESTPLATE,
            AurumCMD.OW_LEGGINGS, AurumCMD.OW_BOOTS),
    NETHER(AurumCMD.NT_HELMET, AurumCMD.NT_CHESTPLATE,
            AurumCMD.NT_LEGGINGS, AurumCMD.NT_BOOTS);

    private final int helmet;
    private final int chestplate;
    private final int leggings;
    private final int boots;

    ArmorSet(int helmet, int chestplate, int leggings, int boots) {
        this.helmet = helmet;
        this.chestplate = chestplate;
        this.leggings = leggings;
        this.boots = boots;
    }

    public static ArmorSet detect(EntityEquipment equipment) {
        if (equipment == null) return null;
        int helmet = AurumUtil.getCMD(equipment.getHelmet());
        int chest = AurumUtil.getCMD(equipment.getChestplate());
        int legs = AurumUtil.getCMD(equipment.getLeggings());
        int feet = AurumUtil.getCMD(equipment.getBoots());

        for (ArmorSet set : values()) {
            if (set.matches(helmet, chest, legs, feet)) return set;
        }
        return null;
    }

    public boolean matches(int helmet, int chestplate, int leggings, int boots) {
        return this.helmet == helmet && this.chestplate == chestplate
                && this.leggings == leggings && this.boots == boots;
    }
}
