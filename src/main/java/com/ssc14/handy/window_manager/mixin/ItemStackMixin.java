package com.ssc14.handy.window_manager.mixin;

import com.ssc14.handy.window_manager.api.ItemUIProvider;
import com.ssc14.handy.window_manager.registry.HandyComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(
            method = "<init>(Lnet/minecraft/core/Holder;ILnet/minecraft/core/component/PatchedDataComponentMap;)V",
            at = @At("RETURN")
    )
    private void handy$onCreated(
            Holder item, int count, PatchedDataComponentMap components, CallbackInfo ci
    ) {
        if (item.value() instanceof ItemUIProvider) {
            ItemStack stack = (ItemStack) (Object) this;
            UUID id = stack.get(HandyComponents.INSTANCE_ID);
            if (id == null) {
                stack.set(HandyComponents.INSTANCE_ID, UUID.randomUUID());
            }
        }
    }
}