package com.ssc14.handy.window_manager.mixin.itemregistry;

import com.ssc14.handy.window_manager.itemregistry.ServerItemRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.server.commands.GiveCommand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

@Mixin(GiveCommand.class)
public abstract class GiveCommandMixin {
    @Inject(method = "giveItem", at = @At("TAIL"))
    private static void handy$registerGivenItems(CommandSourceStack source, ItemInput input, Collection<ServerPlayer> players, int count, CallbackInfoReturnable<Integer> cir) {
        for (ServerPlayer player : players) {
            if (player.level().isClientSide()) continue;
            Inventory inventory = player.getInventory();
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                if (inventory.getItem(slot).isEmpty()) continue;
                ServerItemRegistry.INSTANCE.register(ItemAccess.forPlayerSlot(player, slot));
            }
        }
    }
}