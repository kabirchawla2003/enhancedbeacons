package com.example.enhancedbeacons.block;

import com.example.enhancedbeacons.bonus.DomainAbility;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.annotation.Nullable;

import com.example.enhancedbeacons.EnhancedBeaconsRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;

// One overworld index for all dimensions. Only linked beacons need a snapshot.
// Snapshots have no level, never tick, and only supply personal effect settings.
public final class StellarLinks extends SavedData {
    private static final Factory<StellarLinks> FACTORY = new Factory<>(StellarLinks::new, StellarLinks::load);
    private final Map<UUID, GlobalPos> links = new HashMap<>();
    private final Map<GlobalPos, EnhancedBeaconBlockEntity> snapshots = new HashMap<>();

    public static StellarLinks get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "enhancedbeacons_links");
    }

    public GlobalPos binding(ServerPlayer player) {
        return links.get(player.getUUID());
    }

    public void toggle(ServerPlayer player, EnhancedBeaconBlockEntity beacon) {
        ServerLevel level = player.serverLevel();
        GlobalPos target = GlobalPos.of(level.dimension(), beacon.getBlockPos());
        GlobalPos previous = binding(player);
        if (target.equals(previous)) {
            links.remove(player.getUUID());
        } else if (beacon.hasStarBase() && beacon.isActive()) {
            links.put(player.getUUID(), target);
            refresh(level, beacon);
        } else {
            return;
        }
        if (previous != null && !links.containsValue(previous)) snapshots.remove(previous);
        setDirty();
    }

    public void remove(ServerLevel level, BlockPos pos) {
        GlobalPos target = GlobalPos.of(level.dimension(), pos);
        if (links.values().removeIf(target::equals)) {
            snapshots.remove(target);
            setDirty();
        }
    }

    public void refresh(ServerLevel level, EnhancedBeaconBlockEntity beacon) {
        GlobalPos target = GlobalPos.of(level.dimension(), beacon.getBlockPos());
        if (!links.containsValue(target)) return;
        if (!beacon.hasStarBase()) {
            snapshots.remove(target);
        } else {
            snapshot(target, beacon.saveCustomOnly(level.registryAccess()), level.registryAccess());
        }
        setDirty();
    }

    private void snapshot(GlobalPos target, CompoundTag tag, HolderLookup.Provider provider) {
        EnhancedBeaconBlockEntity copy = new EnhancedBeaconBlockEntity(target.pos(),
                EnhancedBeaconsRegistries.ATM_STAR_ENHANCED_BEACON.get().defaultBlockState());
        copy.loadAdditional(tag, provider);
        snapshots.put(target, copy);
    }

    @Nullable
    private EnhancedBeaconBlockEntity resolve(ServerPlayer player) {
        GlobalPos target = binding(player);
        if (target == null) return null;
        ServerLevel level = player.getServer().getLevel(target.dimension());
        if (level == null) return null;
        if (!level.hasChunkAt(target.pos())) return snapshots.get(target);
        if (level.getBlockEntity(target.pos()) instanceof EnhancedBeaconBlockEntity beacon
                && beacon.getTier() == 4 && beacon.isActive() && beacon.hasStarBase()) {
            return beacon;
        }
        return null;
    }

    public static boolean grants(ServerPlayer player, DomainAbility ability) {
        EnhancedBeaconBlockEntity beacon = get(player.serverLevel()).resolve(player);
        return beacon != null && beacon.enabled(ability);
    }

    public void apply(ServerPlayer player) {
        EnhancedBeaconBlockEntity beacon = resolve(player);
        if (beacon == null) return;
        // The ordinary local beacon tick handles players inside its aura.
        if (beacon.getLevel() == player.level() && player.serverLevel().isPositionEntityTicking(beacon.getBlockPos())
                && new AABB(beacon.getBlockPos()).inflate(beacon.getRange()).expandTowards(0, player.level().getHeight(), 0)
                        .intersects(player.getBoundingBox())) return;
        beacon.applyRemoteBonuses(player, player.level().getGameTime());
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag entries = new ListTag();
        links.forEach((id, target) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Player", id);
            entry.putString("Dimension", target.dimension().location().toString());
            entry.putLong("Pos", target.pos().asLong());
            EnhancedBeaconBlockEntity beacon = snapshots.get(target);
            if (beacon != null) entry.put("Settings", beacon.saveCustomOnly(provider));
            entries.add(entry);
        });
        tag.put("Links", entries);
        return tag;
    }

    private static StellarLinks load(CompoundTag tag, HolderLookup.Provider provider) {
        StellarLinks data = new StellarLinks();
        for (Tag value : tag.getList("Links", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) value;
            ResourceLocation dimension = ResourceLocation.tryParse(entry.getString("Dimension"));
            if (dimension == null || !entry.hasUUID("Player")) continue;
            GlobalPos target = GlobalPos.of(ResourceKey.create(Registries.DIMENSION, dimension), BlockPos.of(entry.getLong("Pos")));
            data.links.put(entry.getUUID("Player"), target);
            if (entry.contains("Settings", Tag.TAG_COMPOUND)) data.snapshot(target, entry.getCompound("Settings"), provider);
        }
        return data;
    }
}
