package me.kall.desiresensor.cap;

import net.minecraft.resources.ResourceLocation;

import java.util.Set;

public interface IBookmarkData {
    void add(ResourceLocation id);
    void remove(ResourceLocation id);
    boolean contains(ResourceLocation id);
    Set<ResourceLocation> getAll();
}