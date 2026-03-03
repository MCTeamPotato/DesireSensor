package me.kall.desiresensor.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

public final class SensorConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.DoubleValue REDUCTION = BUILDER.defineInRange("DesireItemReductionPercent", 0.50, 0.00, 1.00);

    private static final ForgeConfigSpec CONFIG = BUILDER.build();

    public static void register(@NotNull FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.COMMON, CONFIG);
    }

    public static boolean clear() {
        return ThreadLocalRandom.current().nextInt(1, 101) <= (int) (REDUCTION.get() * 100D);
    }
}
