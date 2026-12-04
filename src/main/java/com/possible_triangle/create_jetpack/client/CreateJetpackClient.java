package com.possible_triangle.create_jetpack.client;

import com.possible_triangle.create_jetpack.config.Configs;
import net.fabricmc.api.ClientModInitializer;

public class CreateJetpackClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Configs.loadClient();
        CJClientNetworking.registerClient();
        JetpackKeybinds.register();
        ControlsDisplay.register();
        CJTooltips.register();
        // Note: BlockRenderLayerMap / ChunkSectionLayerMap was removed in Minecraft/Fabric 26.1+;
        // chunk section render layers are inferred automatically from texture transparency.
    }
}
