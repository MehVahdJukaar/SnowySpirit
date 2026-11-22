package net.mehvahdjukaar.snowyspirit.common.entity;

import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.snowyspirit.SnowySpirit;
import net.mehvahdjukaar.snowyspirit.common.ai.GingyCartwheelAttackGoal;
import net.mehvahdjukaar.snowyspirit.common.ai.GingyCartwheelGoal;
import net.mehvahdjukaar.snowyspirit.common.ai.GingyChaseTargetGoal;
import net.mehvahdjukaar.snowyspirit.common.ai.GingyFollowOwnerGoal;
import net.mehvahdjukaar.snowyspirit.common.ai.GingyNodeEvaluator;
import net.mehvahdjukaar.snowyspirit.common.ai.GingyOpenDoorGoal;
import net.mehvahdjukaar.snowyspirit.common.ai.GingySitWhenOrderedToGoal;
import net.mehvahdjukaar.snowyspirit.reg.ModRegistry;
import net.mehvahdjukaar.snowyspirit.reg.ModTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class GingyEntity extends AbstractGolem implements OwnableEntity, NeutralMob {
    protected static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_OWNER_UUID = SynchedEntityData.defineId(GingyEntity.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    protected static final EntityDataAccessor<Byte> DATA_FLAGS = SynchedEntityData.defineId(GingyEntity.class, EntityDataSerializers.BYTE);
    protected static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(GingyEntity.class, EntityDataSerializers.INT);

    public static final TargetingConditions.Selector TARGET_SELECTOR = (entity, level) -> entity.is(ModTags.GINGY_TARGETS);

    //from 70-77. these are one shot so not using entity data.. maybe i should.
    private static final byte CARTWHEEL_EVENT = 70;
    private static final int CARTWHEEL_RIGHT_BIT = 1;
    private static final int CARTWHEEL_DOUBLE_SPIN_BIT = 2;
    private static final int CARTWHEEL_FAST_BIT = 4;
    private static final byte CARTWHEEL_TURN_EVENT = 78;
    public static final float CARTWHEEL_RADIUS = 7.8f / 16;
    private static final float ANGRY_SPEED_MULT = 1.45F;
    private static final float ANGRY_CARTWHEEL_MULT = 2.5f;

    public static final float WALK_LEG_SWING = 0.8f;

    private int cartwheelStart = -1;
    private boolean cartwheelRight;
    private int cartwheelSpinCount = 1;
    private boolean cartwheelingFast;
    private int bodyLockTicks;
    private long persistentAngerEndTime;
    @Nullable
    private EntityReference<LivingEntity> persistentAngerTarget;

    public GingyEntity(EntityType<? extends AbstractGolem> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new GingySitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new GingyOpenDoorGoal(this));
        this.goalSelector.addGoal(4, new GingyCartwheelAttackGoal(this));
        this.goalSelector.addGoal(5, new GingyChaseTargetGoal(this, ANGRY_SPEED_MULT));
        this.goalSelector.addGoal(6, new GingyFollowOwnerGoal(this, 1.0, 7.0F, 3.5F, false));
        this.goalSelector.addGoal(10, new GingyCartwheelGoal(this));
        this.goalSelector.addGoal(11, new WaterAvoidingRandomStrollGoal(this, 0.8, 0.00001f));
        this.goalSelector.addGoal(12, new LookAtPlayerGoal(this, Player.class, 10.0F));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return getOwnerUUID() == null && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return isAngry() && super.canContinueToUse();
            }
        });
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, true, TARGET_SELECTOR));

    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        var nav = new GroundPathNavigation(this, level) {
            @Override
            protected PathFinder createPathFinder(int maxVisitedNodes) {
                this.nodeEvaluator = new GingyNodeEvaluator();
                return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
            }
        };
        nav.setCanOpenDoors(true);
        return nav;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FLAGS, (byte) 0);
        builder.define(DATA_OWNER_UUID, Optional.empty());
        builder.define(DATA_COLOR, DyeColor.WHITE.ordinal());
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        DyeColor d = getColor();
        output.putInt("Color", d.getId());
        EntityReference.store(this.getOwnerReference(), output, "Owner");
        output.putBoolean("Sitting", this.isOrderedToSit());
        BodyIntegrity bodyIntegrity = this.getBodyIntegrity();
        if (bodyIntegrity != BodyIntegrity.FULL) {
            output.putInt("Bites", bodyIntegrity.ordinal());
        }
        this.addPersistentAngerSaveData(output);
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        EntityReference<LivingEntity> owner = EntityReference.readWithOldOwnerConversion(input, "Owner", this.level());
        if (owner != null) {
            this.entityData.set(DATA_OWNER_UUID, Optional.of(owner));
        }
        input.getInt("Color").ifPresent(c -> this.setColor(DyeColor.byId(c)));
        this.setOrderedToSit(input.getBooleanOr("Sitting", false));

        input.getInt("Bites").ifPresent(b -> this.setBodyIntegrity(BodyIntegrity.values()[b]));
        this.readPersistentAngerSaveData(this.level(), input);
    }


    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnGroupData) {
        this.setColor(DyeColor.values()[level.getRandom().nextInt(DyeColor.values().length)]);
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    public DyeColor getColor() {
        return DyeColor.byId(this.entityData.get(DATA_COLOR));
    }

    public void setColor(DyeColor collarColor) {
        this.entityData.set(DATA_COLOR, collarColor.getId());
    }

    public boolean isForwardDeathAnim() {
        return ((this.entityData.get(DATA_FLAGS) & 0b10000000) >> 7) == 1;
    }

    public void setForwardDeathAnim(boolean forward) {
        byte b = this.entityData.get(DATA_FLAGS);
        this.entityData.set(DATA_FLAGS, (byte) ((b & 0b01111111) | ((forward ? 1 : 0) << 7)));
    }

    public BodyIntegrity getBodyIntegrity() {
        return BodyIntegrity.values()[(this.entityData.get(DATA_FLAGS) & 0b00001110) >> 1];
    }

    public boolean increaseIntegrity() {
        BodyIntegrity b = getBodyIntegrity();
        BodyIntegrity[] values = BodyIntegrity.values();
        int ind = b.ordinal();
        if (ind > 0) {
            setBodyIntegrity(values[ind - 1]);
            return true;
        }
        return false;
    }

    public boolean decreaseIntegrity() {
        BodyIntegrity b = getBodyIntegrity();
        BodyIntegrity[] values = BodyIntegrity.values();
        int ind = b.ordinal();
        if (ind < values.length - 1) {
            setBodyIntegrity(values[ind + 1]);
            return true;
        }
        return false;
    }


    public void setBodyIntegrity(BodyIntegrity bodyIntegrity) {
        byte b = this.entityData.get(DATA_FLAGS);
        int ind = bodyIntegrity.ordinal();
        this.entityData.set(DATA_FLAGS, (byte) ((b & 0b11110001) | (ind << 1)));
    }

    public boolean isOrderedToSit() {
        return (this.entityData.get(DATA_FLAGS) & 1) != 0;
    }

    public void setOrderedToSit(boolean sitting) {
        byte b = this.entityData.get(DATA_FLAGS);
        if (sitting) {
            this.entityData.set(DATA_FLAGS, (byte) (b | 1));
        } else {
            this.entityData.set(DATA_FLAGS, (byte) (b & -2));
        }
    }

    public void startCartwheelTurn() {
        this.bodyLockTicks = 20;
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, CARTWHEEL_TURN_EVENT);
        }
    }

    public void startCartwheel(boolean right, int spins, boolean fast) {
        // hack. event arrives before positions do
        int clientDelay = this.level().isClientSide() ? 2 : 0;
        this.cartwheelStart = this.tickCount + clientDelay;
        this.cartwheelRight = right;
        this.cartwheelSpinCount = spins;
        this.cartwheelingFast = fast;
        this.bodyLockTicks = clientDelay;
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, encodeCartwheelEvent(right, spins, fast));
        }
    }

    //all this since client needs to match exactly the server
    private static byte encodeCartwheelEvent(boolean right, int spins, boolean fast) {
        int bits = 0;
        if (right) bits |= CARTWHEEL_RIGHT_BIT;
        if (spins == 2) bits |= CARTWHEEL_DOUBLE_SPIN_BIT;
        if (fast) bits |= CARTWHEEL_FAST_BIT;
        return (byte) (CARTWHEEL_EVENT + bits);
    }

    private void startCartwheelFromEvent(int bits) {
        boolean right = (bits & CARTWHEEL_RIGHT_BIT) != 0;
        int spins = (bits & CARTWHEEL_DOUBLE_SPIN_BIT) != 0 ? 2 : 1;

        this.startCartwheel(right, spins, (bits & CARTWHEEL_FAST_BIT) != 0);
    }

    @Override
    public void handleEntityEvent(byte id) {
        int cartwheel = id - CARTWHEEL_EVENT;
        if (cartwheel >= 0 && cartwheel < 8) {
            this.startCartwheelFromEvent(cartwheel);
        } else if (id == CARTWHEEL_TURN_EVENT) {
            this.startCartwheelTurn();
        } else super.handleEntityEvent(id);
    }

    @Override
    protected void tickHeadTurn(float yBodyRotT) {
        if (bodyLockTicks > 0) bodyLockTicks--;
        //body control would drag it back towards head while cartwheel goal turns it
        if (bodyLockTicks > 0 || isCartwheeling()) {
            this.yBodyRot = this.getYRot();
            return;
        }
        super.tickHeadTurn(yBodyRotT);
    }

    //bigger ones spin slower, like a pendulum
    //shared between goal ana nimation
    public int getCartwheelDuration() {
        float spinTime = cartwheelSpinCount == 2 ? 46 : 30;
        if (cartwheelingFast) {
            //for the attack
            spinTime /= ANGRY_CARTWHEEL_MULT;
        }
        return Mth.ceil(spinTime * Mth.sqrt(this.getBbHeight()));
    }

    public boolean isCartwheeling() {
        int ticksIn = this.tickCount - cartwheelStart;
        return cartwheelStart >= 0 && ticksIn >= 0 && ticksIn < getCartwheelDuration();
    }

    public boolean isCartwheelRight() {
        return cartwheelRight;
    }

    public int getCartwheelSpinCount() {
        return cartwheelSpinCount;
    }

    public float getCartwheelProgress(float partialTicks) {
        if (!isCartwheeling()){
            return 0;
        }
        return (this.tickCount - cartwheelStart + partialTicks) / getCartwheelDuration();
    }

    @Override
    public @Nullable EntityReference<LivingEntity> getOwnerReference() {
        return this.entityData.get(DATA_OWNER_UUID).orElse(null);
    }

    @Nullable
    public UUID getOwnerUUID() {
        var ref = this.getOwnerReference();
        return ref == null ? null : ref.getUUID();
    }

    public void setOwnerUUID(@Nullable UUID uuid) {
        this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(uuid).map(EntityReference::of));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        //like bees. golems never forgive while you are around
        this.updatePersistentAnger(level, false);
    }


    @Override
    public void startPersistentAngerTimer() {
        this.setTimeToRemainAngry(10 * 20);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && source.getEntity() instanceof LivingEntity attacker && this.isAngryAt(attacker, level)) {
            this.startPersistentAngerTimer();
        }
        return hurt;
    }

    @Override
    public long getPersistentAngerEndTime() {
        return persistentAngerEndTime;
    }


    @Override
    public void setPersistentAngerEndTime(long endTime) {
        this.persistentAngerEndTime = endTime;
    }

    @Override
    public @Nullable EntityReference<LivingEntity> getPersistentAngerTarget() {
        return persistentAngerTarget;
    }

    @Override
    public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> target) {
        this.persistentAngerTarget = target;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !this.isOwnedBy(target) && super.canAttack(target);
    }

    public boolean isOwnedBy(LivingEntity entity) {
        return entity == this.getOwner();
    }

    @Override
    protected boolean considersEntityAsAlly(Entity entity) {
        LivingEntity livingEntity = this.getOwner();
        if (entity == livingEntity) {
            return true;
        }
        if (livingEntity != null) {
            return livingEntity.isAlliedTo(entity);
        }
        return super.considersEntityAsAlly(entity);
    }

    @Override
    public void die(DamageSource damageSource) {
        if (this.level() instanceof ServerLevel sl && sl.getGameRules().get(GameRules.SHOW_DEATH_MESSAGES) && this.getOwner() instanceof ServerPlayer sp) {
            sp.sendSystemMessage(this.getCombatTracker().getDeathMessage());
        }

        super.die(damageSource);
    }

    @Override
    protected int decreaseAirSupply(int currentAir) {
        return currentAir;
    }

    public boolean isFood(ItemStack stack) {
        return stack.is(ModRegistry.GINGERBREAD_COOKIE.get());
    }

    protected void usePlayerItem(Player player, InteractionHand hand, ItemStack stack) {
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        Level level = level();


        boolean isGiant = this.getBbHeight() > 2;
        if (this.isOwnedBy(player) || isGiant) {
            if (!player.isSecondaryUseActive() && itemStack.has(DataComponents.FOOD) && this.isFood(itemStack) && this.getHealth() < this.getMaxHealth()) {
                this.usePlayerItem(player, hand, itemStack);
                this.heal(itemStack.get(DataComponents.FOOD).nutrition());
                return InteractionResult.SUCCESS;
            }
        }

        if (this.isOwnedBy(player)) {
            if (player.isSecondaryUseActive()) {
                this.setOrderedToSit(!this.isOrderedToSit());
                return InteractionResult.SUCCESS;
            }
        }

        if (isGiant) {
            player.startRiding(this);
            return InteractionResult.SUCCESS;

        } else {
            if (itemStack.is(Items.MILK_BUCKET)) {
                if (!player.getAbilities().instabuild) {
                    itemStack.shrink(1);
                    Utils.swapItem(player, hand, itemStack, new ItemStack(Items.BUCKET));
                }
                this.addEffect(new MobEffectInstance(MobEffects.POISON, 900));
                if (player.isCreative() || !this.isInvulnerable()) {
                    var oldMov = this.getDeltaMovement();
                    this.hurt(this.damageSources().playerAttack(player), Float.MAX_VALUE);
                    this.setDeltaMovement(oldMov);
                    setForwardDeathAnim(true);
                }
                return InteractionResult.SUCCESS;
            } else if (itemStack.is(ModRegistry.GINGERBREAD_COOKIE.get())) {
                this.increaseIntegrity();
                this.playSound(ModRegistry.GINGERBREAD_BLOCK.get().defaultBlockState()
                        .getSoundType().getPlaceSound(), 1, 0.2f);
                itemStack.shrink(1);
                return InteractionResult.SUCCESS;
            } else if (player.canEat(player.isCreative())) {
                if (player instanceof ServerPlayer sp) {
                    Utils.awardAdvancement(sp, SnowySpirit.res("husbandry/eat_gingerbread_golem"));
                }
                if (!this.decreaseIntegrity()) {
                    this.discard();
                }
                this.playSound(ModRegistry.GINGERBREAD_BLOCK.get().defaultBlockState()
                                .getSoundType().getBreakSound(), 1, 1.2f);
                player.playSound(SoundEvents.GENERIC_EAT.value());
                player.getFoodData().eat(1, 0.1F);
                level.gameEvent(player, GameEvent.EAT, this.blockPosition());
                //TODO: make this whole logic server side and use entity event here so other players can see this
                for (int j = 0; j < 15; j++) {
                    level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ModRegistry.GINGERBREAD_FROSTED_BLOCK.get().defaultBlockState()),
                            this.getRandomX(1), this.getRandomY() + 0.2, this.getRandomZ(1.0), 0, 0, 0);
                }
                return InteractionResult.SUCCESS;
            }
        }

        InteractionResult interactionResult = super.mobInteract(player, hand);
        if (interactionResult.consumesAction()) {
            this.setPersistenceRequired();
        }
        return interactionResult;
    }

    // matches leg length so feet dont slide
    public static float walkCyclePeriod(float scale) {
        float leg = 6 / 16F * scale;
        return 16 * leg * Mth.sin(WALK_LEG_SWING);
    }

    //vanilla caps it at 1 so anything faster than 0.25 b/t slides
    @Override
    protected void updateWalkAnimation(float distance) {
        this.walkAnimation.update(distance * 4, 0.4f, 1);
    }

    @Override
    public int getMaxHeadYRot() {
        return 30;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity entity) {
        if (super.doHurtTarget(level, entity)) {
            this.healFromEating(entity);
            return true;
        }
        return false;
    }

    private void healFromEating(Entity victim) {
        if (victim.is(ModTags.GINGY_TARGETS)) {
            this.heal(0.1f);
        }
    }

    public void doCartwheelHurtTarget(ServerLevel level, LivingEntity target) {
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (target.hurtServer(level, this.damageSources().mobAttack(this), damage)) {
            this.setLastHurtMob(target);
            this.healFromEating(target);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 5.0)
                .add(Attributes.ATTACK_DAMAGE, 1)
                .add(Attributes.ATTACK_KNOCKBACK, 0)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }


    public enum BodyIntegrity {
        FULL,
        NO_LEFT_HAND,
        NO_HANDS,
        NO_HEAD,
        NO_BODY
    }
}
