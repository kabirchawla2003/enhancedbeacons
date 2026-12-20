package com.example.enhancedbeacons.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;

import com.example.enhancedbeacons.block.EnhancedBeaconBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import com.example.enhancedbeacons.particle.StarParticleOptions;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EnhancedBeaconRenderer implements BlockEntityRenderer<EnhancedBeaconBlockEntity> {
    private static final int[] TIER_COLORS = {0xFFD45C, 0x6BFF9A, 0xB77BFF, 0xFFFFF2BF};
    private static final int STAR_PERIOD = 120;
    private final Map<EnhancedBeaconBlockEntity, Long> lastStarTick = new WeakHashMap<>();
    private static final float TIER3_HALO_INNER = 0.35F;
    private static final float TIER3_HALO_OUTER = 0.5F;

    public EnhancedBeaconRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(EnhancedBeaconBlockEntity beacon, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Level level = beacon.getLevel();
        if (level == null || beacon.getLevels() == 0) {
            return;
        }
        int tier = Mth.clamp(beacon.getTier(), 1, TIER_COLORS.length);
        int tierColor = TIER_COLORS[tier - 1];
        boolean active = beacon.isActive();
        BlockPos pos = beacon.getBlockPos();
        List<BeamSection> sections = collectSections(level, pos, tierColor);
        long gameTime = level.getGameTime();
        if (tier == 4 && active) {
            renderStarryBeam(poseStack, bufferSource, sections, gameTime, partialTick);
            // A renderer can run several times per tick, including in shader passes.
            if (lastStarTick.getOrDefault(beacon, -1L) != gameTime) {
                lastStarTick.put(beacon, gameTime);
                spawnStars(level, pos, gameTime);
            }
            return;
        }
        float pulse = active ? pulse(gameTime + partialTick, tier) : 0.0F;
        float innerRadius = 0.2F + pulse;
        float glowRadius = 0.25F + pulse;
        int yOffset = 0;
        for (int i = 0; i < sections.size(); i++) {
            BeamSection section = sections.get(i);
            int height = i == sections.size() - 1 ? BeaconRenderer.MAX_RENDER_Y : section.height;
            BeaconRenderer.renderBeaconBeam(poseStack, bufferSource, BeaconRenderer.BEAM_LOCATION, partialTick, 1.0F, gameTime, yOffset, height, section.color, innerRadius, glowRadius);
            yOffset += section.height;
        }
        if (active && tier == 3) {
            BeaconRenderer.renderBeaconBeam(poseStack, bufferSource, BeaconRenderer.BEAM_LOCATION, partialTick, 1.0F, gameTime, 0, BeaconRenderer.MAX_RENDER_Y, tierColor, TIER3_HALO_INNER + pulse, TIER3_HALO_OUTER + pulse);
        }
        if (active) {
            spawnParticles(level, pos, tier, tierColor, gameTime, partialTick);
        }
    }

    private static void renderStarryBeam(PoseStack poses, MultiBufferSource buffers, List<BeamSection> sections,
                                         long gameTime, float partialTick) {
        double phase = (gameTime % STAR_PERIOD + partialTick) * (2 * Math.PI / STAR_PERIOD);
        // The three lower tiers fold into the core once per revolution.
        float flare = (float) Math.pow(0.5 + 0.5 * Math.cos(phase), 8);
        double orbit = 0.42 * (1 - flare);
        int offset = 1;
        for (int i = 0; i < sections.size(); i++) {
            BeamSection section = sections.get(i);
            int height = i == sections.size() - 1 ? BeaconRenderer.MAX_RENDER_Y : section.height - (i == 0 ? 1 : 0);
            if (height == 0) continue;
            BeaconRenderer.renderBeaconBeam(poses, buffers, BeaconRenderer.BEAM_LOCATION, partialTick, 1.0F,
                    gameTime, offset, height, section.color, 0.24F + 0.13F * flare, 0.38F + 0.24F * flare);
            for (int strand = 0; strand < 3; strand++) {
                double angle = phase + strand * (2 * Math.PI / 3);
                int color = 0xFF000000 | TIER_COLORS[strand];
                if (i > 0) {
                    color = FastColor.ARGB32.average(color, section.color);
                }
                poses.pushPose();
                poses.translate(orbit * Math.cos(angle), 0, orbit * Math.sin(angle));
                BeaconRenderer.renderBeaconBeam(poses, buffers, BeaconRenderer.BEAM_LOCATION, partialTick, 1.0F,
                        gameTime, offset, height, color, 0.045F, 0.09F);
                poses.popPose();
            }
            offset += section.height;
        }
    }

    private static float pulse(float time, int tier) {
        float speed = switch (tier) {
            case 2 -> 0.12F;
            case 3 -> 0.2F;
            default -> 0.06F;
        };
        float amount = tier == 1 ? 0.02F : 0.04F;
        return (Mth.sin(time * speed) * 0.5F + 0.5F) * amount;
    }

    private static void spawnParticles(Level level, BlockPos pos, int tier, int color, long gameTime, float partialTick) {
        RandomSource random = level.getRandom();
        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 1.0D;
        double z = pos.getZ() + 0.5D;
        double time = gameTime + partialTick;
        switch (tier) {
            case 1 -> {
                spawnHelix(level, random, color, x, y, z, time, 1, 0.5D, 0.04D, 8.0D, 0.9F, 0.25F);
                spawnShockwave(level, random, color, x, y, z, time, 100.0D, 0.6D, 2.0D, 4.0D, 0.8F, 0.4F);
            }
            case 2 -> {
                spawnHelix(level, random, color, x, y, z, time, 2, 0.6D, 0.07D, 12.0D, 1.0F, 0.35F);
                spawnShockwave(level, random, color, x, y, z, time, 70.0D, 0.7D, 3.0D, 8.0D, 0.9F, 0.5F);
            }
            case 3 -> {
                spawnHelix(level, random, color, x, y, z, time, 3, 0.7D, 0.12D, 20.0D, 1.2F, 0.5F);
                spawnShockwave(level, random, color, x, y, z, time, 50.0D, 0.8D, 4.0D, 14.0D, 1.1F, 0.6F);
                if (random.nextFloat() < 0.3F) {
                    double height = random.nextDouble() * 20.0D;
                    double angle = random.nextDouble() * Math.PI * 2.0D;
                    double radius = 0.5D + random.nextDouble() * 1.5D;
                    level.addParticle(ParticleTypes.END_ROD, x + Math.cos(angle) * radius, y + height, z + Math.sin(angle) * radius, 0.0D, 0.02D, 0.0D);
                }
            }
        }
    }

    private static void spawnStars(Level level, BlockPos pos, long gameTime) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 1.0;
        double z = pos.getZ() + 0.5;
        if (gameTime % STAR_PERIOD == 0) {
            StarParticleOptions spark = new StarParticleOptions(new Vector3f(1F, 0.84F, 0.54F), 0.16F);
            // Trace each edge so the expanding five-point outline stays readable.
            for (int i = 0; i < 10; i++) {
                double angle = i * Math.PI / 5;
                double next = angle + Math.PI / 5;
                double speed = i % 2 == 0 ? 0.24 : 0.10;
                double nextSpeed = i % 2 == 0 ? 0.10 : 0.24;
                for (int step = 0; step < 3; step++) {
                    double dx = Mth.lerp(step / 3.0, speed * Math.cos(angle), nextSpeed * Math.cos(next));
                    double dz = Mth.lerp(step / 3.0, speed * Math.sin(angle), nextSpeed * Math.sin(next));
                    level.addParticle(spark, x, y, z, dx, 0.085, dz);
                }
            }
        }
        RandomSource random = level.getRandom();
        double angle = random.nextDouble() * Math.PI * 2;
        if (gameTime % 10 == 0) {
            // Follow the square outline just outside the glass, leaving the core clear.
            double edge = 0.55 / Math.max(Math.abs(Math.cos(angle)), Math.abs(Math.sin(angle)));
            level.addParticle(new StarParticleOptions(new Vector3f(1F, 0.84F, 0.72F), 0.065F),
                    x + edge * Math.cos(angle), y - 0.72 + random.nextDouble() * 0.56, z + edge * Math.sin(angle),
                    0, 0.013, 0);
        }
        // Keep half the sparkles near eye level, with a wider field higher up.
        boolean low = gameTime % 2 == 0;
        double height = low ? random.nextDouble() * 5 : 5 + random.nextDouble() * 19;
        double radius = 0.8 + random.nextDouble() * (low ? 2.2 : 3.7);
        float size = 0.12F + random.nextFloat() * 0.07F;
        level.addParticle(new StarParticleOptions(new Vector3f(1F, 0.95F, 0.75F), size),
                x + radius * Math.cos(angle), y + height, z + radius * Math.sin(angle),
                0.018 * Math.cos(angle), 0.085, 0.018 * Math.sin(angle));
    }

    private static void spawnHelix(Level level, RandomSource random, int color, double x, double y, double z, double time, int strands, double radius, double speed, double height, float scale, float chance) {
        if (random.nextFloat() >= chance) {
            return;
        }
        double h = random.nextDouble() * height;
        int strand = random.nextInt(strands);
        double angle = time * speed + strand * Math.PI * 2.0D / strands + h * 0.25D;
        double spread = radius + Math.sin(h * 0.3D) * 0.1D;
        addDust(level, color, scale, x + Math.cos(angle) * spread, y + h, z + Math.sin(angle) * spread, 0.0D, 0.02D, 0.0D);
    }

    private static void spawnShockwave(Level level, RandomSource random, int color, double x, double y, double z, double time, double period, double startRadius, double endRadius, double rise, float scale, float chance) {
        if (random.nextFloat() >= chance) {
            return;
        }
        double phase = (time % period) / period;
        double ringRadius = startRadius + (endRadius - startRadius) * phase;
        double ringY = y + rise * phase;
        int points = 10;
        double offset = time * 0.05D;
        for (int i = 0; i < points; i++) {
            double angle = offset + i * Math.PI * 2.0D / points;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            addDust(level, color, scale, x + cos * ringRadius, ringY, z + sin * ringRadius, cos * 0.03D, 0.0D, sin * 0.03D);
        }
    }

    private static void addDust(Level level, int color, float scale, double x, double y, double z, double dx, double dy, double dz) {
        Vector3f rgb = new Vector3f(FastColor.ARGB32.red(color) / 255.0F, FastColor.ARGB32.green(color) / 255.0F, FastColor.ARGB32.blue(color) / 255.0F);
        level.addParticle(new DustParticleOptions(rgb, scale), x, y, z, dx, dy, dz);
    }

    private static List<BeamSection> collectSections(Level level, BlockPos pos, int tierColor) {
        List<BeamSection> sections = new ArrayList<>();
        BeamSection current = new BeamSection(tierColor);
        sections.add(current);
        for (int y = pos.getY() + 1; y < level.getMaxBuildHeight(); y++) {
            BlockPos checkPos = new BlockPos(pos.getX(), y, pos.getZ());
            BlockState state = level.getBlockState(checkPos);
            Integer color = state.getBeaconColorMultiplier(level, checkPos, pos);
            if (color != null) {
                if (color == current.color) {
                    current.height++;
                } else {
                    current = new BeamSection(FastColor.ARGB32.average(current.color, color));
                    sections.add(current);
                }
            } else {
                if (state.getLightBlock(level, checkPos) >= 15 && !state.is(Blocks.BEDROCK)) {
                    break;
                }
                current.height++;
            }
        }
        return sections;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public AABB getRenderBoundingBox(EnhancedBeaconBlockEntity beacon) {
        BlockPos pos = beacon.getBlockPos();
        return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0D, BeaconRenderer.MAX_RENDER_Y, pos.getZ() + 1.0D);
    }

    @Override
    public boolean shouldRenderOffScreen(EnhancedBeaconBlockEntity beacon) {
        return true;
    }

    private static final class BeamSection {
        private final int color;
        private int height = 1;

        private BeamSection(int color) {
            this.color = color;
        }
    }
}
