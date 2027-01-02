package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.entity.BossClientBridge;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Lightweight client-only world-space pixel-art multi-layer VFX engine.
 * Combines 22 crisp nearest-neighbor pixel sprite sheets (including 9 bespoke multi-color
 * elemental flipbooks and a 4x4 elemental mote atlas), real 3D tumbling terrain debris,
 * automatic ground-snapping, and sustained seismic camera tremor.
 */
public final class BossWorldVfxManager {
    private static final int MAX_EFFECTS = 360;
    private static final int MAX_MOTES = 512;
    private static final int MAX_BLOCKS = 160;

    // Shared monochrome pixel primitives (tinted by RGB)
    private static final ResourceLocation TEX_RING = TeyvatBossesConstants.id("textures/vfx/vfx_shockwave_ring.png");
    private static final ResourceLocation TEX_RING_THIN = TeyvatBossesConstants.id("textures/vfx/vfx_ring_thin.png");
    private static final ResourceLocation TEX_FLASH = TeyvatBossesConstants.id("textures/vfx/vfx_impact_flash.png");
    private static final ResourceLocation TEX_BURST = TeyvatBossesConstants.id("textures/vfx/vfx_burst_sheet.png");
    private static final ResourceLocation TEX_DUST = TeyvatBossesConstants.id("textures/vfx/vfx_dust_puff.png");
    private static final ResourceLocation TEX_CRACK = TeyvatBossesConstants.id("textures/vfx/vfx_ground_crack.png");
    private static final ResourceLocation TEX_SLASH = TeyvatBossesConstants.id("textures/vfx/vfx_slash_arc.png");
    private static final ResourceLocation TEX_PILLAR = TeyvatBossesConstants.id("textures/vfx/vfx_pillar_sheet.png");
    private static final ResourceLocation TEX_LIGHTNING = TeyvatBossesConstants.id("textures/vfx/vfx_lightning_sheet.png");
    private static final ResourceLocation TEX_RUNE = TeyvatBossesConstants.id("textures/vfx/vfx_rune_ring.png");
    private static final ResourceLocation TEX_SHARD = TeyvatBossesConstants.id("textures/vfx/vfx_shard_sheet.png");
    private static final ResourceLocation TEX_WAVE = TeyvatBossesConstants.id("textures/vfx/vfx_wave_crest.png");

    // Bespoke multi-color elemental flipbooks & mote atlas (rendered with white tint so true colors shine)
    private static final ResourceLocation TEX_PYRO_BLAST = TeyvatBossesConstants.id("textures/vfx/vfx_pyro_blast.png");
    private static final ResourceLocation TEX_PYRO_SLASH = TeyvatBossesConstants.id("textures/vfx/vfx_pyro_slash.png");
    private static final ResourceLocation TEX_CRYO_BURST = TeyvatBossesConstants.id("textures/vfx/vfx_cryo_burst.png");
    private static final ResourceLocation TEX_HYDRO_BURST = TeyvatBossesConstants.id("textures/vfx/vfx_hydro_burst.png");
    private static final ResourceLocation TEX_ELECTRO_STRIKE = TeyvatBossesConstants.id("textures/vfx/vfx_electro_strike.png");
    private static final ResourceLocation TEX_ANEMO_VORTEX = TeyvatBossesConstants.id("textures/vfx/vfx_anemo_vortex.png");
    private static final ResourceLocation TEX_DENDRO_BLOOM = TeyvatBossesConstants.id("textures/vfx/vfx_dendro_bloom.png");
    private static final ResourceLocation TEX_GEO_RUPTURE = TeyvatBossesConstants.id("textures/vfx/vfx_geo_rupture.png");
    private static final ResourceLocation TEX_RUIN_PLASMA = TeyvatBossesConstants.id("textures/vfx/vfx_ruin_plasma.png");
    private static final ResourceLocation TEX_ELEMENT_MOTES = TeyvatBossesConstants.id("textures/vfx/vfx_element_motes.png");

    private static final List<VfxEffect> EFFECTS = new ArrayList<>();
    private static final List<MoteParticle> MOTES = new ArrayList<>();
    private static final List<FlyingBlock> FLYING_BLOCKS = new ArrayList<>();
    private static final Random RNG = new Random();
    private static ClientLevel lastLevel;

    private BossWorldVfxManager() {}

    private enum Kind {
        FLASH,
        RING,
        RING_THIN,
        RUNE,
        BURST,
        DUST,
        CRACK,
        SLASH,
        PILLAR,
        LIGHTNING,
        SHARD,
        WAVE,
        PYRO_BLAST,
        PYRO_SLASH,
        CRYO_BURST,
        HYDRO_BURST,
        ELECTRO_STRIKE,
        ANEMO_VORTEX,
        DENDRO_BLOOM,
        GEO_RUPTURE,
        RUIN_PLASMA
    }

    private static final class VfxEffect {
        final Kind kind;
        double x, y, z;
        double vx, vy, vz;
        final float startSize;
        final float endSize;
        final float yawDeg;
        final float pitchDeg;
        final float rollDeg;
        final float spinPerTick;
        final int rgb;
        final float startAlpha;
        final int maxAge;
        final int frameIdx;
        final boolean additive;
        int age;

        VfxEffect(
                Kind kind, double x, double y, double z,
                double vx, double vy, double vz,
                float startSize, float endSize,
                float yawDeg, float pitchDeg, float rollDeg, float spinPerTick,
                int rgb, float startAlpha, int maxAge, int frameIdx, boolean additive
        ) {
            this.kind = kind;
            this.x = x;
            this.y = y;
            this.z = z;
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.startSize = startSize;
            this.endSize = endSize;
            this.yawDeg = yawDeg;
            this.pitchDeg = pitchDeg;
            this.rollDeg = rollDeg;
            this.spinPerTick = spinPerTick;
            this.rgb = rgb;
            this.startAlpha = startAlpha;
            this.maxAge = Math.max(1, maxAge);
            this.frameIdx = frameIdx;
            this.additive = additive;
        }
    }

    private static final class MoteParticle {
        final int elementId;
        final int tileIdx;
        double x, y, z;
        double vx, vy, vz;
        final double originX, originZ;
        final float startSize;
        final float endSize;
        final float rollDeg;
        final float spinPerTick;
        final int maxAge;
        int age;

        MoteParticle(
                int elementId, int tileIdx, double x, double y, double z,
                double vx, double vy, double vz, double originX, double originZ,
                float startSize, float endSize, float rollDeg, float spinPerTick, int maxAge
        ) {
            this.elementId = elementId;
            this.tileIdx = tileIdx;
            this.x = x;
            this.y = y;
            this.z = z;
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.originX = originX;
            this.originZ = originZ;
            this.startSize = startSize;
            this.endSize = endSize;
            this.rollDeg = rollDeg;
            this.spinPerTick = spinPerTick;
            this.maxAge = Math.max(4, maxAge);
        }
    }

    private static final class FlyingBlock {
        final BlockState state;
        double x, y, z;
        double vx, vy, vz;
        float rotX, rotY, rotZ;
        final float vRotX, vRotY, vRotZ;
        final float baseScale;
        final int maxAge;
        int age;

        FlyingBlock(
                BlockState state, double x, double y, double z,
                double vx, double vy, double vz,
                float rotX, float rotY, float rotZ,
                float vRotX, float vRotY, float vRotZ,
                float baseScale, int maxAge
        ) {
            this.state = state;
            this.x = x;
            this.y = y;
            this.z = z;
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.rotX = rotX;
            this.rotY = rotY;
            this.rotZ = rotZ;
            this.vRotX = vRotX;
            this.vRotY = vRotY;
            this.vRotZ = vRotZ;
            this.baseScale = baseScale;
            this.maxAge = Math.max(12, maxAge);
        }
    }

    private static void ensureLevelFresh() {
        ClientLevel lvl = Minecraft.getInstance().level;
        if (lvl != lastLevel) {
            EFFECTS.clear();
            MOTES.clear();
            FLYING_BLOCKS.clear();
            lastLevel = lvl;
        }
    }

    private static void add(VfxEffect fx) {
        ensureLevelFresh();
        if (lastLevel == null) return;
        if (EFFECTS.size() >= MAX_EFFECTS) {
            EFFECTS.remove(0);
        }
        EFFECTS.add(fx);
    }

    /** Snaps world-space floor VFX cleanly down onto solid ground or liquid surface within 10 blocks. */
    public static Vec3 snapToGround(Vec3 pos) {
        ClientLevel lvl = Minecraft.getInstance().level;
        if (lvl == null) return pos;
        BlockPos.MutableBlockPos bp = BlockPos.containing(pos.x, pos.y + 1.5D, pos.z).mutable();
        for (int i = 0; i < 10; i++) {
            BlockState st = lvl.getBlockState(bp);
            boolean solid = !st.isAir() && st.blocksMotion();
            boolean fluidTop = !st.getFluidState().isEmpty() && lvl.getBlockState(bp.above()).isAir();
            if (solid || fluidTop) {
                return new Vec3(pos.x, bp.getY() + 1.0D, pos.z);
            }
            bp.move(0, -1, 0);
        }
        return pos;
    }

    public static void clientTick() {
        ensureLevelFresh();
        if (!EFFECTS.isEmpty()) {
            Iterator<VfxEffect> it = EFFECTS.iterator();
            while (it.hasNext()) {
                VfxEffect fx = it.next();
                fx.age++;
                if (fx.age >= fx.maxAge) {
                    it.remove();
                    continue;
                }
                fx.x += fx.vx;
                fx.y += fx.vy;
                fx.z += fx.vz;
                if (fx.kind == Kind.DUST) {
                    fx.vx *= 0.88D;
                    fx.vz *= 0.88D;
                    fx.vy *= 0.94D;
                } else if (fx.kind == Kind.SHARD) {
                    fx.vy -= 0.042D;
                    fx.vx *= 0.96D;
                    fx.vz *= 0.96D;
                } else if (fx.kind == Kind.WAVE) {
                    fx.vx *= 0.91D;
                    fx.vz *= 0.91D;
                    fx.vy *= 0.92D;
                }
            }
        }
        if (!MOTES.isEmpty()) {
            Iterator<MoteParticle> mit = MOTES.iterator();
            while (mit.hasNext()) {
                MoteParticle m = mit.next();
                m.age++;
                if (m.age >= m.maxAge) {
                    mit.remove();
                    continue;
                }
                m.x += m.vx;
                m.y += m.vy;
                m.z += m.vz;
                switch (m.elementId) {
                    case BossClientBridge.ELEM_PYRO -> {
                        m.vy += 0.008D;
                        m.vx *= 0.94D;
                        m.vz *= 0.94D;
                    }
                    case BossClientBridge.ELEM_GEO, BossClientBridge.ELEM_HYDRO -> {
                        m.vy -= 0.025D;
                        m.vx *= 0.96D;
                        m.vz *= 0.96D;
                    }
                    case BossClientBridge.ELEM_CRYO, BossClientBridge.ELEM_DENDRO -> {
                        m.vy -= 0.004D;
                        m.vx = m.vx * 0.95D + Math.sin((m.age + m.tileIdx * 7) * 0.35D) * 0.006D;
                        m.vz = m.vz * 0.95D + Math.cos((m.age + m.tileIdx * 5) * 0.31D) * 0.006D;
                    }
                    case BossClientBridge.ELEM_ELECTRO -> {
                        m.vx = m.vx * 0.85D + (RNG.nextDouble() - 0.5D) * 0.032D;
                        m.vy = m.vy * 0.85D + (RNG.nextDouble() - 0.5D) * 0.025D;
                        m.vz = m.vz * 0.85D + (RNG.nextDouble() - 0.5D) * 0.032D;
                    }
                    case BossClientBridge.ELEM_ANEMO -> {
                        double dx = m.x - m.originX;
                        double dz = m.z - m.originZ;
                        double len = Math.sqrt(dx * dx + dz * dz);
                        if (len > 0.05D) {
                            m.vx += (-dz / len) * 0.018D;
                            m.vz += (dx / len) * 0.018D;
                        }
                        m.vx *= 0.91D;
                        m.vz *= 0.91D;
                        m.vy *= 0.95D;
                    }
                    default -> { // ELEM_RUIN
                        m.vx *= 0.90D;
                        m.vy *= 0.92D;
                        m.vz *= 0.90D;
                    }
                }
            }
        }
        if (!FLYING_BLOCKS.isEmpty()) {
            Iterator<FlyingBlock> bit = FLYING_BLOCKS.iterator();
            while (bit.hasNext()) {
                FlyingBlock fb = bit.next();
                fb.age++;
                if (fb.age >= fb.maxAge) {
                    bit.remove();
                    continue;
                }
                fb.x += fb.vx;
                fb.y += fb.vy;
                fb.z += fb.vz;
                fb.vy -= 0.058D;
                fb.vx *= 0.97D;
                fb.vz *= 0.97D;
                fb.rotX += fb.vRotX;
                fb.rotY += fb.vRotY;
                fb.rotZ += fb.vRotZ;
            }
        }
    }

    /** Spawns real client-side tumbling 3D terrain blocks sampled around the impact point (zero map griefing). */
    public static void spawnTerrainDebris(Vec3 center, int count, float radius, float launchSpeed) {
        ensureLevelFresh();
        ClientLevel lvl = lastLevel;
        if (lvl == null || count <= 0) return;
        int n = Math.min(24, count);
        BlockPos.MutableBlockPos bp = new BlockPos.MutableBlockPos();
        for (int i = 0; i < n; i++) {
            double ang = (Math.PI * 2.0D * i) / n + (RNG.nextDouble() - 0.5D) * 0.42D;
            double r = radius * (0.40D + RNG.nextDouble() * 0.60D);
            double sx = center.x + Math.cos(ang) * r;
            double sz = center.z + Math.sin(ang) * r;
            BlockState found = null;
            int foundY = (int) Math.floor(center.y);
            int startY = (int) Math.floor(center.y + 2.0D);
            for (int dy = 0; dy <= 5; dy++) {
                bp.set(Mth.floor(sx), startY - dy, Mth.floor(sz));
                BlockState st = lvl.getBlockState(bp);
                if (!st.isAir() && st.blocksMotion() && st.getFluidState().isEmpty() && !st.hasBlockEntity()) {
                    found = st;
                    foundY = bp.getY();
                    break;
                }
            }
            if (found == null) continue;
            if (FLYING_BLOCKS.size() >= MAX_BLOCKS) {
                FLYING_BLOCKS.remove(0);
            }
            double radSpd = launchSpeed * (0.28D + RNG.nextDouble() * 0.42D);
            double vx = Math.cos(ang) * radSpd;
            double vz = Math.sin(ang) * radSpd;
            double vy = Mth.clamp(launchSpeed, 0.24F, 0.44F) * (0.58D + RNG.nextDouble() * 0.38D);
            float scale = 0.48F + RNG.nextFloat() * 0.36F;
            int life = 22 + RNG.nextInt(13);
            FLYING_BLOCKS.add(new FlyingBlock(
                    found, sx, foundY + 0.85D, sz, vx, vy, vz,
                    RNG.nextFloat() * 360.0F, RNG.nextFloat() * 360.0F, RNG.nextFloat() * 360.0F,
                    (RNG.nextFloat() - 0.5F) * 24.0F + (RNG.nextBoolean() ? 8.0F : -8.0F),
                    (RNG.nextFloat() - 0.5F) * 20.0F,
                    (RNG.nextFloat() - 0.5F) * 24.0F,
                    scale, life
            ));
        }
    }

    /** Spawns bespoke multi-color elemental pixel motes from the 4x4 vfx_element_motes.png atlas. */
    public static void spawnElementMotes(Vec3 pos, int elementId, int count, float spread, float speed) {
        ensureLevelFresh();
        if (lastLevel == null || count <= 0) return;
        int elem = Mth.clamp(elementId, 0, 7);
        int row = elem / 2;
        int baseCol = (elem % 2) * 2;
        int n = Math.min(28, count);
        for (int i = 0; i < n; i++) {
            if (MOTES.size() >= MAX_MOTES) {
                MOTES.remove(0);
            }
            int tileIdx = row * 4 + baseCol + RNG.nextInt(2);
            double ox = (RNG.nextDouble() - 0.5D) * 2.0D * spread;
            double oy = (RNG.nextDouble() - 0.35D) * spread;
            double oz = (RNG.nextDouble() - 0.5D) * 2.0D * spread;
            double ang = RNG.nextDouble() * Math.PI * 2.0D;
            double hSpd = speed * (0.45D + RNG.nextDouble() * 0.75D);
            double vx = Math.cos(ang) * hSpd;
            double vz = Math.sin(ang) * hSpd;
            double vy;
            int maxAge;
            float size;
            switch (elem) {
                case BossClientBridge.ELEM_PYRO -> {
                    vy = 0.04D + RNG.nextDouble() * (speed * 0.9D + 0.07D);
                    maxAge = 12 + RNG.nextInt(10);
                    size = 0.42F + RNG.nextFloat() * 0.32F;
                }
                case BossClientBridge.ELEM_ELECTRO -> {
                    vy = (RNG.nextDouble() - 0.3D) * speed * 1.1D;
                    maxAge = 6 + RNG.nextInt(6);
                    size = 0.48F + RNG.nextFloat() * 0.30F;
                }
                case BossClientBridge.ELEM_GEO, BossClientBridge.ELEM_HYDRO -> {
                    vy = 0.14D + RNG.nextDouble() * (speed * 1.1D + 0.12D);
                    maxAge = 14 + RNG.nextInt(10);
                    size = 0.40F + RNG.nextFloat() * 0.28F;
                }
                case BossClientBridge.ELEM_ANEMO -> {
                    vy = 0.02D + RNG.nextDouble() * 0.06D;
                    maxAge = 13 + RNG.nextInt(9);
                    size = 0.46F + RNG.nextFloat() * 0.30F;
                }
                case BossClientBridge.ELEM_CRYO, BossClientBridge.ELEM_DENDRO -> {
                    vy = -0.01D + RNG.nextDouble() * 0.07D;
                    maxAge = 18 + RNG.nextInt(14);
                    size = 0.38F + RNG.nextFloat() * 0.28F;
                }
                default -> { // ELEM_RUIN
                    vy = (RNG.nextDouble() - 0.25D) * speed * 1.2D;
                    maxAge = 10 + RNG.nextInt(8);
                    size = 0.44F + RNG.nextFloat() * 0.26F;
                }
            }
            MOTES.add(new MoteParticle(
                    elem, tileIdx, pos.x + ox, pos.y + oy, pos.z + oz,
                    vx, vy, vz, pos.x, pos.z,
                    size, size * 0.28F, RNG.nextFloat() * 360.0F, (RNG.nextFloat() - 0.5F) * 16.0F,
                    maxAge
            ));
        }
    }

    public static void spawnFlash(Vec3 pos, int rgb, float startSize, float endSize, int maxAge) {
        add(new VfxEffect(Kind.FLASH, pos.x, pos.y, pos.z, 0, 0, 0,
                startSize * 0.50F, endSize * 0.46F, 0, 0, RNG.nextFloat() * 360.0F, 3.0F,
                rgb, 0.92F, maxAge, 0, true));
    }

    public static void spawnShockwaveRing(Vec3 pos, int rgb, float startSize, float endSize, int maxAge) {
        add(new VfxEffect(Kind.RING, pos.x, pos.y, pos.z, 0, 0, 0,
                startSize, endSize, RNG.nextFloat() * 360.0F, 0, 0, 1.8F,
                rgb, 0.96F, maxAge, 0, true));
    }

    public static void spawnThinRing(Vec3 pos, int rgb, float startSize, float endSize, int maxAge) {
        add(new VfxEffect(Kind.RING_THIN, pos.x, pos.y, pos.z, 0, 0, 0,
                startSize, endSize, RNG.nextFloat() * 360.0F, 0, 0, -2.5F,
                rgb, 0.92F, maxAge, 0, true));
    }

    public static void spawnGroundRune(Vec3 pos, int rgb, float startSize, float endSize, float spinPerTick, int maxAge) {
        add(new VfxEffect(Kind.RUNE, pos.x, pos.y + 0.05D, pos.z, 0, 0, 0,
                startSize, endSize, RNG.nextFloat() * 360.0F, 0, 0, spinPerTick,
                rgb, 0.90F, maxAge, 0, true));
    }

    public static void spawnFlipbookBurst(Vec3 pos, int rgb, float startSize, float endSize, int maxAge) {
        add(new VfxEffect(Kind.BURST, pos.x, pos.y, pos.z, 0, 0.025D, 0,
                startSize, endSize, 0, 0, RNG.nextFloat() * 360.0F, 1.2F,
                rgb, 0.98F, maxAge, 0, true));
    }

    private static void spawnBespokeBurst(Kind kind, Vec3 pos, float startSize, float endSize, int maxAge) {
        add(new VfxEffect(kind, pos.x, pos.y, pos.z, 0, 0.02D, 0,
                startSize, endSize, 0, 0, RNG.nextFloat() * 360.0F, 0.9F,
                0xFFFFFF, 1.0F, maxAge, 0, true));
    }

    public static void spawnDustRing(Vec3 pos, int rgb, int count, float radius, float speed, float startSize, float endSize, int maxAge) {
        for (int i = 0; i < count; i++) {
            double ang = (Math.PI * 2.0D * i) / count + (RNG.nextDouble() - 0.5D) * 0.25D;
            double sx = pos.x + Math.cos(ang) * radius * 0.35D;
            double sz = pos.z + Math.sin(ang) * radius * 0.35D;
            double vx = Math.cos(ang) * speed * (0.85D + RNG.nextDouble() * 0.35D);
            double vz = Math.sin(ang) * speed * (0.85D + RNG.nextDouble() * 0.35D);
            double vy = 0.035D + RNG.nextDouble() * 0.055D;
            add(new VfxEffect(Kind.DUST, sx, pos.y + 0.35D, sz, vx, vy, vz,
                    startSize, endSize, 0, 0, RNG.nextFloat() * 360.0F, (RNG.nextFloat() - 0.5F) * 2.8F,
                    rgb, 0.85F, maxAge + RNG.nextInt(6), i % 4, false));
        }
    }

    public static void spawnGroundCrack(Vec3 pos, int rgb, float size, int maxAge) {
        add(new VfxEffect(Kind.CRACK, pos.x, pos.y + 0.04D, pos.z, 0, 0, 0,
                size, size, RNG.nextFloat() * 360.0F, 0, 0, 0,
                rgb, 0.95F, maxAge, 0, false));
    }

    public static void spawnPillar(Vec3 pos, int rgb, float widthStart, float widthEnd, int maxAge) {
        add(new VfxEffect(Kind.PILLAR, pos.x, pos.y, pos.z, 0, 0, 0,
                widthStart, widthEnd, RNG.nextFloat() * 360.0F, 0, 0, 0,
                rgb, 0.96F, maxAge, 0, true));
    }

    public static void spawnLightningBolt(Vec3 pos, int rgb, float width, int maxAge) {
        add(new VfxEffect(Kind.LIGHTNING, pos.x, pos.y, pos.z, 0, 0, 0,
                width, width * 1.15F, RNG.nextFloat() * 360.0F, 0, 0, 0,
                rgb, 1.0F, maxAge, RNG.nextInt(4), true));
    }

    public static void spawnShards(Vec3 pos, int primaryRgb, int coreRgb, int count, float speed, float size, int maxAge, boolean useRockFrame) {
        for (int i = 0; i < count; i++) {
            double ang = (Math.PI * 2.0D * i) / count + (RNG.nextDouble() - 0.5D) * 0.45D;
            double spd = speed * (0.55D + RNG.nextDouble() * 0.75D);
            double vx = Math.cos(ang) * spd;
            double vz = Math.sin(ang) * spd;
            double vy = 0.14D + RNG.nextDouble() * 0.20D;
            int col = (i % 3 == 0) ? coreRgb : primaryRgb;
            int fIdx = useRockFrame ? (i % 4) : ((i % 3 == 0) ? 1 : (i % 2 == 0 ? 0 : 3));
            add(new VfxEffect(Kind.SHARD, pos.x, pos.y + 0.45D, pos.z, vx, vy, vz,
                    size * (0.75F + RNG.nextFloat() * 0.55F), size * 0.35F,
                    0, 0, RNG.nextFloat() * 360.0F, (RNG.nextFloat() - 0.5F) * 26.0F,
                    col, 0.98F, maxAge + RNG.nextInt(8), fIdx, true));
        }
    }

    public static void spawnWaveRing(Vec3 pos, int rgb, int count, float radius, float speed, float startSize, float endSize, int maxAge) {
        for (int i = 0; i < count; i++) {
            double ang = (Math.PI * 2.0D * i) / count + (RNG.nextDouble() - 0.5D) * 0.18D;
            double sx = pos.x + Math.cos(ang) * radius;
            double sz = pos.z + Math.sin(ang) * radius;
            double vx = Math.cos(ang) * speed;
            double vz = Math.sin(ang) * speed;
            add(new VfxEffect(Kind.WAVE, sx, pos.y + 0.65D, sz, vx, 0.04D, vz,
                    startSize, endSize, 0, 0, (RNG.nextFloat() - 0.5F) * 18.0F, 0,
                    rgb, 0.92F, maxAge + RNG.nextInt(5), i % 4, true));
        }
    }

    public static void spawnSlashArc(Vec3 pos, float yawDeg, float rollDeg, int rgb, float startSize, float endSize, int maxAge) {
        spawnSlashArc(pos, yawDeg, rollDeg >= 0.0F ? -95.0F : 95.0F, rollDeg, rgb, startSize, endSize, maxAge);
    }

    public static void spawnSlashArc(Vec3 pos, float yawDeg, float sweepDeg, float rollDeg, int rgb, float startRadius, float endRadius, int maxAge) {
        add(new VfxEffect(Kind.SLASH, pos.x, pos.y, pos.z, 0, 0, 0,
                startRadius, endRadius, yawDeg, 138.0F, rollDeg, sweepDeg,
                rgb, 0.98F, maxAge, 0, true));
    }

    /** Bespoke multi-color blazing flame-wing 3D curved slash ribbon for Goldflame Qucusaur. */
    public static void spawnPyroSlashVfx(Vec3 pos, double yOffset, float yawDeg, float sweepDeg, float rollDeg, float radius) {
        Vec3 c = new Vec3(pos.x, pos.y + yOffset, pos.z);
        add(new VfxEffect(Kind.PYRO_SLASH, c.x, c.y, c.z, 0, 0, 0,
                radius * 0.90F, radius * 1.16F, yawDeg, 142.0F, rollDeg, sweepDeg,
                0xFFFFFF, 1.0F, 11, 0, true));
        float rad = yawDeg * Mth.DEG_TO_RAD;
        Vec3 flashPos = c.add(-Mth.sin(rad) * radius * 0.58F, 0.0D, Mth.cos(rad) * radius * 0.58F);
        spawnFlash(flashPos, 0xFFE884, radius * 0.44F, radius * 0.85F, 5);
        spawnElementMotes(flashPos, BossClientBridge.ELEM_PYRO, 10, 0.85F, 0.24F);
    }

    public static void spawnSlashVfx(Vec3 pos, double yOffset, float yawDeg, float sweepDeg, float rollDeg, int primaryRgb, int coreRgb, float radius) {
        Vec3 c = new Vec3(pos.x, pos.y + yOffset, pos.z);
        spawnSlashArc(c, yawDeg, sweepDeg, rollDeg, primaryRgb, radius * 0.88F, radius * 1.08F, 10);
        spawnSlashArc(c, yawDeg, sweepDeg, rollDeg, coreRgb, radius * 0.92F, radius * 1.12F, 8);
        float rad = yawDeg * Mth.DEG_TO_RAD;
        Vec3 flashPos = c.add(-Mth.sin(rad) * radius * 0.58F, 0.0D, Mth.cos(rad) * radius * 0.58F);
        spawnFlash(flashPos, coreRgb, radius * 0.44F, radius * 0.82F, 5);
        spawnShards(flashPos, primaryRgb, coreRgb, 6, 0.24F, 0.55F, 14, false);
    }

    public static void spawnSlashVfx(Vec3 pos, float yawDeg, float rollDeg, int primaryRgb, int coreRgb, float radius) {
        spawnSlashVfx(pos, 1.8D, yawDeg, rollDeg >= 0.0F ? -95.0F : 95.0F, rollDeg, primaryRgb, coreRgb, radius);
    }

    public static void spawnRoarWave(Vec3 pos, int primaryRgb, int coreRgb, float scale) {
        Vec3 g = snapToGround(pos);
        Vec3 c = new Vec3(pos.x, pos.y + 1.85D * scale, pos.z);
        spawnGroundRune(g, primaryRgb, 2.2F * scale, 9.6F * scale, 2.2F, 22);
        spawnShockwaveRing(g.add(0.0D, 0.08D, 0.0D), primaryRgb, 1.6F * scale, 12.2F * scale, 18);
        spawnThinRing(g.add(0.0D, 0.22D, 0.0D), coreRgb, 2.0F * scale, 14.0F * scale, 22);
        spawnFlash(c, coreRgb, 4.4F * scale, 8.6F * scale, 7);
        spawnShards(c, primaryRgb, coreRgb, 8, 0.28F * scale, 0.60F * scale, 16, false);
        BossCameraShake.triggerTremor(pos, Math.min(0.85F, 0.48F * scale), 12, 34.0D);
    }

    public static void spawnHeavyImpact(Vec3 pos, int primaryRgb, int coreRgb, int dustRgb, float scale) {
        Vec3 g = snapToGround(pos);
        Vec3 c = g.add(0.0D, 0.90D * scale, 0.0D);
        spawnGroundCrack(g, primaryRgb, 6.2F * scale, 42);
        spawnGroundRune(g, coreRgb, 2.2F * scale, 8.2F * scale, 1.6F, 24);
        spawnDustRing(g, dustRgb, 12, 2.0F * scale, 0.32F * scale, 1.35F * scale, 2.8F * scale, 26);
        spawnShockwaveRing(g.add(0.0D, 0.08D, 0.0D), primaryRgb, 1.8F * scale, 11.2F * scale, 18);
        spawnThinRing(g.add(0.0D, 0.14D, 0.0D), coreRgb, 2.1F * scale, 13.0F * scale, 20);
        spawnFlipbookBurst(c, primaryRgb, 3.2F * scale, 7.6F * scale, 15);
        spawnFlipbookBurst(c, coreRgb, 2.0F * scale, 4.8F * scale, 11);
        spawnShards(g, primaryRgb, coreRgb, 12, 0.32F * scale, 0.64F * scale, 18, true);
        if (scale >= 1.22F) {
            spawnTerrainDebris(g, Math.min(10, (int) (7 * scale)), 3.0F * scale, 0.38F);
        }
        spawnFlash(c, coreRgb, 4.8F * scale, 8.6F * scale, 6);
        BossCameraShake.triggerTremor(g, Math.min(0.95F, 0.58F * scale), 14, 38.0D);
    }

    public static void spawnPyroExplosion(Vec3 pos, float scale) {
        Vec3 g = snapToGround(pos);
        Vec3 c = g.add(0.0D, 0.92D * scale, 0.0D);
        spawnGroundCrack(g, 0xFF6A1A, 6.4F * scale, 44);
        spawnGroundRune(g, 0xFF8C28, 2.4F * scale, 9.0F * scale, 2.0F, 24);
        spawnDustRing(g, 0x2F2624, 10, 2.0F * scale, 0.32F * scale, 1.4F * scale, 2.9F * scale, 28);
        spawnShockwaveRing(g.add(0.0D, 0.08D, 0.0D), 0xFF721C, 2.0F * scale, 11.8F * scale, 18);
        spawnThinRing(g.add(0.0D, 0.16D, 0.0D), 0xFFE878, 2.2F * scale, 13.8F * scale, 22);
        spawnBespokeBurst(Kind.PYRO_BLAST, c, 3.6F * scale, 8.2F * scale, 16);
        spawnBespokeBurst(Kind.PYRO_BLAST, c.add(0.0D, 0.30D * scale, 0.0D), 2.1F * scale, 5.2F * scale, 12);
        spawnElementMotes(g.add(0.0D, 0.5D, 0.0D), BossClientBridge.ELEM_PYRO, 16, 1.4F * scale, 0.22F * scale);
        if (scale >= 1.22F) {
            spawnTerrainDebris(g, Math.min(10, (int) (7 * scale)), 3.0F * scale, 0.38F);
        }
        spawnFlash(c, 0xFFF2A8, 5.0F * scale, 8.8F * scale, 6);
        BossCameraShake.triggerTremor(g, Math.min(0.95F, 0.65F * scale), 16, 40.0D);
    }

    public static void spawnGeoQuake(Vec3 pos, int primaryRgb, int coreRgb, float scale) {
        Vec3 g = snapToGround(pos);
        Vec3 c = g.add(0.0D, 0.88D * scale, 0.0D);
        spawnGroundCrack(g, primaryRgb, 7.6F * scale, 52);
        spawnGroundRune(g, primaryRgb, 2.6F * scale, 9.8F * scale, 1.0F, 26);
        spawnDustRing(g, 0x4A3A28, 12, 2.4F * scale, 0.34F * scale, 1.5F * scale, 3.1F * scale, 30);
        spawnShockwaveRing(g.add(0.0D, 0.08D, 0.0D), primaryRgb, 2.0F * scale, 12.2F * scale, 19);
        spawnThinRing(g.add(0.0D, 0.16D, 0.0D), coreRgb, 2.3F * scale, 14.2F * scale, 22);
        spawnBespokeBurst(Kind.GEO_RUPTURE, c, 3.6F * scale, 8.0F * scale, 15);
        spawnElementMotes(g.add(0.0D, 0.45D, 0.0D), BossClientBridge.ELEM_GEO, 16, 1.7F * scale, 0.26F * scale);
        if (scale >= 1.22F) {
            spawnTerrainDebris(g, Mth.clamp((int) (10 * scale), 8, 16), 3.6F * scale, 0.42F);
        }
        spawnFlash(c, coreRgb, 4.8F * scale, 8.4F * scale, 6);
        BossCameraShake.triggerTremor(g, Math.min(1.0F, 0.72F * scale), 18, 44.0D);
    }

    public static void spawnHydroSplash(Vec3 pos, float scale) {
        Vec3 g = snapToGround(pos);
        Vec3 c = g.add(0.0D, 0.90D * scale, 0.0D);
        spawnGroundRune(g, 0x38C6FF, 2.2F * scale, 8.8F * scale, 1.8F, 22);
        spawnShockwaveRing(g.add(0.0D, 0.08D, 0.0D), 0x34B8FF, 1.6F * scale, 11.2F * scale, 18);
        spawnThinRing(g.add(0.0D, 0.16D, 0.0D), 0xD8F8FF, 2.0F * scale, 13.0F * scale, 20);
        spawnWaveRing(g, 0x4CD4FF, 8, 1.6F * scale, 0.24F * scale, 2.0F * scale, 3.6F * scale, 16);
        spawnBespokeBurst(Kind.HYDRO_BURST, c, 3.4F * scale, 7.6F * scale, 15);
        spawnElementMotes(g.add(0.0D, 0.5D, 0.0D), BossClientBridge.ELEM_HYDRO, 16, 1.4F * scale, 0.24F * scale);
        spawnFlash(c, 0xE4FCFF, 4.4F * scale, 7.6F * scale, 6);
        BossCameraShake.triggerTremor(g, Math.min(0.90F, 0.52F * scale), 12, 36.0D);
    }

    /** Dedicated sky-high Hydro geyser impact reserved exclusively for Hydro Tulpa's Triple Sky Lance slam. */
    public static void spawnHydroSkyLanceImpact(Vec3 pos, float scale) {
        Vec3 g = snapToGround(pos);
        spawnHydroSplash(pos, scale);
        spawnPillar(g, 0x48D0FF, 3.4F * scale, 5.0F * scale, 18);
        spawnTerrainDebris(g, Math.min(10, (int) (7 * scale)), 3.0F * scale, 0.45F * scale);
    }

    public static void spawnElectroStrike(Vec3 pos, float scale) {
        Vec3 g = snapToGround(pos);
        Vec3 c = g.add(0.0D, 1.15D * scale, 0.0D);
        spawnGroundRune(g, 0xB85BFF, 2.2F * scale, 9.0F * scale, 3.2F, 20);
        spawnShockwaveRing(g.add(0.0D, 0.08D, 0.0D), 0xB85BFF, 1.5F * scale, 11.4F * scale, 14);
        spawnThinRing(g.add(0.0D, 0.16D, 0.0D), 0xF8E0FF, 2.0F * scale, 13.6F * scale, 16);
        if (scale >= 1.15F) {
            for (int i = 0; i < 3; i++) {
                double ox = (i == 0) ? 0.0D : (RNG.nextDouble() - 0.5D) * 2.2D * scale;
                double oz = (i == 0) ? 0.0D : (RNG.nextDouble() - 0.5D) * 2.2D * scale;
                spawnLightningBolt(g.add(ox, 0.0D, oz), i == 0 ? 0xF8E0FF : 0xC468FF, (i == 0 ? 3.2F : 2.2F) * scale, 8 + i * 2);
            }
        }
        spawnBespokeBurst(Kind.ELECTRO_STRIKE, c, 3.6F * scale, 8.2F * scale, 13);
        spawnElementMotes(c, BossClientBridge.ELEM_ELECTRO, 16, 1.6F * scale, 0.30F * scale);
        spawnFlash(c, 0xFFF0FF, 5.4F * scale, 9.2F * scale, 5);
        BossCameraShake.triggerTremor(g, Math.min(0.90F, 0.56F * scale), 10, 36.0D);
    }

    public static void spawnCryoShatter(Vec3 pos, float scale) {
        Vec3 g = snapToGround(pos);
        Vec3 c = g.add(0.0D, 0.90D * scale, 0.0D);
        spawnGroundCrack(g, 0x62E2FF, 6.4F * scale, 46);
        spawnGroundRune(g, 0x48D4FF, 2.2F * scale, 9.0F * scale, 1.4F, 24);
        spawnShockwaveRing(g.add(0.0D, 0.08D, 0.0D), 0x48D4FF, 1.8F * scale, 11.2F * scale, 16);
        spawnThinRing(g.add(0.0D, 0.16D, 0.0D), 0xECFCFF, 2.1F * scale, 13.2F * scale, 20);
        spawnWaveRing(g, 0xB4ECFF, 8, 1.5F * scale, 0.22F * scale, 1.8F * scale, 3.4F * scale, 16);
        spawnBespokeBurst(Kind.CRYO_BURST, c, 3.4F * scale, 8.0F * scale, 15);
        spawnElementMotes(g.add(0.0D, 0.5D, 0.0D), BossClientBridge.ELEM_CRYO, 16, 1.5F * scale, 0.20F * scale);
        if (scale >= 1.22F) {
            spawnTerrainDebris(g, Math.min(10, (int) (7 * scale)), 3.0F * scale, 0.36F);
        }
        spawnFlash(c, 0xFFFFFF, 4.6F * scale, 8.0F * scale, 6);
        BossCameraShake.triggerTremor(g, Math.min(0.90F, 0.55F * scale), 13, 38.0D);
    }

    public static void spawnAnemoBurst(Vec3 pos, float scale) {
        Vec3 g = snapToGround(pos);
        Vec3 c = g.add(0.0D, 1.05D * scale, 0.0D);
        spawnGroundRune(g, 0x42F0C8, 2.2F * scale, 9.4F * scale, 4.5F, 22);
        spawnShockwaveRing(g.add(0.0D, 0.08D, 0.0D), 0x42F0C8, 1.6F * scale, 12.0F * scale, 16);
        spawnThinRing(g.add(0.0D, 0.22D, 0.0D), 0xE6FFFA, 2.1F * scale, 14.2F * scale, 19);
        spawnWaveRing(g, 0x62F8D8, 8, 1.5F * scale, 0.30F * scale, 1.9F * scale, 3.6F * scale, 15);
        spawnBespokeBurst(Kind.ANEMO_VORTEX, c, 3.6F * scale, 8.4F * scale, 15);
        spawnElementMotes(c, BossClientBridge.ELEM_ANEMO, 16, 1.4F * scale, 0.24F * scale);
        if (scale >= 1.30F) {
            spawnTerrainDebris(g, Math.min(8, (int) (6 * scale)), 2.8F * scale, 0.34F);
        }
        spawnFlash(c, 0xE8FFFA, 4.6F * scale, 8.0F * scale, 6);
        BossCameraShake.triggerTremor(g, Math.min(0.88F, 0.52F * scale), 12, 36.0D);
    }

    public static void spawnDendroEruption(Vec3 pos, int primaryRgb, float scale) {
        Vec3 g = snapToGround(pos);
        Vec3 c = g.add(0.0D, 0.90D * scale, 0.0D);
        spawnGroundRune(g, primaryRgb, 2.1F * scale, 8.8F * scale, 2.0F, 24);
        spawnDustRing(g, 0x243820, 10, 1.9F * scale, 0.28F * scale, 1.25F * scale, 2.6F * scale, 26);
        spawnShockwaveRing(g.add(0.0D, 0.08D, 0.0D), primaryRgb, 1.7F * scale, 11.0F * scale, 18);
        spawnThinRing(g.add(0.0D, 0.16D, 0.0D), 0xECFFA8, 2.0F * scale, 13.0F * scale, 20);
        spawnWaveRing(g, primaryRgb, 6, 1.4F * scale, 0.22F * scale, 1.8F * scale, 3.4F * scale, 16);
        spawnBespokeBurst(Kind.DENDRO_BLOOM, c, 3.4F * scale, 7.8F * scale, 15);
        spawnElementMotes(g.add(0.0D, 0.5D, 0.0D), BossClientBridge.ELEM_DENDRO, 16, 1.5F * scale, 0.20F * scale);
        if (scale >= 1.22F) {
            spawnTerrainDebris(g, Math.min(9, (int) (7 * scale)), 2.8F * scale, 0.36F);
        }
        spawnFlash(c, 0xECFFA8, 4.2F * scale, 7.4F * scale, 5);
        BossCameraShake.triggerTremor(g, Math.min(0.88F, 0.50F * scale), 12, 34.0D);
    }

    public static void spawnRuinPlasmaExplosion(Vec3 pos, float scale) {
        Vec3 g = snapToGround(pos);
        Vec3 c = g.add(0.0D, 0.88D * scale, 0.0D);
        spawnGroundCrack(g, 0xFF9624, 6.0F * scale, 40);
        spawnShockwaveRing(g.add(0.0D, 0.08D, 0.0D), 0xFF9624, 1.8F * scale, 11.2F * scale, 16);
        spawnThinRing(g.add(0.0D, 0.16D, 0.0D), 0x38E8F0, 2.1F * scale, 13.2F * scale, 19);
        spawnDustRing(g, 0x2B2826, 8, 1.9F * scale, 0.32F * scale, 1.3F * scale, 2.7F * scale, 24);
        spawnBespokeBurst(Kind.RUIN_PLASMA, c, 3.6F * scale, 8.2F * scale, 15);
        spawnElementMotes(c, BossClientBridge.ELEM_RUIN, 16, 1.3F * scale, 0.26F * scale);
        if (scale >= 1.24F) {
            spawnTerrainDebris(g, Math.min(10, (int) (7 * scale)), 3.2F * scale, 0.38F);
        }
        spawnFlash(c, 0xFFF2C8, 4.8F * scale, 8.2F * scale, 5);
        BossCameraShake.triggerTremor(g, Math.min(0.95F, 0.60F * scale), 14, 38.0D);
    }

    private static float easeOutExpo(float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        return t >= 1.0F ? 1.0F : 1.0F - (float) Math.pow(2.0D, -9.0D * t);
    }

    public static void render(PoseStack poseStack, MultiBufferSource.BufferSource buffer, Camera camera, float partialTick) {
        ensureLevelFresh();
        if (EFFECTS.isEmpty() && MOTES.isEmpty() && FLYING_BLOCKS.isEmpty()) return;
        Vec3 camPos = camera.getPosition();

        renderFlyingBlocks(poseStack, buffer, camPos, partialTick);
        renderPass(poseStack, buffer, camera, camPos, partialTick, false);
        renderPass(poseStack, buffer, camera, camPos, partialTick, true);
        renderMotes(poseStack, buffer, camera, camPos, partialTick);
        buffer.endBatch();
    }

    private static void renderFlyingBlocks(PoseStack poseStack, MultiBufferSource.BufferSource buffer, Vec3 camPos, float partialTick) {
        ClientLevel lvl = lastLevel;
        if (lvl == null || FLYING_BLOCKS.isEmpty()) return;
        BlockRenderDispatcher brd = Minecraft.getInstance().getBlockRenderer();
        for (FlyingBlock fb : FLYING_BLOCKS) {
            float rx = (float) ((fb.x + fb.vx * partialTick) - camPos.x);
            float ry = (float) ((fb.y + fb.vy * partialTick) - camPos.y);
            float rz = (float) ((fb.z + fb.vz * partialTick) - camPos.z);
            float remain = fb.maxAge - (fb.age + partialTick);
            float shrink = remain < 6.0F ? Mth.clamp(remain / 6.0F, 0.0F, 1.0F) : 1.0F;
            float sc = fb.baseScale * shrink;
            if (sc <= 0.02F) continue;
            int light = LevelRenderer.getLightColor(lvl, BlockPos.containing(fb.x, fb.y, fb.z));
            poseStack.pushPose();
            poseStack.translate(rx, ry, rz);
            poseStack.mulPose(Axis.XP.rotationDegrees(fb.rotX + fb.vRotX * partialTick));
            poseStack.mulPose(Axis.YP.rotationDegrees(fb.rotY + fb.vRotY * partialTick));
            poseStack.mulPose(Axis.ZP.rotationDegrees(fb.rotZ + fb.vRotZ * partialTick));
            poseStack.scale(sc, sc, sc);
            poseStack.translate(-0.5D, -0.5D, -0.5D);
            brd.renderSingleBlock(fb.state, poseStack, buffer, light, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        }
    }

    private static void renderMotes(PoseStack poseStack, MultiBufferSource.BufferSource buffer, Camera camera, Vec3 camPos, float partialTick) {
        if (MOTES.isEmpty()) return;
        VertexConsumer vc = buffer.getBuffer(TeyvatVfxRenderTypes.vfxAdditiveTexture(TEX_ELEMENT_MOTES));
        int light = LightTexture.FULL_BRIGHT;
        int ov = OverlayTexture.NO_OVERLAY;
        for (MoteParticle m : MOTES) {
            float p = Mth.clamp((m.age + partialTick) / m.maxAge, 0.0F, 1.0F);
            float size = Mth.lerp(p, m.startSize, m.endSize);
            float alpha = p < 0.18F ? (p / 0.18F) : (1.0F - (p - 0.18F) / 0.82F);
            int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
            if (a <= 4 || size <= 0.02F) continue;
            int col = m.tileIdx % 4;
            int row = m.tileIdx / 4;
            float u0 = col * 0.25F;
            float v0 = row * 0.25F;
            float hw = size * 0.5F;
            double rx = (m.x + m.vx * partialTick) - camPos.x;
            double ry = (m.y + m.vy * partialTick) - camPos.y;
            double rz = (m.z + m.vz * partialTick) - camPos.z;
            poseStack.pushPose();
            poseStack.translate(rx, ry, rz);
            poseStack.mulPose(camera.rotation());
            poseStack.mulPose(Axis.ZP.rotationDegrees(m.rollDeg + m.spinPerTick * (m.age + partialTick)));
            emitQuad(vc, poseStack.last().pose(), -hw, -hw, hw, hw, u0, v0, u0 + 0.25F, v0 + 0.25F, 255, 255, 255, a, ov, light, false);
            poseStack.popPose();
        }
    }

    private static void emitQuad(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float x1, float y1,
            float u0, float v0, float u1, float v1,
            int r, int g, int b, int a, int ov, int light, boolean doubleSided
    ) {
        vc.addVertex(mat, x0, y0, 0.0F).setColor(r, g, b, a).setUv(u0, v1).setOverlay(ov).setLight(light).setNormal(0.0F, 0.0F, 1.0F);
        vc.addVertex(mat, x1, y0, 0.0F).setColor(r, g, b, a).setUv(u1, v1).setOverlay(ov).setLight(light).setNormal(0.0F, 0.0F, 1.0F);
        vc.addVertex(mat, x1, y1, 0.0F).setColor(r, g, b, a).setUv(u1, v0).setOverlay(ov).setLight(light).setNormal(0.0F, 0.0F, 1.0F);
        vc.addVertex(mat, x0, y1, 0.0F).setColor(r, g, b, a).setUv(u0, v0).setOverlay(ov).setLight(light).setNormal(0.0F, 0.0F, 1.0F);
        if (doubleSided) {
            vc.addVertex(mat, x0, y1, 0.0F).setColor(r, g, b, a).setUv(u0, v0).setOverlay(ov).setLight(light).setNormal(0.0F, 0.0F, -1.0F);
            vc.addVertex(mat, x1, y1, 0.0F).setColor(r, g, b, a).setUv(u1, v0).setOverlay(ov).setLight(light).setNormal(0.0F, 0.0F, -1.0F);
            vc.addVertex(mat, x1, y0, 0.0F).setColor(r, g, b, a).setUv(u1, v1).setOverlay(ov).setLight(light).setNormal(0.0F, 0.0F, -1.0F);
            vc.addVertex(mat, x0, y0, 0.0F).setColor(r, g, b, a).setUv(u0, v1).setOverlay(ov).setLight(light).setNormal(0.0F, 0.0F, -1.0F);
        }
    }

    private static void renderPass(
            PoseStack poseStack, MultiBufferSource.BufferSource buffer,
            Camera camera, Vec3 camPos, float partialTick, boolean additivePass
    ) {
        for (VfxEffect fx : EFFECTS) {
            if (fx.additive != additivePass) continue;
            float p = Mth.clamp((fx.age + partialTick) / fx.maxAge, 0.0F, 1.0F);
            float e = easeOutExpo(p);
            float size = Mth.lerp(e, fx.startSize, fx.endSize);
            float alpha = fx.startAlpha;
            if (fx.kind == Kind.CRACK || fx.kind == Kind.RUNE) {
                alpha *= (p < 0.55F ? 1.0F : 1.0F - (p - 0.55F) / 0.45F);
            } else if (fx.kind == Kind.FLASH) {
                alpha *= (float) Math.pow(1.0F - p, 1.85D);
            } else if (fx.kind == Kind.LIGHTNING) {
                alpha *= (p < 0.25F ? 1.0F : (1.0F - (p - 0.25F) / 0.75F));
            } else if (fx.kind.ordinal() >= Kind.PYRO_BLAST.ordinal()) {
                alpha *= (p < 0.72F ? 1.0F : (1.0F - (p - 0.72F) / 0.28F));
            } else {
                alpha *= (1.0F - p);
            }
            if (alpha <= 0.01F || size <= 0.01F) continue;

            int r = (fx.rgb >> 16) & 0xFF;
            int g = (fx.rgb >> 8) & 0xFF;
            int b = fx.rgb & 0xFF;
            int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);

            ResourceLocation tex;
            float u0 = 0.0F, v0 = 0.0F, u1 = 1.0F, v1 = 1.0F;
            switch (fx.kind) {
                case FLASH -> tex = TEX_FLASH;
                case RING -> tex = TEX_RING;
                case RING_THIN -> tex = TEX_RING_THIN;
                case RUNE -> tex = TEX_RUNE;
                case CRACK -> tex = TEX_CRACK;
                case SLASH, PYRO_SLASH -> {
                    tex = (fx.kind == Kind.PYRO_SLASH) ? TEX_PYRO_SLASH : TEX_SLASH;
                    int fi = Math.min(3, (int) (p * 4.0F));
                    u0 = (fi % 2) * 0.5F;
                    u1 = u0 + 0.5F;
                    v0 = (fi / 2) * 0.5F;
                    v1 = v0 + 0.5F;
                }
                case BURST, PYRO_BLAST, CRYO_BURST, HYDRO_BURST, ELECTRO_STRIKE, ANEMO_VORTEX, DENDRO_BLOOM, GEO_RUPTURE, RUIN_PLASMA -> {
                    tex = switch (fx.kind) {
                        case PYRO_BLAST -> TEX_PYRO_BLAST;
                        case CRYO_BURST -> TEX_CRYO_BURST;
                        case HYDRO_BURST -> TEX_HYDRO_BURST;
                        case ELECTRO_STRIKE -> TEX_ELECTRO_STRIKE;
                        case ANEMO_VORTEX -> TEX_ANEMO_VORTEX;
                        case DENDRO_BLOOM -> TEX_DENDRO_BLOOM;
                        case GEO_RUPTURE -> TEX_GEO_RUPTURE;
                        case RUIN_PLASMA -> TEX_RUIN_PLASMA;
                        default -> TEX_BURST;
                    };
                    int fi = Math.min(7, (int) (p * 8.0F));
                    u0 = (fi % 4) * 0.25F;
                    u1 = u0 + 0.25F;
                    v0 = (fi / 4) * 0.5F;
                    v1 = v0 + 0.5F;
                }
                case DUST -> {
                    tex = TEX_DUST;
                    u0 = (fx.frameIdx % 2) * 0.5F;
                    u1 = u0 + 0.5F;
                    v0 = (fx.frameIdx / 2) * 0.5F;
                    v1 = v0 + 0.5F;
                }
                case PILLAR -> {
                    tex = TEX_PILLAR;
                    int fi = Math.min(3, (int) (p * 4.0F));
                    u0 = fi * 0.25F;
                    u1 = u0 + 0.25F;
                }
                case LIGHTNING -> {
                    tex = TEX_LIGHTNING;
                    int fi = (fx.frameIdx + (int) (p * 3.0F)) % 4;
                    u0 = fi * 0.25F;
                    u1 = u0 + 0.25F;
                }
                case SHARD -> {
                    tex = TEX_SHARD;
                    u0 = (fx.frameIdx % 2) * 0.5F;
                    u1 = u0 + 0.5F;
                    v0 = ((fx.frameIdx / 2) % 2) * 0.5F;
                    v1 = v0 + 0.5F;
                }
                case WAVE -> {
                    tex = TEX_WAVE;
                    int fi = Math.min(3, (int) (p * 4.0F));
                    u0 = (fi % 2) * 0.5F;
                    u1 = u0 + 0.5F;
                    v0 = (fi / 2) * 0.5F;
                    v1 = v0 + 0.5F;
                }
                default -> {
                    continue;
                }
            }

            RenderType rt = additivePass
                    ? TeyvatVfxRenderTypes.vfxAdditiveTexture(tex)
                    : TeyvatVfxRenderTypes.vfxTranslucentNoDepth(tex);
            VertexConsumer vc = buffer.getBuffer(rt);

            double rx = (fx.x + fx.vx * partialTick) - camPos.x;
            double ry = (fx.y + fx.vy * partialTick) - camPos.y;
            double rz = (fx.z + fx.vz * partialTick) - camPos.z;
            float spin = fx.rollDeg + fx.spinPerTick * (fx.age + partialTick);
            float hw = size * 0.5F;
            float hh = size * 0.5F;

            poseStack.pushPose();
            poseStack.translate(rx, ry, rz);
            int light = LightTexture.FULL_BRIGHT;
            int ov = OverlayTexture.NO_OVERLAY;
            if (fx.kind == Kind.SLASH || fx.kind == Kind.PYRO_SLASH) {
                float curYaw = fx.yawDeg + Mth.lerp(e, -fx.spinPerTick * 0.5F, fx.spinPerTick * 0.5F);
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - curYaw));
                if (Math.abs(fx.rollDeg) > 0.1F) {
                    poseStack.mulPose(Axis.ZP.rotationDegrees(fx.rollDeg));
                }
                Matrix4f mat = poseStack.last().pose();
                float rOut = size;
                float width = size * 0.44F;
                float arcSpan = fx.pitchDeg > 1.0F ? fx.pitchDeg : 138.0F;
                float activeArc = arcSpan * (0.38F + 0.62F * easeOutExpo(Math.min(1.0F, p * 3.0F)));
                float halfRad = (activeArc * 0.5F) * Mth.DEG_TO_RAD;
                int segs = 16;
                for (int i = 0; i < segs; i++) {
                    float f0 = (float) i / segs;
                    float f1 = (float) (i + 1) / segs;
                    float ang0 = -halfRad + f0 * (halfRad * 2.0F);
                    float ang1 = -halfRad + f1 * (halfRad * 2.0F);
                    float s0 = Mth.sin(ang0), c0 = -Mth.cos(ang0);
                    float s1 = Mth.sin(ang1), c1 = -Mth.cos(ang1);
                    float tap0 = (float) Math.pow(Math.max(0.0F, Mth.sin(f0 * Mth.PI)), 0.65D);
                    float tap1 = (float) Math.pow(Math.max(0.0F, Mth.sin(f1 * Mth.PI)), 0.65D);
                    float rIn0 = Math.max(0.25F, rOut - width * tap0);
                    float rIn1 = Math.max(0.25F, rOut - width * tap1);
                    float yIn0 = -0.10F * tap0, yOut0 = 0.22F * tap0;
                    float yIn1 = -0.10F * tap1, yOut1 = 0.22F * tap1;
                    int al0 = Mth.clamp((int) (a * Math.max(0.15F, tap0)), 0, 255);
                    int al1 = Mth.clamp((int) (a * Math.max(0.15F, tap1)), 0, 255);
                    float su0 = Mth.lerp(f0, u0, u1);
                    float su1 = Mth.lerp(f1, u0, u1);
                    vc.addVertex(mat, s0 * rIn0, yIn0, c0 * rIn0).setColor(r, g, b, al0).setUv(su0, v1).setOverlay(ov).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
                    vc.addVertex(mat, s1 * rIn1, yIn1, c1 * rIn1).setColor(r, g, b, al1).setUv(su1, v1).setOverlay(ov).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
                    vc.addVertex(mat, s1 * rOut, yOut1, c1 * rOut).setColor(r, g, b, al1).setUv(su1, v0).setOverlay(ov).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
                    vc.addVertex(mat, s0 * rOut, yOut0, c0 * rOut).setColor(r, g, b, al0).setUv(su0, v0).setOverlay(ov).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
                    vc.addVertex(mat, s0 * rOut, yOut0, c0 * rOut).setColor(r, g, b, al0).setUv(su0, v0).setOverlay(ov).setLight(light).setNormal(0.0F, -1.0F, 0.0F);
                    vc.addVertex(mat, s1 * rOut, yOut1, c1 * rOut).setColor(r, g, b, al1).setUv(su1, v0).setOverlay(ov).setLight(light).setNormal(0.0F, -1.0F, 0.0F);
                    vc.addVertex(mat, s1 * rIn1, yIn1, c1 * rIn1).setColor(r, g, b, al1).setUv(su1, v1).setOverlay(ov).setLight(light).setNormal(0.0F, -1.0F, 0.0F);
                    vc.addVertex(mat, s0 * rIn0, yIn0, c0 * rIn0).setColor(r, g, b, al0).setUv(su0, v1).setOverlay(ov).setLight(light).setNormal(0.0F, -1.0F, 0.0F);
                }
            } else if (fx.kind == Kind.PILLAR || fx.kind == Kind.LIGHTNING) {
                float h = (fx.kind == Kind.LIGHTNING) ? size * 3.2F : size * 2.0F;
                poseStack.mulPose(Axis.YP.rotationDegrees(fx.yawDeg));
                emitQuad(vc, poseStack.last().pose(), -hw, 0.0F, hw, h, u0, v0, u1, v1, r, g, b, a, ov, light, true);
                poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
                emitQuad(vc, poseStack.last().pose(), -hw, 0.0F, hw, h, u0, v0, u1, v1, r, g, b, a, ov, light, true);
            } else if (fx.kind == Kind.RING || fx.kind == Kind.RING_THIN || fx.kind == Kind.RUNE || fx.kind == Kind.CRACK) {
                poseStack.mulPose(Axis.YP.rotationDegrees(fx.yawDeg + fx.spinPerTick * (fx.age + partialTick)));
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                emitQuad(vc, poseStack.last().pose(), -hw, -hh, hw, hh, u0, v0, u1, v1, r, g, b, a, ov, light, true);
            } else {
                poseStack.mulPose(camera.rotation());
                poseStack.mulPose(Axis.ZP.rotationDegrees(spin));
                emitQuad(vc, poseStack.last().pose(), -hw, -hh, hw, hh, u0, v0, u1, v1, r, g, b, a, ov, light, false);
            }
            poseStack.popPose();
        }
    }
}
