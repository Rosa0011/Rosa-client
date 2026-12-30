package dev.nova;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class NovaClient implements ClientModInitializer {
    private static KeyBinding menuKey, zoomKey, totemKey;
    private static boolean wasOnGround = true;

    public static LivingEntity target;
    public static int targetTicks;

    public static boolean isZooming() {
        return Module.ZOOM.enabled && zoomKey != null && zoomKey.isPressed();
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        menuKey = register("Меню Nova", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoomKey = register("Зум", GLFW.GLFW_KEY_C);
        totemKey = register("Тотем в левую руку", GLFW.GLFW_KEY_G);

        HudRenderCallback.EVENT.register((context, tickCounter) -> Hud.render(context));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && entity instanceof LivingEntity living) {
                target = living;
                targetTicks = 100;
                if (Module.HIT_PARTICLES.enabled) {
                    for (int i = 0; i < 24; i++) {
                        world.addParticle(ParticleTypes.END_ROD,
                                living.getX(), living.getY() + living.getHeight() / 2, living.getZ(),
                                (world.random.nextDouble() - 0.5) * 0.4,
                                (world.random.nextDouble() - 0.5) * 0.4,
                                (world.random.nextDouble() - 0.5) * 0.4);
                    }
                }
            }
            return ActionResult.PASS;
        });
    }

    private static KeyBinding register(String name, int key) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(name, InputUtil.Type.KEYSYM, key, "Nova Visuals"));
    }

    private void tick(MinecraftClient client) {
        while (menuKey.wasPressed()) client.setScreen(new MenuScreen());
        if (client.player == null || client.world == null) {
            target = null;
            return;
        }
        if (targetTicks > 0 && --targetTicks == 0) target = null;

        while (totemKey.wasPressed()) {
            if (Module.TOTEM_SWAP.enabled) swapTotem(client);
        }
        Weather.tick(client);

        var p = client.player;
        boolean onGround = p.isOnGround();
        if (Module.JUMP_CIRCLE.enabled && wasOnGround && !onGround && p.getVelocity().y > 0) {
            for (int i = 0; i < 32; i++) {
                double a = Math.PI * 2 * i / 32;
                client.world.addParticle(ParticleTypes.END_ROD,
                        p.getX(), p.getY() + 0.05, p.getZ(),
                        Math.cos(a) * 0.12, 0, Math.sin(a) * 0.12);
            }
        }
        wasOnGround = onGround;

        boolean moving = p.getVelocity().horizontalLengthSquared() > 0.005;
        if (Module.TRAIL.enabled && moving && !client.options.getPerspective().isFirstPerson()) {
            client.world.addParticle(ParticleTypes.WITCH, p.getX(), p.getY() + 0.1, p.getZ(), 0, 0, 0);
        }
    }

    // Один обмен на одно нажатие: тотем из инвентаря в левую руку.
    private void swapTotem(MinecraftClient client) {
        var player = client.player;
        var handler = player.playerScreenHandler;
        if (client.interactionManager == null || player.currentScreenHandler != handler
                || player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        for (int slot = 9; slot <= 44; slot++) {
            if (handler.getSlot(slot).getStack().isOf(Items.TOTEM_OF_UNDYING)) {
                // 40 = слот левой руки
                client.interactionManager.clickSlot(handler.syncId, slot, 40, SlotActionType.SWAP, player);
                return;
            }
        }
    }
}
