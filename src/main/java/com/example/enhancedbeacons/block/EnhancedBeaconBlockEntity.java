package com.example.enhancedbeacons.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.annotation.Nullable;

import com.example.enhancedbeacons.EnhancedBeaconsConfig;
import com.example.enhancedbeacons.EnhancedBeaconsRegistries;
import com.example.enhancedbeacons.bonus.BeaconBonuses;
import com.example.enhancedbeacons.bonus.TierBonus;
import com.example.enhancedbeacons.menu.EnhancedBeaconMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class EnhancedBeaconBlockEntity extends BlockEntity implements MenuProvider {
    public static final int FULL_LAYERS = 4;
    public static final int LEVEL_BUDGET = 4;
    private static final int CHECK_INTERVAL = 80;
    private static final int BASE_RANGE = FULL_LAYERS * 10 + 10;

    private int levels;
    @Nullable
    private Holder<MobEffect> primary;
    private int primaryLevel = 1;
    @Nullable
    private Holder<MobEffect> secondary;
    private int secondaryLevel = 1;

    public EnhancedBeaconBlockEntity(BlockPos pos, BlockState state) {
        super(EnhancedBeaconsRegistries.ENHANCED_BEACON_BLOCK_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, EnhancedBeaconBlockEntity beacon) {
        long gameTime = level.getGameTime();
        if (gameTime % CHECK_INTERVAL == 0L) {
            int layers = countLayers(level, pos, beacon.getBaseBlock());
            if (layers != beacon.levels) {
                beacon.levels = layers;
                beacon.syncToClient();
            }
            if (beacon.isActive()) {
                beacon.applyEffects(level, pos);
            }
        }
        if (beacon.isActive() && gameTime % 10L == 0L) {
            beacon.applyTierBonuses(level, pos);
        }
    }

    private static int countLayers(Level level, BlockPos pos, @Nullable Block base) {
        if (base == null) {
            return 0;
        }
        int layers = 0;
        for (int layer = 1; layer <= FULL_LAYERS; layer++) {
            int y = pos.getY() - layer;
            if (y < level.getMinBuildHeight()) {
                break;
            }
            for (int x = pos.getX() - layer; x <= pos.getX() + layer; x++) {
                for (int z = pos.getZ() - layer; z <= pos.getZ() + layer; z++) {
                    if (!level.getBlockState(new BlockPos(x, y, z)).is(base)) {
                        return layers;
                    }
                }
            }
            layers = layer;
        }
        return layers;
    }

    private void applyEffects(Level level, BlockPos pos) {
        int duration = (9 + FULL_LAYERS * 2) * 20;
        AABB area = new AABB(pos).inflate(getRange()).expandTowards(0.0D, level.getHeight(), 0.0D);
        List<Player> players = level.getEntitiesOfClass(Player.class, area);
        for (Player player : players) {
            if (primary != null) {
                player.addEffect(new MobEffectInstance(primary, duration, amplifier(primaryLevel), true, true));
            }
            if (secondary != null) {
                player.addEffect(new MobEffectInstance(secondary, duration, amplifier(secondaryLevel), true, true));
            }
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, duration, 0, true, false, false));
        }
    }

    private void applyTierBonuses(Level level, BlockPos pos) {
        long gameTime = level.getGameTime();
        int tier = getTier();
        int passiveAmplifier = Math.min(Math.max(0, tier - 1), maxAmplifier());
        double range = getRange();
        AABB area = new AABB(pos).inflate(range).expandTowards(0.0D, level.getHeight(), 0.0D);

        if (tier >= 1 && gameTime % 40L == 0L && level instanceof ServerLevel serverLevel) {
            BeaconBonuses.growCrops(serverLevel, pos, range, passiveAmplifier);
            BeaconBonuses.growSaplings(serverLevel, pos, range, passiveAmplifier);
        }

        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, area);
        boolean fortyTicks = gameTime % 40L == 0L;
        boolean twentyTicks = gameTime % 20L == 0L;
        for (LivingEntity entity : entities) {
            if (tier >= 2 && fortyTicks && entity instanceof Animal animal) {
                BeaconBonuses.fertilizeAnimal(animal, passiveAmplifier);
                BeaconBonuses.shortenBreedingCooldown(animal, passiveAmplifier);
            }
            if (tier >= 3 && fortyTicks && entity instanceof TamableAnimal pet) {
                BeaconBonuses.healPet(pet, passiveAmplifier);
            }
            if (tier >= 3 && twentyTicks) {
                BeaconBonuses.weakenMonster(entity, passiveAmplifier);
            }
            if (entity instanceof Player player) {
                applyPlayerBonuses(player, tier, passiveAmplifier, gameTime);
            }
        }
    }

    private static void applyPlayerBonuses(Player player, int tier, int passiveAmplifier, long gameTime) {
        if (gameTime % 20L == 0L) {
            if (player.fishing != null) {
                BeaconBonuses.markBoost(player, TierBonus.AQUACULTURE, passiveAmplifier, gameTime);
            }
            if (tier >= 3) {
                BeaconBonuses.markBoost(player, TierBonus.ORE_LUCK, passiveAmplifier, gameTime);
            }
            if (tier >= 2) {
                BeaconBonuses.markBoost(player, TierBonus.XP_BOOST, passiveAmplifier, gameTime);
            }
            if (tier >= 2) {
                BeaconBonuses.removeMiningFatigue(player);
            }
        }
        if (tier >= 2 && gameTime % Math.max(20, 80 >> passiveAmplifier) == 0L) {
            BeaconBonuses.repairHotbar(player);
        }
        if (tier >= 3 && gameTime % Math.max(20, 200 >> passiveAmplifier) == 0L) {
            BeaconBonuses.feed(player);
        }
    }

    private static int amplifier(int level) {
        return Math.max(0, level - 1);
    }

    public void updateSettings(@Nullable Holder<MobEffect> primary, int primaryLevel, @Nullable Holder<MobEffect> secondary, int secondaryLevel) {
        int cap = getMaxLevel();
        this.primary = primary;
        this.secondary = secondary != null && !secondary.equals(primary) ? secondary : null;
        this.primaryLevel = Mth.clamp(primaryLevel, 1, cap);
        this.secondaryLevel = Mth.clamp(secondaryLevel, 1, cap);
        fitBudget();
        syncToClient();
    }

    private void fitBudget() {
        while (totalLevels() > LEVEL_BUDGET) {
            if (secondary != null && secondaryLevel > 1) {
                secondaryLevel--;
            } else if (primary != null && primaryLevel > 1) {
                primaryLevel--;
            } else {
                break;
            }
        }
    }

    public int totalLevels() {
        return (primary != null ? primaryLevel : 0)
                + (secondary != null ? secondaryLevel : 0);
    }

    private void syncToClient() {
        setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public int getTier() {
        return getBlockState().getBlock() instanceof EnhancedBeaconBlock block ? block.getTier() : 1;
    }

    @Nullable
    public Block getBaseBlock() {
        String id = switch (getTier()) {
            case 2 -> EnhancedBeaconsConfig.TIER2_BASE.get();
            case 3 -> EnhancedBeaconsConfig.TIER3_BASE.get();
            default -> EnhancedBeaconsConfig.TIER1_BASE.get();
        };
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location == null ? null : BuiltInRegistries.BLOCK.getOptional(location).orElse(null);
    }

    public int getLevels() {
        return this.levels;
    }

    public boolean isActive() {
        return this.levels >= FULL_LAYERS;
    }

    public int getMaxLevel() {
        return maxAmplifier() + 1;
    }

    private int maxAmplifier() {
        return switch (getTier()) {
            case 2 -> EnhancedBeaconsConfig.TIER2_MAX_AMPLIFIER.get();
            case 3 -> EnhancedBeaconsConfig.TIER3_MAX_AMPLIFIER.get();
            default -> EnhancedBeaconsConfig.TIER1_MAX_AMPLIFIER.get();
        };
    }

    public double getRange() {
        double multiplier = switch (getTier()) {
            case 2 -> EnhancedBeaconsConfig.TIER2_RANGE.get();
            case 3 -> EnhancedBeaconsConfig.TIER3_RANGE.get();
            default -> EnhancedBeaconsConfig.TIER1_RANGE.get();
        };
        return BASE_RANGE * multiplier;
    }

    @Nullable
    public Holder<MobEffect> getPrimary() {
        return this.primary;
    }

    public int getPrimaryLevel() {
        return this.primaryLevel;
    }

    @Nullable
    public Holder<MobEffect> getSecondary() {
        return this.secondary;
    }

    public int getSecondaryLevel() {
        return this.secondaryLevel;
    }

    public static Set<Holder<MobEffect>> allowedEffects() {
        Set<Holder<MobEffect>> allowed = new java.util.HashSet<>();
        BeaconBlockEntity.BEACON_EFFECTS.forEach(allowed::addAll);
        return allowed;
    }

    public List<TierBonus> getBonuses() {
        return TierBonus.forTier(getTier());
    }

    private static void storeEffect(CompoundTag tag, String key, @Nullable Holder<MobEffect> effect) {
        if (effect != null) {
            effect.unwrapKey().ifPresent(resourceKey -> tag.putString(key, resourceKey.location().toString()));
        }
    }

    @Nullable
    private static Holder<MobEffect> loadEffect(CompoundTag tag, String key) {
        if (!tag.contains(key, 8)) {
            return null;
        }
        ResourceLocation location = ResourceLocation.tryParse(tag.getString(key));
        return location == null ? null : BuiltInRegistries.MOB_EFFECT.getHolder(location).orElse(null);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.levels = tag.getInt("Levels");
        this.primary = loadEffect(tag, "primary_effect");
        this.primaryLevel = Math.max(1, tag.getInt("primary_level"));
        this.secondary = loadEffect(tag, "secondary_effect");
        this.secondaryLevel = Math.max(1, tag.getInt("secondary_level"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Levels", this.levels);
        storeEffect(tag, "primary_effect", this.primary);
        tag.putInt("primary_level", this.primaryLevel);
        storeEffect(tag, "secondary_effect", this.secondary);
        tag.putInt("secondary_level", this.secondaryLevel);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new EnhancedBeaconMenu(containerId, this.worldPosition, ContainerLevelAccess.create(this.level, this.worldPosition));
    }
}
