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
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Lightning Strike Probe dropped on the arena; detonates with Electro bolt and triggers Boss Lock-On. */
public class ThunderStrikeProbeEntity extends Entity {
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
            if (lifeTicks % 4 == 0) {
                level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.0D, getZ(), 0.0D, 0.08D, 0.0D);
            }
            return;
        }
        if (lifeTicks == 45 && level() instanceof ServerLevel sl) {
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.2F, 1.15F);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.2D, getZ(), 28, 1.5D, 1.2D, 1.5D, 0.2D);
            AABB box = new AABB(getX() - 3.6D, getY() - 1.5D, getZ() - 3.6D, getX() + 3.6D, getY() + 4.0D, getZ() + 3.6D);
            List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class, box,
                    e -> e != ownerBoss && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
            for (LivingEntity v : victims) {
                StavesElementBridge.dealElementalDamage(v, ownerBoss, "ELECTRO", 12.0F, 1.0F, false, 0.25F);
                if (v instanceof Player && ownerBoss != null && ownerBoss.isAlive()) {
                    ownerBoss.triggerLockOnEnrage(sl);
                }
            }
            discard();
        }
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
