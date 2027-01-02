package com.velorise.teyvatbosses.entity;

import net.minecraft.world.phys.Vec3;

/**
 * Dedicated-server-safe bridge for triggering client-only boss visual effects (camera shake
 * and bespoke elemental pixel motes) without importing {@code net.minecraft.client.*} classes
 * inside entity code (1.20.1 Forge mirror).
 */
public final class BossClientBridge {

    public static final int ELEM_PYRO = 0;
    public static final int ELEM_GEO = 1;
    public static final int ELEM_HYDRO = 2;
    public static final int ELEM_CRYO = 3;
    public static final int ELEM_ELECTRO = 4;
    public static final int ELEM_ANEMO = 5;
    public static final int ELEM_DENDRO = 6;
    public static final int ELEM_RUIN = 7;

    @FunctionalInterface
    public interface ShakeHandler {
        void triggerAt(Vec3 origin, float intensity, double maxRange);
    }

    @FunctionalInterface
    public interface MoteHandler {
        void spawnMotes(Vec3 pos, int elementId, int count, float spread, float speed);
    }

    private static volatile ShakeHandler shakeHandler = (origin, intensity, maxRange) -> {};
    private static volatile MoteHandler moteHandler = (pos, elementId, count, spread, speed) -> {};

    private BossClientBridge() {}

    public static void setShakeHandler(ShakeHandler handler) {
        shakeHandler = handler != null ? handler : (origin, intensity, maxRange) -> {};
    }

    public static void setMoteHandler(MoteHandler handler) {
        moteHandler = handler != null ? handler : (pos, elementId, count, spread, speed) -> {};
    }

    public static void triggerCameraShake(Vec3 origin, float intensity, double maxRange) {
        shakeHandler.triggerAt(origin, intensity, maxRange);
    }

    public static void spawnElementMotes(Vec3 pos, int elementId, int count, float spread, float speed) {
        moteHandler.spawnMotes(pos, elementId, count, spread, speed);
    }
}
