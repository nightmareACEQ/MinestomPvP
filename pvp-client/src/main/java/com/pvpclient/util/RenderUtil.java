package com.pvpclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/**
 * Rounded-rectangle and text helpers that reproduce the reference GUI look:
 * dark translucent panels, soft corners, pink/purple accents.
 */
public final class RenderUtil {
    private RenderUtil() {
    }

    public static void drawRoundedRect(DrawContext context, int x, int y, int width, int height, float radius, int color) {
        if (width <= 0 || height <= 0) {
            return;
        }
        int r = (int) Math.min(radius, Math.min(width, height) / 2.0f);
        // Body
        context.fill(x + r, y, x + width - r, y + height, color);
        context.fill(x, y + r, x + width, y + height - r, color);
        // Corners (approximate circles with stacked fills)
        if (r > 0) {
            for (int i = 0; i < r; i++) {
                int inset = (int) Math.ceil(r - Math.sqrt(r * r - (r - i) * (r - i)));
                context.fill(x + inset, y + i, x + r, y + i + 1, color);
                context.fill(x + width - r, y + i, x + width - inset, y + i + 1, color);
                context.fill(x + inset, y + height - i - 1, x + r, y + height - i, color);
                context.fill(x + width - r, y + height - i - 1, x + width - inset, y + height - i, color);
            }
        }
    }

    public static void drawRoundedBorder(DrawContext context, int x, int y, int width, int height, float radius, int color) {
        int r = (int) Math.min(radius, Math.min(width, height) / 2.0f);
        context.fill(x + r, y, x + width - r, y + 1, color);
        context.fill(x + r, y + height - 1, x + width - r, y + height, color);
        context.fill(x, y + r, x + 1, y + height - r, color);
        context.fill(x + width - 1, y + r, x + width, y + height - r, color);
        if (r > 0) {
            for (int i = 0; i < r; i++) {
                int inset = (int) Math.ceil(r - Math.sqrt(r * r - (r - i) * (r - i)));
                context.fill(x + inset, y + i, x + r, y + i + 1, color);
                context.fill(x + width - r, y + i, x + width - inset, y + i + 1, color);
                context.fill(x + inset, y + height - i - 1, x + r, y + height - i, color);
                context.fill(x + width - r, y + height - i - 1, x + width - inset, y + height - i, color);
            }
        }
    }

    public static void drawShadow(DrawContext context, int x, int y, int width, int height, float radius) {
        drawRoundedRect(context, x + 2, y + 3, width, height, radius, 0x40000000);
    }

    public static int lerpColor(int from, int to, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        int a = lerpChannel((from >>> 24) & 0xFF, (to >>> 24) & 0xFF, t);
        int r = lerpChannel((from >> 16) & 0xFF, (to >> 16) & 0xFF, t);
        int g = lerpChannel((from >> 8) & 0xFF, (to >> 8) & 0xFF, t);
        int b = lerpChannel(from & 0xFF, to & 0xFF, t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int lerpChannel(int from, int to, float t) {
        return Math.round(from + (to - from) * t);
    }

    public static void drawText(DrawContext context, TextRenderer textRenderer, String text, int x, int y, int color) {
        context.drawText(textRenderer, text, x, y, color, true);
    }

    public static void drawCenteredText(DrawContext context, TextRenderer textRenderer, String text, int centerX, int y, int color) {
        int width = textRenderer.getWidth(text);
        context.drawText(textRenderer, text, centerX - width / 2, y, color, true);
    }

    public static boolean isHovered(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    public static String keyName(int keyCode) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN) {
            return "None";
        }
        String name = org.lwjgl.glfw.GLFW.glfwGetKeyName(keyCode, 0);
        if (name == null) {
            return "Key " + keyCode;
        }
        return name.toUpperCase();
    }
}
