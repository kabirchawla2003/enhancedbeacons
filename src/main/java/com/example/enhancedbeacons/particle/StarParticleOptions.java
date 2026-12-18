package com.example.enhancedbeacons.particle;

import org.joml.Vector3f;

import com.example.enhancedbeacons.EnhancedBeaconsRegistries;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record StarParticleOptions(Vector3f color, float scale) implements ParticleOptions {
    public static final MapCodec<StarParticleOptions> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            com.mojang.serialization.Codec.FLOAT.fieldOf("red").forGetter(options -> options.color().x()),
            com.mojang.serialization.Codec.FLOAT.fieldOf("green").forGetter(options -> options.color().y()),
            com.mojang.serialization.Codec.FLOAT.fieldOf("blue").forGetter(options -> options.color().z()),
            com.mojang.serialization.Codec.FLOAT.fieldOf("scale").forGetter(StarParticleOptions::scale)
    ).apply(instance, (red, green, blue, scale) -> new StarParticleOptions(new Vector3f(red, green, blue), scale)));

    public static final StreamCodec<RegistryFriendlyByteBuf, StarParticleOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, options -> options.color().x(),
            ByteBufCodecs.FLOAT, options -> options.color().y(),
            ByteBufCodecs.FLOAT, options -> options.color().z(),
            ByteBufCodecs.FLOAT, StarParticleOptions::scale,
            (red, green, blue, scale) -> new StarParticleOptions(new Vector3f(red, green, blue), scale)
    );

    @Override
    public ParticleType<StarParticleOptions> getType() {
        return EnhancedBeaconsRegistries.STAR_PARTICLE.get();
    }
}
