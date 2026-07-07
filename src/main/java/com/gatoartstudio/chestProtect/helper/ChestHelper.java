package com.gatoartstudio.chestProtect.helper;

import com.gatoartstudio.chestProtect.model.ChestModel;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class ChestHelper {
    public static List<String> getPlayersAllowNameOfChestProtect(ChestModel chestModel) {
        List<String> playersAllowNames = new ArrayList<>();

        for (UUID playerAllowUuid : chestModel.getPlayersAllowed()) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerAllowUuid);
            playersAllowNames.add(offlinePlayer.getName());
        }

        return playersAllowNames;
    }
}
