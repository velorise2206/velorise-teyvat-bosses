package com.velorise.teyvatbosses.item;

import com.velorise.teyvatbosses.entity.JadeplumeMountEntity;
import com.velorise.teyvatbosses.registry.TeyvatBossesEntities;
import com.velorise.teyvatbosses.registry.TeyvatBossesItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;

import java.util.List;

/**
 * Summon/recall crest item storing a tamed {@link JadeplumeMountEntity}'s HP and Dendro Stamina
 * in NBT so players can safely pack and redeploy their Jadeplume mount anywhere.
 */
public class JadeplumeCrestItem extends Item {
    private static final String TAG_HP = "MountHp";
    private static final String TAG_STAMINA = "MountStamina";

    public JadeplumeCrestItem(Properties properties) {
        super(properties);
    }

    public static ItemStack packFromMount(JadeplumeMountEntity mount) {
        ItemStack stack = new ItemStack(TeyvatBossesItems.jadeplumeCrest());
        CompoundTag tag = new CompoundTag();
        tag.putFloat(TAG_HP, mount.getHealth());
        tag.putFloat(TAG_STAMINA, mount.getStamina());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (ctx.getLevel().isClientSide()) return InteractionResult.SUCCESS;
        if (ctx.getLevel() instanceof ServerLevel sl) {
            BlockPos pos = ctx.getClickedPos().relative(ctx.getClickedFace());
            JadeplumeMountEntity mount = new JadeplumeMountEntity(TeyvatBossesEntities.jadeplumeMount(), sl);
            mount.setPos(pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D);
            if (ctx.getPlayer() != null) {
                mount.setOwnerUuid(ctx.getPlayer().getUUID());
                mount.setYRot(ctx.getPlayer().getYRot());
                mount.yBodyRot = ctx.getPlayer().getYRot();
                mount.yHeadRot = ctx.getPlayer().getYRot();
            }
            CompoundTag tag = ctx.getItemInHand().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            if (tag.contains(TAG_HP)) mount.setHealth(Math.max(1.0F, tag.getFloat(TAG_HP)));
            if (tag.contains(TAG_STAMINA)) mount.setStamina(tag.getFloat(TAG_STAMINA));
            sl.addFreshEntity(mount);
            sl.playSound(null, pos, SoundEvents.AZALEA_LEAVES_PLACE, SoundSource.NEUTRAL, 1.1F, 1.15F);
            sl.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.9F, 1.25F);
            if (ctx.getPlayer() == null || !ctx.getPlayer().isCreative()) {
                ctx.getItemInHand().shrink(1);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        float hp = tag.contains(TAG_HP) ? tag.getFloat(TAG_HP) : 300.0F;
        float stam = tag.contains(TAG_STAMINA) ? tag.getFloat(TAG_STAMINA) : JadeplumeMountEntity.MAX_STAMINA;
        tooltip.add(Component.translatable("tooltip.velorise_teyvat_bosses.jadeplume_crest",
                (int) hp, (int) stam).withStyle(ChatFormatting.GREEN));
    }
}
