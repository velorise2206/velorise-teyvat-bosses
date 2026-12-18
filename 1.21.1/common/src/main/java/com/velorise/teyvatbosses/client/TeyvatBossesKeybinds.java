package com.velorise.teyvatbosses.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Unified customizable keybindings for Velorise: Teyvat Bosses (registered on both Fabric &amp; NeoForge 1.21.1
 * so players can view and rebind every mount and vehicle hotkey in Options -&gt; Controls -&gt; Key Binds).
 */
public final class TeyvatBossesKeybinds {
    public static final String CATEGORY = "key.categories.velorise_teyvat_bosses";

    public static final KeyMapping MOUNT_DESCEND = new KeyMapping(
            "key.velorise_teyvat_bosses.mount_descend",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            CATEGORY
    );

    public static final KeyMapping MOUNT_SPECIAL = new KeyMapping(
            "key.velorise_teyvat_bosses.mount_special",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            CATEGORY
    );

    public static final KeyMapping VEHICLE_ACTION = new KeyMapping(
            "key.velorise_teyvat_bosses.vehicle_action",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            CATEGORY
    );

    public static final KeyMapping DRILLER_PAVE = new KeyMapping(
            "key.velorise_teyvat_bosses.driller_pave",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            CATEGORY
    );

    private TeyvatBossesKeybinds() {}

    public static List<KeyMapping> all() {
        return List.of(MOUNT_DESCEND, MOUNT_SPECIAL, VEHICLE_ACTION, DRILLER_PAVE);
    }

    public static boolean isDown(KeyMapping key) {
        return key != null && key.isDown();
    }

    public static String shortLabel(KeyMapping key) {
        if (key == null || key.isUnbound()) return "-";
        String raw = key.getTranslatedKeyMessage().getString().trim();
        return raw.length() <= 3 ? raw.toUpperCase() : raw.substring(0, 3).toUpperCase();
    }
}
