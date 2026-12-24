// HD 256x256 Zero-Z-Fighting Inazuma 'Wings of the Stormstrider' ThunderElytraModel
package com.velorise.teyvatbosses.client.model;

import com.google.common.collect.ImmutableList;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ThunderElytraModel<T extends LivingEntity> extends AgeableListModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(TeyvatBossesConstants.id("thunder_elytra"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE = new ModelLayerLocation(TeyvatBossesConstants.id("thunder_elytra"), "emissive");

    private final ModelPart rightWing;
    private final ModelPart leftWing;

    public ThunderElytraModel(ModelPart root) {
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.11F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition left = root.addOrReplaceChild("left_wing", CubeListBuilder.create(), PartPose.offset(5.0F, -0.5F, 0.0F));
        PartDefinition right = root.addOrReplaceChild("right_wing", CubeListBuilder.create(), PartPose.offset(-5.0F, -0.5F, 0.0F));
        left.addOrReplaceChild("spar_top_0", CubeListBuilder.create().texOffs(2, 2).addBox(-1.500F, 0.000F, 0.000F, 3.000F, 24.000F, 1.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-1.500F, -2.000F, 0.200F, 0.0611F, -0.0698F, 0.0524F));
        left.addOrReplaceChild("spar_mid_1", CubeListBuilder.create().texOffs(12, 2).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 20.000F, 1.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-2.800F, 20.000F, 1.800F, 0.1745F, -0.1047F, 0.1484F));
        left.addOrReplaceChild("blade_upper_2", CubeListBuilder.create().texOffs(20, 2).addBox(-11.000F, 0.000F, 0.000F, 22.000F, 24.000F, 1.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-11.000F, -1.500F, 1.400F, 0.0785F, -0.0960F, 0.0349F));
        left.addOrReplaceChild("blade_lower_3", CubeListBuilder.create().texOffs(68, 2).addBox(-11.000F, 0.000F, 0.000F, 22.000F, 28.000F, 1.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-12.000F, 21.000F, 3.600F, 0.2182F, -0.1484F, 0.0960F));
        right.addOrReplaceChild("spar_top_0", CubeListBuilder.create().texOffs(2, 2).mirror().addBox(-1.500F, 0.000F, 0.000F, 3.000F, 24.000F, 1.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(1.500F, -2.000F, 0.200F, 0.0611F, 0.0698F, -0.0524F));
        right.addOrReplaceChild("spar_mid_1", CubeListBuilder.create().texOffs(12, 2).mirror().addBox(-1.000F, 0.000F, 0.000F, 2.000F, 20.000F, 1.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(2.800F, 20.000F, 1.800F, 0.1745F, 0.1047F, -0.1484F));
        right.addOrReplaceChild("blade_upper_2", CubeListBuilder.create().texOffs(20, 2).mirror().addBox(-11.000F, 0.000F, 0.000F, 22.000F, 24.000F, 1.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(11.000F, -1.500F, 1.400F, 0.0785F, 0.0960F, -0.0349F));
        right.addOrReplaceChild("blade_lower_3", CubeListBuilder.create().texOffs(68, 2).mirror().addBox(-11.000F, 0.000F, 0.000F, 22.000F, 28.000F, 1.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(12.000F, 21.000F, 3.600F, 0.2182F, 0.1484F, -0.0960F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    protected Iterable<ModelPart> headParts() { return ImmutableList.of(); }

    @Override
    protected Iterable<ModelPart> bodyParts() { return ImmutableList.of(this.leftWing, this.rightWing); }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // Wide majestic open-wing stance even while standing idle (-55 deg spread)
        float xRot = 0.31415927F;
        float zRot = -0.9599311F;
        float yOff = -0.5F;
        float yRot = 0.08726646F;
        if (entity.isFallFlying()) {
            float factor = 1.0F;
            Vec3 vel = entity.getDeltaMovement();
            if (vel.y < 0.0D) {
                Vec3 norm = vel.normalize();
                factor = 1.0F - (float) Math.pow(-norm.y, 1.5D);
            }
            xRot = factor * 0.34906584F + (1.0F - factor) * xRot;
            zRot = factor * (-1.7802358F) + (1.0F - factor) * zRot;
            yRot = (1.0F - factor) * yRot;
        } else if (entity.isCrouching()) {
            xRot = 0.6981317F;
            zRot = -1.1170107F;
            yOff = 2.5F;
            yRot = 0.10471976F;
        }
        this.leftWing.y = yOff;
        if (entity instanceof AbstractClientPlayer player) {
            player.elytraRotX += (xRot - player.elytraRotX) * 0.1F;
            player.elytraRotY += (yRot - player.elytraRotY) * 0.1F;
            player.elytraRotZ += (zRot - player.elytraRotZ) * 0.1F;
            this.leftWing.xRot = player.elytraRotX;
            this.leftWing.yRot = player.elytraRotY;
            this.leftWing.zRot = player.elytraRotZ;
        } else {
            this.leftWing.xRot = xRot;
            this.leftWing.zRot = zRot;
            this.leftWing.yRot = yRot;
        }
        this.rightWing.y = this.leftWing.y;
        this.rightWing.xRot = this.leftWing.xRot;
        this.rightWing.yRot = -this.leftWing.yRot;
        this.rightWing.zRot = -this.leftWing.zRot;
        // 0.5x HD pixel-density scale boosted to 1.36x width & 1.12x span (larger than vanilla, razor-thin in Z!)
        this.leftWing.xScale = 0.76F; this.leftWing.yScale = 0.62F; this.leftWing.zScale = 0.50F;
        this.rightWing.xScale = 0.76F; this.rightWing.yScale = 0.62F; this.rightWing.zScale = 0.50F;
    }
}
