package com.gatoartstudio.chestProtect.event;

import com.gatoartstudio.chestProtect.service.ChestProtectService;
import com.gatoartstudio.chestProtect.service.ConfigService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class ServerListener implements Listener {
    private final ConfigService configService;
    private final ChestProtectService chestProtectService;
    private final JavaPlugin plugin;

    public ServerListener(ConfigService configService, ChestProtectService chestProtectService, JavaPlugin plugin) {
        this.configService = configService;
        this.chestProtectService = chestProtectService;
        this.plugin = plugin;
    }

    @EventHandler
    public void onServerLoad(ServerLoadEvent event) {
        if (chestProtectService.getItemKeyProtectChest() != null) return;

        try {
            chestProtectService.setKeyProtectChest(configService.createTool());
        } catch (IllegalArgumentException e) {
            plugin.getComponentLogger().error(e.getMessage());
        }
    }
}
