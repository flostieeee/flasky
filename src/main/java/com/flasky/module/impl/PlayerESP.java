package com.flasky.module.impl;

import com.flasky.module.Module;

import com.flasky.module.*;
import net.minecraft.entity.player.PlayerEntity;

/** Glow-outline ESP (visible through walls). Colour is applied by EntityMixin. */
public class PlayerESP extends Module {
    public final NumSetting red   = add(new NumSetting("Red", 120, 0, 255));
    public final NumSetting green = add(new NumSetting("Green", 90, 0, 255));
    public final NumSetting blue  = add(new NumSetting("Blue", 255, 0, 255));
    public final BoolSetting rainbow = add(new BoolSetting("Rainbow", false));

    public PlayerESP() { super("See Invisibles ESP", Category.VISUALS); }

    public int color() {
        if (rainbow.value) return java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f, 0.8f, 1f) & 0xFFFFFF;
        return ((int) red.value << 16) | ((int) green.value << 8) | (int) blue.value;
    }

    @Override public void onTick() {
        if (mc.world == null) return;
        for (PlayerEntity p : mc.world.getPlayers()) if (p != mc.player) p.setGlowing(true);
    }

    @Override public void onDisable() {
        if (mc.world == null) return;
        for (PlayerEntity p : mc.world.getPlayers()) p.setGlowing(false);
    }
}
