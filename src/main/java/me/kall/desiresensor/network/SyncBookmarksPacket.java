package me.kall.desiresensor.network;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import me.kall.desiresensor.cap.BookmarkData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.function.Supplier;

public class SyncBookmarksPacket {
    private final Set<ResourceLocation> items;

    public SyncBookmarksPacket(@NotNull Set<ResourceLocation> items) {
        this.items = items;
    }

    public SyncBookmarksPacket(@NotNull FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        this.items = new ObjectOpenHashSet<>(size);
        for (int i = 0; i < size; i++) {
            this.items.add(buf.readResourceLocation());
        }
    }

    public void save(@NotNull FriendlyByteBuf buf) {
        buf.writeVarInt(items.size());
        for (ResourceLocation id : items) {
            buf.writeResourceLocation(id);
        }
    }

    public void handle(@NotNull Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;

            player.getCapability(BookmarkData.BookmarkProvider.BOOKMARK_DATA).ifPresent(bookmarkData -> {
                Set<ResourceLocation> serverSet = new ObjectOpenHashSet<>(bookmarkData.get());

                for (ResourceLocation id : this.items) {
                    if (!serverSet.contains(id)) bookmarkData.add(id);
                }

                for (ResourceLocation id : serverSet) {
                    if (!this.items.contains(id)) bookmarkData.remove(id);
                }
            });
        });
        context.setPacketHandled(true);
    }
}