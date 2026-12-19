package com.example.galaxypvp.ui;

import net.minecraft.client.gui.DrawContext;

import java.util.Random;

public class GalaxyBackground {
    private static final int STAR_COUNT = 140;

    private final float[] starX = new float[STAR_COUNT];
    private final float[] starY = new float[STAR_COUNT];
    private final float[] starSpeed = new float[STAR_COUNT];
    private final int[] starSize = new int[STAR_COUNT];
    private final int[] starColor = new int[STAR_COUNT];

    private long lastTimeNs = System.nanoTime();
    private float nebulaPhase = 0f;

    public GalaxyBackground() {
        Random rng = new Random(42069L);
        int[] palette = {0xFFFFFFFF, 0xFFD4E4FF, 0xFFE6C8FF, 0xFFFFD8F0};

        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i] = rng.nextFloat();
            starY[i] = rng.nextFloat();
            float depth = 0.25f + rng.nextFloat() * 0.75f;
            starSpeed[i] = 0.015f + depth * 0.055f;
            starSize[i] = depth > 0.82f ? 2 : 1;
            int alpha = (int) (110 + depth * 145) << 24;
            starColor[i] = (palette[rng.nextInt(palette.length)] & 0x00FFFFFF) | alpha;
        }
    }

    public void render(DrawContext context, int width, int height) {
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - lastTimeNs) / 1_000_000_000.0f);
        lastTimeNs = now;
        nebulaPhase += dt * 0.6f;

        context.fillGradient(0, 0, width, height, 0xE6050312, 0xEC13072B);

        int waveA = (int) (Math.sin(nebulaPhase) * (height * 0.08f));
        int waveB = (int) (Math.cos(nebulaPhase * 0.7f) * (height * 0.06f));
        context.fillGradient(0, Math.max(0, height / 6 + waveA), width, height / 2 + waveA, 0x004B1B88, 0x266E24B5);
        context.fillGradient(0, height / 2 + waveB, width, Math.min(height, (height * 5) / 6 + waveB), 0x241B4D9C, 0x000A1438);

        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i] += starSpeed[i] * dt;
            starY[i] += starSpeed[i] * 0.35f * dt;

            if (starX[i] > 1.0f) starX[i] -= 1.0f;
            if (starY[i] > 1.0f) starY[i] -= 1.0f;

            int px = (int) (starX[i] * width);
            int py = (int) (starY[i] * height);
            int size = starSize[i];
            context.fill(px, py, px + size, py + size, starColor[i]);
        }
    }
}
