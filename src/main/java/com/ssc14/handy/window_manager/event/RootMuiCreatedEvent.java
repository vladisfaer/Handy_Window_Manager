package com.ssc14.handy.window_manager.event;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;

public class RootMuiCreatedEvent extends Event {
    private final Player player;
    private final ModularUI modularUI;

    public RootMuiCreatedEvent(Player player, ModularUI modularUI) {
        this.player = player;
        this.modularUI = modularUI;
    }

    public Player getPlayer() {
        return player;
    }

    public ModularUI getModularUI() {
        return modularUI;
    }
}