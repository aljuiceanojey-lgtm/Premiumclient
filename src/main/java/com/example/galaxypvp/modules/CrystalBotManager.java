package com.example.galaxypvp.modules;

import com.example.galaxypvp.GalaxyMod;
import com.example.galaxypvp.ModConfig;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MovementType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.UUID;

public class CrystalBotManager {
    private static final int BOT_ENTITY_ID = -991337;
    private static OtherClientPlayerEntity fakeBot = null;
    private static int strafeDir = 1;
    private static int strafeTicks = 0;
    private static int actionCooldown = 0;

    public static void spawn(MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        despawn(client);

        GameProfile profile = new GameProfile(UUID.randomUUID(), GalaxyMod.CONFIG.botName);
        fakeBot = new OtherClientPlayerEntity(client.world, profile);
        fakeBot.setId(BOT_ENTITY_ID);

        Vec3d ahead = client.player.getPos().add(client.player.getRotationVec(1.0f).multiply(3.0));
        fakeBot.refreshPositionAndAngles(ahead.x, client.player.getY(), ahead.z, client.player.getYaw() + 180f, 0f);

        fakeBot.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
        fakeBot.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
        fakeBot.equipStack(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
        fakeBot.equipStack(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
        fakeBot.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.END_CRYSTAL));
        fakeBot.equipStack(EquipmentSlot.OFFHAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        fakeBot.setHealth(20.0f);

        client.world.addEntity(fakeBot);
        GalaxyMod.CONFIG.botSpawned = true;
    }

    public static void despawn(MinecraftClient client) {
        if (fakeBot != null && client.world != null) {
            client.world.removeEntity(BOT_ENTITY_ID, Entity.RemovalReason.DISCARDED);
        }
        fakeBot = null;
        GalaxyMod.CONFIG.botSpawned = false;
    }

    public static boolean isFakeBot(Entity entity) {
        return fakeBot != null && entity != null && entity.getId() == BOT_ENTITY_ID;
    }

    public static void onFakeCrystalExplode(MinecraftClient client, Vec3d crystalPos) {
        if (fakeBot == null || client.world == null) return;
        double dist = fakeBot.getPos().distanceTo(crystalPos);
        if (dist > 6.0) return;

        float dmg = (float) Math.max(2.0, (6.0 - dist) * 4.5);
        fakeBot.hurtTime = 10;
        fakeBot.maxHurtTime = 10;

        if (fakeBot.getHealth() - dmg <= 0.5f && GalaxyMod.CONFIG.botUseTotems) {
            fakeBot.setHealth(12.0f);
            client.particleManager.addEmitter(fakeBot, ParticleTypes.TOTEM_OF_UNDYING, 30);
            client.world.playSound(fakeBot.getX(), fakeBot.getY(), fakeBot.getZ(),
                    SoundEvents.ITEM_TOTEM_USE, fakeBot.getSoundCategory(), 1.0f, 1.0f, false);
        } else {
            fakeBot.setHealth(Math.max(1.0f, fakeBot.getHealth() - dmg));
        }

        Vec3d kb = fakeBot.getPos().subtract(crystalPos).normalize().multiply(0.45);
        fakeBot.setVelocity(kb.x, 0.35, kb.z);
    }

    public static void tick(MinecraftClient client) {
        if (!GalaxyMod.CONFIG.botSpawned || fakeBot == null || client.player == null || client.world == null) return;

        fakeBot.tick();
        if (fakeBot.hurtTime > 0) fakeBot.hurtTime--;

        if (GalaxyMod.CONFIG.botStyle == ModConfig.BotStyle.DUMMY) return;

        Vec3d diff = client.player.getEyePos().subtract(fakeBot.getEyePos());
        double horiz = Math.sqrt(diff.x * diff.x + diff.z * diff.z);
        float yaw = (float) (MathHelper.atan2(diff.z, diff.x) * (180.0 / Math.PI)) - 90.0f;
        float pitch = (float) -(MathHelper.atan2(diff.y, horiz) * (180.0 / Math.PI));
        fakeBot.setYaw(yaw);
        fakeBot.setHeadYaw(yaw);
        fakeBot.setBodyYaw(yaw);
        fakeBot.setPitch(pitch);

        if (++strafeTicks > 25) {
            strafeDir = -strafeDir;
            strafeTicks = 0;
        }

        double dist = fakeBot.distanceTo(client.player);
        Vec3d forward = new Vec3d(diff.x, 0, diff.z).normalize();
        Vec3d right = new Vec3d(-forward.z, 0, forward.x);

        Vec3d move = right.multiply(strafeDir * 0.22);
        if (dist > 4.2) move = move.add(forward.multiply(0.24));
        else if (dist < 2.2) move = move.subtract(forward.multiply(0.18));

        double vy = fakeBot.getVelocity().y;
        if (fakeBot.isOnGround() && dist > 3.0 && client.world.random.nextInt(30) == 0) {
            vy = 0.42;
        } else if (!fakeBot.isOnGround()) {
            vy = Math.max(-0.8, vy - 0.08);
        } else {
            vy = 0;
        }

        fakeBot.setVelocity(move.x, vy, move.z);
        fakeBot.move(MovementType.SELF, fakeBot.getVelocity());

        if (actionCooldown > 0) {
            actionCooldown--;
        } else if (GalaxyMod.CONFIG.botPlaceCrystals && dist <= 4.5) {
            fakeBot.swingHand(Hand.MAIN_HAND);
            actionCooldown = 12;
        }
    }
}
