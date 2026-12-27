package com.aurum;

import com.aurum.command.AurumCommand;
import com.aurum.config.EffectConfig;
import com.aurum.config.EffectConfigLoader;
import com.aurum.config.PlayerPreferences;
import com.aurum.effect.EffectsTask;
import com.aurum.effect.WalkListener;
import com.aurum.resourcepack.ResourcePackManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class AurumEffects extends JavaPlugin {
    private EffectConfig effectConfig;
    private PlayerPreferences preferences;
    private EffectsTask effectsTask;
    private ResourcePackManager resourcePackManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        preferences = new PlayerPreferences(this);
        preferences.load();
        loadSettings();

        getServer().getPluginManager().registerEvents(new WalkListener(this), this);
        resourcePackManager = new ResourcePackManager(this);
        getServer().getPluginManager().registerEvents(resourcePackManager, this);
        resourcePackManager.reloadAndSend();

        PluginCommand command = Objects.requireNonNull(getCommand("aurum"),
                "The aurum command must be declared in plugin.yml");
        AurumCommand executor = new AurumCommand(this);
        command.setExecutor(executor);
        command.setTabCompleter(executor);

        startEffectsTask();
        getLogger().info("AurumEffects enabled: custom armor skins, animated 3D wings and footsteps.");
    }

    @Override
    public void onDisable() {
        if (effectsTask != null) {
            effectsTask.cleanup();
            effectsTask.cancel();
            effectsTask = null;
        }
        if (preferences != null) preferences.save();
        getLogger().info("AurumEffects disabled.");
    }

    public void reloadSettings() {
        reloadConfig();
        loadSettings();
        if (resourcePackManager != null) resourcePackManager.reloadAndSend();
        startEffectsTask();
    }

    private void loadSettings() {
        effectConfig = EffectConfigLoader.from(getConfig(), getLogger()::warning);
    }

    private void startEffectsTask() {
        if (effectsTask != null) {
            effectsTask.cleanup();
            effectsTask.cancel();
            effectsTask = null;
        }
        // This task also switches armor assets when the resource pack becomes ready.
        effectsTask = new EffectsTask(this);
        effectsTask.runTaskTimer(this, 0L, effectConfig.updateIntervalTicks());
    }

    public EffectConfig getEffectConfig() { return effectConfig; }
    public PlayerPreferences getPreferences() { return preferences; }
    public ResourcePackManager getResourcePackManager() { return resourcePackManager; }
}
