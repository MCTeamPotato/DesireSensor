package me.kall.desiresensor.cap;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import me.kall.desiresensor.DesireSensor;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

@Mod.EventBusSubscriber(modid = DesireSensor.MOD_ID)
public class BookmarkData implements IBookmarkData {
    private final Set<ResourceLocation> bookmarks = new ObjectOpenHashSet<>();

    @Override
    public void add(ResourceLocation id) {
        this.bookmarks.add(id);
    }

    @Override
    public void remove(ResourceLocation id) {
        this.bookmarks.remove(id);
    }

    @Override
    public boolean contains(ResourceLocation id) {
        return this.bookmarks.contains(id);
    }

    @Override
    public Set<ResourceLocation> getAll() {
        return this.bookmarks;
    }

    @SubscribeEvent
    public static void capRegistry(@NotNull AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(ResourceLocation.fromNamespaceAndPath(DesireSensor.MOD_ID, "bookmark_data"), new BookmarkProvider());
        }
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.@NotNull Clone event) {
        if (!event.isWasDeath()) return;

        LazyOptional<IBookmarkData> oldData = event.getOriginal().getCapability(BookmarkProvider.BOOKMARK_DATA);
        LazyOptional<IBookmarkData> newData = event.getEntity().getCapability(BookmarkProvider.BOOKMARK_DATA);
        oldData.ifPresent(oldCap -> newData.ifPresent(newCap -> {
            for (ResourceLocation id : oldCap.getAll()) {
                newCap.add(id);
            }
        }));
    }

    public static final class BookmarkProvider implements ICapabilitySerializable<CompoundTag> {
        private final BookmarkData backend = new BookmarkData();
        private final LazyOptional<IBookmarkData> optional = LazyOptional.of(() -> backend);

        public static final Capability<IBookmarkData> BOOKMARK_DATA = CapabilityManager.get(new CapabilityToken<>(){});

        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction arg) {
            return capability == BOOKMARK_DATA ? this.optional.cast() : LazyOptional.empty();
        }

        @Override
        public @NotNull CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            ListTag list = new ListTag();

            for (ResourceLocation id : this.backend.getAll()) {
                list.add(StringTag.valueOf(id.toString()));
            }

            tag.put("Bookmarks", list);
            return tag;
        }

        @Override
        public void deserializeNBT(@NotNull CompoundTag tag) {
            this.backend.getAll().clear();
            ListTag list = tag.getList("Bookmarks", Tag.TAG_STRING);

            for (Tag t : list) {
                this.backend.add(ResourceLocation.tryParse(t.getAsString()));
            }
        }
    }
}