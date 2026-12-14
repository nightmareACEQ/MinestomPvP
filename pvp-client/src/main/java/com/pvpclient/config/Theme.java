package com.pvpclient.config;

/**
 * Visual theme matching the reference screenshot: very dark translucent panels,
 * rounded corners, pink/purple accents. Every color is user-configurable.
 */
public class Theme {
    private String name = "Pink";
    private int panelBackground = 0xE60D0D14;
    private int panelBorder = 0x22FFFFFF;
    private int moduleBackground = 0xFF1B1B24;
    private int moduleBackgroundHover = 0xFF262633;
    private int accentPrimary = 0xFFE879F9;
    private int accentSecondary = 0xFFC084FC;
    private int textPrimary = 0xFFF5F5FA;
    private int textSecondary = 0xFF9A9AA8;
    private int enabledDot = 0xFF4ADE80;
    private int disabledDot = 0xFFF87171;
    private int sliderFill = 0xFFE879F9;
    private int sliderTrack = 0xFF2A2A36;
    private float cornerRadius = 8.0f;
    private float guiScale = 1.0f;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPanelBackground() {
        return panelBackground;
    }

    public void setPanelBackground(int panelBackground) {
        this.panelBackground = panelBackground;
    }

    public int getPanelBorder() {
        return panelBorder;
    }

    public void setPanelBorder(int panelBorder) {
        this.panelBorder = panelBorder;
    }

    public int getModuleBackground() {
        return moduleBackground;
    }

    public void setModuleBackground(int moduleBackground) {
        this.moduleBackground = moduleBackground;
    }

    public int getModuleBackgroundHover() {
        return moduleBackgroundHover;
    }

    public void setModuleBackgroundHover(int moduleBackgroundHover) {
        this.moduleBackgroundHover = moduleBackgroundHover;
    }

    public int getAccentPrimary() {
        return accentPrimary;
    }

    public void setAccentPrimary(int accentPrimary) {
        this.accentPrimary = accentPrimary;
    }

    public int getAccentSecondary() {
        return accentSecondary;
    }

    public void setAccentSecondary(int accentSecondary) {
        this.accentSecondary = accentSecondary;
    }

    public int getTextPrimary() {
        return textPrimary;
    }

    public void setTextPrimary(int textPrimary) {
        this.textPrimary = textPrimary;
    }

    public int getTextSecondary() {
        return textSecondary;
    }

    public void setTextSecondary(int textSecondary) {
        this.textSecondary = textSecondary;
    }

    public int getEnabledDot() {
        return enabledDot;
    }

    public void setEnabledDot(int enabledDot) {
        this.enabledDot = enabledDot;
    }

    public int getDisabledDot() {
        return disabledDot;
    }

    public void setDisabledDot(int disabledDot) {
        this.disabledDot = disabledDot;
    }

    public int getSliderFill() {
        return sliderFill;
    }

    public void setSliderFill(int sliderFill) {
        this.sliderFill = sliderFill;
    }

    public int getSliderTrack() {
        return sliderTrack;
    }

    public void setSliderTrack(int sliderTrack) {
        this.sliderTrack = sliderTrack;
    }

    public float getCornerRadius() {
        return cornerRadius;
    }

    public void setCornerRadius(float cornerRadius) {
        this.cornerRadius = cornerRadius;
    }

    public float getGuiScale() {
        return guiScale;
    }

    public void setGuiScale(float guiScale) {
        this.guiScale = guiScale;
    }

    /** Built-in presets selectable from the Themes panel. */
    public static Theme preset(String presetName) {
        Theme theme = new Theme();
        switch (presetName) {
            case "Pink" -> {
                theme.name = "Pink";
                theme.accentPrimary = 0xFFE879F9;
                theme.accentSecondary = 0xFFC084FC;
                theme.sliderFill = 0xFFE879F9;
            }
            case "Purple" -> {
                theme.name = "Purple";
                theme.accentPrimary = 0xFFA855F7;
                theme.accentSecondary = 0xFF7C3AED;
                theme.sliderFill = 0xFFA855F7;
            }
            case "Rose" -> {
                theme.name = "Rose";
                theme.accentPrimary = 0xFFFB7185;
                theme.accentSecondary = 0xFFF43F5E;
                theme.sliderFill = 0xFFFB7185;
            }
            case "Cyan" -> {
                theme.name = "Cyan";
                theme.accentPrimary = 0xFF22D3EE;
                theme.accentSecondary = 0xFF38BDF8;
                theme.sliderFill = 0xFF22D3EE;
            }
            case "Emerald" -> {
                theme.name = "Emerald";
                theme.accentPrimary = 0xFF34D399;
                theme.accentSecondary = 0xFF10B981;
                theme.sliderFill = 0xFF34D399;
            }
            case "Amber" -> {
                theme.name = "Amber";
                theme.accentPrimary = 0xFFFBBF24;
                theme.accentSecondary = 0xFFF59E0B;
                theme.sliderFill = 0xFFFBBF24;
            }
            default -> {
                theme.name = presetName;
            }
        }
        return theme;
    }

    public static java.util.List<String> presetNames() {
        return java.util.List.of("Pink", "Purple", "Rose", "Cyan", "Emerald", "Amber");
    }
}
