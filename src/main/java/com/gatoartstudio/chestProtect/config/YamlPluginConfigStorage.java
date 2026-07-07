package com.gatoartstudio.chestProtect.config;

import com.gatoartstudio.chestProtect.core.PluginConfigStorage;
import com.gatoartstudio.chestProtect.model.PluginConfig;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class YamlPluginConfigStorage implements PluginConfigStorage {

    private static final String FILE_NAME = "config.yml";
    private static final String TOOL_ID = "tool.id";

    private final File file;
    private final Logger logger;

    public YamlPluginConfigStorage(JavaPlugin plugin) {
        this(new File(plugin.getDataFolder(), FILE_NAME), plugin.getLogger());
    }

    public YamlPluginConfigStorage(File file, Logger logger) {
        this.file = file;
        this.logger = logger;
    }

    @Override
    public PluginConfig load() {

        if (!file.exists()) {
            PluginConfig config = new PluginConfig("minecraft:stick");
            save(config);
            return config;
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);

        String toolId = yaml.getString(TOOL_ID, "minecraft:stick");

        return new PluginConfig(toolId);
    }

    @Override
    public void save(PluginConfig config) {

        YamlConfiguration yaml = new YamlConfiguration();

        yaml.set(TOOL_ID, config.getToolId());

        try {
            yaml.save(file);
        } catch (IOException ex) {
            logger.log(Level.SEVERE, "Could not save config.yml", ex);
        }
    }
}