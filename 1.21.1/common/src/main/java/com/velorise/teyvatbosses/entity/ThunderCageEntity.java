package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.entity.BossClientBridge;
import com.velorise.teyvatbosses.compat.StavesElementBridge;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Homing Thunder Cage: 4-pillar Electro prison that smoothly pursues the player for 4.5s. */
public class ThunderCageEntity extends Entity {
    private int lifeTicks = 0;
    @Nullable private ThunderManifestationEntity ownerBoss;
    @Nullable private LivingEntity target;

    public ThunderCageEntity(EntityType<? extends ThunderCageEntity> type, Level level) {
        super(type, level);
    }

    public ThunderCageEntity(EntityType<? extends ThunderCageEntity> type, Level level,
                             ThunderManifestationEntity boss, LivingEntity target) {
        super(type, level);
        this.ownerBoss = boss;
        this.target = target;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public void tick() {
        super.tick();
        lifeTicks++;
        if (level().isClientSide()) {
            if (lifeTicks % 3 == 0) {
                BossClientBridge.spawnElementMotes(new Vec3(getX(), getY() + 1.2D, getZ()), BossClientBridge.ELEM_ELECTRO, 2, 0.35F, 0.08F);
            }
            return;
        }
        if (lifeTicks > 90) {
            discard();
            return;
        }
        if (target != null && target.isAlive()) {
            Vec3 diff = new Vec3(target.getX() - getX(), 0.0D, target.getZ() - getZ());
            double d = diff.length();
            if (d > 0.2D) {
                double spd = 0.165D;
                setPos(getX() + diff.x / d * spd, target.getY(), getZ() + diff.z / d * spd);
            }
        }
        if (lifeTicks >= 16 && lifeTicks % 10 == 0 && level() instanceof ServerLevel sl) {
            ThunderSfxHelper.playCagePulse(sl, getX(), getY(), getZ());
            AABB box = new AABB(getX() - 2.6D, getY() - 1.0D, getZ() - 2.6D, getX() + 2.6D, getY() + 3.5D, getZ() + 2.6D);
            List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class, box,
                    e -> e != ownerBoss && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
            for (LivingEntity v : victims) {
                StavesElementBridge.dealElementalDamage(v, ownerBoss, "ELECTRO", 7.5F, 1.0F, false, 0.20F);
            }
        }
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
