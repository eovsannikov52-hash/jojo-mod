package com.jojo.stands.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class AerosmithEntity extends AbstractStandEntity {
    private int shootingTicks = 0;

    public AerosmithEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void updatePositionRelativeToOwner(Player owner) {
        float emerge = getEmergeProgress(0);
        float yawRad = owner.yBodyRot * Mth.DEG_TO_RAD;

        // Появляется рядом с игроком (слева на уровне плеча, чуть впереди)
        double hoverY = Math.sin(this.tickCount * 0.18) * 0.12;
        double offsetLeft = -1.25 * emerge;
        double offsetForward = 0.4 * emerge;

        double targetX = owner.getX() - Math.sin(yawRad) * offsetForward - Math.cos(yawRad) * offsetLeft;
        double targetY = owner.getY() + 1.55 * emerge + hoverY;
        double targetZ = owner.getZ() + Math.cos(yawRad) * offsetForward - Math.sin(yawRad) * offsetLeft;

        this.setPos(targetX, targetY, targetZ);
        this.setYRot(owner.getYRot());
        this.setXRot(owner.getXRot());
    }

    // Способность 1 (Клавиша Z): Пулемётная очередь
    public void triggerMachineGun() {
        this.shootingTicks = 30;
        this.setAnimationState(1);
    }

    // Способность 2 (Клавиша X): Сброс бомбы в точку взгляда
    public void triggerBombDrop() {
        Player owner = getOwner();
        if (owner == null || this.level().isClientSide) return;

        this.setAnimationState(2);
        Vec3 start = owner.getEyePosition();
        Vec3 look = owner.getLookAngle();
        Vec3 targetPos = start.add(look.scale(15.0));

        this.level().explode(owner, targetPos.x, targetPos.y, targetPos.z, 2.5f, Level.ExplosionInteraction.NONE);
    }

    @Override
    public void tick() {
        super.tick();
        Player owner = getOwner();
        if (owner == null || this.level().isClientSide) return;

        if (shootingTicks > 0) {
            shootingTicks--;
            if (shootingTicks % 2 == 0) {
                Vec3 start = this.position();
                Vec3 look = owner.getLookAngle();
                Vec3 end = start.add(look.scale(30.0));

                AABB searchBox = this.getBoundingBox().expandTowards(look.scale(30.0)).inflate(1.0);
                EntityHitResult hit = ProjectileUtil.getEntityHitResult(this.level(), this, start, end, searchBox, e -> e instanceof LivingEntity && e != owner);

                if (hit != null && hit.getEntity() instanceof LivingEntity target) {
                    target.invulnerableTime = 0;
                    target.hurt(this.level().damageSources().playerAttack(owner), 2.0f);
                }

                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.SMOKE, start.x, start.y, start.z, 3, 0.1, 0.1, 0.1, 0.05);
                }
                this.level().playSound(null, this.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 0.8f, 1.8f);
            }
            if (shootingTicks == 0) this.setAnimationState(0);
        }
    }
}
