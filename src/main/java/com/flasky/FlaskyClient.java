package com.flasky;

import com.flasky.gui.ClickGui;
import com.flasky.module.ModuleManager;
import com.flasky.module.impl.ArrayListHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class FlaskyClient implements ClientModInitializer {
    public static ModuleManager modules;
    private static KeyBinding openGui;

    @Override public void onInitializeClient() {
        modules = new ModuleManager();
        openGui = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.flasky.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.flasky"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openGui.wasPressed()) mc.setScreen(new ClickGui());
            if (mc.player != null) modules.tick();
        });

        ArrayListHud hud = modules.get(ArrayListHud.class);
        HudRenderCallback.EVENT.register((ctx, tick) -> { if (hud.isEnabled()) hud.render(ctx); });
    }
}
