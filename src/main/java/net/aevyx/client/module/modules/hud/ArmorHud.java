package net.aevyx.client.module.modules.hud;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

/**
 * Armor HUD — shows current armor durability bars below the standard hotbar.
 * Renders item icons + durability percentage for helmet, chestplate, leggings, boots.
 */
public class ArmorHud extends Module {

    public final Setting<Boolean> showDurability;
    public final Setting<Boolean> showPercentage;

    public int hudX = 5;
    public int hudY = 200;

    // Slot indices in player inventory: 39=helmet, 38=chest, 37=legs, 36=boots
    public ItemStack[] armorSlots = new ItemStack[4];

    public ArmorHud() {
        super("Armor HUD", "Displays your armor and durability.", Category.HUD);
        showDurability = addSetting(Setting.ofBool("Durability Bar", "Show durability progress bar.", true));
        showPercentage = addSetting(Setting.ofBool("Percentage",     "Show % text.",                  true));
        setEnabled(true);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        PlayerInventory inv = mc.player.getInventory();
        armorSlots[0] = inv.getArmorStack(3); // helmet
        armorSlots[1] = inv.getArmorStack(2); // chestplate
        armorSlots[2] = inv.getArmorStack(1); // leggings
        armorSlots[3] = inv.getArmorStack(0); // boots
    }

    /** Returns durability 0.0–1.0 for a given armor slot. */
    public float getDurabilityPercent(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return 0f;
        int max = stack.getMaxDamage();
        if (max == 0) return 1f;
        return 1f - ((float) stack.getDamage() / max);
    }

    /** Color-codes a durability float: red < 25%, yellow < 50%, green otherwise. */
    public int getDurabilityColor(float pct) {
        if (pct < 0.25f) return 0xFFFF5555;
        if (pct < 0.50f) return 0xFFFFFF55;
        return 0xFF55FF55;
    }
}
