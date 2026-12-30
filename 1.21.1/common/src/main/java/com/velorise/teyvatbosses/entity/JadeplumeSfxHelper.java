package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.registry.TeyvatBossesSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

/**
 * Custom SFX palette for Boss #7 Jadeplume Terrorshroom and its spore projectiles.
 * Leads every action with bespoke synthesized OGG SFX with natural pitch variation.
 */
public final class JadeplumeSfxHelper {
    private JadeplumeSfxHelper() {}

    private static void play(Level level, double x, double y, double z, SoundEvent sound, SoundSource src, float vol, float pitch) {
        level.playSound(null, x, y, z, sound, src, vol, pitch);
    }

    private static void playSfx(Level level, double x, double y, double z, String key, SoundEvent fallback, float vol, float pitch) {
        play(level, x, y, z, TeyvatBossesSounds.getOr(key, fallback), SoundSource.HOSTILE, vol, TeyvatBossesSounds.varyPitch(level, pitch));
    }

    public static void playFootstep(Level level, double x, double y, double z, boolean heavy) {
        playSfx(level, x, y, z, "sfx.jadeplume_heavy_stomp", SoundEvents.IRON_GOLEM_STEP, heavy ? 1.45F : 0.90F, heavy ? 0.92F : 1.08F);
        play(level, x, y, z, SoundEvents.MOSS_STEP, SoundSource.HOSTILE, heavy ? 0.90F : 0.70F, heavy ? 0.80F : 0.90F);
    }

    public static void playSpawnRoarWindup(Level level, double x, double y, double z) {
        play(level, x, y + 1.8D, z, SoundEvents.PHANTOM_FLAP, SoundSource.HOSTILE, 1.05F, 0.72F);
        play(level, x, y + 1.8D, z, SoundEvents.AZALEA_LEAVES_STEP, SoundSource.HOSTILE, 1.25F, 0.85F);
    }

    public static void playSpawnRoar(Level level, double x, double y, double z) {
        playSfx(level, x, y + 2.2D, z, "sfx.jadeplume_avian_roar", SoundEvents.PHANTOM_AMBIENT, 1.85F, 0.96F);
        play(level, x, y + 2.0D, z, SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.HOSTILE, 0.95F, 0.90F);
    }

    public static void playActivatedRoarCharge(Level level, double x, double y, double z) {
        play(level, x, y + 2.0D, z, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 1.05F, 1.22F);
        play(level, x, y + 2.0D, z, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, 0.85F, 1.28F);
    }

    public static void playActivatedRoar(Level level, double x, double y, double z) {
        playSfx(level, x, y + 2.2D, z, "sfx.jadeplume_avian_roar", SoundEvents.PHANTOM_AMBIENT, 2.0F, 1.08F);
        play(level, x, y + 2.0D, z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 0.60F, 1.68F);
    }

    public static void playTailWhipWindup(Level level, double x, double y, double z) {
        play(level, x, y + 1.5D, z, SoundEvents.PHANTOM_FLAP, SoundSource.HOSTILE, 1.15F, 0.88F);
        play(level, x, y + 1.5D, z, SoundEvents.AZALEA_LEAVES_STEP, SoundSource.HOSTILE, 1.25F, 1.08F);
    }

    public static void playTailWhipSlash(Level level, double x, double y, double z) {
        playSfx(level, x, y + 1.5D, z, "sfx.jadeplume_rapid_peck_snap", SoundEvents.PLAYER_ATTACK_SWEEP, 1.65F, 0.82F);
        play(level, x, y + 1.5D, z, SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.HOSTILE, 1.05F, 0.92F);
    }

    public static void playBeakCleaveWindup(Level level, double x, double y, double z, float pitchBoost) {
        play(level, x, y + 1.5D, z, SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 1.05F, 1.12F + pitchBoost);
        play(level, x, y + 1.5D, z, SoundEvents.AZALEA_LEAVES_STEP, SoundSource.HOSTILE, 1.00F, 1.18F + pitchBoost);
    }

    public static void playBeakCleaveImpact(Level level, double x, double y, double z, float pitchBoost) {
        playSfx(level, x, y + 1.2D, z, "sfx.jadeplume_rapid_peck_snap", SoundEvents.PHANTOM_BITE, 1.75F, 1.00F + pitchBoost);
        play(level, x, y + 0.2D, z, SoundEvents.MOSS_BREAK, SoundSource.HOSTILE, 0.85F, 0.85F);
    }

    public static void playLeapTakeoff(Level level, double x, double y, double z) {
        play(level, x, y + 0.6D, z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 1.35F, 1.18F);
        play(level, x, y + 0.6D, z, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 0.95F, 0.95F);
        play(level, x, y + 0.2D, z, SoundEvents.MOSS_BREAK, SoundSource.HOSTILE, 1.25F, 0.82F);
    }

    public static void playLeapSlamImpact(Level level, double x, double y, double z) {
        playSfx(level, x, y + 0.2D, z, "sfx.jadeplume_heavy_stomp", SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.78F);
        playSfx(level, x, y + 0.4D, z, "sfx.jadeplume_spore_burst", SoundEvents.MOSS_BREAK, 1.25F, 0.92F);
    }

    public static void playBarrageWhipLaunch(Level level, double x, double y, double z, int volleyIdx) {
        playSfx(level, x, y + 2.2D, z, "sfx.jadeplume_spore_burst", SoundEvents.BREEZE_SHOOT, 1.45F, 1.04F + volleyIdx * 0.06F);
    }

    public static void playSporeCloudChargeTick(Level level, double x, double y, double z, float progress) {
        play(level, x, y + 1.4D, z, SoundEvents.AZALEA_LEAVES_STEP, SoundSource.HOSTILE, 0.70F + progress * 0.35F, 0.80F + progress * 0.45F);
        play(level, x, y + 1.4D, z, SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 0.42F + progress * 0.30F, 0.95F + progress * 0.55F);
    }

    public static void playSporeCloudRoar(Level level, double x, double y, double z) {
        playSfx(level, x, y + 2.2D, z, "sfx.jadeplume_avian_roar", SoundEvents.PHANTOM_AMBIENT, 1.85F, 1.04F);
    }

    public static void playSporeCloudPulse(Level level, double x, double y, double z, int waveIdx) {
        playSfx(level, x, y + 1.2D, z, "sfx.jadeplume_spore_burst", SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.85F, 0.88F + waveIdx * 0.09F);
    }

    public static void playFeatherCocoonCharge(Level level, double x, double y, double z, float progress) {
        play(level, x, y + 1.8D, z, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 0.65F + progress * 0.35F, 1.05F + progress * 0.45F);
        play(level, x, y + 1.8D, z, SoundEvents.AZALEA_LEAVES_STEP, SoundSource.HOSTILE, 0.85F, 0.90F + progress * 0.35F);
    }

    public static void playFeatherSnapOpen(Level level, double x, double y, double z) {
        playSfx(level, x, y + 2.2D, z, "sfx.jadeplume_avian_roar", SoundEvents.PHANTOM_AMBIENT, 1.90F, 1.02F);
        playSfx(level, x, y + 1.8D, z, "sfx.jadeplume_spore_burst", SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.40F, 0.96F);
    }

    public static void playFeatherOrbVolley(Level level, double x, double y, double z, int volleyIdx) {
        playSfx(level, x, y + 1.8D, z, "sfx.jadeplume_spore_burst", SoundEvents.BREEZE_SHOOT, 1.15F, 1.06F + Math.min(0.28F, volleyIdx * 0.025F));
    }

    public static void playChargePrepareScrape(Level level, double x, double y, double z, boolean second) {
        play(level, x, y + 0.2D, z, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, second ? 1.25F : 1.05F, second ? 0.92F : 0.80F);
        if (second) {
            playSfx(level, x, y + 1.6D, z, "sfx.jadeplume_avian_roar", SoundEvents.ENDER_DRAGON_GROWL, 1.60F, 0.92F);
        }
    }

    public static void playChargeLaunch(Level level, double x, double y, double z) {
        playSfx(level, x, y + 1.2D, z, "sfx.jadeplume_charge_rush", SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.85F, 0.98F);
    }

    public static void playChargeHitImpact(Level level, double x, double y, double z) {
        playSfx(level, x, y + 1.0D, z, "sfx.jadeplume_heavy_stomp", SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.75F, 1.05F);
    }

    public static void playChargeSkidBrake(Level level, double x, double y, double z) {
        playSfx(level, x, y + 0.2D, z, "sfx.jadeplume_charge_rush", SoundEvents.ROOTED_DIRT_BREAK, 1.45F, 0.80F);
    }

    public static void playScorchedIgnition(Level level, double x, double y, double z) {
        play(level, x, y + 1.6D, z, SoundEvents.BLAZE_HURT, SoundSource.HOSTILE, 1.35F, 1.18F);
        play(level, x, y + 1.6D, z, SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 1.20F, 1.05F);
        play(level, x, y + 1.6D, z, SoundEvents.PHANTOM_HURT, SoundSource.HOSTILE, 1.15F, 0.92F);
    }

    public static void playScorchedPodFling(Level level, double x, double y, double z, int idx) {
        play(level, x, y + 1.6D, z, SoundEvents.BREEZE_SHOOT, SoundSource.HOSTILE, 1.10F, 0.88F + idx * 0.08F);
        play(level, x, y + 1.6D, z, SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.85F, 1.12F + idx * 0.06F);
    }

    public static void playExhaustedCollapse(Level level, double x, double y, double z) {
        playSfx(level, x, y + 1.2D, z, "sfx.jadeplume_collapse", SoundEvents.PHANTOM_HURT, 1.85F, 0.98F);
    }

    public static void playExhaustedWakeUp(Level level, double x, double y, double z) {
        play(level, x, y + 1.4D, z, SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.HOSTILE, 1.40F, 1.15F);
        play(level, x, y + 1.4D, z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 1.20F, 1.22F);
        play(level, x, y + 1.4D, z, SoundEvents.PHANTOM_AMBIENT, SoundSource.HOSTILE, 1.05F, 1.32F);
    }

    public static void playSubdueTame(Level level, double x, double y, double z, boolean tamed) {
        play(level, x, y + 1.4D, z, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 1.20F, tamed ? 1.35F : 1.10F);
        play(level, x, y + 1.4D, z, SoundEvents.AZALEA_LEAVES_PLACE, SoundSource.NEUTRAL, 1.15F, tamed ? 1.20F : 0.95F);
    }

    public static void playDeathStart(Level level, double x, double y, double z) {
        playSfx(level, x, y + 1.6D, z, "sfx.jadeplume_collapse", SoundEvents.PHANTOM_DEATH, 1.95F, 0.88F);
    }

    public static void playDeathCollapse(Level level, double x, double y, double z) {
        playSfx(level, x, y + 0.4D, z, "sfx.jadeplume_heavy_stomp", SoundEvents.GENERIC_EXPLODE.value(), 1.85F, 0.72F);
        playSfx(level, x, y + 0.6D, z, "sfx.jadeplume_spore_burst", SoundEvents.AZALEA_LEAVES_BREAK, 1.45F, 0.84F);
    }

    public static void playSporeImpact(Level level, double x, double y, double z, boolean scorched, boolean leafDart) {
        if (scorched) {
            play(level, x, y, z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.85F, 1.10F);
            play(level, x, y, z, SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.78F, 1.15F);
        } else {
            playSfx(level, x, y, z, "sfx.jadeplume_spore_burst", SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), leafDart ? 0.95F : 1.10F, leafDart ? 1.22F : 1.05F);
        }
    }

    public static void playOrbitalSpearDive(Level level, double x, double y, double z) {
        play(level, x, y, z, SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 0.95F, 1.55F);
        play(level, x, y, z, SoundEvents.BREEZE_SHOOT, SoundSource.HOSTILE, 0.85F, 1.42F);
        play(level, x, y, z, SoundEvents.ARROW_SHOOT, SoundSource.HOSTILE, 0.80F, 0.75F);
    }

    public static void playSporePodPlant(Level level, double x, double y, double z) {
        play(level, x, y + 0.2D, z, SoundEvents.MOSS_PLACE, SoundSource.HOSTILE, 1.15F, 0.82F);
        play(level, x, y + 0.2D, z, SoundEvents.AZALEA_LEAVES_STEP, SoundSource.HOSTILE, 1.05F, 0.92F);
        play(level, x, y + 0.2D, z, SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.45F, 1.25F);
    }

    public static void playSporePodDestroyed(Level level, double x, double y, double z) {
        play(level, x, y + 0.3D, z, SoundEvents.MOSS_BREAK, SoundSource.NEUTRAL, 1.25F, 1.22F);
        play(level, x, y + 0.3D, z, SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.NEUTRAL, 1.20F, 1.18F);
        play(level, x, y + 0.3D, z, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.65F, 1.35F);
    }

    public static void playMajesticFissureCrack(Level level, double x, double y, double z) {
        playSfx(level, x, y + 0.2D, z, "sfx.jadeplume_heavy_stomp", SoundEvents.ROOTED_DIRT_BREAK, 1.55F, 0.86F);
        play(level, x, y + 0.2D, z, SoundEvents.BAMBOO_WOOD_BREAK, SoundSource.HOSTILE, 0.95F, 0.70F);
    }
}
