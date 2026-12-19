package com.example.galaxypvp.modules;

import com.example.galaxypvp.GalaxyMod;
import com.example.galaxypvp.ModConfig;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AutoCrystalModule {
    private static int placeTimer = 0;
    private static int breakTimer = 0;

    public static void tick(MinecraftClient client) {
        ModConfig cfg = GalaxyMod.CONFIG;
        if (!cfg.autoCrystalEnabled || client.player == null || client.world == null || client.interactionManager == null) return;
        if (cfg.crystalPauseOnEat && client.player.isUsingItem()) return;
        if (client.player.getHealth() + client.player.getAbsorptionAmount() <= cfg.crystalMinHealth) return;

        LivingEntity target = TargetUtils.findNearestTarget(client, cfg.crystalRange + 2.0);
        if (target == null) return;

        if (breakTimer <= 0) {
            EndCrystalEntity bestCrystal = findCrystalNearTarget(client, target, cfg.crystalRange);
            if (bestCrystal != null) {
                client.interactionManager.attackEntity(client.player, bestCrystal);
                client.player.swingHand(Hand.MAIN_HAND);

                if (CrystalBotManager.isFakeBot(target)) {
                    CrystalBotManager.onFakeCrystalExplode(client, bestCrystal.getPos());
                }
                breakTimer = cfg.crystalBreakDelay;
                return;
            }
        } else {
            breakTimer--;
        }

        if (placeTimer <= 0) {
            BlockPos placePos = findBestPlacePos(client, target, cfg.crystalRange);
            if (placePos == null) return;

            Hand crystalHand = getCrystalHand(client, cfg.crystalAutoSwitch);
            if (crystalHand == null) return;

            BlockHitResult hit = new BlockHitResult(
                    Vec3d.ofCenter(placePos).add(0, 0.5, 0),
                    Direction.UP,
                    placePos,
                    false
            );
            client.interactionManager.interactBlock(client.player, crystalHand, hit);
            client.player.swingHand(crystalHand);
            placeTimer = cfg.crystalPlaceDelay;
        } else {
            placeTimer--;
        }
    }

    private static EndCrystalEntity findCrystalNearTarget(MinecraftClient client, LivingEntity target, double range) {
        EndCrystalEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity e : client.world.getEntities()) {
            if (!(e instanceof EndCrystalEntity crystal)) continue;
            if (client.player.distanceTo(crystal) > range) continue;
            double d = target.squaredDistanceTo(crystal);
            if (d < 25.0 && d < bestDist) {
                bestDist = d;
                best = crystal;
            }
        }
        return best;
    }

    private static BlockPos findBestPlacePos(MinecraftClient client, LivingEntity target, double range) {
        BlockPos center = target.getBlockPos();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 1; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos pos = center.add(dx, dy, dz);
                    if (client.player.squaredDistanceTo(Vec3d.ofCenter(pos)) > range * range) continue;
                    if (!client.world.getBlockState(pos).isOf(Blocks.OBSIDIAN)
                            && !client.world.getBlockState(pos).isOf(Blocks.BEDROCK)) continue;

                    BlockPos above = pos.up();
                    if (!client.world.isAir(above)) continue;
                    if (!client.world.getOtherEntities(null, new Box(above)).isEmpty()) continue;

                    double distToTarget = target.squaredDistanceTo(Vec3d.ofCenter(above));
                    if (distToTarget < bestDist) {
                        bestDist = distToTarget;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }

    private static Hand getCrystalHand(MinecraftClient client, boolean autoSwitch) {
        if (client.player.getOffHandStack().isOf(Items.END_CRYSTAL)) return Hand.OFF_HAND;
        if (client.player.getMainHandStack().isOf(Items.END_CRYSTAL)) return Hand.MAIN_HAND;
        if (!autoSwitch) return null;

        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).isOf(Items.END_CRYSTAL)) {
                client.player.getInventory().setSelectedSlot(i);
                return Hand.MAIN_HAND;
            }
        }
        return null;
    }
}
