package com.flasky.module;
public class ModeSetting extends Setting {
    public final String[] modes; public int index;
    public ModeSetting(String name, String... modes) { super(name); this.modes = modes; }
    public String get() { return modes[index]; }
    public void cycle() { index = (index + 1) % modes.length; }
}
