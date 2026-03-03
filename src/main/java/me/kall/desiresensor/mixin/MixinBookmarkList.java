package me.kall.desiresensor.mixin;

import me.kall.desiresensor.network.DesireNetworker;
import me.kall.desiresensor.network.ItemBookmarkPacket;
import me.kall.duplicationless.ext.RegistryEntry;
import mezz.jei.gui.bookmarks.BookmarkList;
import mezz.jei.gui.input.UserInput;
import mezz.jei.gui.overlay.bookmarks.BookmarkOverlay;
import mezz.jei.gui.overlay.elements.IElement;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BookmarkList.class)
public abstract class MixinBookmarkList {
    @Inject(method = "onElementBookmarked", at = @At("RETURN"))
    private <T> void desireSensor$onElementBookmarked(IElement<T> element, UserInput input, BookmarkOverlay bookmarkOverlay, @NotNull CallbackInfoReturnable<Boolean> cir) {
        element.getTypedIngredient()
                .getItemStack()
                .map(RegistryEntry::get)
                .ifPresent(itemID -> DesireNetworker.INSTANCE.sendToServer(new ItemBookmarkPacket(itemID, cir.getReturnValue())));
    }
}
