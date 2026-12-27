package com.ssc14.handy.window_manager.mixin.itemregistry;

import com.ssc14.handy.window_manager.itemregistry.ServerItemRegistry;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public abstract class InventoryMixin {
    @Inject(method = "add(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("RETURN"))
    private void handy$registerAfterAdd(ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
        handy$registerInventoryItems();
    }

    @Inject(method = "add(ILnet/minecraft/world/item/ItemStack;)Z", at = @At("RETURN"))
    private void handy$registerAfterAddToSlot(int slot, ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
        handy$registerInventoryItems();
    }

    @Inject(method = "setItem", at = @At("TAIL"))
    private void handy$registerItem(int slot, ItemStack itemStack, CallbackInfo ci) {
        Inventory inventory = (Inventory) (Object) this;
        Player player = inventory.player;
        if (player.level().isClientSide()) return;
        if (slot < 0 || slot >= inventory.getContainerSize()) return;
        if (inventory.getItem(slot).isEmpty()) return;
        ServerItemRegistry.INSTANCE.register(ItemAccess.forPlayerSlot(player, slot));
    }

    @Unique
    private void handy$registerInventoryItems() {
        Inventory inventory = (Inventory) (Object) this;
        if (inventory.player.level().isClientSide()) {
            return;
        }
        for (int i = 0; i < /*inventory.getContainerSize()*/ 41; i++) {
            ServerItemRegistry.INSTANCE.register(ItemAccess.forPlayerSlot(inventory.player, i));
        }
    }
}
