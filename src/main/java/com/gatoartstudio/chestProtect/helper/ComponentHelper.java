package com.gatoartstudio.chestProtect.helper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.UUID;

public final class ComponentHelper {
    public static @NonNull Component buildComponentInfoOfChest(String ownerName, UUID chestId, List<String> playersAllowNames) {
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
}
