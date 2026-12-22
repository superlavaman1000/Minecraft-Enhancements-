package com.rayner.enhancements.world;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.util.Scan;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Draws a 2D box, name and health bar around nearby entities. It registers
 * itself as a Fabric HUD element, so it renders on top of everything without
 * touching the world renderer or any mixins.
 */
public final class Esp extends Module implements HudElement {

    private static final double RANGE = 48.0D;
    private static final int COLOR = 0x66FFFFFF;
    private static final int HEALTH_COLOR = 0x8040C040;

    public Esp() {
        super("Esp", "Draws outlines, names and health for nearby entities.", Category.WORLD);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gui) {
        if (!isEnabled()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        for (Entity entity : Scan.within(RANGE, mc.player)) {
            drawEntity(gui, mc, entity);
        }
    }

    private void drawEntity(GuiGraphicsExtractor gui, Minecraft mc, Entity entity) {
        AABB box = entity.getBoundingBox();
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        int corners = 0;
        for (int i = 0; i < 8; i++) {
            double wx = (i & 1) == 0 ? box.minX : box.maxX;
            double wy = (i & 2) == 0 ? box.minY : box.maxY;
            double wz = (i & 4) == 0 ? box.minZ : box.maxZ;
            Vec3 screen = mc.gameRenderer.projectPointToScreen(new Vec3(wx, wy, wz));
            if (screen.z < 0.0D || screen.z > 1.0D) {
                continue;
            }
            double sx = (screen.x * 0.5D + 0.5D) * gui.guiWidth();
            double sy = (1.0D - (screen.y * 0.5D + 0.5D)) * gui.guiHeight();
            minX = Math.min(minX, sx);
            minY = Math.min(minY, sy);
            maxX = Math.max(maxX, sx);
            maxY = Math.max(maxY, sy);
            corners++;
        }
        if (corners == 0) {
            return;
        }
        int left = (int) Math.round(minX);
        int top = (int) Math.round(minY);
        int width = Math.max(1, (int) Math.round(maxX - minX));
        int height = Math.max(1, (int) Math.round(maxY - minY));
        gui.nextStratum();
        gui.outline(left, top, width, height, COLOR);
        drawHealthBar(gui, entity, left, top, height);
        drawLabel(gui, mc.font, entity, left, top, width);
    }

    private void drawHealthBar(GuiGraphicsExtractor gui, Entity entity, int left, int top, int height) {
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        float health = living.getHealth();
        float maxHealth = living.getMaxHealth();
        if (maxHealth <= 0.0F || health >= maxHealth) {
            return;
        }
        int barWidth = Math.max(1, Math.min(2, height / 8));
        int filled = Math.max(1, Math.round(barWidth * health / maxHealth));
        gui.fill(left - 2, top + (height - filled), barWidth, filled, HEALTH_COLOR);
    }

    private void drawLabel(GuiGraphicsExtractor gui, Font font, Entity entity, int left, int top, int width) {
        String name = entity.getName().getString();
        int x = left + (width - font.width(name)) / 2;
        gui.text(font, name, x, top - font.lineHeight - 1, 0xFFFFFFFF);
    }
}