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
 * - Ticks 0..9: telegraph charge on arena floor
 * - Ticks 10..34: converges rapidly inward (8.5 blocks in 25 ticks = 0.34 blocks/tick)
 * - Tick 35: collision shatter burst with upward plasma sparks, lingering until tick 45 for client VFX.
 */
public class ThunderWallEntity extends Entity {
    public static final int MOVE_START_TICK = 10;
    public static final int COLLIDE_TICK    = 35;
    public static final int DISCARD_TICK    = 45;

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
                level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.8D, getZ(), 0.0D, 0.06D, 0.0D);
            } else if (lifeTicks >= COLLIDE_TICK && lifeTicks < COLLIDE_TICK + 6) {
                for (int i = 0; i < 3; i++) {
                    double ox = (random.nextDouble() - 0.5D) * 2.2D;
                    double oz = (random.nextDouble() - 0.5D) * 2.2D;
                    level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                            getX() + ox, getY() + 0.6D + random.nextDouble() * 3.2D, getZ() + oz,
                            ox * 0.08D, 0.28D + random.nextDouble() * 0.20D, oz * 0.08D);
                }
            }
            return;
        }
        if (lifeTicks == COLLIDE_TICK && level() instanceof ServerLevel sl) {
            ThunderSfxHelper.playWallCollide(sl, getX(), getY(), getZ());
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.4D, getZ(), 32, 1.5D, 2.6D, 1.5D, 0.26D);
            sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 2.2D, getZ(), 14, 1.1D, 2.4D, 1.1D, 0.16D);
        }
        if (lifeTicks >= DISCARD_TICK) {
            discard();
            return;
        }
        if (lifeTicks >= MOVE_START_TICK && lifeTicks < COLLIDE_TICK) {
            setPos(getX() + moveDir.x, getY(), getZ() + moveDir.z);
            if (lifeTicks % 4 == 0 && level() instanceof ServerLevel sl) {
                AABB box = new AABB(getX() - 2.4D, getY() - 1.0D, getZ() - 2.4D, getX() + 2.4D, getY() + 4.2D, getZ() + 2.4D);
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
