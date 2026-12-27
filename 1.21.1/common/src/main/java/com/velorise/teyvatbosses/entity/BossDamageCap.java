package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 3-layer Boss Damage Cap (Range Cap + Soft Per-Hit Cap + 20-tick Rolling DPS Cap)
 * with dedicated Anti-Mob-Army / Iron-Golem cheese protection and Stun/Paralyze reward windows.
 */
public final class BossDamageCap {
    private static final int WINDOW_TICKS = 20; // 1.0s rolling window
    private static final double RANGE_FALLOFF_START = 22.0D; // Full damage inside arena (<= 22 blocks)
    private static final double RANGE_IMMUNE_DIST   = 30.0D; // Immune to out-of-arena sniping (>= 30 blocks)

    private long windowStartTick = Long.MIN_VALUE;
    private float playerDamageInWindow = 0.0F;
    private float mobDamageInWindow = 0.0F;
    private long lastRangeWarnTick = Long.MIN_VALUE;

    /**
     * Returns {@code true} only for passive environmental fire/lava hazards with no attacker entity
     * so bosses cannot be cheesed with lava buckets/flint/magma blocks while preserving 100% Pyro
     * combat interactions (Velorise's Staves, Elemental Reactions, Fire Aspect, Flame bows, Fireballs).
     */
    public static boolean isEnvironmentalFireHazard(DamageSource source) {
        if (source == null || source.getEntity() != null) return false;
        return source.is(DamageTypes.LAVA)
                || source.is(DamageTypes.IN_FIRE)
                || source.is(DamageTypes.ON_FIRE)
                || source.is(DamageTypes.HOT_FLOOR)
                || source.is(DamageTypes.CAMPFIRE);
    }

    /**
     * Solidifies nearby lava (source -> Obsidian, flowing -> Cobblestone) and extinguishes fire
     * and lit campfires around elemental bosses (Cryo Regisvine, Hydro Tulpa).
     */
    public static void quenchNearbyFireAndLava(ServerLevel sl, LivingEntity boss, int radiusXZ, int heightUp, boolean cryoStyle) {
        if (boss.isOnFire()) {
            boss.clearFire();
        }
        int cx = Mth.floor(boss.getX());
        int cy = Mth.floor(boss.getY());
        int cz = Mth.floor(boss.getZ());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean quenched = false;
        for (int dx = -radiusXZ; dx <= radiusXZ; dx++) {
            for (int dz = -radiusXZ; dz <= radiusXZ; dz++) {
                for (int dy = -1; dy <= heightUp; dy++) {
                    pos.set(cx + dx, cy + dy, cz + dz);
                    BlockState state = sl.getBlockState(pos);
                    if (state.is(Blocks.LAVA)) {
                        boolean isSource = state.getFluidState().isSource();
                        sl.setBlock(pos, (isSource ? Blocks.OBSIDIAN : Blocks.COBBLESTONE).defaultBlockState(), 3);
                        sl.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 3, 0.25D, 0.15D, 0.25D, 0.03D);
                        sl.sendParticles(cryoStyle ? ParticleTypes.SNOWFLAKE : ParticleTypes.SPLASH,
                                pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 4, 0.3D, 0.2D, 0.3D, 0.04D);
                        quenched = true;
                    } else if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)) {
                        sl.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                        quenched = true;
                    } else if ((state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE))
                            && state.hasProperty(CampfireBlock.LIT) && state.getValue(CampfireBlock.LIT)) {
                        sl.setBlock(pos, state.setValue(CampfireBlock.LIT, false), 3);
                        quenched = true;
                    }
                }
            }
        }
        if (quenched) {
            sl.playSound(null, boss.getX(), boss.getY() + 1.0D, boss.getZ(),
                    SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 0.9F, cryoStyle ? 1.25F : 1.0F);
        }
    }

    /**
     * Applies Range Cap, Soft Per-Hit Cap, 1-second Rolling DPS Cap, and strict shared non-player mob-army cap.
     *
     * @param boss          the boss entity receiving damage
     * @param source        incoming damage source
     * @param rawAmount     damage after boss-specific resistances/multipliers
     * @param isVulnerable  true while stunned/paralyzed/core-broken (expands caps by 1.8x to reward mechanics)
     * @return capped damage to pass into {@code super.hurt(...)}
     */
    public float apply(LivingEntity boss, DamageSource source, float rawAmount, boolean isVulnerable) {
        if (rawAmount <= 0.0F) return 0.0F;
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return rawAmount; // Never block /kill or void
        }
        if (isEnvironmentalFireHazard(source)) {
            if (boss.isOnFire()) boss.clearFire();
            return 0.0F;
        }

        TeyvatBossesConfig cfg = TeyvatBossesConfig.get();

        // 0. Range Cap: full damage within arena, falloff -> immune beyond configured distance
        Entity attacker = source.getEntity();
        if (cfg.enableRangeCap && attacker != null && attacker != boss) {
            double dist = boss.distanceTo(attacker);
            double immuneDist = cfg.rangeCapImmuneDistance;
            double falloffStart = cfg.rangeCapFalloffStart;
            if (dist >= immuneDist) {
                if (!boss.level().isClientSide()) {
                    boss.level().playSound(null, boss.getX(), boss.getY() + 2.0D, boss.getZ(),
                            SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 0.85F, 1.35F);
                    long gt = boss.level().getGameTime();
                    if (attacker instanceof Player p && (lastRangeWarnTick == Long.MIN_VALUE || gt - lastRangeWarnTick >= 60L)) {
                        lastRangeWarnTick = gt;
                        p.displayClientMessage(
                                Component.translatable("message.velorise_teyvat_bosses.damage_cap.too_far", (int) immuneDist)
                                        .withStyle(ChatFormatting.GOLD),
                                true
                        );
                    }
                }
                return 0.0F;
            }
            if (dist > falloffStart) {
                float factor = (float) ((immuneDist - dist) / Math.max(1.0D, immuneDist - falloffStart));
                rawAmount *= Math.max(0.0F, Math.min(1.0F, factor));
            }
        }

        if (!cfg.enableDamageCap) {
            return rawAmount;
        }

        float maxHp = Math.max(20.0F, boss.getMaxHealth());
        long now = boss.level().getGameTime();
        if (windowStartTick == Long.MIN_VALUE || (now - windowStartTick) >= WINDOW_TICKS) {
            windowStartTick = now;
            playerDamageInWindow = 0.0F;
            mobDamageInWindow = 0.0F;
        }

        boolean isNonPlayerMob = (attacker instanceof LivingEntity && !(attacker instanceof Player));
        float vulnMult = isVulnerable ? 1.80F : 1.00F;

        if (isNonPlayerMob && cfg.enableAntiMobArmyCap) {
            // Anti-Iron-Golem / Mob-Army Cheese: non-player mobs cannot swarm-kill a Teyvat Boss
            float scaled = rawAmount * 0.30F;
            float mobPerHitCap = Math.min(4.5F, maxHp * 0.015F) * vulnMult;
            float cappedHit = Math.min(scaled, mobPerHitCap);

            // Shared 1-second mob-army DPS cap across all golems/mobs combined (3.5% Max HP/s)
            float mobDpsCap = Math.max(6.0F, maxHp * 0.035F) * vulnMult;
            float remaining = Math.max(0.0F, mobDpsCap - mobDamageInWindow);
            float finalDmg = Math.min(cappedHit, remaining);
            mobDamageInWindow += finalDmg;
            return finalDmg;
        }

        // Player / Environmental damage:
        // 1. Soft Per-Hit Cap: 100% up to 6% Max HP; excess compressed to 15%; hard ceiling 10% Max HP
        float softCap = maxHp * cfg.softPerHitCapRatio * vulnMult;
        float hardCap = maxHp * cfg.hardPerHitCapRatio * vulnMult;
        float cappedHit = rawAmount <= softCap
                ? rawAmount
                : Math.min(hardCap, softCap + (rawAmount - softCap) * 0.15F);

        // 2. Rolling 1-second DPS Cap: 15% Max HP/s (27% Max HP/s while stunned/paralyzed)
        float dpsCap = maxHp * cfg.dpsCapPerSecondRatio * vulnMult;
        float remaining = Math.max(0.0F, dpsCap - playerDamageInWindow);
        if (remaining <= 0.01F) {
            return 0.0F;
        }
        float finalDmg = Math.min(cappedHit, remaining);
        playerDamageInWindow += finalDmg;
        return finalDmg;
    }
}
