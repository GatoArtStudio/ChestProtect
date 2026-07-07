package com.gatoartstudio.chestProtect.event;

import com.gatoartstudio.chestProtect.ChestProtect;
import com.gatoartstudio.chestProtect.helper.ChestHelper;
import com.gatoartstudio.chestProtect.helper.ComponentHelper;
import com.gatoartstudio.chestProtect.model.ChestModel;
import com.gatoartstudio.chestProtect.service.ChestProtectService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.UUID;

public class ChestPlayerListener implements Listener {
    private final ChestProtectService chestProtectService;

    public ChestPlayerListener(ChestProtectService chestProtectService) {
        this.chestProtectService = chestProtectService;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK)
            return;

        if (!player.isSneaking())
            return;

        if (event.getClickedBlock() == null)
            return;

        if (!(event.getClickedBlock().getState() instanceof Chest chest))
            return;

        ItemStack keyItem = player.getInventory().getItemInMainHand();

        if (chestProtectService.isProtected(chest) && chestProtectService.isItemKeyProtect(keyItem)) {
            player.sendMessage(Component.text("Este cofre ya esta protegido!.").color(TextColor.color(0xFF0900)));
            return;
        }

        if (chestProtectService.isProtected(chest) && !chestProtectService.isItemKeyProtect(keyItem)) {
            if (chestProtectService.isOwnerOfChestProtect(chest, player)) {
                UUID chestId = chestProtectService.getProtectChestId(chest);
                if (chestId == null) {
                    player.sendMessage(Component.text("Error al obtener la información del cofre.").color(TextColor.color(0xff0000)));
                    return;
                }

                ChestModel chestModel = chestProtectService.getChestProtect(chestId);
                if (chestModel == null) {
                    player.sendMessage(Component.text("Error al obtener la información del cofre.").color(TextColor.color(0xff0000)));
                    return;
                }

                String ownerName = Bukkit.getOfflinePlayer(chestModel.getOwner()).getName();
                List<String> playersAllowNames = ChestHelper.getPlayersAllowNameOfChestProtect(chestModel);
                Component componentResponse = ComponentHelper.buildComponentInfoOfChest(ownerName, chestId, playersAllowNames);
                player.sendMessage(componentResponse);
                return;
            }
        }

        if (chestProtectService.isItemKeyProtect(keyItem)) {
            UUID newChestId = UUID.randomUUID();
            chestProtectService.updateChestDate(chest, c -> {
                c.getPersistentDataContainer().set(
                        chestProtectService.getKeyProtectChestId(),
                        PersistentDataType.STRING,
                        newChestId.toString()
                );
                c.update();
            });

            ChestModel chestModel = new ChestModel(newChestId, player.getUniqueId());
            boolean isAddedChest = chestProtectService.addChestProtect(chestModel);
            if (isAddedChest) {
                keyItem.setAmount(keyItem.getAmount() - 1);
                player.updateInventory();
                player.sendMessage(Component.text("Cofre protegido con el ID: " + newChestId).color(TextColor.color(0x00ff00)));
                return;
            }

            player.sendMessage(Component.text("Error a la hora de proteger el cofre").color(TextColor.color(0xff0000)));
        }
    }
}
