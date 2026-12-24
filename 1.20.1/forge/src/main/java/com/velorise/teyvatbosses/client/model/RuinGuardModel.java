// Ruin Guard v15 — Masterwork Genshin-faithful anatomy (4x HD 2048x2048 Box-UV, 28 registered bones)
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
import java.util.HashMap;
import java.util.Map;

public class RuinGuardModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(TeyvatBossesConstants.id("ruin_guard"), "main");
    public final ModelPart root;
    private final Map<String, ModelPart> bones = new HashMap<>();
    private final Map<String, PartPose> initialPoses = new HashMap<>();

    public RuinGuardModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        registerBone("root", rootPart.getChild("root"));
        registerBone("pelvis", rootPart.getChild("root").getChild("pelvis"));
        registerBone("waist", rootPart.getChild("root").getChild("pelvis").getChild("waist"));
        registerBone("torso", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso"));
        registerBone("eye_assembly", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("eye_assembly"));
        registerBone("eye_core", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("eye_assembly").getChild("eye_core"));
        registerBone("back_reactor", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("back_reactor"));
        registerBone("missile_pod_r", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("missile_pod_r"));
        registerBone("missile_tip_0", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("missile_pod_r").getChild("missile_tip_0"));
        registerBone("missile_tip_2", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("missile_pod_r").getChild("missile_tip_2"));
        registerBone("missile_tip_4", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("missile_pod_r").getChild("missile_tip_4"));
        registerBone("missile_pod_l", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("missile_pod_l"));
        registerBone("missile_tip_1", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("missile_pod_l").getChild("missile_tip_1"));
        registerBone("missile_tip_3", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("missile_pod_l").getChild("missile_tip_3"));
        registerBone("missile_tip_5", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("missile_pod_l").getChild("missile_tip_5"));
        registerBone("shoulder_r", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_r"));
        registerBone("upper_arm_r", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_r").getChild("upper_arm_r"));
        registerBone("upper_arm_r_mid", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_r").getChild("upper_arm_r").getChild("upper_arm_r_mid"));
        registerBone("upper_arm_r_low", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_r").getChild("upper_arm_r").getChild("upper_arm_r_mid").getChild("upper_arm_r_low"));
        registerBone("forearm_r", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_r").getChild("upper_arm_r").getChild("upper_arm_r_mid").getChild("upper_arm_r_low").getChild("forearm_r"));
        registerBone("forearm_r_mid", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_r").getChild("upper_arm_r").getChild("upper_arm_r_mid").getChild("upper_arm_r_low").getChild("forearm_r").getChild("forearm_r_mid"));
        registerBone("forearm_r_low", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_r").getChild("upper_arm_r").getChild("upper_arm_r_mid").getChild("upper_arm_r_low").getChild("forearm_r").getChild("forearm_r_mid").getChild("forearm_r_low"));
        registerBone("hand_r", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_r").getChild("upper_arm_r").getChild("upper_arm_r_mid").getChild("upper_arm_r_low").getChild("forearm_r").getChild("forearm_r_mid").getChild("forearm_r_low").getChild("hand_r"));
        registerBone("vfx_fist_r", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_r").getChild("upper_arm_r").getChild("upper_arm_r_mid").getChild("upper_arm_r_low").getChild("forearm_r").getChild("forearm_r_mid").getChild("forearm_r_low").getChild("hand_r").getChild("vfx_fist_r"));
        registerBone("shoulder_l", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_l"));
        registerBone("upper_arm_l", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_l").getChild("upper_arm_l"));
        registerBone("upper_arm_l_mid", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_l").getChild("upper_arm_l").getChild("upper_arm_l_mid"));
        registerBone("upper_arm_l_low", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_l").getChild("upper_arm_l").getChild("upper_arm_l_mid").getChild("upper_arm_l_low"));
        registerBone("forearm_l", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_l").getChild("upper_arm_l").getChild("upper_arm_l_mid").getChild("upper_arm_l_low").getChild("forearm_l"));
        registerBone("forearm_l_mid", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_l").getChild("upper_arm_l").getChild("upper_arm_l_mid").getChild("upper_arm_l_low").getChild("forearm_l").getChild("forearm_l_mid"));
        registerBone("forearm_l_low", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_l").getChild("upper_arm_l").getChild("upper_arm_l_mid").getChild("upper_arm_l_low").getChild("forearm_l").getChild("forearm_l_mid").getChild("forearm_l_low"));
        registerBone("hand_l", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_l").getChild("upper_arm_l").getChild("upper_arm_l_mid").getChild("upper_arm_l_low").getChild("forearm_l").getChild("forearm_l_mid").getChild("forearm_l_low").getChild("hand_l"));
        registerBone("vfx_fist_l", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("shoulder_l").getChild("upper_arm_l").getChild("upper_arm_l_mid").getChild("upper_arm_l_low").getChild("forearm_l").getChild("forearm_l_mid").getChild("forearm_l_low").getChild("hand_l").getChild("vfx_fist_l"));
        registerBone("vfx_eye_anchor", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("vfx_eye_anchor"));
        registerBone("vfx_chest_anchor", rootPart.getChild("root").getChild("pelvis").getChild("waist").getChild("torso").getChild("vfx_chest_anchor"));
        registerBone("hip_r", rootPart.getChild("root").getChild("pelvis").getChild("hip_r"));
        registerBone("knee_r", rootPart.getChild("root").getChild("pelvis").getChild("hip_r").getChild("knee_r"));
        registerBone("foot_r", rootPart.getChild("root").getChild("pelvis").getChild("hip_r").getChild("knee_r").getChild("foot_r"));
        registerBone("hip_l", rootPart.getChild("root").getChild("pelvis").getChild("hip_l"));
        registerBone("knee_l", rootPart.getChild("root").getChild("pelvis").getChild("hip_l").getChild("knee_l"));
        registerBone("foot_l", rootPart.getChild("root").getChild("pelvis").getChild("hip_l").getChild("knee_l").getChild("foot_l"));
        registerBone("vfx_ground_ring", rootPart.getChild("root").getChild("vfx_ground_ring"));
    }

    private void registerBone(String name, ModelPart part) {
        bones.put(name, part);
        initialPoses.put(name, part.storePose());
    }

    public ModelPart getBone(String name) { return bones.get(name); }

    public java.util.Set<String> getBoneNames() { return bones.keySet(); }

    public void resetPose() {
        for (Map.Entry<String, PartPose> e : initialPoses.entrySet()) {
            ModelPart p = bones.get(e.getKey());
            if (p != null) {
                p.loadPose(e.getValue());
                p.xScale = 1.0F;
                p.yScale = 1.0F;
                p.zScale = 1.0F;
            }
        }
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // Driven by RuinGuardAnimations.apply / applyBlended in Renderer
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition p_root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create()
            , PartPose.offset(0.00F, 24.00F, 0.00F));
        PartDefinition p_pelvis = p_root.addOrReplaceChild("pelvis", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-4.00F, -2.80F, -3.60F, 8.00F, 4.80F, 7.20F)
            .texOffs(33, 1).addBox(4.40F, -3.80F, -4.40F, 3.00F, 5.40F, 8.80F)
            .texOffs(58, 1).addBox(-7.40F, -3.80F, -4.40F, 3.00F, 5.40F, 8.80F)
            .texOffs(83, 1).addBox(-6.20F, 1.20F, -4.60F, 12.40F, 2.00F, 3.20F, new CubeDeformation(-0.020F))
            .texOffs(116, 1).addBox(-5.80F, 1.20F, 1.40F, 11.60F, 2.00F, 3.20F, new CubeDeformation(-0.020F))
            .texOffs(147, 1).addBox(6.80F, -2.00F, -2.20F, 1.80F, 3.60F, 4.40F, new CubeDeformation(-0.025F))
            .texOffs(161, 1).addBox(-8.60F, -2.00F, -2.20F, 1.80F, 3.60F, 4.40F, new CubeDeformation(-0.025F))
            , PartPose.offset(0.00F, -26.00F, 0.00F));
        PartDefinition p_pelvis_codpiece = p_pelvis.addOrReplaceChild("pelvis_codpiece", CubeListBuilder.create()
            // Layer 1: Pale-stone backing shield & upper open-slot arch bracket (row v=306)
            .texOffs(2, 306).addBox(-3.00F, -3.55F, -0.15F, 6.00F, 0.90F, 0.95F)
            .texOffs(20, 306).addBox(-2.80F, -2.75F, -0.15F, 0.95F, 1.85F, 0.95F)
            .texOffs(26, 306).addBox(1.85F, -2.75F, -0.15F, 0.95F, 1.85F, 0.95F)
            .texOffs(32, 306).addBox(-3.60F, -0.95F, -0.20F, 7.20F, 2.55F, 1.00F)
            .texOffs(52, 306).addBox(-2.90F, 1.55F, -0.18F, 5.80F, 1.85F, 0.96F)
            .texOffs(70, 306).addBox(-1.35F, 3.30F, -0.12F, 2.70F, 2.15F, 0.90F)
            .texOffs(100, 306).addBox(-1.55F, 0.25F, -0.35F, 3.10F, 2.85F, 0.22F)
            // Layer 2: Wide burnished amber-gold crossbar (row v=320)
            .texOffs(2, 320).addBox(-4.20F, -1.35F, -1.65F, 8.40F, 1.75F, 1.40F)
            , PartPose.offset(0.00F, -1.00F, -4.70F));
        p_pelvis_codpiece.addOrReplaceChild("back_barb_l", CubeListBuilder.create()
            .texOffs(80, 306).addBox(-1.10F, -0.55F, -0.45F, 2.20F, 1.65F, 0.90F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(-2.25F, 2.95F, 0.28F, 0.0000F, 0.0000F, -0.5800F));
        p_pelvis_codpiece.addOrReplaceChild("back_barb_r", CubeListBuilder.create()
            .texOffs(90, 306).addBox(-1.10F, -0.55F, -0.45F, 2.20F, 1.65F, 0.90F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(2.25F, 2.95F, 0.28F, 0.0000F, 0.0000F, 0.5800F));
        p_pelvis_codpiece.addOrReplaceChild("gold_crown_l", CubeListBuilder.create()
            .texOffs(26, 320).addBox(-1.35F, -0.55F, -0.68F, 2.55F, 1.10F, 1.36F, new CubeDeformation(-0.040F))
            , PartPose.offsetAndRotation(-1.05F, -1.55F, -0.95F, 0.0000F, 0.0000F, -0.2200F));
        p_pelvis_codpiece.addOrReplaceChild("gold_crown_r", CubeListBuilder.create()
            .texOffs(38, 320).addBox(-1.20F, -0.55F, -0.68F, 2.55F, 1.10F, 1.36F, new CubeDeformation(-0.030F))
            , PartPose.offsetAndRotation(1.05F, -1.55F, -0.95F, 0.0000F, 0.0000F, 0.2200F));
        p_pelvis_codpiece.addOrReplaceChild("cod_arm_l", CubeListBuilder.create()
            .texOffs(50, 320).addBox(-0.72F, 0.00F, -0.72F, 1.44F, 2.65F, 1.44F, new CubeDeformation(-0.045F))
            , PartPose.offsetAndRotation(-2.35F, 0.25F, -0.95F, 0.0000F, 0.0000F, -0.3000F));
        p_pelvis_codpiece.addOrReplaceChild("cod_arm_r", CubeListBuilder.create()
            .texOffs(60, 320).addBox(-0.72F, 0.00F, -0.72F, 1.44F, 2.65F, 1.44F, new CubeDeformation(-0.045F))
            , PartPose.offsetAndRotation(2.35F, 0.25F, -0.95F, 0.0000F, 0.0000F, 0.3000F));
        p_pelvis_codpiece.addOrReplaceChild("cod_lower_l", CubeListBuilder.create()
            .texOffs(70, 320).addBox(-0.68F, 0.00F, -0.70F, 1.36F, 2.60F, 1.40F, new CubeDeformation(-0.065F))
            , PartPose.offsetAndRotation(-1.58F, 2.50F, -0.94F, 0.0000F, 0.0000F, -0.6450F));
        p_pelvis_codpiece.addOrReplaceChild("cod_lower_r", CubeListBuilder.create()
            .texOffs(80, 320).addBox(-0.68F, 0.00F, -0.70F, 1.36F, 2.60F, 1.40F, new CubeDeformation(-0.060F))
            , PartPose.offsetAndRotation(1.58F, 2.50F, -0.94F, 0.0000F, 0.0000F, 0.6450F));
        p_pelvis_codpiece.addOrReplaceChild("cod_apex", CubeListBuilder.create()
            .texOffs(90, 320).addBox(-0.72F, -0.72F, -0.68F, 1.44F, 1.44F, 1.36F, new CubeDeformation(-0.025F))
            , PartPose.offsetAndRotation(0.00F, 4.55F, -0.96F, 0.0000F, 0.0000F, 0.7854F));
        p_pelvis.addOrReplaceChild("pelvis_tailbone", CubeListBuilder.create()
            .texOffs(240, 1).addBox(-2.20F, -2.20F, 0.00F, 4.40F, 4.60F, 2.20F)
            .texOffs(255, 1).addBox(-1.50F, 2.20F, 0.20F, 3.00F, 2.80F, 1.60F)
            .texOffs(266, 1).addBox(-1.30F, -3.20F, 0.30F, 2.60F, 1.40F, 1.40F)
            , PartPose.offsetAndRotation(0.00F, 0.20F, 4.40F, 0.1400F, 0.0000F, 0.0000F));
        PartDefinition p_waist = p_pelvis.addOrReplaceChild("waist", CubeListBuilder.create()
            .texOffs(275, 1).addBox(-2.80F, -4.60F, -2.80F, 5.60F, 7.00F, 5.60F)
            .texOffs(299, 1).addBox(-5.80F, -3.60F, -5.20F, 11.60F, 1.30F, 10.40F)
            .texOffs(344, 1).addBox(-4.60F, -1.40F, -4.20F, 9.20F, 1.20F, 8.40F)
            .texOffs(381, 1).addBox(-1.20F, -4.20F, -3.60F, 2.40F, 6.20F, 1.00F)
            .texOffs(389, 1).addBox(-1.20F, -4.20F, 2.60F, 2.40F, 6.20F, 1.00F)
            , PartPose.offset(0.00F, -5.00F, 0.00F));
        PartDefinition p_torso = p_waist.addOrReplaceChild("torso", CubeListBuilder.create()
            .texOffs(397, 1).addBox(-6.60F, -3.20F, -5.60F, 13.20F, 3.40F, 11.20F)
            .texOffs(1, 17).addBox(-9.60F, -7.80F, -8.20F, 19.20F, 5.00F, 16.40F)
            .texOffs(74, 17).addBox(-8.00F, -7.60F, -9.40F, 16.00F, 4.60F, 18.80F, new CubeDeformation(-0.020F))
            .texOffs(145, 17).addBox(-12.00F, -18.20F, -10.20F, 24.00F, 10.80F, 20.40F)
            .texOffs(235, 17).addBox(-9.80F, -17.80F, -11.40F, 19.60F, 10.00F, 22.80F, new CubeDeformation(-0.020F))
            .texOffs(321, 17).addBox(-13.00F, -16.80F, -7.60F, 26.00F, 8.40F, 15.20F, new CubeDeformation(-0.030F))
            .texOffs(405, 17).addBox(-9.80F, -22.40F, -8.40F, 19.60F, 4.60F, 16.80F)
            .texOffs(1, 51).addBox(-7.80F, -22.00F, -9.60F, 15.60F, 4.20F, 19.20F, new CubeDeformation(-0.020F))
            .texOffs(72, 51).addBox(-6.80F, -24.80F, -6.60F, 13.60F, 2.80F, 13.20F)
            .texOffs(127, 51).addBox(-4.60F, -26.20F, -4.60F, 9.20F, 2.00F, 9.20F)
            , PartPose.offset(0.00F, -4.00F, 0.00F));
        p_torso.addOrReplaceChild("head_trench_0", CubeListBuilder.create()
            .texOffs(165, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offset(7.85F, -18.20F, -10.30F));
        p_torso.addOrReplaceChild("head_trench_1", CubeListBuilder.create()
            .texOffs(177, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(7.25F, -15.20F, -10.30F, 0.0000F, 0.0000F, 0.3927F));
        p_torso.addOrReplaceChild("head_trench_2", CubeListBuilder.create()
            .texOffs(189, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(5.55F, -12.65F, -10.30F, 0.0000F, 0.0000F, 0.7854F));
        p_torso.addOrReplaceChild("head_trench_3", CubeListBuilder.create()
            .texOffs(201, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(3.00F, -10.95F, -10.30F, 0.0000F, 0.0000F, 1.1781F));
        p_torso.addOrReplaceChild("head_trench_4", CubeListBuilder.create()
            .texOffs(213, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(0.00F, -10.35F, -10.30F, 0.0000F, 0.0000F, 1.5708F));
        p_torso.addOrReplaceChild("head_trench_5", CubeListBuilder.create()
            .texOffs(225, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(-3.00F, -10.95F, -10.30F, 0.0000F, 0.0000F, 1.9635F));
        p_torso.addOrReplaceChild("head_trench_6", CubeListBuilder.create()
            .texOffs(237, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(-5.55F, -12.65F, -10.30F, 0.0000F, 0.0000F, 2.3562F));
        p_torso.addOrReplaceChild("head_trench_7", CubeListBuilder.create()
            .texOffs(249, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(-7.25F, -15.20F, -10.30F, 0.0000F, 0.0000F, 2.7489F));
        p_torso.addOrReplaceChild("head_trench_8", CubeListBuilder.create()
            .texOffs(261, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(-7.85F, -18.20F, -10.30F, 0.0000F, 0.0000F, 3.1416F));
        p_torso.addOrReplaceChild("head_trench_9", CubeListBuilder.create()
            .texOffs(273, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(-7.25F, -21.20F, -10.30F, 0.0000F, 0.0000F, 3.5343F));
        p_torso.addOrReplaceChild("head_trench_10", CubeListBuilder.create()
            .texOffs(285, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(-5.55F, -23.75F, -10.30F, 0.0000F, 0.0000F, 3.9270F));
        p_torso.addOrReplaceChild("head_trench_11", CubeListBuilder.create()
            .texOffs(297, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(-3.00F, -25.45F, -10.30F, 0.0000F, 0.0000F, 4.3197F));
        p_torso.addOrReplaceChild("head_trench_12", CubeListBuilder.create()
            .texOffs(309, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(-0.00F, -26.05F, -10.30F, 0.0000F, 0.0000F, 4.7124F));
        p_torso.addOrReplaceChild("head_trench_13", CubeListBuilder.create()
            .texOffs(321, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(3.00F, -25.45F, -10.30F, 0.0000F, 0.0000F, 5.1051F));
        p_torso.addOrReplaceChild("head_trench_14", CubeListBuilder.create()
            .texOffs(333, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(5.55F, -23.75F, -10.30F, 0.0000F, 0.0000F, 5.4978F));
        p_torso.addOrReplaceChild("head_trench_15", CubeListBuilder.create()
            .texOffs(345, 51).addBox(-1.25F, -1.85F, -1.35F, 2.50F, 3.70F, 2.70F)
            , PartPose.offsetAndRotation(7.25F, -21.20F, -10.30F, 0.0000F, 0.0000F, 5.8905F));
        p_torso.addOrReplaceChild("collar_crown_c", CubeListBuilder.create()
            .texOffs(357, 51).addBox(-5.30F, -1.00F, -3.80F, 10.60F, 2.00F, 7.60F)
            .texOffs(395, 51).addBox(-5.30F, 0.50F, 2.70F, 10.60F, 1.10F, 1.40F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, -25.40F, -5.20F, -0.2400F, 0.0000F, 0.0000F));
        p_torso.addOrReplaceChild("collar_crown_r1", CubeListBuilder.create()
            .texOffs(420, 51).addBox(-3.10F, -1.00F, -3.60F, 6.20F, 2.00F, 7.20F)
            .texOffs(448, 51).addBox(-3.10F, 0.50F, 2.50F, 6.20F, 1.10F, 1.40F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(6.80F, -24.00F, -6.40F, -0.2200F, 0.3400F, 0.3400F));
        p_torso.addOrReplaceChild("collar_crown_l1", CubeListBuilder.create()
            .texOffs(465, 51).addBox(-3.10F, -1.00F, -3.60F, 6.20F, 2.00F, 7.20F)
            .texOffs(493, 51).addBox(-3.10F, 0.50F, 2.50F, 6.20F, 1.10F, 1.40F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(-6.80F, -24.00F, -6.40F, -0.2200F, -0.3400F, -0.3400F));
        p_torso.addOrReplaceChild("collar_crown_r2", CubeListBuilder.create()
            .texOffs(1, 76).addBox(-2.30F, -1.00F, -3.10F, 4.60F, 2.00F, 6.20F)
            .texOffs(24, 76).addBox(-2.30F, 0.50F, 2.00F, 4.60F, 1.10F, 1.40F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(10.20F, -20.60F, -7.80F, -0.1200F, 0.5400F, 0.6600F));
        p_torso.addOrReplaceChild("collar_crown_l2", CubeListBuilder.create()
            .texOffs(37, 76).addBox(-2.30F, -1.00F, -3.10F, 4.60F, 2.00F, 6.20F)
            .texOffs(60, 76).addBox(-2.30F, 0.50F, 2.00F, 4.60F, 1.10F, 1.40F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(-10.20F, -20.60F, -7.80F, -0.1200F, -0.5400F, -0.6600F));
        p_torso.addOrReplaceChild("collar_cheek_wrap_r", CubeListBuilder.create()
            .texOffs(73, 76).addBox(-1.30F, -4.80F, -2.60F, 2.60F, 9.60F, 5.20F)
            , PartPose.offsetAndRotation(10.60F, -15.40F, -8.20F, 0.0400F, 0.6200F, 0.1600F));
        p_torso.addOrReplaceChild("collar_cheek_wrap_l", CubeListBuilder.create()
            .texOffs(90, 76).addBox(-1.30F, -4.80F, -2.60F, 2.60F, 9.60F, 5.20F)
            , PartPose.offsetAndRotation(-10.60F, -15.40F, -8.20F, 0.0400F, -0.6200F, -0.1600F));
        p_torso.addOrReplaceChild("collar_upper_pivot", CubeListBuilder.create()
            .texOffs(107, 76).addBox(-13.00F, -9.20F, -0.05F, 26.00F, 21.50F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            .texOffs(160, 76).addBox(-13.00F, -9.20F, -0.35F, 26.00F, 21.50F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            .texOffs(213, 76).addBox(-13.00F, -9.20F, -0.65F, 26.00F, 21.50F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            , PartPose.offsetAndRotation(0.00F, -18.20F, -11.75F, -0.0600F, 0.0000F, 0.0000F));
        p_torso.addOrReplaceChild("cheek_bay_vent_r", CubeListBuilder.create()
            .texOffs(266, 76).addBox(-2.10F, -0.50F, -0.50F, 4.20F, 1.00F, 1.00F, new CubeDeformation(-0.160F))
            , PartPose.offsetAndRotation(5.40F, -8.00F, -10.75F, 0.1800F, -0.2800F, 0.3400F));
        p_torso.addOrReplaceChild("cheek_bay_vent_l", CubeListBuilder.create()
            .texOffs(278, 76).addBox(-2.10F, -0.50F, -0.50F, 4.20F, 1.00F, 1.00F, new CubeDeformation(-0.160F))
            , PartPose.offsetAndRotation(-5.40F, -8.00F, -10.75F, 0.1800F, 0.2800F, -0.3400F));
        p_torso.addOrReplaceChild("collar_lower_pivot", CubeListBuilder.create()
            .texOffs(290, 76).addBox(-12.00F, -3.50F, -0.15F, 24.00F, 7.50F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            .texOffs(339, 76).addBox(-12.00F, -3.50F, -0.50F, 24.00F, 7.50F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            , PartPose.offsetAndRotation(0.00F, -6.20F, -10.65F, 0.3000F, 0.0000F, 0.0000F));
        p_torso.addOrReplaceChild("flank_bracket_r", CubeListBuilder.create()
            .texOffs(388, 76).addBox(-0.90F, -5.00F, -2.20F, 1.80F, 10.00F, 4.40F)
            .texOffs(402, 76).addBox(-1.00F, -6.40F, -0.80F, 2.00F, 2.20F, 4.40F)
            .texOffs(416, 76).addBox(-1.00F, 4.20F, -0.80F, 2.00F, 2.20F, 4.40F)
            , PartPose.offsetAndRotation(12.00F, -13.00F, 4.60F, 0.0000F, 0.2500F, 0.0000F));
        p_torso.addOrReplaceChild("flank_bracket_l", CubeListBuilder.create()
            .texOffs(430, 76).addBox(-0.90F, -5.00F, -2.20F, 1.80F, 10.00F, 4.40F)
            .texOffs(444, 76).addBox(-1.00F, -6.40F, -0.80F, 2.00F, 2.20F, 4.40F)
            .texOffs(458, 76).addBox(-1.00F, 4.20F, -0.80F, 2.00F, 2.20F, 4.40F)
            , PartPose.offsetAndRotation(-12.00F, -13.00F, 4.60F, 0.0000F, -0.2500F, 0.0000F));
        p_torso.addOrReplaceChild("back_cone_ur", CubeListBuilder.create()
            .texOffs(472, 76).addBox(-2.70F, -2.70F, -0.80F, 5.40F, 5.40F, 1.80F)
            .texOffs(488, 76).addBox(-2.30F, -2.30F, 0.80F, 4.60F, 4.60F, 4.40F)
            .texOffs(1, 99).addBox(-1.50F, -1.50F, 4.70F, 3.00F, 3.00F, 4.80F)
            .texOffs(18, 99).addBox(-0.90F, -0.90F, 8.90F, 1.80F, 1.80F, 1.10F)
            , PartPose.offsetAndRotation(6.60F, -20.60F, 7.60F, 0.6400F, 0.3800F, -0.1400F));
        p_torso.addOrReplaceChild("back_cone_ul", CubeListBuilder.create()
            .texOffs(25, 99).addBox(-2.70F, -2.70F, -0.80F, 5.40F, 5.40F, 1.80F)
            .texOffs(41, 99).addBox(-2.30F, -2.30F, 0.80F, 4.60F, 4.60F, 4.40F)
            .texOffs(60, 99).addBox(-1.50F, -1.50F, 4.70F, 3.00F, 3.00F, 4.80F)
            .texOffs(77, 99).addBox(-0.90F, -0.90F, 8.90F, 1.80F, 1.80F, 1.10F)
            , PartPose.offsetAndRotation(-6.60F, -20.60F, 7.60F, 0.6400F, -0.3800F, 0.1400F));
        p_torso.addOrReplaceChild("back_cone_mr", CubeListBuilder.create()
            .texOffs(84, 99).addBox(-2.60F, -2.60F, -0.80F, 5.20F, 5.20F, 1.80F)
            .texOffs(99, 99).addBox(-2.20F, -2.20F, 0.80F, 4.40F, 4.40F, 4.00F)
            .texOffs(117, 99).addBox(-1.40F, -1.40F, 4.30F, 2.80F, 2.80F, 4.60F)
            .texOffs(133, 99).addBox(-0.80F, -0.80F, 8.30F, 1.60F, 1.60F, 1.10F)
            , PartPose.offsetAndRotation(7.60F, -12.60F, 9.40F, 0.0400F, 0.4200F, -0.0400F));
        p_torso.addOrReplaceChild("back_cone_ml", CubeListBuilder.create()
            .texOffs(140, 99).addBox(-2.60F, -2.60F, -0.80F, 5.20F, 5.20F, 1.80F)
            .texOffs(155, 99).addBox(-2.20F, -2.20F, 0.80F, 4.40F, 4.40F, 4.00F)
            .texOffs(173, 99).addBox(-1.40F, -1.40F, 4.30F, 2.80F, 2.80F, 4.60F)
            .texOffs(189, 99).addBox(-0.80F, -0.80F, 8.30F, 1.60F, 1.60F, 1.10F)
            , PartPose.offsetAndRotation(-7.60F, -12.60F, 9.40F, 0.0400F, -0.4200F, 0.0400F));
        p_torso.addOrReplaceChild("back_cone_lr", CubeListBuilder.create()
            .texOffs(196, 99).addBox(-2.40F, -2.40F, -0.80F, 4.80F, 4.80F, 1.80F)
            .texOffs(211, 99).addBox(-2.00F, -2.00F, 0.80F, 4.00F, 4.00F, 3.60F)
            .texOffs(228, 99).addBox(-1.30F, -1.30F, 3.90F, 2.60F, 2.60F, 4.00F)
            .texOffs(243, 99).addBox(-0.70F, -0.70F, 7.30F, 1.40F, 1.40F, 1.10F)
            , PartPose.offsetAndRotation(5.80F, -5.80F, 7.80F, -0.4800F, 0.3400F, 0.1000F));
        p_torso.addOrReplaceChild("back_cone_ll", CubeListBuilder.create()
            .texOffs(249, 99).addBox(-2.40F, -2.40F, -0.80F, 4.80F, 4.80F, 1.80F)
            .texOffs(264, 99).addBox(-2.00F, -2.00F, 0.80F, 4.00F, 4.00F, 3.60F)
            .texOffs(281, 99).addBox(-1.30F, -1.30F, 3.90F, 2.60F, 2.60F, 4.00F)
            .texOffs(296, 99).addBox(-0.70F, -0.70F, 7.30F, 1.40F, 1.40F, 1.10F)
            , PartPose.offsetAndRotation(-5.80F, -5.80F, 7.80F, -0.4800F, -0.3400F, -0.1000F));
        PartDefinition p_eye_assembly = p_torso.addOrReplaceChild("eye_assembly", CubeListBuilder.create()
            .texOffs(302, 99).addBox(-5.60F, -5.60F, -2.90F, 11.20F, 11.20F, 5.20F)
            .texOffs(336, 99).addBox(-4.40F, -6.60F, -2.40F, 8.80F, 13.20F, 4.60F, new CubeDeformation(-0.020F))
            .texOffs(364, 99).addBox(-6.60F, -4.40F, -2.40F, 13.20F, 8.80F, 4.60F, new CubeDeformation(-0.040F))
            .texOffs(458, 99).addBox(-4.60F, -4.60F, -3.80F, 9.20F, 9.20F, 1.80F, new CubeDeformation(-0.020F))
            .texOffs(43, 118).addBox(-8.00F, -8.00F, -4.15F, 16.00F, 16.00F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            .texOffs(76, 118).addBox(-8.00F, -8.00F, -4.40F, 16.00F, 16.00F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            , PartPose.offset(0.00F, -18.20F, -11.00F));
        p_eye_assembly.addOrReplaceChild("head_oct_drum", CubeListBuilder.create()
            .texOffs(401, 99).addBox(-5.50F, -5.50F, -2.60F, 11.00F, 11.00F, 4.80F, new CubeDeformation(-0.030F))
            .texOffs(434, 99).addBox(-4.60F, -4.60F, -3.55F, 9.20F, 9.20F, 2.00F, new CubeDeformation(-0.030F))
            , PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.0000F, 0.0000F, 0.7854F));
        p_eye_assembly.addOrReplaceChild("lug_top", CubeListBuilder.create()
            .texOffs(481, 99).addBox(-1.45F, -1.00F, -1.25F, 2.90F, 2.00F, 2.50F)
            .texOffs(493, 99).addBox(-1.00F, -1.35F, -0.95F, 2.00F, 1.00F, 1.90F)
            , PartPose.offsetAndRotation(0.00F, -6.00F, -2.40F, -0.2800F, 0.0000F, 0.0000F));
        p_eye_assembly.addOrReplaceChild("lug_left", CubeListBuilder.create()
            .texOffs(1, 118).addBox(-1.45F, -1.00F, -1.25F, 2.90F, 2.00F, 2.50F)
            .texOffs(13, 118).addBox(-1.00F, -1.35F, -0.95F, 2.00F, 1.00F, 1.90F)
            , PartPose.offsetAndRotation(-5.40F, -2.60F, -2.40F, -0.1500F, 0.2500F, -1.0500F));
        p_eye_assembly.addOrReplaceChild("lug_right", CubeListBuilder.create()
            .texOffs(22, 118).addBox(-1.45F, -1.00F, -1.25F, 2.90F, 2.00F, 2.50F)
            .texOffs(34, 118).addBox(-1.00F, -1.35F, -0.95F, 2.00F, 1.00F, 1.90F)
            , PartPose.offsetAndRotation(5.40F, -2.60F, -2.40F, -0.1500F, -0.2500F, 1.0500F));
        p_eye_assembly.addOrReplaceChild("eye_core", CubeListBuilder.create()
            .texOffs(109, 118).addBox(-5.00F, -5.00F, 0.00F, 10.00F, 10.00F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            , PartPose.offset(0.00F, 0.00F, -3.95F));
        PartDefinition p_back_reactor = p_torso.addOrReplaceChild("back_reactor", CubeListBuilder.create()
            .texOffs(130, 118).addBox(-4.40F, -4.40F, -0.40F, 8.80F, 8.80F, 1.00F)
            .texOffs(151, 118).addBox(-3.80F, -3.80F, 0.10F, 7.60F, 7.60F, 1.00F)
            .texOffs(170, 118).addBox(-2.30F, -2.30F, 0.50F, 4.60F, 4.60F, 1.00F)
            , PartPose.offset(0.00F, -13.20F, 10.85F));
        p_back_reactor.addOrReplaceChild("back_rim_0", CubeListBuilder.create()
            .texOffs(183, 118).addBox(-0.60F, -1.925F, -0.55F, 1.20F, 3.85F, 1.10F)
            , PartPose.offsetAndRotation(4.43F, 1.84F, 0.86F, 0.0000F, 0.0000F, 0.3927F));
        p_back_reactor.addOrReplaceChild("back_rim_1", CubeListBuilder.create()
            .texOffs(189, 118).addBox(-0.60F, -1.925F, -0.55F, 1.20F, 3.85F, 1.10F)
            , PartPose.offsetAndRotation(1.84F, 4.43F, 0.94F, 0.0000F, 0.0000F, 1.1781F));
        p_back_reactor.addOrReplaceChild("back_rim_2", CubeListBuilder.create()
            .texOffs(195, 118).addBox(-0.60F, -1.925F, -0.55F, 1.20F, 3.85F, 1.10F)
            , PartPose.offsetAndRotation(-1.84F, 4.43F, 0.86F, 0.0000F, 0.0000F, 1.9635F));
        p_back_reactor.addOrReplaceChild("back_rim_3", CubeListBuilder.create()
            .texOffs(201, 118).addBox(-0.60F, -1.925F, -0.55F, 1.20F, 3.85F, 1.10F)
            , PartPose.offsetAndRotation(-4.43F, 1.84F, 0.94F, 0.0000F, 0.0000F, 2.7489F));
        p_back_reactor.addOrReplaceChild("back_rim_4", CubeListBuilder.create()
            .texOffs(207, 118).addBox(-0.60F, -1.925F, -0.55F, 1.20F, 3.85F, 1.10F)
            , PartPose.offsetAndRotation(-4.43F, -1.84F, 0.86F, 0.0000F, 0.0000F, 3.5343F));
        p_back_reactor.addOrReplaceChild("back_rim_5", CubeListBuilder.create()
            .texOffs(213, 118).addBox(-0.60F, -1.925F, -0.55F, 1.20F, 3.85F, 1.10F)
            , PartPose.offsetAndRotation(-1.84F, -4.43F, 0.94F, 0.0000F, 0.0000F, 4.3197F));
        p_back_reactor.addOrReplaceChild("back_rim_6", CubeListBuilder.create()
            .texOffs(219, 118).addBox(-0.60F, -1.925F, -0.55F, 1.20F, 3.85F, 1.10F)
            , PartPose.offsetAndRotation(1.84F, -4.43F, 0.86F, 0.0000F, 0.0000F, 5.1051F));
        p_back_reactor.addOrReplaceChild("back_rim_7", CubeListBuilder.create()
            .texOffs(225, 118).addBox(-0.60F, -1.925F, -0.55F, 1.20F, 3.85F, 1.10F)
            , PartPose.offsetAndRotation(4.43F, -1.84F, 0.94F, 0.0000F, 0.0000F, 5.8905F));
        p_back_reactor.addOrReplaceChild("back_spoke_0", CubeListBuilder.create()
            .texOffs(231, 118).addBox(-0.55F, -5.00F, -0.30F, 1.10F, 2.70F, 1.00F)
            .texOffs(237, 118).addBox(-0.55F, 2.30F, -0.30F, 1.10F, 2.70F, 1.00F)
            , PartPose.offsetAndRotation(0.00F, 0.00F, 1.12F, 0.0000F, 0.0000F, 0.4000F));
        p_back_reactor.addOrReplaceChild("back_spoke_1", CubeListBuilder.create()
            .texOffs(243, 118).addBox(-0.55F, -5.00F, -0.30F, 1.10F, 2.70F, 1.00F)
            .texOffs(249, 118).addBox(-0.55F, 2.30F, -0.30F, 1.10F, 2.70F, 1.00F)
            , PartPose.offsetAndRotation(0.00F, 0.00F, 1.16F, 0.0000F, 0.0000F, -0.4000F));
        p_back_reactor.addOrReplaceChild("back_spoke_2", CubeListBuilder.create()
            .texOffs(255, 118).addBox(-0.55F, -5.00F, -0.30F, 1.10F, 2.70F, 1.00F)
            .texOffs(261, 118).addBox(-0.55F, 2.30F, -0.30F, 1.10F, 2.70F, 1.00F)
            , PartPose.offsetAndRotation(0.00F, 0.00F, 1.20F, 0.0000F, 0.0000F, 1.1700F));
        p_back_reactor.addOrReplaceChild("back_spoke_3", CubeListBuilder.create()
            .texOffs(267, 118).addBox(-0.55F, -5.00F, -0.30F, 1.10F, 2.70F, 1.00F)
            .texOffs(273, 118).addBox(-0.55F, 2.30F, -0.30F, 1.10F, 2.70F, 1.00F)
            , PartPose.offsetAndRotation(0.00F, 0.00F, 1.24F, 0.0000F, 0.0000F, -1.1700F));
        PartDefinition p_missile_pod_r = p_torso.addOrReplaceChild("missile_pod_r", CubeListBuilder.create()
            .texOffs(279, 118).addBox(-3.00F, -0.80F, -3.00F, 6.00F, 1.30F, 6.00F)
            .texOffs(304, 118).addBox(-2.60F, -2.20F, -2.60F, 5.20F, 1.60F, 5.20F)
            .texOffs(326, 118).addBox(-1.90F, -3.80F, -1.90F, 3.80F, 1.80F, 3.80F)
            .texOffs(343, 118).addBox(-2.80F, -5.80F, -2.80F, 5.60F, 2.20F, 5.60F)
            , PartPose.offsetAndRotation(13.00F, -19.80F, 0.20F, 0.1400F, -0.1600F, 0.4600F));
        p_missile_pod_r.addOrReplaceChild("missile_tip_0", CubeListBuilder.create()
            .texOffs(367, 118).addBox(-0.50F, -0.50F, -0.50F, 1.00F, 1.00F, 1.00F)
            , PartPose.offset(-1.20F, -6.00F, -0.70F));
        p_missile_pod_r.addOrReplaceChild("missile_tip_2", CubeListBuilder.create()
            .texOffs(372, 118).addBox(-0.50F, -0.50F, -0.50F, 1.00F, 1.00F, 1.00F)
            , PartPose.offset(1.20F, -6.00F, -0.70F));
        p_missile_pod_r.addOrReplaceChild("missile_tip_4", CubeListBuilder.create()
            .texOffs(377, 118).addBox(-0.50F, -0.50F, -0.50F, 1.00F, 1.00F, 1.00F)
            , PartPose.offset(0.00F, -6.00F, 1.20F));
        PartDefinition p_missile_pod_l = p_torso.addOrReplaceChild("missile_pod_l", CubeListBuilder.create()
            .texOffs(382, 118).addBox(-3.00F, -0.80F, -3.00F, 6.00F, 1.30F, 6.00F)
            .texOffs(407, 118).addBox(-2.60F, -2.20F, -2.60F, 5.20F, 1.60F, 5.20F)
            .texOffs(429, 118).addBox(-1.90F, -3.80F, -1.90F, 3.80F, 1.80F, 3.80F)
            .texOffs(446, 118).addBox(-2.80F, -5.80F, -2.80F, 5.60F, 2.20F, 5.60F)
            , PartPose.offsetAndRotation(-13.00F, -19.80F, 0.20F, 0.1400F, 0.1600F, -0.4600F));
        p_missile_pod_l.addOrReplaceChild("missile_tip_1", CubeListBuilder.create()
            .texOffs(470, 118).addBox(-0.50F, -0.50F, -0.50F, 1.00F, 1.00F, 1.00F)
            , PartPose.offset(-1.20F, -6.00F, -0.70F));
        p_missile_pod_l.addOrReplaceChild("missile_tip_3", CubeListBuilder.create()
            .texOffs(475, 118).addBox(-0.50F, -0.50F, -0.50F, 1.00F, 1.00F, 1.00F)
            , PartPose.offset(1.20F, -6.00F, -0.70F));
        p_missile_pod_l.addOrReplaceChild("missile_tip_5", CubeListBuilder.create()
            .texOffs(480, 118).addBox(-0.50F, -0.50F, -0.50F, 1.00F, 1.00F, 1.00F)
            , PartPose.offset(0.00F, -6.00F, 1.20F));
        PartDefinition p_branch_crown_r_stub = p_torso.addOrReplaceChild("branch_crown_r_stub", CubeListBuilder.create()
            .texOffs(485, 118).addBox(-0.65F, -4.40F, -0.65F, 1.30F, 4.80F, 1.30F)
            , PartPose.offsetAndRotation(5.60F, -24.80F, -1.00F, -0.1000F, -0.1600F, 0.3600F));
        p_branch_crown_r_stub.addOrReplaceChild("branch_crown_r_a", CubeListBuilder.create()
            .texOffs(492, 118).addBox(-0.50F, -5.00F, -0.50F, 1.00F, 5.20F, 1.00F)
            , PartPose.offsetAndRotation(0.00F, -4.20F, 0.00F, -0.0800F, 0.0000F, -0.2200F));
        p_branch_crown_r_stub.addOrReplaceChild("branch_crown_r_b", CubeListBuilder.create()
            .texOffs(497, 118).addBox(-0.50F, -4.80F, -0.50F, 1.00F, 5.00F, 1.00F)
            , PartPose.offsetAndRotation(0.00F, -3.60F, 0.00F, 0.1200F, 0.0000F, 0.5600F));
        PartDefinition p_branch_crown_r = p_torso.addOrReplaceChild("branch_crown_r", CubeListBuilder.create()
            .texOffs(1, 135).addBox(-1.50F, -12.00F, 0.00F, 12.00F, 11.00F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            , PartPose.offsetAndRotation(5.60F, -24.80F, -1.00F, -0.0800F, -0.1600F, 0.1000F));
        p_branch_crown_r.addOrReplaceChild("branch_crown_r_x", CubeListBuilder.create()
            .texOffs(26, 135).addBox(-5.00F, -5.00F, 0.00F, 10.00F, 10.00F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            , PartPose.offsetAndRotation(4.00F, -6.50F, 0.00F, 0.0000F, 1.3500F, 0.0000F));
        PartDefinition p_branch_crown_l_stub = p_torso.addOrReplaceChild("branch_crown_l_stub", CubeListBuilder.create()
            .texOffs(47, 135).addBox(-0.65F, -4.40F, -0.65F, 1.30F, 4.80F, 1.30F)
            , PartPose.offsetAndRotation(-5.60F, -24.80F, -1.00F, -0.1000F, 0.1600F, -0.3600F));
        p_branch_crown_l_stub.addOrReplaceChild("branch_crown_l_a", CubeListBuilder.create()
            .texOffs(54, 135).addBox(-0.50F, -5.00F, -0.50F, 1.00F, 5.20F, 1.00F)
            , PartPose.offsetAndRotation(0.00F, -4.20F, 0.00F, -0.0800F, 0.0000F, 0.2200F));
        p_branch_crown_l_stub.addOrReplaceChild("branch_crown_l_b", CubeListBuilder.create()
            .texOffs(59, 135).addBox(-0.50F, -4.80F, -0.50F, 1.00F, 5.00F, 1.00F)
            , PartPose.offsetAndRotation(0.00F, -3.60F, 0.00F, 0.1200F, 0.0000F, -0.5600F));
        PartDefinition p_branch_crown_l = p_torso.addOrReplaceChild("branch_crown_l", CubeListBuilder.create()
            .texOffs(64, 135).addBox(-10.50F, -12.00F, 0.00F, 12.00F, 11.00F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            , PartPose.offsetAndRotation(-5.60F, -24.80F, -1.00F, -0.0800F, 0.1600F, -0.1000F));
        p_branch_crown_l.addOrReplaceChild("branch_crown_l_x", CubeListBuilder.create()
            .texOffs(89, 135).addBox(-5.00F, -5.00F, 0.00F, 10.00F, 10.00F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            , PartPose.offsetAndRotation(-4.00F, -6.50F, 0.00F, 0.0000F, -1.3500F, 0.0000F));
        PartDefinition p_shoulder_r = p_torso.addOrReplaceChild("shoulder_r", CubeListBuilder.create()
            .texOffs(110, 135).addBox(0.00F, -2.40F, -2.80F, 2.60F, 5.20F, 5.60F)
            .texOffs(189, 135).addBox(1.80F, 3.60F, -2.20F, 3.60F, 2.40F, 4.40F)
            , PartPose.offset(13.60F, -15.60F, 0.00F));
        p_shoulder_r.addOrReplaceChild("pauldron_plate_r", CubeListBuilder.create()
            .texOffs(128, 135).addBox(-2.40F, -3.60F, -4.00F, 4.80F, 7.60F, 8.00F)
            .texOffs(155, 135).addBox(-2.80F, -4.40F, -3.20F, 4.60F, 1.60F, 6.40F, new CubeDeformation(-0.020F))
            .texOffs(178, 135).addBox(2.20F, -0.80F, -1.60F, 1.40F, 3.20F, 3.20F)
            , PartPose.offsetAndRotation(3.60F, 0.20F, 0.00F, 0.0000F, 0.0000F, -0.1000F));
        p_shoulder_r.addOrReplaceChild("branch_shld_r_stub", CubeListBuilder.create()
            .texOffs(206, 135).addBox(-0.50F, -3.80F, -0.50F, 1.00F, 4.00F, 1.00F)
            , PartPose.offsetAndRotation(4.40F, -3.20F, -2.40F, -0.1000F, -0.1500F, 0.8500F));
        PartDefinition p_branch_shld_r = p_shoulder_r.addOrReplaceChild("branch_shld_r", CubeListBuilder.create()
            .texOffs(211, 135).addBox(-1.00F, -7.80F, 0.00F, 10.00F, 8.00F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            , PartPose.offsetAndRotation(4.40F, -3.20F, -2.40F, -0.0800F, -0.1500F, 0.3000F));
        p_branch_shld_r.addOrReplaceChild("branch_shld_r_x", CubeListBuilder.create()
            .texOffs(232, 135).addBox(-4.00F, -3.80F, 0.00F, 8.00F, 7.60F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            , PartPose.offsetAndRotation(3.50F, -3.80F, 0.00F, 0.0000F, 1.3500F, 0.0000F));
        PartDefinition p_upper_arm_r = p_shoulder_r.addOrReplaceChild("upper_arm_r", CubeListBuilder.create()
            .texOffs(249, 135).addBox(-1.80F, -0.40F, -1.80F, 3.60F, 5.60F, 3.60F)
            .texOffs(265, 135).addBox(-3.60F, 2.65F, -3.60F, 7.20F, 1.90F, 7.20F)
            .texOffs(324, 135).addBox(-2.85F, 2.10F, -2.85F, 5.70F, 3.00F, 5.70F, new CubeDeformation(-0.030F))
            .texOffs(348, 135).addBox(2.59F, 2.76F, -2.59F, 2.00F, 1.67F, 5.18F)
            .texOffs(364, 135).addBox(3.89F, 3.03F, -1.73F, 1.35F, 1.14F, 3.46F, new CubeDeformation(-0.020F))
            , PartPose.offset(4.00F, 4.60F, 0.00F));
        p_upper_arm_r.addOrReplaceChild("ring_oct_r_1", CubeListBuilder.create()
            .texOffs(295, 135).addBox(-3.38F, -0.95F, -3.38F, 6.77F, 1.90F, 6.77F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 3.60F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_upper_arm_r_mid = p_upper_arm_r.addOrReplaceChild("upper_arm_r_mid", CubeListBuilder.create()
            .texOffs(375, 135).addBox(-1.80F, -0.20F, -1.80F, 3.60F, 5.40F, 3.60F)
            .texOffs(391, 135).addBox(-3.70F, 2.80F, -3.70F, 7.40F, 2.00F, 7.40F)
            .texOffs(451, 135).addBox(-2.95F, 2.25F, -2.95F, 5.90F, 3.10F, 5.90F, new CubeDeformation(-0.030F))
            .texOffs(476, 135).addBox(2.66F, 2.92F, -2.66F, 2.20F, 1.76F, 5.33F)
            .texOffs(493, 135).addBox(4.09F, 3.20F, -1.78F, 1.35F, 1.20F, 3.55F, new CubeDeformation(-0.020F))
            , PartPose.offset(0.00F, 5.00F, 0.00F));
        p_upper_arm_r_mid.addOrReplaceChild("ring_oct_r_2", CubeListBuilder.create()
            .texOffs(422, 135).addBox(-3.48F, -1.00F, -3.48F, 6.96F, 2.00F, 6.96F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 3.80F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_upper_arm_r_low = p_upper_arm_r_mid.addOrReplaceChild("upper_arm_r_low", CubeListBuilder.create()
            .texOffs(1, 152).addBox(-1.80F, -0.20F, -1.80F, 3.60F, 5.40F, 3.60F)
            .texOffs(17, 152).addBox(-3.75F, 2.90F, -3.75F, 7.50F, 2.00F, 7.50F)
            .texOffs(78, 152).addBox(-3.00F, 2.35F, -3.00F, 6.00F, 3.10F, 6.00F, new CubeDeformation(-0.030F))
            .texOffs(103, 152).addBox(2.70F, 3.02F, -2.70F, 2.30F, 1.76F, 5.40F)
            .texOffs(120, 152).addBox(4.19F, 3.30F, -1.80F, 1.35F, 1.20F, 3.60F, new CubeDeformation(-0.020F))
            , PartPose.offset(0.00F, 5.00F, 0.00F));
        p_upper_arm_r_low.addOrReplaceChild("ring_oct_r_3", CubeListBuilder.create()
            .texOffs(48, 152).addBox(-3.52F, -1.00F, -3.52F, 7.05F, 2.00F, 7.05F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 3.90F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_forearm_r = p_upper_arm_r_low.addOrReplaceChild("forearm_r", CubeListBuilder.create()
            .texOffs(131, 152).addBox(-1.80F, -0.20F, -1.80F, 3.60F, 5.00F, 3.60F, new CubeDeformation(-0.025F))
            .texOffs(147, 152).addBox(-3.80F, 2.80F, -3.80F, 7.60F, 2.00F, 7.60F)
            .texOffs(209, 152).addBox(-3.05F, 2.25F, -3.05F, 6.10F, 3.10F, 6.10F, new CubeDeformation(-0.030F))
            .texOffs(235, 152).addBox(2.74F, 2.92F, -2.74F, 2.40F, 1.76F, 5.47F)
            .texOffs(252, 152).addBox(4.30F, 3.20F, -1.82F, 1.35F, 1.20F, 3.65F, new CubeDeformation(-0.020F))
            , PartPose.offset(0.00F, 5.00F, 0.00F));
        p_forearm_r.addOrReplaceChild("ring_oct_r_4", CubeListBuilder.create()
            .texOffs(179, 152).addBox(-3.57F, -1.00F, -3.57F, 7.14F, 2.00F, 7.14F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 3.80F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_forearm_r_mid = p_forearm_r.addOrReplaceChild("forearm_r_mid", CubeListBuilder.create()
            .texOffs(263, 152).addBox(-1.80F, -0.20F, -1.80F, 3.60F, 5.00F, 3.60F)
            .texOffs(279, 152).addBox(-3.85F, 2.95F, -3.85F, 7.70F, 2.10F, 7.70F)
            .texOffs(341, 152).addBox(-3.10F, 2.40F, -3.10F, 6.20F, 3.20F, 6.20F, new CubeDeformation(-0.030F))
            .texOffs(367, 152).addBox(2.77F, 3.08F, -2.77F, 2.50F, 1.85F, 5.54F)
            .texOffs(385, 152).addBox(4.40F, 3.37F, -1.85F, 1.35F, 1.26F, 3.70F, new CubeDeformation(-0.020F))
            , PartPose.offset(0.00F, 4.50F, 0.00F));
        p_forearm_r_mid.addOrReplaceChild("ring_oct_r_5", CubeListBuilder.create()
            .texOffs(311, 152).addBox(-3.62F, -1.05F, -3.62F, 7.24F, 2.10F, 7.24F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 4.00F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_forearm_r_low = p_forearm_r_mid.addOrReplaceChild("forearm_r_low", CubeListBuilder.create()
            .texOffs(397, 152).addBox(-1.60F, -0.20F, -1.60F, 3.20F, 5.10F, 3.20F)
            .texOffs(2, 274).addBox(-2.55F, 1.95F, -2.55F, 5.10F, 1.50F, 5.10F)
            .texOffs(465, 152).addBox(-2.40F, 3.60F, -2.40F, 4.80F, 1.30F, 4.80F, new CubeDeformation(-0.025F))
            , PartPose.offset(0.00F, 4.50F, 0.00F));
        p_forearm_r_low.addOrReplaceChild("wrist_oct_r", CubeListBuilder.create()
            .texOffs(24, 274).addBox(-2.35F, -0.72F, -2.35F, 4.70F, 1.44F, 4.70F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 2.70F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_hand_r = p_forearm_r_low.addOrReplaceChild("hand_r", CubeListBuilder.create()
            .texOffs(44, 274).addBox(-1.95F, -0.15F, -2.10F, 3.90F, 1.65F, 4.20F)
            .texOffs(2, 242).addBox(-1.05F, 1.40F, -1.65F, 2.20F, 3.55F, 3.95F)
            .texOffs(20, 242).addBox(0.60F, 1.15F, -2.75F, 2.10F, 4.35F, 5.50F)
            .texOffs(40, 242).addBox(-0.15F, 0.75F, -2.45F, 2.60F, 1.15F, 4.90F, new CubeDeformation(-0.020F))
            .texOffs(60, 242).addBox(2.55F, 1.85F, -1.95F, 0.55F, 2.95F, 3.90F, new CubeDeformation(-0.015F))
            .texOffs(74, 242).addBox(0.90F, 5.05F, -2.70F, 1.65F, 0.95F, 1.65F, new CubeDeformation(-0.020F))
            .texOffs(84, 242).addBox(0.90F, 5.05F, -0.82F, 1.65F, 0.95F, 1.65F, new CubeDeformation(-0.020F))
            .texOffs(94, 242).addBox(0.90F, 5.05F, 1.05F, 1.65F, 0.95F, 1.65F, new CubeDeformation(-0.020F))
            , PartPose.offset(0.00F, 5.00F, 0.00F));
        PartDefinition p_finger_r_0 = p_hand_r.addOrReplaceChild("finger_r_0", CubeListBuilder.create()
            .texOffs(148, 163).addBox(-1.15F, 0.00F, -0.88F, 2.30F, 2.55F, 1.76F)
            , PartPose.offsetAndRotation(1.35F, 5.45F, -1.90F, 0.0000F, 0.0000F, 0.2800F));
        PartDefinition p_finger_pip_r_0 = p_finger_r_0.addOrReplaceChild("finger_pip_r_0", CubeListBuilder.create()
            .texOffs(158, 163).addBox(-0.70F, -0.65F, -0.65F, 1.40F, 1.30F, 1.30F)
            , PartPose.offsetAndRotation(-0.45F, 2.30F, 0.00F, 0.0000F, 0.0000F, 0.6000F));
        p_finger_pip_r_0.addOrReplaceChild("fingertip_r_0", CubeListBuilder.create()
            .texOffs(165, 163).addBox(-0.95F, 0.00F, -0.78F, 1.90F, 2.25F, 1.56F)
            , PartPose.offsetAndRotation(-0.35F, 0.45F, 0.00F, 0.0000F, 0.0000F, 0.5600F));
        PartDefinition p_finger_r_1 = p_hand_r.addOrReplaceChild("finger_r_1", CubeListBuilder.create()
            .texOffs(173, 163).addBox(-1.15F, 0.00F, -0.88F, 2.30F, 2.85F, 1.76F)
            , PartPose.offsetAndRotation(1.35F, 5.45F, 0.00F, 0.0000F, 0.0000F, 0.2400F));
        PartDefinition p_finger_pip_r_1 = p_finger_r_1.addOrReplaceChild("finger_pip_r_1", CubeListBuilder.create()
            .texOffs(183, 163).addBox(-0.70F, -0.65F, -0.65F, 1.40F, 1.30F, 1.30F)
            , PartPose.offsetAndRotation(-0.45F, 2.60F, 0.00F, 0.0000F, 0.0000F, 0.6000F));
        p_finger_pip_r_1.addOrReplaceChild("fingertip_r_1", CubeListBuilder.create()
            .texOffs(190, 163).addBox(-0.95F, 0.00F, -0.78F, 1.90F, 2.25F, 1.56F)
            , PartPose.offsetAndRotation(-0.35F, 0.45F, 0.00F, 0.0000F, 0.0000F, 0.5600F));
        PartDefinition p_finger_r_2 = p_hand_r.addOrReplaceChild("finger_r_2", CubeListBuilder.create()
            .texOffs(198, 163).addBox(-1.15F, 0.00F, -0.88F, 2.30F, 2.45F, 1.76F)
            , PartPose.offsetAndRotation(1.35F, 5.45F, 1.90F, 0.0000F, 0.0000F, 0.3200F));
        PartDefinition p_finger_pip_r_2 = p_finger_r_2.addOrReplaceChild("finger_pip_r_2", CubeListBuilder.create()
            .texOffs(208, 163).addBox(-0.70F, -0.65F, -0.65F, 1.40F, 1.30F, 1.30F)
            , PartPose.offsetAndRotation(-0.45F, 2.20F, 0.00F, 0.0000F, 0.0000F, 0.6000F));
        p_finger_pip_r_2.addOrReplaceChild("fingertip_r_2", CubeListBuilder.create()
            .texOffs(215, 163).addBox(-0.95F, 0.00F, -0.78F, 1.90F, 2.25F, 1.56F)
            , PartPose.offsetAndRotation(-0.35F, 0.45F, 0.00F, 0.0000F, 0.0000F, 0.5600F));
        PartDefinition p_thumb_r = p_hand_r.addOrReplaceChild("thumb_r", CubeListBuilder.create()
            .texOffs(64, 274).addBox(-1.10F, 0.00F, -1.05F, 2.20F, 2.00F, 2.10F)
            , PartPose.offsetAndRotation(-0.85F, 2.05F, -2.35F, -0.3600F, 0.2200F, -0.1400F));
        PartDefinition p_thumb_joint_r = p_thumb_r.addOrReplaceChild("thumb_joint_r", CubeListBuilder.create()
            .texOffs(76, 274).addBox(-0.85F, 0.00F, -0.85F, 1.70F, 1.40F, 1.70F)
            , PartPose.offsetAndRotation(0.00F, 1.85F, 0.00F, 0.1800F, 0.0000F, 0.3400F));
        p_thumb_joint_r.addOrReplaceChild("thumb_tip_r", CubeListBuilder.create()
            .texOffs(86, 274).addBox(-1.05F, 0.00F, -0.95F, 2.10F, 2.20F, 1.90F)
            .texOffs(98, 274).addBox(-0.78F, 1.85F, -0.70F, 1.56F, 1.00F, 1.40F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 1.25F, 0.00F, 0.2400F, 0.0000F, 0.3800F));
        p_hand_r.addOrReplaceChild("vfx_fist_r", CubeListBuilder.create()
            , PartPose.offset(0.00F, 6.00F, 0.00F));
        PartDefinition p_shoulder_l = p_torso.addOrReplaceChild("shoulder_l", CubeListBuilder.create()
            .texOffs(262, 163).addBox(-2.60F, -2.40F, -2.80F, 2.60F, 5.20F, 5.60F)
            .texOffs(341, 163).addBox(-5.40F, 3.60F, -2.20F, 3.60F, 2.40F, 4.40F)
            , PartPose.offset(-13.60F, -15.60F, 0.00F));
        p_shoulder_l.addOrReplaceChild("pauldron_plate_l", CubeListBuilder.create()
            .texOffs(280, 163).addBox(-2.40F, -3.60F, -4.00F, 4.80F, 7.60F, 8.00F)
            .texOffs(307, 163).addBox(-2.80F, -4.40F, -3.20F, 4.60F, 1.60F, 6.40F, new CubeDeformation(-0.020F))
            .texOffs(330, 163).addBox(-3.60F, -0.80F, -1.60F, 1.40F, 3.20F, 3.20F)
            , PartPose.offsetAndRotation(-3.60F, 0.20F, 0.00F, 0.0000F, 0.0000F, 0.1000F));
        p_shoulder_l.addOrReplaceChild("branch_shld_l_stub", CubeListBuilder.create()
            .texOffs(358, 163).addBox(-0.50F, -3.80F, -0.50F, 1.00F, 4.00F, 1.00F)
            , PartPose.offsetAndRotation(-4.40F, -3.20F, -2.40F, -0.1000F, 0.1500F, -0.8500F));
        PartDefinition p_branch_shld_l = p_shoulder_l.addOrReplaceChild("branch_shld_l", CubeListBuilder.create()
            .texOffs(363, 163).addBox(-9.00F, -7.80F, 0.00F, 10.00F, 8.00F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            , PartPose.offsetAndRotation(-4.40F, -3.20F, -2.40F, -0.0800F, 0.1500F, -0.3000F));
        p_branch_shld_l.addOrReplaceChild("branch_shld_l_x", CubeListBuilder.create()
            .texOffs(384, 163).addBox(-4.00F, -3.80F, 0.00F, 8.00F, 7.60F, 0.00F, new CubeDeformation(0.0F, 0.0F, 0.04F))
            , PartPose.offsetAndRotation(-3.50F, -3.80F, 0.00F, 0.0000F, -1.3500F, 0.0000F));
        PartDefinition p_upper_arm_l = p_shoulder_l.addOrReplaceChild("upper_arm_l", CubeListBuilder.create()
            .texOffs(401, 163).addBox(-1.80F, -0.40F, -1.80F, 3.60F, 5.60F, 3.60F)
            .texOffs(417, 163).addBox(-3.60F, 2.65F, -3.60F, 7.20F, 1.90F, 7.20F)
            .texOffs(476, 163).addBox(-2.85F, 2.10F, -2.85F, 5.70F, 3.00F, 5.70F, new CubeDeformation(-0.030F))
            .texOffs(1, 180).addBox(-4.59F, 2.76F, -2.59F, 2.00F, 1.67F, 5.18F)
            .texOffs(17, 180).addBox(-5.49F, 3.03F, -1.73F, 1.35F, 1.14F, 3.46F, new CubeDeformation(-0.020F))
            , PartPose.offset(-4.00F, 4.60F, 0.00F));
        p_upper_arm_l.addOrReplaceChild("ring_oct_l_1", CubeListBuilder.create()
            .texOffs(447, 163).addBox(-3.38F, -0.95F, -3.38F, 6.77F, 1.90F, 6.77F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 3.60F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_upper_arm_l_mid = p_upper_arm_l.addOrReplaceChild("upper_arm_l_mid", CubeListBuilder.create()
            .texOffs(28, 180).addBox(-1.80F, -0.20F, -1.80F, 3.60F, 5.40F, 3.60F)
            .texOffs(44, 180).addBox(-3.70F, 2.80F, -3.70F, 7.40F, 2.00F, 7.40F)
            .texOffs(104, 180).addBox(-2.95F, 2.25F, -2.95F, 5.90F, 3.10F, 5.90F, new CubeDeformation(-0.030F))
            .texOffs(129, 180).addBox(-4.86F, 2.92F, -2.66F, 2.20F, 1.76F, 5.33F)
            .texOffs(146, 180).addBox(-5.76F, 3.20F, -1.78F, 1.35F, 1.20F, 3.55F, new CubeDeformation(-0.020F))
            , PartPose.offset(0.00F, 5.00F, 0.00F));
        p_upper_arm_l_mid.addOrReplaceChild("ring_oct_l_2", CubeListBuilder.create()
            .texOffs(75, 180).addBox(-3.48F, -1.00F, -3.48F, 6.96F, 2.00F, 6.96F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 3.80F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_upper_arm_l_low = p_upper_arm_l_mid.addOrReplaceChild("upper_arm_l_low", CubeListBuilder.create()
            .texOffs(157, 180).addBox(-1.80F, -0.20F, -1.80F, 3.60F, 5.40F, 3.60F)
            .texOffs(173, 180).addBox(-3.75F, 2.90F, -3.75F, 7.50F, 2.00F, 7.50F)
            .texOffs(234, 180).addBox(-3.00F, 2.35F, -3.00F, 6.00F, 3.10F, 6.00F, new CubeDeformation(-0.030F))
            .texOffs(259, 180).addBox(-5.00F, 3.02F, -2.70F, 2.30F, 1.76F, 5.40F)
            .texOffs(276, 180).addBox(-5.90F, 3.30F, -1.80F, 1.35F, 1.20F, 3.60F, new CubeDeformation(-0.020F))
            , PartPose.offset(0.00F, 5.00F, 0.00F));
        p_upper_arm_l_low.addOrReplaceChild("ring_oct_l_3", CubeListBuilder.create()
            .texOffs(204, 180).addBox(-3.52F, -1.00F, -3.52F, 7.05F, 2.00F, 7.05F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 3.90F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_forearm_l = p_upper_arm_l_low.addOrReplaceChild("forearm_l", CubeListBuilder.create()
            .texOffs(287, 180).addBox(-1.80F, -0.20F, -1.80F, 3.60F, 5.00F, 3.60F, new CubeDeformation(-0.025F))
            .texOffs(303, 180).addBox(-3.80F, 2.80F, -3.80F, 7.60F, 2.00F, 7.60F)
            .texOffs(365, 180).addBox(-3.05F, 2.25F, -3.05F, 6.10F, 3.10F, 6.10F, new CubeDeformation(-0.030F))
            .texOffs(391, 180).addBox(-5.14F, 2.92F, -2.74F, 2.40F, 1.76F, 5.47F)
            .texOffs(408, 180).addBox(-6.04F, 3.20F, -1.82F, 1.35F, 1.20F, 3.65F, new CubeDeformation(-0.020F))
            , PartPose.offset(0.00F, 5.00F, 0.00F));
        p_forearm_l.addOrReplaceChild("ring_oct_l_4", CubeListBuilder.create()
            .texOffs(335, 180).addBox(-3.57F, -1.00F, -3.57F, 7.14F, 2.00F, 7.14F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 3.80F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_forearm_l_mid = p_forearm_l.addOrReplaceChild("forearm_l_mid", CubeListBuilder.create()
            .texOffs(419, 180).addBox(-1.80F, -0.20F, -1.80F, 3.60F, 5.00F, 3.60F)
            .texOffs(435, 180).addBox(-3.85F, 2.95F, -3.85F, 7.70F, 2.10F, 7.70F)
            .texOffs(1, 191).addBox(-3.10F, 2.40F, -3.10F, 6.20F, 3.20F, 6.20F, new CubeDeformation(-0.030F))
            .texOffs(27, 191).addBox(-5.27F, 3.08F, -2.77F, 2.50F, 1.85F, 5.54F)
            .texOffs(45, 191).addBox(-6.17F, 3.37F, -1.85F, 1.35F, 1.26F, 3.70F, new CubeDeformation(-0.020F))
            , PartPose.offset(0.00F, 4.50F, 0.00F));
        p_forearm_l_mid.addOrReplaceChild("ring_oct_l_5", CubeListBuilder.create()
            .texOffs(467, 180).addBox(-3.62F, -1.05F, -3.62F, 7.24F, 2.10F, 7.24F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 4.00F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_forearm_l_low = p_forearm_l_mid.addOrReplaceChild("forearm_l_low", CubeListBuilder.create()
            .texOffs(57, 191).addBox(-1.60F, -0.20F, -1.60F, 3.20F, 5.10F, 3.20F)
            .texOffs(2, 288).addBox(-2.55F, 1.95F, -2.55F, 5.10F, 1.50F, 5.10F)
            .texOffs(125, 191).addBox(-2.40F, 3.60F, -2.40F, 4.80F, 1.30F, 4.80F, new CubeDeformation(-0.025F))
            , PartPose.offset(0.00F, 4.50F, 0.00F));
        p_forearm_l_low.addOrReplaceChild("wrist_oct_l", CubeListBuilder.create()
            .texOffs(24, 288).addBox(-2.35F, -0.72F, -2.35F, 4.70F, 1.44F, 4.70F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 2.70F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_hand_l = p_forearm_l_low.addOrReplaceChild("hand_l", CubeListBuilder.create()
            .texOffs(44, 288).addBox(-1.95F, -0.15F, -2.10F, 3.90F, 1.65F, 4.20F)
            .texOffs(2, 258).addBox(-1.15F, 1.40F, -1.65F, 2.20F, 3.55F, 3.95F)
            .texOffs(20, 258).addBox(-2.70F, 1.15F, -2.75F, 2.10F, 4.35F, 5.50F)
            .texOffs(40, 258).addBox(-2.45F, 0.75F, -2.45F, 2.60F, 1.15F, 4.90F, new CubeDeformation(-0.020F))
            .texOffs(60, 258).addBox(-3.10F, 1.85F, -1.95F, 0.55F, 2.95F, 3.90F, new CubeDeformation(-0.015F))
            .texOffs(74, 258).addBox(-2.55F, 5.05F, -2.70F, 1.65F, 0.95F, 1.65F, new CubeDeformation(-0.020F))
            .texOffs(84, 258).addBox(-2.55F, 5.05F, -0.82F, 1.65F, 0.95F, 1.65F, new CubeDeformation(-0.020F))
            .texOffs(94, 258).addBox(-2.55F, 5.05F, 1.05F, 1.65F, 0.95F, 1.65F, new CubeDeformation(-0.020F))
            , PartPose.offset(0.00F, 5.00F, 0.00F));
        PartDefinition p_finger_l_0 = p_hand_l.addOrReplaceChild("finger_l_0", CubeListBuilder.create()
            .texOffs(293, 191).addBox(-1.15F, 0.00F, -0.88F, 2.30F, 2.55F, 1.76F)
            , PartPose.offsetAndRotation(-1.35F, 5.45F, -1.90F, 0.0000F, 0.0000F, -0.2800F));
        PartDefinition p_finger_pip_l_0 = p_finger_l_0.addOrReplaceChild("finger_pip_l_0", CubeListBuilder.create()
            .texOffs(303, 191).addBox(-0.70F, -0.65F, -0.65F, 1.40F, 1.30F, 1.30F)
            , PartPose.offsetAndRotation(0.45F, 2.30F, 0.00F, 0.0000F, 0.0000F, -0.6000F));
        p_finger_pip_l_0.addOrReplaceChild("fingertip_l_0", CubeListBuilder.create()
            .texOffs(310, 191).addBox(-0.95F, 0.00F, -0.78F, 1.90F, 2.25F, 1.56F)
            , PartPose.offsetAndRotation(0.35F, 0.45F, 0.00F, 0.0000F, 0.0000F, -0.5600F));
        PartDefinition p_finger_l_1 = p_hand_l.addOrReplaceChild("finger_l_1", CubeListBuilder.create()
            .texOffs(318, 191).addBox(-1.15F, 0.00F, -0.88F, 2.30F, 2.85F, 1.76F)
            , PartPose.offsetAndRotation(-1.35F, 5.45F, 0.00F, 0.0000F, 0.0000F, -0.2400F));
        PartDefinition p_finger_pip_l_1 = p_finger_l_1.addOrReplaceChild("finger_pip_l_1", CubeListBuilder.create()
            .texOffs(328, 191).addBox(-0.70F, -0.65F, -0.65F, 1.40F, 1.30F, 1.30F)
            , PartPose.offsetAndRotation(0.45F, 2.60F, 0.00F, 0.0000F, 0.0000F, -0.6000F));
        p_finger_pip_l_1.addOrReplaceChild("fingertip_l_1", CubeListBuilder.create()
            .texOffs(335, 191).addBox(-0.95F, 0.00F, -0.78F, 1.90F, 2.25F, 1.56F)
            , PartPose.offsetAndRotation(0.35F, 0.45F, 0.00F, 0.0000F, 0.0000F, -0.5600F));
        PartDefinition p_finger_l_2 = p_hand_l.addOrReplaceChild("finger_l_2", CubeListBuilder.create()
            .texOffs(343, 191).addBox(-1.15F, 0.00F, -0.88F, 2.30F, 2.45F, 1.76F)
            , PartPose.offsetAndRotation(-1.35F, 5.45F, 1.90F, 0.0000F, 0.0000F, -0.3200F));
        PartDefinition p_finger_pip_l_2 = p_finger_l_2.addOrReplaceChild("finger_pip_l_2", CubeListBuilder.create()
            .texOffs(353, 191).addBox(-0.70F, -0.65F, -0.65F, 1.40F, 1.30F, 1.30F)
            , PartPose.offsetAndRotation(0.45F, 2.20F, 0.00F, 0.0000F, 0.0000F, -0.6000F));
        p_finger_pip_l_2.addOrReplaceChild("fingertip_l_2", CubeListBuilder.create()
            .texOffs(360, 191).addBox(-0.95F, 0.00F, -0.78F, 1.90F, 2.25F, 1.56F)
            , PartPose.offsetAndRotation(0.35F, 0.45F, 0.00F, 0.0000F, 0.0000F, -0.5600F));
        PartDefinition p_thumb_l = p_hand_l.addOrReplaceChild("thumb_l", CubeListBuilder.create()
            .texOffs(64, 288).addBox(-1.10F, 0.00F, -1.05F, 2.20F, 2.00F, 2.10F)
            , PartPose.offsetAndRotation(0.85F, 2.05F, -2.35F, -0.3600F, -0.2200F, 0.1400F));
        PartDefinition p_thumb_joint_l = p_thumb_l.addOrReplaceChild("thumb_joint_l", CubeListBuilder.create()
            .texOffs(76, 288).addBox(-0.85F, 0.00F, -0.85F, 1.70F, 1.40F, 1.70F)
            , PartPose.offsetAndRotation(0.00F, 1.85F, 0.00F, 0.1800F, 0.0000F, -0.3400F));
        p_thumb_joint_l.addOrReplaceChild("thumb_tip_l", CubeListBuilder.create()
            .texOffs(86, 288).addBox(-1.05F, 0.00F, -0.95F, 2.10F, 2.20F, 1.90F)
            .texOffs(98, 288).addBox(-0.78F, 1.85F, -0.70F, 1.56F, 1.00F, 1.40F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 1.25F, 0.00F, 0.2400F, 0.0000F, -0.3800F));
        p_hand_l.addOrReplaceChild("vfx_fist_l", CubeListBuilder.create()
            , PartPose.offset(0.00F, 6.00F, 0.00F));
        p_torso.addOrReplaceChild("vfx_eye_anchor", CubeListBuilder.create()
            , PartPose.offset(0.00F, -16.00F, -14.00F));
        p_torso.addOrReplaceChild("vfx_chest_anchor", CubeListBuilder.create()
            , PartPose.offset(0.00F, -11.00F, 0.00F));
        PartDefinition p_hip_r = p_pelvis.addOrReplaceChild("hip_r", CubeListBuilder.create()
            .texOffs(407, 191).addBox(-1.40F, -0.50F, -1.40F, 2.80F, 11.20F, 2.80F)
            .texOffs(420, 191).addBox(-2.80F, 2.00F, -2.80F, 5.60F, 1.90F, 5.60F)
            .texOffs(444, 191).addBox(-3.40F, 2.15F, -1.30F, 6.80F, 1.60F, 2.60F, new CubeDeformation(-0.020F))
            .texOffs(464, 191).addBox(-1.30F, 2.15F, -3.40F, 2.60F, 1.60F, 6.80F, new CubeDeformation(-0.040F))
            .texOffs(484, 191).addBox(-2.80F, 6.00F, -2.80F, 5.60F, 1.90F, 5.60F)
            .texOffs(1, 206).addBox(-3.40F, 6.15F, -1.30F, 6.80F, 1.60F, 2.60F, new CubeDeformation(-0.020F))
            .texOffs(21, 206).addBox(-1.30F, 6.15F, -3.40F, 2.60F, 1.60F, 6.80F, new CubeDeformation(-0.040F))
            , PartPose.offset(6.20F, 1.00F, 0.00F));
        PartDefinition p_knee_r = p_hip_r.addOrReplaceChild("knee_r", CubeListBuilder.create()
            .texOffs(41, 206).addBox(-2.15F, -0.80F, -2.15F, 4.30F, 2.60F, 4.30F)
            .texOffs(60, 206).addBox(-2.55F, 1.30F, -2.65F, 5.10F, 2.00F, 5.30F)
            .texOffs(82, 206).addBox(-1.95F, 3.10F, -1.95F, 3.90F, 2.00F, 3.90F)
            .texOffs(99, 206).addBox(-2.65F, 4.80F, -2.65F, 5.30F, 3.00F, 5.30F)
            .texOffs(143, 206).addBox(-1.85F, 7.60F, -1.85F, 3.70F, 1.80F, 3.70F)
            .texOffs(159, 206).addBox(-1.25F, 9.00F, -1.25F, 2.50F, 1.40F, 2.50F)
            , PartPose.offset(0.00F, 11.00F, 0.00F));
        p_knee_r.addOrReplaceChild("shin_oct_r", CubeListBuilder.create()
            .texOffs(122, 206).addBox(-2.45F, -1.40F, -2.45F, 4.90F, 2.80F, 4.90F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 6.30F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_foot_r = p_knee_r.addOrReplaceChild("foot_r", CubeListBuilder.create()
            .texOffs(170, 206).addBox(-2.75F, -0.20F, -0.60F, 5.50F, 4.20F, 4.40F)
            .texOffs(212, 206).addBox(-2.85F, 2.15F, -4.70F, 5.70F, 1.85F, 6.40F, new CubeDeformation(-0.025F))
            .texOffs(238, 206).addBox(-2.85F, 1.85F, -7.70F, 1.70F, 2.15F, 3.30F)
            .texOffs(249, 206).addBox(-0.85F, 1.85F, -7.70F, 1.70F, 2.15F, 3.30F)
            .texOffs(260, 206).addBox(1.15F, 1.85F, -7.70F, 1.70F, 2.15F, 3.30F)
            , PartPose.offset(0.00F, 10.00F, 0.00F));
        p_foot_r.addOrReplaceChild("foot_instep_r", CubeListBuilder.create()
            .texOffs(191, 206).addBox(-2.70F, -0.95F, -2.60F, 5.40F, 2.20F, 4.60F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 1.35F, -2.40F, 0.3000F, 0.0000F, 0.0000F));
        PartDefinition p_hip_l = p_pelvis.addOrReplaceChild("hip_l", CubeListBuilder.create()
            .texOffs(271, 206).addBox(-1.40F, -0.50F, -1.40F, 2.80F, 11.20F, 2.80F)
            .texOffs(284, 206).addBox(-2.80F, 2.00F, -2.80F, 5.60F, 1.90F, 5.60F)
            .texOffs(308, 206).addBox(-3.40F, 2.15F, -1.30F, 6.80F, 1.60F, 2.60F, new CubeDeformation(-0.020F))
            .texOffs(328, 206).addBox(-1.30F, 2.15F, -3.40F, 2.60F, 1.60F, 6.80F, new CubeDeformation(-0.040F))
            .texOffs(348, 206).addBox(-2.80F, 6.00F, -2.80F, 5.60F, 1.90F, 5.60F)
            .texOffs(372, 206).addBox(-3.40F, 6.15F, -1.30F, 6.80F, 1.60F, 2.60F, new CubeDeformation(-0.020F))
            .texOffs(392, 206).addBox(-1.30F, 6.15F, -3.40F, 2.60F, 1.60F, 6.80F, new CubeDeformation(-0.040F))
            , PartPose.offset(-6.20F, 1.00F, 0.00F));
        PartDefinition p_knee_l = p_hip_l.addOrReplaceChild("knee_l", CubeListBuilder.create()
            .texOffs(412, 206).addBox(-2.15F, -0.80F, -2.15F, 4.30F, 2.60F, 4.30F)
            .texOffs(431, 206).addBox(-2.55F, 1.30F, -2.65F, 5.10F, 2.00F, 5.30F)
            .texOffs(453, 206).addBox(-1.95F, 3.10F, -1.95F, 3.90F, 2.00F, 3.90F)
            .texOffs(470, 206).addBox(-2.65F, 4.80F, -2.65F, 5.30F, 3.00F, 5.30F)
            .texOffs(22, 221).addBox(-1.85F, 7.60F, -1.85F, 3.70F, 1.80F, 3.70F)
            .texOffs(38, 221).addBox(-1.25F, 9.00F, -1.25F, 2.50F, 1.40F, 2.50F)
            , PartPose.offset(0.00F, 11.00F, 0.00F));
        p_knee_l.addOrReplaceChild("shin_oct_l", CubeListBuilder.create()
            .texOffs(1, 221).addBox(-2.45F, -1.40F, -2.45F, 4.90F, 2.80F, 4.90F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 6.30F, 0.00F, 0.0000F, 0.7854F, 0.0000F));
        PartDefinition p_foot_l = p_knee_l.addOrReplaceChild("foot_l", CubeListBuilder.create()
            .texOffs(49, 221).addBox(-2.75F, -0.20F, -0.60F, 5.50F, 4.20F, 4.40F)
            .texOffs(91, 221).addBox(-2.85F, 2.15F, -4.70F, 5.70F, 1.85F, 6.40F, new CubeDeformation(-0.025F))
            .texOffs(117, 221).addBox(-2.85F, 1.85F, -7.70F, 1.70F, 2.15F, 3.30F)
            .texOffs(128, 221).addBox(-0.85F, 1.85F, -7.70F, 1.70F, 2.15F, 3.30F)
            .texOffs(139, 221).addBox(1.15F, 1.85F, -7.70F, 1.70F, 2.15F, 3.30F)
            , PartPose.offset(0.00F, 10.00F, 0.00F));
        p_foot_l.addOrReplaceChild("foot_instep_l", CubeListBuilder.create()
            .texOffs(70, 221).addBox(-2.70F, -0.95F, -2.60F, 5.40F, 2.20F, 4.60F, new CubeDeformation(-0.020F))
            , PartPose.offsetAndRotation(0.00F, 1.35F, -2.40F, 0.3000F, 0.0000F, 0.0000F));
        p_root.addOrReplaceChild("vfx_ground_ring", CubeListBuilder.create()
            , PartPose.offset(0.00F, -1.00F, 0.00F));
        return LayerDefinition.create(meshdefinition, 512, 512);
    }
}
