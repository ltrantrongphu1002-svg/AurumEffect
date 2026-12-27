package com.aurum.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Main-thread-only persistent player effect preferences, stored outside config.yml. */
public final class PlayerPreferences {
    private final JavaPlugin plugin;
    private final File file;
    private final Map<UUID, Entry> entries = new HashMap<>();

    public PlayerPreferences(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "players.yml");
    }

    public void load() {
        entries.clear();
        if (!file.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection players = yaml.getConfigurationSection("players");
        if (players == null) return;

        for (String key : players.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                ConfigurationSection section = players.getConfigurationSection(key);
                if (section == null) continue;
                entries.put(uuid, new Entry(
                        section.getBoolean("wings", true),
                        section.getBoolean("trail", true),
                        SelfWingMode.parse(section.getString("self-wings", "REDUCED"))
                ));
            } catch (IllegalArgumentException exception) {
                plugin.getLogger().warning("Skipping invalid player preference UUID: " + key);
            }
        }
    }

    public boolean wingsEnabled(UUID playerId) { return entry(playerId).wings; }
    public boolean trailEnabled(UUID playerId) { return entry(playerId).trail; }
    public SelfWingMode selfWingMode(UUID playerId) { return entry(playerId).selfWingMode; }

    public void setWingsEnabled(UUID playerId, boolean enabled) {
        Entry old = entry(playerId);
        entries.put(playerId, new Entry(enabled, old.trail, old.selfWingMode));
        save();
    }

    public void setTrailEnabled(UUID playerId, boolean enabled) {
        Entry old = entry(playerId);
        entries.put(playerId, new Entry(old.wings, enabled, old.selfWingMode));
        save();
    }

    public void setSelfWingMode(UUID playerId, SelfWingMode mode) {
        Entry old = entry(playerId);
        entries.put(playerId, new Entry(old.wings, old.trail, mode));
        save();
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<UUID, Entry> value : entries.entrySet()) {
            String path = "players." + value.getKey();
            Entry entry = value.getValue();
            yaml.set(path + ".wings", entry.wings);
            yaml.set(path + ".trail", entry.trail);
            yaml.set(path + ".self-wings", entry.selfWingMode.name());
        }
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                throw new IOException("Could not create plugin data directory");
            }
            yaml.save(file);
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not save players.yml: " + exception.getMessage());
        }
    }

    private Entry entry(UUID playerId) { return entries.getOrDefault(playerId, Entry.DEFAULT); }

    private record Entry(boolean wings, boolean trail, SelfWingMode selfWingMode) {
        private static final Entry DEFAULT = new Entry(true, true, SelfWingMode.REDUCED);
    }
}
