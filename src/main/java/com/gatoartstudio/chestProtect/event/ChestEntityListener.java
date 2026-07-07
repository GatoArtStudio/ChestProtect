package com.gatoartstudio.chestProtect.event;

import com.gatoartstudio.chestProtect.ChestProtect;
import com.gatoartstudio.chestProtect.service.ChestProtectService;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;

import java.util.ArrayList;
import java.util.List;

public class ChestEntityListener implements Listener {
    private final ChestProtectService chestProtectService;

    public ChestEntityListener(ChestProtectService chestProtectService) {
        this.chestProtectService = chestProtectService;
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        ChestProtect.logger.info("EntityExplodeEvent: onEntityExplode");

        List<Chest> chests = new ArrayList<>();

        for (Block block : event.blockList()) {
            if (block.getState() instanceof Chest chest) {
                // TODO: implement logic with chest protect
                chests.add(chest);
            }
        }

        if (chests.isEmpty()) return;

        ChestProtect.logger.info("EntityExplodeEvent: Block is chest.");

        for (Chest chest : chests) {
            ChestProtect.logger.info("EntityExplodeEvent: Block is chest, at {}, {}.", chest.getLocation(), chestProtectService.getChestData(chest, chestProtectService.getKeyProtectChestOwner()));
        }
    }
}
