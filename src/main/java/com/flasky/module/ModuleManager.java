package com.flasky.module;

import com.flasky.module.impl.*;
import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    public final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        modules.add(new KillAura());
        modules.add(new TriggerBot());
        modules.add(new PlayerESP());
        modules.add(new CustomSky());
        modules.add(new FullBright());
        modules.add(new TimeChanger());
        modules.add(new ArrayListHud());
    }

    public void tick() {
        for (Module m : modules) if (m.isEnabled()) m.onTick();
    }

    public <T extends Module> T get(Class<T> c) {
        for (Module m : modules) if (c.isInstance(m)) return c.cast(m);
        throw new IllegalStateException(c.getName());
    }

    public List<Module> byCategory(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules) if (m.category == c) out.add(m);
        return out;
    }
}
