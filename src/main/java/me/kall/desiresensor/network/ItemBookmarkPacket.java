package me.kall.desiresensor.network;

import me.kall.desiresensor.cap.BookmarkData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class ItemBookmarkPacket {
    private final ResourceLocation item;
    private final boolean isRemoval;

    public ItemBookmarkPacket(ResourceLocation item, boolean isRemoval) {
        this.item = item;
        this.isRemoval = isRemoval;
    }

    public ItemBookmarkPacket(@NotNull FriendlyByteBuf buf) {
        this(buf.readResourceLocation(), buf.readBoolean());
    }

    public void save(@NotNull FriendlyByteBuf buf) {
        buf.writeResourceLocation(this.item);
        buf.writeBoolean(this.isRemoval);
    }

    public void handle(@NotNull Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            player.getCapability(BookmarkData.BookmarkProvider.BOOKMARK_DATA).ifPresent(bookmarkData -> {
                if (this.isRemoval) {
                    bookmarkData.remove(this.item);
                } else {
                    bookmarkData.add(this.item);
                }
            });
        });
        context.setPacketHandled(true);
    }
}
