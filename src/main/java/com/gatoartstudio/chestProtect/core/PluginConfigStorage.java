package com.gatoartstudio.chestProtect.core;

import com.gatoartstudio.chestProtect.model.PluginConfig;

public interface PluginConfigStorage {
    PluginConfig load();
    void save(PluginConfig config);

}