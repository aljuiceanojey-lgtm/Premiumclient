package com.example.galaxypvp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("galaxypvp.json");

    public enum TargetMode {
        PLAYERS("Players"),
        MOBS("Mobs"),
        BOTH("Both");

        public final String label;
        TargetMode(String label) { this.label = label; }

        public TargetMode next() {
            TargetMode[] vals = values();
            return vals[(this.ordinal() + 1) % vals.length];
        }
    }

    public enum BotStyle {
        PRO_FIGHTER("Pro Fighter"),
        DUMMY("Static Dummy");

        public final String label;
        BotStyle(String label) { this.label = label; }

        public BotStyle next() {
            return this == PRO_FIGHTER ? DUMMY : PRO_FIGHTER;
        }
    }

    // Target Settings
    public TargetMode targetMode = TargetMode.PLAYERS;
    public boolean targetFakeBot = true;

    // Auto Inv Totem
    public boolean autoTotemEnabled = false;
    public int totemDelayTicks = 1;
    public int totemMinHealth = 20;
    public boolean totemCheckHotbar = true;
    public boolean totemPauseWhileEating = false;

    // Auto Crystal
    public boolean autoCrystalEnabled = false;
    public double crystalRange = 4.5;
    public int crystalPlaceDelay = 1;
    public int crystalBreakDelay = 1;
    public int crystalMinHealth = 8;
    public boolean crystalAutoSwitch = true;
    public boolean crystalPauseOnEat = true;

    // Anchor Macro
    public boolean anchorMacroEnabled = false;
    public double anchorRange = 4.5;
    public int anchorStepDelay = 1;
    public int anchorMinHealth = 8;
    public boolean anchorAutoReturnSlot = true;

    // Crystal PvP Bot Pro (Fake Player)
    public boolean botSpawned = false;
    public String botName = "CrystalPro";
    public BotStyle botStyle = BotStyle.PRO_FIGHTER;
    public boolean botPlaceCrystals = true;
    public boolean botUseTotems = true;

    public void save() {
        try {
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException ignored) {}
    }

    public void load() {
        if (!Files.exists(CONFIG_PATH)) return;
        try {
            ModConfig loaded = GSON.fromJson(Files.readString(CONFIG_PATH), ModConfig.class);
            if (loaded != null) {
                this.targetMode = loaded.targetMode != null ? loaded.targetMode : TargetMode.PLAYERS;
                this.targetFakeBot = loaded.targetFakeBot;
                this.autoTotemEnabled = loaded.autoTotemEnabled;
                this.totemDelayTicks = loaded.totemDelayTicks;
                this.totemMinHealth = loaded.totemMinHealth;
                this.totemCheckHotbar = loaded.totemCheckHotbar;
                this.totemPauseWhileEating = loaded.totemPauseWhileEating;
                this.autoCrystalEnabled = loaded.autoCrystalEnabled;
                this.crystalRange = loaded.crystalRange;
                this.crystalPlaceDelay = loaded.crystalPlaceDelay;
                this.crystalBreakDelay = loaded.crystalBreakDelay;
                this.crystalMinHealth = loaded.crystalMinHealth;
                this.crystalAutoSwitch = loaded.crystalAutoSwitch;
                this.crystalPauseOnEat = loaded.crystalPauseOnEat;
                this.anchorMacroEnabled = loaded.anchorMacroEnabled;
                this.anchorRange = loaded.anchorRange;
                this.anchorStepDelay = loaded.anchorStepDelay;
                this.anchorMinHealth = loaded.anchorMinHealth;
                this.anchorAutoReturnSlot = loaded.anchorAutoReturnSlot;
                this.botName = loaded.botName != null ? loaded.botName : "CrystalPro";
                this.botStyle = loaded.botStyle != null ? loaded.botStyle : BotStyle.PRO_FIGHTER;
                this.botPlaceCrystals = loaded.botPlaceCrystals;
                this.botUseTotems = loaded.botUseTotems;
            }
        } catch (Exception ignored) {}
    }
}
