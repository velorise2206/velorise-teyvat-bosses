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
 * Tri-form 3D model for {@link JadeplumeSporeProjectileEntity} (2x texel detail on a 128x128 atlas):
 * <ul>
 *   <li><b>Dendro Spore Orb</b>: compact multifaceted glowing core cradled by 4 curved alpha-cutout
 *       leaf petals and 4 tiny orbiting pollen motes.</li>
 *   <li><b>Dendro Leaf Dart</b>: sleek cross-feathered leaf-petal dart with luminous core spine
 *       for Barrage volleys.</li>
 *   <li><b>Scorched Spore Pod</b>: compact dark charred mushroom pod with glowing molten gills
 *       and cracked fiery crown.</li>
 * </ul>
 */
public class JadeplumeSporeModel extends EntityModel<JadeplumeSporeProjectileEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("jadeplume_spore"), "main");

    private final ModelPart root;
    private final ModelPart orbRoot;
    private final ModelPart orbCore;
    private final ModelPart orbPetals;
    private final ModelPart orbPollen;
    private final ModelPart dartRoot;
    private final ModelPart podRoot;

    public JadeplumeSporeModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        this.orbRoot = this.root.getChild("orb_root");
        this.orbCore = this.orbRoot.getChild("orb_core");
        this.orbPetals = this.orbRoot.getChild("orb_petals");
        this.orbPollen = this.orbRoot.getChild("orb_pollen");
        this.dartRoot = this.root.getChild("dart_root");
        this.podRoot = this.root.getChild("pod_root");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition main = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);

        // === Branch 1: Dendro Spore Orb (faceted glowing gem + curved leaf petals + pollen motes) ===
        PartDefinition orb = main.addOrReplaceChild("orb_root", CubeListBuilder.create(), PartPose.ZERO);

        PartDefinition core = orb.addOrReplaceChild("orb_core", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        core.addOrReplaceChild("core_diag_a", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(-0.12F)),
                PartPose.rotation(0.7854F, 0.0F, 0.7854F));
        core.addOrReplaceChild("core_diag_b", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(-0.18F)),
                PartPose.rotation(0.7854F, 0.7854F, 0.0F));

        PartDefinition petals = orb.addOrReplaceChild("orb_petals", CubeListBuilder.create(), PartPose.ZERO);
        float petalDist = 5.2F;
        float petalTilt = 0.46F;
        petals.addOrReplaceChild("petal_n", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-5.0F, -7.0F, 0.0F, 10.0F, 14.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, -petalDist, petalTilt, 0.0F, 0.25F));
        petals.addOrReplaceChild("petal_s", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-5.0F, -7.0F, 0.0F, 10.0F, 14.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, petalDist, -petalTilt, (float) Math.PI, 0.25F));
        petals.addOrReplaceChild("petal_e", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-5.0F, -7.0F, 0.0F, 10.0F, 14.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(petalDist, 0.0F, 0.0F, petalTilt, (float) (Math.PI * 0.5), 0.25F));
        petals.addOrReplaceChild("petal_w", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-5.0F, -7.0F, 0.0F, 10.0F, 14.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-petalDist, 0.0F, 0.0F, petalTilt, (float) (-Math.PI * 0.5), 0.25F));

        PartDefinition pollen = orb.addOrReplaceChild("orb_pollen", CubeListBuilder.create(), PartPose.ZERO);
        float pollenDist = 8.4F;
        pollen.addOrReplaceChild("pollen_a", CubeListBuilder.create()
                .texOffs(24, 14).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offset(pollenDist, -1.6F, 0.0F));
        pollen.addOrReplaceChild("pollen_b", CubeListBuilder.create()
                .texOffs(24, 14).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offset(-pollenDist, 1.6F, 0.0F));
        pollen.addOrReplaceChild("pollen_c", CubeListBuilder.create()
                .texOffs(24, 14).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 2.4F, pollenDist, 0.0F, (float) (Math.PI * 0.5), 0.0F));
        pollen.addOrReplaceChild("pollen_d", CubeListBuilder.create()
                .texOffs(24, 14).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -2.4F, -pollenDist, 0.0F, (float) (Math.PI * 0.5), 0.0F));

        // === Branch 2: Dendro Leaf-Feather Dart (crossed dz=0 planes sharing UV block 48,0) ===
        PartDefinition dart = main.addOrReplaceChild("dart_root", CubeListBuilder.create()
                .texOffs(48, 30).addBox(-2.0F, -2.0F, -8.0F, 4.0F, 4.0F, 16.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        // Tip is at -Y in UV; rotating +PI/2 around X puts -Y along -Z... wait:
        // R_x(+90): (x, y, z) -> (x, -z, y). So -Y -> -Z. R_x(-90): (x, y, z) -> (x, z, -y), so -Y -> +Z (velocity forward!).
        dart.addOrReplaceChild("dart_blade_h", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-8.0F, -14.0F, 0.0F, 16.0F, 28.0F, 0.0F, CubeDeformation.NONE),
                PartPose.rotation((float) (-Math.PI * 0.5), 0.0F, 0.0F));
        dart.addOrReplaceChild("dart_blade_v", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-8.0F, -14.0F, 0.0F, 16.0F, 28.0F, 0.0F, CubeDeformation.NONE),
                PartPose.rotation((float) (-Math.PI * 0.5), 0.0F, (float) (Math.PI * 0.5)));

        // === Branch 3: Compact Rounded Scorched Spore Pod ===
        main.addOrReplaceChild("pod_root", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 6.0F, 4.0F, CubeDeformation.NONE)
                .texOffs(0, 44).addBox(-4.0F, -2.5F, -4.0F, 8.0F, 6.0F, 8.0F, CubeDeformation.NONE)
                .texOffs(0, 60).addBox(-6.0F, -6.5F, -6.0F, 12.0F, 4.0F, 12.0F, CubeDeformation.NONE)
                .texOffs(0, 78).addBox(-4.0F, -9.8F, -4.0F, 8.0F, 4.0F, 8.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 128);
    }

    public void configurePose(boolean scorched, float ageTicks) {
        configurePose(scorched, false, ageTicks);
    }

    public void configurePose(boolean scorched, boolean leafDart, float ageTicks) {
        boolean showOrb = !scorched && !leafDart;
        boolean showDart = !scorched && leafDart;
        this.orbRoot.visible = showOrb;
        this.dartRoot.visible = showDart;
        this.podRoot.visible = scorched;

        if (showOrb) {
            this.orbCore.yRot = ageTicks * 0.14F;
            this.orbCore.xRot = ageTicks * 0.09F;
            this.orbPetals.yRot = -ageTicks * 0.22F;
            this.orbPetals.zRot = Mth.sin(ageTicks * 0.16F) * 0.22F;
            this.orbPollen.yRot = ageTicks * 0.30F;
            this.orbPollen.xRot = Mth.cos(ageTicks * 0.18F) * 0.35F;
        } else if (showDart) {
            this.dartRoot.zRot = ageTicks * 0.22F;
        } else {
            this.podRoot.yRot = ageTicks * 0.20F;
            this.podRoot.xRot = Mth.sin(ageTicks * 0.24F) * 0.16F;
        }
    }

    @Override
    public void setupAnim(JadeplumeSporeProjectileEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        configurePose(entity.isScorched(), entity.isLeafDart(), ageInTicks);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
