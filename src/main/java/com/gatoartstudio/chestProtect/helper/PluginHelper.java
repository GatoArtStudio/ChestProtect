package com.gatoartstudio.chestProtect.helper;

import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class PluginHelper {
    private static JavaPlugin plugin;

    public static void setJavaPlugin(JavaPlugin plugin) {
        PluginHelper.plugin = plugin;
    }
    public static void registerEvents(Listener listener) {
        if (plugin == null) throw new NullPointerException("plugin == null");
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
    }
}
