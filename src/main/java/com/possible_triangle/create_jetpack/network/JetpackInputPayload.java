package com.possible_triangle.create_jetpack.network;

import com.possible_triangle.create_jetpack.CJConstants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record JetpackInputPayload(
        boolean active,
        boolean hover,
        boolean ascend,
        boolean descend,
        boolean forward,
        boolean backward,
        boolean left,
        boolean right
) implements CustomPacketPayload {

    public static final Type<JetpackInputPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(CJConstants.MOD_ID, "jetpack_input"));

    public static final StreamCodec<RegistryFriendlyByteBuf, JetpackInputPayload> STREAM_CODEC =
            ByteBufCodecs.BYTE.map(JetpackInputPayload::unpack, JetpackInputPayload::pack).cast();

    private byte pack() {
        int flags = 0;
        if (active) flags |= 1;
        if (hover) flags |= 2;
        if (ascend) flags |= 4;
        if (descend) flags |= 8;
        if (forward) flags |= 16;
        if (backward) flags |= 32;
        if (left) flags |= 64;
        if (right) flags |= 128;
        return (byte) flags;
    }

    private static JetpackInputPayload unpack(byte flags) {
        return new JetpackInputPayload(
                (flags & 1) != 0,
                (flags & 2) != 0,
                (flags & 4) != 0,
                (flags & 8) != 0,
                (flags & 16) != 0,
                (flags & 32) != 0,
                (flags & 64) != 0,
                (flags & 128) != 0
        );
    }

    @Override
    public Type<JetpackInputPayload> type() {
        return TYPE;
    }
}
