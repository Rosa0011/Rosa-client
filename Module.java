package dev.nova;

public enum Module {
    WATERMARK("Ватермарка"),
    INFO("FPS и XYZ"),
    KEYSTROKES("Клавиши"),
    ARMOR("Броня"),
    EFFECTS("Зелья"),
    TARGET_HUD("Target HUD"),
    HIT_PARTICLES("Частицы удара"),
    JUMP_CIRCLE("Круг прыжка"),
    TRAIL("След (F5)"),
    ZOOM("Зум (C)"),
    TOTEM_SWAP("Тотем (G)");

    public final String title;
    public boolean enabled = true;

    Module(String title) { this.title = title; }

    static { TOTEM_SWAP.enabled = false; }
}
