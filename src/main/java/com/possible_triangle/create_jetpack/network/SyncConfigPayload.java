package com.possible_triangle.create_jetpack.network;

import com.possible_triangle.create_jetpack.CJConstants;
import com.possible_triangle.create_jetpack.config.Configs;
import com.possible_triangle.create_jetpack.config.ServerConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SyncConfigPayload(String configJson) implements CustomPacketPayload {

    public static final Type<SyncConfigPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(CJConstants.MOD_ID, "sync_config"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncConfigPayload> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(SyncConfigPayload::new, SyncConfigPayload::configJson).cast();

    public SyncConfigPayload(ServerConfig config) {
        this(Configs.GSON.toJson(config));
    }

    public ServerConfig config() {
        ServerConfig parsed = Configs.GSON.fromJson(configJson, ServerConfig.class);
        if (parsed == null) {
            parsed = new ServerConfig();
        }
        parsed.sanitize();
        return parsed;
    }

    @Override
    public Type<SyncConfigPayload> type() {
        return TYPE;
    }
}
