package me.kall.desiresensor.validation;

import me.kall.desiresensor.DesireSensor;
import me.kall.desiresensor.network.DesireNetworker;
import me.kall.desiresensor.network.SyncBookmarksPacket;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

@JeiPlugin
public final class DesireJeiPlugin implements IModPlugin {
    private final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(DesireSensor.MOD_ID, "jei_plugin");

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return this.id;
    }

    @Override
    public void onRuntimeAvailable(@NotNull IJeiRuntime jeiRuntime) {
        DesireSensor.LOGGER.info("[DesireSensor] Sync bookmark items to server...");
        DesireNetworker.INSTANCE.sendToServer(new SyncBookmarksPacket(BookmarkHelper.getBookmarkedItems()));
    }
}
