package me.kall.desiresensor.mixin;

import me.kall.desiresensor.network.DesireNetworker;
import me.kall.desiresensor.network.ItemBookmarkPacket;
import me.kall.desiresensor.validation.BookmarkHelper;
import me.kall.duplicationless.ext.RegistryEntry;
import mezz.jei.gui.bookmarks.BookmarkList;
import mezz.jei.gui.bookmarks.IBookmark;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BookmarkList.class)
public abstract class MixinBookmarkList {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void init(CallbackInfo ci) {
        BookmarkHelper.setInstance((BookmarkList) (Object) this);
    }

    @Inject(method = "add", at = @At("RETURN"))
    private void bookmarked(IBookmark iBookmark, @NotNull CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            iBookmark.getElement().getTypedIngredient().getItemStack()
                    .map(RegistryEntry::get)
                    .filter(itemID -> !RegistryEntry.NONE.equals(itemID))
                    .ifPresent(itemID -> DesireNetworker.INSTANCE.sendToServer(new ItemBookmarkPacket(itemID, false)));
        }
    }

    @Inject(method = "remove", at = @At("RETURN"))
    private void unbookmarked(IBookmark iBookmark, @NotNull CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            iBookmark.getElement().getTypedIngredient().getItemStack()
                    .map(RegistryEntry::get)
                    .filter(itemID -> !RegistryEntry.NONE.equals(itemID))
                    .ifPresent(itemID -> DesireNetworker.INSTANCE.sendToServer(new ItemBookmarkPacket(itemID, true)));
        }
    }
}
