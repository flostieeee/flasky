package com.flasky.module;
public class NumSetting extends Setting {
    public double value, min, max;
    public NumSetting(String name, double value, double min, double max) { super(name); this.value = value; this.min = min; this.max = max; }
    public void set(double v) { value = Math.round(Math.max(min, Math.min(max, v)) * 100.0) / 100.0; }
    public float f() { return (float) value; }
}
