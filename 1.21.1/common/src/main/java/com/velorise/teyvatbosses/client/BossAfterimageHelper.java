package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Lightweight client-only speed afterimage trail renderer for dashing/lunging bosses.
 * Stores up to 5 recent world-space pose snapshots per entity ID and renders fading additive
 * silhouettes behind the boss during high-speed attacks.
 */
public final class BossAfterimageHelper {
    private static final int MAX_SNAPSHOTS = 5;
    private static final int MAX_AGE_TICKS = 11;
    private static final int PRUNE_AFTER_TICKS = 30;

    private static final Map<Integer, Deque<Snapshot>> TRAILS = new HashMap<>();
    private static final Map<Integer, Integer> LAST_SAMPLE_TICK = new HashMap<>();
    private static ClientLevel lastLevel;
    private static int clientTickCounter;

    private BossAfterimageHelper() {}

    @FunctionalInterface
    public interface AfterimageDrawer {
        void draw(PoseStack poseStack, VertexConsumer vc, float r, float g, float b, float a);
    }

    private static final class Snapshot {
        final double x, y, z;
        final float yaw;
        final int tick;

        Snapshot(double x, double y, double z, float yaw, int tick) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.tick = tick;
        }
    }

    private static void ensureLevelFresh() {
        ClientLevel lvl = Minecraft.getInstance().level;
        if (lvl != lastLevel) {
            TRAILS.clear();
            LAST_SAMPLE_TICK.clear();
            lastLevel = lvl;
            clientTickCounter = 0;
        }
    }

    public static void clientTick() {
        ensureLevelFresh();
        clientTickCounter++;
        if (TRAILS.isEmpty()) return;
        Iterator<Map.Entry<Integer, Deque<Snapshot>>> it = TRAILS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Deque<Snapshot>> entry = it.next();
            Deque<Snapshot> q = entry.getValue();
            while (!q.isEmpty() && (clientTickCounter - q.peekFirst().tick) > MAX_AGE_TICKS) {
                q.removeFirst();
            }
            if (q.isEmpty()) {
                int last = LAST_SAMPLE_TICK.getOrDefault(entry.getKey(), -999);
                if (clientTickCounter - last > PRUNE_AFTER_TICKS) {
                    it.remove();
                    LAST_SAMPLE_TICK.remove(entry.getKey());
                }
            }
        }
    }

    /** Records a snapshot when {@code active} is true and at least {@code sampleIntervalTicks} have passed. */
    public static void record(LivingEntity entity, float bodyYaw, boolean active, int sampleIntervalTicks) {
        if (!active || entity == null) return;
        ensureLevelFresh();
        int id = entity.getId();
        int last = LAST_SAMPLE_TICK.getOrDefault(id, -999);
        if (clientTickCounter - last < Math.max(1, sampleIntervalTicks)) return;
        Deque<Snapshot> q = TRAILS.computeIfAbsent(id, k -> new ArrayDeque<>());
        q.addLast(new Snapshot(entity.getX(), entity.getY(), entity.getZ(), bodyYaw, clientTickCounter));
        while (q.size() > MAX_SNAPSHOTS) {
            q.removeFirst();
        }
        LAST_SAMPLE_TICK.put(id, clientTickCounter);
    }

    /**
     * Renders fading additive ghost silhouettes relative to the entity's current root position.
     * Call at the end of the boss renderer's {@code render(...)} method (in world-aligned space,
     * before model scale/rotate transforms are applied).
     */
    public static void renderAfterimages(
            LivingEntity entity,
            float partialTicks,
            float modelScale,
            PoseStack poseStack,
            MultiBufferSource buffer,
            ResourceLocation texture,
            int rgb,
            float maxAlpha,
            AfterimageDrawer drawer
    ) {
        if (entity == null || drawer == null) return;
        Deque<Snapshot> q = TRAILS.get(entity.getId());
        if (q == null || q.isEmpty()) return;

        double curX = Mth.lerp(partialTicks, entity.xo, entity.getX());
        double curY = Mth.lerp(partialTicks, entity.yo, entity.getY());
        double curZ = Mth.lerp(partialTicks, entity.zo, entity.getZ());
        float cr = ((rgb >> 16) & 0xFF) / 255.0F;
        float cg = ((rgb >> 8) & 0xFF) / 255.0F;
        float cb = (rgb & 0xFF) / 255.0F;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(texture));

        for (Snapshot snap : q) {
            float age = (clientTickCounter - snap.tick) + partialTicks;
            if (age < 0.8F || age > MAX_AGE_TICKS) continue;
            Vec3 delta = new Vec3(snap.x - curX, snap.y - curY, snap.z - curZ);
            if (delta.lengthSqr() < 0.04D) continue;
            float norm = 1.0F - (age / (float) MAX_AGE_TICKS);
            float alpha = maxAlpha * (float) Math.pow(Mth.clamp(norm, 0.0F, 1.0F), 1.4D);
            if (alpha <= 0.015F) continue;

            poseStack.pushPose();
            poseStack.translate(delta.x, delta.y, delta.z);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - snap.yaw));
            poseStack.scale(-modelScale, -modelScale, modelScale);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            drawer.draw(poseStack, vc, cr, cg, cb, alpha);
            poseStack.popPose();
        }
    }
}
