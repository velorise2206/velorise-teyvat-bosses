package com.velorise.teyvatbosses.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.velorise.teyvatbosses.TeyvatBossesConstants;
import com.velorise.teyvatbosses.entity.JadeplumeSporeProjectileEntity;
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

/**
 * Dual-form 3D voxel model for {@link JadeplumeSporeProjectileEntity}:
 * <ul>
 *   <li><b>Dendro Spore Orb</b>: honey-gold crystal core inside a hollow emerald cage,
 *       4 angled leaf fins, and 4 orbiting spore specks.</li>
 *   <li><b>Scorched Spore Pod</b>: mushroom-shaped charred fiery pod with molten gill ring,
 *       cracked glowing orange cap crown, stubby stem, and spiraling ember cubes.</li>
 * </ul>
 */
public class JadeplumeSporeModel extends EntityModel<JadeplumeSporeProjectileEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("jadeplume_spore"), "main");

    private final ModelPart root;
    private final ModelPart orbRoot;
    private final ModelPart orbShell;
    private final ModelPart orbFins;
    private final ModelPart orbSpecks;
    private final ModelPart podRoot;
    private final ModelPart podEmbers;

    public JadeplumeSporeModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        this.orbRoot = this.root.getChild("orb_root");
        this.orbShell = this.orbRoot.getChild("orb_shell");
        this.orbFins = this.orbRoot.getChild("orb_fins");
        this.orbSpecks = this.orbRoot.getChild("orb_specks");
        this.podRoot = this.root.getChild("pod_root");
        this.podEmbers = this.podRoot.getChild("pod_embers");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition main = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);

        // === Branch 1: Dendro Spore Orb ===
        PartDefinition orb = main.addOrReplaceChild("orb_root", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        orb.addOrReplaceChild("orb_shell", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.15F)),
                PartPose.ZERO);

        PartDefinition fins = orb.addOrReplaceChild("orb_fins", CubeListBuilder.create(), PartPose.ZERO);
        fins.addOrReplaceChild("fin_ne", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-2.0F, -6.5F, -0.5F, 4.0F, 6.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(2.5F, -2.5F, 0.0F, 0.0F, 0.0F, 0.7854F));
        fins.addOrReplaceChild("fin_nw", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-2.0F, -6.5F, -0.5F, 4.0F, 6.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-2.5F, -2.5F, 0.0F, 0.0F, 0.0F, -0.7854F));
        fins.addOrReplaceChild("fin_se", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-2.0F, 0.5F, -0.5F, 4.0F, 6.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(2.5F, 2.5F, 0.0F, 0.0F, 0.0F, -0.7854F));
        fins.addOrReplaceChild("fin_sw", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-2.0F, 0.5F, -0.5F, 4.0F, 6.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-2.5F, 2.5F, 0.0F, 0.0F, 0.0F, 0.7854F));

        orb.addOrReplaceChild("orb_specks", CubeListBuilder.create()
                .texOffs(44, 0).addBox(6.2F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(44, 0).addBox(-8.2F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(44, 0).addBox(-1.0F, -7.2F, 4.8F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(44, 0).addBox(-1.0F, 5.2F, -6.8F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        // === Branch 2: Scorched Spore Pod (Fiery Mushroom) ===
        PartDefinition pod = main.addOrReplaceChild("pod_root", CubeListBuilder.create()
                // Stubby charred stem
                .texOffs(0, 30).addBox(-2.0F, 1.0F, -2.0F, 4.0F, 5.0F, 4.0F, CubeDeformation.NONE)
                // Glowing molten underside gills
                .texOffs(18, 30).addBox(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F, CubeDeformation.NONE)
                // Wide domed charred cap with molten cracks
                .texOffs(0, 42).addBox(-5.0F, -4.5F, -5.0F, 10.0F, 4.0F, 10.0F, CubeDeformation.NONE)
                // Fiery molten upper cap crown
                .texOffs(36, 46).addBox(-3.0F, -6.5F, -3.0F, 6.0F, 2.0F, 6.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        pod.addOrReplaceChild("pod_embers", CubeListBuilder.create()
                .texOffs(52, 30).addBox(6.5F, -4.0F, -1.0F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(52, 30).addBox(-8.5F, -2.0F, 1.5F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(52, 30).addBox(-1.0F, -8.5F, 4.5F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(52, 30).addBox(2.0F, 1.5F, -6.5F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    public void configurePose(boolean scorched, float ageTicks) {
        this.orbRoot.visible = !scorched;
        this.podRoot.visible = scorched;

        if (!scorched) {
            this.orbShell.yRot = ageTicks * 0.18F;
            this.orbShell.xRot = ageTicks * 0.11F;
            this.orbFins.zRot = ageTicks * 0.24F;
            this.orbSpecks.yRot = -ageTicks * 0.28F;
            this.orbSpecks.zRot = Mth.sin(ageTicks * 0.16F) * 0.35F;
        } else {
            this.podRoot.yRot = ageTicks * 0.22F;
            this.podRoot.xRot = Mth.sin(ageTicks * 0.25F) * 0.18F;
            this.podEmbers.yRot = -ageTicks * 0.32F;
            this.podEmbers.y = Mth.sin(ageTicks * 0.35F) * 1.1F;
        }
    }

    @Override
    public void setupAnim(JadeplumeSporeProjectileEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        configurePose(entity.isScorched(), ageInTicks);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
