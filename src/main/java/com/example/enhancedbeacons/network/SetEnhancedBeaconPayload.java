package com.example.enhancedbeacons.network;

import com.example.enhancedbeacons.EnhancedBeacons;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SetEnhancedBeaconPayload(BlockPos pos, int primary, int primaryLevel, int secondary, int secondaryLevel, int[] strengths) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SetEnhancedBeaconPayload> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(EnhancedBeacons.MODID, "set_enhanced_beacon"));

    private static final StreamCodec<ByteBuf, int[]> INTS = StreamCodec.of(
            (buf, values) -> {
                ByteBufCodecs.VAR_INT.encode(buf, values.length);
                for (int value : values) {
                    ByteBufCodecs.VAR_INT.encode(buf, value);
                }
            },
            buf -> {
                int[] values = new int[ByteBufCodecs.VAR_INT.decode(buf)];
                for (int i = 0; i < values.length; i++) {
                    values[i] = ByteBufCodecs.VAR_INT.decode(buf);
                }
                return values;
            });

    private static final StreamCodec<ByteBuf, int[]> LEVELS = StreamCodec.of(
            (buf, values) -> {
                for (int value : values) {
                    ByteBufCodecs.VAR_INT.encode(buf, value);
                }
            },
            buf -> {
                int[] values = new int[4];
                for (int i = 0; i < values.length; i++) {
                    values[i] = ByteBufCodecs.VAR_INT.decode(buf);
                }
                return values;
            });

    public static final StreamCodec<ByteBuf, SetEnhancedBeaconPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SetEnhancedBeaconPayload::pos,
            LEVELS, payload -> new int[] {payload.primary(), payload.primaryLevel(), payload.secondary(), payload.secondaryLevel()},
            INTS, SetEnhancedBeaconPayload::strengths,
            (pos, values, strengths) -> new SetEnhancedBeaconPayload(pos, values[0], values[1], values[2], values[3], strengths));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
