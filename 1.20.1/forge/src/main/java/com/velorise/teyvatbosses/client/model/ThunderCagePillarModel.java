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

/** Slim Genshin-authentic high-voltage Electro Cage corner anchor rod with spiral fins and twin fork crown. */
public class ThunderCagePillarModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("thunder_cage_pillar"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE =
            new ModelLayerLocation(TeyvatBossesConstants.id("thunder_cage_pillar"), "emissive");

    private final ModelPart root;

    public ThunderCagePillarModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.04F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition root = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        root.addOrReplaceChild("base_pin", CubeListBuilder.create()
                .texOffs(2, 2).addBox(-2.00F, -2.00F, -2.00F, 4.00F, 2.00F, 4.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -0.00F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        root.addOrReplaceChild("base_collar", CubeListBuilder.create()
                .texOffs(20, 2).addBox(-1.50F, -3.00F, -1.50F, 3.00F, 3.00F, 3.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -1.80F, 0.00F, 0.0000F, 0.0000F, 0.0000F));
        root.addOrReplaceChild("rod_lower", CubeListBuilder.create()
                .texOffs(34, 2).addBox(-1.10F, -11.00F, -1.10F, 2.20F, 11.00F, 2.20F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -4.50F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        root.addOrReplaceChild("rod_mid", CubeListBuilder.create()
                .texOffs(44, 2).addBox(-0.93F, -10.00F, -0.93F, 1.85F, 10.00F, 1.85F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -15.50F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        root.addOrReplaceChild("rod_upper", CubeListBuilder.create()
                .texOffs(50, 2).addBox(-0.65F, -9.00F, -0.65F, 1.30F, 9.00F, 1.30F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -25.50F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        root.addOrReplaceChild("core_strip", CubeListBuilder.create()
                .texOffs(56, 2).addBox(-0.50F, -22.00F, -0.50F, 1.00F, 22.00F, 1.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -7.00F, 0.00F, 0.0000F, 0.0000F, 0.0000F));
        root.addOrReplaceChild("fin_lo", CubeListBuilder.create()
                .texOffs(62, 2).addBox(-2.50F, -1.00F, -0.50F, 5.00F, 2.00F, 1.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -9.50F, 0.00F, -0.3840F, 0.2618F, -0.3840F));
        root.addOrReplaceChild("fin_mid", CubeListBuilder.create()
                .texOffs(76, 2).addBox(-2.50F, -1.00F, -0.50F, 5.00F, 2.00F, 1.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -18.00F, 0.00F, 0.3840F, 1.3090F, -0.3840F));
        root.addOrReplaceChild("fin_hi", CubeListBuilder.create()
                .texOffs(90, 2).addBox(-2.00F, -1.00F, -0.50F, 4.00F, 2.00F, 1.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -26.50F, 0.00F, -0.3840F, 2.3562F, 0.3840F));
        root.addOrReplaceChild("fork_l", CubeListBuilder.create()
                .texOffs(102, 2).addBox(-0.50F, -7.00F, -1.00F, 1.00F, 7.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-0.80F, -29.50F, 0.00F, 0.0000F, 0.0000F, -0.4189F));
        root.addOrReplaceChild("fork_r", CubeListBuilder.create()
                .texOffs(110, 2).addBox(-0.50F, -7.00F, -1.00F, 1.00F, 7.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.80F, -29.50F, 0.00F, 0.0000F, 0.0000F, 0.4189F));
        root.addOrReplaceChild("fork_tip_l", CubeListBuilder.create()
                .texOffs(118, 2).addBox(-0.50F, -4.00F, -0.50F, 1.00F, 4.00F, 1.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-3.40F, -35.35F, 0.00F, 0.0000F, 0.0000F, -0.1396F));
        root.addOrReplaceChild("fork_tip_r", CubeListBuilder.create()
                .texOffs(2, 27).addBox(-0.50F, -4.00F, -0.50F, 1.00F, 4.00F, 1.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(3.40F, -35.35F, 0.00F, 0.0000F, 0.0000F, 0.1396F));
        root.addOrReplaceChild("crown_gem", CubeListBuilder.create()
                .texOffs(8, 27).addBox(-1.00F, -1.00F, -1.00F, 2.00F, 2.00F, 2.00F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.00F, -35.80F, 0.00F, -0.7854F, 0.7854F, 0.0000F));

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
