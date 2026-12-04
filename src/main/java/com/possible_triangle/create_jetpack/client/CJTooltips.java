package com.possible_triangle.create_jetpack.client;

import com.possible_triangle.create_jetpack.index.CJItems;
import com.zurrtum.create.client.catnip.lang.FontHelper;
import com.zurrtum.create.client.foundation.item.ItemDescription;
import com.zurrtum.create.client.foundation.item.KineticStats;
import com.zurrtum.create.client.foundation.item.TooltipModifier;
import net.minecraft.world.item.Item;

public class CJTooltips {

    public static void register() {
        register(CJItems.JETPACK);
        register(CJItems.NETHERITE_JETPACK);
    }

    private static void register(Item item) {
        TooltipModifier.REGISTRY.register(
                item,
                new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                        .andThen(TooltipModifier.mapNull(KineticStats.create(item)))
        );
    }
}
