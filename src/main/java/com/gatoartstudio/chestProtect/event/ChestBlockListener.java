package com.gatoartstudio.chestProtect.event;

import com.gatoartstudio.chestProtect.service.ChestProtectService;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;

public class ChestBlockListener implements Listener {
    private final ChestProtectService chestProtectService;

    public ChestBlockListener(ChestProtectService chestProtectService) {
        this.chestProtectService = chestProtectService;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (!(event.getBlock().getState() instanceof Chest chest))
            return;

        if (!chestProtectService.isProtected(chest))
            return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(block -> {
            if (block.getState() instanceof Chest chest) {
                return chestProtectService.isProtected(chest);
            }
            return false;
        });
    }

    @EventHandler
    public void onBlockPistonExtend(BlockPistonExtendEvent event) {
        for (Block block : event.getBlocks()) {
            if (block.getState() instanceof Chest chest && chestProtectService.isProtected(chest)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onBlockPistonRetract(BlockPistonRetractEvent event) {
        for (Block block : event.getBlocks()) {
            if (block.getState() instanceof Chest chest && chestProtectService.isProtected(chest)) {
                event.setCancelled(true);
                return;
            }
        }
    }
}
