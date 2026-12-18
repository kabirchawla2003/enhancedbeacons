package com.example.enhancedbeacons.client;

import com.example.enhancedbeacons.particle.StarParticleOptions;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StarParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    private StarParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, StarParticleOptions options, SpriteSet sprites) {
        super(level, x, y, z, dx, dy, dz);
        this.sprites = sprites;
        this.rCol = options.color().x();
        this.gCol = options.color().y();
        this.bCol = options.color().z();
        this.lifetime = 30 + this.random.nextInt(20);
        this.quadSize = options.scale() * (0.8F + this.random.nextFloat() * 0.4F);
        this.hasPhysics = false;
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.sprites);
        this.quadSize *= 0.97F;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_LIT;
    }

    public static class Provider implements ParticleProvider<StarParticleOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public StarParticle createParticle(StarParticleOptions options, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new StarParticle(level, x, y, z, dx, dy, dz, options, this.sprites);
        }
    }
}
