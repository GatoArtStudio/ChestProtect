package com.gatoartstudio.chestProtect.event;

import com.gatoartstudio.chestProtect.ChestProtect;
import com.gatoartstudio.chestProtect.service.ChestProtectService;
import org.bukkit.block.Chest;
import org.bukkit.block.DoubleChest;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.inventory.InventoryHolder;

public class ChestInventoryListener implements Listener {
    private final ChestProtectService chestProtectService;

    public ChestInventoryListener(ChestProtectService chestProtectService) {
        this.chestProtectService = chestProtectService;
    }

    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        ChestProtect.logger.info("ChestInventoryListener onInventoryOpen");

        InventoryHolder holder = event.getInventory().getHolder();

        if (holder instanceof Chest chest) {
            ChestProtect.logger.info("InventoryOpenEvent: Block is chest, owner is {}.", chestProtectService.getChestData(chest, chestProtectService.getKeyProtectChestOwner()));
            return;
        }

        if (holder instanceof DoubleChest chest) {
            ChestProtect.logger.info("InventoryOpenEvent: Block is chest, owner is {}.", chestProtectService.getChestData(chest, chestProtectService.getKeyProtectChestOwner()));
            return;
        }
    }

    @EventHandler
    public void onInventoryMoveItem(InventoryMoveItemEvent event) {
        ChestProtect.logger.info("ChestInventoryListener onInventoryMoveItem");

        InventoryHolder holder = event.getSource().getHolder();

        if (holder instanceof Chest chest) {
            ChestProtect.logger.info("InventoryMoveItemEvent: Block is chest, owner is {}.", chestProtectService.getChestData(chest, chestProtectService.getKeyProtectChestOwner()));
            return;
        }

        if (holder instanceof DoubleChest chest) {
            ChestProtect.logger.info("InventoryMoveItemEvent: Block is chest, owner is {}.", chestProtectService.getChestData(chest, chestProtectService.getKeyProtectChestOwner()));
            return;
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        ChestProtect.logger.info("ChestInventoryListener onInventoryDrag");

        InventoryHolder holder = event.getInventory().getHolder();

        if (holder instanceof Chest chest) {
            ChestProtect.logger.info("InventoryDragEvent: Block is chest, owner is {}.", chestProtectService.getChestData(chest, chestProtectService.getKeyProtectChestOwner()));
            return;
        }

        if (holder instanceof DoubleChest chest) {
            ChestProtect.logger.info("InventoryDragEvent: Block is chest, owner is {}.", chestProtectService.getChestData(chest, chestProtectService.getKeyProtectChestOwner()));
            return;
        }
    }

    @EventHandler
    public void onInventoryPickupItem(InventoryPickupItemEvent event) {
        ChestProtect.logger.info("ChestInventoryListener onInventoryPickupItem");

        InventoryHolder holder = event.getInventory().getHolder();

        if (holder instanceof Chest chest) {
            ChestProtect.logger.info("InventoryPickupItemEvent: Block is chest, owner is {}.", chestProtectService.getChestData(chest, chestProtectService.getKeyProtectChestOwner()));
            return;
        }

        if (holder instanceof DoubleChest chest) {
            ChestProtect.logger.info("InventoryPickupItemEvent: Block is chest, owner is {}.", chestProtectService.getChestData(chest, chestProtectService.getKeyProtectChestOwner()));
            return;
        }
    }
}
