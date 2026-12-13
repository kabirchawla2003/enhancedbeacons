package com.example.enhancedbeacons.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import com.example.enhancedbeacons.block.EnhancedBeaconBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EnhancedBeaconRenderer implements BlockEntityRenderer<EnhancedBeaconBlockEntity> {
    private static final int WHITE = 0xFFFFFF;

    public EnhancedBeaconRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(EnhancedBeaconBlockEntity beacon, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Level level = beacon.getLevel();
        if (level == null || beacon.getLevels() == 0) {
            return;
        }
        List<BeamSection> sections = collectSections(level, beacon.getBlockPos());
        long gameTime = level.getGameTime();
        int yOffset = 0;
        for (int i = 0; i < sections.size(); i++) {
            BeamSection section = sections.get(i);
            int height = i == sections.size() - 1 ? BeaconRenderer.MAX_RENDER_Y : section.height;
            BeaconRenderer.renderBeaconBeam(poseStack, bufferSource, BeaconRenderer.BEAM_LOCATION, partialTick, 1.0F, gameTime, yOffset, height, section.color, 0.2F, 0.25F);
            yOffset += section.height;
        }
    }

    private static List<BeamSection> collectSections(Level level, BlockPos pos) {
        List<BeamSection> sections = new ArrayList<>();
        BeamSection current = new BeamSection(WHITE);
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
