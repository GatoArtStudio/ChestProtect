package com.gatoartstudio.chestProtect.event;

import com.gatoartstudio.chestProtect.service.ChestProtectService;
import org.bukkit.block.Chest;
import org.bukkit.block.DoubleChest;
import org.bukkit.entity.Player;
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
        InventoryHolder holder = event.getInventory().getHolder();

        if (holder instanceof Chest chest) {
            if (chestProtectService.isProtected(chest)) {
                Player player = (Player) event.getPlayer();
                if (!chestProtectService.isOwnerOfChestProtect(chest, player) &&
                        !chestProtectService.isPlayerOfPlayersAllowFromChestProtect(chest, player) &&
                        !player.hasPermission("chestprotect.bypass")) {
                    event.setCancelled(true);
                }
            }
            return;
        }

        if (holder instanceof DoubleChest doubleChest) {
            if (chestProtectService.isProtected(doubleChest)) {
                Player player = (Player) event.getPlayer();
                if (!chestProtectService.isOwnerOfChestProtect(doubleChest, player) &&
                        !chestProtectService.isPlayerOfPlayersAllowFromChestProtect(doubleChest, player) &&
                        !player.hasPermission("chestprotect.bypass")) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onInventoryMoveItem(InventoryMoveItemEvent event) {
        InventoryHolder source = event.getSource().getHolder();
        InventoryHolder destination = event.getDestination().getHolder();

        if (source instanceof Chest chest && chestProtectService.isProtected(chest)) {
            event.setCancelled(true);
            return;
        }

        if (source instanceof DoubleChest doubleChest && chestProtectService.isProtected(doubleChest)) {
            event.setCancelled(true);
            return;
        }

        if (destination instanceof Chest chest && chestProtectService.isProtected(chest)) {
            event.setCancelled(true);
            return;
        }

        if (destination instanceof DoubleChest doubleChest && chestProtectService.isProtected(doubleChest)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();

        if (holder instanceof Chest chest) {
            if (chestProtectService.isProtected(chest)) {
                Player player = (Player) event.getWhoClicked();
                if (!chestProtectService.isOwnerOfChestProtect(chest, player) &&
                        !chestProtectService.isPlayerOfPlayersAllowFromChestProtect(chest, player) &&
                        !player.hasPermission("chestprotect.bypass")) {
                    event.setCancelled(true);
                }
            }
            return;
        }

        if (holder instanceof DoubleChest doubleChest) {
            if (chestProtectService.isProtected(doubleChest)) {
                Player player = (Player) event.getWhoClicked();
                if (!chestProtectService.isOwnerOfChestProtect(doubleChest, player) &&
                        !chestProtectService.isPlayerOfPlayersAllowFromChestProtect(doubleChest, player) &&
                        !player.hasPermission("chestprotect.bypass")) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onInventoryPickupItem(InventoryPickupItemEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();

        if (holder instanceof Chest chest && chestProtectService.isProtected(chest)) {
            event.setCancelled(true);
            return;
        }

        if (holder instanceof DoubleChest doubleChest && chestProtectService.isProtected(doubleChest)) {
            event.setCancelled(true);
        }
    }
}
