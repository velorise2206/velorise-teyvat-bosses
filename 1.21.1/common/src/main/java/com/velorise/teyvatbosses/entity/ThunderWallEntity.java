package com.velorise.teyvatbosses.entity;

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

/**
 * Converging Wall of Lightning spawned in pairs by {@link ThunderManifestationEntity}:
 * - Ticks 0..11: telegraph charge on arena floor
 * - Ticks 12..44: converges rapidly inward
 * - Tick 45: collision burst with center lightning pillar, lingering until tick 53 for client VFX.
 */
public class ThunderWallEntity extends Entity {
    public static final int MOVE_START_TICK = 12;
    public static final int COLLIDE_TICK    = 45;
    public static final int DISCARD_TICK    = 53;

    private int lifeTicks = 0;
    private Vec3 moveDir = Vec3.ZERO;
    @Nullable private ThunderManifestationEntity ownerBoss;

    public ThunderWallEntity(EntityType<? extends ThunderWallEntity> type, Level level) {
        super(type, level);
    }

    public ThunderWallEntity(EntityType<? extends ThunderWallEntity> type, Level level, ThunderManifestationEntity boss) {
        super(type, level);
        this.ownerBoss = boss;
    }

    public void setMoveDir(Vec3 dir) { this.moveDir = dir; }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public void tick() {
        super.tick();
        lifeTicks++;
        if (level().isClientSide()) {
            if (lifeTicks < COLLIDE_TICK && lifeTicks % 2 == 0) {
                level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.8D, getZ(), 0.0D, 0.05D, 0.0D);
            }
            return;
        }
        if (lifeTicks == COLLIDE_TICK && level() instanceof ServerLevel sl) {
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.15F, 1.15F);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.0D, getZ(), 24, 1.6D, 2.0D, 1.6D, 0.22D);
        }
        if (lifeTicks >= DISCARD_TICK) {
            discard();
            return;
        }
        if (lifeTicks >= MOVE_START_TICK && lifeTicks < COLLIDE_TICK) {
            setPos(getX() + moveDir.x, getY(), getZ() + moveDir.z);
            if (lifeTicks % 5 == 0 && level() instanceof ServerLevel sl) {
                AABB box = new AABB(getX() - 2.4D, getY() - 1.0D, getZ() - 2.4D, getX() + 2.4D, getY() + 4.0D, getZ() + 2.4D);
                List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class, box,
                        e -> e != ownerBoss && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
                for (LivingEntity v : victims) {
                    StavesElementBridge.dealElementalDamage(v, ownerBoss, "ELECTRO", 11.0F, 1.0F, false, 0.25F);
                }
            }
        }
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
