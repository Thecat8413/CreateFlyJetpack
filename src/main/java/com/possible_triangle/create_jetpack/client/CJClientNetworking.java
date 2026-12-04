package com.possible_triangle.create_jetpack.client;

import com.possible_triangle.create_jetpack.CJConstants;
import com.possible_triangle.create_jetpack.config.Configs;
import com.possible_triangle.create_jetpack.network.SyncConfigPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class CJClientNetworking {

    public static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(SyncConfigPayload.TYPE, (payload, context) ->
                context.client().execute(() -> {
                    Configs.SYNCED_SERVER = payload.config();
                    CJConstants.LOGGER.debug("Synced server config from server");
                })
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            Configs.SYNCED_SERVER = null;
            JetpackKeybinds.reset();
        });
    }
}
