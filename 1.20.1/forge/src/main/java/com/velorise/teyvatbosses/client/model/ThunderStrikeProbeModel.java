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

/** Sleek tall Genshin-authentic Electro Strike Probe crystal spire + 4 indigo base fins + 3 orbiting shards. */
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

        // Tall razor-tapered glowing Electro crystal needle (rotated 45 deg diamond profile)
        root.addOrReplaceChild("core_spire", CubeListBuilder.create()
                .texOffs(2, 16).addBox(-1.4F, -8.0F, -1.4F, 2.8F, 7.0F, 2.8F, new CubeDeformation(inflate))
                .texOffs(2, 8).addBox(-1.0F, -18.0F, -1.0F, 2.0F, 10.5F, 2.0F, new CubeDeformation(inflate))
                .texOffs(2, 2).addBox(-0.6F, -26.0F, -0.6F, 1.2F, 8.5F, 1.2F, new CubeDeformation(inflate))
                .texOffs(2, 0).addBox(-0.3F, -30.5F, -0.3F, 0.6F, 4.8F, 0.6F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4.0D), 0.0F));

        // 4 slender royal-indigo armor fins flanking the lower spire
        for (int i = 0; i < 4; i++) {
            float ang = (float) (i * Math.PI * 0.5D + Math.PI * 0.25D);
            float fx = (float) Math.cos(ang) * 2.0F;
            float fz = (float) Math.sin(ang) * 2.0F;
            root.addOrReplaceChild("fin_" + i, CubeListBuilder.create()
                    .texOffs(34, 6).addBox(-0.5F, -11.5F, -1.3F, 1.0F, 10.0F, 2.6F, new CubeDeformation(inflate)),
                    PartPose.offsetAndRotation(fx, -1.0F, fz, 0.14F, -ang, 0.0F));
        }

        // 3 floating glowing amethyst shards orbiting the spire
        for (int i = 0; i < 3; i++) {
            float ang = (float) (i * Math.PI * 2.0D / 3.0D);
            float sx = (float) Math.cos(ang) * 5.2F;
            float sz = (float) Math.sin(ang) * 5.2F;
            float sy = -7.0F - i * 3.0F;
            root.addOrReplaceChild("shard_" + i, CubeListBuilder.create()
                    .texOffs(4, 10).addBox(-0.6F, -2.2F, -0.6F, 1.2F, 4.4F, 1.2F, new CubeDeformation(inflate)),
                    PartPose.offsetAndRotation(sx, sy, sz, 0.25F, ang, 0.18F));
        }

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
