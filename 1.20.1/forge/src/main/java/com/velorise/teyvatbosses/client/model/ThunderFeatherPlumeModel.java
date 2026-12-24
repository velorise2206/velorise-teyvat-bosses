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

        // Slim faceted obsidian & Electro central quill spine
        root.addOrReplaceChild("quill", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 18.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));

        // Razor-sharp notched Electro feather blade (horizontal alpha-cutout plane + subtle V-dihedral)
        root.addOrReplaceChild("feather_blade_h", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-6.0F, -11.0F, 0.0F, 12.0F, 22.0F, 0.0F, new CubeDeformation(inflate, inflate, inflate + 0.025F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));

        // Vertical stabilizing Electro energy fin along the quill (crossed X-blade profile)
        root.addOrReplaceChild("feather_blade_v", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-6.0F, -11.0F, 0.0F, 12.0F, 22.0F, 0.0F, new CubeDeformation(inflate, inflate, inflate + 0.025F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 1.5708F));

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
