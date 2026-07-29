package com.gatoartstudio.chestProtect.helper;

import com.gatoartstudio.chestProtect.model.ChestModel;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class ChestHelper {
    public static @Nullable String getOwnerNameOfChestProtect(ChestModel chestModel) {
        OfflinePlayer owner = Bukkit.getOfflinePlayer(chestModel.getOwner());
        return owner.getName();
    }

    public static @Nullable UUID getPlayerUuidByName(String playerName) {
        Player onlinePlayer = Bukkit.getPlayerExact(playerName);
        if (onlinePlayer != null) return onlinePlayer.getUniqueId();

        for (OfflinePlayer offlinePlayer : Bukkit.getOfflinePlayers()) {
            if (playerName.equals(offlinePlayer.getName())) {
                return offlinePlayer.getUniqueId();
            }
        }
        return null;
    }

    public static List<String> getPlayersAllowNameOfChestProtect(ChestModel chestModel) {
        List<String> playersAllowNames = new ArrayList<>();

        for (UUID playerAllowUuid : chestModel.getPlayersAllowed()) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerAllowUuid);
            playersAllowNames.add(offlinePlayer.getName());
        }

        return playersAllowNames;
    }
}
