package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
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
 * - 16.8 blocks long ({@link #WALL_HALF_LENGTH} = 8.4F) and 6.8 blocks tall.
 * - Ticks 0..9: telegraph charge on arena floor.
 * - Ticks 10..34: converges rapidly inward using oriented bounding-box collision.
 * - Tick 35: full-length collision shatter burst, lingering until tick 45 for client VFX.
 */
public class ThunderWallEntity extends Entity {
    public static final int MOVE_START_TICK = 10;
    public static final int COLLIDE_TICK    = 35;
    public static final int DISCARD_TICK    = 45;
    public static final float WALL_HALF_LENGTH = 8.4F; // 3x original 2.8F -> 16.8 blocks total
    public static final float WALL_HEIGHT      = 6.8F;
    public static final float WALL_HALF_THICK  = 1.65F;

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
        Vec3 along = Vec3.directionFromRotation(0.0F, getYRot());
        if (level().isClientSide()) {
            if (lifeTicks < COLLIDE_TICK && lifeTicks % 2 == 0) {
                for (int i = 0; i < 3; i++) {
                    double off = (random.nextDouble() - 0.5D) * 2.0D * (WALL_HALF_LENGTH - 0.9D);
                    level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                            getX() + along.x * off, getY() + 0.8D + random.nextDouble() * (WALL_HEIGHT - 1.4D), getZ() + along.z * off,
                            0.0D, 0.06D, 0.0D);
                }
            } else if (lifeTicks >= COLLIDE_TICK && lifeTicks < COLLIDE_TICK + 6) {
                for (int i = 0; i < 6; i++) {
                    double off = (random.nextDouble() - 0.5D) * 2.0D * (WALL_HALF_LENGTH - 0.9D);
                    double ox = (random.nextDouble() - 0.5D) * 1.6D;
                    double oz = (random.nextDouble() - 0.5D) * 1.6D;
                    level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                            getX() + along.x * off + ox, getY() + 0.6D + random.nextDouble() * 4.5D, getZ() + along.z * off + oz,
                            ox * 0.08D, 0.30D + random.nextDouble() * 0.22D, oz * 0.08D);
                }
            }
            return;
        }
        if (lifeTicks == COLLIDE_TICK && level() instanceof ServerLevel sl) {
            ThunderSfxHelper.playWallCollide(sl, getX(), getY(), getZ());
            for (double off : new double[]{-6.4D, -3.2D, 0.0D, 3.2D, 6.4D}) {
                double sx = getX() + along.x * off;
                double sz = getZ() + along.z * off;
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, sx, getY() + 2.8D, sz, 16, 1.1D, 2.8D, 1.1D, 0.24D);
                sl.sendParticles(ParticleTypes.END_ROD, sx, getY() + 2.6D, sz, 6, 0.8D, 2.4D, 0.8D, 0.14D);
            }
        }
        if (lifeTicks >= DISCARD_TICK) {
            discard();
            return;
        }
        if (lifeTicks >= MOVE_START_TICK && lifeTicks < COLLIDE_TICK) {
            setPos(getX() + moveDir.x, getY(), getZ() + moveDir.z);
            if (lifeTicks % 4 == 0 && level() instanceof ServerLevel sl) {
                double bp = WALL_HALF_LENGTH + 2.0D;
                AABB box = new AABB(getX() - bp, getY() - 1.0D, getZ() - bp,
                        getX() + bp, getY() + WALL_HEIGHT + 1.0D, getZ() + bp);
                Vec3 normal = new Vec3(-along.z, 0.0D, along.x);
                List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class, box,
                        e -> e != ownerBoss && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
                for (LivingEntity v : victims) {
                    if (v.getY() < getY() - 1.0D || v.getY() > getY() + WALL_HEIGHT) continue;
                    double dx = v.getX() - getX();
                    double dz = v.getZ() - getZ();
                    double alongDist = dx * along.x + dz * along.z;
                    double normalDist = dx * normal.x + dz * normal.z;
                    if (Math.abs(alongDist) <= WALL_HALF_LENGTH + 0.6D && Math.abs(normalDist) <= WALL_HALF_THICK) {
                        StavesElementBridge.dealElementalDamage(v, ownerBoss, "ELECTRO", 11.0F, 1.0F, false, 0.25F);
                    }
                }
            }
        }
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
