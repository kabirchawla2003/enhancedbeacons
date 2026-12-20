package com.example.enhancedbeacons.menu;

import com.example.enhancedbeacons.bonus.DomainAbility;
import com.example.enhancedbeacons.EnhancedBeaconsAdvancements;

import com.example.enhancedbeacons.bonus.StellarAbilities;
import com.example.enhancedbeacons.EnhancedBeaconsRegistries;
import com.example.enhancedbeacons.block.EnhancedBeaconBlockEntity;

import com.example.enhancedbeacons.block.StellarLinks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class EnhancedBeaconMenu extends AbstractContainerMenu {
    private static final DomainAbility[] ABILITIES = DomainAbility.values();
    private final DataSlot[] availability = {DataSlot.standalone(), DataSlot.standalone()};
    private final DataSlot resurrection = DataSlot.standalone();
    private ServerPlayer viewer;
    private final DataSlot binding = DataSlot.standalone();
    private final BlockPos pos;
    private final ContainerLevelAccess access;

    public EnhancedBeaconMenu(int containerId, BlockPos pos, ContainerLevelAccess access) {
        super(EnhancedBeaconsRegistries.ENHANCED_BEACON_MENU.get(), containerId);
        this.pos = pos;
        this.access = access;
        addDataSlot(binding);
        addDataSlot(resurrection);
        for (DataSlot slot : availability) addDataSlot(slot);
    }

    public boolean available(DomainAbility ability) {
        int i = ability.ordinal();
        return (availability[i / 16].get() & (1 << (i % 16))) != 0;
    }

    public static int buttonId(DomainAbility ability, int action) {
        return 1 + ability.ordinal() * 3 + action;
    }

    public int cooldownSeconds() {
        return resurrection.get();
    }

    @Override
    public void broadcastChanges() {
        if (viewer != null) {
            resurrection.set(StellarAbilities.cooldownSeconds(viewer));
        }
        super.broadcastChanges();
    }

    public int bindingState() {
        return binding.get();
    }

    public void updateBinding(ServerPlayer player, int tier) {
        for (DataSlot slot : availability) slot.set(0);
        for (DomainAbility ability : ABILITIES) {
            int i = ability.ordinal();
            DataSlot slot = availability[i / 16];
            if (ability.available(tier)) slot.set(slot.get() | (1 << (i % 16)));
        }
        if (tier < 4) return;
        viewer = player;
        GlobalPos home = StellarLinks.get(player.serverLevel()).binding(player);
        binding.set(home == null ? 0 : home.equals(GlobalPos.of(player.level().dimension(), pos)) ? 1 : 2);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id < 0 || id > ABILITIES.length * 3 || !(player instanceof ServerPlayer server) || !stillValid(player)
                || !(player.level().getBlockEntity(pos) instanceof EnhancedBeaconBlockEntity beacon)) return false;
        if (id > 0) {
            DomainAbility ability = ABILITIES[(id - 1) / 3];
            int action = (id - 1) % 3;
            int before = ability.adjustable() ? beacon.strengthOf(ability.bonus) : 0;
            if (!beacon.changeAbility(ability, action)) return false;
            boolean disabled = action == 0 && !beacon.selected(ability);
            if (ability == DomainAbility.PET_HEALING && (disabled || beacon.strengthOf(ability.bonus) < before)) {
                EnhancedBeaconsAdvancements.award(server, EnhancedBeaconsAdvancements.HEARTLESS);
            }
            if (ability == DomainAbility.PROTECTION && disabled) {
                EnhancedBeaconsAdvancements.award(server, EnhancedBeaconsAdvancements.HEROBRINE);
            }
            return true;
        }
        if (beacon.getTier() != 4) return false;
        StellarLinks.get(server.serverLevel()).toggle(server, beacon);
        updateBinding(server, 4);
        return true;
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
