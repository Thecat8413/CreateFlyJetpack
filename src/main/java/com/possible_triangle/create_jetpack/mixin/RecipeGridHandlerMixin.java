package com.possible_triangle.create_jetpack.mixin;

import com.possible_triangle.create_jetpack.world.item.JetpackItem;
import com.zurrtum.create.content.equipment.armor.BacktankItem;
import com.zurrtum.create.content.kinetics.crafter.RecipeGridHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeGridHandler.class)
public abstract class RecipeGridHandlerMixin {

    @Inject(method = "tryToApplyRecipe", at = @At("RETURN"))
    private static void createJetpack$copyBacktankComponents(
            ServerLevel world,
            RecipeGridHandler.GroupedItems items,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        ItemStack result = cir.getReturnValue();
        if (result == null || !(result.getItem() instanceof JetpackItem)) {
            return;
        }
        for (ItemStack ingredient : items.toCraftingInput().items()) {
            if (!ingredient.isEmpty() && ingredient.getItem() instanceof BacktankItem) {
                result.applyComponents(ingredient.getComponentsPatch());
                break;
            }
        }
    }
}
