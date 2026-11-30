package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Giant vertical Hydro Sky Lance summoned during {@link HydroTulpaEntity}'s Triple Lancestrike:
 *   Ticks 0..24:  Ground telegraph ring + plummeting from sky
 *   Ticks 24:     20% ATK pierce impact on landing
 *   Ticks 25..62: Stands glowing vertically in the water charging AoE ring
 *   Ticks 62:     100% ATK massive Hydro detonation synced with Hydro Tulpa's double-fist slam!
 */
public class HydroSkyLanceEntity extends Entity {
    public static final int DROP_TICK = 24;
    public static final int DETONATE_TICK = 62;
    public static final int MAX_LIFE_TICKS = 82;

    private static final EntityDataAccessor<Integer> DATA_AGE =
            SynchedEntityData.defineId(HydroSkyLanceEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID ownerUuid;

    public HydroSkyLanceEntity(EntityType<? extends HydroSkyLanceEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.ownerUuid = owner != null ? owner.getUUID() : null;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_AGE, 0);
    }

    public int getLanceAge() {
        return entityData.get(DATA_AGE);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            int age = getLanceAge();
            if (age >= DROP_TICK && age < DETONATE_TICK && tickCount % 2 == 0) {
                level().addParticle(ParticleTypes.SPLASH,
                        getX() + (random.nextDouble() - 0.5D) * 1.4D,
                        getY() + random.nextDouble() * 3.5D,
                        getZ() + (random.nextDouble() - 0.5D) * 1.4D,
                        0.0D, 0.08D, 0.0D);
            }
            return;
        }

        ServerLevel sl = (ServerLevel) level();
        int age = getLanceAge() + 1;
        entityData.set(DATA_AGE, age);

        if (age == DROP_TICK) {
            dealAoe(sl, 2.4D, 8.0F, false);
            sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.5D, getZ(), 28, 1.0D, 0.6D, 1.0D, 0.18D);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 0.9F, 1.25F);
        } else if (age == DETONATE_TICK) {
            dealAoe(sl, 5.4D, 24.0F, true);
            sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 1.0D, getZ(), 75, 2.6D, 1.8D, 2.6D, 0.35D);
            sl.sendParticles(ParticleTypes.BUBBLE_POP, getX(), getY() + 1.2D, getZ(), 42, 2.2D, 1.4D, 2.2D, 0.16D);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.4F, 0.85F);
        } else if (age >= MAX_LIFE_TICKS) {
            discard();
        }
    }

    private void dealAoe(ServerLevel sl, double radius, float baseDmg, boolean heavyKnockback) {
        LivingEntity owner = (ownerUuid != null && sl.getEntity(ownerUuid) instanceof LivingEntity le) ? le : null;
        float dmg = (owner instanceof HydroTulpaEntity)
                ? baseDmg : TeyvatBossesConfig.scaleDamage(HydroTulpaEntity.BOSS_ID, baseDmg);
        AABB box = new AABB(getX() - radius, getY() - 1.5D, getZ() - radius, getX() + radius, getY() + 5.0D, getZ() + radius);
        for (LivingEntity living : sl.getEntitiesOfClass(LivingEntity.class, box)) {
            if (living instanceof HydroTulpaEntity || living instanceof HalfTulpaEntity) continue;
            if (living.distanceToSqr(this) <= radius * radius) {
                StavesElementBridge.dealElementalDamage(living, owner, "HYDRO", dmg, 1.0F, false, 0.35F);
                if (heavyKnockback) {
                    Vec3 push = living.position().subtract(position()).normalize().scale(0.95D);
                    living.push(push.x, 0.45D, push.z);
                }
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(DATA_AGE, tag.getInt("LanceAge"));
        if (tag.hasUUID("Owner")) ownerUuid = tag.getUUID("Owner");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("LanceAge", getLanceAge());
        if (ownerUuid != null) tag.putUUID("Owner", ownerUuid);
    }
}
