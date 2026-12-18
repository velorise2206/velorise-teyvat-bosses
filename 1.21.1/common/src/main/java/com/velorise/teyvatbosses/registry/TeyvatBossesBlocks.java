package com.velorise.teyvatbosses.registry;

import com.velorise.teyvatbosses.block.BossTrophyBlock;
import com.velorise.teyvatbosses.block.BossTrophyBlockEntity;
import com.velorise.teyvatbosses.entity.BossRespawnAnchorEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

/**
 * Loader-agnostic holder for registered Boss Trophy blocks and block entities.
 */
public final class TeyvatBossesBlocks {
    private static Supplier<BossTrophyBlock> cryoTrophy;
    private static Supplier<BossTrophyBlock> anemoTrophy;
    private static Supplier<BossTrophyBlock> ruinGuardTrophy;
    private static Supplier<BossTrophyBlock> ruinNautilusTrophy;
    private static Supplier<BossTrophyBlock> primoGeovishapTrophy;
    private static Supplier<BossTrophyBlock> goldflameQucusaurTrophy;
    private static Supplier<BossTrophyBlock> jadeplumeTerrorshroomTrophy;
    private static Supplier<BossTrophyBlock> thunderManifestationTrophy;
    private static Supplier<BossTrophyBlock> hydroTulpaTrophy;
    private static Supplier<Block> hydroMembrane;
    private static Supplier<BlockEntityType<BossTrophyBlockEntity>> bossTrophyBe;
    private static Supplier<Block> condensedRedstoneBlock;
    private static Supplier<Block> eternalStormBatteryBlock;

    private TeyvatBossesBlocks() {}

    public static void bind(
            Supplier<BossTrophyBlock> cryoTrophySupplier,
            Supplier<BossTrophyBlock> anemoTrophySupplier,
            Supplier<BossTrophyBlock> ruinGuardTrophySupplier,
            Supplier<BossTrophyBlock> ruinNautilusTrophySupplier,
            Supplier<BossTrophyBlock> primoGeovishapTrophySupplier,
            Supplier<BossTrophyBlock> goldflameQucusaurTrophySupplier,
            Supplier<BlockEntityType<BossTrophyBlockEntity>> beSupplier
    ) {
        cryoTrophy = cryoTrophySupplier;
        anemoTrophy = anemoTrophySupplier;
        ruinGuardTrophy = ruinGuardTrophySupplier;
        ruinNautilusTrophy = ruinNautilusTrophySupplier;
        primoGeovishapTrophy = primoGeovishapTrophySupplier;
        goldflameQucusaurTrophy = goldflameQucusaurTrophySupplier;
        bossTrophyBe = beSupplier;
    }

    public static BossTrophyBlock cryoTrophy() { return cryoTrophy.get(); }
    public static BossTrophyBlock anemoTrophy() { return anemoTrophy.get(); }
    public static BossTrophyBlock ruinGuardTrophy() { return ruinGuardTrophy.get(); }
    public static BossTrophyBlock ruinNautilusTrophy() { return ruinNautilusTrophy.get(); }
    public static BossTrophyBlock primoGeovishapTrophy() { return primoGeovishapTrophy.get(); }
    public static BossTrophyBlock goldflameQucusaurTrophy() { return goldflameQucusaurTrophy.get(); }
    public static void bindJadeplumeTrophy(Supplier<BossTrophyBlock> s) { jadeplumeTerrorshroomTrophy = s; }
    public static BossTrophyBlock jadeplumeTerrorshroomTrophy() { return jadeplumeTerrorshroomTrophy.get(); }
    public static void bindThunderTrophy(Supplier<BossTrophyBlock> s) { thunderManifestationTrophy = s; }
    public static BossTrophyBlock thunderManifestationTrophy() { return thunderManifestationTrophy.get(); }
    public static void bindHydroTulpaBlocks(Supplier<BossTrophyBlock> trophy, Supplier<Block> membrane) {
        hydroTulpaTrophy = trophy;
        hydroMembrane = membrane;
    }
    public static BossTrophyBlock hydroTulpaTrophy() { return hydroTulpaTrophy.get(); }
    public static Block hydroMembrane() { return hydroMembrane != null ? hydroMembrane.get() : null; }
    public static BlockEntityType<BossTrophyBlockEntity> bossTrophyBe() { return bossTrophyBe.get(); }
    public static void bindCondensedRedstone(Supplier<Block> supplier) { condensedRedstoneBlock = supplier; }
    public static Block condensedRedstoneBlock() { return condensedRedstoneBlock != null ? condensedRedstoneBlock.get() : null; }
    public static void bindEternalStormBattery(Supplier<Block> supplier) { eternalStormBatteryBlock = supplier; }
    public static Block eternalStormBatteryBlock() { return eternalStormBatteryBlock != null ? eternalStormBatteryBlock.get() : null; }

    public static BossTrophyBlock trophyForBossKind(int bossKind) {
        return switch (bossKind) {
            case BossRespawnAnchorEntity.BOSS_CRYO_REGISVINE -> cryoTrophy();
            case BossRespawnAnchorEntity.BOSS_ANEMO_HYPOSTASIS -> anemoTrophy();
            case BossRespawnAnchorEntity.BOSS_RUIN_GUARD -> ruinGuardTrophy();
            case BossRespawnAnchorEntity.BOSS_RUIN_NAUTILUS -> ruinNautilusTrophy();
            case BossRespawnAnchorEntity.BOSS_PRIMO_GEOVISHAP -> primoGeovishapTrophy();
            case BossRespawnAnchorEntity.BOSS_GOLDFLAME_QUCUSAUR -> goldflameQucusaurTrophy();
            case BossRespawnAnchorEntity.BOSS_JADEPLUME_TERRORSHROOM -> jadeplumeTerrorshroomTrophy();
            case BossRespawnAnchorEntity.BOSS_THUNDER_MANIFESTATION -> thunderManifestationTrophy();
            case BossRespawnAnchorEntity.BOSS_HYDRO_TULPA -> hydroTulpaTrophy();
            default -> ruinGuardTrophy();
        };
    }
}
