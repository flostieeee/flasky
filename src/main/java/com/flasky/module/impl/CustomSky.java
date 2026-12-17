package com.flasky.module.impl;

import com.flasky.module.Module;

import com.flasky.module.*;

public class CustomSky extends Module {
    public final ModeSetting mode = add(new ModeSetting("Sky", "Galaxy", "Celestial", "Sunset", "Aurora", "Rainbow"));
    public final BoolSetting stars = add(new BoolSetting("Always stars", true));
    public final NumSetting speed  = add(new NumSetting("Speed", 1.0, 0.1, 5.0));

    public CustomSky() { super("Custom Sky", Category.VISUALS); }

    private static int mix(int a, int b, double t) {
        t = Math.max(0, Math.min(1, t));
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (g << 8) | bl;
    }

    /** RGB (no alpha) sky colour for the current frame. */
    public int color() {
        double t = System.currentTimeMillis() / 1000.0 * speed.value;
        double w = (Math.sin(t * 0.35) + 1) / 2;
        double w2 = (Math.sin(t * 0.21 + 2) + 1) / 2;
        return switch (mode.get()) {
            case "Galaxy"    -> mix(mix(0x12002b, 0x3a0b6b, w), 0x0a1560, w2);
            case "Celestial" -> mix(mix(0x050b24, 0x0b3d6b, w), 0x35c8e8, w2 * 0.6);
            case "Sunset"    -> mix(mix(0x3b0f3f, 0xd2476b, w), 0xffa14a, w2 * 0.8);
            case "Aurora"    -> mix(mix(0x02101c, 0x0c6b4f, w), 0x6a2bd6, w2);
            default          -> java.awt.Color.HSBtoRGB((float) ((t * 0.05) % 1.0), 0.65f, 0.85f) & 0xFFFFFF;
        };
    }
}
