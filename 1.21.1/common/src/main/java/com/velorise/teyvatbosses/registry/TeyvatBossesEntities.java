package com.velorise.teyvatbosses.registry;

import com.velorise.teyvatbosses.entity.AnemoCompanionEntity;
import com.velorise.teyvatbosses.entity.AnemoHypostasisEntity;
import com.velorise.teyvatbosses.entity.AnemoMissileProjectile;
import com.velorise.teyvatbosses.entity.AnemoTornadoEntity;
import com.velorise.teyvatbosses.entity.AnemoWindOrbEntity;
import com.velorise.teyvatbosses.entity.BossRespawnAnchorEntity;
import com.velorise.teyvatbosses.entity.CryoIceSpikeEntity;
import com.velorise.teyvatbosses.entity.CryoIcicleProjectile;
import com.velorise.teyvatbosses.entity.CryoRegisvineEntity;
import com.velorise.teyvatbosses.entity.CryoTurretEntity;
import com.velorise.teyvatbosses.entity.FlamewindFeatherEntity;
import com.velorise.teyvatbosses.entity.GeoDrillerEntity;
import com.velorise.teyvatbosses.entity.GoldflameFireballEntity;
import com.velorise.teyvatbosses.entity.GoldflameQucusaurEntity;
import com.velorise.teyvatbosses.entity.GoldflameQucusaurMountEntity;
import com.velorise.teyvatbosses.entity.JadeplumeMountEntity;
import com.velorise.teyvatbosses.entity.JadeplumeSporeProjectileEntity;
import com.velorise.teyvatbosses.entity.JadeplumeTerrorshroomEntity;
import com.velorise.teyvatbosses.entity.PrimoGeovishapEntity;
import com.velorise.teyvatbosses.entity.PrimoGeovishapPartEntity;
import com.velorise.teyvatbosses.entity.PrimoInfusedStoneEntity;
import com.velorise.teyvatbosses.entity.RuinGuardEntity;
import com.velorise.teyvatbosses.entity.RuinMechEntity;
import com.velorise.teyvatbosses.entity.RuinMissileProjectile;
import com.velorise.teyvatbosses.entity.RuinNautilusEntity;
import com.velorise.teyvatbosses.entity.RuinSubmersibleEntity;
import com.velorise.teyvatbosses.entity.RuinTorpedoProjectile;
import com.velorise.teyvatbosses.entity.ThunderCageEntity;
import com.velorise.teyvatbosses.entity.ThunderFeatherPlumeEntity;
import com.velorise.teyvatbosses.entity.ThunderManifestationEntity;
import com.velorise.teyvatbosses.entity.ThunderStrikeProbeEntity;
import com.velorise.teyvatbosses.entity.HalfTulpaEntity;
import com.velorise.teyvatbosses.entity.HydroBubbleProjectileEntity;
import com.velorise.teyvatbosses.entity.HydroSkyLanceEntity;
import com.velorise.teyvatbosses.entity.HydroSpearProjectileEntity;
import com.velorise.teyvatbosses.entity.HydroTulpaEntity;
import com.velorise.teyvatbosses.entity.ThunderWallEntity;
import com.velorise.teyvatbosses.entity.TrounceBlossomEntity;
import com.velorise.teyvatbosses.entity.WindCurrentEntity;
import net.minecraft.world.entity.EntityType;

import java.util.function.Supplier;

/**
 * Loader-agnostic holder for registered entity types, populated during NeoForge/Fabric init.
 */
public final class TeyvatBossesEntities {
    private static Supplier<EntityType<CryoRegisvineEntity>> cryoRegisvine;
    private static Supplier<EntityType<CryoIcicleProjectile>> cryoIcicle;
    private static Supplier<EntityType<CryoIceSpikeEntity>> cryoIceSpike;
    private static Supplier<EntityType<BossRespawnAnchorEntity>> bossRespawnAnchor;

    private static Supplier<EntityType<AnemoHypostasisEntity>> anemoHypostasis;
    private static Supplier<EntityType<AnemoWindOrbEntity>> anemoWindOrb;
    private static Supplier<EntityType<AnemoTornadoEntity>> anemoTornado;
    private static Supplier<EntityType<AnemoMissileProjectile>> anemoMissile;
    private static Supplier<EntityType<WindCurrentEntity>> windCurrent;
    private static Supplier<EntityType<TrounceBlossomEntity>> trounceBlossom;

    private static Supplier<EntityType<RuinGuardEntity>> ruinGuard;
    private static Supplier<EntityType<RuinMissileProjectile>> ruinMissile;
    private static Supplier<EntityType<RuinMechEntity>> ruinMech;
    private static Supplier<EntityType<CryoTurretEntity>> cryoTurret;
    private static Supplier<EntityType<RuinNautilusEntity>> ruinNautilus;
    private static Supplier<EntityType<RuinTorpedoProjectile>> ruinTorpedo;
    private static Supplier<EntityType<RuinSubmersibleEntity>> ruinSubmersible;
    private static Supplier<EntityType<AnemoCompanionEntity>> anemoCompanion;
    private static Supplier<EntityType<PrimoGeovishapEntity>> primoGeovishap;
    private static Supplier<EntityType<GeoDrillerEntity>> geoDriller;
    private static Supplier<EntityType<PrimoInfusedStoneEntity>> primoInfusedStone;
    private static Supplier<EntityType<PrimoGeovishapPartEntity>> primoGeovishapPart;
    private static Supplier<EntityType<GoldflameQucusaurEntity>> goldflameQucusaur;
    private static Supplier<EntityType<GoldflameQucusaurMountEntity>> goldflameQucusaurMount;
    private static Supplier<EntityType<FlamewindFeatherEntity>> flamewindFeather;
    private static Supplier<EntityType<GoldflameFireballEntity>> goldflameFireball;

    private TeyvatBossesEntities() {}

    public static void bind(
            Supplier<EntityType<CryoRegisvineEntity>> cryoRegisvineSupplier,
            Supplier<EntityType<CryoIcicleProjectile>> cryoIcicleSupplier,
            Supplier<EntityType<CryoIceSpikeEntity>> cryoIceSpikeSupplier,
            Supplier<EntityType<BossRespawnAnchorEntity>> bossRespawnAnchorSupplier,
            Supplier<EntityType<AnemoHypostasisEntity>> anemoHypostasisSupplier,
            Supplier<EntityType<AnemoWindOrbEntity>> anemoWindOrbSupplier,
            Supplier<EntityType<AnemoTornadoEntity>> anemoTornadoSupplier,
            Supplier<EntityType<AnemoMissileProjectile>> anemoMissileSupplier,
            Supplier<EntityType<WindCurrentEntity>> windCurrentSupplier,
            Supplier<EntityType<TrounceBlossomEntity>> trounceBlossomSupplier,
            Supplier<EntityType<RuinGuardEntity>> ruinGuardSupplier,
            Supplier<EntityType<RuinMissileProjectile>> ruinMissileSupplier,
            Supplier<EntityType<RuinMechEntity>> ruinMechSupplier,
            Supplier<EntityType<CryoTurretEntity>> cryoTurretSupplier,
            Supplier<EntityType<RuinNautilusEntity>> ruinNautilusSupplier,
            Supplier<EntityType<RuinTorpedoProjectile>> ruinTorpedoSupplier,
            Supplier<EntityType<RuinSubmersibleEntity>> ruinSubmersibleSupplier,
            Supplier<EntityType<AnemoCompanionEntity>> anemoCompanionSupplier,
            Supplier<EntityType<PrimoGeovishapEntity>> primoGeovishapSupplier,
            Supplier<EntityType<GeoDrillerEntity>> geoDrillerSupplier,
            Supplier<EntityType<PrimoInfusedStoneEntity>> primoInfusedStoneSupplier
    ) {
        cryoRegisvine = cryoRegisvineSupplier;
        cryoIcicle = cryoIcicleSupplier;
        cryoIceSpike = cryoIceSpikeSupplier;
        bossRespawnAnchor = bossRespawnAnchorSupplier;
        anemoHypostasis = anemoHypostasisSupplier;
        anemoWindOrb = anemoWindOrbSupplier;
        anemoTornado = anemoTornadoSupplier;
        anemoMissile = anemoMissileSupplier;
        windCurrent = windCurrentSupplier;
        trounceBlossom = trounceBlossomSupplier;
        ruinGuard = ruinGuardSupplier;
        ruinMissile = ruinMissileSupplier;
        ruinMech = ruinMechSupplier;
        cryoTurret = cryoTurretSupplier;
        ruinNautilus = ruinNautilusSupplier;
        ruinTorpedo = ruinTorpedoSupplier;
        ruinSubmersible = ruinSubmersibleSupplier;
        anemoCompanion = anemoCompanionSupplier;
        primoGeovishap = primoGeovishapSupplier;
        geoDriller = geoDrillerSupplier;
        primoInfusedStone = primoInfusedStoneSupplier;
    }

    public static EntityType<CryoRegisvineEntity> cryoRegisvine() { return cryoRegisvine.get(); }
    public static EntityType<CryoIcicleProjectile> cryoIcicle() { return cryoIcicle.get(); }
    public static EntityType<CryoIceSpikeEntity> cryoIceSpike() { return cryoIceSpike.get(); }
    public static EntityType<BossRespawnAnchorEntity> bossRespawnAnchor() { return bossRespawnAnchor.get(); }
    public static EntityType<AnemoHypostasisEntity> anemoHypostasis() { return anemoHypostasis.get(); }
    public static EntityType<AnemoWindOrbEntity> anemoWindOrb() { return anemoWindOrb.get(); }
    public static EntityType<AnemoTornadoEntity> anemoTornado() { return anemoTornado.get(); }
    public static EntityType<AnemoMissileProjectile> anemoMissile() { return anemoMissile.get(); }
    public static EntityType<WindCurrentEntity> windCurrent() { return windCurrent.get(); }
    public static EntityType<TrounceBlossomEntity> trounceBlossom() { return trounceBlossom.get(); }
    public static EntityType<RuinGuardEntity> ruinGuard() { return ruinGuard.get(); }
    public static EntityType<RuinMissileProjectile> ruinMissile() { return ruinMissile.get(); }
    public static EntityType<RuinMechEntity> ruinMech() { return ruinMech.get(); }
    public static EntityType<CryoTurretEntity> cryoTurret() { return cryoTurret.get(); }
    public static EntityType<RuinNautilusEntity> ruinNautilus() { return ruinNautilus.get(); }
    public static EntityType<RuinTorpedoProjectile> ruinTorpedo() { return ruinTorpedo.get(); }
    public static EntityType<RuinSubmersibleEntity> ruinSubmersible() { return ruinSubmersible.get(); }
    public static EntityType<AnemoCompanionEntity> anemoCompanion() { return anemoCompanion.get(); }
    public static EntityType<PrimoGeovishapEntity> primoGeovishap() { return primoGeovishap.get(); }
    public static EntityType<GeoDrillerEntity> geoDriller() { return geoDriller.get(); }
    public static EntityType<PrimoInfusedStoneEntity> primoInfusedStone() { return primoInfusedStone.get(); }
    public static void bindPrimoPart(Supplier<EntityType<PrimoGeovishapPartEntity>> supplier) { primoGeovishapPart = supplier; }
    public static EntityType<PrimoGeovishapPartEntity> primoGeovishapPart() { return primoGeovishapPart.get(); }

    public static void bindQucusaur(
            Supplier<EntityType<GoldflameQucusaurEntity>> boss,
            Supplier<EntityType<GoldflameQucusaurMountEntity>> mount,
            Supplier<EntityType<FlamewindFeatherEntity>> feather,
            Supplier<EntityType<GoldflameFireballEntity>> fireball
    ) {
        goldflameQucusaur = boss;
        goldflameQucusaurMount = mount;
        flamewindFeather = feather;
        goldflameFireball = fireball;
    }
    public static EntityType<GoldflameQucusaurEntity> goldflameQucusaur() { return goldflameQucusaur.get(); }
    public static EntityType<GoldflameQucusaurMountEntity> goldflameQucusaurMount() { return goldflameQucusaurMount.get(); }
    public static EntityType<FlamewindFeatherEntity> flamewindFeather() { return flamewindFeather.get(); }
    public static EntityType<GoldflameFireballEntity> goldflameFireball() { return goldflameFireball.get(); }

    private static Supplier<EntityType<JadeplumeTerrorshroomEntity>> jadeplumeTerrorshroom;
    private static Supplier<EntityType<JadeplumeSporeProjectileEntity>> jadeplumeSpore;
    private static Supplier<EntityType<JadeplumeMountEntity>> jadeplumeMount;
    public static void bindJadeplume(
            Supplier<EntityType<JadeplumeTerrorshroomEntity>> boss,
            Supplier<EntityType<JadeplumeSporeProjectileEntity>> spore
    ) {
        jadeplumeTerrorshroom = boss;
        jadeplumeSpore = spore;
    }
    public static EntityType<JadeplumeTerrorshroomEntity> jadeplumeTerrorshroom() { return jadeplumeTerrorshroom.get(); }
    public static EntityType<JadeplumeSporeProjectileEntity> jadeplumeSpore() { return jadeplumeSpore.get(); }
    public static void bindJadeplumeMount(Supplier<EntityType<JadeplumeMountEntity>> mount) { jadeplumeMount = mount; }
    public static EntityType<JadeplumeMountEntity> jadeplumeMount() { return jadeplumeMount.get(); }

    private static Supplier<EntityType<ThunderManifestationEntity>> thunderManifestation;
    private static Supplier<EntityType<ThunderFeatherPlumeEntity>> thunderFeatherPlume;
    private static Supplier<EntityType<ThunderStrikeProbeEntity>> thunderStrikeProbe;
    private static Supplier<EntityType<ThunderCageEntity>> thunderCage;
    private static Supplier<EntityType<ThunderWallEntity>> thunderWall;
    public static void bindThunderManifestation(
            Supplier<EntityType<ThunderManifestationEntity>> boss,
            Supplier<EntityType<ThunderFeatherPlumeEntity>> plume,
            Supplier<EntityType<ThunderStrikeProbeEntity>> probe,
            Supplier<EntityType<ThunderCageEntity>> cage,
            Supplier<EntityType<ThunderWallEntity>> wall
    ) {
        thunderManifestation = boss;
        thunderFeatherPlume = plume;
        thunderStrikeProbe = probe;
        thunderCage = cage;
        thunderWall = wall;
    }
    public static EntityType<ThunderManifestationEntity> thunderManifestation() { return thunderManifestation.get(); }
    public static EntityType<ThunderFeatherPlumeEntity> thunderFeatherPlume() { return thunderFeatherPlume.get(); }
    public static EntityType<ThunderStrikeProbeEntity> thunderStrikeProbe() { return thunderStrikeProbe.get(); }
    public static EntityType<ThunderCageEntity> thunderCage() { return thunderCage.get(); }
    public static EntityType<ThunderWallEntity> thunderWall() { return thunderWall.get(); }

    private static Supplier<EntityType<HydroTulpaEntity>> hydroTulpa;
    private static Supplier<EntityType<HalfTulpaEntity>> halfTulpa;
    private static Supplier<EntityType<HydroSpearProjectileEntity>> hydroSpear;
    private static Supplier<EntityType<HydroSkyLanceEntity>> hydroSkyLance;
    private static Supplier<EntityType<HydroBubbleProjectileEntity>> hydroBubble;
    public static void bindHydroTulpa(
            Supplier<EntityType<HydroTulpaEntity>> boss,
            Supplier<EntityType<HalfTulpaEntity>> half,
            Supplier<EntityType<HydroSpearProjectileEntity>> spear,
            Supplier<EntityType<HydroSkyLanceEntity>> lance,
            Supplier<EntityType<HydroBubbleProjectileEntity>> bubble
    ) {
        hydroTulpa = boss;
        halfTulpa = half;
        hydroSpear = spear;
        hydroSkyLance = lance;
        hydroBubble = bubble;
    }
    public static EntityType<HydroTulpaEntity> hydroTulpa() { return hydroTulpa.get(); }
    public static EntityType<HalfTulpaEntity> halfTulpa() { return halfTulpa.get(); }
    public static EntityType<HydroSpearProjectileEntity> hydroSpear() { return hydroSpear.get(); }
    public static EntityType<HydroSkyLanceEntity> hydroSkyLance() { return hydroSkyLance.get(); }
    public static EntityType<HydroBubbleProjectileEntity> hydroBubble() { return hydroBubble.get(); }
}
