package com.gatoartstudio.chestProtect;

import com.gatoartstudio.chestProtect.command.ChestProtectCommand;
import com.gatoartstudio.chestProtect.config.YamlChestStorage;
import com.gatoartstudio.chestProtect.config.YamlPluginConfigStorage;
import com.gatoartstudio.chestProtect.event.*;
import com.gatoartstudio.chestProtect.helper.PluginHelper;
import com.gatoartstudio.chestProtect.service.ChestProtectService;
import com.gatoartstudio.chestProtect.service.ConfigService;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class ChestProtect extends JavaPlugin {
    public static final ComponentLogger logger = ComponentLogger.logger();
    private ChestProtectService chestProtectService;
    private ConfigService configService;

    @Override
    public void onEnable() {
        // Plugin startup logic
        PluginHelper.setJavaPlugin(this);

        configService = new ConfigService(
                new YamlChestStorage(this),
                new YamlPluginConfigStorage(this)
        );
        chestProtectService = new ChestProtectService(this, configService.getChestStorage());

        PluginHelper.registerEvents(new ChestBlockListener(chestProtectService));
        PluginHelper.registerEvents(new ChestEntityListener(chestProtectService));
        PluginHelper.registerEvents(new ChestInventoryListener(chestProtectService));
        PluginHelper.registerEvents(new ChestPlayerListener(chestProtectService));
        PluginHelper.registerEvents(new ServerListener(
                configService,
                chestProtectService,
                this
        ));

        ChestProtectCommand chestProtectCommand = new ChestProtectCommand(chestProtectService, configService, this);
        Objects.requireNonNull(getCommand("chestprotect")).setExecutor(chestProtectCommand);
        Objects.requireNonNull(getCommand("chestprotect")).setTabCompleter(chestProtectCommand);

        Plugin plugin = Bukkit.getPluginManager().getPlugin("ItemsAdder");
        if (plugin != null) {
            PluginHelper.registerEvents(new ItemsAdderListener(configService, chestProtectService, this));
        }
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        configService.getChestStorage().save(chestProtectService.getChestsProtect());
        configService.saveConfig();
    }
}
