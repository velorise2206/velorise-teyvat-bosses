package com.velorise.teyvatbosses.registry;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Loader-agnostic holder for custom synthesized boss, vehicle, and combat sound effects.
 */
public final class TeyvatBossesSounds {
    public static final String[] BOSS_SFX_KEYS = {
            "sfx.goldflame_roar", "sfx.goldflame_heavy_wingbeat", "sfx.goldflame_vortex_charge",
            "sfx.goldflame_flame_dive_impact", "sfx.goldflame_feather_stake", "sfx.goldflame_shield_shatter",
            "sfx.hydro_water_surge", "sfx.hydro_spear_cast", "sfx.hydro_sword_water_slash",
            "sfx.hydro_sky_lance_impact", "sfx.hydro_absorb_swell",
            "sfx.thunder_electro_roar", "sfx.thunder_lock_on_chime", "sfx.thunder_lightning_wing_slash",
            "sfx.thunder_wall_crackle", "sfx.thunder_cage_pulse", "sfx.thunder_dive_thunderclap",
            "sfx.jadeplume_avian_roar", "sfx.jadeplume_heavy_stomp", "sfx.jadeplume_spore_burst",
            "sfx.jadeplume_rapid_peck_snap", "sfx.jadeplume_charge_rush", "sfx.jadeplume_collapse",
            "sfx.cryo_ice_crack", "sfx.cryo_root_whip", "sfx.cryo_frost_beam_hum",
            "sfx.cryo_ice_spike_shatter", "sfx.cryo_core_break",
            "sfx.anemo_cube_shift_chime", "sfx.anemo_gale_clap", "sfx.anemo_tornado_roar",
            "sfx.anemo_vacuum_pull", "sfx.anemo_crystal_shatter"
    };
    private static final Map<String, Supplier<SoundEvent>> DYNAMIC_SFX = new ConcurrentHashMap<>();
    private static Supplier<SoundEvent> mechEngineHum;
    private static Supplier<SoundEvent> mechLockonBeep;
    private static Supplier<SoundEvent> mechVisorSeal;
    private static Supplier<SoundEvent> mechServoWhir;
    private static Supplier<SoundEvent> mechJointCreak;
    private static Supplier<SoundEvent> mechMetalClank;
    private static Supplier<SoundEvent> mechHydraulicHiss;
    private static Supplier<SoundEvent> subPropellerHum;
    private static Supplier<SoundEvent> subSonarPing;
    private static Supplier<SoundEvent> subTorpedoLaunch;
    private static Supplier<SoundEvent> subBallastHiss;
    private static Supplier<SoundEvent> drillEngineIdle;
    private static Supplier<SoundEvent> drillBoreSpin;
    private static Supplier<SoundEvent> ruinGuardSpeech;
    private static Supplier<SoundEvent> ruinGuardPowerDown;
    private static Supplier<SoundEvent> primoRoar;
    private static Supplier<SoundEvent> primoStep;
    private static Supplier<SoundEvent> primoClawSwipe;
    private static Supplier<SoundEvent> primoSlam;
    private static Supplier<SoundEvent> primoBurrow;
    private static Supplier<SoundEvent> primoEmerge;
    private static Supplier<SoundEvent> primoShowerCharge;
    private static Supplier<SoundEvent> primoShowerBlast;
    private static Supplier<SoundEvent> primoShieldReflect;
    private static Supplier<SoundEvent> primoDeath;
    private static Supplier<SoundEvent> hydroHammerWhirlWindup;
    private static Supplier<SoundEvent> hydroHammerWhirlSlash;
    private static Supplier<SoundEvent> hydroHammerSlam;

    private TeyvatBossesSounds() {}

    public static void bind(
            Supplier<SoundEvent> engineHumSupplier,
            Supplier<SoundEvent> lockonBeepSupplier,
            Supplier<SoundEvent> visorSealSupplier,
            Supplier<SoundEvent> servoWhirSupplier,
            Supplier<SoundEvent> jointCreakSupplier,
            Supplier<SoundEvent> metalClankSupplier,
            Supplier<SoundEvent> hydraulicHissSupplier,
            Supplier<SoundEvent> subPropellerHumSupplier,
            Supplier<SoundEvent> subSonarPingSupplier,
            Supplier<SoundEvent> subTorpedoLaunchSupplier,
            Supplier<SoundEvent> subBallastHissSupplier,
            Supplier<SoundEvent> drillEngineIdleSupplier,
            Supplier<SoundEvent> drillBoreSpinSupplier,
            Supplier<SoundEvent> ruinGuardSpeechSupplier,
            Supplier<SoundEvent> ruinGuardPowerDownSupplier,
            Supplier<SoundEvent> primoRoarSupplier,
            Supplier<SoundEvent> primoStepSupplier,
            Supplier<SoundEvent> primoClawSwipeSupplier,
            Supplier<SoundEvent> primoSlamSupplier,
            Supplier<SoundEvent> primoBurrowSupplier,
            Supplier<SoundEvent> primoEmergeSupplier,
            Supplier<SoundEvent> primoShowerChargeSupplier,
            Supplier<SoundEvent> primoShowerBlastSupplier,
            Supplier<SoundEvent> primoShieldReflectSupplier,
            Supplier<SoundEvent> primoDeathSupplier
    ) {
        mechEngineHum = engineHumSupplier;
        mechLockonBeep = lockonBeepSupplier;
        mechVisorSeal = visorSealSupplier;
        mechServoWhir = servoWhirSupplier;
        mechJointCreak = jointCreakSupplier;
        mechMetalClank = metalClankSupplier;
        mechHydraulicHiss = hydraulicHissSupplier;
        subPropellerHum = subPropellerHumSupplier;
        subSonarPing = subSonarPingSupplier;
        subTorpedoLaunch = subTorpedoLaunchSupplier;
        subBallastHiss = subBallastHissSupplier;
        drillEngineIdle = drillEngineIdleSupplier;
        drillBoreSpin = drillBoreSpinSupplier;
        ruinGuardSpeech = ruinGuardSpeechSupplier;
        ruinGuardPowerDown = ruinGuardPowerDownSupplier;
        primoRoar = primoRoarSupplier;
        primoStep = primoStepSupplier;
        primoClawSwipe = primoClawSwipeSupplier;
        primoSlam = primoSlamSupplier;
        primoBurrow = primoBurrowSupplier;
        primoEmerge = primoEmergeSupplier;
        primoShowerCharge = primoShowerChargeSupplier;
        primoShowerBlast = primoShowerBlastSupplier;
        primoShieldReflect = primoShieldReflectSupplier;
        primoDeath = primoDeathSupplier;
    }

    public static SoundEvent mechEngineHum() { return mechEngineHum != null ? mechEngineHum.get() : null; }
    public static SoundEvent mechLockonBeep() { return mechLockonBeep != null ? mechLockonBeep.get() : null; }
    public static SoundEvent mechVisorSeal() { return mechVisorSeal != null ? mechVisorSeal.get() : null; }
    public static SoundEvent mechServoWhir() { return mechServoWhir != null ? mechServoWhir.get() : null; }
    public static SoundEvent mechJointCreak() { return mechJointCreak != null ? mechJointCreak.get() : null; }
    public static SoundEvent mechMetalClank() { return mechMetalClank != null ? mechMetalClank.get() : null; }
    public static SoundEvent mechHydraulicHiss() { return mechHydraulicHiss != null ? mechHydraulicHiss.get() : null; }
    public static SoundEvent subPropellerHum() { return subPropellerHum != null ? subPropellerHum.get() : null; }
    public static SoundEvent subSonarPing() { return subSonarPing != null ? subSonarPing.get() : null; }
    public static SoundEvent subTorpedoLaunch() { return subTorpedoLaunch != null ? subTorpedoLaunch.get() : null; }
    public static SoundEvent subBallastHiss() { return subBallastHiss != null ? subBallastHiss.get() : null; }
    public static SoundEvent drillEngineIdle() { return drillEngineIdle != null ? drillEngineIdle.get() : null; }
    public static SoundEvent drillBoreSpin() { return drillBoreSpin != null ? drillBoreSpin.get() : null; }
    public static SoundEvent ruinGuardSpeech() { return ruinGuardSpeech != null ? ruinGuardSpeech.get() : null; }
    public static SoundEvent ruinGuardPowerDown() { return ruinGuardPowerDown != null ? ruinGuardPowerDown.get() : null; }
    public static SoundEvent primoRoar() { return primoRoar != null ? primoRoar.get() : null; }
    public static SoundEvent primoStep() { return primoStep != null ? primoStep.get() : null; }
    public static SoundEvent primoClawSwipe() { return primoClawSwipe != null ? primoClawSwipe.get() : null; }
    public static SoundEvent primoSlam() { return primoSlam != null ? primoSlam.get() : null; }
    public static SoundEvent primoBurrow() { return primoBurrow != null ? primoBurrow.get() : null; }
    public static SoundEvent primoEmerge() { return primoEmerge != null ? primoEmerge.get() : null; }
    public static SoundEvent primoShowerCharge() { return primoShowerCharge != null ? primoShowerCharge.get() : null; }
    public static SoundEvent primoShowerBlast() { return primoShowerBlast != null ? primoShowerBlast.get() : null; }
    public static SoundEvent primoShieldReflect() { return primoShieldReflect != null ? primoShieldReflect.get() : null; }
    public static SoundEvent primoDeath() { return primoDeath != null ? primoDeath.get() : null; }

    public static void bindHydro(
            Supplier<SoundEvent> windupSupplier,
            Supplier<SoundEvent> slashSupplier,
            Supplier<SoundEvent> slamSupplier
    ) {
        hydroHammerWhirlWindup = windupSupplier;
        hydroHammerWhirlSlash = slashSupplier;
        hydroHammerSlam = slamSupplier;
    }

    public static SoundEvent hydroHammerWhirlWindup() { return hydroHammerWhirlWindup != null ? hydroHammerWhirlWindup.get() : null; }
    public static SoundEvent hydroHammerWhirlSlash() { return hydroHammerWhirlSlash != null ? hydroHammerWhirlSlash.get() : null; }
    public static SoundEvent hydroHammerSlam() { return hydroHammerSlam != null ? hydroHammerSlam.get() : null; }

    public static void registerDynamic(String key, Supplier<SoundEvent> supplier) {
        DYNAMIC_SFX.put(key, supplier);
    }

    public static SoundEvent getDynamic(String key) {
        Supplier<SoundEvent> s = DYNAMIC_SFX.get(key);
        return s != null ? s.get() : null;
    }

    public static SoundEvent getOr(String key, SoundEvent fallback) {
        SoundEvent ev = getDynamic(key);
        return ev != null ? ev : fallback;
    }

    public static float varyPitch(Level level, float basePitch) {
        return basePitch * (0.93F + level.getRandom().nextFloat() * 0.14F);
    }

    public static SoundEvent goldflameRoar() { return getDynamic("sfx.goldflame_roar"); }
    public static SoundEvent goldflameHeavyWingbeat() { return getDynamic("sfx.goldflame_heavy_wingbeat"); }
    public static SoundEvent goldflameVortexCharge() { return getDynamic("sfx.goldflame_vortex_charge"); }
    public static SoundEvent goldflameFlameDiveImpact() { return getDynamic("sfx.goldflame_flame_dive_impact"); }
    public static SoundEvent goldflameFeatherStake() { return getDynamic("sfx.goldflame_feather_stake"); }
    public static SoundEvent goldflameShieldShatter() { return getDynamic("sfx.goldflame_shield_shatter"); }

    public static SoundEvent hydroWaterSurge() { return getDynamic("sfx.hydro_water_surge"); }
    public static SoundEvent hydroSpearCast() { return getDynamic("sfx.hydro_spear_cast"); }
    public static SoundEvent hydroSwordWaterSlash() { return getDynamic("sfx.hydro_sword_water_slash"); }
    public static SoundEvent hydroSkyLanceImpact() { return getDynamic("sfx.hydro_sky_lance_impact"); }
    public static SoundEvent hydroAbsorbSwell() { return getDynamic("sfx.hydro_absorb_swell"); }

    public static SoundEvent thunderElectroRoar() { return getDynamic("sfx.thunder_electro_roar"); }
    public static SoundEvent thunderLockOnChime() { return getDynamic("sfx.thunder_lock_on_chime"); }
    public static SoundEvent thunderLightningWingSlash() { return getDynamic("sfx.thunder_lightning_wing_slash"); }
    public static SoundEvent thunderWallCrackle() { return getDynamic("sfx.thunder_wall_crackle"); }
    public static SoundEvent thunderCagePulse() { return getDynamic("sfx.thunder_cage_pulse"); }
    public static SoundEvent thunderDiveThunderclap() { return getDynamic("sfx.thunder_dive_thunderclap"); }

    public static SoundEvent jadeplumeAvianRoar() { return getDynamic("sfx.jadeplume_avian_roar"); }
    public static SoundEvent jadeplumeHeavyStomp() { return getDynamic("sfx.jadeplume_heavy_stomp"); }
    public static SoundEvent jadeplumeSporeBurst() { return getDynamic("sfx.jadeplume_spore_burst"); }
    public static SoundEvent jadeplumeRapidPeckSnap() { return getDynamic("sfx.jadeplume_rapid_peck_snap"); }
    public static SoundEvent jadeplumeChargeRush() { return getDynamic("sfx.jadeplume_charge_rush"); }
    public static SoundEvent jadeplumeCollapse() { return getDynamic("sfx.jadeplume_collapse"); }

    public static SoundEvent cryoIceCrack() { return getDynamic("sfx.cryo_ice_crack"); }
    public static SoundEvent cryoRootWhip() { return getDynamic("sfx.cryo_root_whip"); }
    public static SoundEvent cryoFrostBeamHum() { return getDynamic("sfx.cryo_frost_beam_hum"); }
    public static SoundEvent cryoIceSpikeShatter() { return getDynamic("sfx.cryo_ice_spike_shatter"); }
    public static SoundEvent cryoCoreBreak() { return getDynamic("sfx.cryo_core_break"); }

    public static SoundEvent anemoCubeShiftChime() { return getDynamic("sfx.anemo_cube_shift_chime"); }
    public static SoundEvent anemoGaleClap() { return getDynamic("sfx.anemo_gale_clap"); }
    public static SoundEvent anemoTornadoRoar() { return getDynamic("sfx.anemo_tornado_roar"); }
    public static SoundEvent anemoVacuumPull() { return getDynamic("sfx.anemo_vacuum_pull"); }
    public static SoundEvent anemoCrystalShatter() { return getDynamic("sfx.anemo_crystal_shatter"); }
}
