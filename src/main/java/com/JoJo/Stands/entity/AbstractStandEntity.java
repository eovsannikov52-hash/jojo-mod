package com.jojo.stands.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.UUID;

public abstract class AbstractStandEntity extends Entity {
    private static final EntityDataAccessor<String> OWNER_UUID =
            SynchedEntityData.defineId(AbstractStandEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> SUMMON_TICKS =
            SynchedEntityData.defineId(AbstractStandEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DESPAWNING =
            SynchedEntityData.defineId(AbstractStandEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ANIMATION_STATE =
            SynchedEntityData.defineId(AbstractStandEntity.class, EntityDataSerializers.INT);

    public static final int MAX_SUMMON_TICKS = 130;

    public AbstractStandEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER_UUID, "");
        builder.define(SUMMON_TICKS, 0);
        builder.define(DESPAWNING, false);
        builder.define(ANIMATION_STATE, 0);
    }

    public void setOwner(Player player) {
        this.entityData.set(OWNER_UUID, player.getUUID().toString());
    }

    public Player getOwner() {
        String uuidStr = this.entityData.get(OWNER_UUID);
        if (uuidStr.isEmpty()) return null;
        try {
            return this.level().getPlayerByUUID(UUID.fromString(uuidStr));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public void startDespawn() {
        this.entityData.set(DESPAWNING, true);
    }

    public void setAnimationState(int state) {
        this.entityData.set(ANIMATION_STATE, state);
    }

    public int getAnimationState() {
        return this.entityData.get(ANIMATION_STATE);
    }

    public float getStandAlpha(float partialTick) {
        int ticks = this.entityData.get(SUMMON_TICKS);
        boolean despawning = this.entityData.get(DESPAWNING);
        float progress = Math.min(1.0f, (ticks + (despawning ? -partialTick : partialTick)) / (float) MAX_SUMMON_TICKS);
        return Math.max(0.0f, progress * 0.85f);
    }

    public float getEmergeProgress(float partialTick) {
        int ticks = this.entityData.get(SUMMON_TICKS);
        float raw = Math.min(1.0f, (ticks + partialTick) / 40.0f);
        return 1.0f - (float) Math.pow(1.0f - raw, 3);
    }

    @Override
    public void tick() {
        super.tick();
        Player owner = getOwner();
        if (owner == null || !owner.isAlive()) {
            if (!this.level().isClientSide()) this.discard();
            return;
        }

        int currentTicks = this.entityData.get(SUMMON_TICKS);
        if (this.entityData.get(DESPAWNING)) {
            if (currentTicks > 0) {
                this.entityData.set(SUMMON_TICKS, Math.max(0, currentTicks - 4));
            } else if (!this.level().isClientSide()) {
                this.discard();
            }
        } else if (currentTicks < MAX_SUMMON_TICKS) {
            this.entityData.set(SUMMON_TICKS, currentTicks + 1);
        }

        updatePositionRelativeToOwner(owner);
    }

    protected abstract void updatePositionRelativeToOwner(Player owner);

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {}
}

