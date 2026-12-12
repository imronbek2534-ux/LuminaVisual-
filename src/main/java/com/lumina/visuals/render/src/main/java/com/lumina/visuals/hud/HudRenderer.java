package com.lumina.visuals.hud;

import com.lumina.visuals.LuminaClient;
import com.lumina.visuals.waypoint.Waypoint;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

import java.util.Collection;

public class HudRenderer {

    public static void render(DrawContext context, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        if (LuminaClient.MODULES.isEnabled("watermark_hud")) {
            renderWatermark(context, mc);
        }
        if (LuminaClient.MODULES.isEnabled("inventory_hud")) {
            renderTransparentInventory(context, mc);
        }
        if (LuminaClient.MODULES.isEnabled("armor_hud")) {
            renderArmorHud(context, mc);
        }
        if (LuminaClient.MODULES.isEnabled("potion_hud")) {
            renderPotionHud(context, mc);
        }
        if (LuminaClient.MODULES.isEnabled("combat_hud")) {
            renderCombatHud(context, mc);
        }
        if (LuminaClient.MODULES.isEnabled("crosshair")) {
            renderCustomCrosshair(context, mc);
        }
        if (LuminaClient.MODULES.isEnabled("waypoints_enabled")) {
            renderWaypointHud(context, mc);
        }
    }

    private static void renderWatermark(DrawContext context, MinecraftClient mc) {
        String nick = mc.getSession().getUsername();
        int fps = mc.getCurrentFps();
        String serverIp = mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address : "Singleplayer";
        String text = String.format("LUMINA  |  %s  |  %d FPS  |  %s", nick, fps, serverIp);

        int w = mc.textRenderer.getWidth(text) + 16;
        int x = (mc.getWindow().getScaledWidth() - w) / 2;
        int y = 8;

        context.fill(x, y, x + w, y + 18, 0xAA0E121C);
        context.fill(x, y, x + w, y + 2, 0xFF6C63FF);
        context.drawTextWithShadow(mc.textRenderer, text, x + 8, y + 5, 0xFFFFFFFF);
    }

    private static void renderTransparentInventory(DrawContext context, MinecraftClient mc) {
        int x = 10;
        int y = mc.getWindow().getScaledHeight() - 72;
        int w = 168;
        int h = 60;

        context.fill(x, y, x + w, y + h, 0x5510141F);
        context.drawBorder(x, y, w, h, 0x66FFFFFF);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int slotIndex = 9 + row * 9 + col;
                ItemStack stack = mc.player.getInventory().getStack(slotIndex);
                if (!stack.isEmpty()) {
                    int ix = x + 4 + col * 18;
                    int iy = y + 4 + row * 18;
                    context.drawItem(stack, ix, iy);
                    context.drawStackOverlay(mc.textRenderer, stack, ix, iy);
                }
            }
        }
    }

    private static void renderArmorHud(DrawContext context, MinecraftClient mc) {
        int x = mc.getWindow().getScaledWidth() / 2 + 96;
        int y = mc.getWindow().getScaledHeight() - 22;
        for (ItemStack armor : mc.player.getArmorItems()) {
            if (!armor.isEmpty()) {
                context.fill(x - 1, y - 1, x + 17, y + 17, 0x550E121C);
                context.drawItem(armor, x, y);
                context.drawStackOverlay(mc.textRenderer, armor, x, y);
                x += 20;
            }
        }
    }

    private static void renderPotionHud(DrawContext context, MinecraftClient mc) {
        Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
        if (effects.isEmpty()) return;

        int x = 10;
        int y = 40;
        for (StatusEffectInstance effect : effects) {
            String name = effect.getEffectType().value().getName().getString();
            int sec = effect.getDuration() / 20;
            String line = String.format("%s (%d:%02d)", name, sec / 60, sec % 60);
            int w = mc.textRenderer.getWidth(line) + 12;
            context.fill(x, y, x + w, y + 15, 0x8810141F);
            context.fill(x, y, x + 2, y + 15, 0xFF00D2FF);
            context.drawTextWithShadow(mc.textRenderer, line, x + 6, y + 4, 0xFFFFFFFF);
            y += 18;
        }
    }

    private static void renderCombatHud(DrawContext context, MinecraftClient mc) {
        HitResult hit = mc.crosshairTarget;
        if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
            Entity target = ((EntityHitResult) hit).getEntity();
            if (target instanceof LivingEntity living) {
                int x = mc.getWindow().getScaledWidth() / 2 + 20;
                int y = mc.getWindow().getScaledHeight() / 2 + 20;
                int w = 130;
                int h = 36;
                context.fill(x, y, x + w, y + h, 0xAA10141F);
                context.drawBorder(x, y, w, h, 0xFFFF6584);
                context.drawTextWithShadow(mc.textRenderer, living.getName().getString(), x + 8, y + 6, 0xFFFFFFFF);

                float hpRatio = Math.max(0f, Math.min(1f, living.getHealth() / living.getMaxHealth()));
                int barW = (int) ((w - 16) * hpRatio);
                context.fill(x + 8, y + 22, x + w - 8, y + 28, 0x66000000);
                context.fill(x + 8, y + 22, x + 8 + barW, y + 28, 0xFFFF6584);
            }
        }
    }

    private static void renderCustomCrosshair(DrawContext context, MinecraftClient mc) {
        int cx = mc.getWindow().getScaledWidth() / 2;
        int cy = mc.getWindow().getScaledHeight() / 2;
        int color = 0xFF00FFAA;
        context.fill(cx - 5, cy, cx - 2, cy + 1, color);
        context.fill(cx + 3, cy, cx + 6, cy + 1, color);
        context.fill(cx, cy - 5, cx + 1, cy - 2, color);
        context.fill(cx, cy + 3, cx + 1, cy + 6, color);
    }

    private static void renderWaypointHud(DrawContext context, MinecraftClient mc) {
        int y = 40;
        int rightX = mc.getWindow().getScaledWidth() - 10;
        for (Waypoint wp : LuminaClient.WAYPOINTS.getWaypoints()) {
            double dist = Math.sqrt(
                    Math.pow(wp.getX() - mc.player.getX(), 2) +
                    Math.pow(wp.getY() - mc.player.getY(), 2) +
                    Math.pow(wp.getZ() - mc.player.getZ(), 2)
            );
            String label = String.format("%s — %.1fm [%.0f, %.0f, %.0f]", wp.getName(), dist, wp.getX(), wp.getY(), wp.getZ());
            int w = mc.textRenderer.getWidth(label) + 12;
            context.fill(rightX - w, y, rightX, y + 15, 0x8810141F);
            context.fill(rightX - 2, y, rightX, y + 15, wp.getColor());
            context.drawTextWithShadow(mc.textRenderer, label, rightX - w + 6, y + 4, 0xFFFFFFFF);
            y += 18;
        }
    }
}
