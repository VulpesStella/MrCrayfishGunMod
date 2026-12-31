package com.mrcrayfish.guns.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.MinecraftServer;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;

/**
 * Compatibility access for the mod's legacy per-stack tag payload. Reads avoid
 * allocation; all writes use the component copy-on-write API so they persist.
 */
public final class StackData
{
    private static final RegistryAccess.Frozen BUILTIN_REGISTRIES = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    private StackData() {}

    // Set by each side's entrypoint; dynamic registries (enchantments) only exist there
    private static volatile MinecraftServer server;
    public static volatile Supplier<HolderLookup.Provider> clientRegistries = () -> null;

    public static void setServer(MinecraftServer value)
    {
        server = value;
    }

    private static HolderLookup.Provider registries()
    {
        MinecraftServer current = server;
        if(current != null && current.isSameThread())
            return current.registryAccess();
        HolderLookup.Provider client = clientRegistries.get();
        if(client != null)
            return client;
        return current != null ? current.registryAccess() : BUILTIN_REGISTRIES;
    }

    public static CompoundTag get(ItemStack stack)
    {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null || data.isEmpty() ? null : data.getUnsafe();
    }

    public static boolean has(ItemStack stack)
    {
        return get(stack) != null;
    }

    public static void update(ItemStack stack, Consumer<CompoundTag> updater)
    {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, updater);
    }

    public static void set(ItemStack stack, CompoundTag tag)
    {
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }

    public static ItemStack parseItem(CompoundTag tag)
    {
        return ItemStack.parseOptional(registries(), tag);
    }

    public static ItemStack parseItem(JsonElement json)
    {
        return ItemStack.CODEC.parse(BUILTIN_REGISTRIES.createSerializationContext(JsonOps.INSTANCE), json)
                .resultOrPartial(error -> {})
                .orElse(ItemStack.EMPTY);
    }
}
