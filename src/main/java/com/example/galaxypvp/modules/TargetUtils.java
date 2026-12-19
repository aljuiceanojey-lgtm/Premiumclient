package com.example.galaxypvp.modules;

import com.example.galaxypvp.GalaxyMod;
import com.example.galaxypvp.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;

public class TargetUtils {
    public static LivingEntity findNearestTarget(MinecraftClient client, double range) {
        if (client.player == null || client.world == null) return null;

        ModConfig cfg = GalaxyMod.CONFIG;
        LivingEntity best = null;
        double bestDistSq = range * range;

        for (Entity entity : client.world.getEntities()) {
            if (!(entity instanceof LivingEntity living)) continue;
            if (entity == client.player || !living.isAlive()) continue;

            boolean isBot = CrystalBotManager.isFakeBot(entity);
            if (isBot && !cfg.targetFakeBot) continue;

            boolean validType = switch (cfg.targetMode) {
                case PLAYERS -> entity instanceof PlayerEntity;
                case MOBS -> entity instanceof MobEntity || (isBot && cfg.targetFakeBot);
                case BOTH -> entity instanceof PlayerEntity || entity instanceof MobEntity;
            };

            if (!validType) continue;

            double distSq = client.player.squaredDistanceTo(entity);
            if (distSq <= bestDistSq) {
                bestDistSq = distSq;
                best = living;
            }
        }
        return best;
    }
}
