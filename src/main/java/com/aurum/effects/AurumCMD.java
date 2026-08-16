package com.aurum.effects;

/**
 * Custom Model Data constants dung chung cho toan bo he thong Aurum.
 * Overworld: Helmet 8001, Chestplate 8002, Leggings 8003, Boots 8004,
 *            Sword 8005, Axe 8006, Pickaxe 8007, Shovel 8008, Hoe 8009
 * Nether:    Helmet 8011, Chestplate 8012, Leggings 8013, Boots 8014,
 *            Sword 8015, Axe 8016, Pickaxe 8017, Shovel 8018, Hoe 8019
 */
public final class AurumCMD {

    private AurumCMD() {}

    // Overworld armor
    public static final int OW_HELMET = 8001;
    public static final int OW_CHESTPLATE = 8002;
    public static final int OW_LEGGINGS = 8003;
    public static final int OW_BOOTS = 8004;

    // Overworld tools/weapon
    public static final int OW_SWORD = 8005;
    public static final int OW_AXE = 8006;
    public static final int OW_PICKAXE = 8007;
    public static final int OW_SHOVEL = 8008;
    public static final int OW_HOE = 8009;

    // Nether armor
    public static final int NT_HELMET = 8011;
    public static final int NT_CHESTPLATE = 8012;
    public static final int NT_LEGGINGS = 8013;
    public static final int NT_BOOTS = 8014;

    // Nether tools/weapon
    public static final int NT_SWORD = 8015;
    public static final int NT_AXE = 8016;
    public static final int NT_PICKAXE = 8017;
    public static final int NT_SHOVEL = 8018;
    public static final int NT_HOE = 8019;

    // Bot Aurum (khong dung cho hieu ung, chi de tham chieu)
    public static final int BOT_AURUM = 8099;

    public static boolean isOverworldTool(int cmd) {
        return cmd == OW_SWORD || cmd == OW_AXE || cmd == OW_PICKAXE
                || cmd == OW_SHOVEL || cmd == OW_HOE;
    }

    public static boolean isNetherTool(int cmd) {
        return cmd == NT_SWORD || cmd == NT_AXE || cmd == NT_PICKAXE
                || cmd == NT_SHOVEL || cmd == NT_HOE;
    }
}
