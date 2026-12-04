package com.possible_triangle.create_jetpack.network;

import com.possible_triangle.create_jetpack.config.Configs;
import com.possible_triangle.create_jetpack.flight.JetpackFlightHandler;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class CJNetworking {

    private CJNetworking() {
    }

    public static void registerCommon() {
        PayloadTypeRegistry.clientboundPlay().register(SyncConfigPayload.TYPE, SyncConfigPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(JetpackInputPayload.TYPE, JetpackInputPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(JetpackInputPayload.TYPE, (payload, context) ->
                context.server().execute(() -> JetpackFlightHandler.updatePlayerInput(context.player(), payload))
        );

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                ServerPlayNetworking.send(handler.getPlayer(), new SyncConfigPayload(Configs.SERVER))
        );

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                JetpackFlightHandler.clearPlayer(handler.getPlayer().getUUID())
        );
    }
}
