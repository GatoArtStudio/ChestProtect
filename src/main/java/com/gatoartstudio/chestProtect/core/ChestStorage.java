package com.gatoartstudio.chestProtect.core;

import com.gatoartstudio.chestProtect.model.ChestModel;

import java.util.Collection;

public interface ChestStorage {
    Collection<ChestModel> load();
    void save(Collection<ChestModel> chests);

}