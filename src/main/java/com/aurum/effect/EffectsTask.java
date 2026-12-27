package com.aurum.effect;

import com.aurum.AurumEffects;
import com.aurum.armor.ArmorSet;
import com.aurum.config.EffectConfig;
import com.aurum.config.SelfWingMode;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/** Main-thread wing renderer. All local-space geometry is cached by WingGeometry. */
public final class EffectsTask extends BukkitRunnable {
    private final AurumEffects plugin;
    private final WingRenderer renderer = new WingRenderer();
    private long animationTick;

    public EffectsTask(AurumEffects plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        EffectConfig config = plugin.getEffectConfig();
        if (!config.wingsEnabled()) return;
        animationTick += config.updateIntervalTicks();
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            if (!plugin.getPreferences().wingsEnabled(player.getUniqueId())) continue;
            ArmorSet set = ArmorSet.detect(player.getEquipment());
            if (set == null) continue;
            SelfWingMode mode = plugin.getPreferences().selfWingMode(player.getUniqueId());
            renderer.render(player, set, animationTick, config, mode);
        }
    }
}
