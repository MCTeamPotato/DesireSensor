package me.kall.desiresensor;

import me.kall.desiresensor.cap.BookmarkData;
import me.kall.desiresensor.config.SensorConfig;
import me.kall.desiresensor.network.DesireNetworker;
import me.kall.duplicationless.ext.RegistryEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;

@Mod(DesireSensor.MOD_ID)
public final class DesireSensor {
    public static final String MOD_ID = "desiresensor";

    public DesireSensor(@NotNull FMLJavaModLoadingContext context) {
        DesireNetworker.register();
        SensorConfig.register(context);
        MinecraftForge.EVENT_BUS.addListener((LivingDropsEvent event) -> {
            if (event.getSource().getEntity() instanceof ServerPlayer player) {
                player.getCapability(BookmarkData.BookmarkProvider.BOOKMARK_DATA).ifPresent(bookmarkData -> {
                    Iterator<ItemEntity> drops = event.getDrops().iterator();
                    while (drops.hasNext()) {
                        ItemStack stack = drops.next().getItem();
                        if (stack.isEmpty()) continue;
                        ResourceLocation itemID = RegistryEntry.get(stack);
                        if (itemID.equals(RegistryEntry.NONE)) continue;
                        if (bookmarkData.contains(itemID) && SensorConfig.clear()) {
                            drops.remove();
                        }
                    }
                });
            }
        });
    }
}
