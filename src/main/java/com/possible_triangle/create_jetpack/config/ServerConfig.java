package com.possible_triangle.create_jetpack.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jspecify.annotations.Nullable;

public class ServerConfig {

    public AirConfig air = new AirConfig();
    public SpeedConfig speed = new SpeedConfig();
    public FeaturesConfig features = new FeaturesConfig();
    public int heightAboveGroundLimit = -1;
    public EnchantmentsConfig enchantments = new EnchantmentsConfig();

    public @Nullable Integer getHeightAboveGroundLimit() {
        return heightAboveGroundLimit >= 0 ? heightAboveGroundLimit : null;
    }

    public void sanitize() {
        if (air == null) {
            air = new AirConfig();
        }
        if (speed == null) {
            speed = new SpeedConfig();
        }
        if (features == null) {
            features = new FeaturesConfig();
        }
        if (enchantments == null) {
            enchantments = new EnchantmentsConfig();
        } else if (enchantments.list == null) {
            enchantments.list = new ArrayList<>();
        }
    }

    public static class AirConfig {
        public int secondsPerTank = 450;
        public int secondsPerTankHover = 900;
    }

    public static class SpeedConfig {
        public double horizontal = 0.02;
        public double vertical = 0.4;
        public double acceleration = 0.6;
        public double hoverDescend = -0.03;
        public double swimModifier = 1.8;
    }

    public static class FeaturesConfig {
        public double elytraBoost = 1.25;
    }

    public static class EnchantmentsConfig {
        public List<String> list = new ArrayList<>();
        public boolean isBlacklist = true;

        public boolean isAllowed(Holder<Enchantment> enchantment) {
            Optional<ResourceKey<Enchantment>> key = enchantment.unwrapKey();
            if (key.isEmpty()) {
                return false;
            }
            Identifier id = key.get().identifier();
            boolean contained = list.stream()
                    .map(Identifier::tryParse)
                    .filter(Objects::nonNull)
                    .anyMatch(id::equals);
            return contained != isBlacklist;
        }
    }
}
