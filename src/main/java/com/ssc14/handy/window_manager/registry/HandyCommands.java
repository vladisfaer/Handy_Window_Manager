package com.ssc14.handy.window_manager.registry;

import com.mojang.brigadier.CommandDispatcher;
import com.ssc14.handy.window_manager.Handy;
import com.ssc14.handy.window_manager.debug.FidgetToyItem;
import com.ssc14.handy.window_manager.itemregistry.ItemEntityRegistry;
import com.ssc14.handy.window_manager.itemregistry.ServerItemRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Handy.MOD_ID)
public final class HandyCommands {
    private HandyCommands() {}

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(
                Commands.literal("handy_registry")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> {
                            int count = ServerItemRegistry.INSTANCE.getEntryCount();
                            context.getSource().sendSuccess(
                                    () -> Component.literal("Server item registry contains " + count + " items."),
                                    false
                            );
                            return count;
                        })
                        .then(Commands.literal("verbose").executes(context -> {
                            CommandSourceStack source = context.getSource();
                            Map<UUID, ItemAccess> entries = ServerItemRegistry.INSTANCE.getDebugEntries();
                            source.sendSuccess(() -> Component.literal("Server item registry:"), false);
                            for (var entry : entries.entrySet()) {
                                ItemAccess access = entry.getValue();
                                String line = entry.getKey()
                                        + ": ItemAccess@"
                                        + Integer.toHexString(System.identityHashCode(access))
                                        + " amount=" + access.getAmount()
                                        + " resource=" + access.getResource();
                                source.sendSuccess(() -> Component.literal(line), false);
                            }
                            return entries.size();
                        }))
                        .then(Commands.literal("item_entities")
                                .executes(context -> {
                                    int entries = ItemEntityRegistry.getEntryCount();
                                    int live = ItemEntityRegistry.getLiveEntityCount();
                                    int nullEntries = ItemEntityRegistry.getNullEntryCount();
                                    context.getSource().sendSuccess(
                                            () -> Component.literal(
                                                    "ItemEntity registry: " + entries + " IDs, "
                                                            + live + " loaded entities, "
                                                            + nullEntries + " null entries."
                                            ),
                                            false
                                    );
                                    return entries;
                                })
                                .then(Commands.literal("verbose").executes(context -> {
                                    CommandSourceStack source = context.getSource();
                                    Map<UUID, ItemEntity> entries = ItemEntityRegistry.getDebugEntries();
                                    source.sendSuccess(
                                            () -> Component.literal("ItemEntity registry:"),
                                            false
                                    );
                                    for (var entry : entries.entrySet()) {
                                        String line = formatItemEntityEntry(entry.getKey(), entry.getValue());
                                        source.sendSuccess(() -> Component.literal(line), false);
                                    }
                                    return entries.size();
                                }))
                        )
                        .then(Commands.literal("fidget_toy").executes(context -> {
                            CommandSourceStack source = context.getSource();
                            Map<UUID, ItemAccess> entries = ServerItemRegistry.INSTANCE.getDebugEntries();
                            int count = 0;
                            source.sendSuccess(
                                    () -> Component.literal("Registered FidgetToy ItemAccesses:"),
                                    false
                            );
                            for (var entry : entries.entrySet()) {
                                ItemAccess access = entry.getValue();
                                ItemResource resource = access.getResource();
                                if (!(resource.getItem() instanceof FidgetToyItem)) {
                                    continue;
                                }
                                String header = entry.getKey().toString();
                                source.sendSuccess(() -> Component.literal(header), false);
                                String line = "  ItemAccess@"
                                        + Integer.toHexString(System.identityHashCode(access))
                                        + " amount=" + access.getAmount()
                                        + " clicks=" + resource.getOrDefault(HandyComponents.CLICKS.get(), 0);
                                source.sendSuccess(() -> Component.literal(line), false);
                                count++;
                            }
                            String summary = "Total: " + count + " FidgetToy ItemAccesses.";
                            source.sendSuccess(() -> Component.literal(summary), false);
                            return count;
                        }))
        );
    }

    private static String formatItemEntityEntry(UUID instanceId, ItemEntity entity) {
        if (entity == null) {
            return instanceId + ": null (not currently loaded)";
        }
        return instanceId
                + ": entity=" + entity.getUUID()
                + ", entityId=" + entity.getId()
                + ", dimension=" + entity.level().dimension()
                + ", pos=" + String.format(Locale.ROOT, "(%.2f, %.2f, %.2f)",
                entity.getX(), entity.getY(), entity.getZ())
                + ", stack=" + entity.getItem().getItem()
                + " x" + entity.getItem().getCount();
    }
}