package com.lowcode.svintusclient.client.hud.widget;

import com.lowcode.svintusclient.client.gui.Theme;
import com.lowcode.svintusclient.client.hud.HudDraw;
import com.lowcode.svintusclient.client.hud.HudWidget;
import com.lowcode.svintusclient.client.module.ModuleManager;
import com.lowcode.svintusclient.client.render.font.Fonts;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PotionsWidget extends HudWidget {

    private static final float W = 110f, LINE = 12f, SIZE = 6.2f;
    private record Row(String name, String time) {
    }
    private final List<Row> rows = new ArrayList<>();

    public PotionsWidget() {
        super("potions", "Зелья", 0f, 0.45f);
    }

    @Override
    public boolean isVisible() {
        return ModuleManager.HUD.potionHud.get();
    }

    @Override
    public void setVisible(boolean visible) {
        ModuleManager.HUD.potionHud.set(visible);
    }

    @Override
    protected void layout(boolean editing) {
        rows.clear();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            for (StatusEffectInstance effect : client.player.getStatusEffects()) {
                int sec = effect.getDuration() / 20;
                String time = effect.isInfinite() ? "--:--" : String.format(Locale.ROOT, "%d:%02d", sec / 60, sec % 60);
                String name = effect.getEffectType().value().getName().getString() + " " + (effect.getAmplifier() + 1);
                rows.add(new Row(name, time));
            }
        }
        if (rows.isEmpty() && editing) rows.add(new Row("Зелья", "0:00"));
        w = W;
        h = Math.max(1, rows.size()) * LINE + 4f;
    }

    @Override
    protected void draw(DrawContext ctx, boolean editing) {
        if (rows.isEmpty()) return;
        HudDraw.glass(ctx, x, y, w, h, 6f);
        float cy = y + 2f + LINE / 2f;
        for (Row row : rows) {
            Fonts.REGULAR.drawCentered(ctx, Fonts.REGULAR.trim(row.name, SIZE, w - 40f), x + 7f, cy, SIZE, Theme.TEXT);
            Fonts.SEMIBOLD.drawCentered(ctx, row.time, x + w - 7f - Fonts.SEMIBOLD.width(row.time, SIZE), cy, SIZE, Theme.accent());
            cy += LINE;
        }
    }
}
