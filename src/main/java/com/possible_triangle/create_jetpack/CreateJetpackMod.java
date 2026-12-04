package com.possible_triangle.create_jetpack;

import com.possible_triangle.create_jetpack.config.Configs;
import com.possible_triangle.create_jetpack.flight.JetpackFlightHandler;
import com.possible_triangle.create_jetpack.index.CJBlocks;
import com.possible_triangle.create_jetpack.index.CJItems;
import com.possible_triangle.create_jetpack.network.CJNetworking;
import net.fabricmc.api.ModInitializer;

public class CreateJetpackMod implements ModInitializer {

    @Override
    public void onInitialize() {
        Configs.loadServer();
        CJBlocks.register();
        CJItems.register();
        CJNetworking.registerCommon();
        JetpackFlightHandler.registerServerEvents();
    }
}
