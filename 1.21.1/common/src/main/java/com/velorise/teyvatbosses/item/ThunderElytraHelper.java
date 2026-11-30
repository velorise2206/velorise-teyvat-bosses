package com.velorise.teyvatbosses.item;

import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Thunder Surge Elytra infusion helper (rocketless Electro Dash Boost + lightning immunity). */
public final class ThunderElytraHelper {
    public static final String TAG_THUNDER_SURGE = "ThunderSurgeElytra";
    private static final int MAX_CHARGES = 2;
    private static final int RECHARGE_TICKS = 70; // 3.5s

    private static final class ChargeState {
        int charges = MAX_CHARGES;
        int rechargeTimer = 0;
        int boostCooldown = 0;
    }

    private static final Map<UUID, ChargeState> STATES = new ConcurrentHashMap<>();

    private ThunderElytraHelper() {}

    public static boolean hasThunderSurge(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (TeyvatBossesItems.thunderElytra() != null && stack.is(TeyvatBossesItems.thunderElytra())) {
            return true;
        }
        CustomData cd = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return cd.copyTag().getBoolean(TAG_THUNDER_SURGE);
    }

    public static boolean isWearingThunderElytra(LivingEntity entity) {
        return entity != null && hasThunderSurge(entity.getItemBySlot(EquipmentSlot.CHEST));
    }

    public static ItemStack infuseElytra(ItemStack original) {
        ItemStack out = original.copyWithCount(1);
        CustomData cd = out.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = cd.copyTag();
        tag.putBoolean(TAG_THUNDER_SURGE, true);
        out.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

        ItemLore existing = out.getOrDefault(DataComponents.LORE, ItemLore.EMPTY);
        List<Component> lines = new ArrayList<>(existing.lines());
        lines.add(Component.translatable("tooltip.velorise_teyvat_bosses.thunder_elytra")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        out.set(DataComponents.LORE, new ItemLore(lines));
        return out;
    }

    public static void tickServerPlayer(ServerPlayer sp) {
        if (!isWearingThunderElytra(sp)) return;
        ChargeState st = STATES.computeIfAbsent(sp.getUUID(), k -> new ChargeState());
        if (st.boostCooldown > 0) st.boostCooldown--;
        if (st.charges < MAX_CHARGES) {
            st.rechargeTimer++;
            if (st.rechargeTimer >= RECHARGE_TICKS) {
                st.rechargeTimer = 0;
                st.charges++;
            }
        }
        // Passive Electro spark trail while gliding
        if (sp.isFallFlying() && sp.tickCount % 4 == 0 && sp.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, sp.getX(), sp.getY() + 0.5D, sp.getZ(), 2, 0.25D, 0.15D, 0.25D, 0.02D);
        }
    }

    public static boolean tryElectroBoost(ServerPlayer sp) {
        if (!sp.isFallFlying() || !isWearingThunderElytra(sp)) return false;
        ChargeState st = STATES.computeIfAbsent(sp.getUUID(), k -> new ChargeState());
        if (st.charges <= 0 || st.boostCooldown > 0) return false;

        st.charges--;
        st.boostCooldown = 14;
        Vec3 look = sp.getLookAngle().normalize();
        Vec3 cur = sp.getDeltaMovement();
        sp.setDeltaMovement(cur.scale(0.35D).add(look.scale(1.55D)));
        sp.hurtMarked = true;
        if (sp.level() instanceof ServerLevel sl) {
            sl.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.PLAYERS, 0.9F, 1.25F);
            sl.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 0.7F, 1.3F);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, sp.getX(), sp.getY() + 0.6D, sp.getZ(), 18, 0.6D, 0.4D, 0.6D, 0.15D);
        }
        return true;
    }

    /** Returns modified damage (0 for lightning immunity, 65% for fly-into-wall kinetic crashes). */
    public static float filterIncomingDamage(LivingEntity entity, DamageSource source, float amount) {
        if (!isWearingThunderElytra(entity)) return amount;
        if (source.is(DamageTypeTags.IS_LIGHTNING)) return 0.0F;
        if (source.is(DamageTypes.FLY_INTO_WALL)) return amount * 0.65F;
        return amount;
    }

    public static boolean isElytraItem(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ElytraItem;
    }
}
