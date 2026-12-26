package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Shared boss death disintegration renderer (char-to-obsidian -> ragged noise erosion -> rising ash & elemental motes).
 * Uses vanilla {@link RenderType#dragonExplosionAlpha(ResourceLocation)} + {@link RenderType#entityDecal(ResourceLocation)}
 * so it automatically conforms to every boss model geometry and animation pose without extra shaderpacks or model edits.
 */
public final class BossDeathDissolveHelper {
    public static final ResourceLocation DISSOLVE_NOISE =
            TeyvatBossesConstants.id("textures/vfx/death_dissolve_noise.png");

    private static final float CHAR_R = 0.055F;
    private static final float CHAR_G = 0.055F;
    private static final float CHAR_B = 0.075F;
    private static final Vector3f ASH_COLOR = new Vector3f(0.06F, 0.06F, 0.08F);

    private static final Map<Entity, Integer> LAST_PARTICLE_TICK = new WeakHashMap<>();
    private static final Map<Entity, Boolean> PLAYED_DISSOLVE_SFX = new WeakHashMap<>();

    private BossDeathDissolveHelper() {}

    public static float computeProgress(float elapsedTicks, float startTick, float endTick) {
        if (endTick <= startTick) return 0.0F;
        return Mth.clamp((elapsedTicks - startTick) / (endTick - startTick), 0.0F, 1.0F);
    }

    /**
     * Scales emissive layer alpha: brief elemental flare at death onset, then fades cleanly to 0 before erosion starts.
     */
    public static float emissiveScale(float progress) {
        if (progress <= 0.001F) return 1.0F;
        if (progress < 0.10F) return 1.0F + 0.35F * (progress / 0.10F);
        if (progress < 0.34F) return Mth.clamp(1.35F * (1.0F - (progress - 0.10F) / 0.24F), 0.0F, 1.35F);
        return 0.0F;
    }

    public static int scaleAlpha(int argb, float scale) {
        int a = Mth.clamp((int) (((argb >>> 24) & 0xFF) * scale), 0, 255);
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    public static int scaleRgb(int argb, float scale) {
        int a = (argb >>> 24) & 0xFF;
        int r = Mth.clamp((int) (((argb >> 16) & 0xFF) * scale), 0, 255);
        int g = Mth.clamp((int) (((argb >> 8) & 0xFF) * scale), 0, 255);
        int b = Mth.clamp((int) ((argb & 0xFF) * scale), 0, 255);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static float smoothstep(float e0, float e1, float x) {
        float t = Mth.clamp((x - e0) / Math.max(1.0E-5F, e1 - e0), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    public static void renderModel(
            EntityModel<?> model,
            ResourceLocation bodyTexture,
            RenderType normalRenderType,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int overlay,
            int baseArgb,
            float progress
    ) {
        if (progress <= 0.001F) {
            VertexConsumer vc = buffer.getBuffer(normalRenderType);
            model.renderToBuffer(poseStack, vc, packedLight, overlay, baseArgb);
            return;
        }

        // Stage 1 (0 -> 0.34): rapid darken/char toward deep obsidian charcoal
        if (progress < 0.34F) {
            float t = smoothstep(0.0F, 0.34F, progress);
            float baseR = ((baseArgb >> 16) & 0xFF) / 255.0F;
            float baseG = ((baseArgb >> 8) & 0xFF) / 255.0F;
            float baseB = (baseArgb & 0xFF) / 255.0F;
            float baseA = ((baseArgb >>> 24) & 0xFF) / 255.0F;
            int r = Mth.clamp((int) (Mth.lerp(t, baseR, CHAR_R) * 255.0F), 0, 255);
            int g = Mth.clamp((int) (Mth.lerp(t, baseG, CHAR_G) * 255.0F), 0, 255);
            int b = Mth.clamp((int) (Mth.lerp(t, baseB, CHAR_B) * 255.0F), 0, 255);
            int a = Mth.clamp((int) (baseA * 255.0F), 0, 255);
            int charColor = (a << 24) | (r << 16) | (g << 8) | b;
            int effOverlay = (t > 0.25F) ? OverlayTexture.NO_OVERLAY : overlay;
            VertexConsumer vc = buffer.getBuffer(normalRenderType);
            model.renderToBuffer(poseStack, vc, packedLight, effOverlay, charColor);
            return;
        }

        // Stage 2 (0.34 -> 1.0): ragged ash erosion using noise alpha-clipping + obsidian decal pass
        float u = Mth.clamp((progress - 0.34F) / 0.64F, 0.0F, 1.0F);
        float dissolve = u * (0.42F + 0.58F * u);
        if (dissolve >= 0.996F) {
            return;
        }

        int maskAlpha = Mth.clamp((int) (dissolve * 255.0F), 3, 254);
        int maskColor = (maskAlpha << 24) | 0x00FFFFFF;
        RenderType alphaType = RenderType.dragonExplosionAlpha(DISSOLVE_NOISE);
        VertexConsumer alphaVc = buffer.getBuffer(alphaType);
        model.renderToBuffer(poseStack, alphaVc, packedLight, OverlayTexture.NO_OVERLAY, maskColor);
        if (buffer instanceof MultiBufferSource.BufferSource bs) {
            bs.endBatch(alphaType);
        }

        int charColor = (0xFF << 24)
                | ((int) (CHAR_R * 255.0F) << 16)
                | ((int) (CHAR_G * 255.0F) << 8)
                | (int) (CHAR_B * 255.0F);
        VertexConsumer decalVc = buffer.getBuffer(RenderType.entityDecal(bodyTexture));
        model.renderToBuffer(poseStack, decalVc, packedLight, OverlayTexture.NO_OVERLAY, charColor);
    }

    /**
     * Spawns rising obsidian ash dust and elemental motes once per client tick during disintegration,
     * plus a subtle one-shot ash-dissipation sound as erosion begins.
     */
    public static void tickClientParticles(Entity entity, float progress, int accentRgb) {
        if (progress <= 0.02F || progress >= 0.99F) {
            if (progress <= 0.001F) {
                PLAYED_DISSOLVE_SFX.remove(entity);
                LAST_PARTICLE_TICK.remove(entity);
            }
            return;
        }

        Level level = entity.level();
        if (progress >= 0.28F && !Boolean.TRUE.equals(PLAYED_DISSOLVE_SFX.put(entity, Boolean.TRUE))) {
            level.playLocalSound(
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.4D, entity.getZ(),
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.75F, 0.65F, false
            );
            level.playLocalSound(
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.3D, entity.getZ(),
                    SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 0.85F, 0.55F, false
            );
        }

        Integer prevTick = LAST_PARTICLE_TICK.get(entity);
        if (prevTick != null && prevTick == entity.tickCount) {
            return;
        }
        LAST_PARTICLE_TICK.put(entity, entity.tickCount);

        RandomSource rng = entity.getRandom();
        AABB box = entity.getBoundingBox();
        double cx = (box.minX + box.maxX) * 0.5D;
        double cz = (box.minZ + box.maxZ) * 0.5D;
        double halfX = Math.max(0.5D, (box.maxX - box.minX) * 0.52D);
        double halfZ = Math.max(0.5D, (box.maxZ - box.minZ) * 0.52D);
        double h = Math.max(0.8D, box.maxY - box.minY);

        int ashCount = (progress < 0.34F) ? 4 : 9;
        for (int i = 0; i < ashCount; i++) {
            double px = cx + (rng.nextDouble() * 2.0D - 1.0D) * halfX;
            double py = box.minY + rng.nextDouble() * h * 0.72D;
            double pz = cz + (rng.nextDouble() * 2.0D - 1.0D) * halfZ;
            double vx = (rng.nextDouble() - 0.5D) * 0.035D;
            double vy = 0.05D + rng.nextDouble() * 0.08D;
            double vz = (rng.nextDouble() - 0.5D) * 0.035D;
            float scale = 0.75F + rng.nextFloat() * 0.48F;
            level.addParticle(new DustParticleOptions(ASH_COLOR, scale), px, py, pz, vx, vy, vz);
            if (i % 2 == 0) {
                level.addParticle(ParticleTypes.ASH, px, py, pz, vx * 0.8D, vy * 0.9D, vz * 0.8D);
            }
            if (i % 3 == 0 && progress >= 0.25F) {
                level.addParticle(ParticleTypes.SMOKE, px, py, pz, vx * 0.5D, vy * 0.7D, vz * 0.5D);
            }
        }

        if (progress <= 0.58F) {
            float ar = ((accentRgb >> 16) & 0xFF) / 255.0F;
            float ag = ((accentRgb >> 8) & 0xFF) / 255.0F;
            float ab = (accentRgb & 0xFF) / 255.0F;
            Vector3f accent = new Vector3f(ar, ag, ab);
            int moteCount = (progress < 0.28F) ? 5 : 2;
            for (int i = 0; i < moteCount; i++) {
                double px = cx + (rng.nextDouble() * 2.0D - 1.0D) * halfX;
                double py = box.minY + rng.nextDouble() * h * 0.80D;
                double pz = cz + (rng.nextDouble() * 2.0D - 1.0D) * halfZ;
                double vy = 0.06D + rng.nextDouble() * 0.11D;
                level.addParticle(new DustParticleOptions(accent, 0.70F + rng.nextFloat() * 0.35F),
                        px, py, pz, (rng.nextDouble() - 0.5D) * 0.05D, vy, (rng.nextDouble() - 0.5D) * 0.05D);
            }
        }
    }
}
