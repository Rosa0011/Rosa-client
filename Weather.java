package dev.nova;

import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

public final class Weather {
    private static boolean forced = false;
    private static float serverRain = 0;

    public static void tick(MinecraftClient client) {
        var world = client.world;
        int mode = Config.weather();
        if (mode == 0) {
            if (forced) world.setRainGradient(serverRain);
            forced = false;
            return;
        }
        if (!forced) {
            serverRain = world.getRainGradient(1f);
            forced = true;
        }
        world.setRainGradient(mode == 1 ? 1f : 0f);
        if (mode == 1 || client.isPaused()) return;

        var random = world.random;
        for (int i = 0; i < 12; i++) {
            ParticleEffect particle;
            if (mode == 2) particle = ParticleTypes.CHERRY_LEAVES;
            else if (mode == 3) particle = ParticleTypes.SNOWFLAKE;
            else particle = new BlockStateParticleEffect(ParticleTypes.FALLING_DUST,
                    (random.nextBoolean() ? Blocks.ORANGE_CONCRETE_POWDER
                            : Blocks.YELLOW_CONCRETE_POWDER).getDefaultState());
            world.addParticle(particle,
                    client.player.getX() + (random.nextDouble() - 0.5) * 24,
                    client.player.getY() + 2 + random.nextDouble() * 8,
                    client.player.getZ() + (random.nextDouble() - 0.5) * 24,
                    0, -0.05, 0);
        }
    }
}
