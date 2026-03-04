package me.kall.desiresensor.network;

import me.kall.desiresensor.DesireSensor;
import me.kall.duplicationless.network.Networker;
import net.minecraftforge.network.simple.SimpleChannel;

public class DesireNetworker {
    public static final SimpleChannel INSTANCE = Networker.create(DesireSensor.MOD_ID, "1");

    public static int id = 0;

    public static void register() {
        INSTANCE.registerMessage(id++, ItemBookmarkPacket.class, ItemBookmarkPacket::save, ItemBookmarkPacket::new, ItemBookmarkPacket::handle);
        INSTANCE.registerMessage(id++, SyncBookmarksPacket.class, SyncBookmarksPacket::save, SyncBookmarksPacket::new, SyncBookmarksPacket::handle);
    }
}
