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
        this.coreHeart.yRot = timeTicks * 0.045F;
        this.coreHeart.xRot = Mth.sin(timeTicks * 0.04F) * 0.06F;
        this.ringInner.yRot = -timeTicks * 0.065F;
        this.ringInner.xRot = 0.14F;
        this.ringInner.zRot = 0.0F;
        this.ringOuter.yRot = timeTicks * 0.035F;
        this.ringOuter.xRot = 0.0F;
        this.ringOuter.zRot = 0.0F;
    }

    public void setCorollaForm(boolean corolla) {
        this.ringOuter.visible = !corolla;
    }

    public void copyPoseFrom(CryoWeakpointCoreModel<?> other) {
        this.root.copyFrom(other.root);
        this.coreHeart.copyFrom(other.coreHeart);
        this.ringInner.copyFrom(other.ringInner);
        this.ringOuter.copyFrom(other.ringOuter);
        this.ringOuter.visible = other.ringOuter.visible;
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.04F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = build_root(rootDef, inflate);
        build_core_heart(b_root, inflate);
        build_ring_inner(b_root, inflate);
        build_ring_outer(b_root, inflate);
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static PartDefinition build_root(PartDefinition parent, float inflate) {
        return parent.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
    }

    private static PartDefinition build_core_heart(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("core_heart", CubeListBuilder.create(), PartPose.ZERO);
        // Compact faceted Cryo diamond crystal core (6x8x6 + sharp top/bottom tips)
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(26, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, -4.6F, 0.0F, 0.0F, 0.7854F, 0.0F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(26, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 4.6F, 0.0F, 3.1416F, 0.7854F, 0.0F));
        return part;
    }

    private static PartDefinition build_ring_inner(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("ring_inner", CubeListBuilder.create(), PartPose.ZERO);
        // 4 compact frost crystal shards hugging the core tightly (radius 5.2px instead of 11.5px)
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.2F, -0.35F, 0.0F, 0.0F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(5.2F, 0.0F, 0.0F, -0.35F, 1.5708F, 0.0F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -5.2F, -0.35F, 3.1416F, 0.0F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-5.2F, 0.0F, 0.0F, -0.35F, 4.7124F, 0.0F));
        return part;
    }

    private static PartDefinition build_ring_outer(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("ring_outer", CubeListBuilder.create(), PartPose.ZERO);
        // Root-phase frost crystal collar (4 angled base spikes at radius 6.6px; hidden in Corolla form)
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(12, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(4.65F, 2.0F, 4.65F, -0.62F, 0.7854F, 0.0F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(12, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(4.65F, 2.0F, -4.65F, -0.62F, 2.3562F, 0.0F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(12, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-4.65F, 2.0F, -4.65F, -0.62F, 3.9270F, 0.0F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(12, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-4.65F, 2.0F, 4.65F, -0.62F, 5.4978F, 0.0F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
