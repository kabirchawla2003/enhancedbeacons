package com.example.enhancedbeacons.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.server.level.ServerLevel;
import com.example.enhancedbeacons.bonus.BeaconBonuses;
import javax.annotation.Nullable;

import com.example.enhancedbeacons.EnhancedBeaconsRegistries;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class EnhancedBeaconBlock extends BaseEntityBlock {
    private final int tier;

    public EnhancedBeaconBlock(BlockBehaviour.Properties properties, int tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(properties -> new EnhancedBeaconBlock(properties, this.tier));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnhancedBeaconBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, EnhancedBeaconsRegistries.ENHANCED_BEACON_BLOCK_ENTITY.get(), EnhancedBeaconBlockEntity::tick);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                   BlockPos neighbor, boolean moving) {
        super.neighborChanged(state, level, pos, block, neighbor, moving);
        if (tier == 4 && !level.isClientSide && neighbor.equals(pos.below())
                && level.getBlockEntity(pos) instanceof EnhancedBeaconBlockEntity beacon) {
            beacon.updateStarBase();
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (tier == 4 && !next.is(this) && level instanceof ServerLevel server) {
            BeaconBonuses.trackTierFour(server, pos, false);
            StellarLinks.get(server).remove(server, pos);
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof EnhancedBeaconBlockEntity beacon && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(beacon, buffer -> buffer.writeBlockPos(pos));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    public int getTier() {
        return this.tier;
    }
}
