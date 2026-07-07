package com.gatoartstudio.chestProtect.service;

import com.gatoartstudio.chestProtect.core.ChestStorage;
import com.gatoartstudio.chestProtect.core.PluginConfigStorage;
import com.gatoartstudio.chestProtect.model.PluginConfig;
import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class ConfigService {
    private final ChestStorage chestStorage;
    private final PluginConfigStorage pluginConfigStorage;
    private PluginConfig pluginConfig;

    public ConfigService(ChestStorage chestStorage, PluginConfigStorage pluginConfigStorage) {
        this.chestStorage = chestStorage;
        this.pluginConfigStorage = pluginConfigStorage;
        loadConfig();
    }

    public ChestStorage getChestStorage() {
        return chestStorage;
    }

    public void loadConfig() {
        pluginConfig = pluginConfigStorage.load();
    }

    public void saveConfig() {
        pluginConfigStorage.save(pluginConfig);
    }

    public PluginConfig getPluginConfig() {
        return pluginConfig;
    }

    public ItemStack createTool() throws IllegalArgumentException {
        String id = pluginConfig.getToolId();

        Material material = Material.matchMaterial(id);

        if (material != null) {
            return new ItemStack(material);
        }

        CustomStack customStack = CustomStack.getInstance(id);

        if (customStack != null) {
            return customStack.getItemStack();
        }

        throw new IllegalArgumentException("Unknown tool id: " + id);
    }
}
