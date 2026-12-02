package com.velorise.teyvatbosses.client;

import com.velorise.teyvatbosses.entity.JadeplumeMountEntity;
import com.velorise.teyvatbosses.network.JadeplumeMountControlPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

/**
 * Client input controller, dynamic 3rd-person camera zoom/roll, and minimal Dendro Stamina HUD
 * for {@link JadeplumeMountEntity} (full camera parity with {@link GoldflameQucusaurClientController}):
 * <ul>
 *   <li>Movement: WASD fast raptor stride, Sprint boost, Space high jump + hold Space in air to feather-glide.</li>
 *   <li>LMB Tap: Rapid Peck / Tail Whip melee cleave. LMB Hold: Continuous aimed Dendro Spore Barrage.</li>
 *   <li>RMB Tap: Furious Raptor Charge. RMB Hold: Volatile Spore Cloud AoE burst.</li>
 *   <li>C Key: Activated Overdrive (12s purple Electro-boosted speed &amp; damage).</li>
 * </ul>
 */
public final class JadeplumeMountClientController {
    public static final float THIRD_PERSON_ZOOM_IDLE = 6.2F;
    public static final float THIRD_PERSON_ZOOM_RUN = 7.2F;
    public static final float THIRD_PERSON_ZOOM_CHARGE = 8.4F;

    private static float smoothZoom = THIRD_PERSON_ZOOM_IDLE;
    private static float prevCamRoll = 0.0F;
    private static float curCamRoll = 0.0F;
    private static Consumer<JadeplumeMountControlPayload> packetSender = p -> {};

    private static boolean prevLmb = false;
    private static boolean prevRmb = false;
    private static boolean prevSpace = false;
    private static boolean prevSprint = false;
    private static boolean prevOverdrive = false;
    private static boolean barrageSent = false;
    private static boolean novaSent = false;
    private static int lmbHoldTicks = 0;
    private static int rmbHoldTicks = 0;
    private static int lastMountId = -1;
    private static int mountGraceTicks = 0;
    private static boolean waitingForRmbRelease = false;

    private JadeplumeMountClientController() {}

    public static void setPacketSender(Consumer<JadeplumeMountControlPayload> sender) {
        packetSender = sender != null ? sender : p -> {};
    }

    public static JadeplumeMountEntity getRiddenMount() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getVehicle() instanceof JadeplumeMountEntity mount
                && mount.getControllingPassenger() == mc.player) {
            return mount;
        }
        return null;
    }

    public static float getThirdPersonZoom() {
        return smoothZoom;
    }

    public static float[] computeCameraOffsets(float partialTicks) {
        if (getRiddenMount() == null) {
            return new float[]{0.0F, 0.0F, 0.0F};
        }
        float roll = Mth.lerp(partialTicks, prevCamRoll, curCamRoll);
        return new float[]{0.0F, 0.0F, roll};
    }

    public static void tick(Minecraft mc) {
        JadeplumeMountEntity mount = getRiddenMount();
        if (mount == null || mc.screen != null) {
            if (barrageSent) {
                packetSender.accept(new JadeplumeMountControlPayload(JadeplumeMountControlPayload.ACTION_BARRAGE_STOP));
                barrageSent = false;
            }
            if (prevSpace) {
                packetSender.accept(new JadeplumeMountControlPayload(JadeplumeMountControlPayload.ACTION_GLIDE_STOP));
            }
            if (prevSprint) {
                packetSender.accept(new JadeplumeMountControlPayload(JadeplumeMountControlPayload.ACTION_SPRINT_STOP));
            }
            prevLmb = prevRmb = prevSpace = prevSprint = prevOverdrive = false;
            novaSent = false;
            lmbHoldTicks = rmbHoldTicks = 0;
            lastMountId = -1;
            mountGraceTicks = 0;
            waitingForRmbRelease = false;
            smoothZoom = THIRD_PERSON_ZOOM_IDLE;
            prevCamRoll = curCamRoll = 0.0F;
            return;
        }

        // Smooth dynamic 3rd-person camera zoom & subtle banking roll matching Goldflame Qucusaur
        boolean highSpeed = mount.getActionState() == JadeplumeMountEntity.ACTION_CHARGE
                || (mount.isSprintingMount() && mount.getDeltaMovement().horizontalDistance() > 0.35D)
                || mount.isOverdriveActive();
        boolean moving = mount.getDeltaMovement().horizontalDistance() > 0.06D || !mount.onGround();
        float targetZoom = highSpeed ? THIRD_PERSON_ZOOM_CHARGE
                : (moving ? THIRD_PERSON_ZOOM_RUN : THIRD_PERSON_ZOOM_IDLE);
        smoothZoom = Mth.lerp(0.14F, smoothZoom, targetZoom);

        prevCamRoll = curCamRoll;
        boolean firstPerson = mc.options.getCameraType().isFirstPerson();
        float rollFactor = firstPerson ? 0.36F : 0.14F;
        float targetRoll = -mount.getBankRoll() * rollFactor;
        curCamRoll = Mth.lerp(0.18F, curCamRoll, targetRoll);

        long win = mc.getWindow().getWindow();
        boolean lmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean space = mc.options.keyJump.isDown();
        boolean sprint = mc.options.keySprint.isDown();
        boolean overdrive = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_C) == GLFW.GLFW_PRESS;

        mount.setClientInputs(space, sprint);

        // Space: High raptor jump on ground, feather-glide while held in mid-air
        if (space && !prevSpace) {
            mount.triggerClientJump();
            packetSender.accept(new JadeplumeMountControlPayload(JadeplumeMountControlPayload.ACTION_JUMP));
            packetSender.accept(new JadeplumeMountControlPayload(JadeplumeMountControlPayload.ACTION_GLIDE_START));
        } else if (!space && prevSpace) {
            packetSender.accept(new JadeplumeMountControlPayload(JadeplumeMountControlPayload.ACTION_GLIDE_STOP));
        }

        // Sprint toggle
        if (sprint != prevSprint) {
            packetSender.accept(new JadeplumeMountControlPayload(
                    sprint ? JadeplumeMountControlPayload.ACTION_SPRINT_START
                           : JadeplumeMountControlPayload.ACTION_SPRINT_STOP));
        }

        // C Key: Activated Overdrive
        if (overdrive && !prevOverdrive) {
            packetSender.accept(new JadeplumeMountControlPayload(JadeplumeMountControlPayload.ACTION_OVERDRIVE));
        }

        // LMB: Tap (< 6 ticks) = Rapid Peck/Tail Cleave; Hold (>= 6 ticks) = Continuous Spore Barrage
        if (lmb) {
            lmbHoldTicks++;
            if (lmbHoldTicks == 6 && !barrageSent) {
                barrageSent = true;
                packetSender.accept(new JadeplumeMountControlPayload(JadeplumeMountControlPayload.ACTION_BARRAGE_START));
            }
        } else if (prevLmb) {
            if (barrageSent) {
                packetSender.accept(new JadeplumeMountControlPayload(JadeplumeMountControlPayload.ACTION_BARRAGE_STOP));
                barrageSent = false;
            } else if (lmbHoldTicks > 0 && lmbHoldTicks < 6) {
                packetSender.accept(new JadeplumeMountControlPayload(JadeplumeMountControlPayload.ACTION_LMB_PECK));
            }
            lmbHoldTicks = 0;
        }

        // 8-tick RMB mount grace lock (prevents right-clicking to mount from immediately firing Charge!)
        if (mount.getId() != lastMountId) {
            lastMountId = mount.getId();
            mountGraceTicks = 8;
            waitingForRmbRelease = true;
            rmbHoldTicks = 0;
            prevRmb = false;
            novaSent = false;
        }
        if (mountGraceTicks > 0) mountGraceTicks--;
        if (waitingForRmbRelease) {
            if (!rmb) waitingForRmbRelease = false;
            rmb = false;
        } else if (mountGraceTicks > 0) {
            rmb = false;
        }

        // RMB: Tap = Furious Charge; Hold (>= 7 ticks) = Volatile Spore Cloud Nova
        if (rmb) {
            rmbHoldTicks++;
            if (rmbHoldTicks == 7 && !novaSent) {
                novaSent = true;
                packetSender.accept(new JadeplumeMountControlPayload(JadeplumeMountControlPayload.ACTION_RMB_SPORE_NOVA));
            }
        } else if (prevRmb) {
            if (!novaSent && rmbHoldTicks > 0 && rmbHoldTicks < 7) {
                packetSender.accept(new JadeplumeMountControlPayload(JadeplumeMountControlPayload.ACTION_RMB_CHARGE));
            }
            novaSent = false;
            rmbHoldTicks = 0;
        }

        prevLmb = lmb;
        prevRmb = rmb;
        prevSpace = space;
        prevSprint = sprint;
        prevOverdrive = overdrive;
    }

    public static void renderHud(GuiGraphics gui) {
        JadeplumeMountEntity mount = getRiddenMount();
        if (mount == null) return;
        int h = gui.guiHeight();

        // Minimal Genshin-style slim Dendro Stamina bar in bottom-left corner (matching Goldflame Qucusaur!)
        int barW = 112;
        int barH = 4;
        int x = 10;
        int y = h - 14;

        gui.fill(x + 1, y, x + barW - 1, y + barH, 0xAA0A1A10);
        gui.fill(x, y + 1, x + barW, y + barH - 1, 0xAA0A1A10);

        float pct = Mth.clamp(mount.getStamina() / JadeplumeMountEntity.MAX_STAMINA, 0.0F, 1.0F);
        int fillW = (int) (barW * pct);
        boolean overdrive = mount.isOverdriveActive();
        if (fillW > 0) {
            for (int px = 0; px < fillW; px++) {
                float t = (px + 0.5F) / (float) barW;
                int r = (int) (overdrive ? Mth.lerp(t, 165, 232) : Mth.lerp(t, 38, 178));
                int g = (int) (overdrive ? Mth.lerp(t, 68, 164) : Mth.lerp(t, 198, 255));
                int b = (int) (overdrive ? Mth.lerp(t, 245, 255) : Mth.lerp(t, 92, 118));
                int col = 0xFF000000 | (r << 16) | (g << 8) | b;
                int coreCol = 0xFF000000 | (Math.min(255, r + 18) << 16) | (Math.min(255, g + 22) << 8) | Math.min(255, b + 24);
                int sx = x + px;
                if (px >= 1 && px < barW - 1) {
                    gui.fill(sx, y, sx + 1, y + barH, col);
                }
                gui.fill(sx, y + 1, sx + 1, y + barH - 1, coreCol);
            }
            if (fillW >= 2) {
                int tipX = Math.min(x + barW - 2, x + fillW - 1);
                gui.fill(tipX, y, tipX + 1, y + barH, overdrive ? 0xFFF2D4FF : 0xFFE6FFCC);
            }
        }
    }
}
