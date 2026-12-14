package com.pvpclient.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * A single HUD element. Every element is independently movable, resizable,
 * toggleable and color-configurable; positions persist via ConfigManager.
 */
public abstract class HudElement {
    private final String id;
    private final String displayName;
    private int x;
    private int y;
    private float scale = 1.0f;
    private boolean visible = true;
    private int width;
    private int height;

    protected HudElement(String id, String displayName, int defaultX, int defaultY) {
        this.id = id;
        this.displayName = displayName;
        this.x = defaultX;
        this.y = defaultY;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public float getScale() {
        return scale;
    }

    public void setScale(float scale) {
        this.scale = Math.max(0.5f, Math.min(2.5f, scale));
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public int width() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    protected void setSize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /** Renders the element at its current position. Returns the drawn size. */
    public abstract void render(GuiGraphicsExtractor context);

    /** Whether the element should render right now (module enabled, data available, ...). */
    public abstract boolean shouldRender();

    public boolean contains(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }
}
