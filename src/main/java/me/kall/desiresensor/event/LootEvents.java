package me.kall.desiresensor.event;

import me.kall.desiresensor.DesireSensor;
import me.kall.desiresensor.cap.BookmarkData;
import me.kall.desiresensor.config.SensorConfig;
import me.kall.duplicationless.ext.RegistryEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;

@Mod.EventBusSubscriber(modid = DesireSensor.MOD_ID)
public class LootEvents {
    @SubscribeEvent
    public static void dropLootItems(@NotNull LivingDropsEvent event) {
        ServerPlayer player = null;
        DamageSource source = event.getSource();
        if (source.getEntity() instanceof ServerPlayer) player = (ServerPlayer) source.getEntity();
        if (source.getDirectEntity() instanceof ServerPlayer) player = (ServerPlayer) source.getDirectEntity();
        if (player == null) return;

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
}
