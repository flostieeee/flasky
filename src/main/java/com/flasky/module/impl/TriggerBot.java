package com.flasky.module.impl;

import com.flasky.module.Module;

import com.flasky.module.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

import java.util.Random;

/** Hits whatever is under the crosshair once the weapon cooldown is full. */
public class TriggerBot extends Module {
    private final BoolSetting playersOnly = add(new BoolSetting("Players only", true));
    private final BoolSetting teams       = add(new BoolSetting("Ignore teammates", true));
    private final NumSetting  minCooldown = add(new NumSetting("Min cooldown", 0.92, 0.5, 1.0));
    private final Random rng = new Random();
    private float jitter = 0;

    public TriggerBot() { super("Trigger Bot", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (!(mc.crosshairTarget instanceof EntityHitResult hit) || hit.getType() != HitResult.Type.ENTITY) return;
        if (!(hit.getEntity() instanceof LivingEntity le) || !le.isAlive()) return;
        if (playersOnly.value && !(le instanceof PlayerEntity)) return;
        if (teams.value && mc.player.isTeammate(le)) return;

        if (mc.player.getAttackCooldownProgress(0.5f) >= Math.min(1f, minCooldown.f() + jitter)) {
            mc.interactionManager.attackEntity(mc.player, le);
            mc.player.swingHand(Hand.MAIN_HAND);
            jitter = rng.nextFloat() * 0.06f;
        }
    }
}
