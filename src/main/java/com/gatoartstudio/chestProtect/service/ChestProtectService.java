package com.gatoartstudio.chestProtect.service;

import com.gatoartstudio.chestProtect.core.ChestStorage;
import com.gatoartstudio.chestProtect.model.ChestModel;
import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Chest;
import org.bukkit.block.DoubleChest;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.UUID;
import java.util.function.Consumer;

public final class ChestProtectService {
    private final NamespacedKey keyProtectChestId;
    private final ChestStorage chestStorage;
    private final ConfigService configService;
    // chestId, chest
    private final LinkedHashMap<UUID, ChestModel> chestsProtect = new LinkedHashMap<>();
    private @Nullable ItemStack keyProtectChest;

    public ChestProtectService(JavaPlugin plugin, ConfigService configService) {
        this.keyProtectChestId = new NamespacedKey(plugin, "protect-chest-id");
        this.chestStorage = configService.getChestStorage();
        this.configService = configService;

        for (ChestModel model : chestStorage.load()) {
            chestsProtect.put(model.getId(), model);
        }
    }

    public @Nullable ItemStack getItemKeyProtectChest() {
        return keyProtectChest;
    }

    public NamespacedKey getKeyProtectChestId() {
        return keyProtectChestId;
    }

    public void setKeyProtectChest(@NotNull ItemStack keyProtectChest) {
        this.keyProtectChest = keyProtectChest;
    }

    public boolean isItemKeyProtect(@NotNull ItemStack keyItem) {
        try {
            String toolId = configService.getPluginConfig().getToolId();
            Material material = Material.matchMaterial(toolId);

            if (material != null) {
                return keyItem.getType() == material;
            }

            CustomStack customStack = CustomStack.byItemStack(keyItem);

            return  customStack != null && customStack.getNamespacedID().equals(toolId);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean addChestProtect(ChestModel chestModel) {
        return chestsProtect.putIfAbsent(chestModel.getId(), chestModel) == null;
    }

    public boolean updateChestProtect(ChestModel chestModel) {
        return chestsProtect.replace(chestModel.getId(), chestModel) != null;
    }

    public boolean removeChestProtect(UUID uuid) {
        return chestsProtect.remove(uuid) != null;
    }

    public @Nullable ChestModel getChestProtect(UUID chestId) {
        return chestsProtect.get(chestId);
    }

    public boolean containsChestProtect(UUID id) {
        return chestsProtect.containsKey(id);
    }

    public Collection<ChestModel> getChestsProtect() {
        return new ArrayList<>(chestsProtect.values());
    }

    public @Nullable UUID getProtectChestId(Chest chest) {
        String chestIdToCheckRowString = getChestData(chest, keyProtectChestId);
        if (chestIdToCheckRowString == null) return null;

        UUID chestId = UUID.fromString(chestIdToCheckRowString);
        if (chestsProtect.containsKey(chestId)) {
            return chestsProtect.get(chestId).getId();
        }

        return null;
    }

    public @Nullable UUID getProtectChestId(DoubleChest chest) {
        String chestIdToCheckRowString = getChestData(chest, keyProtectChestId);
        if (chestIdToCheckRowString == null) return null;

        UUID chestId = UUID.fromString(chestIdToCheckRowString);
        if (chestsProtect.containsKey(chestId)) {
            return chestsProtect.get(chestId).getId();
        }

        return null;
    }

    public boolean isProtected(Chest chest) {
        UUID chestId = getProtectChestId(chest);
        if (chestId == null) return false;
        return chestsProtect.containsKey(chestId);
    }

    public boolean isProtected(DoubleChest chest) {
        UUID chestId = getProtectChestId(chest);
        if (chestId == null) return false;
        return chestsProtect.containsKey(chestId);
    }

    public boolean isOwnerOfChestProtect(Chest chest, Player player) {
        UUID chestId = getProtectChestId(chest);
        if (chestId == null) return false;

        if (!chestsProtect.containsKey(chestId)) return false;

        return player.getUniqueId().equals(chestsProtect.get(chestId).getOwner());
    }

    public boolean isOwnerOfChestProtect(DoubleChest chest, Player player) {
        UUID chestId = getProtectChestId(chest);
        if (chestId == null) return false;

        if (!chestsProtect.containsKey(chestId)) return false;

        return player.getUniqueId().equals(chestsProtect.get(chestId).getOwner());
    }

    public boolean isPlayerOfPlayersAllowFromChestProtect(Chest chest, Player player) {
        UUID chestId = getProtectChestId(chest);
        if (chestId == null) return false;

        if (!chestsProtect.containsKey(chestId)) return false;

        return chestsProtect.get(chestId).getPlayersAllowed().contains(player.getUniqueId());
    }

    public boolean isPlayerOfPlayersAllowFromChestProtect(DoubleChest chest, Player player) {
        UUID chestId = getProtectChestId(chest);
        if (chestId == null) return false;

        if (!chestsProtect.containsKey(chestId)) return false;

        return chestsProtect.get(chestId).getPlayersAllowed().contains(player.getUniqueId());
    }

    public void updateChestDate(Chest chest, Consumer<Chest> action) {
        InventoryHolder holder = chest.getInventory().getHolder();

        if (holder instanceof DoubleChest doubleChest) {
            action.accept((Chest) doubleChest.getLeftSide());
            action.accept((Chest) doubleChest.getRightSide());
        } else {
            action.accept(chest);
        }
    }

    public @Nullable String getChestData(Chest chest, NamespacedKey key) {
        InventoryHolder holder = chest.getInventory().getHolder();

        if (holder instanceof DoubleChest doubleChest) {
            Chest left = (Chest) doubleChest.getLeftSide();
            Chest right = (Chest) doubleChest.getRightSide();

            String value = left.getPersistentDataContainer().get(key, PersistentDataType.STRING);

            if (value != null) {
                return value;
            }

            return right.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        }

        return chest.getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }

    public void saveChests() {
        chestStorage.save(new ArrayList<>(chestsProtect.values()));
    }

    public void reloadChests() {
        chestsProtect.clear();
        for (ChestModel model : chestStorage.load()) {
            chestsProtect.put(model.getId(), model);
        }
    }

    public @Nullable String getChestData(DoubleChest doubleChest, NamespacedKey key) {
        Chest left = (Chest) doubleChest.getLeftSide();
        Chest right = (Chest) doubleChest.getRightSide();

        String value = left.getPersistentDataContainer().get(key, PersistentDataType.STRING);

        if (value != null) {
            return value;
        }

        return right.getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }
}
