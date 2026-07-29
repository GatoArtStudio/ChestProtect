package com.gatoartstudio.chestProtect.helper;

import com.gatoartstudio.chestProtect.model.ChestModel;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

public final class ComponentHelper {
    public static @NotNull Component buildComponentInfoOfChest(String ownerName, UUID chestId, List<String> playersAllowNames) {
        Component componentResponse = Component.text("Información del cofre:").color(TextColor.color(0xff0000))
                .append(Component.newline())
                .append(Component.text("Owner: " + ownerName).color(TextColor.color(0x3FFF00)))
                .append(Component.newline())
                .append(Component.text("Chest Id: " + chestId).color(TextColor.color(0x3FFF00)))
                .append(Component.newline());

        if (!playersAllowNames.isEmpty()) {
            componentResponse = componentResponse
                    .append(Component.text("Jugadores permitidos:")
                            .color(TextColor.color(0xFFE600)))
                    .append(Component.newline());

            for (String playerName : playersAllowNames) {
                componentResponse = componentResponse
                        .append(Component.text(" - " + playerName)
                                .color(TextColor.color(0xFFE600)))
                        .append(Component.newline());
            }
        }
        return componentResponse;
    }

    public static @NotNull Component buildComponentChestList(String ownerName, List<ChestModel> chests) {
        Component component = Component.text("Cofres de " + ownerName + ":").color(TextColor.color(0xFFE600))
                .append(Component.newline());

        for (ChestModel chest : chests) {
            component = component
                    .append(Component.text(" - " + chest.getId()).color(TextColor.color(0x3FFF00)))
                    .append(Component.newline());
        }

        component = component
                .append(Component.text("Total: " + chests.size()).color(TextColor.color(0x3FFF00)));
        return component;
    }

    public static @NotNull Component buildComponentChestCount(String ownerName, int count) {
        return Component.text(ownerName + " tiene " + count + " cofre(s) protegido(s).")
                .color(TextColor.color(0x3FFF00));
    }
}
