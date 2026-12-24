// Solid 3D Cryo Weakpoint Core (Roots crystal cluster + Corolla crystalline lotus blossom, 128x128 Box-UV + Emissive)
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

    private static final int PETAL_COUNT = 6;
    private static final float INNER_BASE_PITCH = 0.72F;
    private static final float OUTER_BASE_PITCH = 1.08F;

    public final ModelPart root;
    public final ModelPart coreHeart;
    public final ModelPart ringInner;
    public final ModelPart ringOuter;

    public final ModelPart corollaBlossom;
    public final ModelPart blossomHeart;
    private final ModelPart[] innerPetals = new ModelPart[PETAL_COUNT];
    private final ModelPart[] innerBases = new ModelPart[PETAL_COUNT];
    private final ModelPart[] innerTips = new ModelPart[PETAL_COUNT];
    private final ModelPart[] outerPetals = new ModelPart[PETAL_COUNT];
    private final ModelPart[] outerBases = new ModelPart[PETAL_COUNT];
    private final ModelPart[] outerTips = new ModelPart[PETAL_COUNT];

    public CryoWeakpointCoreModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        this.coreHeart = this.root.getChild("core_heart");
        this.ringInner = this.root.getChild("ring_inner");
        this.ringOuter = this.root.getChild("ring_outer");

        this.corollaBlossom = this.root.getChild("corolla_blossom");
        this.blossomHeart = this.corollaBlossom.getChild("blossom_heart");
        for (int i = 0; i < PETAL_COUNT; i++) {
            this.innerPetals[i] = this.corollaBlossom.getChild("in_petal_" + i);
            this.innerBases[i] = this.innerPetals[i].getChild("base");
            this.innerTips[i] = this.innerBases[i].getChild("tip");

            this.outerPetals[i] = this.corollaBlossom.getChild("out_petal_" + i);
            this.outerBases[i] = this.outerPetals[i].getChild("base");
            this.outerTips[i] = this.outerBases[i].getChild("tip");
        }
    }

    public void animate(float timeTicks) {
        // Roots phase: ONE cohesive, tight Cryo crystal bud with subtle living pulse (no detached spinning shards)
        float rootPulse = 1.0F + 0.045F * Mth.sin(timeTicks * 0.16F);
        float sway = Mth.sin(timeTicks * 0.055F) * 0.04F;
        this.coreHeart.yRot = sway;
        this.coreHeart.xRot = Mth.cos(timeTicks * 0.05F) * 0.03F;
        this.coreHeart.xScale = rootPulse;
        this.coreHeart.yScale = rootPulse;
        this.coreHeart.zScale = rootPulse;

        this.ringInner.yRot = sway * 0.85F;
        this.ringInner.xRot = 0.0F;
        this.ringInner.zRot = 0.0F;
        this.ringInner.xScale = rootPulse;
        this.ringInner.yScale = rootPulse;
        this.ringInner.zScale = rootPulse;

        this.ringOuter.yRot = sway * 0.65F;
        this.ringOuter.xRot = 0.0F;
        this.ringOuter.zRot = 0.0F;
        this.ringOuter.xScale = 1.0F + 0.025F * Mth.sin(timeTicks * 0.16F - 0.5F);
        this.ringOuter.yScale = this.ringOuter.xScale;
        this.ringOuter.zScale = this.ringOuter.xScale;

        // Corolla phase organic lotus breathing & shimmering
        this.corollaBlossom.zRot = Mth.sin(timeTicks * 0.035F) * 0.06F;
        this.blossomHeart.zRot = timeTicks * 0.03F;
        float heartPulse = 1.0F + 0.06F * Mth.sin(timeTicks * 0.14F);
        this.blossomHeart.xScale = heartPulse;
        this.blossomHeart.yScale = heartPulse;
        this.blossomHeart.zScale = heartPulse;

        for (int i = 0; i < PETAL_COUNT; i++) {
            float breathIn = Mth.sin(timeTicks * 0.09F + i * 0.5F) * 0.06F;
            this.innerBases[i].xRot = INNER_BASE_PITCH + breathIn;
            this.innerTips[i].xRot = -0.46F - breathIn * 0.5F;

            float breathOut = Mth.sin(timeTicks * 0.08F + i * 0.5F + 0.65F) * 0.06F;
            this.outerBases[i].xRot = OUTER_BASE_PITCH + breathOut;
            this.outerTips[i].xRot = -0.32F - breathOut * 0.4F;
        }
    }

    public void setCorollaForm(boolean corolla) {
        this.coreHeart.visible = !corolla;
        this.ringInner.visible = !corolla;
        this.ringOuter.visible = !corolla;
        this.corollaBlossom.visible = corolla;
    }

    public void copyPoseFrom(CryoWeakpointCoreModel<?> other) {
        this.root.copyFrom(other.root);
        this.coreHeart.copyFrom(other.coreHeart);
        this.coreHeart.visible = other.coreHeart.visible;
        this.ringInner.copyFrom(other.ringInner);
        this.ringInner.visible = other.ringInner.visible;
        this.ringOuter.copyFrom(other.ringOuter);
        this.ringOuter.visible = other.ringOuter.visible;
        this.coreHeart.xScale = other.coreHeart.xScale; this.coreHeart.yScale = other.coreHeart.yScale; this.coreHeart.zScale = other.coreHeart.zScale;
        this.ringInner.xScale = other.ringInner.xScale; this.ringInner.yScale = other.ringInner.yScale; this.ringInner.zScale = other.ringInner.zScale;
        this.ringOuter.xScale = other.ringOuter.xScale; this.ringOuter.yScale = other.ringOuter.yScale; this.ringOuter.zScale = other.ringOuter.zScale;

        this.corollaBlossom.copyFrom(other.corollaBlossom);
        this.corollaBlossom.visible = other.corollaBlossom.visible;
        this.blossomHeart.copyFrom(other.blossomHeart);
        this.blossomHeart.xScale = other.blossomHeart.xScale;
        this.blossomHeart.yScale = other.blossomHeart.yScale;
        this.blossomHeart.zScale = other.blossomHeart.zScale;
        for (int i = 0; i < PETAL_COUNT; i++) {
            this.innerPetals[i].copyFrom(other.innerPetals[i]);
            this.innerBases[i].copyFrom(other.innerBases[i]);
            this.innerTips[i].copyFrom(other.innerTips[i]);
            this.outerPetals[i].copyFrom(other.outerPetals[i]);
            this.outerBases[i].copyFrom(other.outerBases[i]);
            this.outerTips[i].copyFrom(other.outerTips[i]);
        }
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
        build_corolla_blossom(b_root, inflate);
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static PartDefinition build_root(PartDefinition parent, float inflate) {
        return parent.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
    }

    private static PartDefinition build_core_heart(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("core_heart", CubeListBuilder.create(), PartPose.ZERO);
        // Cohesive Genshin-style faceted Cryo crystal cluster (strict integer Box-UV dims, zero UV overlap)
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -3.0F, -2.5F, 5.0F, 6.0F, 5.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        part.addOrReplaceChild("c_belt", CubeListBuilder.create().texOffs(44, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(24, 0).addBox(-2.0F, -1.5F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(24, 0).addBox(-2.0F, -1.5F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 3.1416F, 0.7854F, 0.0F));
        return part;
    }

    private static PartDefinition build_ring_inner(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("ring_inner", CubeListBuilder.create(), PartPose.ZERO);
        // 4 interlocking crystal facets fused tightly onto the core equator (strict integer 2x5x2 Box-UV)
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, -0.3F, 2.25F, -0.42F, 0.0F, 0.0F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(2.25F, -0.3F, 0.0F, -0.42F, 1.5708F, 0.0F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, -0.3F, -2.25F, -0.42F, 3.1416F, 0.0F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-2.25F, -0.3F, 0.0F, -0.42F, 4.7124F, 0.0F));
        return part;
    }

    private static PartDefinition build_ring_outer(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("ring_outer", CubeListBuilder.create(), PartPose.ZERO);
        // 4 compact lower frost-crystal prongs cradling the cluster base (strict integer 2x4x2 Box-UV)
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(12, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(1.75F, 1.15F, 1.75F, -0.68F, 0.7854F, 0.0F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(12, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(1.75F, 1.15F, -1.75F, -0.68F, 2.3562F, 0.0F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(12, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-1.75F, 1.15F, -1.75F, -0.68F, 3.9270F, 0.0F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(12, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-1.75F, 1.15F, 1.75F, -0.68F, 5.4978F, 0.0F));
        return part;
    }

    private static PartDefinition build_corolla_blossom(PartDefinition parent, float inflate) {
        PartDefinition blossom = parent.addOrReplaceChild("corolla_blossom", CubeListBuilder.create(), PartPose.ZERO);

        // Central luminous pistil heart + front bud gem + 6 delicate glowing stamen filaments
        PartDefinition heart = blossom.addOrReplaceChild("blossom_heart", CubeListBuilder.create(), PartPose.ZERO);
        heart.addOrReplaceChild("pistil", CubeListBuilder.create()
                        .texOffs(0, 36).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -0.4F, 0.0F, 0.0F, 0.7854F));
        heart.addOrReplaceChild("bud_gem", CubeListBuilder.create()
                        .texOffs(20, 36).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -2.3F, 0.0F, 0.0F, 0.7854F));
        for (int i = 0; i < PETAL_COUNT; i++) {
            float roll = i * (Mth.TWO_PI / PETAL_COUNT) + 0.5236F;
            PartDefinition st = heart.addOrReplaceChild("stamen_" + i, CubeListBuilder.create(),
                    PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, roll));
            st.addOrReplaceChild("fil", CubeListBuilder.create()
                            .texOffs(54, 50).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(inflate)),
                    PartPose.offsetAndRotation(0.0F, -1.4F, -0.3F, 0.56F, 0.0F, 0.0F));
        }

        // Inner lotus cup: 6 curved frosted petals spaced every 60° cupping forward along -Z
        for (int i = 0; i < PETAL_COUNT; i++) {
            float roll = i * (Mth.TWO_PI / PETAL_COUNT);
            PartDefinition holder = blossom.addOrReplaceChild("in_petal_" + i, CubeListBuilder.create(),
                    PartPose.offsetAndRotation(0.0F, 0.0F, 0.2F, 0.0F, 0.0F, roll));
            PartDefinition base = holder.addOrReplaceChild("base", CubeListBuilder.create()
                            .texOffs(0, 50).addBox(-2.0F, -6.0F, -0.5F, 4.0F, 6.0F, 1.0F, new CubeDeformation(inflate)),
                    PartPose.offsetAndRotation(0.0F, -1.8F, -0.2F, INNER_BASE_PITCH, 0.0F, 0.0F));
            base.addOrReplaceChild("tip", CubeListBuilder.create()
                            .texOffs(14, 50).addBox(-1.5F, -5.0F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(inflate)),
                    PartPose.offsetAndRotation(0.0F, -5.6F, 0.0F, -0.46F, 0.0F, 0.0F));
        }

        // Outer sepal whorl: 6 wider glacier-blue petals offset by 30° cupping open behind the inner cup
        for (int i = 0; i < PETAL_COUNT; i++) {
            float roll = i * (Mth.TWO_PI / PETAL_COUNT) + 0.5236F;
            PartDefinition holder = blossom.addOrReplaceChild("out_petal_" + i, CubeListBuilder.create(),
                    PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, roll));
            PartDefinition base = holder.addOrReplaceChild("base", CubeListBuilder.create()
                            .texOffs(26, 50).addBox(-2.5F, -7.0F, -0.5F, 5.0F, 7.0F, 1.0F, new CubeDeformation(inflate)),
                    PartPose.offsetAndRotation(0.0F, -2.0F, 0.1F, OUTER_BASE_PITCH, 0.0F, 0.0F));
            base.addOrReplaceChild("tip", CubeListBuilder.create()
                            .texOffs(42, 50).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(inflate)),
                    PartPose.offsetAndRotation(0.0F, -6.5F, 0.0F, -0.32F, 0.0F, 0.0F));
        }

        return blossom;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
