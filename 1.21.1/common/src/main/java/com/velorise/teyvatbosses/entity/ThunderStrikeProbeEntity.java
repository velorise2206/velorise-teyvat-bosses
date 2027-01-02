package com.velorise.teyvatbosses.entity;

import net.minecraft.world.phys.Vec3;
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
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Genshin-authentic Arena Lightning Strike Probe:
 * Deployed across the arena floor (wide hexagon around arena center, NOT stacked on player),
 * stays active on the arena and fires 2 telegraphed Electro storm waves (Wave 1 at tick 65,
 * Wave 2 at tick 145) before dissipating at tick 160. Hitting a player triggers Boss Lock-On.
 */
public class ThunderStrikeProbeEntity extends Entity {
    public static final int WAVE1_CHARGE_START = 25;
    public static final int WAVE1_DETONATE     = 65;
    public static final int WAVE2_CHARGE_START = 105;
    public static final int WAVE2_DETONATE     = 145;
    public static final int DISCARD_TICK       = 158;
    public static final float BLAST_RADIUS     = 3.8F;

    private int lifeTicks = 0;
    @Nullable
    private ThunderManifestationEntity ownerBoss;

    public ThunderStrikeProbeEntity(EntityType<? extends ThunderStrikeProbeEntity> type, Level level) {
        super(type, level);
    }

    public ThunderStrikeProbeEntity(EntityType<? extends ThunderStrikeProbeEntity> type, Level level, ThunderManifestationEntity boss) {
        super(type, level);
        this.ownerBoss = boss;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public void tick() {
        super.tick();
        lifeTicks++;
        if (level().isClientSide()) {
            if (lifeTicks % 5 == 0) {
                BossClientBridge.spawnElementMotes(new Vec3(getX(), getY() + 1.1D, getZ()), BossClientBridge.ELEM_ELECTRO, 2, 0.4F, 0.09F);
            }
            return;
        }
        if ((lifeTicks == WAVE1_CHARGE_START || lifeTicks == WAVE2_CHARGE_START) && level() instanceof ServerLevel sl) {
            ThunderSfxHelper.playProbeCharge(sl, getX(), getY(), getZ());
        }
        if ((lifeTicks == WAVE1_DETONATE || lifeTicks == WAVE2_DETONATE) && level() instanceof ServerLevel sl) {
            detonateWave(sl);
        }
        if (lifeTicks >= DISCARD_TICK) {
            discard();
        }
    }

    private void detonateWave(ServerLevel sl) {
        ThunderSfxHelper.playProbeDetonate(sl, getX(), getY(), getZ());
        {}
        AABB box = new AABB(getX() - BLAST_RADIUS, getY() - 1.5D, getZ() - BLAST_RADIUS,
                getX() + BLAST_RADIUS, getY() + 4.5D, getZ() + BLAST_RADIUS);
        List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != ownerBoss && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
        for (LivingEntity v : victims) {
            StavesElementBridge.dealElementalDamage(v, ownerBoss, "ELECTRO", 11.5F, 1.0F, false, 0.25F);
            if (v instanceof Player && ownerBoss != null && ownerBoss.isAlive()) {
                ownerBoss.triggerLockOnEnrage(sl);
            }
        }
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
