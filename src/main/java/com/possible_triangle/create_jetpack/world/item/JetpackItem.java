package com.possible_triangle.create_jetpack.world.item;

import com.possible_triangle.create_jetpack.config.Configs;
import com.possible_triangle.create_jetpack.config.ServerConfig;
import com.zurrtum.create.content.equipment.armor.BacktankItem;
import com.zurrtum.create.content.equipment.armor.BacktankUtil;
import com.zurrtum.create.foundation.item.LayeredArmorItem;
import com.zurrtum.create.infrastructure.particle.AirParticleData;
import java.util.List;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

public class JetpackItem extends BacktankItem {

    private static final List<Vec3> THRUSTER_OFFSETS = List.of(
            new Vec3(-0.35, 0.7, -0.5),
            new Vec3(0.35, 0.7, -0.5)
    );

    public JetpackItem(Block block, Properties settings) {
        super(block, settings);
    }

    @Override
    public boolean canBeEnchantedWith(ItemStack stack, Holder<Enchantment> enchantment, EnchantingContext context) {
        return super.canBeEnchantedWith(stack, enchantment, context)
                && Configs.getEffectiveServer().enchantments.isAllowed(enchantment);
    }

    public static ItemStack getEquippedJetpack(LivingEntity entity) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        return chest.getItem() instanceof JetpackItem ? chest : ItemStack.EMPTY;
    }

    public static boolean hasAir(LivingEntity entity) {
        if (entity instanceof Player player && player.isCreative()) {
            return true;
        }
        List<ItemStack> tanks = BacktankUtil.getAllWithAir(entity);
        if (tanks.isEmpty()) {
            return false;
        }
        int air = BacktankUtil.getAir(tanks.getFirst());
        int secondsPerTank = Configs.getEffectiveServer().air.secondsPerTank;
        float cost = secondsPerTank > 0 ? (float) BacktankUtil.maxAirWithoutEnchants() / secondsPerTank : 0F;
        return air >= cost;
    }

    public static void consumeAir(LivingEntity entity, boolean hovering) {
        if (entity.tickCount % 20 != 0) {
            return;
        }
        ServerConfig config = Configs.getEffectiveServer();
        int secondsPerTank = hovering ? config.air.secondsPerTankHover : config.air.secondsPerTank;
        BacktankUtil.canAbsorbDamage(entity, secondsPerTank);
    }

    public static ParticleOptions getThrusterParticle() {
        return Configs.CLIENT.shouldSpawnSnowParticles()
                ? ParticleTypes.SNOWFLAKE
                : new AirParticleData(0F, 0.01F);
    }

    public static void spawnThrusterParticles(LivingEntity entity) {
        ParticleOptions particle = getThrusterParticle();
        float yawRadians = -entity.getYRot() * Mth.DEG_TO_RAD;
        Vec3 basePos = entity.position();
        for (Vec3 offset : THRUSTER_OFFSETS) {
            Vec3 pos = basePos.add(offset.yRot(yawRadians));
            entity.level().addParticle(particle, pos.x, pos.y, pos.z, 0.0, -0.25, 0.0);
        }
    }

    public static class Layered extends JetpackItem implements LayeredArmorItem {
        private final Identifier layer;

        public Layered(Block block, Properties settings, Identifier layer) {
            super(block, settings);
            this.layer = layer;
        }

        @Override
        public Identifier getLayerTexture() {
            return this.layer;
        }
    }
}
