package com.example.enhancedbeacons.network;

import com.example.enhancedbeacons.EnhancedBeacons;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SetChosenEffectsPayload(BlockPos pos, int[] effects, int[] levels) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SetChosenEffectsPayload> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(EnhancedBeacons.MODID, "set_chosen_effects"));

    private static final StreamCodec<ByteBuf, int[]> INTS = StreamCodec.of(
            (buf, values) -> {
                for (int value : values) {
                    ByteBufCodecs.VAR_INT.encode(buf, value);
                }
            },
            buf -> {
                int[] values = new int[5];
                for (int i = 0; i < values.length; i++) {
                    values[i] = ByteBufCodecs.VAR_INT.decode(buf);
                }
                return values;
            });

    public static final StreamCodec<ByteBuf, SetChosenEffectsPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SetChosenEffectsPayload::pos,
            INTS, SetChosenEffectsPayload::effects,
            INTS, SetChosenEffectsPayload::levels,
            SetChosenEffectsPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
