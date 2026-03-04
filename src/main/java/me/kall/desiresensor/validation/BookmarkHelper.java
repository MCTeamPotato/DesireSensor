package me.kall.desiresensor.validation;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import me.kall.desiresensor.mixin.BookmarkListAccessor;
import me.kall.duplicationless.ext.RegistryEntry;
import mezz.jei.gui.bookmarks.BookmarkList;
import mezz.jei.gui.bookmarks.IBookmark;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.Set;

public final class BookmarkHelper {
    private static BookmarkList instance;

    public static void setInstance(BookmarkList bookmarkList) {
        BookmarkHelper.instance = bookmarkList;
    }

    public static @NotNull Set<ResourceLocation> getBookmarkedItems() {
        if (instance == null) return Collections.emptySet();
        List<IBookmark> bookmarks = ((BookmarkListAccessor) instance).getBookmarksList();
        Set<ResourceLocation> bookmarkItems = new ObjectOpenHashSet<>(bookmarks.size());

        for (IBookmark bookmark : bookmarks) {
            bookmark.getElement().getTypedIngredient().getItemStack()
                    .map(RegistryEntry::get)
                    .filter(id -> !id.equals(RegistryEntry.NONE))
                    .ifPresent(bookmarkItems::add);
        }

        return bookmarkItems;
    }
}