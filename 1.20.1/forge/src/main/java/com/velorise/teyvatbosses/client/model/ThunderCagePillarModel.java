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

/** Sleek Electro anchor crystal spire used at the corners of Homing Thunder Cage & Walls of Lightning. */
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

        // Grounded stepped obsidian-indigo anchor socket so the pillar plants firmly into terrain
        root.addOrReplaceChild("anchor_socket", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(inflate))
                .texOffs(0, 9).addBox(-2.0F, -4.5F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

        // 2 angled dark obsidian corner spurs gripping the base
        root.addOrReplaceChild("anchor_spur_l", CubeListBuilder.create()
                .texOffs(22, 18).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-2.7F, -0.4F, 0.0F, 0.0F, 0.0F, 0.28F));
        root.addOrReplaceChild("anchor_spur_r", CubeListBuilder.create()
                .texOffs(22, 18).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(2.7F, -0.4F, 0.0F, 0.0F, 0.0F, -0.28F));

        // Armored Electro conduit shaft + mid containment collar
        root.addOrReplaceChild("anchor_base", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-1.5F, -13.5F, -1.5F, 3.0F, 10.0F, 3.0F, new CubeDeformation(inflate))
                .texOffs(0, 18).addBox(-2.5F, -14.8F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

        // Faceted glowing Electro crystal crown spire
        root.addOrReplaceChild("anchor_tip", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-1.0F, -22.2F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(inflate))
                .texOffs(50, 0).addBox(-0.5F, -26.8F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

        // Crossed 2D alpha-cutout Electro arc planes (crisp pixel-art lightning)
        root.addOrReplaceChild("arc_plane_a", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-5.0F, -26.0F, 0.0F, 10.0F, 24.0F, 0.0F, new CubeDeformation(inflate, inflate, inflate + 0.025F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("arc_plane_b", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-5.0F, -26.0F, 0.0F, 10.0F, 24.0F, 0.0F, new CubeDeformation(inflate, inflate, inflate + 0.025F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, consumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
