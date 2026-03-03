package me.kall.desiresensor.mixin;

import me.kall.desiresensor.cap.BookmarkData;
import me.kall.desiresensor.config.SensorConfig;
import me.kall.duplicationless.ext.RegistryEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RandomizableContainerBlockEntity.class)
public abstract class RandomizableContainerBlockEntityMixin {
    @Shadow public abstract ItemStack removeItem(int slot, int amount);

    @Inject(method = "unpackLootTable", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootTable;fill(Lnet/minecraft/world/Container;Lnet/minecraft/world/level/storage/loot/LootParams;J)V", shift = At.Shift.AFTER))
    protected void loadLoot(Player player, CallbackInfo ci) {
        if (player instanceof ServerPlayer) {
            RandomizableContainerBlockEntity container = (RandomizableContainerBlockEntity) (Object) this;
            player.getCapability(BookmarkData.BookmarkProvider.BOOKMARK_DATA).ifPresent(bookmarkData -> {
                for (int slotIndex = 0; slotIndex < container.getContainerSize(); slotIndex++) {
                    ItemStack stack = container.getItem(slotIndex);
                    if (stack.isEmpty()) continue;
                    ResourceLocation itemID = RegistryEntry.get(stack);
                    if (itemID.equals(RegistryEntry.NONE)) continue;
                    if (bookmarkData.contains(itemID) && SensorConfig.clear()) this.removeItem(slotIndex, stack.getCount());
                }
            });
        }
    }
}
