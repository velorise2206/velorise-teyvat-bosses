// Solid 3D Faceted Cryo Weakpoint Core (23 cubes, 256x256 Box-UV + Emissive)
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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class CryoWeakpointCoreModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(TeyvatBossesConstants.id("cryo_weakpoint_core"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE = new ModelLayerLocation(TeyvatBossesConstants.id("cryo_weakpoint_core"), "emissive");

    public final ModelPart root;
    public final ModelPart coreHeart;
    public final ModelPart ringInner;
    public final ModelPart ringOuter;

    public CryoWeakpointCoreModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        this.coreHeart = this.root.getChild("core_heart");
        this.ringInner = this.root.getChild("ring_inner");
        this.ringOuter = this.root.getChild("ring_outer");
    }

    public void animate(float timeTicks) {
        this.coreHeart.yRot = timeTicks * 0.085F;
        this.coreHeart.xRot = Mth.sin(timeTicks * 0.06F) * 0.16F;
        this.ringInner.yRot = -timeTicks * 0.145F;
        this.ringInner.xRot = 0.42F + Mth.sin(timeTicks * 0.05F) * 0.12F;
        this.ringInner.zRot = 0.25F;
        this.ringOuter.yRot = timeTicks * 0.105F;
        this.ringOuter.xRot = -0.38F + Mth.cos(timeTicks * 0.045F) * 0.12F;
        this.ringOuter.zRot = -0.32F;
    }

    public void copyPoseFrom(CryoWeakpointCoreModel<?> other) {
        this.root.copyFrom(other.root);
        this.coreHeart.copyFrom(other.coreHeart);
        this.ringInner.copyFrom(other.ringInner);
        this.ringOuter.copyFrom(other.ringOuter);
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.05F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = build_root(rootDef, inflate);
        PartDefinition b_core_heart = build_core_heart(b_root, inflate);
        PartDefinition b_ring_inner = build_ring_inner(b_root, inflate);
        PartDefinition b_ring_outer = build_ring_outer(b_root, inflate);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static PartDefinition build_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        return part;
    }

    private static PartDefinition build_core_heart(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("core_heart", CubeListBuilder.create(), PartPose.ZERO);
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(2, 2).addBox(-5.000F, -6.000F, -5.000F, 10.000F, 12.000F, 10.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(44, 2).addBox(-5.000F, -5.000F, -5.000F, 10.000F, 10.000F, 10.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, -0.7854F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(44, 2).addBox(-5.000F, -5.000F, -5.000F, 10.000F, 10.000F, 10.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.7854F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(86, 2).addBox(-2.500F, -3.500F, -2.500F, 5.000F, 7.000F, 5.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -7.500F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(86, 2).addBox(-2.500F, -3.500F, -2.500F, 5.000F, 7.000F, 5.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 7.500F, 0.000F, -3.1416F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(108, 2).addBox(-2.000F, -3.000F, -2.000F, 4.000F, 6.000F, 4.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, -0.000F, 6.200F, -0.7854F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(108, 2).addBox(-2.000F, -3.000F, -2.000F, 4.000F, 6.000F, 4.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(6.200F, -0.000F, 0.000F, -0.7854F, 1.5708F, -0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(108, 2).addBox(-2.000F, -3.000F, -2.000F, 4.000F, 6.000F, 4.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.000F, -6.200F, -0.7854F, 3.1416F, -0.0000F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(108, 2).addBox(-2.000F, -3.000F, -2.000F, 4.000F, 6.000F, 4.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-6.200F, -0.000F, -0.000F, -0.7854F, 4.7124F, -0.0000F));
        return part;
    }

    private static PartDefinition build_ring_inner(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("ring_inner", CubeListBuilder.create(), PartPose.ZERO);
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(126, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.500F, 11.500F, -0.5585F, 0.0000F, -0.3142F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(126, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(9.959F, 1.500F, 5.750F, -0.5585F, 1.0472F, -0.3142F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(126, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(9.959F, -1.500F, -5.750F, -0.5585F, 2.0944F, -0.3142F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(126, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, 1.500F, -11.500F, -0.5585F, 3.1416F, -0.3142F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(126, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-9.959F, -1.500F, -5.750F, -0.5585F, 4.1888F, -0.3142F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(126, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-9.959F, 1.500F, 5.750F, -0.5585F, 5.2360F, -0.3142F));
        return part;
    }

    private static PartDefinition build_ring_outer(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("ring_outer", CubeListBuilder.create(), PartPose.ZERO);
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(136, 2).addBox(-1.000F, -2.500F, -1.500F, 2.000F, 5.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 15.000F, -1.2566F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(136, 2).addBox(-1.000F, -2.500F, -1.500F, 2.000F, 5.000F, 3.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(10.607F, -0.000F, 10.607F, -1.2566F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(136, 2).addBox(-1.000F, -2.500F, -1.500F, 2.000F, 5.000F, 3.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(15.000F, -0.000F, 0.000F, -1.2566F, 1.5708F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(136, 2).addBox(-1.000F, -2.500F, -1.500F, 2.000F, 5.000F, 3.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(10.607F, -0.000F, -10.607F, -1.2566F, 2.3562F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(136, 2).addBox(-1.000F, -2.500F, -1.500F, 2.000F, 5.000F, 3.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -0.000F, -15.000F, -1.2566F, 3.1416F, -0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(136, 2).addBox(-1.000F, -2.500F, -1.500F, 2.000F, 5.000F, 3.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-10.607F, -0.000F, -10.607F, -1.2566F, 3.9270F, -0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(136, 2).addBox(-1.000F, -2.500F, -1.500F, 2.000F, 5.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-15.000F, -0.000F, -0.000F, -1.2566F, 4.7124F, -0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(136, 2).addBox(-1.000F, -2.500F, -1.500F, 2.000F, 5.000F, 3.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-10.607F, -0.000F, 10.607F, -1.2566F, 5.4978F, -0.0000F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
