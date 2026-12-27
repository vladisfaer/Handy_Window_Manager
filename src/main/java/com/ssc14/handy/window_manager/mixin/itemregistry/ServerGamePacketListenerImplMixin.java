package com.ssc14.handy.window_manager.mixin.itemregistry;

import com.ssc14.handy.window_manager.item.ServerItemRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
    @Shadow
    public ServerPlayer player;

    @Inject(method = "handlePlayerAction", at = @At("RETURN"))
    public void handy$handlePlayerAction(ServerboundPlayerActionPacket packet, CallbackInfo ci){
        Player player = this.player;
        if (packet.getAction() == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND && !player.isSpectator()) {
            Inventory inventory = player.getInventory();
            ServerItemRegistry.INSTANCE.register(ItemAccess.forPlayerSlot(player, inventory.getSelectedSlot()));
            ServerItemRegistry.INSTANCE.register(ItemAccess.forPlayerSlot(player, 40));
        }
    }
}
