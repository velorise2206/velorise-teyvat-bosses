package com.velorise.teyvatbosses.item;

import com.velorise.teyvatbosses.compat.StavesElementBridge;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shared helper for Leggings infused with two {@link StormBeadsItem}s in a Crafting Table
 * ({@code [Storm Beads][Any Leggings][Storm Beads]}).
 * Pressing Ctrl triggers a long forward Electro Dash (~10-12 blocks) leaving a crackling
 * Electro lightning trail that deals Electro damage over time to enemies along the path.
 */
public final class ThunderLeggingsHelper {

    public static final String TAG_THUNDER_DASH = "ThunderDashLeggings";
    public static final int COOLDOWN_TICKS = 90;       // 4.5s cooldown
    public static final int DASH_TICKS = 7;            // ~10-12 blocks smooth surge
    public static final int TRAIL_LIFETIME_TICKS = 70; // 3.5s lingering Electro trail
    public static final int TRAIL_DOT_INTERVAL = 10;   // 0.5s DoT tick rate
    public static final float DASH_IMPACT_DMG = 6.0F;
    public static final float TRAIL_DOT_DMG = 4.0F;

    private static final DustParticleOptions ELECTRO_DUST =
            new DustParticleOptions(new Vector3f(0.72F, 0.25F, 1.0F), 1.35F);

    private static final Map<UUID, Long> COOLDOWN_UNTIL_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, ActiveDash> ACTIVE_DASHES = new ConcurrentHashMap<>();
    private static final Map<UUID, List<TrailNode>> ACTIVE_TRAILS = new ConcurrentHashMap<>();

    private static final class ActiveDash {
        final Vec3 horizDir;
        int ticksLeft;
        final Set<UUID> impactHit = new HashSet<>();

        ActiveDash(Vec3 horizDir, int ticksLeft) {
            this.horizDir = horizDir;
            this.ticksLeft = ticksLeft;
        }
    }

    private static final class TrailNode {
        final Vec3 pos;
        int ticksLeft;
        int dotTicker;

        TrailNode(Vec3 pos, int ticksLeft) {
            this.pos = pos;
            this.ticksLeft = ticksLeft;
            this.dotTicker = TRAIL_DOT_INTERVAL;
        }
    }

    private ThunderLeggingsHelper() {}

    public static boolean hasThunderDash(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        CustomData cd = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return cd.copyTag().getBoolean(TAG_THUNDER_DASH);
    }

    public static boolean isWearingInfusedLeggings(LivingEntity entity) {
        return entity != null && hasThunderDash(entity.getItemBySlot(EquipmentSlot.LEGS));
    }

    public static ItemStack infuseLeggings(ItemStack leggings) {
        ItemStack out = leggings.copyWithCount(1);
        CustomData.update(DataComponents.CUSTOM_DATA, out, tag -> tag.putBoolean(TAG_THUNDER_DASH, true));
        ItemLore currentLore = out.getOrDefault(DataComponents.LORE, ItemLore.EMPTY);
        Component line = Component.translatable("tooltip.velorise_teyvat_bosses.thunder_leggings_dash")
                .withStyle(style -> style.withColor(ChatFormatting.LIGHT_PURPLE).withItalic(false));
        out.set(DataComponents.LORE, currentLore.withLineAdded(line));
        return out;
    }

    public static void tryStartDash(ServerPlayer player) {
        if (player == null || !player.isAlive() || player.isSpectator()) return;
        if (!isWearingInfusedLeggings(player)) return;
        if (player.isPassenger() || player.isFallFlying()) return;

        ServerLevel sl = player.serverLevel();
        long now = sl.getGameTime();
        long readyAt = COOLDOWN_UNTIL_TICK.getOrDefault(player.getUUID(), 0L);
        if (now < readyAt) {
            float remSec = (readyAt - now) / 20.0F;
            player.displayClientMessage(Component.translatable("message.velorise_teyvat_bosses.thunder_dash.cooldown",
                    String.format(java.util.Locale.ROOT, "%.1f", remSec)).withStyle(ChatFormatting.LIGHT_PURPLE), true);
            return;
        }

        Vec3 look = player.getLookAngle();
        Vec3 horiz = new Vec3(look.x, 0.0D, look.z);
        if (horiz.lengthSqr() < 1e-4D) {
            float rad = player.getYRot() * ((float) Math.PI / 180.0F);
            horiz = new Vec3(-Math.sin(rad), 0.0D, Math.cos(rad));
        }
        horiz = horiz.normalize();

        COOLDOWN_UNTIL_TICK.put(player.getUUID(), now + COOLDOWN_TICKS);
        ACTIVE_DASHES.put(player.getUUID(), new ActiveDash(horiz, DASH_TICKS));

        // Initial burst velocity + SFX + lightning burst
        double lift = player.onGround() ? 0.14D : Math.max(0.04D, player.getDeltaMovement().y * 0.25D);
        player.setDeltaMovement(horiz.x * 1.65D, lift, horiz.z * 1.65D);
        player.hurtMarked = true;
        player.fallDistance = 0.0F;

        sl.playSound(null, player.getX(), player.getY() + 0.8D, player.getZ(),
                SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.55F, 1.55F);
        sl.playSound(null, player.getX(), player.getY() + 0.8D, player.getZ(),
                SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 0.80F, 1.35F);
        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 0.9D, player.getZ(), 20, 0.45D, 0.55D, 0.45D, 0.18D);
        sl.sendParticles(ELECTRO_DUST, player.getX(), player.getY() + 0.8D, player.getZ(), 14, 0.40D, 0.45D, 0.40D, 0.02D);

        if (player.getRandom().nextFloat() < 0.30F) {
            player.getItemBySlot(EquipmentSlot.LEGS).hurtAndBreak(1, player, EquipmentSlot.LEGS);
        }
    }

    public static void tickServerPlayer(ServerPlayer player) {
        if (player == null || !player.isAlive()) return;
        ServerLevel sl = player.serverLevel();
        UUID uid = player.getUUID();

        // 1. Advance active forward Electro Dash & lay down trail nodes
        ActiveDash dash = ACTIVE_DASHES.get(uid);
        if (dash != null) {
            if (player.isPassenger() || player.isFallFlying() || dash.ticksLeft <= 0) {
                ACTIVE_DASHES.remove(uid);
            } else {
                dash.ticksLeft--;
                double vy = dash.ticksLeft >= DASH_TICKS - 2 ? 0.08D : Math.max(-0.04D, player.getDeltaMovement().y * 0.5D);
                player.setDeltaMovement(dash.horizDir.x * 1.55D, vy, dash.horizDir.z * 1.55D);
                player.hurtMarked = true;
                player.fallDistance = 0.0F;

                Vec3 nodePos = player.position().add(0.0D, 0.25D, 0.0D);
                ACTIVE_TRAILS.computeIfAbsent(uid, k -> new ArrayList<>())
                        .add(new TrailNode(nodePos, TRAIL_LIFETIME_TICKS));

                // Dash body VFX
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 0.8D, player.getZ(), 8, 0.35D, 0.5D, 0.35D, 0.12D);
                sl.sendParticles(ELECTRO_DUST, player.getX(), player.getY() + 0.6D, player.getZ(), 6, 0.30D, 0.35D, 0.30D, 0.01D);

                // Immediate Electro slash hit to enemies passed through
                AABB sweep = player.getBoundingBox().inflate(1.35D);
                for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, sweep,
                        le -> le.isAlive() && le != player && !(le instanceof Player))) {
                    if (dash.impactHit.add(e.getUUID())) {
                        e.invulnerableTime = 0;
                        StavesElementBridge.dealPlayerElementalDamage(e, player, "ELECTRO", DASH_IMPACT_DMG, 1.0F, false, 0.25F);
                        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + e.getBbHeight() * 0.5D, e.getZ(), 10, 0.35D, 0.4D, 0.35D, 0.14D);
                    }
                }
                if (dash.ticksLeft <= 0) {
                    ACTIVE_DASHES.remove(uid);
                }
            }
        }

        // 2. Tick lingering Electro Trail nodes (crackling visuals + Electro DoT over time)
        List<TrailNode> nodes = ACTIVE_TRAILS.get(uid);
        if (nodes != null && !nodes.isEmpty()) {
            Set<UUID> damagedThisTick = null;
            Iterator<TrailNode> it = nodes.iterator();
            while (it.hasNext()) {
                TrailNode node = it.next();
                node.ticksLeft--;
                if (node.ticksLeft <= 0) {
                    it.remove();
                    continue;
                }
                if ((node.ticksLeft & 3) == 0) {
                    sl.sendParticles(ELECTRO_DUST, node.pos.x, node.pos.y + 0.25D, node.pos.z, 2, 0.45D, 0.25D, 0.45D, 0.01D);
                }
                if ((node.ticksLeft % 6) == 0) {
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, node.pos.x, node.pos.y + 0.35D, node.pos.z, 2, 0.45D, 0.30D, 0.45D, 0.06D);
                }

                node.dotTicker--;
                if (node.dotTicker <= 0) {
                    node.dotTicker = TRAIL_DOT_INTERVAL;
                    AABB zone = new AABB(node.pos, node.pos).inflate(1.75D, 1.4D, 1.75D);
                    for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, zone,
                            le -> le.isAlive() && le != player && !(le instanceof Player))) {
                        if (damagedThisTick == null) damagedThisTick = new HashSet<>();
                        if (damagedThisTick.add(e.getUUID())) {
                            e.invulnerableTime = 0;
                            StavesElementBridge.dealPlayerElementalDamage(e, player, "ELECTRO", TRAIL_DOT_DMG, 0.5F, false, 0.25F);
                            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + e.getBbHeight() * 0.5D, e.getZ(), 6, 0.30D, 0.35D, 0.30D, 0.10D);
                        }
                    }
                }
            }
            if (nodes.isEmpty()) {
                ACTIVE_TRAILS.remove(uid);
            }
        }
    }
}
