package com.velorise.teyvatbosses.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Entity;

/** Genshin-authentic asymmetric curved Electro Strike Probe crystal spire with fractured obsidian base and floating splinters. */
public class ThunderStrikeProbeModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("thunder_strike_probe"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE =
            new ModelLayerLocation(TeyvatBossesConstants.id("thunder_strike_probe"), "emissive");

    private final ModelPart root;

    public ThunderStrikeProbeModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.04F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition root = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        root.addOrReplaceChild("rubble_n", CubeListBuilder.create()
                .texOffs(2, 2).addBox(-2.00F, -3.00F, -1.50F, 4.00F, 3.00F, 3.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -0.00F, -3.20F, -0.2793F, 0.2094F, 0.1396F));
        root.addOrReplaceChild("rubble_s", CubeListBuilder.create()
                .texOffs(18, 2).addBox(-2.00F, -3.00F, -1.50F, 4.00F, 3.00F, 3.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.60F, -0.00F, 3.00F, 0.3142F, -0.3840F, -0.1745F));
        root.addOrReplaceChild("rubble_e", CubeListBuilder.create()
                .texOffs(34, 2).addBox(-1.50F, -4.00F, -2.00F, 3.00F, 4.00F, 4.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(3.20F, -0.00F, -0.40F, -0.1396F, -0.2443F, 0.3491F));
        root.addOrReplaceChild("rubble_w", CubeListBuilder.create()
                .texOffs(50, 2).addBox(-1.50F, -3.00F, -2.00F, 3.00F, 3.00F, 4.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-3.00F, -0.00F, 0.80F, 0.1745F, 0.4538F, -0.3142F));
        root.addOrReplaceChild("socket_lo", CubeListBuilder.create()
                .texOffs(66, 2).addBox(-3.00F, -3.00F, -3.00F, 6.00F, 3.00F, 6.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -0.00F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        root.addOrReplaceChild("socket_hi", CubeListBuilder.create()
                .texOffs(92, 2).addBox(-2.00F, -4.00F, -2.00F, 4.00F, 4.00F, 4.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -2.50F, 0.00F, 0.0000F, 0.2618F, 0.0000F));
        root.addOrReplaceChild("spire_s1", CubeListBuilder.create()
                .texOffs(110, 2).addBox(-2.00F, -8.00F, -1.50F, 4.00F, 8.00F, 3.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -4.50F, 0.00F, -0.0873F, 0.6109F, 0.0698F));
        root.addOrReplaceChild("spire_s2", CubeListBuilder.create()
                .texOffs(2, 15).addBox(-1.50F, -9.00F, -1.50F, 3.00F, 9.00F, 3.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.86F, -11.63F, 0.51F, -0.1745F, 0.5585F, 0.1222F));
        root.addOrReplaceChild("spire_s3", CubeListBuilder.create()
                .texOffs(16, 15).addBox(-1.00F, -8.00F, -1.00F, 2.00F, 8.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(2.59F, -19.55F, 1.72F, -0.2618F, 0.4887F, 0.1571F));
        root.addOrReplaceChild("spire_tip", CubeListBuilder.create()
                .texOffs(26, 15).addBox(-0.50F, -6.00F, -1.00F, 1.00F, 6.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(4.54F, -26.29F, 3.37F, -0.3316F, 0.4189F, 0.1920F));
        root.addOrReplaceChild("energy_rib", CubeListBuilder.create()
                .texOffs(34, 15).addBox(-1.00F, -14.00F, -0.50F, 2.00F, 14.00F, 1.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.20F, -6.50F, -0.40F, -0.1222F, 0.5934F, 0.0873F));
        root.addOrReplaceChild("shard_fl", CubeListBuilder.create()
                .texOffs(42, 15).addBox(-1.00F, -11.00F, -1.00F, 2.00F, 11.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-2.00F, -2.80F, -1.00F, 0.2094F, 0.4189F, -0.3840F));
        root.addOrReplaceChild("shard_fl_t", CubeListBuilder.create()
                .texOffs(52, 15).addBox(-0.50F, -5.00F, -0.50F, 1.00F, 5.00F, 1.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-6.45F, -11.55F, -2.90F, 0.2793F, 0.4189F, -0.4538F));
        root.addOrReplaceChild("shard_fr", CubeListBuilder.create()
                .texOffs(58, 15).addBox(-1.00F, -10.00F, -1.00F, 2.00F, 10.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(2.10F, -2.40F, 1.00F, -0.2618F, -0.5236F, 0.4189F));
        root.addOrReplaceChild("shard_fr_t", CubeListBuilder.create()
                .texOffs(68, 15).addBox(-0.50F, -5.00F, -0.50F, 1.00F, 5.00F, 1.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(4.63F, -11.00F, 3.06F, -0.3491F, -0.5236F, 0.4887F));
        root.addOrReplaceChild("shard_bk", CubeListBuilder.create()
                .texOffs(74, 15).addBox(-1.00F, -12.00F, -1.00F, 2.00F, 12.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.50F, -3.60F, -2.20F, 0.3840F, 0.1396F, 0.1396F));
        root.addOrReplaceChild("float_a", CubeListBuilder.create()
                .texOffs(84, 15).addBox(-0.50F, -2.50F, -0.50F, 1.00F, 5.00F, 1.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(4.60F, -17.50F, -2.00F, -0.2443F, 0.6109F, 0.3840F));
        root.addOrReplaceChild("float_b", CubeListBuilder.create()
                .texOffs(90, 15).addBox(-0.50F, -2.00F, -0.50F, 1.00F, 4.00F, 1.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-4.50F, -21.50F, 2.20F, 0.2793F, -0.4887F, -0.4189F));
        root.addOrReplaceChild("float_c", CubeListBuilder.create()
                .texOffs(96, 15).addBox(-0.50F, -2.00F, -0.50F, 1.00F, 4.00F, 1.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(1.20F, -25.00F, -4.20F, -0.3491F, 0.2094F, -0.2443F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, consumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
