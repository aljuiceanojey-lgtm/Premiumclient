package com.example.galaxypvp.ui;

import com.example.galaxypvp.GalaxyMod;
import com.example.galaxypvp.ModConfig;
import com.example.galaxypvp.modules.CrystalBotManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class GalaxyMenuScreen extends Screen {
    private static final GalaxyBackground GALAXY_BG = new GalaxyBackground();

    private enum Tab {
        TOTEM("Auto Totem"),
        CRYSTAL("Auto Crystal"),
        ANCHOR("Anchor Macro"),
        TARGET("Target"),
        BOT("PvP Bot Pro");

        final String title;
        Tab(String title) { this.title = title; }
    }

    private Tab activeTab = Tab.CRYSTAL;

    public GalaxyMenuScreen() {
        super(Text.literal("Galaxy PvP Menu"));
    }

    @Override
    protected void init() {
        this.clearChildren();
        ModConfig cfg = GalaxyMod.CONFIG;

        int panelW = 360;
        int panelH = 250;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        Tab[] tabs = Tab.values();
        int tabW = (panelW - 20) / tabs.length;
        for (int i = 0; i < tabs.length; i++) {
            Tab tab = tabs[i];
            String label = (tab == activeTab ? "> " : "") + tab.title;
            addDrawableChild(ButtonWidget.builder(Text.literal(label), btn -> {
                activeTab = tab;
                this.init();
            }).dimensions(left + 10 + i * tabW, top + 28, tabW - 2, 20).build());
        }

        int bx = left + 20;
        int bw = panelW - 40;
        int y = top + 62;
        int row = 24;

        switch (activeTab) {
            case TOTEM -> {
                addDrawableChild(ButtonWidget.builder(Text.literal("Auto Inv Totem: " + onOff(cfg.autoTotemEnabled)), b -> {
                    cfg.autoTotemEnabled = !cfg.autoTotemEnabled;
                    saveAndRefresh();
                }).dimensions(bx, y, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Delay (Ticks): " + cfg.totemDelayTicks), b -> {
                    cfg.totemDelayTicks = (cfg.totemDelayTicks + 1) % 6;
                    saveAndRefresh();
                }).dimensions(bx, y + row, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Min HP Trigger: " + cfg.totemMinHealth + " (20 = Always)"), b -> {
                    cfg.totemMinHealth = cfg.totemMinHealth >= 20 ? 6 : cfg.totemMinHealth + 2;
                    saveAndRefresh();
                }).dimensions(bx, y + row * 2, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Search Hotbar: " + onOff(cfg.totemCheckHotbar)), b -> {
                    cfg.totemCheckHotbar = !cfg.totemCheckHotbar;
                    saveAndRefresh();
                }).dimensions(bx, y + row * 3, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Pause While Eating: " + onOff(cfg.totemPauseWhileEating)), b -> {
                    cfg.totemPauseWhileEating = !cfg.totemPauseWhileEating;
                    saveAndRefresh();
                }).dimensions(bx, y + row * 4, bw, 20).build());
            }

            case CRYSTAL -> {
                addDrawableChild(ButtonWidget.builder(Text.literal("Auto Crystal: " + onOff(cfg.autoCrystalEnabled)), b -> {
                    cfg.autoCrystalEnabled = !cfg.autoCrystalEnabled;
                    saveAndRefresh();
                }).dimensions(bx, y, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal(String.format("Range: %.1f", cfg.crystalRange)), b -> {
                    cfg.crystalRange = cfg.crystalRange >= 5.5 ? 3.0 : cfg.crystalRange + 0.5;
                    saveAndRefresh();
                }).dimensions(bx, y + row, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Place: " + cfg.crystalPlaceDelay + "t | Break: " + cfg.crystalBreakDelay + "t"), b -> {
                    cfg.crystalPlaceDelay = (cfg.crystalPlaceDelay + 1) % 5;
                    cfg.crystalBreakDelay = cfg.crystalPlaceDelay;
                    saveAndRefresh();
                }).dimensions(bx, y + row * 2, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Anti-Suicide Min HP: " + cfg.crystalMinHealth), b -> {
                    cfg.crystalMinHealth = cfg.crystalMinHealth >= 16 ? 2 : cfg.crystalMinHealth + 2;
                    saveAndRefresh();
                }).dimensions(bx, y + row * 3, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Auto-Switch: " + onOff(cfg.crystalAutoSwitch)), b -> {
                    cfg.crystalAutoSwitch = !cfg.crystalAutoSwitch;
                    saveAndRefresh();
                }).dimensions(bx, y + row * 4, bw, 20).build());
            }

            case ANCHOR -> {
                addDrawableChild(ButtonWidget.builder(Text.literal("Anchor Macro: " + onOff(cfg.anchorMacroEnabled)), b -> {
                    cfg.anchorMacroEnabled = !cfg.anchorMacroEnabled;
                    saveAndRefresh();
                }).dimensions(bx, y, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal(String.format("Anchor Range: %.1f", cfg.anchorRange)), b -> {
                    cfg.anchorRange = cfg.anchorRange >= 5.5 ? 3.0 : cfg.anchorRange + 0.5;
                    saveAndRefresh();
                }).dimensions(bx, y + row, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Step Delay (Ticks): " + cfg.anchorStepDelay), b -> {
                    cfg.anchorStepDelay = (cfg.anchorStepDelay % 5) + 1;
                    saveAndRefresh();
                }).dimensions(bx, y + row * 2, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Safe Min HP: " + cfg.anchorMinHealth), b -> {
                    cfg.anchorMinHealth = cfg.anchorMinHealth >= 16 ? 2 : cfg.anchorMinHealth + 2;
                    saveAndRefresh();
                }).dimensions(bx, y + row * 3, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Return Previous Slot: " + onOff(cfg.anchorAutoReturnSlot)), b -> {
                    cfg.anchorAutoReturnSlot = !cfg.anchorAutoReturnSlot;
                    saveAndRefresh();
                }).dimensions(bx, y + row * 4, bw, 20).build());
            }

            case TARGET -> {
                addDrawableChild(ButtonWidget.builder(Text.literal("Target Filter: " + cfg.targetMode.label), b -> {
                    cfg.targetMode = cfg.targetMode.next();
                    saveAndRefresh();
                }).dimensions(bx, y, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Target Fake PvP Bot: " + onOff(cfg.targetFakeBot)), b -> {
                    cfg.targetFakeBot = !cfg.targetFakeBot;
                    saveAndRefresh();
                }).dimensions(bx, y + row, bw, 20).build());
            }

            case BOT -> {
                String spawnLabel = cfg.botSpawned ? "Despawn Crystal PvP Bot Pro" : "Spawn Crystal PvP Bot Pro";
                addDrawableChild(ButtonWidget.builder(Text.literal(spawnLabel), b -> {
                    MinecraftClient client = MinecraftClient.getInstance();
                    if (cfg.botSpawned) {
                        CrystalBotManager.despawn(client);
                    } else {
                        CrystalBotManager.spawn(client);
                    }
                    saveAndRefresh();
                }).dimensions(bx, y, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Bot Mode: " + cfg.botStyle.label), b -> {
                    cfg.botStyle = cfg.botStyle.next();
                    saveAndRefresh();
                }).dimensions(bx, y + row, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Bot Places Crystals: " + onOff(cfg.botPlaceCrystals)), b -> {
                    cfg.botPlaceCrystals = !cfg.botPlaceCrystals;
                    saveAndRefresh();
                }).dimensions(bx, y + row * 2, bw, 20).build());

                addDrawableChild(ButtonWidget.builder(Text.literal("Bot Auto-Pops Totems: " + onOff(cfg.botUseTotems)), b -> {
                    cfg.botUseTotems = !cfg.botUseTotems;
                    saveAndRefresh();
                }).dimensions(bx, y + row * 3, bw, 20).build());
            }
        }
    }

    private void saveAndRefresh() {
        GalaxyMod.CONFIG.save();
        this.init();
    }

    private String onOff(boolean v) {
        return v ? "ON" : "OFF";
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        GALAXY_BG.render(context, this.width, this.height);

        int panelW = 360;
        int panelH = 250;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        context.fill(left, top, left + panelW, top + panelH, 0xB80B071C);
        context.fill(left, top, left + panelW, top + 2, 0xFF9D4EDD);
        context.fill(left, top + panelH - 2, left + panelW, top + panelH, 0xFF5A189A);
        context.fill(left, top, left + 2, top + panelH, 0xFF7B2CBF);
        context.fill(left + panelW - 2, top, left + panelW, top + panelH, 0xFF7B2CBF);

        context.drawCenteredTextWithShadow(this.textRenderer, "§d§lGALAXY PVP §7| §fRight-Shift Menu", this.width / 2, top + 10, 0xFFFFFF);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
