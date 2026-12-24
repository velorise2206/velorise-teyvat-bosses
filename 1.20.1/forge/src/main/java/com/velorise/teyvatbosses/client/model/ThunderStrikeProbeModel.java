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

        // Grounded dark-obsidian stepped pedestal
        root.addOrReplaceChild("probe_base", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(inflate))
                .texOffs(0, 9).addBox(-2.0F, -4.5F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

        // Tall tapered obsidian-and-amethyst Electro conduit needle
        root.addOrReplaceChild("core_spire", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-1.5F, -12.5F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(inflate))
                .texOffs(40, 0).addBox(-1.0F, -22.0F, -1.0F, 2.0F, 10.0F, 2.0F, new CubeDeformation(inflate))
                .texOffs(50, 0).addBox(-0.5F, -28.5F, -0.5F, 1.0F, 7.0F, 1.0F, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

        // 4 royal-indigo armor fins flanking the lower spire
        root.addOrReplaceChild("fin_0", CubeListBuilder.create().texOffs(18, 14).addBox(-0.5F, -11.0F, -1.5F, 1.0F, 10.0F, 3.0F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(1.697F, -1.2F, 1.697F, 0.0F, -0.7854F, 0.16F));
        root.addOrReplaceChild("fin_1", CubeListBuilder.create().texOffs(18, 14).addBox(-0.5F, -11.0F, -1.5F, 1.0F, 10.0F, 3.0F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-1.697F, -1.2F, 1.697F, 0.0F, -2.3562F, 0.16F));
        root.addOrReplaceChild("fin_2", CubeListBuilder.create().texOffs(18, 14).addBox(-0.5F, -11.0F, -1.5F, 1.0F, 10.0F, 3.0F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-1.697F, -1.2F, -1.697F, 0.0F, -3.9270F, 0.16F));
        root.addOrReplaceChild("fin_3", CubeListBuilder.create().texOffs(18, 14).addBox(-0.5F, -11.0F, -1.5F, 1.0F, 10.0F, 3.0F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(1.697F, -1.2F, -1.697F, 0.0F, -5.4978F, 0.16F));

        // 3 orbiting diamond amethyst shards
        root.addOrReplaceChild("shard_0", CubeListBuilder.create().texOffs(56, 0).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(5.000F, -11.0F, 0.000F, 0.24F, 0.0000F, 0.16F));
        root.addOrReplaceChild("shard_1", CubeListBuilder.create().texOffs(56, 0).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-2.500F, -14.0F, 4.330F, 0.24F, 2.0944F, 0.16F));
        root.addOrReplaceChild("shard_2", CubeListBuilder.create().texOffs(56, 0).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-2.500F, -17.0F, -4.330F, 0.24F, 4.1888F, 0.16F));

        // Crossed 2D alpha-cutout Inazuma Electro sigil & crackle planes
        root.addOrReplaceChild("field_plane_a", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-6.0F, -29.0F, 0.0F, 12.0F, 26.0F, 0.0F, new CubeDeformation(inflate, inflate, inflate + 0.025F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
        root.addOrReplaceChild("field_plane_b", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-6.0F, -29.0F, 0.0F, 12.0F, 26.0F, 0.0F, new CubeDeformation(inflate, inflate, inflate + 0.025F)),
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
