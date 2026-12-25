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

/**
 * Tall, straight, razor-sharp vertical Electro lightning-rod needle spire
 * with overlapping 0/45-degree diamond crystal facets, vertical energy flame fins,
 * and subtle orbiting slivers.
 */
public class ThunderStrikeProbeModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("thunder_strike_probe"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE =
            new ModelLayerLocation(TeyvatBossesConstants.id("thunder_strike_probe"), "emissive");

    private final ModelPart root;
    private final ModelPart energyFins;
    private final ModelPart motes;

    public ThunderStrikeProbeModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        this.energyFins = this.root.getChild("energy_fins");
        this.motes = this.root.getChild("motes");
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.04F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition root = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        // Base crystal collar (planted flush on the floor)
        root.addOrReplaceChild("base_a", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(inflate)),
                PartPose.ZERO);
        root.addOrReplaceChild("base_b", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(inflate)),
                PartPose.rotation(0.0F, 0.7854F, 0.0F));

        // Lower diamond crystal shaft
        root.addOrReplaceChild("shaft_lo_a", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-2.0F, -12.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(inflate)),
                PartPose.ZERO);
        root.addOrReplaceChild("shaft_lo_b", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-2.0F, -12.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(inflate)),
                PartPose.rotation(0.0F, 0.7854F, 0.0F));

        // Mid tapered crystal shaft
        root.addOrReplaceChild("shaft_mid_a", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-1.5F, -23.0F, -1.5F, 3.0F, 12.0F, 3.0F, new CubeDeformation(inflate)),
                PartPose.ZERO);
        root.addOrReplaceChild("shaft_mid_b", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-1.5F, -23.0F, -1.5F, 3.0F, 12.0F, 3.0F, new CubeDeformation(inflate)),
                PartPose.rotation(0.0F, 0.7854F, 0.0F));

        // Upper needle + razor apex
        root.addOrReplaceChild("shaft_hi", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1.0F, -34.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(inflate)),
                PartPose.rotation(0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("needle_tip", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-0.5F, -40.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(inflate)),
                PartPose.ZERO);

        // 4 thin crossed vertical Electro plasma flare fins hugging lower needle
        PartDefinition fins = root.addOrReplaceChild("energy_fins", CubeListBuilder.create(), PartPose.ZERO);
        fins.addOrReplaceChild("fin_0", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-3.0F, -16.0F, 0.0F, 6.0F, 16.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -1.0F, 0.0F));
        fins.addOrReplaceChild("fin_45", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-3.0F, -16.0F, 0.0F, 6.0F, 16.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        fins.addOrReplaceChild("fin_90", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-3.0F, -16.0F, 0.0F, 6.0F, 16.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
        fins.addOrReplaceChild("fin_135", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-3.0F, -16.0F, 0.0F, 6.0F, 16.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 2.3562F, 0.0F));

        // 2 delicate floating slivers tightly orbiting upper needle
        PartDefinition motesDef = root.addOrReplaceChild("motes", CubeListBuilder.create(), PartPose.ZERO);
        motesDef.addOrReplaceChild("mote_a", CubeListBuilder.create()
                .texOffs(20, 20).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(3.0F, -19.5F, 0.8F, 0.08F, 0.35F, 0.12F));
        motesDef.addOrReplaceChild("mote_b", CubeListBuilder.create()
                .texOffs(20, 20).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(-2.8F, -24.5F, -0.9F, -0.08F, -0.45F, -0.10F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    public void animateProbe(float ageTicks) {
        this.energyFins.yRot = ageTicks * 0.12F;
        float pulse = 0.92F + 0.14F * Mth.sin(ageTicks * 0.45F);
        this.energyFins.xScale = pulse;
        this.energyFins.zScale = pulse;
        this.motes.yRot = -ageTicks * 0.18F;
        this.motes.y = Mth.sin(ageTicks * 0.25F) * 1.1F;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        animateProbe(ageInTicks);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, consumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
