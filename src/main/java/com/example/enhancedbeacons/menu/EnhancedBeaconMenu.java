package com.example.enhancedbeacons.menu;

import com.example.enhancedbeacons.EnhancedBeaconsRegistries;
import com.example.enhancedbeacons.block.EnhancedBeaconBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class EnhancedBeaconMenu extends AbstractContainerMenu {
    private final BlockPos pos;
    private final ContainerLevelAccess access;

    public EnhancedBeaconMenu(int containerId, BlockPos pos, ContainerLevelAccess access) {
        super(EnhancedBeaconsRegistries.ENHANCED_BEACON_MENU.get(), containerId);
        this.pos = pos;
        this.access = access;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.access.evaluate((level, blockPos) -> level.getBlockEntity(blockPos) instanceof EnhancedBeaconBlockEntity
                && player.distanceToSqr(Vec3.atCenterOf(blockPos)) <= 64.0D, true);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
