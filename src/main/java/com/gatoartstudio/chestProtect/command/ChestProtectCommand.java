package com.gatoartstudio.chestProtect.command;

import com.gatoartstudio.chestProtect.helper.ChestHelper;
import com.gatoartstudio.chestProtect.helper.ComponentHelper;
import com.gatoartstudio.chestProtect.model.ChestModel;
import com.gatoartstudio.chestProtect.service.ChestProtectService;
import com.gatoartstudio.chestProtect.service.ConfigService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.UUID;

public class ChestProtectCommand implements CommandExecutor, TabCompleter {
    private static final TextColor RED = TextColor.color(0xff0000);
    private static final TextColor GREEN = TextColor.color(0x00ff00);
    private static final TextColor YELLOW = TextColor.color(0xFFE600);

    private final ChestProtectService chestProtectService;
    private final ConfigService configService;
    private final JavaPlugin plugin;

    public ChestProtectCommand(ChestProtectService chestProtectService, ConfigService configService, JavaPlugin plugin) {
        this.chestProtectService = chestProtectService;
        this.configService = configService;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Solo los jugadores pueden usar este comando.").color(RED));
            return true;
        }

        if (args.length == 0) {
            sendUsage(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "add" -> handleAdd(player, args);
            case "remove" -> handleRemove(player, args);
            case "info" -> handleInfo(player, args);
            case "list" -> handleList(player);
            case "count" -> handleCount(player);
            case "removeprotection" -> handleRemoveProtection(player, args);
            case "admin" -> handleAdmin(player, args);
            default -> sendUsage(player);
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return List.of();

        if (args.length == 1) {
            return List.of("add", "remove", "info", "list", "count", "removeprotection", "admin");
        }

        if (args.length == 2) {
            return switch (args[0].toLowerCase()) {
                case "add" -> getOnlinePlayerNames();
                case "remove" -> getRemoveTabComplete(player);
                case "info", "removeprotection" -> {
                    String filter = args[1].toLowerCase();
                    yield getPlayerChests(player).stream()
                            .map(c -> c.getId().toString())
                            .filter(id -> id.contains(filter))
                            .toList();
                }
                case "admin" -> List.of("info", "remove", "list", "count", "save", "reload");
                default -> List.of();
            };
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("admin")) {
            return switch (args[1].toLowerCase()) {
                case "info", "remove" -> {
                    String filter = args[2].toLowerCase();
                    yield chestProtectService.getChestsProtect().stream()
                            .map(c -> c.getId().toString())
                            .filter(id -> id.contains(filter))
                            .toList();
                }
                case "list", "count" -> getOnlinePlayerNames();
                case "save", "reload" -> List.of("chests", "config", "all");
                default -> List.of();
            };
        }

        return List.of();
    }

    private void handleAdd(Player player, String[] args) {
        if (args.length < 2) {
            sendUsage(player);
            return;
        }

        Chest chest = getChestFromLook(player);
        if (chest == null) {
            player.sendMessage(Component.text("Debes estar mirando un cofre.").color(RED));
            return;
        }

        if (!chestProtectService.isProtected(chest)) {
            player.sendMessage(Component.text("Este cofre no esta protegido.").color(RED));
            return;
        }

        if (!chestProtectService.isOwnerOfChestProtect(chest, player)) {
            player.sendMessage(Component.text("No eres el dueno de este cofre.").color(RED));
            return;
        }

        UUID targetUuid = ChestHelper.getPlayerUuidByName(args[1]);
        if (targetUuid == null) {
            player.sendMessage(Component.text("Jugador no encontrado: " + args[1]).color(RED));
            return;
        }

        UUID chestId = chestProtectService.getProtectChestId(chest);
        ChestModel chestModel = chestProtectService.getChestProtect(chestId);
        if (chestModel == null) return;

        if (chestModel.playerIsAllowed(targetUuid)) {
            player.sendMessage(Component.text(args[1] + " ya tiene acceso a este cofre.").color(YELLOW));
            return;
        }

        chestModel.addPlayer(targetUuid);
        player.sendMessage(Component.text(args[1] + " ahora puede acceder a este cofre.").color(GREEN));
    }

    private void handleRemove(Player player, String[] args) {
        if (args.length < 2) {
            sendUsage(player);
            return;
        }

        Chest chest = getChestFromLook(player);
        if (chest == null) {
            player.sendMessage(Component.text("Debes estar mirando un cofre.").color(RED));
            return;
        }

        if (!chestProtectService.isProtected(chest)) {
            player.sendMessage(Component.text("Este cofre no esta protegido.").color(RED));
            return;
        }

        if (!chestProtectService.isOwnerOfChestProtect(chest, player)) {
            player.sendMessage(Component.text("No eres el dueno de este cofre.").color(RED));
            return;
        }

        UUID targetUuid = ChestHelper.getPlayerUuidByName(args[1]);
        if (targetUuid == null) {
            player.sendMessage(Component.text("Jugador no encontrado: " + args[1]).color(RED));
            return;
        }

        UUID chestId = chestProtectService.getProtectChestId(chest);
        ChestModel chestModel = chestProtectService.getChestProtect(chestId);
        if (chestModel == null) return;

        if (!chestModel.playerIsAllowed(targetUuid)) {
            player.sendMessage(Component.text(args[1] + " no tiene acceso a este cofre.").color(YELLOW));
            return;
        }

        chestModel.removePlayer(targetUuid);
        player.sendMessage(Component.text("Acceso removido para " + args[1] + ".").color(GREEN));
    }

    private void handleInfo(Player player, String[] args) {
        ChestModel chestModel = null;

        if (args.length >= 2) {
            try {
                UUID uuid = UUID.fromString(args[1]);
                chestModel = chestProtectService.getChestProtect(uuid);
            } catch (IllegalArgumentException e) {
                player.sendMessage(Component.text("UUID invalido: " + args[1]).color(RED));
                return;
            }
        } else {
            Chest chest = getChestFromLook(player);
            if (chest == null) {
                player.sendMessage(Component.text("Debes estar mirando un cofre o proporcionar un UUID.").color(RED));
                return;
            }
            if (!chestProtectService.isProtected(chest)) {
                player.sendMessage(Component.text("Este cofre no esta protegido.").color(RED));
                return;
            }
            UUID chestId = chestProtectService.getProtectChestId(chest);
            chestModel = chestProtectService.getChestProtect(chestId);
        }

        if (chestModel == null) {
            player.sendMessage(Component.text("Cofre no encontrado.").color(RED));
            return;
        }

        if (!chestModel.getOwner().equals(player.getUniqueId()) && !player.hasPermission("chestprotect.admin")) {
            player.sendMessage(Component.text("No tienes permiso para ver este cofre.").color(RED));
            return;
        }

        String ownerName = ChestHelper.getOwnerNameOfChestProtect(chestModel);
        List<String> playersAllowNames = ChestHelper.getPlayersAllowNameOfChestProtect(chestModel);
        player.sendMessage(ComponentHelper.buildComponentInfoOfChest(ownerName, chestModel.getId(), playersAllowNames));
    }

    private void handleList(Player player) {
        List<ChestModel> playerChests = getPlayerChests(player);
        if (playerChests.isEmpty()) {
            player.sendMessage(Component.text("No tienes cofres protegidos.").color(YELLOW));
            return;
        }
        String ownerName = ChestHelper.getOwnerNameOfChestProtect(playerChests.getFirst());
        player.sendMessage(ComponentHelper.buildComponentChestList(ownerName, playerChests));
    }

    private void handleCount(Player player) {
        long count = getPlayerChests(player).size();
        String ownerName = Bukkit.getOfflinePlayer(player.getUniqueId()).getName();
        player.sendMessage(ComponentHelper.buildComponentChestCount(ownerName, (int) count));
    }

    private void handleRemoveProtection(Player player, String[] args) {
        Chest chest = null;
        ChestModel chestModel = null;

        if (args.length >= 2) {
            try {
                UUID uuid = UUID.fromString(args[1]);
                chestModel = chestProtectService.getChestProtect(uuid);
            } catch (IllegalArgumentException e) {
                player.sendMessage(Component.text("UUID invalido: " + args[1]).color(RED));
                return;
            }
        } else {
            chest = getChestFromLook(player);
            if (chest == null) {
                player.sendMessage(Component.text("Debes estar mirando un cofre o proporcionar un UUID.").color(RED));
                return;
            }
            if (!chestProtectService.isProtected(chest)) {
                player.sendMessage(Component.text("Este cofre no esta protegido.").color(RED));
                return;
            }
            UUID chestId = chestProtectService.getProtectChestId(chest);
            chestModel = chestProtectService.getChestProtect(chestId);
        }

        if (chestModel == null) {
            player.sendMessage(Component.text("Cofre no encontrado.").color(RED));
            return;
        }

        if (!chestModel.getOwner().equals(player.getUniqueId()) && !player.hasPermission("chestprotect.admin")) {
            player.sendMessage(Component.text("No eres el dueno de este cofre.").color(RED));
            return;
        }

        if (chest != null) {
            chestProtectService.updateChestDate(chest, c -> {
                c.getPersistentDataContainer().remove(chestProtectService.getKeyProtectChestId());
                c.update();
            });
        }

        chestProtectService.removeChestProtect(chestModel.getId());
        returnKeyToPlayer(player);
        player.sendMessage(Component.text("Proteccion removida del cofre: " + chestModel.getId()).color(GREEN));
    }

    private void handleAdmin(Player player, String[] args) {
        if (!player.hasPermission("chestprotect.admin")) {
            player.sendMessage(Component.text("No tienes permiso para usar comandos de administrador.").color(RED));
            return;
        }

        if (args.length < 2) {
            player.sendMessage(Component.text("Uso: /cp admin <info|remove|list|count|save|reload> [argumentos]").color(RED));
            return;
        }

        switch (args[1].toLowerCase()) {
            case "info" -> handleAdminInfo(player, args);
            case "remove" -> handleAdminRemove(player, args);
            case "list" -> handleAdminList(player, args);
            case "count" -> handleAdminCount(player, args);
            case "save" -> handleAdminSave(player, args);
            case "reload" -> handleAdminReload(player, args);
            default -> player.sendMessage(Component.text("Subcomando invalido: " + args[1]).color(RED));
        }
    }

    private void handleAdminInfo(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage(Component.text("Uso: /cp admin info <uuid>").color(RED));
            return;
        }

        try {
            UUID uuid = UUID.fromString(args[2]);
            ChestModel chestModel = chestProtectService.getChestProtect(uuid);
            if (chestModel == null) {
                player.sendMessage(Component.text("Cofre no encontrado.").color(RED));
                return;
            }

            String ownerName = ChestHelper.getOwnerNameOfChestProtect(chestModel);
            List<String> playersAllowNames = ChestHelper.getPlayersAllowNameOfChestProtect(chestModel);
            player.sendMessage(ComponentHelper.buildComponentInfoOfChest(ownerName, chestModel.getId(), playersAllowNames));
        } catch (IllegalArgumentException e) {
            player.sendMessage(Component.text("UUID invalido: " + args[2]).color(RED));
        }
    }

    private void handleAdminRemove(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage(Component.text("Uso: /cp admin remove <uuid>").color(RED));
            return;
        }

        try {
            UUID uuid = UUID.fromString(args[2]);
            ChestModel chestModel = chestProtectService.getChestProtect(uuid);
            if (chestModel == null) {
                player.sendMessage(Component.text("Cofre no encontrado.").color(RED));
                return;
            }

            chestProtectService.removeChestProtect(uuid);
            returnKeyToPlayer(player);
            player.sendMessage(Component.text("Proteccion removida del cofre: " + uuid).color(GREEN));
        } catch (IllegalArgumentException e) {
            player.sendMessage(Component.text("UUID invalido: " + args[2]).color(RED));
        }
    }

    private void handleAdminList(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage(Component.text("Uso: /cp admin list <jugador>").color(RED));
            return;
        }

        UUID targetUuid = ChestHelper.getPlayerUuidByName(args[2]);
        if (targetUuid == null) {
            player.sendMessage(Component.text("Jugador no encontrado: " + args[2]).color(RED));
            return;
        }

        List<ChestModel> chests = chestProtectService.getChestsProtect().stream()
                .filter(c -> c.getOwner().equals(targetUuid))
                .toList();

        if (chests.isEmpty()) {
            player.sendMessage(Component.text(args[2] + " no tiene cofres protegidos.").color(YELLOW));
            return;
        }

        String ownerName = ChestHelper.getOwnerNameOfChestProtect(chests.getFirst());
        player.sendMessage(ComponentHelper.buildComponentChestList(ownerName, chests));
    }

    private void handleAdminCount(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage(Component.text("Uso: /cp admin count <jugador>").color(RED));
            return;
        }

        UUID targetUuid = ChestHelper.getPlayerUuidByName(args[2]);
        if (targetUuid == null) {
            player.sendMessage(Component.text("Jugador no encontrado: " + args[2]).color(RED));
            return;
        }

        long count = chestProtectService.getChestsProtect().stream()
                .filter(c -> c.getOwner().equals(targetUuid))
                .count();

        String ownerName = ChestHelper.getOwnerNameOfChestProtect(
                new ChestModel(UUID.randomUUID(), targetUuid));
        player.sendMessage(ComponentHelper.buildComponentChestCount(ownerName, (int) count));
    }

    private void handleAdminSave(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage(Component.text("Uso: /cp admin save <chests|config|all>").color(RED));
            return;
        }

        switch (args[2].toLowerCase()) {
            case "chests" -> {
                chestProtectService.saveChests();
                player.sendMessage(Component.text("Cofres guardados en disco.").color(GREEN));
            }
            case "config" -> {
                configService.saveConfig();
                player.sendMessage(Component.text("Configuracion guardada en disco.").color(GREEN));
            }
            case "all" -> {
                chestProtectService.saveChests();
                configService.saveConfig();
                player.sendMessage(Component.text("Cofres y configuracion guardados en disco.").color(GREEN));
            }
            default ->
                player.sendMessage(Component.text("Opcion invalida: " + args[2] + ". Usa chests, config o all.").color(RED));
        }
    }

    private void handleAdminReload(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage(Component.text("Uso: /cp admin reload <chests|config|all>").color(RED));
            return;
        }

        switch (args[2].toLowerCase()) {
            case "chests" -> {
                chestProtectService.reloadChests();
                player.sendMessage(Component.text("Cofres recargados desde disco.").color(GREEN));
            }
            case "config" -> {
                configService.loadConfig();
                try {
                    chestProtectService.setKeyProtectChest(configService.createTool());
                    player.sendMessage(Component.text("Configuracion recargada desde disco.").color(GREEN));
                } catch (IllegalArgumentException e) {
                    plugin.getComponentLogger().error(e.getMessage());
                    player.sendMessage(Component.text("Error al recargar config: " + e.getMessage()).color(RED));
                }
            }
            case "all" -> {
                chestProtectService.reloadChests();
                configService.loadConfig();
                try {
                    chestProtectService.setKeyProtectChest(configService.createTool());
                    player.sendMessage(Component.text("Cofres y configuracion recargados desde disco.").color(GREEN));
                } catch (IllegalArgumentException e) {
                    plugin.getComponentLogger().error(e.getMessage());
                    player.sendMessage(Component.text("Error al recargar config: " + e.getMessage()).color(RED));
                }
            }
            default ->
                player.sendMessage(Component.text("Opcion invalida: " + args[2] + ". Usa chests, config o all.").color(RED));
        }
    }

    private void returnKeyToPlayer(Player player) {
        ItemStack key = chestProtectService.getItemKeyProtectChest();
        if (key == null) return;

        ItemStack returnKey = key.clone();
        returnKey.setAmount(1);
        player.getInventory().addItem(returnKey);
    }

    private Chest getChestFromLook(Player player) {
        Block block = player.getTargetBlockExact(5);
        if (block == null) return null;
        if (!(block.getState() instanceof Chest chest)) return null;
        return chest;
    }

    private List<ChestModel> getPlayerChests(Player player) {
        return chestProtectService.getChestsProtect().stream()
                .filter(c -> c.getOwner().equals(player.getUniqueId()))
                .toList();
    }

    private List<String> getRemoveTabComplete(Player player) {
        Chest chest = getChestFromLook(player);
        if (chest == null || !chestProtectService.isProtected(chest) ||
                !chestProtectService.isOwnerOfChestProtect(chest, player)) {
            return getOnlinePlayerNames();
        }

        UUID chestId = chestProtectService.getProtectChestId(chest);
        ChestModel chestModel = chestProtectService.getChestProtect(chestId);
        if (chestModel == null) return getOnlinePlayerNames();

        return ChestHelper.getPlayersAllowNameOfChestProtect(chestModel);
    }

    private List<String> getOnlinePlayerNames() {
        return Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .toList();
    }

    private void sendUsage(Player player) {
        player.sendMessage(Component.text("=== ChestProtect ===").color(YELLOW));
        player.sendMessage(Component.text("/cp add <jugador> - Agregar jugador al cofre").color(GREEN));
        player.sendMessage(Component.text("/cp remove <jugador> - Quitar jugador del cofre").color(GREEN));
        player.sendMessage(Component.text("/cp info [uuid] - Info del cofre").color(GREEN));
        player.sendMessage(Component.text("/cp list - Listar tus cofres").color(GREEN));
        player.sendMessage(Component.text("/cp count - Contar tus cofres").color(GREEN));
        player.sendMessage(Component.text("/cp removeprotection [uuid] - Remover proteccion").color(GREEN));

        if (player.hasPermission("chestprotect.admin")) {
            player.sendMessage(Component.text("=== Admin ===").color(YELLOW));
            player.sendMessage(Component.text("/cp admin info <uuid>").color(GREEN));
            player.sendMessage(Component.text("/cp admin remove <uuid>").color(GREEN));
            player.sendMessage(Component.text("/cp admin list <jugador>").color(GREEN));
            player.sendMessage(Component.text("/cp admin count <jugador>").color(GREEN));
            player.sendMessage(Component.text("/cp admin save <chests|config|all>").color(GREEN));
            player.sendMessage(Component.text("/cp admin reload <chests|config|all>").color(GREEN));
        }
    }
}
