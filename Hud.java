package dev.nova;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

public final class Hud {
    private static final int BG = 0xA0101018;
    private static final int WHITE = 0xFFFFFFFF;

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        int w = c.getScaledWindowWidth();
        int h = c.getScaledWindowHeight();

        if (Module.WATERMARK.enabled) panel(c, "Nova Visuals", 4, 4);
        if (Module.INFO.enabled) {
            panel(c, "FPS: " + mc.getCurrentFps(), 4, 20);
            panel(c, String.format("XYZ: %.0f %.0f %.0f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()), 4, 36);
        }
        if (Module.KEYSTROKES.enabled) {
            var o = mc.options;
            key(c, "W", o.forwardKey, 26, 56, 20);
            key(c, "A", o.leftKey, 4, 78, 20);
            key(c, "S", o.backKey, 26, 78, 20);
            key(c, "D", o.rightKey, 48, 78, 20);
            key(c, "ЛКМ", o.attackKey, 4, 100, 31);
            key(c, "ПКМ", o.useKey, 37, 100, 31);
        }
        if (Module.ARMOR.enabled) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int x = w / 2 + 100;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                c.drawItem(stack, x, h - 20);
                c.drawStackOverlay(mc.textRenderer, stack, x, h - 20);
                x += 18;
            }
        }
        if (Module.EFFECTS.enabled) {
            int y = h / 3;
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                int sec = e.getDuration() / 20;
                String time = e.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
                String text = e.getEffectType().value().getName().getString()
                        + " " + (e.getAmplifier() + 1) + "  " + time;
                panel(c, text, w - mc.textRenderer.getWidth(text) - 12, y);
                y += 16;
            }
        }
        LivingEntity t = NovaClient.target;
        if (Module.TARGET_HUD.enabled && t != null && t.isAlive()) {
            int x = w / 2 + 12, y = h / 2 + 12;
            c.fill(x, y, x + 120, y + 34, BG);
            c.fill(x, y, x + 2, y + 34, Config.accent());
            c.drawTextWithShadow(mc.textRenderer, t.getName().getString(), x + 8, y + 5, WHITE);
            c.drawTextWithShadow(mc.textRenderer, String.format("HP %.1f", t.getHealth()), x + 8, y + 17, WHITE);
            float part = Math.max(0, Math.min(1, t.getHealth() / t.getMaxHealth()));
            c.fill(x + 8, y + 28, x + 112, y + 31, 0xFF333340);
            c.fill(x + 8, y + 28, x + 8 + (int) (104 * part), y + 31, Config.accent());
        }
    }

    private static void panel(DrawContext c, String text, int x, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        c.fill(x, y, x + font.getWidth(text) + 8, y + 14, BG);
        c.fill(x, y, x + 2, y + 14, Config.accent());
        c.drawTextWithShadow(font, text, x + 5, y + 3, WHITE);
    }

    private static void key(DrawContext c, String label, KeyBinding key, int x, int y, int width) {
        var font = MinecraftClient.getInstance().textRenderer;
        c.fill(x, y, x + width, y + 20, key.isPressed() ? Config.accent() : BG);
        c.drawCenteredTextWithShadow(font, label, x + width / 2, y + 6, WHITE);
    }
}
