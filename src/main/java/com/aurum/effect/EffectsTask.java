package com.aurum.effect;

import com.aurum.AurumEffects;
import com.aurum.armor.ArmorAppearance;
import com.aurum.armor.ArmorSet;
import com.aurum.config.EffectConfig;
import com.aurum.config.SelfWingMode;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Main-thread renderer for player armor appearance, 3D wings and subtle particles. */
public final class EffectsTask extends BukkitRunnable {
    private final AurumEffects plugin;
    private final WingRenderer particleRenderer = new WingRenderer();
    private final WingDisplayRenderer modelRenderer;
    private long animationTick;

    public EffectsTask(AurumEffects plugin) {
        this.plugin = plugin;
        this.modelRenderer = new WingDisplayRenderer(plugin);
    }

    @Override
    public void run() {
        EffectConfig config = plugin.getEffectConfig();
        animationTick += config.updateIntervalTicks();
        Set<UUID> activeWearers = new HashSet<>();

        for (Player player : plugin.getServer().getOnlinePlayers()) {
            ArmorAppearance.apply(player.getEquipment());

            if (!config.wingsEnabled()
                    || !plugin.getPreferences().wingsEnabled(player.getUniqueId())) {
                modelRenderer.remove(player.getUniqueId());
                continue;
            }

            ArmorSet set = ArmorSet.detect(player.getEquipment());
            if (set == null || !EffectVisibility.eligibleWearer(player)) {
                modelRenderer.remove(player.getUniqueId());
                continue;
            }

            activeWearers.add(player.getUniqueId());
            SelfWingMode mode = plugin.getPreferences().selfWingMode(player.getUniqueId());
            modelRenderer.render(player, set, animationTick, config, mode);
            particleRenderer.render(player, set, animationTick, config, mode);
        }

        modelRenderer.removeMissing(activeWearers);
    }

    public void cleanup() {
        modelRenderer.removeAll();
    }
}
