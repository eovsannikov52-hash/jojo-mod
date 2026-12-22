package com.jojo.stands.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class StarPlatinumEntity extends AbstractStandEntity {
    private int timeStopTicks = 0;
    private int barrageTicks = 0;

    public StarPlatinumEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void updatePositionRelativeToOwner(Player owner) {
        float emerge = getEmergeProgress(0);
        float yawRad = owner.yBodyRot * Mth.DEG_TO_RAD;

        double hoverY = Math.sin(this.tickCount * 0.1) * 0.08;
        double offsetBack = -0.65 * emerge;
        double offsetRight = 0.55 * emerge;

        double targetX = owner.getX() - Math.sin(yawRad) * offsetBack - Math.cos(yawRad) * offsetRight;
        double targetY = owner.getY() + 0.25 * emerge + hoverY;
        double targetZ = owner.getZ() + Math.cos(yawRad) * offsetBack - Math.sin(yawRad) * offsetRight;

        this.setPos(targetX, targetY, targetZ);
        this.setYRot(owner.getYRot());
        this.setXRot(owner.getXRot() * 0.5f);
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    public void triggerBarrage() {
        this.barrageTicks = 40;
        this.setAnimationState(1);
    }

    public void triggerTimeStop() {
        if (this.timeStopTicks > 0) return;
        this.timeStopTicks = 100;
        this.setAnimationState(2);

        Player owner = getOwner();
        if (owner != null && !this.level().isClientSide()) {
            this.level().playSound(null, owner.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 2.0f, 0.5f);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, owner.getX(), owner.getY() + 1.0, owner.getZ(), 80, 1.5, 1.5, 1.5, 0.2);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        Player owner = getOwner();
        if (owner == null || this.level().isClientSide()) return;

        if (barrageTicks > 0) {
            barrageTicks--;
            if (barrageTicks % 3 == 0) {
                Vec3 look = owner.getLookAngle();
                AABB hitBox = owner.getBoundingBox().expandTowards(look.scale(3.5)).inflate(1.0);
                List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != owner);
                for (LivingEntity target : targets) {
                    target.invulnerableTime = 0;
                    target.hurt(this.level().damageSources().playerAttack(owner), 2.5f);
                    target.setDeltaMovement(look.scale(0.15));
                }
                this.level().playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.7f, 1.6f);
            }
            if (barrageTicks == 0 && timeStopTicks == 0) this.setAnimationState(0);
        }

        if (timeStopTicks > 0) {
            timeStopTicks--;
            AABB freezeArea = owner.getBoundingBox().inflate(25.0);
            List<Entity> frozenEntities = this.level().getEntities(owner, freezeArea, e -> !(e instanceof AbstractStandEntity));

            for (Entity entity : frozenEntities) {
                entity.setDeltaMovement(Vec3.ZERO);
                entity.hasImpulse = false;
                if (entity instanceof Mob mob) {
                    mob.setNoAi(true);
                }
                if (timeStopTicks == 1 && entity instanceof Mob mob) {
                    mob.setNoAi(false);
                }
            }

            if (timeStopTicks == 0) {
                this.setAnimationState(0);
                this.level().playSound(null, owner.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 2.0f, 0.7f);
            }
        }
    }

    public boolean isTimeStopped() {
        return this.getAnimationState() == 2;
    }
}

