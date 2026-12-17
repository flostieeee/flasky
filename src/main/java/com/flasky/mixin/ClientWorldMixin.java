package com.flasky.mixin;

import com.flasky.FlaskyClient;
import com.flasky.module.impl.CustomSky;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void flasky$skyColor(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Integer> cir) {
        CustomSky sky = FlaskyClient.modules.get(CustomSky.class);
        if (sky.isEnabled()) cir.setReturnValue(0xFF000000 | sky.color());
    }

    @Inject(method = "getStarBrightness", at = @At("HEAD"), cancellable = true)
    private void flasky$stars(float tickDelta, CallbackInfoReturnable<Float> cir) {
        CustomSky sky = FlaskyClient.modules.get(CustomSky.class);
        if (sky.isEnabled() && sky.stars.value) cir.setReturnValue(1.0f);
    }
}
