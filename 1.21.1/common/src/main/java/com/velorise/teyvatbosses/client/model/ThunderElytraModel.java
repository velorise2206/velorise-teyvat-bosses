// Sleek, thin, curved & tapered 3D Electro Thunder Elytra Model (128x128 Box-UV + Emissive)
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
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.04F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition left = root.addOrReplaceChild("left_wing", CubeListBuilder.create(), PartPose.offset(5.0F, 0.0F, 0.0F));
        PartDefinition right = root.addOrReplaceChild("right_wing", CubeListBuilder.create(), PartPose.offset(-5.0F, 0.0F, 0.0F));
        left.addOrReplaceChild("spar_top_0", CubeListBuilder.create().texOffs(2, 2).addBox(-1.000F, 0.000F, 0.000F, 2.000F, 11.000F, 1.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-0.800F, 0.000F, 0.200F, 0.0698F, -0.0698F, 0.0524F));
        left.addOrReplaceChild("spar_mid_1", CubeListBuilder.create().texOffs(10, 2).addBox(-0.500F, 0.000F, 0.000F, 1.000F, 9.000F, 1.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-1.700F, 10.200F, 1.000F, 0.1745F, -0.1047F, 0.1571F));
        left.addOrReplaceChild("blade_upper_2", CubeListBuilder.create().texOffs(16, 2).addBox(-5.000F, 0.000F, 0.000F, 10.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-4.500F, 0.500F, 0.800F, 0.0873F, -0.1047F, 0.0349F));
        left.addOrReplaceChild("blade_lower_3", CubeListBuilder.create().texOffs(38, 2).addBox(-5.000F, 0.000F, 0.000F, 10.000F, 13.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.000F, 11.200F, 1.900F, 0.2269F, -0.1571F, 0.1047F));
        left.addOrReplaceChild("plume_inner_4", CubeListBuilder.create().texOffs(60, 2).addBox(-3.500F, 0.000F, 0.000F, 7.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-4.100F, 6.800F, 1.600F, 0.1571F, -0.0698F, 0.0524F));
        right.addOrReplaceChild("spar_top_0", CubeListBuilder.create().texOffs(2, 2).mirror().addBox(-1.000F, 0.000F, 0.000F, 2.000F, 11.000F, 1.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.800F, 0.000F, 0.200F, 0.0698F, 0.0698F, -0.0524F));
        right.addOrReplaceChild("spar_mid_1", CubeListBuilder.create().texOffs(10, 2).mirror().addBox(-0.500F, 0.000F, 0.000F, 1.000F, 9.000F, 1.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(1.700F, 10.200F, 1.000F, 0.1745F, 0.1047F, -0.1571F));
        right.addOrReplaceChild("blade_upper_2", CubeListBuilder.create().texOffs(16, 2).mirror().addBox(-5.000F, 0.000F, 0.000F, 10.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(4.500F, 0.500F, 0.800F, 0.0873F, 0.1047F, -0.0349F));
        right.addOrReplaceChild("blade_lower_3", CubeListBuilder.create().texOffs(38, 2).mirror().addBox(-5.000F, 0.000F, 0.000F, 10.000F, 13.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(5.000F, 11.200F, 1.900F, 0.2269F, 0.1571F, -0.1047F));
        right.addOrReplaceChild("plume_inner_4", CubeListBuilder.create().texOffs(60, 2).mirror().addBox(-3.500F, 0.000F, 0.000F, 7.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(4.100F, 6.800F, 1.600F, 0.1571F, 0.0698F, -0.0524F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    protected Iterable<ModelPart> headParts() { return ImmutableList.of(); }

    @Override
    protected Iterable<ModelPart> bodyParts() { return ImmutableList.of(this.leftWing, this.rightWing); }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float xRot = 0.2617994F;
        float zRot = -0.2617994F;
        float yOff = 0.0F;
        float yRot = 0.0F;
        if (entity.isFallFlying()) {
            float factor = 1.0F;
            Vec3 vel = entity.getDeltaMovement();
            if (vel.y < 0.0D) {
                Vec3 norm = vel.normalize();
                factor = 1.0F - (float) Math.pow(-norm.y, 1.5D);
            }
            xRot = factor * 0.34906584F + (1.0F - factor) * xRot;
            zRot = factor * (-(float) Math.PI / 2.0F) + (1.0F - factor) * zRot;
        } else if (entity.isCrouching()) {
            xRot = 0.6981317F;
            zRot = (-(float) Math.PI / 4.0F);
            yOff = 3.0F;
            yRot = 0.08726646F;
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
        this.leftWing.xScale = 1.48F; this.leftWing.yScale = 1.05F; this.leftWing.zScale = 1.0F;
        this.rightWing.xScale = 1.48F; this.rightWing.yScale = 1.05F; this.rightWing.zScale = 1.0F;
    }
}
