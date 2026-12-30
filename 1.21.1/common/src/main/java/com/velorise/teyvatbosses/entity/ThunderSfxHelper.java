package com.velorise.teyvatbosses.entity;

import com.velorise.teyvatbosses.registry.TeyvatBossesSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

/**
 * Custom Electro boss SFX palette for Boss #8 Thunder Manifestation and its 4 Electro summons.
 * Leads every action with bespoke synthesized OGG SFX plus pitch variation and subtle thunder layering.
 */
public final class ThunderSfxHelper {
    private ThunderSfxHelper() {}

    private static void play(Level level, double x, double y, double z, SoundEvent sound, float vol, float pitch) {
        level.playSound(null, x, y, z, sound, SoundSource.HOSTILE, vol, pitch);
    }

    private static void playSfx(Level level, double x, double y, double z, String key, SoundEvent fallback, float vol, float pitch) {
        play(level, x, y, z, TeyvatBossesSounds.getOr(key, fallback), vol, TeyvatBossesSounds.varyPitch(level, pitch));
    }

    public static void playWakeUpCharge(Level level, double x, double y, double z) {
        play(level, x, y, z, SoundEvents.BEACON_ACTIVATE, 1.25F, 0.78F);
        play(level, x, y, z, SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.95F, 0.92F);
    }

    public static void playWakeUpStrike(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_dive_thunderclap", SoundEvents.LIGHTNING_BOLT_THUNDER, 2.0F, 0.90F);
        play(level, x, y, z, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.0F, 0.96F);
    }

    public static void playWakeUpRoar(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_electro_roar", SoundEvents.TRIDENT_THUNDER.value(), 1.85F, 0.96F);
    }

    public static void playBlink(Level level, double x, double y, double z) {
        play(level, x, y, z, SoundEvents.ENDERMAN_TELEPORT, 1.05F, 1.25F);
        play(level, x, y, z, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, 0.75F, 1.35F);
    }

    public static void playProbesDeploy(Level level, double x, double y, double z) {
        play(level, x, y, z, SoundEvents.TRIDENT_HIT_GROUND, 1.35F, 0.85F);
        play(level, x, y, z, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 0.95F, 0.88F);
    }

    public static void playProbeActivateCharge(Level level, double x, double y, double z) {
        play(level, x, y, z, SoundEvents.WARDEN_SONIC_CHARGE, 0.95F, 1.25F);
    }

    public static void playProbeActivateBurst(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_cage_pulse", SoundEvents.LIGHTNING_BOLT_IMPACT, 1.65F, 1.02F);
        play(level, x, y, z, SoundEvents.TRIDENT_THUNDER.value(), 0.70F, 1.12F);
    }

    public static void playGroundRepulseWindup(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_lock_on_chime", SoundEvents.WARDEN_SONIC_CHARGE, 1.20F, 1.08F);
    }

    public static void playGroundRepulse(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_cage_pulse", SoundEvents.WARDEN_SONIC_BOOM, 1.85F, 0.92F);
        playSfx(level, x, y, z, "sfx.thunder_wall_crackle", SoundEvents.LIGHTNING_BOLT_IMPACT, 1.20F, 1.08F);
    }

    public static void playLockOnCharge(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_lock_on_chime", SoundEvents.WARDEN_SONIC_CHARGE, 1.55F, 0.98F);
    }

    public static void playLockOnRoar(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_electro_roar", SoundEvents.LIGHTNING_BOLT_THUNDER, 2.0F, 0.96F);
        play(level, x, y, z, SoundEvents.WARDEN_SONIC_BOOM, 0.55F, 0.76F);
    }

    public static void playSlicingStormWindup(Level level, double x, double y, double z) {
        play(level, x, y, z, SoundEvents.TRIDENT_RIPTIDE_2.value(), 1.35F, 1.12F);
        play(level, x, y, z, SoundEvents.PHANTOM_SWOOP, 1.30F, 0.85F);
        play(level, x, y, z, SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.05F, 1.18F);
    }

    public static void playSlicingStormHit(Level level, double x, double y, double z, int hitIdx) {
        playSfx(level, x, y, z, "sfx.thunder_lightning_wing_slash", SoundEvents.PLAYER_ATTACK_SWEEP, 1.85F, 0.95F + hitIdx * 0.08F);
        play(level, x, y, z, SoundEvents.TRIDENT_THUNDER.value(), 0.70F, 1.18F + hitIdx * 0.08F);
    }

    public static void playWingslashWindup(Level level, double x, double y, double z) {
        play(level, x, y, z, SoundEvents.PHANTOM_SWOOP, 1.35F, 0.88F);
        play(level, x, y, z, SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.00F, 1.22F);
    }

    public static void playWingslash(Level level, double x, double y, double z, boolean isRight) {
        playSfx(level, x, y, z, "sfx.thunder_lightning_wing_slash", SoundEvents.PLAYER_ATTACK_SWEEP, 1.85F, isRight ? 1.04F : 0.94F);
        play(level, x, y, z, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.75F, 1.15F);
    }

    public static void playPlumeLaunch(Level level, double x, double y, double z, int idx) {
        play(level, x, y, z, SoundEvents.TRIDENT_THROW.value(), 0.88F, 1.15F + idx * 0.04F);
        play(level, x, y, z, SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.55F, 1.45F + idx * 0.04F);
    }

    public static void playPlumeImpact(Level level, double x, double y, double z) {
        play(level, x, y, z, SoundEvents.TRIDENT_HIT, 0.85F, 1.22F);
        play(level, x, y, z, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.42F, 1.60F);
    }

    public static void playWallsSummon(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_wall_crackle", SoundEvents.BEACON_ACTIVATE, 1.55F, 0.96F);
    }

    public static void playWallCollide(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_wall_crackle", SoundEvents.LIGHTNING_BOLT_IMPACT, 1.65F, 1.10F);
        play(level, x, y, z, SoundEvents.WARDEN_SONIC_BOOM, 0.45F, 0.88F);
    }

    public static void playCageCast(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_cage_pulse", SoundEvents.BEACON_ACTIVATE, 1.50F, 1.05F);
    }

    public static void playCagePulse(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_cage_pulse", SoundEvents.RESPAWN_ANCHOR_AMBIENT, 1.15F, 0.96F);
    }

    public static void playDiveLock(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_lock_on_chime", SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.25F, 1.12F);
    }

    public static void playDiveLaunch(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_dive_thunderclap", SoundEvents.TRIDENT_RIPTIDE_3.value(), 1.85F, 0.96F);
    }

    public static void playDiveCometArc(Level level, double x, double y, double z) {
        play(level, x, y, z, SoundEvents.ENDERMAN_TELEPORT, 0.90F, 1.15F);
        play(level, x, y, z, SoundEvents.PHANTOM_FLAP, 1.10F, 0.78F);
    }

    public static void playTorrentialLock(Level level, double x, double y, double z, int idx) {
        playSfx(level, x, y, z, "sfx.thunder_lock_on_chime", SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.05F, 0.92F + idx * 0.05F);
    }

    public static void playTorrentialStrike(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_dive_thunderclap", SoundEvents.LIGHTNING_BOLT_IMPACT, 1.75F, 1.04F);
    }

    public static void playProbeCharge(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_lock_on_chime", SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.95F, 0.88F);
    }

    public static void playProbeDetonate(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_dive_thunderclap", SoundEvents.LIGHTNING_BOLT_IMPACT, 1.40F, 1.16F);
    }

    public static void playDeathStart(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_electro_roar", SoundEvents.WITHER_DEATH, 1.85F, 0.74F);
    }

    public static void playDeathShatter(Level level, double x, double y, double z) {
        playSfx(level, x, y, z, "sfx.thunder_dive_thunderclap", SoundEvents.WARDEN_SONIC_BOOM, 2.0F, 0.76F);
        play(level, x, y, z, SoundEvents.GLASS_BREAK, 0.85F, 0.72F);
    }
}
