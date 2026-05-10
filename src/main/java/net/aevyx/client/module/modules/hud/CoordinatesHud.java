package net.aevyx.client.module.modules.hud;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Coordinates HUD — displays XYZ position, facing direction, and nether/overworld equivalents.
 */
public class CoordinatesHud extends Module {

    public final Setting<Boolean> showNether;
    public final Setting<Boolean> showFacing;
    public final Setting<Boolean> showBiome;

    public int hudX = 5;
    public int hudY = 170;

    public double x, y, z;
    public String facing  = "N";
    public String biome   = "";
    public double netherX, netherZ;

    private static final String[] DIRECTIONS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    public CoordinatesHud() {
        super("Coordinates", "Displays XYZ position and direction.", Category.HUD);
        showNether = addSetting(Setting.ofBool("Nether Coords", "Show nether/overworld equivalent.", true));
        showFacing = addSetting(Setting.ofBool("Direction",     "Show cardinal facing direction.",   true));
        showBiome  = addSetting(Setting.ofBool("Biome",         "Show current biome name.",          false));
        setEnabled(true);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        PlayerEntity player = mc.player;

        x = player.getX();
        y = player.getY();
        z = player.getZ();

        // Facing direction from yaw
        float yaw = player.getYaw();
        yaw = ((yaw % 360) + 360) % 360;
        int index = (int) ((yaw + 22.5f) / 45f) % 8;
        facing = DIRECTIONS[index];

        // Nether ↔ Overworld conversion
        if (mc.world != null) {
            boolean inNether = mc.world.getRegistryKey() == net.minecraft.world.World.NETHER;
            if (inNether) {
                netherX = x;
                netherZ = z;
                // overworld equiv would be x*8, z*8
            } else {
                netherX = x / 8.0;
                netherZ = z / 8.0;
            }
        }

        // Biome name
        if (showBiome.getValue() && mc.world != null) {
            var biomeKey = mc.world.getBiome(player.getBlockPos()).getKey();
            biome = biomeKey.map(k -> k.getValue().getPath().replace('_', ' ')).orElse("Unknown");
        }
    }

    public String[] getLines() {
        java.util.List<String> lines = new java.util.ArrayList<>();
        lines.add(String.format("X: %.1f  Y: %.1f  Z: %.1f", x, y, z));
        if (showFacing.getValue())
            lines.add("Facing: " + facing);
        if (showNether.getValue())
            lines.add(String.format("Nether: %.1f / %.1f", netherX, netherZ));
        if (showBiome.getValue() && !biome.isEmpty())
            lines.add("Biome: " + biome);
        return lines.toArray(new String[0]);
    }
}
