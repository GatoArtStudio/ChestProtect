package com.gatoartstudio.chestProtect.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class ChestModel {
    private final UUID id;
    private final UUID owner;
    private final List<UUID> playersAllowed;

    public ChestModel(UUID id, UUID owner, List<UUID> playersAllowed) {
        this.id = id;
        this.owner = owner;
        this.playersAllowed = playersAllowed;
    }

    public ChestModel(UUID id, UUID owner) {
        this.id = id;
        this.owner = owner;
        this.playersAllowed = new ArrayList<>();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwner() {
        return owner;
    }

    public List<UUID> getPlayersAllowed() {
        return playersAllowed;
    }

    public boolean addPlayer(UUID player) {
        return playersAllowed.add(player);
    }

    public boolean removePlayer(UUID player) {
        return playersAllowed.remove(player);
    }

    public boolean playerIsAllowed(UUID player) {
        return playersAllowed.contains(player);
    }
}
