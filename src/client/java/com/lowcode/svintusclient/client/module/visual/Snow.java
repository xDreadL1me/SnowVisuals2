package com.lowcode.svintusclient.client.module.visual;

import com.lowcode.svintusclient.client.module.Category;
import com.lowcode.svintusclient.client.module.ModuleManager;
import com.lowcode.svintusclient.client.module.setting.ModeSetting;
import com.lowcode.svintusclient.client.module.setting.NumberSetting;

/** Все модули SnowVisuals и их настройки. */
public final class Snow {

    public static final SnowModule CHINA_HAT = visual("China Hat", "Конусная шляпа, видна от 3-го лица", true);
    public static final ModeSetting HAT_COLOR = color(CHINA_HAT);

    public static final SnowModule HALO = visual("Halo", "Нимб над головой", false);
    public static final ModeSetting HALO_COLOR = color(HALO);

    public static final SnowModule JUMP_CIRCLE = visual("Jump Circle", "Круг под ногами при прыжке", true);
    public static final ModeSetting JUMP_COLOR = color(JUMP_CIRCLE);
    public static final NumberSetting JUMP_RADIUS = JUMP_CIRCLE.setting(new NumberSetting("Радиус", 0.9f, 0.5f, 2f, 0.1f));

    public static final SnowModule TRAIL = visual("Trail", "След за игроком", false);
    public static final ModeSetting TRAIL_COLOR = color(TRAIL);

    public static final SnowModule TARGET_ESP = visual("Target ESP", "Орбита вокруг видимой цели после удара", true);
    public static final ModeSetting ESP_STYLE = TARGET_ESP.mode("Стиль", "Призраки", "Кольцо");
    public static final ModeSetting ESP_COLOR = color(TARGET_ESP);

    public static final SnowModule HIT_PARTICLES = visual("Hit Particles", "Вспышка частиц при ударе", true);
    public static final ModeSetting HIT_COLOR = color(HIT_PARTICLES);
    public static final NumberSetting HIT_COUNT = HIT_PARTICLES.setting(new NumberSetting("Количество", 24f, 8f, 60f, 4f));

    public static final SnowModule HIT_SOUND = visual("Hit Sound", "Звук при ударе", false);
    public static final NumberSetting HIT_PITCH = HIT_SOUND.setting(new NumberSetting("Тон", 1.8f, 0.5f, 2f, 0.1f));

    public static final SnowModule WINGS = cosmetic("Wings", "Крылья за спиной");
    public static final ModeSetting WINGS_STYLE = WINGS.mode("Стиль", "Ангел", "Демон", "Тема");
    public static final NumberSetting WINGS_SIZE = WINGS.setting(new NumberSetting("Размер", 1f, 0.6f, 1.6f, 0.1f));

    public static final SnowModule CROWN = cosmetic("Crown", "Золотая корона");

    public static final SnowModule PET = cosmetic("Spirit Pet", "Огонёк, который летает рядом");
    public static final ModeSetting PET_COLOR = color(PET);

    public static final SnowModule ATTACK_BAR = pvp("Attack Indicator", "Перезарядка удара под прицелом");
    public static final SnowModule CPS = pvp("CPS Counter", "Клики в секунду");
    public static final SnowModule COMBO = pvp("Combo Counter", "Серия ударов");

    private Snow() {
    }

    public static void init() {
    }

    private static SnowModule visual(String name, String description, boolean on) {
        return ModuleManager.register(new SnowModule(name, description, Category.VISUALS, on));
    }

    private static SnowModule cosmetic(String name, String description) {
        return ModuleManager.register(new SnowModule(name, description, Category.COSMETICS, false));
    }

    private static SnowModule pvp(String name, String description) {
        return ModuleManager.register(new SnowModule(name, description, Category.PVP, true));
    }

    private static ModeSetting color(SnowModule module) {
        return module.setting(SnowModule.colorSetting());
    }
}
