package com.gatoartstudio.chestProtect.event;

import com.gatoartstudio.chestProtect.ChestProtect;
import com.gatoartstudio.chestProtect.service.ChestProtectService;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;

import java.util.ArrayList;
import java.util.List;

public class ChestBlockListener implements Listener {
    private final ChestProtectService chestProtectService;

    public ChestBlockListener(ChestProtectService chestProtectService) {
        this.chestProtectService = chestProtectService;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        ChestProtect.logger.info("BlockBreakEvent: Block break {}", event.getBlock().getType());
        if (!(event.getBlock().getState() instanceof Chest chest))
            return;

        if (!chestProtectService.isProtected(chest))
            return;

        ChestProtect.logger.info("BlockBreakEvent: Block is chest, owner is {}.", chestProtectService.getChestData(chest, chestProtectService.getKeyProtectChestOwner()));
    }
    
    @EventHandler
    public void onBlockExplode(BlockExplodeEvent event) {
        ChestProtect.logger.info("BlockExplodeEvent: Block explode {}", event.getBlock().getType());

        List<Chest> chests = new ArrayList<>();

        for (Block block : event.blockList()) {
            if (block.getState() instanceof Chest chest) {
                // TODO: implement logic with chest protect
                chests.add(chest);
            }
        }

        if (chests.isEmpty()) return;

        ChestProtect.logger.info("BlockExplodeEvent: Block is chest.");

        for (Chest chest : chests) {
            ChestProtect.logger.info("BlockExplodeEvent: Block is chest, at {}, {}.", chest.getLocation(), chestProtectService.getChestData(chest, chestProtectService.getKeyProtectChestOwner()));
        }
    }

    @EventHandler
    public void onBlockPistonExtend(BlockPistonExtendEvent event) {
        ChestProtect.logger.info("BlockPistonExtendEvent: Block extend block {}", event.getBlock().getType());

        List<Chest> chests = new ArrayList<>();

        for (Block block : event.getBlocks()) {
            if (block.getState() instanceof Chest chest) {
                // TODO: implement logic with chest protect
                chests.add(chest);
            }
        }

        if  (chests.isEmpty()) return;

        ChestProtect.logger.info("BlockPistonExtendEvent: Block is chest.");

        for (Chest chest : chests) {
            ChestProtect.logger.info("BlockPistonExtendEvent: Block is chest, at {}, {}.", chest.getLocation(), chestProtectService.getChestData(chest, chestProtectService.getKeyProtectChestOwner()));
        }
    }

    @EventHandler
    public void onBlockPistonRetract(BlockPistonRetractEvent event) {
        ChestProtect.logger.info("BlockPistonRetractEvent: Block extend block {}", event.getBlock().getType());

        List<Chest> chests = new ArrayList<>();

        for (Block block : event.getBlocks()) {
            if (block.getState() instanceof Chest chest) {
                // TODO: implement logic with chest protect
                chests.add(chest);
            }
        }

        if (chests.isEmpty()) return;

        ChestProtect.logger.info("BlockPistonRetractEvent: Block is chest.");

        for (Chest chest : chests) {
            ChestProtect.logger.info("BlockPistonRetractEvent: Block is chest, at {}, {}.", chest.getLocation(), chestProtectService.getChestData(chest, chestProtectService.getKeyProtectChestOwner()));
        }
    }
}
