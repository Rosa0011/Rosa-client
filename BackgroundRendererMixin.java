package dev.nova.mixin;

import dev.nova.Config;
import net.minecraft.client.render.BackgroundRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {
    // Цвет горизонта. require = 0: если метод не найдётся, игра не упадёт.
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true, require = 0)
    private static void nova$fog(CallbackInfoReturnable<Vector4f> cir) {
        if (!Config.customSky()) return;
        int c = Config.skyColor();
        cir.setReturnValue(new Vector4f(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f,
                (c & 255) / 255f, cir.getReturnValue().w));
    }
}
