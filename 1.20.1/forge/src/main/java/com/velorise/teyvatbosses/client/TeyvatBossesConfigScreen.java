package com.velorise.teyvatbosses.client;

import com.velorise.teyvatbosses.config.TeyvatBossesConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleConsumer;

/**
 * Native vanilla-widget configuration screen for Velorise: Teyvat Bosses.
 * Accessible from Mod Menu (Fabric) and the Mods -> Config button (NeoForge).
 */
public class TeyvatBossesConfigScreen extends Screen {
    private static final int HEADER_HEIGHT = 30;
    private static final int FOOTER_HEIGHT = 36;
    private static final int SCROLL_STEP = 18;

    private static final double MIN_SCALE = 0.25D;
    private static final double MAX_SCALE = 5.00D;
    private static final double SCALE_STEP = 0.25D;

    private final @Nullable Screen parent;
    private final List<AbstractWidget> scrollWidgets = new ArrayList<>();
    private final List<Integer> scrollBaseY = new ArrayList<>();
    private final List<SectionLabel> sectionLabels = new ArrayList<>();

    private double hpScale;
    private double dmgScale;
    private boolean hpScaleTouched;
    private boolean dmgScaleTouched;
    private boolean enableDamageCap;
    private boolean enableRangeCap;
    private boolean enableAntiMobArmyCap;
    private boolean enableBossBlockBreaking;
    private boolean enableBossMusic;
    private boolean enableCameraShake;
    private boolean enableHitstop;
    private boolean enableMountFireBlockIgnition;
    private boolean enableDrillerPaveFromInventory;
    private boolean enableDeviceKeepOneHp;

    private int listTop;
    private int listBottom;
    private int contentHeight;
    private int scrollOffset = 0;
    private int maxScroll = 0;

    private record SectionLabel(Component text, int relativeY, int color) {}

    public TeyvatBossesConfigScreen(@Nullable Screen parent) {
        super(Component.translatable("config.velorise_teyvat_bosses.title"));
        this.parent = parent;
        loadWorkingCopyFromConfig();
    }

    private void loadWorkingCopyFromConfig() {
        TeyvatBossesConfig cfg = TeyvatBossesConfig.get();
        this.hpScale = cfg.globalHealthMultiplier;
        this.dmgScale = cfg.globalDamageMultiplier;
        this.hpScaleTouched = false;
        this.dmgScaleTouched = false;
        this.enableDamageCap = cfg.enableDamageCap;
        this.enableRangeCap = cfg.enableRangeCap;
        this.enableAntiMobArmyCap = cfg.enableAntiMobArmyCap;
        this.enableBossBlockBreaking = cfg.enableBossBlockBreaking;
        this.enableBossMusic = cfg.enableBossMusic;
        this.enableCameraShake = cfg.enableCameraShake;
        this.enableHitstop = cfg.enableHitstop;
        this.enableMountFireBlockIgnition = cfg.enableMountFireBlockIgnition;
        this.enableDrillerPaveFromInventory = cfg.enableDrillerPaveFromInventory;
        this.enableDeviceKeepOneHp = cfg.enableDeviceKeepOneHp;
    }

    private void resetWorkingCopyToDefaults() {
        this.hpScale = 1.0D;
        this.dmgScale = 1.0D;
        this.hpScaleTouched = true;
        this.dmgScaleTouched = true;
        this.enableDamageCap = true;
        this.enableRangeCap = true;
        this.enableAntiMobArmyCap = true;
        this.enableBossBlockBreaking = true;
        this.enableBossMusic = true;
        this.enableCameraShake = true;
        this.enableHitstop = true;
        this.enableMountFireBlockIgnition = false;
        this.enableDrillerPaveFromInventory = false;
        this.enableDeviceKeepOneHp = true;
    }

    private void applyAndSave() {
        TeyvatBossesConfig cfg = TeyvatBossesConfig.get();
        if (this.hpScaleTouched) {
            cfg.globalHealthMultiplier = this.hpScale;
        }
        if (this.dmgScaleTouched) {
            cfg.globalDamageMultiplier = this.dmgScale;
        }
        cfg.enableDamageCap = this.enableDamageCap;
        cfg.enableRangeCap = this.enableRangeCap;
        cfg.enableAntiMobArmyCap = this.enableAntiMobArmyCap;
        cfg.enableBossBlockBreaking = this.enableBossBlockBreaking;
        cfg.enableBossMusic = this.enableBossMusic;
        cfg.enableCameraShake = this.enableCameraShake;
        cfg.enableHitstop = this.enableHitstop;
        cfg.enableMountFireBlockIgnition = this.enableMountFireBlockIgnition;
        cfg.enableDrillerPaveFromInventory = this.enableDrillerPaveFromInventory;
        cfg.enableDeviceKeepOneHp = this.enableDeviceKeepOneHp;

        TeyvatBossesConfig.save();
        if (!cfg.enableBossMusic) {
            BossMusicManager.fadeOutCurrent();
        }
    }

    private <T extends AbstractWidget> T addScrollWidget(T widget, int relativeY) {
        this.scrollWidgets.add(widget);
        this.scrollBaseY.add(relativeY);
        return this.addWidget(widget);
    }

    private void updateScrollLayout() {
        int viewportH = Math.max(20, this.listBottom - this.listTop);
        this.maxScroll = Math.max(0, this.contentHeight - viewportH);
        this.scrollOffset = Mth.clamp(this.scrollOffset, 0, this.maxScroll);

        for (int i = 0; i < this.scrollWidgets.size(); i++) {
            AbstractWidget w = this.scrollWidgets.get(i);
            int y = this.listTop + this.scrollBaseY.get(i) - this.scrollOffset;
            w.setY(y);
            w.visible = (y + w.getHeight() > this.listTop) && (y < this.listBottom);
        }
    }

    @Override
    protected void init() {
        this.scrollWidgets.clear();
        this.scrollBaseY.clear();
        this.sectionLabels.clear();

        this.listTop = HEADER_HEIGHT;
        this.listBottom = Math.max(this.listTop + 24, this.height - FOOTER_HEIGHT);

        int centerX = this.width / 2;
        int colW = Math.min(168, Math.max(124, (this.width - 44) / 2));
        int gap = 10;
        int leftX = centerX - colW - (gap / 2);
        int rightX = centerX + (gap / 2);
        int rowStep = 24;

        int y = 6;

        // Section 1: Boss Combat & Scaling
        this.sectionLabels.add(new SectionLabel(
                Component.translatable("config.velorise_teyvat_bosses.section.combat").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                y, 0xFFD966
        ));
        y += 14;

        addScrollWidget(new ScaleSlider(
                leftX, 0, colW, 20,
                "config.velorise_teyvat_bosses.hp_scale",
                this.hpScale,
                val -> {
                    this.hpScale = val;
                    this.hpScaleTouched = true;
                },
                Tooltip.create(Component.translatable("config.velorise_teyvat_bosses.hp_scale.tooltip"))
        ), y);

        addScrollWidget(new ScaleSlider(
                rightX, 0, colW, 20,
                "config.velorise_teyvat_bosses.damage_scale",
                this.dmgScale,
                val -> {
                    this.dmgScale = val;
                    this.dmgScaleTouched = true;
                },
                Tooltip.create(Component.translatable("config.velorise_teyvat_bosses.damage_scale.tooltip"))
        ), y);
        y += rowStep;

        addScrollWidget(CycleButton.onOffBuilder(this.enableDamageCap)
                .withTooltip(v -> Tooltip.create(Component.translatable("config.velorise_teyvat_bosses.damage_cap.tooltip")))
                .create(leftX, 0, colW, 20,
                        Component.translatable("config.velorise_teyvat_bosses.damage_cap"),
                        (btn, val) -> this.enableDamageCap = val), y);

        addScrollWidget(CycleButton.onOffBuilder(this.enableRangeCap)
                .withTooltip(v -> Tooltip.create(Component.translatable("config.velorise_teyvat_bosses.range_cap.tooltip")))
                .create(rightX, 0, colW, 20,
                        Component.translatable("config.velorise_teyvat_bosses.range_cap"),
                        (btn, val) -> this.enableRangeCap = val), y);
        y += rowStep;

        addScrollWidget(CycleButton.onOffBuilder(this.enableAntiMobArmyCap)
                .withTooltip(v -> Tooltip.create(Component.translatable("config.velorise_teyvat_bosses.anti_mob_army.tooltip")))
                .create(leftX, 0, colW, 20,
                        Component.translatable("config.velorise_teyvat_bosses.anti_mob_army"),
                        (btn, val) -> this.enableAntiMobArmyCap = val), y);

        addScrollWidget(CycleButton.onOffBuilder(this.enableBossBlockBreaking)
                .withTooltip(v -> Tooltip.create(Component.translatable("config.velorise_teyvat_bosses.block_breaking.tooltip")))
                .create(rightX, 0, colW, 20,
                        Component.translatable("config.velorise_teyvat_bosses.block_breaking"),
                        (btn, val) -> this.enableBossBlockBreaking = val), y);
        y += rowStep + 8;

        // Section 2: Audio & Visuals
        this.sectionLabels.add(new SectionLabel(
                Component.translatable("config.velorise_teyvat_bosses.section.audio_visuals").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                y, 0x66D9FF
        ));
        y += 14;

        addScrollWidget(CycleButton.onOffBuilder(this.enableBossMusic)
                .withTooltip(v -> Tooltip.create(Component.translatable("config.velorise_teyvat_bosses.boss_music.tooltip")))
                .create(leftX, 0, colW, 20,
                        Component.translatable("config.velorise_teyvat_bosses.boss_music"),
                        (btn, val) -> this.enableBossMusic = val), y);

        addScrollWidget(CycleButton.onOffBuilder(this.enableCameraShake)
                .withTooltip(v -> Tooltip.create(Component.translatable("config.velorise_teyvat_bosses.camera_shake.tooltip")))
                .create(rightX, 0, colW, 20,
                        Component.translatable("config.velorise_teyvat_bosses.camera_shake"),
                        (btn, val) -> this.enableCameraShake = val), y);
        y += rowStep;

        addScrollWidget(CycleButton.onOffBuilder(this.enableHitstop)
                .withTooltip(v -> Tooltip.create(Component.translatable("config.velorise_teyvat_bosses.hitstop.tooltip")))
                .create(leftX, 0, colW, 20,
                        Component.translatable("config.velorise_teyvat_bosses.hitstop"),
                        (btn, val) -> this.enableHitstop = val), y);

        addScrollWidget(CycleButton.onOffBuilder(this.enableMountFireBlockIgnition)
                .withTooltip(v -> Tooltip.create(Component.translatable("config.velorise_teyvat_bosses.mount_fire_ignition.tooltip")))
                .create(rightX, 0, colW, 20,
                        Component.translatable("config.velorise_teyvat_bosses.mount_fire_ignition"),
                        (btn, val) -> this.enableMountFireBlockIgnition = val), y);
        y += rowStep;

        addScrollWidget(CycleButton.onOffBuilder(this.enableDrillerPaveFromInventory)
                .withTooltip(v -> Tooltip.create(Component.translatable("config.velorise_teyvat_bosses.driller_pave_inventory.tooltip")))
                .create(leftX, 0, colW, 20,
                        Component.translatable("config.velorise_teyvat_bosses.driller_pave_inventory"),
                        (btn, val) -> this.enableDrillerPaveFromInventory = val), y);

        addScrollWidget(CycleButton.onOffBuilder(this.enableDeviceKeepOneHp)
                .withTooltip(v -> Tooltip.create(Component.translatable("config.velorise_teyvat_bosses.device_keep_one_hp.tooltip")))
                .create(rightX, 0, colW, 20,
                        Component.translatable("config.velorise_teyvat_bosses.device_keep_one_hp"),
                        (btn, val) -> this.enableDeviceKeepOneHp = val), y);
        y += rowStep + 6;

        this.sectionLabels.add(new SectionLabel(
                Component.translatable("config.velorise_teyvat_bosses.toml_hint").withStyle(ChatFormatting.GRAY),
                y, 0xAAAAAA
        ));
        y += 16;

        this.contentHeight = y;
        updateScrollLayout();

        // Footer controls
        int footerY = this.height - 26;
        int btnW = 104;
        int btnGap = 8;
        int totalFooterW = btnW * 3 + btnGap * 2;
        int startX = centerX - (totalFooterW / 2);

        this.addRenderableWidget(Button.builder(
                Component.translatable("config.velorise_teyvat_bosses.reset"),
                btn -> {
                    resetWorkingCopyToDefaults();
                    this.rebuildWidgets();
                }
        ).bounds(startX, footerY, btnW, 20).build());

        this.addRenderableWidget(Button.builder(
                CommonComponents.GUI_CANCEL,
                btn -> this.onClose()
        ).bounds(startX + btnW + btnGap, footerY, btnW, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("config.velorise_teyvat_bosses.save"),
                btn -> {
                    applyAndSave();
                    this.onClose();
                }
        ).bounds(startX + (btnW + btnGap) * 2, footerY, btnW, 20).build());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.maxScroll > 0 && mouseY >= this.listTop && mouseY <= this.listBottom) {
            this.scrollOffset = Mth.clamp(this.scrollOffset - (int) Math.round(scrollY * SCROLL_STEP), 0, this.maxScroll);
            updateScrollLayout();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        graphics.drawCenteredString(this.font, this.title, this.width / 2, 11, 0xFFFFFF);

        graphics.enableScissor(0, this.listTop, this.width, this.listBottom);
        for (SectionLabel label : this.sectionLabels) {
            int y = this.listTop + label.relativeY() - this.scrollOffset;
            if (y + 10 >= this.listTop && y <= this.listBottom) {
                graphics.drawCenteredString(this.font, label.text(), this.width / 2, y, label.color());
            }
        }
        for (AbstractWidget w : this.scrollWidgets) {
            if (w.visible) {
                w.render(graphics, mouseX, mouseY, partialTick);
            }
        }
        graphics.disableScissor();
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    private static final class ScaleSlider extends AbstractSliderButton {
        private final String labelKey;
        private final DoubleConsumer onChanged;
        private double displayValue;

        private ScaleSlider(
                int x, int y, int width, int height,
                String labelKey,
                double initialValue,
                DoubleConsumer onChanged,
                Tooltip tooltip
        ) {
            super(x, y, width, height, Component.empty(), toRatio(initialValue));
            this.labelKey = labelKey;
            this.onChanged = onChanged;
            this.displayValue = initialValue;
            this.setTooltip(tooltip);
            updateMessage();
        }

        private static double toRatio(double scale) {
            double clamped = Mth.clamp(scale, MIN_SCALE, MAX_SCALE);
            return (clamped - MIN_SCALE) / (MAX_SCALE - MIN_SCALE);
        }

        private double fromRatio() {
            double raw = MIN_SCALE + this.value * (MAX_SCALE - MIN_SCALE);
            double snapped = Math.round(raw / SCALE_STEP) * SCALE_STEP;
            return Mth.clamp(snapped, MIN_SCALE, MAX_SCALE);
        }

        @Override
        protected void updateMessage() {
            String formatted = String.format(Locale.ROOT, "%.2fx", this.displayValue);
            this.setMessage(Component.translatable(this.labelKey, formatted));
        }

        @Override
        protected void applyValue() {
            this.displayValue = fromRatio();
            this.onChanged.accept(this.displayValue);
            updateMessage();
        }
    }
}
