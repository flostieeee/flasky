package com.flasky.mixin;

import com.flasky.FlaskyClient;
import com.flasky.module.impl.PlayerESP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void flasky$espColor(CallbackInfoReturnable<Integer> cir) {
        PlayerESP esp = FlaskyClient.modules.get(PlayerESP.class);
        if (esp.isEnabled() && (Object) this instanceof PlayerEntity) cir.setReturnValue(esp.color());
    }
}
