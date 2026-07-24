# ChestProtect

A Minecraft Paper plugin (1.26.x) for chest protection with a configurable key item.

**Authors:** GatoArtStudio
**Website:** https://gatoartstudio.com
**Build:** Maven (`mvn clean package`) - Java 25, Paper API 26.1.2

---

## English

### Description

ChestProtect allows players to lock their chests using a configurable key item. Protected chests can only be opened by the owner and players they explicitly authorize. Explosions, pistons, hoppers, and block breaking are all blocked on protected chests.

### Features

- **Chest locking** - Sneak + right-click with the key item to protect a chest
- **Access control** - Add/remove players with `/cp add` and `/cp remove`
- **Full protection** - Blocks breaking, explosions, pistons, hoppers, and unauthorized opening
- **Persistence** - Data stored in `chests.yml` and `config.yml`
- **ItemsAdder support** - Custom items can be used as keys via ItemsAdder integration
- **Commands** - Full set of player and admin commands with tab completion

### Commands

Player commands (`/cp` alias for `/chestprotect`):

- `/cp add <player>` - Add a player to the allowed list of the chest you are looking at
- `/cp remove <player>` - Remove a player from the allowed list
- `/cp info [uuid]` - Show chest info (owner, UUID, allowed players)
- `/cp list` - List your protected chest UUIDs
- `/cp count` - Count your protected chests
- `/cp removeprotection [uuid]` - Remove protection from a chest

Admin commands (requires `chestprotect.admin`):

- `/cp admin info <uuid>` - View any protected chest info
- `/cp admin remove <uuid>` - Remove protection from any chest
- `/cp admin list <player>` - List all chests of a player
- `/cp admin count <player>` - Count a player's chests
- `/cp admin save <chests|config|all>` - Save data to disk
- `/cp admin reload <chests|config|all>` - Reload data from disk

### How to Protect a Chest

1. Obtain the key item (default: `minecraft:stick`)
2. Sneak + right-click on an empty chest with the key in hand
3. The chest is now protected with a UUID

To view chest info: Sneak + right-click on a protected chest **without** the key.

### Permissions

- `chestprotect.use` - Allows basic player commands (default: true)
- `chestprotect.admin` - Allows admin commands (default: op)
- `chestprotect.bypass` - Bypass protection on any chest (default: op)

### Configuration

```yaml
tool:
  id: "minecraft:stick"
```

The `tool.id` can be a Minecraft material or an ItemsAdder custom item.

### Dependencies

- **Paper API** 26.1.2+ (required)
- **ItemsAdder API** 4.0.17 (optional)

---

## Espanol

### Descripcion

ChestProtect es un plugin para Paper 1.26.x que permite a los jugadores proteger sus cofres usando un item configurable como llave. Los cofres protegidos solo pueden ser abiertos por el dueno y los jugadores que ellos autoricen explcitamente. Las explosiones, pistones, tolvas y la rotura estan bloqueados en los cofres protegidos.

### Caracteristicas

- **Bloqueo de cofres** - Agachate + clic derecho con la llave para proteger un cofre
- **Control de acceso** - Agrega/remueve jugadores con `/cp add` y `/cp remove`
- **Proteccion completa** - Bloquea rotura, explosiones, pistones, tolvas y apertura no autorizada
- **Persistencia** - Datos almacenados en `chests.yml` y `config.yml`
- **Soporte ItemsAdder** - Items personalizados pueden usarse como llave
- **Comandos** - Juego completo de comandos para jugadores y administradores con autocompletado

### Comandos

Comandos de jugador (`/cp` es alias de `/chestprotect`):

- `/cp add <jugador>` - Agrega un jugador a la lista de permitidos del cofre que miras
- `/cp remove <jugador>` - Remueve un jugador de la lista de permitidos
- `/cp info [uuid]` - Muestra informacion del cofre (dueno, UUID, jugadores permitidos)
- `/cp list` - Lista los UUIDs de tus cofres protegidos
- `/cp count` - Cuenta tus cofres protegidos
- `/cp removeprotection [uuid]` - Remueve la proteccion de un cofre

Comandos de administrador (requiere `chestprotect.admin`):

- `/cp admin info <uuid>` - Ver informacion de cualquier cofre protegido
- `/cp admin remove <uuid>` - Remover proteccion de cualquier cofre
- `/cp admin list <jugador>` - Listar todos los cofres de un jugador
- `/cp admin count <jugador>` - Contar los cofres de un jugador
- `/cp admin save <chests|config|all>` - Guardar datos a disco
- `/cp admin reload <chests|config|all>` - Recargar datos desde disco

### Como Proteger un Cofre

1. Obtn el item configurado como llave (por defecto: `minecraft:stick`)
2. Agachate (Shift) y haz clic derecho en el cofre vacio con la llave en la mano
3. El cofre queda protegido con un UUID

Para ver info del cofre: Agachate + clic derecho en el cofre protegido **sin** la llave.

### Permisos

- `chestprotect.use` - Permite comandos basicos de jugador (default: true)
- `chestprotect.admin` - Permite comandos de administrador (default: op)
- `chestprotect.bypass` - Evita la proteccion en cualquier cofre (default: op)

### Configuracion

```yaml
tool:
  id: "minecraft:stick"
```

`tool.id` puede ser un material de Minecraft o un item personalizado de ItemsAdder.

### Dependencias

- **Paper API** 26.1.2+ (requerido)
- **ItemsAdder API** 4.0.17 (opcional)
