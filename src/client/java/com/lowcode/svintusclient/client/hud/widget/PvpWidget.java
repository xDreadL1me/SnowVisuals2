package com.lowcode.svintusclient.client.hud.widget;

import com.lowcode.svintusclient.client.gui.Theme;
import com.lowcode.svintusclient.client.hud.HudDraw;
import com.lowcode.svintusclient.client.hud.HudWidget;
import com.lowcode.svintusclient.client.module.visual.Snow;
import com.lowcode.svintusclient.client.module.visual.SnowEffects;
import com.lowcode.svintusclient.client.render.font.Fonts;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayDeque;
import java.util.Deque;

public class PvpWidget extends HudWidget {

    private static final float H = 16f, SIZE = 6.4f;
    private final Deque<Long> clicks = new ArrayDeque<>();
    private boolean wasDown;
    private String text = "";

    public PvpWidget() {
        super("pvp", "PvP инфо", 0f, 0.8f);
    }

    @Override
    public boolean isVisible() {
        return Snow.CPS.isEnabled() || Snow.COMBO.isEnabled();
    }

    @Override
    public void setVisible(boolean visible) {
        Snow.CPS.setEnabled(visible);
        Snow.COMBO.setEnabled(visible);
    }

    @Override
    protected void layout(boolean editing) {
        MinecraftClient client = MinecraftClient.getInstance();
        long now = System.currentTimeMillis();
        boolean down = client.currentScreen == null && client.options.attackKey.isPressed();
        if (down && !wasDown) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();

        StringBuilder s = new StringBuilder();
        if (Snow.CPS.isEnabled()) s.append(clicks.size()).append(" CPS");
        if (Snow.COMBO.isEnabled()) {
            if (s.length() > 0) s.append("  ·  ");
            s.append(SnowEffects.combo()).append(" combo");
        }
        text = s.toString();
        w = Fonts.SEMIBOLD.width(text, SIZE) + 14f;
        h = H;
    }

    @Override
    protected void draw(DrawContext ctx, boolean editing) {
        HudDraw.glass(ctx, x, y, w, h, 6f);
        Fonts.SEMIBOLD.drawCentered(ctx, text, x + 7f, y + h / 2f, SIZE, Theme.TEXT);
    }
}
