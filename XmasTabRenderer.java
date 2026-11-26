package com.example.swiatecznytab.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Lekki renderer Zero-GC (ponizej 1 KB RAM): brak alokacji obiektow w klatce,
 * automatyczne skalowanie lampek, girlandy i platkow sniegu do ekranu i GUI Scale.
 */
public final class XmasTabRenderer {

    private static final int[] BRIGHT_COLORS = {
        0xFFFF3B30, // Czerwony
        0xFF34C759, // Zielony
        0xFFFFCC00, // Zloty
        0xFF007AFF, // Niebieski
        0xFFFF9500  // Pomaranczowy
    };

    private static final int[] DIM_COLORS = {
        0xFF7F1D18,
        0xFF1A632C,
        0xFF7F6600,
        0xFF003D7F,
        0xFF7F4A00
    };

    private static final int WIRE_COLOR = 0xDD1E2226;
    private static final int SOCKET_COLOR = 0xFF111315;
    private static final int HIGHLIGHT_COLOR = 0x66FFFFFF;
    private static final int SNOW_COLOR = 0xDDFFFFFF;

    // Statyczna pula platkow sniegu (prymitywne tablice = zero alokacji w runtime)
    private static final int SNOW_COUNT = 24;
    private static final float[] SNOW_X = new float[SNOW_COUNT];
    private static final float[] SNOW_SPEED = new float[SNOW_COUNT];
    private static final float[] SNOW_OFFSET = new float[SNOW_COUNT];

    static {
        for (int i = 0; i < SNOW_COUNT; i++) {
            SNOW_X[i] = ((i * 43) % 100) / 100.0f;
            SNOW_SPEED[i] = 0.035f + ((i % 4) * 0.012f);
            SNOW_OFFSET[i] = (i * 0.23f) % 1.0f;
        }
    }

    private XmasTabRenderer() {}

    public static void renderOverlay(GuiGraphicsExtractor graphics, boolean lightsEnabled, boolean snowEnabled) {
        final int width = graphics.guiWidth();
        final int height = graphics.guiHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        final long now = System.currentTimeMillis();

        if (snowEnabled) {
            renderSnow(graphics, width, Math.min(160, height / 2), now);
        }

        if (lightsEnabled) {
            renderLights(graphics, width, height, now);
        }
    }

    private static void renderLights(GuiGraphicsExtractor graphics, int width, int height, long now) {
        final int topY = Math.max(4, height / 120);
        graphics.fill(0, topY, width, topY + 1, WIRE_COLOR);

        final int spacing = 18;
        final long phase = now / 420L;
        int idx = 0;

        for (int x = 9; x < width - 8; x += spacing) {
            int sag = (idx % 3 == 1) ? 2 : ((idx % 3 == 2) ? 1 : 0);
            int bulbY = topY + 1 + sag;

            boolean isBright = ((phase + idx) & 1L) == 0L;
            int colorIdx = idx % BRIGHT_COLORS.length;
            int color = isBright ? BRIGHT_COLORS[colorIdx] : DIM_COLORS[colorIdx];

            // Oprawka
            graphics.fill(x - 1, bulbY, x + 2, bulbY + 2, SOCKET_COLOR);
            // Zarowka
            graphics.fill(x - 2, bulbY + 2, x + 3, bulbY + 7, color);
            // Błysk na włączonej lampce
            if (isBright) {
                graphics.fill(x - 1, bulbY + 2, x, bulbY + 4, HIGHLIGHT_COLOR);
            }

            idx++;
        }
    }

    private static void renderSnow(GuiGraphicsExtractor graphics, int width, int dropHeight, long now) {
        final float seconds = (now % 60000L) / 1000.0f;
        for (int i = 0; i < SNOW_COUNT; i++) {
            float progress = (SNOW_OFFSET[i] + seconds * SNOW_SPEED[i]) % 1.0f;
            int drift = (int) (Math.sin(seconds * 2.0f + i) * 3.0);
            int x = (int) (SNOW_X[i] * width) + drift;
            int y = (int) (progress * dropHeight);
            int size = (i % 3 == 0) ? 3 : 2;
            graphics.fill(x, y, x + size, y + size, SNOW_COLOR);
        }
    }
}
