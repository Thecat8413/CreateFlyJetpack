package com.possible_triangle.create_jetpack.config;

import java.time.LocalDate;

public class ClientConfig {

    public OverlayConfig overlay = new OverlayConfig();
    public EffectsConfig effects = new EffectsConfig();

    public boolean shouldSpawnSnowParticles() {
        if (!effects.seasonal) {
            return false;
        }
        LocalDate now = LocalDate.now();
        return now.getMonthValue() == 12 && now.getDayOfMonth() <= 26;
    }

    public void sanitize() {
        if (overlay == null) {
            overlay = new OverlayConfig();
        }
        if (effects == null) {
            effects = new EffectsConfig();
        }
    }

    public static class OverlayConfig {
        public boolean enabled = true;
        public int positionX = 6;
        public int positionY = 6;
        public double scale = 1.0;
    }

    public static class EffectsConfig {
        public boolean seasonal = true;
    }
}
