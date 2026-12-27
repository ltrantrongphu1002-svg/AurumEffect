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

/** Main-thread renderer for armor appearance, 3D wings and particle fallback. */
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

        boolean resourcePackEnabled = plugin.getResourcePackManager() != null
                && plugin.getResourcePackManager().isEnabled();
        boolean resourcePackReady = resourcePackEnabled
                && plugin.getResourcePackManager().isReadyForAllOnlinePlayers();
        Set<UUID> activeWearers = new HashSet<>();

        for (Player player : plugin.getServer().getOnlinePlayers()) {
            ArmorAppearance.apply(player.getEquipment(), resourcePackReady);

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
            modelRenderer.render(player, set, animationTick, config, mode, resourcePackEnabled);
            particleRenderer.render(player, set, animationTick, config, mode, resourcePackEnabled);
        }

        modelRenderer.removeMissing(activeWearers);
    }

    public void cleanup() {
        modelRenderer.removeAll();
    }
}
