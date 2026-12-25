package com.lowcode.svintusclient.client.module.visual;

import com.lowcode.svintusclient.client.gui.Theme;
import com.lowcode.svintusclient.client.module.Category;
import com.lowcode.svintusclient.client.module.Module;
import com.lowcode.svintusclient.client.module.setting.ModeSetting;
import com.lowcode.svintusclient.client.module.setting.Setting;

public class SnowModule extends Module {

    public SnowModule(String name, String description, Category category, boolean on) {
        super(name, description, category);
        if (on) enableByDefault();
    }

    public <T extends Setting<?>> T setting(T setting) {
        return add(setting);
    }

    public ModeSetting mode(String name, String... modes) {
        return add(new ModeSetting(name, modes));
    }

    public static ModeSetting colorSetting() {
        return new ModeSetting("Цвет", "Тема", "Белый", "Голубой", "Красный", "Золотой");
    }

    public static int rgb(ModeSetting color) {
        return switch (color.get()) {
            case "Белый" -> 0xFFFFFF;
            case "Голубой" -> 0x7FD4FF;
            case "Красный" -> 0xD0142C;
            case "Золотой" -> 0xFFC400;
            default -> Theme.accent() & 0xFFFFFF;
        };
    }
}
