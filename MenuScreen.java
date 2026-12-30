package dev.nova;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final String NAME = "NOVA VISUALS"; // название клиента
    private static final String[] CATEGORIES = {"HUD", "Эффекты", "Прочее"};
    private static final Module[][] MODULES = {
            {Module.WATERMARK, Module.INFO, Module.KEYSTROKES, Module.ARMOR, Module.EFFECTS, Module.TARGET_HUD},
            {Module.HIT_PARTICLES, Module.JUMP_CIRCLE, Module.TRAIL},
            {Module.ZOOM, Module.TOTEM_SWAP}
    };
    private static final int COL = 104, GAP = 4, ROW = 17, W = 328, H = 192;

    public MenuScreen() { super(Text.literal("Nova Visuals")); }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private int colX(int col) { return left() + 4 + col * (COL + GAP); }
    private int rowY(int i) { return top() + 52 + i * ROW; }
    private int bottomY() { return top() + H - 22; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // Прямоугольник со срезанными углами
    private static void box(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 2, y, x + w - 2, y + h, color);
        c.fill(x, y + 2, x + 2, y + h - 2, color);
        c.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    // Плавный переход цвета акцента в белый
    private static int mix(int color, float t) {
        int r = (color >> 16) & 255, g = (color >> 8) & 255, b = color & 255;
        r += (int) ((255 - r) * t);
        g += (int) ((255 - g) * t);
        b += (int) ((255 - b) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private void drawName(DrawContext c) {
        var matrices = c.getMatrices();
        matrices.push();
        matrices.translate(width / 2f - textRenderer.getWidth(NAME), top() + 9, 0);
        matrices.scale(2, 2, 1);
        int x = 0;
        long time = System.currentTimeMillis();
        for (int i = 0; i < NAME.length(); i++) {
            String letter = String.valueOf(NAME.charAt(i));
            float wave = (float) (Math.sin(time / 300.0 - i * 0.5) + 1) / 2;
            c.drawTextWithShadow(textRenderer, letter, x, 0, mix(Config.accent(), wave * 0.7f));
            x += textRenderer.getWidth(letter);
        }
        matrices.pop();
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        box(c, left(), top(), W, H, 0xE80C0C14);
        c.fill(left() + 12, top() + 30, left() + W - 12, top() + 31, Config.accent());
        drawName(c);

        for (int col = 0; col < CATEGORIES.length; col++) {
            int x = colX(col);
            c.drawCenteredTextWithShadow(textRenderer, CATEGORIES[col], x + COL / 2, top() + 39, Config.accent());
            for (int i = 0; i < MODULES[col].length; i++) {
                Module m = MODULES[col][i];
                int y = rowY(i);
                boolean hover = inside(mouseX, mouseY, x, y, COL, ROW - 2);
                box(c, x, y, COL, ROW - 2, hover ? 0xFF262636 : 0xFF171722);
                c.drawTextWithShadow(textRenderer, m.title, x + 5, y + 4, m.enabled ? 0xFFFFFFFF : 0xFF77778A);
                // переключатель
                int sx = x + COL - 16;
                box(c, sx, y + 4, 12, 7, m.enabled ? Config.accent() : 0xFF3A3A4A);
                int knob = m.enabled ? sx + 6 : sx + 1;
                c.fill(knob, y + 5, knob + 5, y + 10, 0xFFFFFFFF);
            }
        }

        String[] labels = {"Цвет", "Небо: " + Config.skyName(), "Погода: " + Config.weatherName()};
        for (int i = 0; i < labels.length; i++) {
            int x = colX(i);
            boolean hover = inside(mouseX, mouseY, x, bottomY(), COL, ROW);
            box(c, x, bottomY(), COL, ROW, hover ? 0xFF2E2E42 : 0xFF1F1F2E);
            c.drawCenteredTextWithShadow(textRenderer, labels[i], x + COL / 2, bottomY() + 5,
                    i == 0 ? Config.accent() : 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int col = 0; col < MODULES.length; col++) {
                for (int i = 0; i < MODULES[col].length; i++) {
                    if (inside(mouseX, mouseY, colX(col), rowY(i), COL, ROW - 2)) {
                        MODULES[col][i].enabled = !MODULES[col][i].enabled;
                        return true;
                    }
                }
            }
            for (int i = 0; i < 3; i++) {
                if (inside(mouseX, mouseY, colX(i), bottomY(), COL, ROW)) {
                    if (i == 0) Config.nextColor();
                    else if (i == 1) Config.nextSky();
                    else Config.nextWeather();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
