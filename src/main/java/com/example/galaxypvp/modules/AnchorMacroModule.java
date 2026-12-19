package com.example.galaxypvp.modules;

import com.example.galaxypvp.GalaxyMod;
import com.example.galaxypvp.ModConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AnchorMacroModule {
    private static int stepTimer = 0;
    private static int savedSlot = -1;

    public static void tick(MinecraftClient client) {
        ModConfig cfg = GalaxyMod.CONFIG;
        if (!cfg.anchorMacroEnabled || client.player == null || client.world == null || client.interactionManager == null) return;
        if (client.player.getHealth() + client.player.getAbsorptionAmount() <= cfg.anchorMinHealth) return;

        if (stepTimer > 0) {
            stepTimer--;
            return;
        }

        LivingEntity target = TargetUtils.findNearestTarget(client, cfg.anchorRange + 1.5);
        if (target == null) return;

        BlockPos anchorPos = findAnchorNearTarget(client, target, cfg.anchorRange);

        if (anchorPos == null) {
            int anchorSlot = findHotbarItem(client, Items.RESPAWN_ANCHOR);
            if (anchorSlot == -1) return;

            BlockPos placeAt = findAirSpotNear(client, target, cfg.anchorRange);
            if (placeAt == null) return;

            saveSlot(client);
            client.player.getInventory().setSelectedSlot(anchorSlot);
            BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(placeAt.down()), Direction.UP, placeAt.down(), false);
            client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
            client.player.swingHand(Hand.MAIN_HAND);
            stepTimer = cfg.anchorStepDelay;
            return;
        }

        BlockState state = client.world.getBlockState(anchorPos);
        int charges = state.get(RespawnAnchorBlock.CHARGES);

        if (charges == 0) {
            int glowSlot = findHotbarItem(client, Items.GLOWSTONE);
            if (glowSlot == -1) return;

            saveSlot(client);
            client.player.getInventory().setSelectedSlot(glowSlot);
            BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(anchorPos), Direction.UP, anchorPos, false);
            client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
            client.player.swingHand(Hand.MAIN_HAND);
            stepTimer = cfg.anchorStepDelay;
        } else {
            int detonateSlot = findDetonateSlot(client);
            client.player.getInventory().setSelectedSlot(detonateSlot);
            BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(anchorPos), Direction.UP, anchorPos, false);
            client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
            client.player.swingHand(Hand.MAIN_HAND);

            if (cfg.anchorAutoReturnSlot && savedSlot != -1) {
                client.player.getInventory().setSelectedSlot(savedSlot);
                savedSlot = -1;
            }
            stepTimer = cfg.anchorStepDelay;
        }
    }

    private static void saveSlot(MinecraftClient client) {
        if (savedSlot == -1) savedSlot = client.player.getInventory().getSelectedSlot();
    }

    private static BlockPos findAnchorNearTarget(MinecraftClient client, LivingEntity target, double range) {
        BlockPos c = target.getBlockPos();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -1; dy <= 2; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    BlockPos p = c.add(dx, dy, dz);
                    if (client.player.squaredDistanceTo(Vec3d.ofCenter(p)) <= range * range
                            && client.world.getBlockState(p).isOf(Blocks.RESPAWN_ANCHOR)) {
                        return p;
                    }
                }
            }
        }
        return null;
    }

    private static BlockPos findAirSpotNear(MinecraftClient client, LivingEntity target, double range) {
        BlockPos base = target.getBlockPos();
        BlockPos[] candidates = {base.north(), base.south(), base.east(), base.west()};
        for (BlockPos p : candidates) {
            if (client.player.squaredDistanceTo(Vec3d.ofCenter(p)) <= range * range
                    && client.world.isAir(p)
                    && !client.world.isAir(p.down())) {
                return p;
            }
        }
        return null;
    }

    private static int findHotbarItem(MinecraftClient client, Item item) {
        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).isOf(item)) return i;
        }
        return -1;
    }

    private static int findDetonateSlot(MinecraftClient client) {
        for (int i = 0; i < 9; i++) {
            if (!client.player.getInventory().getStack(i).isOf(Items.GLOWSTONE)) return i;
        }
        return 0;
    }
}
