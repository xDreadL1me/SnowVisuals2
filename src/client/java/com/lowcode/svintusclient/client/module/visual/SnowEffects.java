package com.lowcode.svintusclient.client.module.visual;

import com.lowcode.svintusclient.client.SvintusclientClient;
import com.lowcode.svintusclient.client.gui.Theme;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;

/** Все эффекты рисуются частицами на клиенте: их видишь только ты. */
public final class SnowEffects {

    private static LivingEntity target;
    private static long lastHit;
    private static int combo;
    private static int ticks;
    private static boolean wasOnGround = true;
    private static double lastX, lastZ;

    private SnowEffects() {
    }

    public static int combo() {
        return combo;
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(SnowEffects::tick);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (world.isClient() && player == client.player && !player.isSpectator()
                    && entity instanceof LivingEntity living) {
                onHit(client, living);
            }
            return ActionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.of(SvintusclientClient.MOD_ID, "attack_bar"),
                (ctx, counter) -> drawAttackBar(ctx));
    }

    private static void drawAttackBar(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!Snow.ATTACK_BAR.isEnabled() || client.player == null || client.options.hudHidden) return;
        float charge = client.player.getAttackCooldownProgress(0f);
        if (charge >= 1f) return;
        int x = ctx.getScaledWindowWidth() / 2 - 12;
        int y = ctx.getScaledWindowHeight() / 2 + 10;
        ctx.fill(x, y, x + 24, y + 3, 0xB0101014);
        ctx.fill(x, y, x + (int) (24 * charge), y + 3, Theme.accent() | 0xFF000000);
    }

    private static void onHit(MinecraftClient client, LivingEntity living) {
        target = living;
        lastHit = System.currentTimeMillis();
        if (living.hurtTime == 0) combo++;
        if (Snow.HIT_PARTICLES.isEnabled()) {
            int color = SnowModule.rgb(Snow.HIT_COLOR);
            int count = Math.round(Snow.HIT_COUNT.get());
            for (int i = 0; i < count; i++) {
                dust(client, color, 0.9f,
                        living.getX() + Math.random() - 0.5,
                        living.getY() + Math.random() * living.getHeight(),
                        living.getZ() + Math.random() - 0.5);
            }
        }
        if (Snow.HIT_SOUND.isEnabled()) {
            client.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, Snow.HIT_PITCH.get());
        }
    }

    private static void dust(MinecraftClient client, int color, float size, double x, double y, double z) {
        client.world.addParticleClient(new DustParticleEffect(color, size), x, y, z, 0, 0, 0);
    }

    private static void ring(MinecraftClient client, int color, float size, double x, double y, double z,
                             double radius, int points) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points;
            dust(client, color, size, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius);
        }
    }

    private static void tick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null) {
            target = null;
            combo = 0;
            return;
        }
        if (client.isPaused()) return;
        ticks++;
        long now = System.currentTimeMillis();
        if (p.hurtTime > 0 || now - lastHit > 3000) combo = 0;
        if (target != null && (!target.isAlive() || target.isRemoved() || now - lastHit > 5000)) target = null;

        double x = p.getX(), y = p.getY(), z = p.getZ(), head = y + p.getHeight();

        if (Snow.JUMP_CIRCLE.isEnabled() && wasOnGround && !p.isOnGround() && p.getVelocity().y > 0) {
            ring(client, SnowModule.rgb(Snow.JUMP_COLOR), 0.8f, x, y - p.getVelocity().y + 0.1, z,
                    Snow.JUMP_RADIUS.get(), 36);
        }
        wasOnGround = p.isOnGround();

        boolean moved = Math.abs(x - lastX) + Math.abs(z - lastZ) > 0.05;
        lastX = x;
        lastZ = z;
        if (Snow.TRAIL.isEnabled() && moved) dust(client, SnowModule.rgb(Snow.TRAIL_COLOR), 1f, x, y + 0.1, z);

        if (Snow.TARGET_ESP.isEnabled() && target != null && p.canSee(target)) targetEsp(client);

        if (Snow.PET.isEnabled()) {
            double a = ticks * 0.08;
            double px = x + Math.cos(a) * 1.1, pz = z + Math.sin(a) * 1.1;
            double py = y + 1.5 + Math.sin(ticks * 0.15) * 0.2;
            dust(client, SnowModule.rgb(Snow.PET_COLOR), 1.4f, px, py, pz);
            if (ticks % 4 == 0) client.world.addParticleClient(ParticleTypes.END_ROD, px, py, pz, 0, 0, 0);
        }

        // Остальное закрывало бы обзор от первого лица
        if (client.options.getPerspective().isFirstPerson() || p.isInvisible() || ticks % 3 != 0) return;

        if (Snow.CHINA_HAT.isEnabled()) {
            int color = SnowModule.rgb(Snow.HAT_COLOR);
            for (int i = 0; i < 4; i++) ring(client, color, 0.45f, x, head + 0.05 + i * 0.09, z, 0.6 - i * 0.16, 22 - i * 5);
        }
        if (Snow.HALO.isEnabled()) ring(client, SnowModule.rgb(Snow.HALO_COLOR), 0.5f, x, head + 0.35, z, 0.3, 16);
        if (Snow.CROWN.isEnabled()) {
            ring(client, 0xFFC400, 0.45f, x, head + 0.08, z, 0.33, 20);
            for (int i = 0; i < 5; i++) {
                double a = Math.PI * 2 * i / 5;
                for (int k = 1; k <= 2; k++) {
                    dust(client, 0xFFC400, 0.45f, x + Math.cos(a) * 0.33, head + 0.08 + k * 0.09, z + Math.sin(a) * 0.33);
                }
            }
        }
        if (Snow.WINGS.isEnabled()) wings(client, p);
    }

    private static void targetEsp(MinecraftClient client) {
        int color = SnowModule.rgb(Snow.ESP_COLOR);
        double x = target.getX(), y = target.getY(), z = target.getZ(), height = target.getHeight();
        double wave = y + height * (0.5 + 0.45 * Math.sin(ticks * 0.2));
        if (Snow.ESP_STYLE.is("Кольцо")) {
            if (ticks % 2 == 0) ring(client, color, 0.6f, x, wave, z, 0.7, 24);
            return;
        }
        for (int i = 0; i < 3; i++) {
            double a = ticks * 0.35 + i * Math.PI * 2 / 3;
            dust(client, color, 0.8f, x + Math.cos(a) * 0.7, wave, z + Math.sin(a) * 0.7);
        }
    }

    private static void wings(MinecraftClient client, ClientPlayerEntity p) {
        int color = switch (Snow.WINGS_STYLE.get()) {
            case "Демон" -> 0xB0102A;
            case "Тема" -> Theme.accent() & 0xFFFFFF;
            default -> 0xFFFFFF;
        };
        double yaw = Math.toRadians(p.bodyYaw);
        double fx = -Math.sin(yaw), fz = Math.cos(yaw);
        double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
        double size = Snow.WINGS_SIZE.get();
        double flap = 1 + 0.12 * Math.sin(ticks * 0.15);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i <= 10; i++) {
                double u = i / 10.0;
                double out = (0.15 + u * 1.1 * size) * flap * side;
                double top = 1.25 + Math.sin(u * Math.PI * 0.75) * 0.65 * size;
                double bottom = 0.75 + u * u * 0.7 * size;
                double back = 0.28 + u * 0.25;
                for (int k = 0; k <= 2; k++) {
                    double h = bottom + (top - bottom) * k / 2.0;
                    dust(client, color, 0.55f, p.getX() + rx * out - fx * back, p.getY() + h, p.getZ() + rz * out - fz * back);
                }
            }
        }
    }
}
