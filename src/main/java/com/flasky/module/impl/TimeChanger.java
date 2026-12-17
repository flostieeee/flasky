package com.flasky.module.impl;

import com.flasky.module.Module;

import com.flasky.module.*;

/** Client-side time of day (does not change the server). */
public class TimeChanger extends Module {
    private final NumSetting time = add(new NumSetting("Time", 18000, 0, 24000));
    public TimeChanger() { super("Time Changer", Category.VISUALS); }
    @Override public void onTick() { if (mc.world != null) mc.world.setTimeOfDay((long) time.value); }
}
