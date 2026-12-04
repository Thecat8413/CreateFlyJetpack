package com.possible_triangle.create_jetpack.index;

import com.possible_triangle.create_jetpack.CJConstants;
import com.possible_triangle.create_jetpack.world.item.JetpackItem;
import com.zurrtum.create.AllCreativeModeTabs;
import com.zurrtum.create.content.equipment.armor.AllArmorMaterials;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public final class CJItems {

    public static final ResourceKey<Item> JETPACK_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(CJConstants.MOD_ID, "jetpack")
    );
    public static final ResourceKey<Item> NETHERITE_JETPACK_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(CJConstants.MOD_ID, "netherite_jetpack")
    );

    public static final JetpackItem JETPACK = Registry.register(
            BuiltInRegistries.ITEM,
            JETPACK_KEY,
            new JetpackItem(
                    CJBlocks.JETPACK,
                    AllArmorMaterials.chest(AllArmorMaterials.COPPER)
                            .rarity(Rarity.RARE)
                            .setId(JETPACK_KEY)
            )
    );

    public static final JetpackItem NETHERITE_JETPACK = Registry.register(
            BuiltInRegistries.ITEM,
            NETHERITE_JETPACK_KEY,
            new JetpackItem.Layered(
                    CJBlocks.NETHERITE_JETPACK,
                    AllArmorMaterials.chest(AllArmorMaterials.NETHERITE)
                            .fireResistant()
                            .rarity(Rarity.EPIC)
                            .setId(NETHERITE_JETPACK_KEY),
                    Identifier.fromNamespaceAndPath("create", "textures/models/armor/netherite_diving_layer.png")
            )
    );

    private CJItems() {
    }

    public static void register() {
        CreativeModeTabEvents.modifyOutputEvent(AllCreativeModeTabs.BASE_GROUP).register(output -> {
            output.accept(JETPACK.getMaxAirStack());
            output.accept(NETHERITE_JETPACK.getMaxAirStack());
        });
    }
}
