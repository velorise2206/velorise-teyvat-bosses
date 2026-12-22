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

/** Sleek razor-sharp Genshin-authentic Electro Feather Plume blade (zero chunky center cube). */
public class ThunderFeatherPlumeModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("thunder_feather_plume"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE =
            new ModelLayerLocation(TeyvatBossesConstants.id("thunder_feather_plume"), "emissive");

    private final ModelPart root;

    public ThunderFeatherPlumeModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.035F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition root = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.0F));

        // Central glowing Electro quill spine
        root.addOrReplaceChild("quill", CubeListBuilder.create()
                .texOffs(2, 2).addBox(-0.55F, -0.55F, -9.5F, 1.1F, 1.1F, 19.0F, new CubeDeformation(inflate))
                .texOffs(2, 0).addBox(-0.35F, -0.35F, 9.2F, 0.7F, 0.7F, 4.5F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4.0D)));

        // Inner luminous lavender razor vanes (swept back)
        root.addOrReplaceChild("vane_inner_l", CubeListBuilder.create()
                .texOffs(4, 14).addBox(-3.4F, -0.22F, -4.0F, 3.4F, 0.44F, 10.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-0.4F, 0.0F, 1.2F, 0.0F, -0.26F, 0.06F));
        root.addOrReplaceChild("vane_inner_r", CubeListBuilder.create()
                .texOffs(4, 14).addBox(0.0F, -0.22F, -4.0F, 3.4F, 0.44F, 10.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.4F, 0.0F, 1.2F, 0.0F, 0.26F, -0.06F));

        // Outer royal-indigo swept feather barbs
        root.addOrReplaceChild("vane_outer_l", CubeListBuilder.create()
                .texOffs(34, 8).addBox(-3.2F, -0.24F, -5.5F, 3.2F, 0.48F, 9.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-1.4F, 0.0F, -2.0F, 0.0F, -0.40F, 0.10F));
        root.addOrReplaceChild("vane_outer_r", CubeListBuilder.create()
                .texOffs(34, 8).addBox(0.0F, -0.24F, -5.5F, 3.2F, 0.48F, 9.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(1.4F, 0.0F, -2.0F, 0.0F, 0.40F, -0.10F));

        // Trailing tail plume
        root.addOrReplaceChild("tail_vane", CubeListBuilder.create()
                .texOffs(6, 24).addBox(-1.6F, -0.20F, -5.5F, 3.2F, 0.40F, 5.5F, new CubeDeformation(inflate)),
                PartPose.offset(0.0F, 0.0F, -5.5F));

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
