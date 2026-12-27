package com.aurum.armor;

/**
 * Custom Model Data constants shared by the Aurum item system.
 * Overworld armor: 8001-8004; tools: 8005-8009.
 * Nether armor: 8011-8014; tools: 8015-8019.
 */
public final class AurumCMD {
    private AurumCMD() {}

    public static final int OW_HELMET = 8001;
    public static final int OW_CHESTPLATE = 8002;
    public static final int OW_LEGGINGS = 8003;
    public static final int OW_BOOTS = 8004;
    public static final int OW_SWORD = 8005;
    public static final int OW_AXE = 8006;
    public static final int OW_PICKAXE = 8007;
    public static final int OW_SHOVEL = 8008;
    public static final int OW_HOE = 8009;

    public static final int NT_HELMET = 8011;
    public static final int NT_CHESTPLATE = 8012;
    public static final int NT_LEGGINGS = 8013;
    public static final int NT_BOOTS = 8014;
    public static final int NT_SWORD = 8015;
    public static final int NT_AXE = 8016;
    public static final int NT_PICKAXE = 8017;
    public static final int NT_SHOVEL = 8018;
    public static final int NT_HOE = 8019;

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
