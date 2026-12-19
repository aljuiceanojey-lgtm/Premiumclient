package com.example.galaxypvp.modules;

import com.example.galaxypvp.GalaxyMod;
import com.example.galaxypvp.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotemModule {
    private static int tickCooldown = 0;

    public static void tick(MinecraftClient client) {
        ModConfig cfg = GalaxyMod.CONFIG;
        if (!cfg.autoTotemEnabled || client.player == null || client.interactionManager == null) return;

        if (tickCooldown > 0) {
            tickCooldown--;
            return;
        }

        if (cfg.totemPauseWhileEating && client.player.isUsingItem()) return;
        if (client.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        if (client.player.getHealth() + client.player.getAbsorptionAmount() > cfg.totemMinHealth) return;
        if (client.player.currentScreenHandler != client.player.playerScreenHandler) return;

        int totemSlot = findTotemSlot(client, cfg.totemCheckHotbar);
        if (totemSlot == -1) return;

        int syncId = client.player.playerScreenHandler.syncId;
        int containerSlot = totemSlot < 9 ? totemSlot + 36 : totemSlot;

        client.interactionManager.clickSlot(syncId, containerSlot, 40, SlotActionType.SWAP, client.player);
        tickCooldown = cfg.totemDelayTicks;
    }

    private static int findTotemSlot(MinecraftClient client, boolean includeHotbar) {
        int start = includeHotbar ? 0 : 9;
        for (int i = start; i < 36; i++) {
            if (client.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                return i;
            }
        }
        return -1;
    }
}
