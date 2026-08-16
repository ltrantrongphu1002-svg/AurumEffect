package com.aurum.effects;

import org.bukkit.plugin.java.JavaPlugin;

public class AurumEffects extends JavaPlugin {

    private EffectsTask effectsTask;

    @Override
    public void onEnable() {
        // Vong tron duoi chan/tay + canh - chay lien tuc moi 3 tick
        effectsTask = new EffectsTask();
        effectsTask.runTaskTimer(this, 0L, 3L);

        // Hieu ung khi di bo
        getServer().getPluginManager().registerEvents(new WalkListener(), this);

        getLogger().info("AurumEffects da duoc kich hoat! (Canh + Vong tron chan/tay + Hieu ung di bo)");
    }

    @Override
    public void onDisable() {
        if (effectsTask != null) {
            effectsTask.cancel();
        }
        getLogger().info("AurumEffects da tat.");
    }
}
