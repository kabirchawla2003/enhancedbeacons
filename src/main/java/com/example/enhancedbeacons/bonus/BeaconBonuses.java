package com.example.enhancedbeacons.bonus;

import net.minecraft.server.level.ServerPlayer;
import com.example.enhancedbeacons.block.StellarLinks;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

import com.example.enhancedbeacons.EnhancedBeaconsConfig;
import com.example.enhancedbeacons.block.EnhancedBeaconBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

public final class BeaconBonuses {
    private static final int PLANT_VERTICAL = 10;
    private static final int PLANT_CYCLE = 80;
    private static final int CROP_SAMPLES_PER_CHUNK = 1075;
    private static final int SAPLING_SAMPLES_PER_CHUNK = 538;
    private static final Predicate<BlockState> CROP_TARGET = state -> state.getBlock() instanceof CropBlock || state.getBlock() instanceof StemBlock;
    private static final Predicate<BlockState> SAPLING_TARGET = state -> state.getBlock() instanceof SaplingBlock;
    private static final float XP_BOOST_PER_LEVEL = 0.3F;
    private static final int BOOST_WINDOW = 40;
    private static final int BREEDING_COOLDOWN_CUT = 100;
    private static final int HUNGER_CAP = 18;
    private static final int FAST_TICK_EXTRA_TICKS = 2;
    private static final float MAX_SATURATION = 20.0F;
    private static final TagKey<Block> ORES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores"));
    private static final Map<UUID, Map<TierBonus, Boost>> BOOSTS = new HashMap<>();
    private static final Map<ResourceKey<Level>, Set<BlockPos>> TIER_FOUR_BEACONS = new HashMap<>();

    private record Boost(int amplifier, long expiresAt, ResourceKey<Level> dimension) {
    }

    private BeaconBonuses() {
    }

    public static void growPlants(ServerLevel level, BlockPos center, double range, int cropAmplifier, int saplingAmplifier, boolean crops, boolean saplings) {
        int minY = Math.max(level.getMinBuildHeight(), center.getY() - PLANT_VERTICAL);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, center.getY() + PLANT_VERTICAL);
        if (minY > maxY) {
            return;
        }
        int offset = Math.floorMod(center.asLong(), PLANT_CYCLE);
        int phase = Math.floorMod(level.getGameTime() + offset, PLANT_CYCLE);
        double rangeSq = range * range;
        int chunkRadius = Mth.ceil(range / 16.0D);
        int centerChunkX = center.getX() >> 4;
        int centerChunkZ = center.getZ() >> 4;
        int index = 0;
        for (int cx = centerChunkX - chunkRadius; cx <= centerChunkX + chunkRadius; cx++) {
            for (int cz = centerChunkZ - chunkRadius; cz <= centerChunkZ + chunkRadius; cz++) {
                if (index++ % PLANT_CYCLE != phase) {
                    continue;
                }
                if (!level.getChunkSource().hasChunk(cx, cz) || !chunkInRange(cx, cz, center, rangeSq)) {
                    continue;
                }
                if (crops) {
                    sampleChunk(level, cx, cz, center, rangeSq, minY, maxY, CROP_SAMPLES_PER_CHUNK, 2 * (cropAmplifier + 1), CROP_TARGET);
                }
                if (saplings) {
                    sampleChunk(level, cx, cz, center, rangeSq, minY, maxY, SAPLING_SAMPLES_PER_CHUNK, 2 * (saplingAmplifier + 1), SAPLING_TARGET);
                }
            }
        }
    }

    private static boolean chunkInRange(int cx, int cz, BlockPos center, double rangeSq) {
        double nearestX = Mth.clamp(center.getX(), cx << 4, (cx << 4) + 15);
        double nearestZ = Mth.clamp(center.getZ(), cz << 4, (cz << 4) + 15);
        double dx = nearestX - center.getX();
        double dz = nearestZ - center.getZ();
        return dx * dx + dz * dz <= rangeSq;
    }

    private static void sampleChunk(ServerLevel level, int cx, int cz, BlockPos center, double rangeSq, int minY, int maxY,
            int samples, int ticksPerHit, Predicate<BlockState> target) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < samples; i++) {
            int x = (cx << 4) + random.nextInt(16);
            int z = (cz << 4) + random.nextInt(16);
            double dx = x - center.getX();
            double dz = z - center.getZ();
            if (dx * dx + dz * dz > rangeSq) {
                continue;
            }
            BlockPos pos = new BlockPos(x, minY + random.nextInt(maxY - minY + 1), z);
            BlockState state = level.getBlockState(pos);
            if (state.isRandomlyTicking() && target.test(state)) {
                for (int tick = 0; tick < ticksPerHit; tick++) {
                    state.randomTick(level, pos, random);
                }
            }
        }
    }

    public static void fertilizeAnimal(Animal animal, int amplifier) {
        if (animal.isBaby()) {
            animal.ageUp(amplifier + 1, true);
        }
    }

    public static void shortenBreedingCooldown(Animal animal, int amplifier) {
        if (animal.getAge() > 0) {
            animal.setAge(Math.max(0, animal.getAge() - BREEDING_COOLDOWN_CUT * (amplifier + 1)));
        }
    }

    public static void healPet(TamableAnimal pet, int amplifier) {
        if (pet.isTame() && pet.getHealth() < pet.getMaxHealth()) {
            pet.heal(0.5F * (amplifier + 1));
        }
    }

    public static void weakenMonster(LivingEntity entity, int amplifier) {
        if (entity.getType().getCategory() != MobCategory.MONSTER) {
            return;
        }
        entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, amplifier, false, true));
        entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, amplifier, false, true));
        float room = entity.getHealth() - 1.0F;
        if (room > 0.0F) {
            entity.hurt(entity.damageSources().magic(), Math.min(0.5F * (amplifier + 1), room));
        }
    }

    public static void removeMiningFatigue(Player player) {
        if (player.hasEffect(MobEffects.DIG_SLOWDOWN)) {
            player.removeEffect(MobEffects.DIG_SLOWDOWN);
        }
    }

    public static void repairHotbar(Player player) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isDamageableItem() && stack.getDamageValue() > 0) {
                stack.setDamageValue(stack.getDamageValue() - 1);
                player.getInventory().setChanged();
                break;
            }
        }
    }

    public static void repairInventory(Player player, int budget) {
        Inventory inventory = player.getInventory();
        int remaining = budget;
        for (int slot = 0; slot < inventory.getContainerSize() && remaining > 0; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isDamageableItem() && stack.getDamageValue() > 0) {
                int repair = Math.min(remaining, stack.getDamageValue());
                stack.setDamageValue(stack.getDamageValue() - repair);
                remaining -= repair;
            }
        }
        if (remaining < budget) {
            inventory.setChanged();
        }
    }

    public static void feed(Player player) {
        if (player.getFoodData().getFoodLevel() < 20) {
            player.getFoodData().eat(1, 0.2F);
        }
    }

    public static void lockHunger(Player player) {
        FoodData food = player.getFoodData();
        food.setExhaustion(0.0F);
        food.setSaturation(MAX_SATURATION);
        if (food.getFoodLevel() > HUNGER_CAP) {
            food.setFoodLevel(HUNGER_CAP);
        }
    }

    public static void markBoost(Player player, TierBonus bonus, int amplifier, long gameTime) {
        BOOSTS.computeIfAbsent(player.getUUID(), id -> new HashMap<>())
                .put(bonus, new Boost(amplifier, gameTime + BOOST_WINDOW, player.level().dimension()));
    }

    private static int boostAmplifier(Player player, TierBonus bonus, long gameTime) {
        Map<TierBonus, Boost> boosts = BOOSTS.get(player.getUUID());
        Boost boost = boosts == null ? null : boosts.get(bonus);
        if (boost == null) {
            return -1;
        }
        if (boost.expiresAt() < gameTime) {
            boosts.remove(bonus);
            return -1;
        }
        if (!boost.dimension().equals(player.level().dimension())) {
            return -1;
        }
        return boost.amplifier();
    }

    public static void onPetDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof TamableAnimal pet) || pet.level().isClientSide()) {
            return;
        }
        if (!EnhancedBeaconsConfig.PET_IMMORTALITY.get() || !(pet.getOwner() instanceof Player owner)) {
            return;
        }
        if (!isWithinActiveTierFour(owner, DomainAbility.PROTECTION)) {
            return;
        }
        DamageSource source = event.getSource();
        if (source.is(DamageTypes.FELL_OUT_OF_WORLD) && !EnhancedBeaconsConfig.PET_VOID_DAMAGE_IGNORED.get()) {
            return;
        }
        event.setCanceled(true);
    }

    public static void trackTierFour(Level level, BlockPos pos, boolean active) {
        Set<BlockPos> positions = TIER_FOUR_BEACONS.computeIfAbsent(level.dimension(), key -> new HashSet<>());
        if (active) {
            positions.add(pos.immutable());
        } else {
            positions.remove(pos);
        }
    }

    public static boolean isWithinActiveTierFour(Player owner, DomainAbility ability) {
        if (owner instanceof ServerPlayer player && StellarLinks.grants(player, ability)) {
            return true;
        }
        Set<BlockPos> positions = TIER_FOUR_BEACONS.get(owner.level().dimension());
        if (positions == null) {
            return false;
        }
        Iterator<BlockPos> iterator = positions.iterator();
        while (iterator.hasNext()) {
            BlockPos pos = iterator.next();
            if (!owner.level().hasChunkAt(pos)) continue;
            if (!(owner.level().getBlockEntity(pos) instanceof EnhancedBeaconBlockEntity beacon) || !beacon.isActive() || beacon.getTier() < 4) {
                iterator.remove();
                continue;
            }
            if (beacon.enabled(ability) && owner.distanceToSqr(Vec3.atCenterOf(pos)) <= beacon.getRange() * beacon.getRange()) {
                return true;
            }
        }
        return false;
    }

    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        BOOSTS.remove(event.getEntity().getUUID());
    }

    public static void onItemFished(ItemFishedEvent event) {
        if (!(event.getHookEntity().getPlayerOwner() instanceof Player fisher) || fisher.level().isClientSide()) {
            return;
        }
        int amplifier = boostAmplifier(fisher, TierBonus.AQUACULTURE, fisher.level().getGameTime());
        List<ItemStack> drops = event.getDrops();
        if (amplifier >= 0 && !drops.isEmpty() && fisher.getRandom().nextFloat() < 0.1F * (amplifier + 1)) {
            drops.add(drops.get(0).copy());
        }
    }

    public static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof Player breaker) || breaker.level().isClientSide()) {
            return;
        }
        if (!event.getState().is(ORES)) {
            return;
        }
        if (isWithinActiveTierFour(breaker, DomainAbility.DROPS)) {
            addExtraDrops(event.getDrops(), breaker);
        }
        int amplifier = boostAmplifier(breaker, TierBonus.ORE_LUCK, breaker.level().getGameTime());
        List<ItemEntity> drops = event.getDrops();
        if (amplifier < 0 || drops.isEmpty() || breaker.getRandom().nextFloat() >= 0.1F * (amplifier + 1)) {
            return;
        }
        ItemEntity first = drops.get(0);
        drops.add(new ItemEntity(breaker.level(), first.getX(), first.getY(), first.getZ(), first.getItem().copy()));
    }

    public static void onMobDrops(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof Player killer) || killer.level().isClientSide()) {
            return;
        }
        if (event.getEntity() instanceof Player || !isWithinActiveTierFour(killer, DomainAbility.DROPS)) {
            return;
        }
        addExtraDrops(event.getDrops(), killer);
    }

    private static void addExtraDrops(Collection<ItemEntity> drops, Player player) {
        float multiplier = (float) EnhancedBeaconsConfig.TIER4_DROP_MULTIPLIER.get().doubleValue();
        if (multiplier <= 1.0F || drops.isEmpty()) {
            return;
        }
        int whole = (int) multiplier - 1;
        float fraction = multiplier - 1 - whole;
        List<ItemEntity> extras = new ArrayList<>();
        for (ItemEntity drop : drops) {
            int copies = whole + (player.getRandom().nextFloat() < fraction ? 1 : 0);
            for (int i = 0; i < copies; i++) {
                extras.add(new ItemEntity(drop.level(), drop.getX(), drop.getY(), drop.getZ(), drop.getItem().copy()));
            }
        }
        drops.addAll(extras);
    }

    public static List<BlockEntity> findFastTickTargets(ServerLevel level, BlockPos center, double range) {
        List<BlockEntity> targets = new ArrayList<>();
        double rangeSq = range * range;
        int chunkRadius = Mth.ceil(range / 16.0D);
        int centerChunkX = center.getX() >> 4;
        int centerChunkZ = center.getZ() >> 4;
        for (int cx = centerChunkX - chunkRadius; cx <= centerChunkX + chunkRadius; cx++) {
            for (int cz = centerChunkZ - chunkRadius; cz <= centerChunkZ + chunkRadius; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null || !chunkInRange(cx, cz, center, rangeSq)) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (blockEntity.isRemoved() || blockEntity instanceof EnhancedBeaconBlockEntity || center.distSqr(blockEntity.getBlockPos()) > rangeSq) {
                        continue;
                    }
                    if (isFastTickWhitelisted(blockEntity)) {
                        targets.add(blockEntity);
                    }
                }
            }
        }
        return targets;
    }

    private static boolean isFastTickWhitelisted(BlockEntity blockEntity) {
        ResourceLocation id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType());
        if (id == null) {
            return false;
        }
        for (String entry : EnhancedBeaconsConfig.FAST_TICK_WHITELIST.get()) {
            if (entry.equals(id.toString()) || entry.equals(id.getNamespace())) {
                return true;
            }
        }
        return false;
    }

    public static void chargeMachines(ServerLevel level, List<BlockEntity> targets, int budget) {
        if (budget <= 0) {
            return;
        }
        for (BlockEntity blockEntity : targets) {
            if (blockEntity.isRemoved()) {
                continue;
            }
            BlockPos pos = blockEntity.getBlockPos();
            int remaining = budget - receiveEnergy(level, pos, null, budget);
            for (Direction direction : Direction.values()) {
                if (remaining <= 0) {
                    break;
                }
                remaining -= receiveEnergy(level, pos, direction, remaining);
            }
        }
    }

    private static int receiveEnergy(ServerLevel level, BlockPos pos, Direction direction, int amount) {
        IEnergyStorage storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, direction);
        return storage == null ? 0 : storage.receiveEnergy(amount, false);
    }

    public static void fastTick(ServerLevel level, List<BlockEntity> targets) {
        for (BlockEntity blockEntity : targets) {
            if (blockEntity.isRemoved()) {
                continue;
            }
            for (int extra = 0; extra < FAST_TICK_EXTRA_TICKS; extra++) {
                tickExtra(level, blockEntity);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> void tickExtra(ServerLevel level, T blockEntity) {
        BlockState state = blockEntity.getBlockState();
        BlockEntityTicker<T> ticker = state.getTicker(level, (BlockEntityType<T>) blockEntity.getType());
        if (ticker != null) {
            ticker.tick(level, blockEntity.getBlockPos(), state, blockEntity);
        }
    }

    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        if (!(event.getAttackingPlayer() instanceof Player killer) || killer.level().isClientSide()) {
            return;
        }
        int amplifier = boostAmplifier(killer, TierBonus.XP_BOOST, killer.level().getGameTime());
        int original = event.getDroppedExperience();
        if (amplifier < 0 || original <= 0) {
            return;
        }
        float exact = original * XP_BOOST_PER_LEVEL * (amplifier + 1);
        int extra = (int) exact;
        if (killer.getRandom().nextFloat() < exact - extra) {
            extra++;
        }
        event.setDroppedExperience(original + extra);
    }
}
