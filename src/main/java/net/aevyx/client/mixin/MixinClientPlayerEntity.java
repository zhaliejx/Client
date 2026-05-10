package net.aevyx.client.mixin;

import net.aevyx.client.AevyxClient;
import net.aevyx.client.event.Events;
import net.aevyx.client.module.modules.hud.ComboCounter;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks client player tick to:
 *   1. Fire ClientTickEvent every tick.
 *   2. Notify ComboCounter when the player takes damage.
 */
@Mixin(ClientPlayerEntity.class)
public class MixinClientPlayerEntity {

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        AevyxClient client = AevyxClient.getInstance();
        if (client == null) return;
        client.getEventBus().post(new Events.ClientTickEvent());
    }

    @Inject(method = "damage", at = @At("HEAD"))
    private void onDamage(net.minecraft.entity.damage.DamageSource source, float amount, CallbackInfo ci) {
        AevyxClient client = AevyxClient.getInstance();
        if (client == null || amount <= 0) return;
        ComboCounter combo = (ComboCounter) client.getModuleManager().getModule("Combo Counter");
        if (combo != null && combo.isEnabled()) combo.onPlayerDamaged();
    }
}
