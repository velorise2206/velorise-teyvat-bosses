package com.velorise.teyvatbosses.config;

import com.google.gson.Gson;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Loader-agnostic TOML configuration for modpack authors and server admins.
 * Stored at {@code config/velorise_teyvat_bosses.toml} on both Fabric 1.21.1 and NeoForge 1.21.1
 * (with automatic one-time migration from legacy {@code velorise_teyvat_bosses.json} if present).
 */
public final class TeyvatBossesConfig {
    private static final Path CONFIG_PATH = Path.of("config", TeyvatBossesConstants.MOD_ID + ".toml");
    private static final Path LEGACY_JSON_PATH = Path.of("config", TeyvatBossesConstants.MOD_ID + ".json");
    private static final UUID HEALTH_MOD_ID = UUID.nameUUIDFromBytes("velorise_teyvat_bosses:config_health_scale".getBytes(StandardCharsets.UTF_8));
    private static final UUID DAMAGE_MOD_ID = UUID.nameUUIDFromBytes("velorise_teyvat_bosses:config_damage_scale".getBytes(StandardCharsets.UTF_8));

    private static volatile TeyvatBossesConfig instance = new TeyvatBossesConfig();

    // [damage_cap] — anti-cheese & damage caps
    public boolean enableDamageCap = true;
    public boolean enableRangeCap = true;
    public double rangeCapFalloffStart = 22.0D;
    public double rangeCapImmuneDistance = 30.0D;
    public boolean enableAntiMobArmyCap = true;
    public float softPerHitCapRatio = 0.06F;
    public float hardPerHitCapRatio = 0.10F;
    public float dpsCapPerSecondRatio = 0.15F;
    public boolean enableShieldBreakCap = true;
    public float minShieldBreakSeconds = 5.0F;

    // [world_and_visuals]
    public boolean enableBossBlockBreaking = true;
    public boolean enableBossMusic = true;
    public boolean enableCameraShake = true;
    public boolean enableHitstop = true;
    public int locatorSearchRadiusChunks = 96;
    public int arenaHeightVarianceBonus = 3;
    public int arenaMaxSkirtWaterPoints = 2;

    // [global_scaling] — Global boss stat multipliers for modpacks (Apotheosis / Iron's Spells / etc.)
    public double globalHealthMultiplier = 1.0D;
    public double globalDamageMultiplier = 1.0D;

    // [per_boss_multipliers] — Fine-grained per-boss HP & Damage multipliers
    public double cryoRegisvineHealthMultiplier = 1.0D;
    public double cryoRegisvineDamageMultiplier = 1.0D;
    public double anemoHypostasisHealthMultiplier = 1.0D;
    public double anemoHypostasisDamageMultiplier = 1.0D;
    public double ruinGuardHealthMultiplier = 1.0D;
    public double ruinGuardDamageMultiplier = 1.0D;
    public double ruinNautilusHealthMultiplier = 1.0D;
    public double ruinNautilusDamageMultiplier = 1.0D;
    public double primoGeovishapHealthMultiplier = 1.0D;
    public double primoGeovishapDamageMultiplier = 1.0D;
    public double goldflameQucusaurHealthMultiplier = 1.0D;
    public double goldflameQucusaurDamageMultiplier = 1.0D;
    public double jadeplumeTerrorshroomHealthMultiplier = 1.0D;
    public double jadeplumeTerrorshroomDamageMultiplier = 1.0D;
    public double thunderManifestationHealthMultiplier = 1.0D;
    public double thunderManifestationDamageMultiplier = 1.0D;
    public double hydroTulpaHealthMultiplier = 1.0D;
    public double hydroTulpaDamageMultiplier = 1.0D;
    public boolean enableMountFireBlockIgnition = false;
    public boolean enableDrillerPaveFromInventory = false;
    public boolean enableDeviceKeepOneHp = true;

    // [drops] — Boss loot & XP drop quantity controls
    public double globalDropMultiplier = 1.0D;
    public double bossMaterialDropMultiplier = 1.0D;
    public double bonusResourceDropMultiplier = 1.0D;
    public double bossXpMultiplier = 1.0D;
    public float musicDiscDropChance = 0.50F;
    public boolean enableTrophyDrops = true;

    public static TeyvatBossesConfig get() {
        return instance;
    }

    public double getHealthMultiplier(String bossId) {
        double perBoss = switch (bossId) {
            case "cryo_regisvine" -> cryoRegisvineHealthMultiplier;
            case "anemo_hypostasis" -> anemoHypostasisHealthMultiplier;
            case "ruin_guard" -> ruinGuardHealthMultiplier;
            case "ruin_nautilus" -> ruinNautilusHealthMultiplier;
            case "primo_geovishap" -> primoGeovishapHealthMultiplier;
            case "goldflame_qucusaur" -> goldflameQucusaurHealthMultiplier;
            case "jadeplume_terrorshroom" -> jadeplumeTerrorshroomHealthMultiplier;
            case "thunder_manifestation" -> thunderManifestationHealthMultiplier;
            case "hydro_tulpa" -> hydroTulpaHealthMultiplier;
            default -> 1.0D;
        };
        return clampDouble(globalHealthMultiplier * perBoss, 0.1D, 50.0D);
    }

    public double getDamageMultiplier(String bossId) {
        double perBoss = switch (bossId) {
            case "cryo_regisvine" -> cryoRegisvineDamageMultiplier;
            case "anemo_hypostasis" -> anemoHypostasisDamageMultiplier;
            case "ruin_guard" -> ruinGuardDamageMultiplier;
            case "ruin_nautilus" -> ruinNautilusDamageMultiplier;
            case "primo_geovishap" -> primoGeovishapDamageMultiplier;
            case "goldflame_qucusaur" -> goldflameQucusaurDamageMultiplier;
            case "jadeplume_terrorshroom" -> jadeplumeTerrorshroomDamageMultiplier;
            case "thunder_manifestation" -> thunderManifestationDamageMultiplier;
            case "hydro_tulpa" -> hydroTulpaDamageMultiplier;
            default -> 1.0D;
        };
        return clampDouble(globalDamageMultiplier * perBoss, 0.1D, 50.0D);
    }

    /** Scales custom ability/projectile damage by global * per-boss damage multiplier. */
    public static float scaleDamage(String bossId, float baseDamage) {
        return (float) (baseDamage * get().getDamageMultiplier(bossId));
    }

    /** Scales signature boss material / salvage part drop counts using globalDropMultiplier * bossMaterialDropMultiplier. */
    public static int scaleMaterialDrop(int baseCount) {
        TeyvatBossesConfig c = get();
        return scaleDropCount(baseCount, c.globalDropMultiplier * c.bossMaterialDropMultiplier);
    }

    /** Scales bonus vanilla resource drop counts using globalDropMultiplier * bonusResourceDropMultiplier. */
    public static int scaleResourceDrop(int baseCount) {
        TeyvatBossesConfig c = get();
        return scaleDropCount(baseCount, c.globalDropMultiplier * c.bonusResourceDropMultiplier);
    }

    /** Scales boss XP orb reward using bossXpMultiplier. */
    public static int scaleXpReward(int baseXp) {
        if (baseXp <= 0) return 0;
        double mult = clampDouble(get().bossXpMultiplier, 0.0D, 10.0D);
        if (mult <= 0.0001D) return 0;
        return Math.max(1, (int) Math.round(baseXp * mult));
    }

    private static int scaleDropCount(int baseCount, double mult) {
        if (baseCount <= 0 || mult <= 0.0001D) return 0;
        return Math.max(1, Math.min(256, (int) Math.round(baseCount * mult)));
    }

    /**
     * Reload-safe attribute scaling for boss Max Health and Attack Damage using deterministic modifiers.
     * Safe to invoke in constructors or spawn hooks without stacking across chunk reloads.
     */
    public static void applyBossScaling(LivingEntity boss, String bossId) {
        if (boss == null || boss.level().isClientSide()) return;
        TeyvatBossesConfig cfg = get();

        double hpMult = cfg.getHealthMultiplier(bossId);
        AttributeInstance maxHpAttr = boss.getAttribute(Attributes.MAX_HEALTH);
        if (maxHpAttr != null) {
            boolean wasFull = boss.getHealth() >= boss.getMaxHealth() - 0.5F;
            maxHpAttr.removeModifier(HEALTH_MOD_ID);
            if (Math.abs(hpMult - 1.0D) > 0.001D) {
                maxHpAttr.addPermanentModifier(new AttributeModifier(
                        HEALTH_MOD_ID, "velorise_config_health_scale", hpMult - 1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
            if (wasFull || boss.getHealth() > boss.getMaxHealth()) {
                boss.setHealth(boss.getMaxHealth());
            }
        }

        double dmgMult = cfg.getDamageMultiplier(bossId);
        AttributeInstance atkAttr = boss.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atkAttr != null) {
            atkAttr.removeModifier(DAMAGE_MOD_ID);
            if (Math.abs(dmgMult - 1.0D) > 0.001D) {
                atkAttr.addPermanentModifier(new AttributeModifier(
                        DAMAGE_MOD_ID, "velorise_config_damage_scale", dmgMult - 1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
    }

    public static synchronized void load() {
        try {
            Path parent = CONFIG_PATH.getParent();
            if (parent != null) Files.createDirectories(parent);

            TeyvatBossesConfig loaded = new TeyvatBossesConfig();
            if (Files.exists(CONFIG_PATH)) {
                parseToml(CONFIG_PATH, loaded);
            } else if (Files.exists(LEGACY_JSON_PATH)) {
                try (Reader reader = Files.newBufferedReader(LEGACY_JSON_PATH, StandardCharsets.UTF_8)) {
                    TeyvatBossesConfig migrated = new Gson().fromJson(reader, TeyvatBossesConfig.class);
                    if (migrated != null) loaded = migrated;
                }
            }
            loaded.sanitize();
            instance = loaded;
            save();
        } catch (Throwable t) {
            TeyvatBossesConstants.LOGGER.warn("Failed to load {}, using defaults: {}", CONFIG_PATH, t.getMessage());
        }
    }

    private static void parseToml(Path path, TeyvatBossesConfig cfg) throws Exception {
        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String rawLine;
            while ((rawLine = br.readLine()) != null) {
                int hash = rawLine.indexOf('#');
                String line = (hash >= 0 ? rawLine.substring(0, hash) : rawLine).trim();
                if (line.isEmpty() || line.startsWith("[")) continue;
                int eq = line.indexOf('=');
                if (eq <= 0) continue;
                String key = line.substring(0, eq).trim();
                String val = line.substring(eq + 1).trim();
                try {
                    switch (key) {
                        case "enableDamageCap" -> cfg.enableDamageCap = Boolean.parseBoolean(val);
                        case "enableRangeCap" -> cfg.enableRangeCap = Boolean.parseBoolean(val);
                        case "rangeCapFalloffStart" -> cfg.rangeCapFalloffStart = Double.parseDouble(val);
                        case "rangeCapImmuneDistance" -> cfg.rangeCapImmuneDistance = Double.parseDouble(val);
                        case "enableAntiMobArmyCap" -> cfg.enableAntiMobArmyCap = Boolean.parseBoolean(val);
                        case "softPerHitCapRatio" -> cfg.softPerHitCapRatio = Float.parseFloat(val);
                        case "hardPerHitCapRatio" -> cfg.hardPerHitCapRatio = Float.parseFloat(val);
                        case "dpsCapPerSecondRatio" -> cfg.dpsCapPerSecondRatio = Float.parseFloat(val);
                        case "enableShieldBreakCap" -> cfg.enableShieldBreakCap = Boolean.parseBoolean(val);
                        case "minShieldBreakSeconds" -> cfg.minShieldBreakSeconds = Float.parseFloat(val);
                        case "enableBossBlockBreaking" -> cfg.enableBossBlockBreaking = Boolean.parseBoolean(val);
                        case "enableBossMusic" -> cfg.enableBossMusic = Boolean.parseBoolean(val);
                        case "enableCameraShake" -> cfg.enableCameraShake = Boolean.parseBoolean(val);
                        case "enableMountFireBlockIgnition" -> cfg.enableMountFireBlockIgnition = Boolean.parseBoolean(val);
                        case "enableDrillerPaveFromInventory" -> cfg.enableDrillerPaveFromInventory = Boolean.parseBoolean(val);
                        case "enableDeviceKeepOneHp" -> cfg.enableDeviceKeepOneHp = Boolean.parseBoolean(val);
                        case "enableHitstop" -> cfg.enableHitstop = Boolean.parseBoolean(val);
                        case "locatorSearchRadiusChunks" -> cfg.locatorSearchRadiusChunks = Integer.parseInt(val);
                        case "arenaHeightVarianceBonus" -> cfg.arenaHeightVarianceBonus = Integer.parseInt(val);
                        case "arenaMaxSkirtWaterPoints" -> cfg.arenaMaxSkirtWaterPoints = Integer.parseInt(val);
                        case "globalHealthMultiplier" -> cfg.globalHealthMultiplier = Double.parseDouble(val);
                        case "globalDamageMultiplier" -> cfg.globalDamageMultiplier = Double.parseDouble(val);
                        case "cryoRegisvineHealthMultiplier" -> cfg.cryoRegisvineHealthMultiplier = Double.parseDouble(val);
                        case "cryoRegisvineDamageMultiplier" -> cfg.cryoRegisvineDamageMultiplier = Double.parseDouble(val);
                        case "anemoHypostasisHealthMultiplier" -> cfg.anemoHypostasisHealthMultiplier = Double.parseDouble(val);
                        case "anemoHypostasisDamageMultiplier" -> cfg.anemoHypostasisDamageMultiplier = Double.parseDouble(val);
                        case "ruinGuardHealthMultiplier" -> cfg.ruinGuardHealthMultiplier = Double.parseDouble(val);
                        case "ruinGuardDamageMultiplier" -> cfg.ruinGuardDamageMultiplier = Double.parseDouble(val);
                        case "ruinNautilusHealthMultiplier" -> cfg.ruinNautilusHealthMultiplier = Double.parseDouble(val);
                        case "ruinNautilusDamageMultiplier" -> cfg.ruinNautilusDamageMultiplier = Double.parseDouble(val);
                        case "primoGeovishapHealthMultiplier" -> cfg.primoGeovishapHealthMultiplier = Double.parseDouble(val);
                        case "primoGeovishapDamageMultiplier" -> cfg.primoGeovishapDamageMultiplier = Double.parseDouble(val);
                        case "goldflameQucusaurHealthMultiplier" -> cfg.goldflameQucusaurHealthMultiplier = Double.parseDouble(val);
                        case "goldflameQucusaurDamageMultiplier" -> cfg.goldflameQucusaurDamageMultiplier = Double.parseDouble(val);
                        case "jadeplumeTerrorshroomHealthMultiplier" -> cfg.jadeplumeTerrorshroomHealthMultiplier = Double.parseDouble(val);
                        case "jadeplumeTerrorshroomDamageMultiplier" -> cfg.jadeplumeTerrorshroomDamageMultiplier = Double.parseDouble(val);
                        case "thunderManifestationHealthMultiplier" -> cfg.thunderManifestationHealthMultiplier = Double.parseDouble(val);
                        case "thunderManifestationDamageMultiplier" -> cfg.thunderManifestationDamageMultiplier = Double.parseDouble(val);
                        case "hydroTulpaHealthMultiplier" -> cfg.hydroTulpaHealthMultiplier = Double.parseDouble(val);
                        case "hydroTulpaDamageMultiplier" -> cfg.hydroTulpaDamageMultiplier = Double.parseDouble(val);
                        case "globalDropMultiplier" -> cfg.globalDropMultiplier = Double.parseDouble(val);
                        case "bossMaterialDropMultiplier" -> cfg.bossMaterialDropMultiplier = Double.parseDouble(val);
                        case "bonusResourceDropMultiplier" -> cfg.bonusResourceDropMultiplier = Double.parseDouble(val);
                        case "bossXpMultiplier" -> cfg.bossXpMultiplier = Double.parseDouble(val);
                        case "musicDiscDropChance" -> cfg.musicDiscDropChance = Float.parseFloat(val);
                        case "enableTrophyDrops" -> cfg.enableTrophyDrops = Boolean.parseBoolean(val);
                        default -> {}
                    }
                } catch (NumberFormatException ignored) {
                    TeyvatBossesConstants.LOGGER.warn("Ignoring invalid config value for {}: {}", key, val);
                }
            }
        }
    }

    public static synchronized void save() {
        try {
            Path parent = CONFIG_PATH.getParent();
            if (parent != null) Files.createDirectories(parent);
            TeyvatBossesConfig c = instance;
            String toml = String.format(Locale.ROOT,
                    "# Velorise: Teyvat Bosses — Modpack & Server Configuration (Fabric + NeoForge 1.21.1)%n"
                    + "# Edit values below and restart the server/game to apply changes.%n%n"
                    + "[damage_cap]%n"
                    + "# Master toggle for per-hit & DPS caps on World Bosses & Ocean Mini-Boss%n"
                    + "enableDamageCap = %s%n"
                    + "# Reduce/nullify damage from players attacking far outside arena combat range%n"
                    + "enableRangeCap = %s%n"
                    + "# Distance (blocks) where ranged damage falloff starts (8.0 - 128.0)%n"
                    + "rangeCapFalloffStart = %.2f%n"
                    + "# Distance (blocks) where bosses become immune to sniping (falloffStart+2 - 160.0)%n"
                    + "rangeCapImmuneDistance = %.2f%n"
                    + "# Shared DPS cap against Iron Golem / summon armies%n"
                    + "enableAntiMobArmyCap = %s%n"
                    + "# Soft single-hit cap as fraction of Max HP (default 0.06 = 6%%)%n"
                    + "softPerHitCapRatio = %.4f%n"
                    + "# Hard single-hit cap as fraction of Max HP (default 0.10 = 10%%)%n"
                    + "hardPerHitCapRatio = %.4f%n"
                    + "# Rolling 20-tick (1s) DPS cap as fraction of Max HP (default 0.15 = 15%%)%n"
                    + "dpsCapPerSecondRatio = %.4f%n"
                    + "# Cap how fast rapid-tick elemental weapons (e.g. Arc Caster) can break boss shields%n"
                    + "enableShieldBreakCap = %s%n"
                    + "# Minimum seconds required to drain a full 100%% boss shield (0.5 - 30.0, default 5.0)%n"
                    + "minShieldBreakSeconds = %.2f%n%n"
                    + "[world_and_visuals]%n"
                    + "# Allow Ruin Guard & Primo Geovishap to break obstructing blocks during combat%n"
                    + "enableBossBlockBreaking = %s%n"
                    + "# Enable client-side boss combat music%n"
                    + "enableBossMusic = %s%n"
                    + "# Enable client-side camera shake on heavy slams and footsteps%n"
                    + "enableCameraShake = %s%n"
                    + "# Enable client-side impact hitstop and boss pose freeze%n"
                    + "enableHitstop = %s%n"
                    + "# Allow Qucusaur Mount fireballs to ignite blocks%n"
                    + "enableMountFireBlockIgnition = %s%n"
                    + "# Allow Geo Driller auto-paver to pull bridge blocks from the pilot's inventory when cargo is empty (default false: cargo chest only)%n"
                    + "enableDrillerPaveFromInventory = %s%n"
                    + "# Keep mechanical devices (Ruin Mech, Submersible, Geo Driller) disabled at 1 HP instead of exploding on death (false = explode & drop 1..(max-1) random parts)%n"
                    + "enableDeviceKeepOneHp = %s%n"
                    + "# Boss Compass structure search radius in chunks (16 - 256)%n"
                    + "locatorSearchRadiusChunks = %d%n"
                    + "# Extra terrain height tolerance (blocks, 0 - 16) added to boss arena flatness checks (raise for rough terrain mods)%n"
                    + "arenaHeightVarianceBonus = %d%n"
                    + "# Max outer-skirt sample points (0 - 8) allowed to touch rivers/ponds outside the arena rim%n"
                    + "arenaMaxSkirtWaterPoints = %d%n%n"
                    + "[global_scaling]%n"
                    + "# Global multipliers applied on top of per-boss multipliers (0.1 - 20.0)%n"
                    + "globalHealthMultiplier = %.2f%n"
                    + "globalDamageMultiplier = %.2f%n%n"
                    + "[per_boss_multipliers]%n"
                    + "# Per-boss & Mini-boss Max Health & Damage multipliers (0.1 - 20.0)%n"
                    + "cryoRegisvineHealthMultiplier = %.2f%n"
                    + "cryoRegisvineDamageMultiplier = %.2f%n"
                    + "anemoHypostasisHealthMultiplier = %.2f%n"
                    + "anemoHypostasisDamageMultiplier = %.2f%n"
                    + "ruinGuardHealthMultiplier = %.2f%n"
                    + "ruinGuardDamageMultiplier = %.2f%n"
                    + "ruinNautilusHealthMultiplier = %.2f%n"
                    + "ruinNautilusDamageMultiplier = %.2f%n"
                    + "primoGeovishapHealthMultiplier = %.2f%n"
                    + "primoGeovishapDamageMultiplier = %.2f%n"
                    + "goldflameQucusaurHealthMultiplier = %.2f%n"
                    + "goldflameQucusaurDamageMultiplier = %.2f%n"
                    + "jadeplumeTerrorshroomHealthMultiplier = %.2f%n"
                    + "jadeplumeTerrorshroomDamageMultiplier = %.2f%n"
                    + "thunderManifestationHealthMultiplier = %.2f%n"
                    + "thunderManifestationDamageMultiplier = %.2f%n"
                    + "hydroTulpaHealthMultiplier = %.2f%n"
                    + "hydroTulpaDamageMultiplier = %.2f%n%n"
                    + "[drops]%n"
                    + "# Global multiplier for all boss drop quantities (0.0 - 10.0; 0.0 disables material & resource drops)%n"
                    + "globalDropMultiplier = %.2f%n"
                    + "# Multiplier for signature boss materials & salvage parts (Prism Cubes, Mech/Turret Parts, Storm Beads, Primordial Jade, Nautilus Gears; 0.0 - 10.0)%n"
                    + "bossMaterialDropMultiplier = %.2f%n"
                    + "# Multiplier for bonus vanilla resources (Diamonds, Emeralds, Iron/Redstone Blocks, Blue Ice, etc.; 0.0 - 10.0)%n"
                    + "bonusResourceDropMultiplier = %.2f%n"
                    + "# Multiplier for boss XP orb rewards (0.0 - 10.0)%n"
                    + "bossXpMultiplier = %.2f%n"
                    + "# Drop chance for boss music discs (0.0 - 1.0, default 0.50 = 50%%)%n"
                    + "musicDiscDropChance = %.2f%n"
                    + "# Whether defeated bosses drop their decorative Trophy block%n"
                    + "enableTrophyDrops = %s%n",
                    c.enableDamageCap, c.enableRangeCap, c.rangeCapFalloffStart, c.rangeCapImmuneDistance,
                    c.enableAntiMobArmyCap, c.softPerHitCapRatio, c.hardPerHitCapRatio, c.dpsCapPerSecondRatio,
                    c.enableShieldBreakCap, c.minShieldBreakSeconds,
                    c.enableBossBlockBreaking, c.enableBossMusic, c.enableCameraShake, c.enableHitstop, c.enableMountFireBlockIgnition, c.enableDrillerPaveFromInventory, c.enableDeviceKeepOneHp, c.locatorSearchRadiusChunks, c.arenaHeightVarianceBonus, c.arenaMaxSkirtWaterPoints,
                    c.globalHealthMultiplier, c.globalDamageMultiplier,
                    c.cryoRegisvineHealthMultiplier, c.cryoRegisvineDamageMultiplier,
                    c.anemoHypostasisHealthMultiplier, c.anemoHypostasisDamageMultiplier,
                    c.ruinGuardHealthMultiplier, c.ruinGuardDamageMultiplier,
                    c.ruinNautilusHealthMultiplier, c.ruinNautilusDamageMultiplier,
                    c.primoGeovishapHealthMultiplier, c.primoGeovishapDamageMultiplier,
                    c.goldflameQucusaurHealthMultiplier, c.goldflameQucusaurDamageMultiplier,
                    c.jadeplumeTerrorshroomHealthMultiplier, c.jadeplumeTerrorshroomDamageMultiplier,
                    c.thunderManifestationHealthMultiplier, c.thunderManifestationDamageMultiplier,
                    c.hydroTulpaHealthMultiplier, c.hydroTulpaDamageMultiplier,
                    c.globalDropMultiplier, c.bossMaterialDropMultiplier, c.bonusResourceDropMultiplier,
                    c.bossXpMultiplier, c.musicDiscDropChance, c.enableTrophyDrops
            );
            try (BufferedWriter bw = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                bw.write(toml);
            }
        } catch (Throwable t) {
            TeyvatBossesConstants.LOGGER.warn("Failed to save {}: {}", CONFIG_PATH, t.getMessage());
        }
    }

    private void sanitize() {
        rangeCapFalloffStart = clampDouble(rangeCapFalloffStart, 8.0D, 128.0D);
        rangeCapImmuneDistance = clampDouble(rangeCapImmuneDistance, rangeCapFalloffStart + 2.0D, 160.0D);
        softPerHitCapRatio = (float) clampDouble(softPerHitCapRatio, 0.01D, 1.0D);
        hardPerHitCapRatio = (float) clampDouble(hardPerHitCapRatio, softPerHitCapRatio, 1.0D);
        dpsCapPerSecondRatio = (float) clampDouble(dpsCapPerSecondRatio, 0.03D, 2.0D);
        minShieldBreakSeconds = (float) clampDouble(minShieldBreakSeconds, 0.5D, 30.0D);
        locatorSearchRadiusChunks = Math.max(16, Math.min(256, locatorSearchRadiusChunks));
        arenaHeightVarianceBonus = Math.max(0, Math.min(16, arenaHeightVarianceBonus));
        arenaMaxSkirtWaterPoints = Math.max(0, Math.min(8, arenaMaxSkirtWaterPoints));

        globalHealthMultiplier = clampDouble(globalHealthMultiplier, 0.1D, 20.0D);
        globalDamageMultiplier = clampDouble(globalDamageMultiplier, 0.1D, 20.0D);
        cryoRegisvineHealthMultiplier = clampDouble(cryoRegisvineHealthMultiplier, 0.1D, 20.0D);
        cryoRegisvineDamageMultiplier = clampDouble(cryoRegisvineDamageMultiplier, 0.1D, 20.0D);
        anemoHypostasisHealthMultiplier = clampDouble(anemoHypostasisHealthMultiplier, 0.1D, 20.0D);
        anemoHypostasisDamageMultiplier = clampDouble(anemoHypostasisDamageMultiplier, 0.1D, 20.0D);
        ruinGuardHealthMultiplier = clampDouble(ruinGuardHealthMultiplier, 0.1D, 20.0D);
        ruinGuardDamageMultiplier = clampDouble(ruinGuardDamageMultiplier, 0.1D, 20.0D);
        ruinNautilusHealthMultiplier = clampDouble(ruinNautilusHealthMultiplier, 0.1D, 20.0D);
        ruinNautilusDamageMultiplier = clampDouble(ruinNautilusDamageMultiplier, 0.1D, 20.0D);
        primoGeovishapHealthMultiplier = clampDouble(primoGeovishapHealthMultiplier, 0.1D, 20.0D);
        primoGeovishapDamageMultiplier = clampDouble(primoGeovishapDamageMultiplier, 0.1D, 20.0D);
        goldflameQucusaurHealthMultiplier = clampDouble(goldflameQucusaurHealthMultiplier, 0.1D, 20.0D);
        goldflameQucusaurDamageMultiplier = clampDouble(goldflameQucusaurDamageMultiplier, 0.1D, 20.0D);
        jadeplumeTerrorshroomHealthMultiplier = clampDouble(jadeplumeTerrorshroomHealthMultiplier, 0.1D, 20.0D);
        jadeplumeTerrorshroomDamageMultiplier = clampDouble(jadeplumeTerrorshroomDamageMultiplier, 0.1D, 20.0D);
        thunderManifestationHealthMultiplier = clampDouble(thunderManifestationHealthMultiplier, 0.1D, 20.0D);
        thunderManifestationDamageMultiplier = clampDouble(thunderManifestationDamageMultiplier, 0.1D, 20.0D);
        hydroTulpaHealthMultiplier = clampDouble(hydroTulpaHealthMultiplier, 0.1D, 20.0D);
        hydroTulpaDamageMultiplier = clampDouble(hydroTulpaDamageMultiplier, 0.1D, 20.0D);
        globalDropMultiplier = clampDouble(globalDropMultiplier, 0.0D, 10.0D);
        bossMaterialDropMultiplier = clampDouble(bossMaterialDropMultiplier, 0.0D, 10.0D);
        bonusResourceDropMultiplier = clampDouble(bonusResourceDropMultiplier, 0.0D, 10.0D);
        bossXpMultiplier = clampDouble(bossXpMultiplier, 0.0D, 10.0D);
        musicDiscDropChance = (float) clampDouble(musicDiscDropChance, 0.0D, 1.0D);
    }

    private static double clampDouble(double v, double lo, double hi) {
        if (Double.isNaN(v) || Double.isInfinite(v)) return 1.0D;
        return Math.max(lo, Math.min(hi, v));
    }
}
