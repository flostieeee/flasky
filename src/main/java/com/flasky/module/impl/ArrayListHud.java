package com.flasky.module.impl;

import com.flasky.module.Module;

import com.flasky.FlaskyClient;
import com.flasky.module.*;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** On-screen list of enabled modules + watermark. */
public class ArrayListHud extends Module {
    public ArrayListHud() { super("Module List", Category.VISUALS); }

    public void render(DrawContext ctx) {
        var tr = mc.textRenderer;
        ctx.drawTextWithShadow(tr, "flasky", 4, 4, 0xFFB38CFF);
        List<Module> on = new ArrayList<>();
        for (Module m : FlaskyClient.modules.modules) if (m.isEnabled() && m != this) on.add(m);
        on.sort(Comparator.comparingInt((Module m) -> tr.getWidth(m.name)).reversed());
        int y = 4, w = ctx.getScaledWindowWidth();
        for (Module m : on) {
            int tw = tr.getWidth(m.name);
            ctx.fill(w - tw - 8, y - 1, w, y + 10, 0x90101020);
            ctx.fill(w - 2, y - 1, w, y + 10, 0xFF8A5CFF);
            ctx.drawTextWithShadow(tr, m.name, w - tw - 5, y, 0xFFFFFFFF);
            y += 11;
        }
    }
}
