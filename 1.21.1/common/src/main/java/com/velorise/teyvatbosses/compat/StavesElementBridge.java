package com.velorise.teyvatbosses.compat;

import com.velorise.teyvatbosses.config.TeyvatBossesConfig;

import com.velorise.teyvatbosses.TeyvatBossesConstants;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Locale;

/**
 * Reflection-based soft integration with Velorise's Staves ({@code VeloriseElementAPI} &
 * {@code VeloriseElementEvents}). Keeps {@code velorise_teyvat_bosses} compiling cleanly
 * without requiring a hard compile-time JAR while activating full EGT shields, innate auras,
 * elemental reactions, and aura-hit monitoring automatically whenever Velorise's Staves is loaded.
 */
public final class StavesElementBridge {

    @FunctionalInterface
    public interface ShieldBreakCallback {
        void onShieldBroken(ServerLevel level, LivingEntity target, @Nullable LivingEntity attacker, String shieldElement, @Nullable String breakerElement);
    }

    @FunctionalInterface
    public interface PreAuraCallback {
        /** @return false to cancel the elemental application, true to allow it. */
        boolean onPreApplyAura(ServerLevel level, LivingEntity target, @Nullable LivingEntity attacker, String element, float gaugeUnits);
    }

    private static boolean initialized = false;
    private static boolean available = false;

    private static Class<?> clsApi;
    private static Class<?> clsEvents;
    private static Class<?> clsElement;
    private static Class<?> clsIcdPolicy;

    private static Method mParseElement;
    private static Method mApplyAura5;
    private static Method mDealElementalDamage;
    private static Method mSetInnateElement;
    private static Method mClearInnateElement;
    private static Method mGetInnateElement;
    private static Method mIsOmniInnate;
    private static Method mSetShield5;
    private static Method mClearShield;
    private static Method mHasShield;
    private static Method mGetShieldElement;
    private static Method mGetShieldProgress;
    private static Method mGetRemainingShieldUnits;
    private static Method mClearAuras;
    private static Method mHasAura;
    private static Method mGetAuraUnits;
    private static Method mGetAuraElement;
    private static Method mRegisterShieldBreak;
    private static Method mRegisterPreAura;
    private static Method mProcessIncomingShield;
    private static Method mSwordGetImbuedKey;
    private static Method mSwordHasFireAspect;
    private static Method mSwordIsNonPyroImbued;
    private static Method mGetEffectiveAttackStrengthScale;
    private static Method mChooseBestElementForTarget;
    private static Method mApplyPyroEnvironment;
    private static Method mDrawElectricArc;

    private StavesElementBridge() {}

    public static synchronized boolean isAvailable() {
        if (!initialized) {
            initialized = true;
            try {
                clsApi = Class.forName("com.velorise.staves.api.VeloriseElementAPI");
                clsEvents = Class.forName("com.velorise.staves.api.VeloriseElementEvents");
                clsElement = Class.forName("com.velorise.staves.element.Element");
                clsIcdPolicy = Class.forName("com.velorise.staves.api.IcdPolicy");

                mParseElement = clsApi.getMethod("parseElement", String.class);
                try {
                    mApplyAura5 = clsApi.getMethod(
                            "applyAura",
                            LivingEntity.class, clsElement, float.class, LivingEntity.class, clsIcdPolicy
                    );
                } catch (NoSuchMethodException ignored) {
                    mApplyAura5 = null;
                }
                mDealElementalDamage = clsApi.getMethod(
                        "dealElementalDamage",
                        LivingEntity.class, LivingEntity.class, clsElement, float.class, float.class, clsIcdPolicy
                );
                mSetInnateElement = clsApi.getMethod("setInnateElement", LivingEntity.class, clsElement);
                mClearInnateElement = clsApi.getMethod("clearInnateElement", LivingEntity.class);
                try {
                    mGetInnateElement = clsApi.getMethod("getInnateElement", LivingEntity.class);
                } catch (NoSuchMethodException ignored) {
                    mGetInnateElement = null;
                }
                try {
                    mIsOmniInnate = clsApi.getMethod("isOmniInnate", LivingEntity.class);
                } catch (NoSuchMethodException ignored) {
                    mIsOmniInnate = null;
                }
                mSetShield5 = clsApi.getMethod(
                        "setElementalShield",
                        LivingEntity.class, clsElement, float.class, boolean.class, float.class
                );
                mClearShield = clsApi.getMethod("clearElementalShield", LivingEntity.class);
                mHasShield = clsApi.getMethod("hasElementalShield", LivingEntity.class);
                try {
                    mGetShieldElement = clsApi.getMethod("getShieldElement", LivingEntity.class);
                } catch (NoSuchMethodException ignored) {
                    mGetShieldElement = null;
                }
                mGetShieldProgress = clsApi.getMethod("getShieldProgress", LivingEntity.class);
                try {
                    mGetRemainingShieldUnits = clsApi.getMethod("getRemainingShieldUnits", LivingEntity.class);
                } catch (NoSuchMethodException ignored) {
                    mGetRemainingShieldUnits = null;
                }
                try {
                    mClearAuras = clsApi.getMethod("clearAuras", LivingEntity.class);
                } catch (NoSuchMethodException ignored) {
                    mClearAuras = null;
                }
                try {
                    mHasAura = clsApi.getMethod("hasAura", LivingEntity.class, clsElement);
                } catch (NoSuchMethodException ignored) {
                    mHasAura = null;
                }
                try {
                    mGetAuraUnits = clsApi.getMethod("getAuraUnits", LivingEntity.class, clsElement);
                } catch (NoSuchMethodException ignored) {
                    mGetAuraUnits = null;
                }
                try {
                    mGetAuraElement = clsApi.getMethod("getAuraElement", LivingEntity.class);
                } catch (NoSuchMethodException ignored) {
                    mGetAuraElement = null;
                }

                Class<?> clsShieldListener = Class.forName("com.velorise.staves.api.VeloriseElementEvents$ShieldBreakListener");
                Class<?> clsPreAuraListener = Class.forName("com.velorise.staves.api.VeloriseElementEvents$PreAuraListener");
                mRegisterShieldBreak = clsEvents.getMethod("registerShieldBreakListener", clsShieldListener);
                mRegisterPreAura = clsEvents.getMethod("registerPreAuraListener", clsPreAuraListener);

                try {
                    Class<?> clsShieldMgr = Class.forName("com.velorise.staves.element.ElementalShieldManager");
                    mProcessIncomingShield = clsShieldMgr.getMethod(
                            "processIncomingElement",
                            ServerLevel.class, LivingEntity.class, LivingEntity.class, clsElement, float.class
                    );
                } catch (Throwable ignored) {
                    mProcessIncomingShield = null;
                }
                try {
                    Class<?> clsSwordImbue = Class.forName("com.velorise.staves.item.SwordImbueHelper");
                    mSwordGetImbuedKey = clsSwordImbue.getMethod("getImbuedKey", ItemStack.class);
                    mSwordHasFireAspect = clsSwordImbue.getMethod("hasFireAspect", ItemStack.class);
                    mSwordIsNonPyroImbued = clsSwordImbue.getMethod("isNonPyroImbued", ItemStack.class);
                } catch (Throwable ignored) {
                    mSwordGetImbuedKey = null;
                    mSwordHasFireAspect = null;
                    mSwordIsNonPyroImbued = null;
                }
                try {
                    Class<?> clsPotionMgr = Class.forName("com.velorise.staves.element.PotionAndEnchantmentManager");
                    mGetEffectiveAttackStrengthScale = clsPotionMgr.getMethod("getEffectiveAttackStrengthScale", Player.class);
                } catch (Throwable ignored) {
                    mGetEffectiveAttackStrengthScale = null;
                }
                try {
                    Class<?> clsOmniOrb = Class.forName("com.velorise.staves.entity.OmniOrbEntity");
                    mChooseBestElementForTarget = clsOmniOrb.getMethod("chooseBestElementForTarget", LivingEntity.class, ServerPlayer.class);
                } catch (Throwable ignored) {
                    mChooseBestElementForTarget = null;
                }
                try {
                    Class<?> clsEnvBlock = Class.forName("com.velorise.staves.element.EnvironmentalBlockManager");
                    mApplyPyroEnvironment = clsEnvBlock.getMethod(
                            "applyPyroEnvironmentEffects",
                            ServerLevel.class, Vec3.class, double.class
                    );
                } catch (Throwable ignored) {
                    mApplyPyroEnvironment = null;
                }
                try {
                    Class<?> clsElecWater = Class.forName("com.velorise.staves.element.ElectrifiedWaterManager");
                    mDrawElectricArc = clsElecWater.getMethod(
                            "drawElectricArc",
                            ServerLevel.class, Vec3.class, Vec3.class, double.class, boolean.class
                    );
                } catch (Throwable ignored) {
                    mDrawElectricArc = null;
                }

                available = true;
                TeyvatBossesConstants.LOGGER.info("Connected to VeloriseElementAPI (full EGT boss mechanics enabled).");
            } catch (Throwable ignored) {
                available = false;
                TeyvatBossesConstants.LOGGER.info("Velorise's Staves not detected; running boss elemental fallback mode.");
            }
        }
        return available;
    }

    private static @Nullable Object toElement(@Nullable String name) {
        if (!isAvailable() || name == null || name.isBlank()) return null;
        try {
            return mParseElement.invoke(null, name.trim().toUpperCase(Locale.ROOT));
        } catch (Throwable ignored) {
            return null;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object toIcdPolicy(boolean bypass) {
        return Enum.valueOf((Class<? extends Enum>) clsIcdPolicy, bypass ? "BYPASS" : "STANDARD");
    }

    /**
     * Checks whether {@code target} is immune to {@code element} (e.g. matching Innate Element,
     * Omni-Innate, matching non-Geo Elemental Shield, or built-in Hydro Tulpa / Half-Tulpa fallback).
     */
    public static boolean isElementImmune(@Nullable LivingEntity target, @Nullable String element) {
        if (target == null || element == null || element.isBlank()) return false;
        String upper = element.trim().toUpperCase(Locale.ROOT);
        if ("HYDRO".equals(upper)) {
            String cls = target.getClass().getSimpleName();
            if ("HydroTulpaEntity".equals(cls) || "HalfTulpaEntity".equals(cls)) {
                return true;
            }
        }
        if (!isAvailable()) return false;
        try {
            if (mIsOmniInnate != null && Boolean.TRUE.equals(mIsOmniInnate.invoke(null, target))) {
                return true;
            }
            Object elem = toElement(upper);
            if (elem == null) return false;
            if (mGetInnateElement != null) {
                Object innate = mGetInnateElement.invoke(null, target);
                if (elem.equals(innate)) return true;
            }
            if (!"GEO".equals(upper) && mHasShield != null && mGetShieldElement != null
                    && Boolean.TRUE.equals(mHasShield.invoke(null, target))) {
                Object shieldEl = mGetShieldElement.invoke(null, target);
                if (elem.equals(shieldEl)) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Emits immunity visual/audio feedback (invoking {@code VeloriseElementAPI.applyAura} when
     * Staves is loaded so its floating IMMUNE badge renders, plus smoke/resonate fallback).
     */
    public static void triggerImmuneFeedback(
            LivingEntity target,
            @Nullable LivingEntity attacker,
            String element,
            float gaugeUnits
    ) {
        if (target == null || !(target.level() instanceof ServerLevel sl) || !target.isAlive()) return;
        if (isAvailable()) {
            applyElementalAura(target, attacker, element, gaugeUnits, false);
        } else {
            sl.sendParticles(
                    ParticleTypes.SMOKE,
                    target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(),
                    8, 0.35D, 0.35D, 0.35D, 0.02D
            );
            sl.playSound(
                    null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 0.7F, 1.5F
            );
        }
    }

    /**
     * Clears all active elemental auras and reaction states (including Burning) on {@code target}.
     */
    /**
     * Applies Velorise's Staves Pyro environmental block interactions (lighting campfires/candles,
     * melting ice/snow, evaporating water, igniting flammable foliage/TNT) around {@code hitPos}.
     */
    public static void applyPyroEnvironment(@Nullable ServerLevel level, @Nullable Vec3 hitPos, double radius) {
        if (!isAvailable() || level == null || hitPos == null || mApplyPyroEnvironment == null) return;
        try {
            mApplyPyroEnvironment.invoke(null, level, hitPos, radius);
        } catch (Throwable ignored) {
        }
    }

    public static void drawElectricArc(@Nullable ServerLevel level, @Nullable Vec3 start, @Nullable Vec3 end, double jitter, boolean branching) {
        if (!isAvailable() || level == null || start == null || end == null || mDrawElectricArc == null) return;
        try {
            mDrawElectricArc.invoke(null, level, start, end, jitter, branching);
        } catch (Throwable ignored) {
        }
    }

    public static void clearAuras(@Nullable LivingEntity target) {
        if (!isAvailable() || target == null || mClearAuras == null) return;
        try {
            mClearAuras.invoke(null, target);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Checks whether {@code target} currently has an active {@code element} aura (or matching
     * innate element / elemental shield) via {@code VeloriseElementAPI} when Velorise's Staves is loaded.
     */
    public static boolean hasElementalAura(@Nullable LivingEntity target, @Nullable String element) {
        if (!isAvailable() || target == null || element == null || element.isBlank()) return false;
        Object elem = toElement(element);
        if (elem == null) return false;
        try {
            if (mHasAura != null && Boolean.TRUE.equals(mHasAura.invoke(null, target, elem))) {
                return true;
            }
            if (mGetAuraUnits != null) {
                Object units = mGetAuraUnits.invoke(null, target, elem);
                if (units instanceof Number n && n.floatValue() > 0.0F) {
                    return true;
                }
            }
            if (mGetAuraElement != null && elem.equals(mGetAuraElement.invoke(null, target))) {
                return true;
            }
            if (mGetInnateElement != null && elem.equals(mGetInnateElement.invoke(null, target))) {
                return true;
            }
            if (mHasShield != null && mGetShieldElement != null
                    && Boolean.TRUE.equals(mHasShield.invoke(null, target))
                    && elem.equals(mGetShieldElement.invoke(null, target))) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Applies an elemental aura (0 bonus physical damage) via {@code VeloriseElementAPI.applyAura}
     * when Velorise's Staves is loaded. Ideal for player melee weapons whose vanilla hit already
     * applied physical damage, while still triggering elemental reactions and shield shred.
     */
    public static void applyElementalAura(
            LivingEntity target,
            @Nullable LivingEntity attacker,
            String element,
            float gaugeUnits,
            boolean bypassIcd
    ) {
        if (!isAvailable() || target == null || target.level().isClientSide() || !target.isAlive()) return;
        Object elem = toElement(element);
        if (elem == null) return;
        int savedInvuln = target.invulnerableTime;
        try {
            target.invulnerableTime = 0;
            if (mApplyAura5 != null) {
                mApplyAura5.invoke(null, target, elem, gaugeUnits, attacker, toIcdPolicy(bypassIcd));
            } else if (mDealElementalDamage != null) {
                mDealElementalDamage.invoke(null, target, attacker, elem, 0.0F, gaugeUnits, toIcdPolicy(bypassIcd));
            }
        } catch (Throwable ignored) {
        } finally {
            target.invulnerableTime = Math.max(savedInvuln, target.invulnerableTime);
        }
    }

    /**
     * Deals player-attributed elemental damage followed by elemental aura/reaction application via
     * {@code VeloriseElementAPI} when Velorise's Staves is loaded. Respects elemental immunity:
     * immune targets take 0 damage and display IMMUNE feedback.
     *
     * @return {@code true} if damage was dealt, {@code false} if blocked by elemental immunity.
     */
    public static boolean dealPlayerElementalDamage(
            LivingEntity target,
            Player attacker,
            String element,
            float damage,
            float gaugeUnits,
            boolean bypassIcd
    ) {
        return dealPlayerElementalDamage(target, attacker, element, damage, gaugeUnits, bypassIcd, 0.0F);
    }

    /**
     * Deals player-attributed elemental damage with an optional armor-piercing magic portion (0.0..0.65)
     * and elemental aura/reaction application via {@code VeloriseElementAPI}. Respects elemental immunity:
     * immune targets take 0 damage and display IMMUNE feedback.
     *
     * @return {@code true} if damage was dealt, {@code false} if blocked by elemental immunity.
     */
    public static boolean dealPlayerElementalDamage(
            LivingEntity target,
            Player attacker,
            String element,
            float damage,
            float gaugeUnits,
            boolean bypassIcd,
            float magicPierceRatio
    ) {
        if (target == null || attacker == null || target.level().isClientSide() || !target.isAlive()) return false;
        if (isElementImmune(target, element)) {
            triggerImmuneFeedback(target, attacker, element, gaugeUnits);
            return false;
        }
        float ratio = Math.max(0.0F, Math.min(0.65F, magicPierceRatio));
        float mainDmg = damage * (1.0F - ratio);
        float pierceDmg = damage * ratio;
        if (mainDmg > 0.0F) {
            target.hurt(target.damageSources().playerAttack(attacker), mainDmg);
        }
        if (target.isAlive()) {
            applyElementalAura(target, attacker, element, gaugeUnits, bypassIcd);
        }
        if (pierceDmg > 0.5F && target.isAlive()) {
            int savedInvuln = target.invulnerableTime;
            target.invulnerableTime = 0;
            target.hurt(target.damageSources().magic(), pierceDmg);
            target.invulnerableTime = Math.max(savedInvuln, target.invulnerableTime);
        }
        return true;
    }

    public static void dealElementalDamage(
            LivingEntity target,
            @Nullable LivingEntity attacker,
            String element,
            float damage,
            float gaugeUnits,
            boolean bypassIcd
    ) {
        dealElementalDamage(target, attacker, element, damage, gaugeUnits, bypassIcd, 0.0F);
    }

    /**
     * Deals elemental damage with an optional armor-piercing magic portion (0.0..1.0)
     * so heavy boss slams remain threatening against high-armor / Netherite Prot IV gear.
     */
    public static void dealElementalDamage(
            LivingEntity target,
            @Nullable LivingEntity attacker,
            String element,
            float damage,
            float gaugeUnits,
            boolean bypassIcd,
            float magicPierceRatio
    ) {
        if (attacker != null) {
            String _bCls = attacker.getClass().getSimpleName();
            if ("CryoRegisvineEntity".equals(_bCls)) damage = TeyvatBossesConfig.scaleDamage("cryo_regisvine", damage);
            else if ("AnemoHypostasisEntity".equals(_bCls)) damage = TeyvatBossesConfig.scaleDamage("anemo_hypostasis", damage);
            else if ("RuinGuardEntity".equals(_bCls)) damage = TeyvatBossesConfig.scaleDamage("ruin_guard", damage);
            else if ("RuinNautilusEntity".equals(_bCls)) damage = TeyvatBossesConfig.scaleDamage("ruin_nautilus", damage);
            else if ("PrimoGeovishapEntity".equals(_bCls)) damage = TeyvatBossesConfig.scaleDamage("primo_geovishap", damage);
            else if ("GoldflameQucusaurEntity".equals(_bCls)) damage = TeyvatBossesConfig.scaleDamage("goldflame_qucusaur", damage);
            else if ("JadeplumeTerrorshroomEntity".equals(_bCls)) damage = TeyvatBossesConfig.scaleDamage("jadeplume_terrorshroom", damage);
            else if ("ThunderManifestationEntity".equals(_bCls)) damage = TeyvatBossesConfig.scaleDamage("thunder_manifestation", damage);
            else if ("HydroTulpaEntity".equals(_bCls) || "HalfTulpaEntity".equals(_bCls)) damage = TeyvatBossesConfig.scaleDamage("hydro_tulpa", damage);
        }
        if (target == null || target.level().isClientSide()) return;
        float ratio = Math.max(0.0F, Math.min(0.65F, magicPierceRatio));
        float mainDmg = damage * (1.0F - ratio);
        float pierceDmg = damage * ratio;

        // 1. ALWAYS deal 100% base damage as Physical (mobAttack) so Omni elemental-immune mobs take full base damage
        DamageSource physSrc = attacker != null ? target.damageSources().mobAttack(attacker) : target.damageSources().generic();
        target.hurt(physSrc, mainDmg);

        // 2. Attach elemental aura/reactions via VeloriseElementAPI when Staves is installed (non-blocking if immune)
        if (isAvailable() && target.isAlive()) {
            Object elem = toElement(element);
            if (elem != null) {
                int savedInvuln = target.invulnerableTime;
                try {
                    target.invulnerableTime = 0;
                    mDealElementalDamage.invoke(null, target, attacker, elem, 0.5F, gaugeUnits, toIcdPolicy(bypassIcd));
                } catch (Throwable ignored) {
                } finally {
                    target.invulnerableTime = Math.max(savedInvuln, target.invulnerableTime);
                }
            }
        }
        if (pierceDmg > 0.5F && target.isAlive()) {
            int savedInvuln = target.invulnerableTime;
            target.invulnerableTime = 0;
            target.hurt(target.damageSources().magic(), pierceDmg);
            target.invulnerableTime = Math.max(savedInvuln, target.invulnerableTime);
        }
    }

    public static void setElementalShield(
            LivingEntity entity,
            String element,
            float maxUnits,
            boolean absorbHealthDamage,
            float passThrough
    ) {
        if (!isAvailable() || entity == null || entity.level().isClientSide()) return;
        Object elem = toElement(element);
        if (elem == null) return;
        try {
            mSetShield5.invoke(null, entity, elem, maxUnits, absorbHealthDamage, passThrough);
        } catch (Throwable ignored) {
        }
    }

    public static void clearElementalShield(@Nullable LivingEntity entity) {
        if (!isAvailable() || entity == null) return;
        try {
            mClearShield.invoke(null, entity);
        } catch (Throwable ignored) {
        }
    }

    public static boolean hasElementalShield(@Nullable LivingEntity entity) {
        if (!isAvailable() || entity == null) return false;
        try {
            return Boolean.TRUE.equals(mHasShield.invoke(null, entity));
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static float getShieldProgress(@Nullable LivingEntity entity) {
        if (!isAvailable() || entity == null) return 0.0F;
        try {
            Object res = mGetShieldProgress.invoke(null, entity);
            return res instanceof Float f ? f : 0.0F;
        } catch (Throwable ignored) {
            return 0.0F;
        }
    }

    public static float getRemainingShieldUnits(@Nullable LivingEntity entity, float fallbackMaxUnits) {
        if (!isAvailable() || entity == null) return 0.0F;
        if (mGetRemainingShieldUnits != null) {
            try {
                Object res = mGetRemainingShieldUnits.invoke(null, entity);
                if (res instanceof Float f) return f;
            } catch (Throwable ignored) {
            }
        }
        return getShieldProgress(entity) * fallbackMaxUnits;
    }

    public static @Nullable String getShieldElement(@Nullable LivingEntity entity) {
        if (!isAvailable() || entity == null || mGetShieldElement == null) return null;
        try {
            Object res = mGetShieldElement.invoke(null, entity);
            return res != null ? res.toString() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String bestCounterForShield(@Nullable String shieldElement) {
        if (shieldElement == null) return "PYRO";
        return switch (shieldElement.trim().toUpperCase(Locale.ROOT)) {
            case "CRYO", "DENDRO", "ANEMO" -> "PYRO";
            case "PYRO" -> "HYDRO";
            case "HYDRO" -> "DENDRO";
            case "ELECTRO" -> "CRYO";
            case "GEO" -> "GEO";
            default -> "PYRO";
        };
    }

    /**
     * Resolves the elemental type of a full-charge imbued sword (or Fire Aspect sword) melee attack
     * against a shielded boss. Velorise's Staves intentionally passes a meleeOut buffer for imbued
     * sword hits, which bypasses ElementalShieldManager.processIncomingElement inside applyElementGuarded;
     * bosses call this before super.hurt and pair it with applyImbuedSwordShieldDrain after super.hurt.
     */
    public static @Nullable String resolveImbuedSwordElement(@Nullable LivingEntity target, @Nullable DamageSource source) {
        if (!isAvailable() || target == null || source == null || target.level().isClientSide()) return null;
        if (mProcessIncomingShield == null || mSwordGetImbuedKey == null) return null;
        if (!source.is(DamageTypes.PLAYER_ATTACK)) return null;
        if (!(source.getDirectEntity() instanceof ServerPlayer attacker) || attacker == target) return null;
        ItemStack weapon = attacker.getMainHandItem();
        if (weapon == null || weapon.isEmpty()) return null;
        try {
            String imbueKey = (String) mSwordGetImbuedKey.invoke(null, weapon);
            boolean hasFireAspect = mSwordHasFireAspect != null
                    && Boolean.TRUE.equals(mSwordHasFireAspect.invoke(null, weapon));
            if (imbueKey == null && !hasFireAspect) return null;
            if (mSwordIsNonPyroImbued != null
                    && Boolean.TRUE.equals(mSwordIsNonPyroImbued.invoke(null, weapon))
                    && hasFireAspect) {
                return null;
            }
            float scale = (mGetEffectiveAttackStrengthScale != null)
                    ? ((Number) mGetEffectiveAttackStrengthScale.invoke(null, attacker)).floatValue()
                    : attacker.getAttackStrengthScale(0.5F);
            if (scale < 0.9F) return null;

            if (imbueKey == null) {
                return "PYRO";
            }
            if ("OMNI".equalsIgnoreCase(imbueKey)) {
                String shieldElem = getShieldElement(target);
                if (mChooseBestElementForTarget != null) {
                    Object best = mChooseBestElementForTarget.invoke(null, target, attacker);
                    if (best != null) {
                        String chosen = best.toString().trim().toUpperCase(Locale.ROOT);
                        if (shieldElem == null || !chosen.equals(shieldElem) || "GEO".equals(shieldElem)) {
                            return chosen;
                        }
                    }
                }
                return bestCounterForShield(shieldElem);
            }
            return imbueKey.trim().toUpperCase(Locale.ROOT);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Applies elemental shield consumption directly through Velorise's Staves ElementalShieldManager
     * without re-applying aura or duplicating melee elemental reactions.
     */
    public static boolean applyImbuedSwordShieldDrain(
            @Nullable LivingEntity target,
            @Nullable DamageSource source,
            @Nullable String elementName,
            float gaugeUnits
    ) {
        if (!isAvailable() || target == null || !target.isAlive() || elementName == null || mProcessIncomingShield == null) {
            return false;
        }
        if (!(target.level() instanceof ServerLevel sl) || !hasElementalShield(target)) {
            return false;
        }
        Object elem = toElement(elementName);
        if (elem == null) return false;
        LivingEntity attacker = (source != null && source.getEntity() instanceof LivingEntity le) ? le : null;
        try {
            mProcessIncomingShield.invoke(null, sl, target, attacker, elem, Math.max(0.25F, gaugeUnits));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void setInnateElement(LivingEntity entity, @Nullable String element) {
        if (!isAvailable() || entity == null || entity.level().isClientSide()) return;
        try {
            if (element == null || element.isBlank()) {
                mClearInnateElement.invoke(null, entity);
            } else {
                Object elem = toElement(element);
                if (elem != null) mSetInnateElement.invoke(null, entity, elem);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void registerShieldBreakListener(ShieldBreakCallback callback) {
        if (!isAvailable() || callback == null) return;
        try {
            Class<?> listenerIface = Class.forName("com.velorise.staves.api.VeloriseElementEvents$ShieldBreakListener");
            Object proxy = Proxy.newProxyInstance(
                    listenerIface.getClassLoader(),
                    new Class<?>[]{listenerIface},
                    (p, method, args) -> {
                        String mName = method.getName();
                        if ("equals".equals(mName) && args != null && args.length == 1) {
                            return p == args[0];
                        }
                        if ("hashCode".equals(mName)) {
                            return System.identityHashCode(p);
                        }
                        if ("toString".equals(mName)) {
                            return "StavesShieldBreakListenerProxy@" + Integer.toHexString(System.identityHashCode(p));
                        }
                        if ("onShieldBroken".equals(mName) && args != null && args.length == 5) {
                            ServerLevel level = (ServerLevel) args[0];
                            LivingEntity target = (LivingEntity) args[1];
                            LivingEntity attacker = (LivingEntity) args[2];
                            String shieldEl = args[3] != null ? args[3].toString() : "NONE";
                            String breakerEl = args[4] != null ? args[4].toString() : null;
                            callback.onShieldBroken(level, target, attacker, shieldEl, breakerEl);
                        }
                        return null;
                    }
            );
            mRegisterShieldBreak.invoke(null, proxy);
        } catch (Throwable ignored) {
        }
    }

    public static void registerPreAuraListener(PreAuraCallback callback) {
        if (!isAvailable() || callback == null) return;
        try {
            Class<?> listenerIface = Class.forName("com.velorise.staves.api.VeloriseElementEvents$PreAuraListener");
            Object proxy = Proxy.newProxyInstance(
                    listenerIface.getClassLoader(),
                    new Class<?>[]{listenerIface},
                    (p, method, args) -> {
                        String mName = method.getName();
                        if ("equals".equals(mName) && args != null && args.length == 1) {
                            return p == args[0];
                        }
                        if ("hashCode".equals(mName)) {
                            return System.identityHashCode(p);
                        }
                        if ("toString".equals(mName)) {
                            return "StavesPreAuraListenerProxy@" + Integer.toHexString(System.identityHashCode(p));
                        }
                        if ("onPreApplyAura".equals(mName) && args != null && args.length == 5) {
                            ServerLevel level = (ServerLevel) args[0];
                            LivingEntity target = (LivingEntity) args[1];
                            LivingEntity attacker = (LivingEntity) args[2];
                            String elem = args[3] != null ? args[3].toString() : "NONE";
                            float units = args[4] instanceof Float f ? f : 0.0F;
                            return callback.onPreApplyAura(level, target, attacker, elem, units);
                        }
                        return Boolean.TRUE;
                    }
            );
            mRegisterPreAura.invoke(null, proxy);
        } catch (Throwable ignored) {
        }
    }
}
