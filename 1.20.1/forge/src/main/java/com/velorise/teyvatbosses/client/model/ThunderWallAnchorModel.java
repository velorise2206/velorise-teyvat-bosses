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

/** Ultra-sleek Genshin-authentic plasma-blade edge anchor for Walls of Lightning. */
public class ThunderWallAnchorModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("thunder_wall_anchor"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE =
            new ModelLayerLocation(TeyvatBossesConstants.id("thunder_wall_anchor"), "emissive");

    private final ModelPart root;

    public ThunderWallAnchorModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.04F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition root = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        root.addOrReplaceChild("spine_lo", CubeListBuilder.create()
                .texOffs(2, 2).addBox(-0.60F, -20.00F, -0.60F, 1.20F, 20.00F, 1.20F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -1.50F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        root.addOrReplaceChild("spine_hi", CubeListBuilder.create()
                .texOffs(8, 2).addBox(-0.47F, -21.00F, -0.47F, 0.95F, 21.00F, 0.95F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -21.50F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        root.addOrReplaceChild("foot_blade", CubeListBuilder.create()
                .texOffs(14, 2).addBox(-1.50F, -3.00F, -1.50F, 3.00F, 3.00F, 3.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -0.00F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        root.addOrReplaceChild("lo_prong_f", CubeListBuilder.create()
                .texOffs(28, 2).addBox(-0.50F, -8.00F, -1.00F, 1.00F, 8.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -2.80F, -0.80F, 0.3491F, 0.0000F, 0.0000F));
        root.addOrReplaceChild("lo_prong_b", CubeListBuilder.create()
                .texOffs(36, 2).addBox(-0.50F, -8.00F, -1.00F, 1.00F, 8.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -2.80F, 0.80F, -0.3491F, 0.0000F, 0.0000F));
        root.addOrReplaceChild("mid_crest", CubeListBuilder.create()
                .texOffs(44, 2).addBox(-1.00F, -2.00F, -2.00F, 2.00F, 4.00F, 4.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -21.00F, 0.00F, -0.7854F, 0.0000F, 0.0000F));
        root.addOrReplaceChild("mid_core", CubeListBuilder.create()
                .texOffs(58, 2).addBox(-1.00F, -1.00F, -1.00F, 2.00F, 2.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -21.00F, 0.00F, -0.7854F, 0.7854F, 0.0000F));
        root.addOrReplaceChild("hi_prong_f", CubeListBuilder.create()
                .texOffs(68, 2).addBox(-0.50F, -9.00F, -1.00F, 1.00F, 9.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -33.00F, -0.70F, 0.2793F, 0.0000F, 0.0000F));
        root.addOrReplaceChild("hi_prong_b", CubeListBuilder.create()
                .texOffs(76, 2).addBox(-0.50F, -9.00F, -1.00F, 1.00F, 9.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -33.00F, 0.70F, -0.2793F, 0.0000F, 0.0000F));
        root.addOrReplaceChild("top_needle", CubeListBuilder.create()
                .texOffs(84, 2).addBox(-0.50F, -6.00F, -0.50F, 1.00F, 6.00F, 1.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -42.00F, 0.00F, 0.0000F, 0.7854F, 0.0000F));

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
