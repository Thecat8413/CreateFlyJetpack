package com.possible_triangle.create_jetpack.mixin.client;

import com.possible_triangle.create_jetpack.index.CJBlocks;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.content.equipment.armor.BacktankRenderer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BacktankRenderer.class)
public abstract class BacktankRendererMixin {

    @Inject(method = "getCogsModel", at = @At("HEAD"), cancellable = true)
    private static void createJetpack$netheriteCogs(BlockState state, CallbackInfoReturnable<PartialModel> cir) {
        if (state.is(CJBlocks.NETHERITE_JETPACK)) {
            cir.setReturnValue(AllPartialModels.NETHERITE_BACKTANK_COGS);
        }
    }

    @Inject(method = "getShaftModel", at = @At("HEAD"), cancellable = true)
    private static void createJetpack$netheriteShaft(BlockState state, CallbackInfoReturnable<PartialModel> cir) {
        if (state.is(CJBlocks.NETHERITE_JETPACK)) {
            cir.setReturnValue(AllPartialModels.NETHERITE_BACKTANK_SHAFT);
        }
    }
}
