package com.ssc14.handy.window_manager.window.access.itempath;

import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.capabilities.BaseCapability;
import net.neoforged.neoforge.capabilities.CapabilityRegistry;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class CapabilityIndex<C extends BaseCapability<?,?>> {
    public static final Identifier VANILLA_CONTAINER =
            Identifier.fromNamespaceAndPath("handy", "container");

    private final Map<Identifier, C> INDEX = new HashMap<>();

    public CapabilityIndex(Collection<? extends C> capabilities) {
        for (C cap : capabilities) {
            INDEX.put(cap.name(), cap);
        }
    }

    public C get(Identifier id) {
        return INDEX.get(id);
    }
}
