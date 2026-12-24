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

/**
 * Jadeplume Terrorshroom v6.2 (47-bone articulated rig, pixel-exact Mojang Box-UV,
 * 3-segment tapered tail plumes + 2-segment glowing peacock eye-spot webs + articulated whiskers & antennae,
 * and 1024x1024 4x HD cel-shaded atlas).
 */
public class JadeplumeTerrorshroomModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("jadeplume_terrorshroom"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE =
            new ModelLayerLocation(TeyvatBossesConstants.id("jadeplume_terrorshroom"), "emissive");

    public static final String[] ALL_BONES = { "root", "pelvis", "torso", "chest", "wing_l_base", "wing_r_base", "neck_1", "neck_2", "head", "jaw", "whisker_l", "whisker_l_tip", "whisker_r", "whisker_r_tip", "crest_cap", "antenna_l", "antenna_r", "tail_fan_root", "feather_c", "feather_c_mid", "feather_c_tip", "feather_l1", "feather_l1_mid", "feather_l1_tip", "feather_r1", "feather_r1_mid", "feather_r1_tip", "feather_l2", "feather_l2_mid", "feather_l2_tip", "feather_r2", "feather_r2_mid", "feather_r2_tip", "web_l1", "web_l1_tip", "web_r1", "web_r1_tip", "web_l2", "web_l2_tip", "web_r2", "web_r2_tip", "leg_l_thigh", "leg_l_shin", "leg_l_foot", "leg_r_thigh", "leg_r_shin", "leg_r_foot" };

    private final ModelPart root;
    private final Map<String, ModelPart> bones = new HashMap<>();
    private final Map<String, PartPose> initialPoses = new HashMap<>();

    public JadeplumeTerrorshroomModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        collectBones("root", this.root);
    }

    private void collectBones(String name, ModelPart part) {
        bones.put(name, part);
        initialPoses.put(name, part.storePose());
        for (String childName : ALL_BONES) {
            if (part.hasChild(childName)) {
                collectBones(childName, part.getChild(childName));
            }
        }
    }

    public ModelPart getBone(String name) { return bones.get(name); }
    public PartPose getInitialPose(String name) { return initialPoses.get(name); }

    public void resetPose() {
        for (Map.Entry<String, ModelPart> e : bones.entrySet()) {
            PartPose pose = initialPoses.get(e.getKey());
            if (pose != null) e.getValue().loadPose(pose);
            e.getValue().visible = true;
        }
    }

    public void copyPoseFrom(JadeplumeTerrorshroomModel<?> other) {
        for (String name : ALL_BONES) {
            ModelPart dst = bones.get(name);
            ModelPart src = other.getBone(name);
            if (dst != null && src != null) {
                dst.copyFrom(src);
                dst.visible = src.visible;
            }
        }
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.095F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.000F, 24.000F, 0.000F));
        PartDefinition b_pelvis = b_root.addOrReplaceChild("pelvis", CubeListBuilder.create(), PartPose.offset(0.000F, -23.500F, 1.500F));
        b_pelvis.addOrReplaceChild("p_core", CubeListBuilder.create().texOffs(1, 1).addBox(-5.000F, -3.250F, -4.000F, 10.000F, 6.500F, 8.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.200F, 0.000F, 0.1000F, 0.0000F, 0.0000F));
        b_pelvis.addOrReplaceChild("p_belly", CubeListBuilder.create().texOffs(39, 1).addBox(-4.250F, -1.600F, -3.750F, 8.500F, 3.250F, 7.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 3.200F, -0.400F, 0.1600F, 0.0000F, 0.0000F));
        b_pelvis.addOrReplaceChild("p_rump_saddle", CubeListBuilder.create().texOffs(72, 1).addBox(-4.750F, -2.500F, -2.750F, 9.500F, 5.000F, 6.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -2.000F, 3.800F, -0.2200F, 0.0000F, 0.0000F));
        b_pelvis.addOrReplaceChild("p_hip_l", CubeListBuilder.create().texOffs(104, 1).addBox(-1.600F, -2.600F, -3.600F, 3.250F, 5.250F, 7.250F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(-5.200F, -0.200F, 0.400F, 0.0600F, 0.0000F, 0.1400F));
        b_pelvis.addOrReplaceChild("p_thorn_l1", CubeListBuilder.create().texOffs(126, 1).addBox(-0.750F, -1.250F, -0.750F, 1.500F, 2.500F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.800F, -0.600F, -1.000F, 0.1800F, 0.0000F, 0.9200F));
        b_pelvis.addOrReplaceChild("p_thorn_l2", CubeListBuilder.create().texOffs(133, 1).addBox(-0.625F, -1.125F, -0.625F, 1.250F, 2.250F, 1.250F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-6.600F, -1.600F, 2.000F, -0.1800F, 0.0000F, 0.9800F));
        b_pelvis.addOrReplaceChild("p_hip_r", CubeListBuilder.create().texOffs(104, 1).mirror().addBox(-1.600F, -2.600F, -3.600F, 3.250F, 5.250F, 7.250F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(5.200F, -0.200F, 0.400F, 0.0600F, 0.0000F, -0.1400F));
        b_pelvis.addOrReplaceChild("p_thorn_r1", CubeListBuilder.create().texOffs(126, 1).mirror().addBox(-0.750F, -1.250F, -0.750F, 1.500F, 2.500F, 1.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(6.800F, -0.600F, -1.000F, 0.1800F, 0.0000F, -0.9200F));
        b_pelvis.addOrReplaceChild("p_thorn_r2", CubeListBuilder.create().texOffs(133, 1).mirror().addBox(-0.625F, -1.125F, -0.625F, 1.250F, 2.250F, 1.250F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(6.600F, -1.600F, 2.000F, -0.1800F, 0.0000F, -0.9800F));
        PartDefinition b_torso = b_pelvis.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offset(0.000F, -1.600F, 0.000F));
        b_torso.addOrReplaceChild("t_core", CubeListBuilder.create().texOffs(139, 1).addBox(-5.375F, -4.500F, -6.250F, 10.750F, 8.750F, 12.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -1.600F, -0.800F, 0.1000F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_keel", CubeListBuilder.create().texOffs(187, 1).addBox(-4.375F, -2.375F, -5.625F, 8.750F, 4.750F, 11.250F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 2.900F, -1.800F, 0.2000F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_saddle", CubeListBuilder.create().texOffs(1, 24).addBox(-5.250F, -1.750F, -6.000F, 10.500F, 3.500F, 12.250F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -5.800F, -0.200F, 0.0800F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_spine_leaf_1", CubeListBuilder.create().texOffs(48, 24).addBox(-3.250F, -1.000F, -2.750F, 6.500F, 2.000F, 5.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -7.200F, -3.200F, 0.3400F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_spine_leaf_2", CubeListBuilder.create().texOffs(73, 24).addBox(-3.625F, -1.000F, -2.750F, 7.250F, 2.000F, 5.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -7.200F, 0.800F, 0.4200F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_spine_leaf_3", CubeListBuilder.create().texOffs(100, 24).addBox(-3.000F, -1.000F, -2.625F, 6.000F, 2.000F, 5.250F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -6.600F, 4.600F, 0.5000F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_flank_l", CubeListBuilder.create().texOffs(124, 24).addBox(-1.500F, -3.375F, -5.375F, 3.000F, 6.750F, 10.750F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(-5.600F, -1.600F, -0.800F, 0.1000F, 0.0000F, 0.1400F));
        b_torso.addOrReplaceChild("t_flank_r", CubeListBuilder.create().texOffs(124, 24).mirror().addBox(-1.500F, -3.375F, -5.375F, 3.000F, 6.750F, 10.750F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(5.600F, -1.600F, -0.800F, 0.1000F, 0.0000F, -0.1400F));
        PartDefinition b_chest = b_torso.addOrReplaceChild("chest", CubeListBuilder.create(), PartPose.offset(0.000F, -2.600F, -5.800F));
        b_chest.addOrReplaceChild("ch_core", CubeListBuilder.create().texOffs(153, 24).addBox(-5.000F, -4.750F, -4.375F, 10.000F, 9.500F, 8.750F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -1.200F, -1.800F, 0.2400F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_breast", CubeListBuilder.create().texOffs(192, 24).addBox(-4.250F, -4.375F, -2.375F, 8.500F, 8.750F, 4.750F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -0.200F, -5.800F, 0.3600F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_keel", CubeListBuilder.create().texOffs(220, 24).addBox(-3.375F, -2.000F, -3.375F, 6.750F, 4.000F, 6.750F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 3.600F, -3.400F, 0.4800F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_shld_cap", CubeListBuilder.create().texOffs(1, 44).addBox(-4.625F, -1.750F, -3.375F, 9.250F, 3.500F, 6.750F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -5.400F, -2.800F, 0.2800F, 0.0000F, 0.0000F));
        PartDefinition b_wing_l_base = b_chest.addOrReplaceChild("wing_l_base", CubeListBuilder.create(), PartPose.offset(-5.800F, -0.600F, -3.000F));
        b_wing_l_base.addOrReplaceChild("w_root_l", CubeListBuilder.create().texOffs(34, 44).addBox(-1.250F, -1.750F, -1.500F, 2.500F, 3.500F, 6.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-0.400F, 0.000F, 1.800F, -0.1400F, -0.3400F, 0.2200F));
        b_wing_l_base.addOrReplaceChild("w_blade_l", CubeListBuilder.create().texOffs(53, 44).addBox(-1.000F, -1.750F, -1.000F, 2.000F, 3.500F, 7.250F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(-1.400F, -0.400F, 5.400F, 0.0800F, -0.2200F, 0.3200F));
        b_wing_l_base.addOrReplaceChild("w_tip_l", CubeListBuilder.create().texOffs(73, 44).addBox(-0.750F, -1.375F, -0.750F, 1.500F, 2.750F, 5.250F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(-1.800F, -0.800F, 10.600F, 0.2200F, -0.0800F, 0.4000F));
        PartDefinition b_wing_r_base = b_chest.addOrReplaceChild("wing_r_base", CubeListBuilder.create(), PartPose.offset(5.800F, -0.600F, -3.000F));
        b_wing_r_base.addOrReplaceChild("w_root_r", CubeListBuilder.create().texOffs(34, 44).mirror().addBox(-1.250F, -1.750F, -1.500F, 2.500F, 3.500F, 6.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 0.000F, 1.800F, -0.1400F, 0.3400F, -0.2200F));
        b_wing_r_base.addOrReplaceChild("w_blade_r", CubeListBuilder.create().texOffs(53, 44).mirror().addBox(-1.000F, -1.750F, -1.000F, 2.000F, 3.500F, 7.250F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(1.400F, -0.400F, 5.400F, 0.0800F, 0.2200F, -0.3200F));
        b_wing_r_base.addOrReplaceChild("w_tip_r", CubeListBuilder.create().texOffs(73, 44).mirror().addBox(-0.750F, -1.375F, -0.750F, 1.500F, 2.750F, 5.250F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(1.800F, -0.800F, 10.600F, 0.2200F, 0.0800F, -0.4000F));
        PartDefinition b_neck_1 = b_chest.addOrReplaceChild("neck_1", CubeListBuilder.create(), PartPose.offset(0.000F, -4.600F, -6.200F));
        b_neck_1.addOrReplaceChild("n1_core", CubeListBuilder.create().texOffs(88, 44).addBox(-3.000F, -7.250F, -2.750F, 6.000F, 8.250F, 5.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -0.400F, -0.400F, 0.2600F, 0.0000F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff0_0", CubeListBuilder.create().texOffs(112, 44).addBox(-2.250F, 0.000F, -0.500F, 4.500F, 4.500F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -2.200F, -3.800F, 0.7800F, -0.0000F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff0_1", CubeListBuilder.create().texOffs(112, 44).addBox(-2.250F, 0.000F, -0.500F, 4.500F, 4.500F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(2.858F, -2.200F, -2.150F, 0.7800F, -1.0472F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff0_2", CubeListBuilder.create().texOffs(112, 44).addBox(-2.250F, 0.000F, -0.500F, 4.500F, 4.500F, 1.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(2.858F, -2.200F, 1.150F, 0.7800F, -2.0944F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff0_3", CubeListBuilder.create().texOffs(112, 44).addBox(-2.250F, 0.000F, -0.500F, 4.500F, 4.500F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -2.200F, 2.800F, 0.7800F, -3.1416F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff0_4", CubeListBuilder.create().texOffs(112, 44).addBox(-2.250F, 0.000F, -0.500F, 4.500F, 4.500F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.858F, -2.200F, 1.150F, 0.7800F, -4.1888F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff0_5", CubeListBuilder.create().texOffs(112, 44).addBox(-2.250F, 0.000F, -0.500F, 4.500F, 4.500F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-2.858F, -2.200F, -2.150F, 0.7800F, -5.2360F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff1_0", CubeListBuilder.create().texOffs(124, 44).addBox(-1.875F, 0.000F, -0.500F, 3.750F, 4.000F, 1.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(1.400F, -5.400F, -2.925F, 0.7200F, -0.5236F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff1_1", CubeListBuilder.create().texOffs(124, 44).addBox(-1.875F, 0.000F, -0.500F, 3.750F, 4.000F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(2.800F, -5.400F, -0.500F, 0.7200F, -1.5708F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff1_2", CubeListBuilder.create().texOffs(124, 44).addBox(-1.875F, 0.000F, -0.500F, 3.750F, 4.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(1.400F, -5.400F, 1.925F, 0.7200F, -2.6180F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff1_3", CubeListBuilder.create().texOffs(124, 44).addBox(-1.875F, 0.000F, -0.500F, 3.750F, 4.000F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-1.400F, -5.400F, 1.925F, 0.7200F, -3.6652F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff1_4", CubeListBuilder.create().texOffs(124, 44).addBox(-1.875F, 0.000F, -0.500F, 3.750F, 4.000F, 1.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(-2.800F, -5.400F, -0.500F, 0.7200F, -4.7124F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff1_5", CubeListBuilder.create().texOffs(124, 44).addBox(-1.875F, 0.000F, -0.500F, 3.750F, 4.000F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(-1.400F, -5.400F, -2.925F, 0.7200F, -5.7596F, 0.0000F));
        PartDefinition b_neck_2 = b_neck_1.addOrReplaceChild("neck_2", CubeListBuilder.create(), PartPose.offset(0.000F, -6.800F, -1.400F));
        b_neck_2.addOrReplaceChild("n2_core", CubeListBuilder.create().texOffs(135, 44).addBox(-2.375F, -6.625F, -2.250F, 4.750F, 7.500F, 4.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.400F, 0.200F, -0.1200F, 0.0000F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_0", CubeListBuilder.create().texOffs(155, 44).addBox(-1.750F, 0.000F, -0.500F, 3.500F, 3.500F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -2.600F, -2.200F, 0.6400F, -0.0000F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_1", CubeListBuilder.create().texOffs(155, 44).addBox(-1.750F, 0.000F, -0.500F, 3.500F, 3.500F, 1.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(2.187F, -2.600F, -0.611F, 0.6400F, -1.2566F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_2", CubeListBuilder.create().texOffs(155, 44).addBox(-1.750F, 0.000F, -0.500F, 3.500F, 3.500F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(1.352F, -2.600F, 1.961F, 0.6400F, -2.5133F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_3", CubeListBuilder.create().texOffs(155, 44).addBox(-1.750F, 0.000F, -0.500F, 3.500F, 3.500F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-1.352F, -2.600F, 1.961F, 0.6400F, -3.7699F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_4", CubeListBuilder.create().texOffs(155, 44).addBox(-1.750F, 0.000F, -0.500F, 3.500F, 3.500F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-2.187F, -2.600F, -0.611F, 0.6400F, -5.0265F, 0.0000F));
        PartDefinition b_head = b_neck_2.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.000F, -6.200F, 0.200F));
        b_head.addOrReplaceChild("h_skull", CubeListBuilder.create().texOffs(165, 44).addBox(-2.500F, -2.250F, -2.875F, 5.000F, 4.500F, 5.750F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -0.400F, -0.600F, 0.0000F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_visor_plate", CubeListBuilder.create().texOffs(188, 44).addBox(-2.125F, -0.875F, -3.375F, 4.250F, 1.750F, 6.250F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -2.200F, -1.400F, 0.1600F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_beak_base", CubeListBuilder.create().texOffs(210, 44).addBox(-1.375F, -1.000F, -4.375F, 2.750F, 2.000F, 4.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.900F, -2.800F, 0.1200F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_beak_mid", CubeListBuilder.create().texOffs(226, 44).addBox(-1.000F, -0.750F, -3.250F, 2.000F, 1.500F, 3.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -0.500F, -6.800F, 0.2800F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_beak_hook", CubeListBuilder.create().texOffs(238, 44).addBox(-0.750F, -0.250F, -1.750F, 1.500F, 2.500F, 1.750F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.100F, -9.200F, 0.4800F, 0.0000F, 0.0000F));
        PartDefinition b_jaw = b_head.addOrReplaceChild("jaw", CubeListBuilder.create(), PartPose.offset(0.000F, 1.200F, -2.000F));
        b_jaw.addOrReplaceChild("j_lower", CubeListBuilder.create().texOffs(1, 59).addBox(-0.875F, -0.500F, -5.000F, 1.750F, 1.000F, 5.250F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -0.100F, -1.200F, 0.0600F, 0.0000F, 0.0000F));
        PartDefinition b_whisker_l = b_head.addOrReplaceChild("whisker_l", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.700F, 0.300F, -1.800F, -0.1200F, 0.1200F, 0.2200F));
        b_whisker_l.addOrReplaceChild("wh_upper_l", CubeListBuilder.create().texOffs(16, 59).addBox(-0.625F, 0.000F, -0.625F, 1.250F, 4.500F, 1.250F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_whisker_l.addOrReplaceChild("wh_bead_l", CubeListBuilder.create().texOffs(22, 59).addBox(-0.750F, 0.000F, -0.750F, 1.500F, 3.500F, 1.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 4.000F, -0.200F, 0.0800F, 0.0000F, 0.0600F));
        PartDefinition b_whisker_l_tip = b_whisker_l.addOrReplaceChild("whisker_l_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, 7.200F, -0.600F, 0.2000F, 0.0000F, -0.2800F));
        b_whisker_l_tip.addOrReplaceChild("wh_low_l", CubeListBuilder.create().texOffs(29, 59).addBox(-0.625F, 0.000F, -0.625F, 1.250F, 4.750F, 1.250F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_whisker_l_tip.addOrReplaceChild("wh_end_l", CubeListBuilder.create().texOffs(35, 59).addBox(-0.500F, 0.000F, -0.500F, 1.000F, 3.250F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 4.400F, -0.300F, 0.3600F, 0.0000F, -0.3000F));
        PartDefinition b_whisker_r = b_head.addOrReplaceChild("whisker_r", CubeListBuilder.create(), PartPose.offsetAndRotation(2.700F, 0.300F, -1.800F, -0.1200F, -0.1200F, -0.2200F));
        b_whisker_r.addOrReplaceChild("wh_upper_r", CubeListBuilder.create().texOffs(16, 59).mirror().addBox(-0.625F, 0.000F, -0.625F, 1.250F, 4.500F, 1.250F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_whisker_r.addOrReplaceChild("wh_bead_r", CubeListBuilder.create().texOffs(22, 59).mirror().addBox(-0.750F, 0.000F, -0.750F, 1.500F, 3.500F, 1.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 4.000F, -0.200F, 0.0800F, 0.0000F, -0.0600F));
        PartDefinition b_whisker_r_tip = b_whisker_r.addOrReplaceChild("whisker_r_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, 7.200F, -0.600F, 0.2000F, 0.0000F, 0.2800F));
        b_whisker_r_tip.addOrReplaceChild("wh_low_r", CubeListBuilder.create().texOffs(29, 59).mirror().addBox(-0.625F, 0.000F, -0.625F, 1.250F, 4.750F, 1.250F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_whisker_r_tip.addOrReplaceChild("wh_end_r", CubeListBuilder.create().texOffs(35, 59).mirror().addBox(-0.500F, 0.000F, -0.500F, 1.000F, 3.250F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 4.400F, -0.300F, 0.3600F, 0.0000F, 0.3000F));
        PartDefinition b_crest_cap = b_head.addOrReplaceChild("crest_cap", CubeListBuilder.create(), PartPose.offset(0.000F, -2.300F, 0.300F));
        b_crest_cap.addOrReplaceChild("cr_core", CubeListBuilder.create().texOffs(40, 59).addBox(-2.125F, -2.750F, -1.500F, 4.250F, 3.500F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.200F, -0.2800F, 0.0000F, 0.0000F));
        b_crest_cap.addOrReplaceChild("cr_mid_0", CubeListBuilder.create().texOffs(56, 59).addBox(-2.625F, -4.625F, -0.875F, 5.250F, 4.750F, 1.750F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -2.000F, 0.600F, -0.2800F, 0.0000F, 0.0000F));
        b_crest_cap.addOrReplaceChild("cr_mid_1", CubeListBuilder.create().texOffs(71, 59).addBox(-2.125F, -4.250F, -0.750F, 4.250F, 4.500F, 1.500F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -6.200F, 1.800F, -0.1200F, 0.0000F, 0.0000F));
        b_crest_cap.addOrReplaceChild("cr_mid_2", CubeListBuilder.create().texOffs(84, 59).addBox(-1.250F, -3.375F, -0.625F, 2.500F, 3.500F, 1.250F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -10.000F, 2.200F, 0.1400F, 0.0000F, 0.0000F));
        b_crest_cap.addOrReplaceChild("cr_mid_3", CubeListBuilder.create().texOffs(93, 59).addBox(-0.625F, -2.250F, -0.500F, 1.250F, 2.500F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -13.000F, 1.800F, 0.3400F, 0.0000F, 0.0000F));
        b_crest_cap.addOrReplaceChild("cr_pet_l1", CubeListBuilder.create().texOffs(99, 59).addBox(-1.750F, -6.000F, -0.750F, 3.500F, 6.500F, 1.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-2.200F, -1.400F, 0.900F, -0.3400F, 0.3400F, 0.3400F));
        b_crest_cap.addOrReplaceChild("cr_pet_l1t", CubeListBuilder.create().texOffs(110, 59).addBox(-1.000F, -2.750F, -0.500F, 2.000F, 3.000F, 1.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(-4.000F, -6.800F, 2.600F, -0.2000F, 0.3400F, 0.3800F));
        b_crest_cap.addOrReplaceChild("cr_pet_l2", CubeListBuilder.create().texOffs(117, 59).addBox(-1.375F, -4.625F, -0.625F, 2.750F, 4.750F, 1.250F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(-2.800F, -0.500F, 0.400F, -0.2600F, 0.5000F, 0.5600F));
        b_crest_cap.addOrReplaceChild("cr_pet_r1", CubeListBuilder.create().texOffs(99, 59).mirror().addBox(-1.750F, -6.000F, -0.750F, 3.500F, 6.500F, 1.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(2.200F, -1.400F, 0.900F, -0.3400F, -0.3400F, -0.3400F));
        b_crest_cap.addOrReplaceChild("cr_pet_r1t", CubeListBuilder.create().texOffs(110, 59).mirror().addBox(-1.000F, -2.750F, -0.500F, 2.000F, 3.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(4.000F, -6.800F, 2.600F, -0.2000F, -0.3400F, -0.3800F));
        b_crest_cap.addOrReplaceChild("cr_pet_r2", CubeListBuilder.create().texOffs(117, 59).mirror().addBox(-1.375F, -4.625F, -0.625F, 2.750F, 4.750F, 1.250F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(2.800F, -0.500F, 0.400F, -0.2600F, -0.5000F, -0.5600F));
        PartDefinition b_antenna_l = b_crest_cap.addOrReplaceChild("antenna_l", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.400F, -2.200F, 1.600F, -0.2500F, 0.2800F, 0.1800F));
        b_antenna_l.addOrReplaceChild("ant_seg1_l", CubeListBuilder.create().texOffs(126, 59).addBox(-0.500F, -0.500F, 0.000F, 1.000F, 1.000F, 5.250F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.3200F, 0.0000F, 0.0000F));
        b_antenna_l.addOrReplaceChild("ant_seg2_l", CubeListBuilder.create().texOffs(140, 59).addBox(-0.500F, -3.500F, -0.500F, 1.000F, 3.750F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -1.400F, 4.800F, -0.4200F, 0.0000F, 0.1200F));
        b_antenna_l.addOrReplaceChild("ant_curl_l", CubeListBuilder.create().texOffs(145, 59).addBox(-0.500F, -0.500F, -2.500F, 1.000F, 1.000F, 2.500F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -4.600F, 6.200F, 0.3500F, 0.0000F, 0.0000F));
        PartDefinition b_antenna_r = b_crest_cap.addOrReplaceChild("antenna_r", CubeListBuilder.create(), PartPose.offsetAndRotation(1.400F, -2.200F, 1.600F, -0.2500F, -0.2800F, -0.1800F));
        b_antenna_r.addOrReplaceChild("ant_seg1_r", CubeListBuilder.create().texOffs(126, 59).mirror().addBox(-0.500F, -0.500F, 0.000F, 1.000F, 1.000F, 5.250F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.3200F, 0.0000F, 0.0000F));
        b_antenna_r.addOrReplaceChild("ant_seg2_r", CubeListBuilder.create().texOffs(140, 59).mirror().addBox(-0.500F, -3.500F, -0.500F, 1.000F, 3.750F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -1.400F, 4.800F, -0.4200F, 0.0000F, -0.1200F));
        b_antenna_r.addOrReplaceChild("ant_curl_r", CubeListBuilder.create().texOffs(145, 59).mirror().addBox(-0.500F, -0.500F, -2.500F, 1.000F, 1.000F, 2.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -4.600F, 6.200F, 0.3500F, 0.0000F, 0.0000F));
        PartDefinition b_tail_fan_root = b_torso.addOrReplaceChild("tail_fan_root", CubeListBuilder.create(), PartPose.offset(0.000F, -2.200F, 7.600F));
        b_tail_fan_root.addOrReplaceChild("tf_hub", CubeListBuilder.create().texOffs(153, 59).addBox(-4.625F, -2.750F, -2.500F, 9.250F, 5.500F, 5.250F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -0.200F, 0.400F, -0.2600F, 0.0000F, 0.0000F));
        b_tail_fan_root.addOrReplaceChild("tf_bract_0", CubeListBuilder.create().texOffs(183, 59).addBox(-1.500F, -3.750F, -0.750F, 3.000F, 4.250F, 1.500F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(-3.606F, 0.506F, 2.600F, -0.8500F, 0.0000F, -1.0625F));
        b_tail_fan_root.addOrReplaceChild("tf_bract_1", CubeListBuilder.create().texOffs(183, 59).addBox(-1.500F, -3.750F, -0.750F, 3.000F, 4.250F, 1.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(-2.590F, -0.410F, 2.600F, -0.8500F, 0.0000F, -0.6375F));
        b_tail_fan_root.addOrReplaceChild("tf_bract_2", CubeListBuilder.create().texOffs(183, 59).addBox(-1.500F, -3.750F, -0.750F, 3.000F, 4.250F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.940F, -0.932F, 2.600F, -0.8500F, 0.0000F, -0.2125F));
        b_tail_fan_root.addOrReplaceChild("tf_bract_3", CubeListBuilder.create().texOffs(183, 59).addBox(-1.500F, -3.750F, -0.750F, 3.000F, 4.250F, 1.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.940F, -0.932F, 2.600F, -0.8500F, 0.0000F, 0.2125F));
        b_tail_fan_root.addOrReplaceChild("tf_bract_4", CubeListBuilder.create().texOffs(183, 59).addBox(-1.500F, -3.750F, -0.750F, 3.000F, 4.250F, 1.500F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(2.590F, -0.410F, 2.600F, -0.8500F, 0.0000F, 0.6375F));
        b_tail_fan_root.addOrReplaceChild("tf_bract_5", CubeListBuilder.create().texOffs(183, 59).addBox(-1.500F, -3.750F, -0.750F, 3.000F, 4.250F, 1.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(3.606F, 0.506F, 2.600F, -0.8500F, 0.0000F, 1.0625F));
        PartDefinition b_feather_c = b_tail_fan_root.addOrReplaceChild("feather_c", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.400F, 1.600F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_b0", CubeListBuilder.create().texOffs(193, 59).addBox(-4.375F, -17.000F, -0.625F, 8.750F, 17.000F, 1.250F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_rib0", CubeListBuilder.create().texOffs(214, 59).addBox(-1.625F, -17.000F, 0.350F, 3.250F, 17.000F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition b_feather_c_mid = b_feather_c.addOrReplaceChild("feather_c_mid", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -16.000F, 0.000F, 0.4500F, 0.0000F, 0.0000F));
        b_feather_c_mid.addOrReplaceChild("feather_c_b1", CubeListBuilder.create().texOffs(224, 59).addBox(-5.250F, -18.250F, -0.625F, 10.500F, 18.250F, 1.250F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_c_mid.addOrReplaceChild("feather_c_rib1", CubeListBuilder.create().texOffs(1, 80).addBox(-1.375F, -18.250F, 0.300F, 2.750F, 18.250F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_c_mid.addOrReplaceChild("feather_c_stud1", CubeListBuilder.create().texOffs(10, 80).addBox(-0.875F, -1.250F, -1.000F, 1.750F, 2.500F, 1.250F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -10.220F, -0.450F, 0.2000F, 0.7850F, 0.0000F));
        PartDefinition b_feather_c_tip = b_feather_c_mid.addOrReplaceChild("feather_c_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -17.250F, 0.000F, 0.4200F, 0.0000F, 0.0000F));
        b_feather_c_tip.addOrReplaceChild("feather_c_b2", CubeListBuilder.create().texOffs(17, 80).addBox(-4.375F, -7.500F, -0.500F, 8.750F, 7.500F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_c_tip.addOrReplaceChild("feather_c_b3", CubeListBuilder.create().texOffs(38, 80).addBox(-3.000F, -6.000F, -0.500F, 6.000F, 6.000F, 1.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -7.100F, 0.000F, 0.0600F, 0.0000F, 0.0000F));
        b_feather_c_tip.addOrReplaceChild("feather_c_apex", CubeListBuilder.create().texOffs(53, 80).addBox(-1.375F, -4.500F, -0.375F, 2.750F, 4.500F, 0.750F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -12.700F, 0.000F, 0.1000F, 0.0000F, 0.0000F));
        b_feather_c_tip.addOrReplaceChild("feather_c_stud2", CubeListBuilder.create().texOffs(61, 80).addBox(-0.750F, -1.000F, -0.875F, 1.500F, 2.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -3.300F, -0.450F, -0.1500F, 0.7850F, 0.0000F));
        PartDefinition b_feather_l1 = b_tail_fan_root.addOrReplaceChild("feather_l1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.400F, 1.600F, -0.9000F, 0.1500F, -0.5200F));
        b_feather_l1.addOrReplaceChild("feather_l1_b0", CubeListBuilder.create().texOffs(67, 80).addBox(-4.000F, -15.750F, -0.625F, 8.000F, 15.750F, 1.250F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_rib0", CubeListBuilder.create().texOffs(87, 80).addBox(-1.500F, -15.750F, 0.350F, 3.000F, 15.750F, 1.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition b_feather_l1_mid = b_feather_l1.addOrReplaceChild("feather_l1_mid", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -14.750F, 0.000F, 0.4500F, 0.0000F, 0.0000F));
        b_feather_l1_mid.addOrReplaceChild("feather_l1_b1", CubeListBuilder.create().texOffs(96, 80).addBox(-4.875F, -16.750F, -0.625F, 9.750F, 16.750F, 1.250F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_l1_mid.addOrReplaceChild("feather_l1_rib1", CubeListBuilder.create().texOffs(119, 80).addBox(-1.250F, -16.750F, 0.300F, 2.500F, 16.750F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_l1_mid.addOrReplaceChild("feather_l1_stud1", CubeListBuilder.create().texOffs(10, 80).addBox(-0.875F, -1.250F, -1.000F, 1.750F, 2.500F, 1.250F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -9.380F, -0.450F, 0.2000F, 0.7850F, 0.0000F));
        PartDefinition b_feather_l1_tip = b_feather_l1_mid.addOrReplaceChild("feather_l1_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -15.750F, 0.000F, 0.4200F, 0.0000F, 0.0000F));
        b_feather_l1_tip.addOrReplaceChild("feather_l1_b2", CubeListBuilder.create().texOffs(127, 80).addBox(-4.000F, -6.750F, -0.500F, 8.000F, 6.750F, 1.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_l1_tip.addOrReplaceChild("feather_l1_b3", CubeListBuilder.create().texOffs(146, 80).addBox(-2.750F, -5.500F, -0.500F, 5.500F, 5.500F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -6.350F, 0.000F, 0.0600F, 0.0000F, 0.0000F));
        b_feather_l1_tip.addOrReplaceChild("feather_l1_apex", CubeListBuilder.create().texOffs(160, 80).addBox(-1.250F, -4.250F, -0.375F, 2.500F, 4.250F, 0.750F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -11.450F, 0.000F, 0.1000F, 0.0000F, 0.0000F));
        b_feather_l1_tip.addOrReplaceChild("feather_l1_stud2", CubeListBuilder.create().texOffs(61, 80).addBox(-0.750F, -1.000F, -0.875F, 1.500F, 2.000F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -3.000F, -0.450F, -0.1500F, 0.7850F, 0.0000F));
        PartDefinition b_feather_r1 = b_tail_fan_root.addOrReplaceChild("feather_r1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.400F, 1.600F, -0.9000F, -0.1500F, 0.5200F));
        b_feather_r1.addOrReplaceChild("feather_r1_b0", CubeListBuilder.create().texOffs(67, 80).mirror().addBox(-4.000F, -15.750F, -0.625F, 8.000F, 15.750F, 1.250F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_rib0", CubeListBuilder.create().texOffs(87, 80).mirror().addBox(-1.500F, -15.750F, 0.350F, 3.000F, 15.750F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition b_feather_r1_mid = b_feather_r1.addOrReplaceChild("feather_r1_mid", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -14.750F, 0.000F, 0.4500F, 0.0000F, 0.0000F));
        b_feather_r1_mid.addOrReplaceChild("feather_r1_b1", CubeListBuilder.create().texOffs(96, 80).mirror().addBox(-4.875F, -16.750F, -0.625F, 9.750F, 16.750F, 1.250F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_r1_mid.addOrReplaceChild("feather_r1_rib1", CubeListBuilder.create().texOffs(119, 80).mirror().addBox(-1.250F, -16.750F, 0.300F, 2.500F, 16.750F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_r1_mid.addOrReplaceChild("feather_r1_stud1", CubeListBuilder.create().texOffs(10, 80).mirror().addBox(-0.875F, -1.250F, -1.000F, 1.750F, 2.500F, 1.250F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -9.380F, -0.450F, 0.2000F, 0.7850F, 0.0000F));
        PartDefinition b_feather_r1_tip = b_feather_r1_mid.addOrReplaceChild("feather_r1_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -15.750F, 0.000F, 0.4200F, 0.0000F, 0.0000F));
        b_feather_r1_tip.addOrReplaceChild("feather_r1_b2", CubeListBuilder.create().texOffs(127, 80).mirror().addBox(-4.000F, -6.750F, -0.500F, 8.000F, 6.750F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_r1_tip.addOrReplaceChild("feather_r1_b3", CubeListBuilder.create().texOffs(146, 80).mirror().addBox(-2.750F, -5.500F, -0.500F, 5.500F, 5.500F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -6.350F, 0.000F, 0.0600F, 0.0000F, 0.0000F));
        b_feather_r1_tip.addOrReplaceChild("feather_r1_apex", CubeListBuilder.create().texOffs(160, 80).mirror().addBox(-1.250F, -4.250F, -0.375F, 2.500F, 4.250F, 0.750F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -11.450F, 0.000F, 0.1000F, 0.0000F, 0.0000F));
        b_feather_r1_tip.addOrReplaceChild("feather_r1_stud2", CubeListBuilder.create().texOffs(61, 80).mirror().addBox(-0.750F, -1.000F, -0.875F, 1.500F, 2.000F, 1.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -3.000F, -0.450F, -0.1500F, 0.7850F, 0.0000F));
        PartDefinition b_feather_l2 = b_tail_fan_root.addOrReplaceChild("feather_l2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.400F, 1.600F, -0.9000F, 0.3200F, -1.1400F));
        b_feather_l2.addOrReplaceChild("feather_l2_b0", CubeListBuilder.create().texOffs(168, 80).addBox(-3.625F, -14.000F, -0.625F, 7.250F, 14.000F, 1.250F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_rib0", CubeListBuilder.create().texOffs(186, 80).addBox(-1.375F, -14.000F, 0.350F, 2.750F, 14.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition b_feather_l2_mid = b_feather_l2.addOrReplaceChild("feather_l2_mid", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -13.000F, 0.000F, 0.4500F, 0.0000F, 0.0000F));
        b_feather_l2_mid.addOrReplaceChild("feather_l2_b1", CubeListBuilder.create().texOffs(195, 80).addBox(-4.375F, -15.000F, -0.625F, 8.750F, 15.000F, 1.250F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_l2_mid.addOrReplaceChild("feather_l2_rib1", CubeListBuilder.create().texOffs(216, 80).addBox(-1.125F, -15.000F, 0.300F, 2.250F, 15.000F, 1.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_l2_mid.addOrReplaceChild("feather_l2_stud1", CubeListBuilder.create().texOffs(10, 80).addBox(-0.875F, -1.250F, -1.000F, 1.750F, 2.500F, 1.250F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -8.400F, -0.450F, 0.2000F, 0.7850F, 0.0000F));
        PartDefinition b_feather_l2_tip = b_feather_l2_mid.addOrReplaceChild("feather_l2_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -14.000F, 0.000F, 0.4200F, 0.0000F, 0.0000F));
        b_feather_l2_tip.addOrReplaceChild("feather_l2_b2", CubeListBuilder.create().texOffs(224, 80).addBox(-3.625F, -6.000F, -0.500F, 7.250F, 6.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_l2_tip.addOrReplaceChild("feather_l2_b3", CubeListBuilder.create().texOffs(242, 80).addBox(-2.500F, -4.750F, -0.500F, 5.000F, 4.750F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -5.600F, 0.000F, 0.0600F, 0.0000F, 0.0000F));
        b_feather_l2_tip.addOrReplaceChild("feather_l2_apex", CubeListBuilder.create().texOffs(1, 101).addBox(-1.125F, -3.750F, -0.375F, 2.250F, 3.750F, 0.750F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -9.950F, 0.000F, 0.1000F, 0.0000F, 0.0000F));
        b_feather_l2_tip.addOrReplaceChild("feather_l2_stud2", CubeListBuilder.create().texOffs(61, 80).addBox(-0.750F, -1.000F, -0.875F, 1.500F, 2.000F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -2.700F, -0.450F, -0.1500F, 0.7850F, 0.0000F));
        PartDefinition b_feather_r2 = b_tail_fan_root.addOrReplaceChild("feather_r2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.400F, 1.600F, -0.9000F, -0.3200F, 1.1400F));
        b_feather_r2.addOrReplaceChild("feather_r2_b0", CubeListBuilder.create().texOffs(168, 80).mirror().addBox(-3.625F, -14.000F, -0.625F, 7.250F, 14.000F, 1.250F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_rib0", CubeListBuilder.create().texOffs(186, 80).mirror().addBox(-1.375F, -14.000F, 0.350F, 2.750F, 14.000F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition b_feather_r2_mid = b_feather_r2.addOrReplaceChild("feather_r2_mid", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -13.000F, 0.000F, 0.4500F, 0.0000F, 0.0000F));
        b_feather_r2_mid.addOrReplaceChild("feather_r2_b1", CubeListBuilder.create().texOffs(195, 80).mirror().addBox(-4.375F, -15.000F, -0.625F, 8.750F, 15.000F, 1.250F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_r2_mid.addOrReplaceChild("feather_r2_rib1", CubeListBuilder.create().texOffs(216, 80).mirror().addBox(-1.125F, -15.000F, 0.300F, 2.250F, 15.000F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_r2_mid.addOrReplaceChild("feather_r2_stud1", CubeListBuilder.create().texOffs(10, 80).mirror().addBox(-0.875F, -1.250F, -1.000F, 1.750F, 2.500F, 1.250F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -8.400F, -0.450F, 0.2000F, 0.7850F, 0.0000F));
        PartDefinition b_feather_r2_tip = b_feather_r2_mid.addOrReplaceChild("feather_r2_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -14.000F, 0.000F, 0.4200F, 0.0000F, 0.0000F));
        b_feather_r2_tip.addOrReplaceChild("feather_r2_b2", CubeListBuilder.create().texOffs(224, 80).mirror().addBox(-3.625F, -6.000F, -0.500F, 7.250F, 6.000F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_feather_r2_tip.addOrReplaceChild("feather_r2_b3", CubeListBuilder.create().texOffs(242, 80).mirror().addBox(-2.500F, -4.750F, -0.500F, 5.000F, 4.750F, 1.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -5.600F, 0.000F, 0.0600F, 0.0000F, 0.0000F));
        b_feather_r2_tip.addOrReplaceChild("feather_r2_apex", CubeListBuilder.create().texOffs(1, 101).mirror().addBox(-1.125F, -3.750F, -0.375F, 2.250F, 3.750F, 0.750F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -9.950F, 0.000F, 0.1000F, 0.0000F, 0.0000F));
        b_feather_r2_tip.addOrReplaceChild("feather_r2_stud2", CubeListBuilder.create().texOffs(61, 80).mirror().addBox(-0.750F, -1.000F, -0.875F, 1.500F, 2.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -2.700F, -0.450F, -0.1500F, 0.7850F, 0.0000F));
        PartDefinition b_web_l1 = b_tail_fan_root.addOrReplaceChild("web_l1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.300F, 1.350F, -0.8800F, 0.0750F, -0.2600F));
        b_web_l1.addOrReplaceChild("web_l1_w0", CubeListBuilder.create().texOffs(8, 101).addBox(-6.125F, -15.250F, -0.375F, 12.250F, 15.250F, 0.750F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition b_web_l1_tip = b_web_l1.addOrReplaceChild("web_l1_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -14.250F, 0.000F, 0.4500F, 0.0000F, 0.0000F));
        b_web_l1_tip.addOrReplaceChild("web_l1_w1", CubeListBuilder.create().texOffs(35, 101).addBox(-7.125F, -16.500F, -0.375F, 14.250F, 16.500F, 0.750F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_web_l1_tip.addOrReplaceChild("web_l1_cap", CubeListBuilder.create().texOffs(66, 101).addBox(-4.000F, -3.500F, -0.375F, 8.000F, 3.500F, 0.750F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -16.100F, 0.000F, 0.0800F, 0.0000F, 0.0000F));
        b_web_l1_tip.addOrReplaceChild("web_l1_horn", CubeListBuilder.create().texOffs(85, 101).addBox(-1.125F, -3.500F, -0.500F, 2.250F, 3.750F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -19.200F, 0.000F, 0.1400F, 0.0000F, 0.0000F));
        PartDefinition b_web_r1 = b_tail_fan_root.addOrReplaceChild("web_r1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.300F, 1.350F, -0.8800F, -0.0750F, 0.2600F));
        b_web_r1.addOrReplaceChild("web_r1_w0", CubeListBuilder.create().texOffs(8, 101).mirror().addBox(-6.125F, -15.250F, -0.375F, 12.250F, 15.250F, 0.750F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition b_web_r1_tip = b_web_r1.addOrReplaceChild("web_r1_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -14.250F, 0.000F, 0.4500F, 0.0000F, 0.0000F));
        b_web_r1_tip.addOrReplaceChild("web_r1_w1", CubeListBuilder.create().texOffs(35, 101).mirror().addBox(-7.125F, -16.500F, -0.375F, 14.250F, 16.500F, 0.750F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_web_r1_tip.addOrReplaceChild("web_r1_cap", CubeListBuilder.create().texOffs(66, 101).mirror().addBox(-4.000F, -3.500F, -0.375F, 8.000F, 3.500F, 0.750F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -16.100F, 0.000F, 0.0800F, 0.0000F, 0.0000F));
        b_web_r1_tip.addOrReplaceChild("web_r1_horn", CubeListBuilder.create().texOffs(85, 101).mirror().addBox(-1.125F, -3.500F, -0.500F, 2.250F, 3.750F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -19.200F, 0.000F, 0.1400F, 0.0000F, 0.0000F));
        PartDefinition b_web_l2 = b_tail_fan_root.addOrReplaceChild("web_l2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.300F, 1.350F, -0.8800F, 0.2350F, -0.8300F));
        b_web_l2.addOrReplaceChild("web_l2_w0", CubeListBuilder.create().texOffs(93, 101).addBox(-5.375F, -13.750F, -0.375F, 10.750F, 13.750F, 0.750F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition b_web_l2_tip = b_web_l2.addOrReplaceChild("web_l2_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -12.750F, 0.000F, 0.4500F, 0.0000F, 0.0000F));
        b_web_l2_tip.addOrReplaceChild("web_l2_w1", CubeListBuilder.create().texOffs(117, 101).addBox(-6.375F, -14.500F, -0.375F, 12.750F, 14.500F, 0.750F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_web_l2_tip.addOrReplaceChild("web_l2_cap", CubeListBuilder.create().texOffs(145, 101).addBox(-3.625F, -3.000F, -0.375F, 7.250F, 3.000F, 0.750F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -14.100F, 0.000F, 0.0800F, 0.0000F, 0.0000F));
        b_web_l2_tip.addOrReplaceChild("web_l2_horn", CubeListBuilder.create().texOffs(85, 101).addBox(-1.125F, -3.500F, -0.500F, 2.250F, 3.750F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -16.700F, 0.000F, 0.1400F, 0.0000F, 0.0000F));
        PartDefinition b_web_r2 = b_tail_fan_root.addOrReplaceChild("web_r2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.300F, 1.350F, -0.8800F, -0.2350F, 0.8300F));
        b_web_r2.addOrReplaceChild("web_r2_w0", CubeListBuilder.create().texOffs(93, 101).mirror().addBox(-5.375F, -13.750F, -0.375F, 10.750F, 13.750F, 0.750F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition b_web_r2_tip = b_web_r2.addOrReplaceChild("web_r2_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -12.750F, 0.000F, 0.4500F, 0.0000F, 0.0000F));
        b_web_r2_tip.addOrReplaceChild("web_r2_w1", CubeListBuilder.create().texOffs(117, 101).mirror().addBox(-6.375F, -14.500F, -0.375F, 12.750F, 14.500F, 0.750F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.0000F, 0.0000F, 0.0000F));
        b_web_r2_tip.addOrReplaceChild("web_r2_cap", CubeListBuilder.create().texOffs(145, 101).mirror().addBox(-3.625F, -3.000F, -0.375F, 7.250F, 3.000F, 0.750F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -14.100F, 0.000F, 0.0800F, 0.0000F, 0.0000F));
        b_web_r2_tip.addOrReplaceChild("web_r2_horn", CubeListBuilder.create().texOffs(85, 101).mirror().addBox(-1.125F, -3.500F, -0.500F, 2.250F, 3.750F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -16.700F, 0.000F, 0.1400F, 0.0000F, 0.0000F));
        PartDefinition b_leg_l_thigh = b_pelvis.addOrReplaceChild("leg_l_thigh", CubeListBuilder.create(), PartPose.offset(-5.600F, 0.400F, 0.600F));
        b_leg_l_thigh.addOrReplaceChild("leg_l_thigh_up", CubeListBuilder.create().texOffs(162, 101).addBox(-3.000F, -3.000F, -3.375F, 6.000F, 6.750F, 6.750F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-0.300F, 1.000F, 0.200F, -0.1800F, 0.0000F, 0.1000F));
        b_leg_l_thigh.addOrReplaceChild("leg_l_thigh_lo", CubeListBuilder.create().texOffs(189, 101).addBox(-2.375F, -2.750F, -2.750F, 4.750F, 6.500F, 5.500F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(-0.400F, 6.000F, -0.800F, -0.2200F, 0.0000F, 0.0600F));
        b_leg_l_thigh.addOrReplaceChild("leg_l_thigh_thorn", CubeListBuilder.create().texOffs(133, 1).addBox(-0.625F, -1.125F, -0.625F, 1.250F, 2.250F, 1.250F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(-3.200F, 2.600F, 0.400F, 0.1200F, 0.0000F, 0.9600F));
        PartDefinition b_leg_l_shin = b_leg_l_thigh.addOrReplaceChild("leg_l_shin", CubeListBuilder.create(), PartPose.offset(-0.300F, 9.600F, -1.400F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_up", CubeListBuilder.create().texOffs(211, 101).addBox(-2.125F, -2.375F, -2.250F, 4.250F, 6.250F, 4.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 2.400F, 0.600F, 0.1600F, 0.0000F, 0.0000F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_flare", CubeListBuilder.create().texOffs(230, 101).addBox(-2.750F, -2.375F, -2.750F, 5.500F, 5.500F, 5.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 7.000F, 1.400F, 0.0800F, 0.0000F, 0.0000F));
        b_leg_l_shin.addOrReplaceChild("leg_l_cuff", CubeListBuilder.create().texOffs(1, 120).addBox(-3.250F, -1.375F, -3.250F, 6.500F, 2.750F, 6.500F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 9.800F, 1.400F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition b_leg_l_foot = b_leg_l_shin.addOrReplaceChild("leg_l_foot", CubeListBuilder.create(), PartPose.offset(0.000F, 10.600F, 1.200F));
        b_leg_l_foot.addOrReplaceChild("leg_l_foot_pad", CubeListBuilder.create().texOffs(28, 120).addBox(-3.250F, -1.000F, -3.250F, 6.500F, 2.250F, 6.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 0.800F, -0.600F, 0.0000F, 0.0000F, 0.0000F));
        b_leg_l_foot.addOrReplaceChild("leg_l_toe_c", CubeListBuilder.create().texOffs(55, 120).addBox(-1.750F, -1.125F, -2.250F, 3.500F, 2.250F, 4.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 1.100F, -4.400F, 0.0600F, 0.0000F, 0.0000F));
        b_leg_l_foot.addOrReplaceChild("leg_l_toe_in", CubeListBuilder.create().texOffs(72, 120).addBox(-1.375F, -1.000F, -1.875F, 2.750F, 2.000F, 3.750F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(2.400F, 1.100F, -3.600F, 0.0600F, 0.4200F, 0.0000F));
        b_leg_l_foot.addOrReplaceChild("leg_l_toe_out", CubeListBuilder.create().texOffs(72, 120).addBox(-1.375F, -1.000F, -1.875F, 2.750F, 2.000F, 3.750F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(-2.400F, 1.100F, -3.600F, 0.0600F, -0.4200F, 0.0000F));
        b_leg_l_foot.addOrReplaceChild("leg_l_heel", CubeListBuilder.create().texOffs(86, 120).addBox(-2.000F, -1.000F, -1.750F, 4.000F, 2.000F, 3.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 1.100F, 3.200F, -0.0600F, 0.0000F, 0.0000F));
        PartDefinition b_leg_r_thigh = b_pelvis.addOrReplaceChild("leg_r_thigh", CubeListBuilder.create(), PartPose.offset(5.600F, 0.400F, 0.600F));
        b_leg_r_thigh.addOrReplaceChild("leg_r_thigh_up", CubeListBuilder.create().texOffs(162, 101).mirror().addBox(-3.000F, -3.000F, -3.375F, 6.000F, 6.750F, 6.750F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.300F, 1.000F, 0.200F, -0.1800F, 0.0000F, -0.1000F));
        b_leg_r_thigh.addOrReplaceChild("leg_r_thigh_lo", CubeListBuilder.create().texOffs(189, 101).mirror().addBox(-2.375F, -2.750F, -2.750F, 4.750F, 6.500F, 5.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.400F, 6.000F, -0.800F, -0.2200F, 0.0000F, -0.0600F));
        b_leg_r_thigh.addOrReplaceChild("leg_r_thigh_thorn", CubeListBuilder.create().texOffs(133, 1).mirror().addBox(-0.625F, -1.125F, -0.625F, 1.250F, 2.250F, 1.250F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(3.200F, 2.600F, 0.400F, 0.1200F, 0.0000F, -0.9600F));
        PartDefinition b_leg_r_shin = b_leg_r_thigh.addOrReplaceChild("leg_r_shin", CubeListBuilder.create(), PartPose.offset(0.300F, 9.600F, -1.400F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_up", CubeListBuilder.create().texOffs(211, 101).mirror().addBox(-2.125F, -2.375F, -2.250F, 4.250F, 6.250F, 4.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 2.400F, 0.600F, 0.1600F, 0.0000F, 0.0000F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_flare", CubeListBuilder.create().texOffs(230, 101).mirror().addBox(-2.750F, -2.375F, -2.750F, 5.500F, 5.500F, 5.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 7.000F, 1.400F, 0.0800F, 0.0000F, 0.0000F));
        b_leg_r_shin.addOrReplaceChild("leg_r_cuff", CubeListBuilder.create().texOffs(1, 120).mirror().addBox(-3.250F, -1.375F, -3.250F, 6.500F, 2.750F, 6.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 9.800F, 1.400F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition b_leg_r_foot = b_leg_r_shin.addOrReplaceChild("leg_r_foot", CubeListBuilder.create(), PartPose.offset(0.000F, 10.600F, 1.200F));
        b_leg_r_foot.addOrReplaceChild("leg_r_foot_pad", CubeListBuilder.create().texOffs(28, 120).mirror().addBox(-3.250F, -1.000F, -3.250F, 6.500F, 2.250F, 6.500F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 0.800F, -0.600F, 0.0000F, 0.0000F, 0.0000F));
        b_leg_r_foot.addOrReplaceChild("leg_r_toe_c", CubeListBuilder.create().texOffs(55, 120).mirror().addBox(-1.750F, -1.125F, -2.250F, 3.500F, 2.250F, 4.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 1.100F, -4.400F, 0.0600F, 0.0000F, 0.0000F));
        b_leg_r_foot.addOrReplaceChild("leg_r_toe_in", CubeListBuilder.create().texOffs(72, 120).mirror().addBox(-1.375F, -1.000F, -1.875F, 2.750F, 2.000F, 3.750F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.400F, 1.100F, -3.600F, 0.0600F, -0.4200F, 0.0000F));
        b_leg_r_foot.addOrReplaceChild("leg_r_toe_out", CubeListBuilder.create().texOffs(72, 120).mirror().addBox(-1.375F, -1.000F, -1.875F, 2.750F, 2.000F, 3.750F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(2.400F, 1.100F, -3.600F, 0.0600F, 0.4200F, 0.0000F));
        b_leg_r_foot.addOrReplaceChild("leg_r_heel", CubeListBuilder.create().texOffs(86, 120).mirror().addBox(-2.000F, -1.000F, -1.750F, 4.000F, 2.000F, 3.500F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 1.100F, 3.200F, -0.0600F, 0.0000F, 0.0000F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // Animations are driven by BedrockAnimationLoader in JadeplumeTerrorshroomRenderer.
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
