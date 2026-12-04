package com.possible_triangle.create_jetpack.index;

import com.possible_triangle.create_jetpack.CJConstants;
import com.possible_triangle.create_jetpack.world.block.JetpackBlock;
import com.zurrtum.create.AllBlockEntityTypes;
import com.zurrtum.create.api.stress.BlockStressValues;
import com.zurrtum.create.infrastructure.config.CStress;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class CJBlocks {

    public static final ResourceKey<Block> JETPACK_KEY = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(CJConstants.MOD_ID, "jetpack")
    );
    public static final ResourceKey<Block> NETHERITE_JETPACK_KEY = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(CJConstants.MOD_ID, "netherite_jetpack")
    );

    public static final JetpackBlock JETPACK = (JetpackBlock) Blocks.register(
            JETPACK_KEY,
            JetpackBlock::new,
            BlockBehaviour.Properties.ofFullCopy((BlockBehaviour) Blocks.COPPER_BLOCK.weathering().unaffected())
    );

    public static final JetpackBlock NETHERITE_JETPACK = (JetpackBlock) Blocks.register(
            NETHERITE_JETPACK_KEY,
            JetpackBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK)
    );

    private CJBlocks() {
    }

    public static void register() {
        AllBlockEntityTypes.BACKTANK.addValidBlock(JETPACK);
        AllBlockEntityTypes.BACKTANK.addValidBlock(NETHERITE_JETPACK);
        CStress.setImpact(JETPACK, 4.0);
        CStress.setImpact(NETHERITE_JETPACK, 4.0);
        BlockStressValues.IMPACTS.register(JETPACK, () -> 4.0);
        BlockStressValues.IMPACTS.register(NETHERITE_JETPACK, () -> 4.0);
    }
}
