# Aevyx Client
### Premium Minecraft 1.21.1 PvP Client — Fabric Mod

> Fully legitimate. No cheats. FPS-focused. MojoLauncher compatible.

---

## ⚠️ Version Note
This client targets **Minecraft 1.21.1** (Fabric). The version `1.21.11`
does not exist in the official Minecraft release history. If you need
a different 1.21.x version (e.g. 1.21.4), update these three lines
in `gradle.properties`:

```properties
minecraft_version=1.21.4
yarn_mappings=1.21.4+build.8
fabric_version=0.110.0+1.21.4
```

---

## 📋 Requirements

| Tool        | Version     |
|-------------|-------------|
| Java        | 21+         |
| Gradle      | 8.x (via wrapper) |
| Fabric Loader | 0.16.5+  |
| MojoLauncher | Latest     |

---

## 🏗️ Build Instructions

### 1. Clone / extract the project
```bash
cd AevyxClient
```

### 2. Build the mod JAR
```bash
# Windows
gradlew.bat build

# Linux / macOS
./gradlew build
```

The output JAR will be at:
```
build/libs/aevyx-client-1.0.0.jar
```

### 3. Install

**Standard Fabric install:**
1. Install Fabric Loader 0.16.5 for Minecraft 1.21.1 via the [Fabric Installer](https://fabricmc.net/use/installer/).
2. Copy `aevyx-client-1.0.0.jar` into `.minecraft/mods/`.
3. Also copy `fabric-api-0.102.0+1.21.1.jar` into `.minecraft/mods/` (required dependency).
4. Launch the Fabric 1.21.1 profile.

**MojoLauncher install:**
1. In MojoLauncher, create a new instance → Minecraft 1.21.1 → Fabric loader.
2. Open the instance's mods folder.
3. Drop in `aevyx-client-1.0.0.jar` + Fabric API JAR.
4. Launch — Aevyx initializes automatically.

---

## 🎮 Default Keybinds

| Key            | Action                        |
|----------------|-------------------------------|
| `Right Shift`  | Open ClickGUI                 |
| `C` (hold)     | Zoom                          |
| `Module bind`  | Set per-module in ClickGUI    |

---

## 🗂️ Module List

### HUD
| Module         | Default | Description                          |
|----------------|---------|--------------------------------------|
| FPS Counter    | ON      | Current FPS with color coding        |
| CPS Counter    | ON      | Left/right clicks per second         |
| Ping Display   | ON      | Server latency in ms                 |
| Keystrokes     | ON      | WASD + LMB/RMB visual overlay        |
| Armor HUD      | ON      | Armor slots + durability bars        |
| Potion HUD     | ON      | Active effects + time remaining      |
| Coordinates    | ON      | XYZ, direction, nether equivalent    |
| Combo Counter  | ON      | Hit streak with auto-reset           |
| Session Stats  | OFF     | Kills, deaths, K/D, session time     |
| Crosshair      | OFF     | Custom crosshair (replaces vanilla)  |

### PvP
| Module         | Default | Description                          |
|----------------|---------|--------------------------------------|
| Hit Color      | ON      | Custom hit flash color on enemies    |
| Block Hit      | ON      | 1.8-style arm swing while blocking   |

### Movement
| Module         | Default | Description                          |
|----------------|---------|--------------------------------------|
| Toggle Sprint  | ON      | Auto-sprint without holding key      |
| Toggle Sneak   | OFF     | Hold sneak state without key         |
| Zoom           | ON      | Smooth cinematic zoom (hold C)       |

### Render
| Module         | Default | Description                          |
|----------------|---------|--------------------------------------|
| Fullbright     | OFF     | Max gamma — removes darkness         |
| Entity Culling | ON      | Skip off-screen entity rendering     |
| Particle Limiter | ON   | Cap particles per frame for FPS      |

### Visual
| Module         | Default | Description                          |
|----------------|---------|--------------------------------------|
| Motion Blur    | OFF     | Temporal motion blur effect          |
| Time Changer   | OFF     | Client-side sky time override        |

---

## ⚙️ Configuration

Config is saved automatically to:
```
.minecraft/aevyx/config.json
```

Profiles are stored at:
```
.minecraft/aevyx/profiles/<name>.json
```

---

## 🏛️ Architecture Overview

```
AevyxClient (entrypoint)
├── EventBus           — pub/sub system (KeyPress, Tick, RenderHud, …)
├── ModuleManager      — registers + dispatches all modules
├── ConfigManager      — JSON load/save with profile support
├── HudRenderer        — draws all enabled HUD modules each frame
│
├── module/
│   ├── Module         — abstract base (enable/disable/tick/settings)
│   ├── Category       — HUD, PvP, Movement, Render, Visual, Misc
│   ├── setting/       — typed Setting<T> (bool, int, double, string)
│   └── modules/       — all feature modules
│
├── mixin/             — Mixin hooks into Minecraft internals
│   ├── MixinInGameHud      — injects HUD rendering
│   ├── MixinGameRenderer   — FOV override (Zoom), frame reset
│   ├── MixinKeyboard       — keybind dispatch, ClickGUI open
│   ├── MixinMouseHandler   — mouse clicks + scroll (CPS, Zoom)
│   ├── MixinClientPlayerEntity — tick events, damage events
│   ├── MixinWorldRenderer  — frustum capture (Entity Culling)
│   ├── MixinEntityRenderer — cull skip + hit color
│   └── MixinParticleManager — particle cap
│
└── gui/
    ├── hud/HudRenderer       — per-module draw calls
    └── screens/AevyxClickGui — draggable module manager GUI
```

---

## 🚫 What This Client NEVER Does

- No KillAura / Reach / Velocity / AimAssist
- No AutoClicker / TriggerBot / AntiKnockback
- No Xray / ESP / Fly / Scaffold
- No packet manipulation
- No memory injection or DLL hooking
- No data collection or telemetry
- No server-protection bypass

---

## 🛠️ Extending the Client

### Add a new module:
1. Create `src/.../module/modules/<category>/YourModule.java`
2. Extend `Module`, call `super(name, description, Category.X)`
3. Add `register(new YourModule())` in `ModuleManager.registerAll()`
4. If it needs rendering, add a draw call in `HudRenderer.render()`
5. If it needs game hooks, add a new `@Mixin` class + entry in `aevyx.mixins.json`

### Add a new setting:
```java
public final Setting<Integer> myValue = addSetting(
    Setting.ofInt("My Value", "What it does.", 50, 0, 100)
);
```

---

## 📦 Credits

Built by **Aevyx** — legitimate PvP tooling, no compromises.

Framework: Fabric API + Mixin  
Renderer: Minecraft DrawContext (1.21.1)  
Build: Gradle + fabric-loom
