package com.example.enhancedbeacons.block;

import com.example.enhancedbeacons.bonus.DomainAbility;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import com.example.enhancedbeacons.EnhancedBeaconsAdvancements;
import com.example.enhancedbeacons.EnhancedBeaconsConfig;
import com.example.enhancedbeacons.EnhancedBeaconsRegistries;
import com.example.enhancedbeacons.bonus.BeaconBonuses;
import com.example.enhancedbeacons.bonus.MekanismBonuses;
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
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class EnhancedBeaconBlockEntity extends BlockEntity implements MenuProvider {
    public static final int FULL_LAYERS = 4;
    public static final int LEVEL_BUDGET = 4;
    private static final int CHECK_INTERVAL = 80;
    private static final int FAST_TICK_SCAN_INTERVAL = 20;
    private static final int BASE_RANGE = FULL_LAYERS * 10 + 10;
    public static final int GUI_EFFECT_LIMIT = 6;
    public static final int MIN_STRENGTH = 1;
    public static final int MAX_STRENGTH = 8;
    private static final int DEFAULT_STRENGTH = 4;

    private final Set<String> disabled = new HashSet<>();
    private int levels;
    @Nullable
    private List<BlockEntity> fastTickTargets;
    @Nullable
    private Holder<MobEffect> primary;
    private int primaryLevel = 1;
    @Nullable
    private Holder<MobEffect> secondary;
    private int secondaryLevel = 1;
    private final Map<TierBonus, Integer> strengths = new EnumMap<>(TierBonus.class);
    public static final int CHOSEN_SLOTS = 5;
    public static final int CHOSEN_MAX_LEVEL = 8;
    private final Holder<MobEffect>[] chosenEffects = newChosenArray();
    private final int[] chosenLevels = new int[CHOSEN_SLOTS];

    @SuppressWarnings("unchecked")
    private static Holder<MobEffect>[] newChosenArray() {
        return (Holder<MobEffect>[]) new Holder[CHOSEN_SLOTS];
    }

    public EnhancedBeaconBlockEntity(BlockPos pos, BlockState state) {
        super(EnhancedBeaconsRegistries.ENHANCED_BEACON_BLOCK_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, EnhancedBeaconBlockEntity beacon) {
        long gameTime = level.getGameTime();
        if (beacon.getTier() == 4) {
            beacon.updateStarBase();
        }
        if (gameTime % CHECK_INTERVAL == 0L) {
            int layers = countLayers(level, pos, beacon.getBaseBlock(), beacon.getTier());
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
        if (beacon.getTier() >= 4 && level instanceof ServerLevel && gameTime % CHECK_INTERVAL == 0L) {
            BeaconBonuses.trackTierFour(level, pos, beacon.isActive());
        }
        if (beacon.isActive() && beacon.getTier() >= 4 && level instanceof ServerLevel) {
            if (beacon.enabled(DomainAbility.CHARGING)) beacon.chargeInventories(level, pos);
            beacon.repairInventories(level, pos);
        }
        boolean fastTick = beacon.enabled(DomainAbility.ACCELERATION);
        boolean machineEnergy = beacon.enabled(DomainAbility.MACHINE_POWER);
        if (beacon.isActive() && beacon.getTier() >= 4 && level instanceof ServerLevel serverLevel && (fastTick || machineEnergy)) {
            if (gameTime % FAST_TICK_SCAN_INTERVAL == 0L || beacon.fastTickTargets == null) {
                beacon.fastTickTargets = BeaconBonuses.findFastTickTargets(serverLevel, pos, beacon.getRange());
            }
            if (fastTick) {
                BeaconBonuses.fastTick(serverLevel, beacon.fastTickTargets);
            }
            if (machineEnergy) {
                BeaconBonuses.chargeMachines(serverLevel, beacon.fastTickTargets, EnhancedBeaconsConfig.TIER4_ENERGY_PER_TICK.get());
            }
        }
        if (beacon.isActive() && beacon.getTier() >= 4 && level instanceof ServerLevel serverLevel && gameTime % 5L == 0L && beacon.enabled(DomainAbility.DECONTAMINATION)) {
            MekanismBonuses.clearRadiation(serverLevel, pos, beacon.getRange());
        }
        if (beacon.isActive() && level instanceof ServerLevel serverLevel) {
            boolean growth = beacon.isBonusEnabled(TierBonus.GROWTH);
            boolean saplings = beacon.isBonusEnabled(TierBonus.SAPLING_GROWTH);
            if (growth || saplings) {
                BeaconBonuses.growPlants(serverLevel, pos, beacon.getRange(), beacon.amplifierFor(TierBonus.GROWTH), beacon.amplifierFor(TierBonus.SAPLING_GROWTH), growth, saplings);
            }
        }
    }

    private static int countLayers(Level level, BlockPos pos, @Nullable Block base, int tier) {
        if (base == null) {
            return 0;
        }
        if (tier == 4) {
            return level.getBlockState(pos.below()).is(base) ? FULL_LAYERS : 0;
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
            applyPersonalEffects(player, duration);
            if (player instanceof ServerPlayer serverPlayer) {
                grantAchievements(serverPlayer);
            }
        }
    }

    private void applyPersonalEffects(Player player, int duration) {
        if (primary != null) {
            player.addEffect(new MobEffectInstance(primary, duration, amplifier(primaryLevel), true, true));
        }
        if (secondary != null) {
            player.addEffect(new MobEffectInstance(secondary, duration, amplifier(secondaryLevel), true, true));
        }
        if (getTier() >= 4) {
            for (int slot = 0; slot < CHOSEN_SLOTS; slot++) {
                if (chosenEffects[slot] != null) {
                    player.addEffect(new MobEffectInstance(chosenEffects[slot], duration, amplifier(chosenLevels[slot]), true, true));
                }
            }
        }
        if (isBonusEnabled(TierBonus.NIGHT_VISION)) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, duration, 0, true, false, false));
        }
    }

    public void applyRemoteBonuses(ServerPlayer player, long time) {
        if (time % CHECK_INTERVAL == 0) {
            applyPersonalEffects(player, (9 + FULL_LAYERS * 2) * 20);
        }
        if (time % 10 == 0) {
            applyPlayerBonuses(player, 4, time);
        }
        if (enabled(DomainAbility.CHARGING)) chargeInventory(player, EnhancedBeaconsConfig.TIER4_ENERGY_PER_TICK.get());
        if (isBonusEnabled(TierBonus.REPAIR_AURA)) {
            BeaconBonuses.repairInventory(player, EnhancedBeaconsConfig.TIER4_REPAIR_PER_TICK.get());
        }
    }

    private void grantAchievements(ServerPlayer player) {
        int tier = getTier();
        EnhancedBeaconsAdvancements.award(player, EnhancedBeaconsAdvancements.ROOT);
        for (int unlocked = 1; unlocked <= tier; unlocked++) {
            EnhancedBeaconsAdvancements.award(player, EnhancedBeaconsAdvancements.activation(unlocked));
        }
    }

    private void applyTierBonuses(Level level, BlockPos pos) {
        long gameTime = level.getGameTime();
        int tier = getTier();
        double range = getRange();
        AABB area = new AABB(pos).inflate(range).expandTowards(0.0D, level.getHeight(), 0.0D);

        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, area);
        boolean fortyTicks = gameTime % 40L == 0L;
        boolean twentyTicks = gameTime % 20L == 0L;
        for (LivingEntity entity : entities) {
            if (tier >= 2 && fortyTicks && entity instanceof Animal animal) {
                if (isBonusEnabled(TierBonus.FERTILITY)) {
                    BeaconBonuses.fertilizeAnimal(animal, amplifierFor(TierBonus.FERTILITY));
                }
                if (isBonusEnabled(TierBonus.BREEDING)) {
                    BeaconBonuses.shortenBreedingCooldown(animal, amplifierFor(TierBonus.BREEDING));
                }
            }
            if (tier >= 3 && fortyTicks && entity instanceof TamableAnimal pet && isBonusEnabled(TierBonus.PET_HEALING)) {
                BeaconBonuses.healPet(pet, amplifierFor(TierBonus.PET_HEALING));
            }
            if (tier >= 3 && twentyTicks && isBonusEnabled(TierBonus.HOSTILE_WEAKENING)) {
                BeaconBonuses.weakenMonster(entity, amplifierFor(TierBonus.HOSTILE_WEAKENING));
            }
            if (entity instanceof Player player) {
                applyPlayerBonuses(player, tier, gameTime);
            }
        }
    }

    private void chargeInventories(Level level, BlockPos pos) {
        AABB area = new AABB(pos).inflate(getRange()).expandTowards(0.0D, level.getHeight(), 0.0D);
        int budget = EnhancedBeaconsConfig.TIER4_ENERGY_PER_TICK.get();
        for (Player player : level.getEntitiesOfClass(Player.class, area)) {
            chargeInventory(player, budget);
        }
    }

    private static void chargeInventory(Player player, int budget) {
        int remaining = budget;
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize() && remaining > 0; slot++) {
            ItemStack stack = inventory.getItem(slot);
            IEnergyStorage storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
            if (storage != null) {
                remaining -= storage.receiveEnergy(remaining, false);
            }
        }
    }

    private void repairInventories(Level level, BlockPos pos) {
        int budget = EnhancedBeaconsConfig.TIER4_REPAIR_PER_TICK.get();
        if (budget <= 0 || !isBonusEnabled(TierBonus.REPAIR_AURA)) {
            return;
        }
        AABB area = new AABB(pos).inflate(getRange()).expandTowards(0.0D, level.getHeight(), 0.0D);
        for (Player player : level.getEntitiesOfClass(Player.class, area)) {
            BeaconBonuses.repairInventory(player, budget);
        }
    }

    public boolean selected(DomainAbility ability) {
        return !disabled.contains(ability.id);
    }

    public boolean enabled(DomainAbility ability) {
        return selected(ability) && ability.available();
    }

    public boolean changeAbility(DomainAbility ability, int action) {
        if (!ability.available(getTier()) || (action != 0 && getTier() != 4)) return false;
        if (action == 0) {
            if (!disabled.remove(ability.id)) disabled.add(ability.id);
        } else if (ability.adjustable() && selected(ability)) {
            int value = strengthOf(ability.bonus) + (action == 1 ? -1 : 1);
            strengths.put(ability.bonus, Mth.clamp(value, MIN_STRENGTH, MAX_STRENGTH));
        } else {
            return false;
        }
        syncToClient();
        return true;
    }

    private boolean isBonusEnabled(TierBonus bonus) {
        return !disabled.contains(bonus.id()) && EnhancedBeaconsConfig.isBonusEnabled(bonus);
    }

    private void applyPlayerBonuses(Player player, int tier, long gameTime) {
        if (gameTime % 20L == 0L) {
            if (player.fishing != null && isBonusEnabled(TierBonus.AQUACULTURE)) {
                BeaconBonuses.markBoost(player, TierBonus.AQUACULTURE, amplifierFor(TierBonus.AQUACULTURE), gameTime);
            }
            if (tier >= 3 && isBonusEnabled(TierBonus.ORE_LUCK)) {
                BeaconBonuses.markBoost(player, TierBonus.ORE_LUCK, amplifierFor(TierBonus.ORE_LUCK), gameTime);
            }
            if (tier >= 2 && isBonusEnabled(TierBonus.XP_BOOST)) {
                BeaconBonuses.markBoost(player, TierBonus.XP_BOOST, amplifierFor(TierBonus.XP_BOOST), gameTime);
            }
            if (tier >= 2 && isBonusEnabled(TierBonus.MINING_FATIGUE_RELIEF)) {
                BeaconBonuses.removeMiningFatigue(player);
            }
        }
        if (tier >= 2 && tier < 4 && isBonusEnabled(TierBonus.REPAIR_AURA)) {
            int repairAmplifier = amplifierFor(TierBonus.REPAIR_AURA);
            if (gameTime % Math.max(20, 80 >> repairAmplifier) == 0L) {
                BeaconBonuses.repairHotbar(player);
            }
        }
        if (tier >= 3 && isBonusEnabled(TierBonus.FEEDING)) {
            int feedAmplifier = amplifierFor(TierBonus.FEEDING);
            if (gameTime % Math.max(20, 200 >> feedAmplifier) == 0L) {
                BeaconBonuses.feed(player);
            }
        }
        if (tier >= 4 && enabled(DomainAbility.SUSTENANCE)) {
            BeaconBonuses.lockHunger(player);
        }
    }

    private int passiveAmplifier() {
        return Math.min(Math.max(0, getTier() - 1), maxAmplifier());
    }

    public int amplifierFor(TierBonus bonus) {
        if (getTier() >= 4 && bonus.hasStrength()) {
            return strengthOf(bonus) - 1;
        }
        return passiveAmplifier();
    }

    public int strengthOf(TierBonus bonus) {
        return Mth.clamp(this.strengths.getOrDefault(bonus, DEFAULT_STRENGTH), MIN_STRENGTH, MAX_STRENGTH);
    }

    private static int amplifier(int level) {
        return Math.max(0, level - 1);
    }

    public void updateSettings(@Nullable Holder<MobEffect> primary, int primaryLevel, @Nullable Holder<MobEffect> secondary, int secondaryLevel, Map<TierBonus, Integer> newStrengths) {
        int cap = getMaxLevel();
        this.primary = primary;
        this.secondary = secondary != null && !secondary.equals(primary) ? secondary : null;
        this.primaryLevel = Mth.clamp(primaryLevel, 1, cap);
        this.secondaryLevel = Mth.clamp(secondaryLevel, 1, cap);
        fitBudget();
        this.strengths.clear();
        for (TierBonus bonus : TierBonus.withStrength()) {
            this.strengths.put(bonus, Mth.clamp(newStrengths.getOrDefault(bonus, DEFAULT_STRENGTH), MIN_STRENGTH, MAX_STRENGTH));
        }
        syncToClient();
    }

    public void updateChosenEffects(Holder<MobEffect>[] effects, int[] levels) {
        for (int slot = 0; slot < CHOSEN_SLOTS; slot++) {
            this.chosenEffects[slot] = effects[slot];
            this.chosenLevels[slot] = Mth.clamp(levels[slot], 1, CHOSEN_MAX_LEVEL);
        }
        syncToClient();
    }

    public Holder<MobEffect> getChosenEffect(int slot) {
        return this.chosenEffects[slot];
    }

    public int getChosenLevel(int slot) {
        return this.chosenLevels[slot];
    }

    public Map<TierBonus, Integer> getStrengths() {
        Map<TierBonus, Integer> copy = new EnumMap<>(TierBonus.class);
        for (TierBonus bonus : TierBonus.withStrength()) {
            copy.put(bonus, strengthOf(bonus));
        }
        return copy;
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

    void updateStarBase() {
        boolean active = hasStarBase();
        if (active != isActive()) {
            levels = active ? FULL_LAYERS : 0;
            if (level instanceof ServerLevel server) {
                BeaconBonuses.trackTierFour(server, worldPosition, active);
            }
            syncToClient();
        }
    }

    public boolean hasStarBase() {
        Block base = getBaseBlock();
        return level != null && getTier() == 4 && base != null && level.getBlockState(worldPosition.below()).is(base);
    }

    private void syncToClient() {
        if (getTier() == 4 && level instanceof ServerLevel server) {
            StellarLinks.get(server).refresh(server, this);
        }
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
            case 4 -> EnhancedBeaconsConfig.TIER4_BASE.get();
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
            case 4 -> EnhancedBeaconsConfig.TIER4_MAX_AMPLIFIER.get();
            default -> EnhancedBeaconsConfig.TIER1_MAX_AMPLIFIER.get();
        };
    }

    public double getRange() {
        double multiplier = switch (getTier()) {
            case 2 -> EnhancedBeaconsConfig.TIER2_RANGE.get();
            case 3 -> EnhancedBeaconsConfig.TIER3_RANGE.get();
            case 4 -> EnhancedBeaconsConfig.TIER4_RANGE.get();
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

    public static List<Holder<MobEffect>> guiEffects() {
        List<Holder<MobEffect>> effects = new ArrayList<>();
        for (String id : EnhancedBeaconsConfig.GUI_EFFECTS.get()) {
            if (effects.size() >= GUI_EFFECT_LIMIT) {
                break;
            }
            ResourceLocation location = ResourceLocation.tryParse(id);
            if (location == null) {
                continue;
            }
            BuiltInRegistries.MOB_EFFECT.getHolder(location).ifPresent(effect -> {
                if (!effects.contains(effect)) {
                    effects.add(effect);
                }
            });
        }
        return effects;
    }

    public static List<Holder<MobEffect>> chosenCandidates() {
        List<String> blacklist = new ArrayList<>(EnhancedBeaconsConfig.CHOSEN_BLACKLIST.get());
        boolean hideHarmful = EnhancedBeaconsConfig.HIDE_HARMFUL_EFFECTS.get();
        List<Holder<MobEffect>> effects = new ArrayList<>();
        for (Holder.Reference<MobEffect> holder : BuiltInRegistries.MOB_EFFECT.holders().toList()) {
            MobEffect effect = holder.value();
            if (effect.isInstantenous()) {
                continue;
            }
            if (hideHarmful && effect.getCategory() == MobEffectCategory.HARMFUL) {
                continue;
            }
            if (holder.unwrapKey().map(key -> blacklist.contains(key.location().toString())).orElse(false)) {
                continue;
            }
            effects.add(holder);
        }
        return effects;
    }

    public static Set<Holder<MobEffect>> allowedChosen() {
        return new HashSet<>(chosenCandidates());
    }

    public static Set<Holder<MobEffect>> allowedEffects() {
        return new HashSet<>(guiEffects());
    }

    public List<TierBonus> getBonuses() {
        return TierBonus.forTier(getTier()).stream().filter(EnhancedBeaconsConfig::isBonusEnabled).toList();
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
        disabled.clear();
        disabled.addAll(tag.getCompound("DisabledAbilities").getAllKeys());
        this.levels = tag.getInt("Levels");
        this.primary = loadEffect(tag, "primary_effect");
        this.primaryLevel = Math.max(1, tag.getInt("primary_level"));
        this.secondary = loadEffect(tag, "secondary_effect");
        this.secondaryLevel = Math.max(1, tag.getInt("secondary_level"));
        this.strengths.clear();
        for (TierBonus bonus : TierBonus.withStrength()) {
            if (tag.contains("strength_" + bonus.id())) {
                this.strengths.put(bonus, tag.getInt("strength_" + bonus.id()));
            }
        }
        for (int slot = 0; slot < CHOSEN_SLOTS; slot++) {
            this.chosenEffects[slot] = loadEffect(tag, "chosen_effect_" + slot);
            this.chosenLevels[slot] = Mth.clamp(tag.getInt("chosen_level_" + slot), 1, CHOSEN_MAX_LEVEL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!disabled.isEmpty()) {
            CompoundTag flags = new CompoundTag();
            disabled.forEach(id -> flags.putBoolean(id, true));
            tag.put("DisabledAbilities", flags);
        }
        tag.putInt("Levels", this.levels);
        storeEffect(tag, "primary_effect", this.primary);
        tag.putInt("primary_level", this.primaryLevel);
        storeEffect(tag, "secondary_effect", this.secondary);
        tag.putInt("secondary_level", this.secondaryLevel);
        for (TierBonus bonus : TierBonus.withStrength()) {
            tag.putInt("strength_" + bonus.id(), strengthOf(bonus));
        }
        for (int slot = 0; slot < CHOSEN_SLOTS; slot++) {
            storeEffect(tag, "chosen_effect_" + slot, this.chosenEffects[slot]);
            tag.putInt("chosen_level_" + slot, this.chosenLevels[slot]);
        }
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
        EnhancedBeaconMenu menu = new EnhancedBeaconMenu(containerId, this.worldPosition, ContainerLevelAccess.create(this.level, this.worldPosition));
        if (player instanceof ServerPlayer serverPlayer) {
            menu.updateBinding(serverPlayer, getTier());
        }
        return menu;
    }
}
