package com.gatoartstudio.chestProtect.event;

import com.gatoartstudio.chestProtect.service.ChestProtectService;
import org.bukkit.block.Chest;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;

public class ChestEntityListener implements Listener {
    private final ChestProtectService chestProtectService;

    public ChestEntityListener(ChestProtectService chestProtectService) {
        this.chestProtectService = chestProtectService;
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(block -> {
            if (block.getState() instanceof Chest chest) {
                return chestProtectService.isProtected(chest);
            }
            return false;
        });
    }
}
