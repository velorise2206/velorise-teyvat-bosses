package com.velorise.teyvatbosses.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

/**
 * Shared helper for chestplates infused with two Majestic Hooked Beaks ({@code [Beak][Chestplate][Beak]})
 * in a Crafting Table, granting Verdant Spore vitality (slow regeneration in light + spore-thorn retaliation).
 */
public final class VerdantSporeHelper {

    public static final String TAG_VERDANT_SPORE = "VerdantSporeChestplate";

    private VerdantSporeHelper() {}

    public static boolean hasVerdantSpore(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        CustomData cd = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return cd.copyTag().getBoolean(TAG_VERDANT_SPORE);
    }

    public static boolean isWearingInfusedChestplate(LivingEntity entity) {
        return entity != null && hasVerdantSpore(entity.getItemBySlot(EquipmentSlot.CHEST));
    }

    public static ItemStack infuseChestplate(ItemStack chestplate) {
        ItemStack out = chestplate.copyWithCount(1);
        CustomData.update(DataComponents.CUSTOM_DATA, out, tag -> tag.putBoolean(TAG_VERDANT_SPORE, true));
        ItemLore currentLore = out.getOrDefault(DataComponents.LORE, ItemLore.EMPTY);
        Component line = Component.translatable("tooltip.velorise_teyvat_bosses.verdant_spore_chestplate")
                .withStyle(style -> style.withColor(ChatFormatting.GREEN).withItalic(false));
        out.set(DataComponents.LORE, currentLore.withLineAdded(line));
        return out;
    }

    public static void tickServerPlayer(ServerPlayer player) {
        if (!isWearingInfusedChestplate(player)) return;
        // Slow natural regeneration when in daylight/lit area and hurt
        if (player.tickCount % 80 == 0 && player.getHealth() < player.getMaxHealth()) {
            int light = player.level().getMaxLocalRawBrightness(player.blockPosition());
            if (light >= 9 || player.level().canSeeSky(player.blockPosition())) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, true, false, true));
            }
        }
        // Spore-thorn retaliation on recent attacker (triggered when hurtTime == hurtDuration - 1)
        if (player.hurtTime > 0 && player.hurtTime == player.hurtDuration - 1) {
            LivingEntity attacker = player.getLastHurtByMob();
            if (attacker != null && attacker.isAlive() && attacker != player && attacker.distanceToSqr(player) <= 25.0D) {
                attacker.hurt(player.damageSources().thorns(player), 3.0F);
                attacker.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                if (player.level() instanceof ServerLevel sl) {
                    sl.playSound(null, player.getX(), player.getY() + 1.0D, player.getZ(),
                            SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.PLAYERS, 0.85F, 1.25F);
                    sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                            attacker.getX(), attacker.getY() + 1.0D, attacker.getZ(),
                            10, 0.4D, 0.4D, 0.4D, 0.04D);
                }
            }
        }
    }
}
