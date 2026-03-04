package me.kall.desiresensor;

import me.kall.desiresensor.config.SensorConfig;
import me.kall.desiresensor.network.DesireNetworker;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

@Mod(DesireSensor.MOD_ID)
public final class DesireSensor {
    public static final String MOD_ID = "desiresensor";
    public static final Logger LOGGER = LogManager.getLogger(DesireSensor.class);

    public DesireSensor(@NotNull FMLJavaModLoadingContext context) {
        DesireNetworker.register();
        SensorConfig.register(context);
    }
}
