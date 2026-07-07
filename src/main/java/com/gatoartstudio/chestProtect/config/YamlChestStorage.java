package com.gatoartstudio.chestProtect.config;

import com.gatoartstudio.chestProtect.core.ChestStorage;
import com.gatoartstudio.chestProtect.model.ChestModel;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class YamlChestStorage implements ChestStorage {
    private static final String FILE_NAME = "chests.yml";

    private static final String ROOT_KEY = "chests";
    private static final String FIELD_OWNER = "owner";
    private static final String FIELD_PLAYERS_ALLOWED = "playersAllowed";

    private final File file;
    private final Logger logger;

    public YamlChestStorage(JavaPlugin plugin) {
        this(new File(plugin.getDataFolder(), FILE_NAME));
    }

    public YamlChestStorage(File file) {
        this(file, Logger.getLogger(YamlChestStorage.class.getName()));
    }

    public YamlChestStorage(File file, Logger logger) {
        this.file = file;
        this.logger = logger;
    }

    @Override
    public Collection<ChestModel> load() {
        List<ChestModel> result = new ArrayList<>();

        if (!file.exists()) {
            return result;
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);

        if (yaml.getConfigurationSection(ROOT_KEY) == null) {
            return result;
        }

        for (String idString : yaml.getConfigurationSection(ROOT_KEY).getKeys(false)) {
            try {
                UUID id = UUID.fromString(idString);

                String ownerString = yaml.getString(ROOT_KEY + "." + idString + "." + FIELD_OWNER);

                if (ownerString == null) {
                    continue;
                }

                UUID owner = UUID.fromString(ownerString);

                List<UUID> playersAllowed = new ArrayList<>();

                List<?> players = yaml.getList(ROOT_KEY + "." + idString + "." + FIELD_PLAYERS_ALLOWED);

                if (players != null) {
                    for (Object object : players) {
                        if (object instanceof String playerString) {
                            try {
                                playersAllowed.add(UUID.fromString(playerString));
                            } catch (IllegalArgumentException ignored) {
                            }
                        }
                    }
                }

                result.add(new ChestModel(id, owner, playersAllowed));

            } catch (IllegalArgumentException ignored) {
            }
        }

        return result;
    }

    @Override
    public void save(Collection<ChestModel> chests) {
        YamlConfiguration yaml = new YamlConfiguration();

        for (ChestModel chest : chests) {
            String base = ROOT_KEY + "." + chest.getId();

            yaml.set(base + "." + FIELD_OWNER, chest.getOwner().toString());

            List<String> playersAllowed = new ArrayList<>();

            for (UUID player : chest.getPlayersAllowed()) {
                playersAllowed.add(player.toString());
            }

            yaml.set(base + "." + FIELD_PLAYERS_ALLOWED, playersAllowed);
        }

        try {
            yaml.save(file);
        } catch (IOException ex) {
            logger.log(Level.SEVERE, "Could not save chests.yml", ex);
        }
    }
}