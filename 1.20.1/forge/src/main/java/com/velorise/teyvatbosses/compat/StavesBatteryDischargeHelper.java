package com.velorise.teyvatbosses.compat;

import com.velorise.teyvatbosses.registry.TeyvatBossesBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mirrors Velorise's Staves Redstone Block electric discharge behavior for placed
 * {@code condensed_redstone_block} and {@code eternal_storm_battery} blocks (active ONLY when
 * Velorise's Staves is loaded):
 * <ul>
 *   <li>Emits ambient electric arcs across exposed faces (and hops to neighboring battery/Redstone blocks).</li>
 *   <li>Applies Electro aura and arcs onto entities physically touching the placed block.</li>
 * </ul>
 */
public final class StavesBatteryDischargeHelper {
    private record ScanCache(long lastScanTick, BlockPos centerPos, List<BlockPos> batteryBlocks) {}

    private static final Map<UUID, ScanCache> PLAYER_SCAN_CACHE = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_ENTITY_TICK = new ConcurrentHashMap<>();

    private StavesBatteryDischargeHelper() {}

    public static boolean isBatteryBlock(BlockState st) {
        Block condensed = TeyvatBossesBlocks.condensedRedstoneBlock();
        if (condensed != null && st.is(condensed)) return true;
        Block eternal = TeyvatBossesBlocks.eternalStormBatteryBlock();
        return eternal != null && st.is(eternal);
    }

    private static boolean isEternalBatteryBlock(BlockState st) {
        Block eternal = TeyvatBossesBlocks.eternalStormBatteryBlock();
        return eternal != null && st.is(eternal);
    }

    private static boolean isArcNeighborTarget(BlockState st) {
        return isBatteryBlock(st) || st.is(Blocks.REDSTONE_BLOCK);
    }

    private static boolean hasExposedFace(ServerLevel level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos adj = pos.relative(dir);
            if (!level.hasChunkAt(adj)) continue;
            if (!level.getBlockState(adj).canOcclude()) return true;
        }
        return false;
    }

    public static void tickServerPlayer(ServerPlayer player) {
        if (player == null || !StavesElementBridge.isAvailable()) return;
        if (!(player.level() instanceof ServerLevel level)) return;

        long now = level.getGameTime();
        BlockPos playerPos = player.blockPosition();
        UUID playerId = player.getUUID();

        ScanCache cache = PLAYER_SCAN_CACHE.get(playerId);
        if (cache == null
                || now < cache.lastScanTick()
                || (now - cache.lastScanTick()) >= 10L
                || cache.centerPos().distManhattan(playerPos) >= 6) {
            List<BlockPos> found = new ArrayList<>();
            for (BlockPos p : BlockPos.betweenClosed(playerPos.offset(-8, -4, -8), playerPos.offset(8, 4, 8))) {
                if (!level.hasChunkAt(p)) continue;
                BlockState st = level.getBlockState(p);
                if (isBatteryBlock(st) && hasExposedFace(level, p)) {
                    found.add(p.immutable());
                }
            }
            cache = new ScanCache(now, playerPos.immutable(), found);
            PLAYER_SCAN_CACHE.put(playerId, cache);
        }

        if (cache.batteryBlocks().isEmpty()) {
            return;
        }

        // 1. Ambient surface electric arcs (every 3 ticks, matching Staves Redstone Block discharge)
        if (now % 3L == 0L) {
            int arcBudget = 4;
            for (BlockPos p : cache.batteryBlocks()) {
                if (arcBudget <= 0) break;
                if (!level.hasChunkAt(p)) continue;
                BlockState st = level.getBlockState(p);
                if (!isBatteryBlock(st) || !hasExposedFace(level, p)) continue;
                int chanceDenom = isEternalBatteryBlock(st) ? 4 : 6;
                if (level.random.nextInt(chanceDenom) != 0) continue;
                emitBatteryLightningArc(level, p, isEternalBatteryBlock(st));
                arcBudget--;
            }
        }

        // 2. Contact Electro aura + discharge arc for entities touching a placed battery block
        AABB area = player.getBoundingBox().inflate(12.0D);
        List<LivingEntity> entities = level.getEntitiesOfClass(
                LivingEntity.class,
                area,
                e -> e.isAlive() && !e.isRemoved()
        );
        for (LivingEntity living : entities) {
            if ((living.tickCount + Math.abs(living.getId())) % 20 != 0) continue;
            Long prev = LAST_ENTITY_TICK.put(living.getUUID(), now);
            if (prev != null && prev == now) continue;
            tickEntityBatteryContact(level, living);
        }
        if (now % 200L == 0L && LAST_ENTITY_TICK.size() > 256) {
            LAST_ENTITY_TICK.entrySet().removeIf(e -> (now - e.getValue()) > 100L);
        }
    }

    private static void tickEntityBatteryContact(ServerLevel level, LivingEntity living) {
        AABB touchBox = living.getBoundingBox().inflate(0.10D, 0.10D, 0.10D);
        BlockPos min = BlockPos.containing(touchBox.minX, touchBox.minY - 0.20D, touchBox.minZ);
        BlockPos max = BlockPos.containing(touchBox.maxX, touchBox.maxY, touchBox.maxZ);
        boolean sameChunk = (min.getX() >> 4) == (max.getX() >> 4) && (min.getZ() >> 4) == (max.getZ() >> 4);

        BlockPos arcPos = null;
        boolean eternal = false;
        for (BlockPos p : BlockPos.betweenClosed(min, max)) {
            if (!sameChunk && !level.hasChunkAt(p)) continue;
            BlockState st = level.getBlockState(p);
            if (isBatteryBlock(st)) {
                arcPos = p.immutable();
                if (isEternalBatteryBlock(st)) {
                    eternal = true;
                    break;
                }
            }
        }
        if (arcPos != null) {
            StavesElementBridge.applyElementalAura(living, null, "ELECTRO", eternal ? 2.0F : 1.0F, false);
            Vec3 start = Vec3.atCenterOf(arcPos).add(
                    (level.random.nextDouble() - 0.5D) * 0.6D,
                    0.45D,
                    (level.random.nextDouble() - 0.5D) * 0.6D
            );
            Vec3 end = living.position().add(0.0D, living.getBbHeight() * (0.35D + level.random.nextDouble() * 0.4D), 0.0D);
            StavesElementBridge.drawElectricArc(level, start, end, 0.24D, true);
        }
    }

    private static void emitBatteryLightningArc(ServerLevel level, BlockPos pos, boolean eternal) {
        List<Direction> open = new ArrayList<>(6);
        for (Direction dir : Direction.values()) {
            BlockPos adj = pos.relative(dir);
            if (level.hasChunkAt(adj) && !level.getBlockState(adj).canOcclude()) {
                open.add(dir);
            }
        }
        if (open.isEmpty()) return;

        Direction face = open.get(level.random.nextInt(open.size()));
        Vec3 center = Vec3.atCenterOf(pos);
        Vec3 faceOffset = new Vec3(face.getStepX() * 0.54D, face.getStepY() * 0.54D, face.getStepZ() * 0.54D);
        double rx = face.getAxis() == Direction.Axis.X ? 0.0D : (level.random.nextDouble() - 0.5D) * 0.92D;
        double ry = face.getAxis() == Direction.Axis.Y ? 0.0D : (level.random.nextDouble() - 0.5D) * 0.92D;
        double rz = face.getAxis() == Direction.Axis.Z ? 0.0D : (level.random.nextDouble() - 0.5D) * 0.92D;
        Vec3 start = center.add(faceOffset).add(rx, ry, rz);

        Vec3 end = null;
        BlockPos neighborCandidate = pos.offset(
                level.random.nextInt(5) - 2,
                level.random.nextInt(3) - 1,
                level.random.nextInt(5) - 2
        );
        if (!neighborCandidate.equals(pos) && level.hasChunkAt(neighborCandidate)
                && isArcNeighborTarget(level.getBlockState(neighborCandidate))
                && hasExposedFace(level, neighborCandidate)) {
            end = Vec3.atCenterOf(neighborCandidate).add(faceOffset);
        }
        if (end == null) {
            double ex = face.getAxis() == Direction.Axis.X
                    ? (level.random.nextBoolean() ? face.getStepX() * 0.54D : (level.random.nextDouble() - 0.5D) * 0.5D)
                    : (level.random.nextDouble() - 0.5D) * 1.1D;
            double ey = face.getAxis() == Direction.Axis.Y
                    ? (level.random.nextBoolean() ? face.getStepY() * 0.54D : (level.random.nextDouble() - 0.5D) * 0.5D)
                    : (level.random.nextDouble() - 0.5D) * 1.1D;
            double ez = face.getAxis() == Direction.Axis.Z
                    ? (level.random.nextBoolean() ? face.getStepZ() * 0.54D : (level.random.nextDouble() - 0.5D) * 0.5D)
                    : (level.random.nextDouble() - 0.5D) * 1.1D;
            end = center.add(ex, ey, ez);
            if (end.distanceToSqr(start) < 0.25D) {
                end = center.add(-faceOffset.x * 1.05D, -faceOffset.y * 1.05D, -faceOffset.z * 1.05D)
                        .add((level.random.nextDouble() - 0.5D) * 0.7D,
                             (level.random.nextDouble() - 0.5D) * 0.7D,
                             (level.random.nextDouble() - 0.5D) * 0.7D);
            }
        }
        StavesElementBridge.drawElectricArc(level, start, end, eternal ? 0.26D : 0.22D, eternal || level.random.nextFloat() < 0.45F);
    }
}
