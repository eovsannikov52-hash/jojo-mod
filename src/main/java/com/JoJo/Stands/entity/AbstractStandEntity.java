package com.jojo.stands.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.UUID;

public abstract class AbstractStandEntity extends Entity {
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(AbstractStandEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> SUMMON_TICKS =
            SynchedEntityData.defineId(AbstractStandEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DESPAWNING =
            SynchedEntityData.defineId(AbstractStandEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ANIMATION_STATE =
            SynchedEntityData.defineId(AbstractStandEntity.class, EntityDataSerializers.INT);

    // 130 тиков = 6.5 секунд на полное проявление
    public static final int MAX_SUMMON_TICKS = 130;

    public AbstractStandEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER_UUID, Optional.empty());
        builder.define(SUMMON_TICKS, 0);
        builder.define(DESPAWNING, false);
        builder.define(ANIMATION_STATE, 0); // 0 = покой/ходьба, 1 = шквал ударов, 2 = спецспособность (Таймстоп/Бомба)
    }

    public void setOwner(Player player) {
        this.entityData.set(OWNER_UUID, Optional.of(player.getUUID()));
    }

    public Player getOwner() {
        return this.entityData.get(OWNER_UUID)
                .map(uuid -> this.level().getPlayerByUUID(uuid))
                .orElse(null);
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

    // Возвращает прозрачность от 0.0 (невидим) до 0.85 (чёткий силуэт с лёгкой призрачностью)
    public float getStandAlpha(float partialTick) {
        int ticks = this.entityData.get(SUMMON_TICKS);
        boolean despawning = this.entityData.get(DESPAWNING);
        float progress = Math.min(1.0f, (ticks + (despawning ? -partialTick : partialTick)) / (float) MAX_SUMMON_TICKS);
        return Math.max(0.0f, progress * 0.85f);
    }

    // Коэффициент вылета из тела игрока (от 0.0 внутри груди до 1.0 на боевой позиции)
    public float getEmergeProgress(float partialTick) {
        int ticks = this.entityData.get(SUMMON_TICKS);
        float raw = Math.min(1.0f, (ticks + partialTick) / 40.0f); // Вылетает за первые 2 секунды, затем допроявляется
        return 1.0f - (float) Math.pow(1.0f - raw, 3); // Плавное замедление (Ease-Out Cubic)
    }

    @Override
    public void tick() {
        super.tick();
        Player owner = getOwner();
        if (owner == null || !owner.isAlive()) {
            if (!this.level().isClientSide) this.discard();
            return;
        }

        int currentTicks = this.entityData.get(SUMMON_TICKS);
        if (this.entityData.get(DESPAWNING)) {
            if (currentTicks > 0) {
                this.entityData.set(SUMMON_TICKS, Math.max(0, currentTicks - 4)); // Отзыв быстрее призыва
            } else if (!this.level().isClientSide) {
                this.discard();
            }
        } else if (currentTicks < MAX_SUMMON_TICKS) {
            this.entityData.set(SUMMON_TICKS, currentTicks + 1);
        }

        updatePositionRelativeToOwner(owner);
    }

    protected abstract void updatePositionRelativeToOwner(Player owner);

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
