package com.flasky.module.impl;

import com.flasky.module.Module;

import com.flasky.module.*;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.Random;

/** "Legit" aura: vanilla reach, smooth rotations, attacks only on a full cooldown. */
public class KillAura extends Module {
    private final NumSetting range    = add(new NumSetting("Range", 3.0, 2.0, 6.0));
    private final NumSetting rotSpeed = add(new NumSetting("Rotation speed", 35, 5, 180));
    private final NumSetting fov      = add(new NumSetting("Aim FOV", 120, 30, 360));
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs    = add(new BoolSetting("Hostile mobs", false));
    private final BoolSetting walls   = add(new BoolSetting("Through walls", false));
    private final BoolSetting teams   = add(new BoolSetting("Ignore teammates", true));
    private final ModeSetting sort    = add(new ModeSetting("Sort", "Distance", "Health"));

    private final Random rng = new Random();
    private float needCooldown = 0.95f;
    public LivingEntity target;

    public KillAura() { super("Attack Aura", Category.COMBAT); }

    @Override public void onDisable() { target = null; }

    @Override public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null || !p.isAlive()) { target = null; return; }

        target = findTarget(p);
        if (target == null) return;

        rotate(p, target);

        if (angleTo(p, target) < 12f && p.getAttackCooldownProgress(0.5f) >= needCooldown) {
            mc.interactionManager.attackEntity(p, target);
            p.swingHand(Hand.MAIN_HAND);
            needCooldown = 0.92f + rng.nextFloat() * 0.08f;
        }
    }

    private LivingEntity findTarget(ClientPlayerEntity p) {
        Vec3d eye = p.getEyePos();
        return mc.world.getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(range.value + 1), e -> valid(p, e, eye))
                .stream()
                .min(sort.get().equals("Health")
                        ? Comparator.<LivingEntity>comparingDouble(LivingEntity::getHealth)
                        : Comparator.<LivingEntity>comparingDouble(e -> distToBox(eye, e.getBoundingBox())))
                .orElse(null);
    }

    private boolean valid(ClientPlayerEntity p, LivingEntity e, Vec3d eye) {
        if (e == p || !e.isAlive() || e.isInvisibleTo(p) && !(e instanceof PlayerEntity)) return false;
        boolean typeOk = (players.value && e instanceof PlayerEntity) || (mobs.value && e instanceof HostileEntity);
        if (!typeOk) return false;
        if (teams.value && p.isTeammate(e)) return false;
        if (distToBox(eye, e.getBoundingBox()) > range.value) return false;
        if (!walls.value && !p.canSee(e)) return false;
        return angleTo(p, e) <= fov.value / 2.0;
    }

    private static double distToBox(Vec3d v, Box b) {
        double dx = Math.max(Math.max(b.minX - v.x, 0), v.x - b.maxX);
        double dy = Math.max(Math.max(b.minY - v.y, 0), v.y - b.maxY);
        double dz = Math.max(Math.max(b.minZ - v.z, 0), v.z - b.maxZ);
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private static float[] rotationsTo(ClientPlayerEntity p, Entity e) {
        Vec3d eye = p.getEyePos();
        Vec3d to = e.getBoundingBox().getCenter();
        double dx = to.x - eye.x, dy = to.y - eye.y, dz = to.z - eye.z;
        double h = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, h));
        return new float[]{yaw, pitch};
    }

    private static float angleTo(ClientPlayerEntity p, Entity e) {
        float[] r = rotationsTo(p, e);
        float dy = MathHelper.wrapDegrees(r[0] - p.getYaw());
        float dp = r[1] - p.getPitch();
        return (float) Math.sqrt(dy * dy + dp * dp);
    }

    private void rotate(ClientPlayerEntity p, Entity e) {
        float[] r = rotationsTo(p, e);
        float max = rotSpeed.f() * (0.7f + rng.nextFloat() * 0.3f);
        float dy = MathHelper.clamp(MathHelper.wrapDegrees(r[0] - p.getYaw()), -max, max);
        float dp = MathHelper.clamp(r[1] - p.getPitch(), -max, max);
        p.setYaw(p.getYaw() + dy);
        p.setPitch(MathHelper.clamp(p.getPitch() + dp, -90f, 90f));
    }
}
