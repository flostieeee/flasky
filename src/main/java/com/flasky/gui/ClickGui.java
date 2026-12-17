package com.flasky.gui;

import com.flasky.module.Module;

import com.flasky.FlaskyClient;
import com.flasky.module.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class ClickGui extends Screen {
    private record Hit(int x, int y, int w, int h, BiConsumer<Double, Integer> action, NumSetting slider) {
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private static final int COL_W = 112, GAP = 10, ROW = 16, SROW = 14;
    private static final int BG = 0xE00F1022, ROW_ON = 0xFF2B3160, ROW_HOVER = 0x40FFFFFF, ACCENT = 0xFF8A5CFF;

    private final List<Hit> hits = new ArrayList<>();
    private Module expanded;
    private NumSetting dragging; private Hit dragHit;
    private String search = "";

    public ClickGui() { super(Text.literal("Flasky")); }

    @Override public boolean shouldPause() { return false; }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x70000000);
        hits.clear();
        Category[] cats = Category.values();
        int total = cats.length * COL_W + (cats.length - 1) * GAP;
        int x0 = (width - total) / 2, y0 = 28;

        for (int i = 0; i < cats.length; i++) {
            int x = x0 + i * (COL_W + GAP);
            List<Module> mods = new ArrayList<>();
            for (Module m : FlaskyClient.modules.byCategory(cats[i]))
                if (search.isEmpty() || m.name.toLowerCase().contains(search.toLowerCase())) mods.add(m);

            int h = 26;
            for (Module m : mods) { h += ROW; if (m == expanded) h += m.settings.size() * SROW + 2; }
            ctx.fill(x, y0, x + COL_W, y0 + h + 6, BG);
            ctx.drawCenteredTextWithShadow(textRenderer, cats[i].title, x + COL_W / 2, y0 + 8, 0xFFFFFFFF);

            int y = y0 + 24;
            for (Module m : mods) {
                boolean hover = mx >= x && mx < x + COL_W && my >= y && my < y + ROW;
                if (m.isEnabled()) ctx.fill(x + 3, y, x + COL_W - 3, y + ROW - 1, ROW_ON);
                if (hover) ctx.fill(x + 3, y, x + COL_W - 3, y + ROW - 1, ROW_HOVER);
                ctx.drawTextWithShadow(textRenderer, m.name, x + 8, y + 4, m.isEnabled() ? 0xFFFFFFFF : 0xFFB8BCD6);
                if (!m.settings.isEmpty()) ctx.drawTextWithShadow(textRenderer, "...", x + COL_W - 18, y + 3, 0xFF9AA0C8);
                final Module fm = m;
                hits.add(new Hit(x + 3, y, COL_W - 6, ROW, (d, b) -> {
                    if (b == 0) fm.toggle();
                    else if (b == 1 && !fm.settings.isEmpty()) expanded = expanded == fm ? null : fm;
                }, null));
                y += ROW;

                if (m == expanded) {
                    for (Setting s : m.settings) { drawSetting(ctx, s, x + 6, y, COL_W - 12, mx, my); y += SROW; }
                    y += 2;
                }
            }
        }

        // search box
        int sw = 140, sx = (width - sw) / 2, sy = height - 36;
        ctx.fill(sx, sy, sx + sw, sy + 18, BG);
        ctx.drawTextWithShadow(textRenderer, search.isEmpty() ? "Поиск" : search, sx + 6, sy + 5, search.isEmpty() ? 0xFF8A8FB0 : 0xFFFFFFFF);
    }

    private void drawSetting(DrawContext ctx, Setting s, int x, int y, int w, int mx, int my) {
        if (s instanceof BoolSetting b) {
            ctx.drawTextWithShadow(textRenderer, b.name, x, y + 3, 0xFFC9CCE6);
            ctx.fill(x + w - 10, y + 3, x + w, y + 11, b.value ? ACCENT : 0xFF3A3E66);
            hits.add(new Hit(x, y, w, SROW, (d, btn) -> b.value = !b.value, null));
        } else if (s instanceof ModeSetting m) {
            ctx.drawTextWithShadow(textRenderer, m.name, x, y + 3, 0xFFC9CCE6);
            String v = m.get();
            ctx.drawTextWithShadow(textRenderer, v, x + w - textRenderer.getWidth(v), y + 3, ACCENT);
            hits.add(new Hit(x, y, w, SROW, (d, btn) -> m.cycle(), null));
        } else if (s instanceof NumSetting n) {
            double t = (n.value - n.min) / (n.max - n.min);
            ctx.fill(x, y + SROW - 4, x + w, y + SROW - 2, 0xFF3A3E66);
            ctx.fill(x, y + SROW - 4, x + (int) (w * t), y + SROW - 2, ACCENT);
            ctx.drawTextWithShadow(textRenderer, n.name, x, y, 0xFFC9CCE6);
            String v = String.valueOf(n.value);
            ctx.drawTextWithShadow(textRenderer, v, x + w - textRenderer.getWidth(v), y, 0xFFFFFFFF);
            Hit h = new Hit(x, y, w, SROW, (d, btn) -> n.set(n.min + (n.max - n.min) * Math.max(0, Math.min(1, (d - x) / w))), n);
            hits.add(h);
        }
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        for (Hit h : hits) if (h.in(mx, my)) {
            h.action.accept(mx, button);
            if (h.slider != null) { dragging = h.slider; dragHit = h; }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null && dragHit != null) { dragHit.action.accept(mx, 0); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override public boolean mouseReleased(double mx, double my, int button) {
        dragging = null; dragHit = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override public boolean charTyped(char c, int mods) {
        if (c >= 32 && search.length() < 20) { search += c; return true; }
        return super.charTyped(c, mods);
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) { search = search.substring(0, search.length() - 1); return true; }
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
