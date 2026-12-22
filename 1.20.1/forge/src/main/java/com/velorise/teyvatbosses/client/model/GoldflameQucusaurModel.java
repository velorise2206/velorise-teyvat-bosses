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
 * Goldflame Qucusaur Tyrant v2.1 — Genshin-Matched Wyvern Model (33 exact ALL_BONES) + 512x512 HD Texture.
 */
public class GoldflameQucusaurModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("goldflame_qucusaur"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE =
            new ModelLayerLocation(TeyvatBossesConstants.id("goldflame_qucusaur"), "emissive");

    public static final String[] ALL_BONES = {
            "root", "pelvis", "torso", "chest", "neck_1", "neck_2", "neck_3", "neck_4", "head", "jaw", "crest_horn", "crest_mid", "crest_tip", "wing_l_upper", "wing_l_forearm", "wing_l_fan", "wing_r_upper", "wing_r_forearm", "wing_r_fan", "saddle", "leg_l_thigh", "leg_l_shin", "leg_l_meta", "leg_l_talon", "leg_r_thigh", "leg_r_shin", "leg_r_meta", "leg_r_talon", "tail_1", "tail_2", "tail_3", "tail_4", "tail_5"
    };

    private final ModelPart root;
    private final Map<String, ModelPart> bones = new HashMap<>();
    private final Map<String, PartPose> initialPoses = new HashMap<>();

    public GoldflameQucusaurModel(ModelPart rootPart) {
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

    public void resetPose(boolean showSaddle) {
        for (Map.Entry<String, ModelPart> e : bones.entrySet()) {
            PartPose pose = initialPoses.get(e.getKey());
            if (pose != null) e.getValue().loadPose(pose);
            e.getValue().visible = !"saddle".equals(e.getKey()) || showSaddle;
        }
    }

    public void copyPoseFrom(GoldflameQucusaurModel<?> other) {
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
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.085F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partdefinition = mesh.getRoot();
        PartDefinition b_root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.000F, 24.000F, 0.000F));
        PartDefinition b_pelvis = b_root.addOrReplaceChild("pelvis", CubeListBuilder.create(), PartPose.offset(0.000F, -24.000F, 10.000F));
        b_pelvis.addOrReplaceChild("p_core", CubeListBuilder.create().texOffs(189, 38).addBox(-7.200F, -5.000F, -5.500F, 14.500F, 9.500F, 12.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -0.500F, 0.000F, 0.2400F, 0.0000F, 0.0000F));
        b_pelvis.addOrReplaceChild("p_belly", CubeListBuilder.create().texOffs(22, 114).addBox(-5.400F, -2.000F, -5.000F, 11.000F, 4.500F, 11.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 3.800F, -0.500F, 0.2400F, 0.0000F, 0.0000F));
        b_pelvis.addOrReplaceChild("p_spine_1", CubeListBuilder.create().texOffs(71, 180).addBox(-1.100F, -3.200F, -2.000F, 2.000F, 4.000F, 4.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -5.600F, 1.500F, -0.4800F, 0.0000F, 0.0000F));
        b_pelvis.addOrReplaceChild("p_hip_plume_l", CubeListBuilder.create().texOffs(15, 191).addBox(-0.800F, -4.400F, 0.000F, 6.000F, 5.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(-6.400F, -3.600F, 2.500F, -0.3000F, -1.6500F, 0.2500F));
        b_pelvis.addOrReplaceChild("p_hip_plume_r", CubeListBuilder.create().texOffs(15, 191).mirror(true).addBox(-5.200F, -4.400F, 0.000F, 6.000F, 5.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(6.400F, -3.600F, 2.500F, -0.3000F, 1.6500F, -0.2500F));
        PartDefinition b_torso = b_pelvis.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offset(0.000F, -6.000F, -12.000F));
        b_torso.addOrReplaceChild("t_core", CubeListBuilder.create().texOffs(1, 38).addBox(-8.400F, -6.200F, -8.000F, 17.000F, 12.000F, 16.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -1.600F, -1.200F, 0.3400F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_belly", CubeListBuilder.create().texOffs(80, 69).addBox(-6.600F, -2.400F, -7.200F, 13.000F, 5.000F, 15.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 4.400F, -1.800F, 0.3400F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_cyan_tuft", CubeListBuilder.create().texOffs(77, 150).addBox(-4.600F, -2.800F, -3.600F, 9.000F, 4.000F, 7.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -7.600F, -2.800F, 0.3000F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_spine_b", CubeListBuilder.create().texOffs(241, 166).addBox(-1.100F, -3.600F, -2.200F, 2.000F, 5.000F, 4.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -7.200F, 4.000F, -0.4800F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_dorsal_fin_l", CubeListBuilder.create().texOffs(50, 150).addBox(-1.200F, -12.600F, 0.000F, 12.500F, 13.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(-4.400F, -7.400F, -3.200F, 0.0800F, -1.4800F, 0.1600F));
        b_torso.addOrReplaceChild("t_shld_spike_l", CubeListBuilder.create().texOffs(40, 180).addBox(-1.200F, -4.000F, -1.600F, 2.500F, 5.000F, 3.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-6.000F, -7.200F, -5.500F, -0.5500F, -0.2800F, -0.3400F));
        b_torso.addOrReplaceChild("t_dorsal_fin_r", CubeListBuilder.create().texOffs(50, 150).mirror(true).addBox(-11.200F, -12.600F, 0.000F, 12.500F, 13.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(4.400F, -7.400F, -3.200F, 0.0800F, 1.4800F, -0.1600F));
        b_torso.addOrReplaceChild("t_shld_spike_r", CubeListBuilder.create().texOffs(40, 180).mirror(true).addBox(-1.200F, -4.000F, -1.600F, 2.500F, 5.000F, 3.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(6.000F, -7.200F, -5.500F, -0.5500F, 0.2800F, 0.3400F));
        PartDefinition b_chest = b_torso.addOrReplaceChild("chest", CubeListBuilder.create(), PartPose.offset(0.000F, -6.000F, -13.000F));
        b_chest.addOrReplaceChild("ch_core", CubeListBuilder.create().texOffs(70, 38).addBox(-8.800F, -6.200F, -6.500F, 17.500F, 12.500F, 13.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -1.200F, -1.000F, 0.3000F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_sternum", CubeListBuilder.create().texOffs(138, 69).addBox(-7.200F, -5.200F, -4.400F, 14.500F, 10.500F, 9.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 1.800F, -5.200F, 0.3600F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_collar_c", CubeListBuilder.create().texOffs(225, 166).addBox(-1.300F, -4.200F, -2.200F, 2.500F, 5.500F, 4.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -7.800F, -2.600F, -0.5200F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_flank_l", CubeListBuilder.create().texOffs(47, 69).addBox(-2.400F, -5.000F, -5.200F, 5.000F, 10.000F, 10.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(-8.200F, -1.000F, -1.500F, 0.3000F, 0.2200F, 0.1400F));
        b_chest.addOrReplaceChild("ch_flank_r", CubeListBuilder.create().texOffs(47, 69).mirror(true).addBox(-2.400F, -5.000F, -5.200F, 5.000F, 10.000F, 10.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(8.200F, -1.000F, -1.500F, 0.3000F, -0.2200F, -0.1400F));
        PartDefinition b_neck_1 = b_chest.addOrReplaceChild("neck_1", CubeListBuilder.create(), PartPose.offset(0.000F, -3.500F, -6.500F));
        b_neck_1.addOrReplaceChild("neck_1_core", CubeListBuilder.create().texOffs(184, 93).addBox(-4.800F, -4.300F, -4.100F, 9.500F, 8.500F, 8.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -2.000F, -2.200F, 0.7200F, 0.0000F, 0.0000F));
        b_neck_1.addOrReplaceChild("neck_1_throat", CubeListBuilder.create().texOffs(146, 150).addBox(-3.648F, -2.064F, -3.936F, 7.500F, 4.000F, 8.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 0.580F, -3.100F, 0.7200F, 0.0000F, 0.0000F));
        b_neck_1.addOrReplaceChild("neck_1_fin", CubeListBuilder.create().texOffs(208, 180).addBox(-0.850F, -1.800F, -1.800F, 1.500F, 2.500F, 4.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -5.956F, -0.400F, -0.5500F, 0.0000F, 0.0000F));
        PartDefinition b_neck_2 = b_neck_1.addOrReplaceChild("neck_2", CubeListBuilder.create(), PartPose.offset(0.000F, -4.500F, -4.300F));
        b_neck_2.addOrReplaceChild("neck_2_core", CubeListBuilder.create().texOffs(109, 133).addBox(-4.200F, -3.800F, -3.600F, 8.500F, 7.500F, 7.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -2.400F, -1.600F, 0.9200F, 0.0000F, 0.0000F));
        b_neck_2.addOrReplaceChild("neck_2_throat", CubeListBuilder.create().texOffs(80, 166).addBox(-3.192F, -1.824F, -3.456F, 6.500F, 3.500F, 7.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -0.120F, -2.500F, 0.9200F, 0.0000F, 0.0000F));
        b_neck_2.addOrReplaceChild("neck_2_fin", CubeListBuilder.create().texOffs(208, 180).addBox(-0.850F, -1.800F, -1.800F, 1.500F, 2.500F, 4.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -5.896F, 0.200F, -0.5500F, 0.0000F, 0.0000F));
        PartDefinition b_neck_3 = b_neck_2.addOrReplaceChild("neck_3", CubeListBuilder.create(), PartPose.offset(0.000F, -5.000F, -3.000F));
        b_neck_3.addOrReplaceChild("neck_3_core", CubeListBuilder.create().texOffs(1, 150).addBox(-3.700F, -3.400F, -3.300F, 7.500F, 7.000F, 6.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -2.200F, -1.400F, 0.8800F, 0.0000F, 0.0000F));
        b_neck_3.addOrReplaceChild("neck_3_throat", CubeListBuilder.create().texOffs(175, 166).addBox(-2.812F, -1.632F, -3.168F, 5.500F, 3.500F, 6.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -0.160F, -2.300F, 0.8800F, 0.0000F, 0.0000F));
        b_neck_3.addOrReplaceChild("neck_3_fin", CubeListBuilder.create().texOffs(208, 180).addBox(-0.850F, -1.800F, -1.800F, 1.500F, 2.500F, 4.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -5.328F, 0.400F, -0.5500F, 0.0000F, 0.0000F));
        PartDefinition b_neck_4 = b_neck_3.addOrReplaceChild("neck_4", CubeListBuilder.create(), PartPose.offset(0.000F, -4.500F, -3.000F));
        b_neck_4.addOrReplaceChild("neck_4_core", CubeListBuilder.create().texOffs(207, 150).addBox(-3.300F, -3.100F, -2.800F, 6.500F, 6.000F, 5.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -1.600F, -1.200F, 0.7400F, 0.0000F, 0.0000F));
        b_neck_4.addOrReplaceChild("neck_4_throat", CubeListBuilder.create().texOffs(1, 180).addBox(-2.508F, -1.488F, -2.688F, 5.000F, 3.000F, 5.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 0.260F, -2.100F, 0.7400F, 0.0000F, 0.0000F));
        b_neck_4.addOrReplaceChild("neck_4_fin", CubeListBuilder.create().texOffs(208, 180).addBox(-0.850F, -1.800F, -1.800F, 1.500F, 2.500F, 4.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -4.452F, 0.600F, -0.5500F, 0.0000F, 0.0000F));
        PartDefinition b_head = b_neck_4.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.000F, -3.000F, -2.700F));
        b_head.addOrReplaceChild("h_skull", CubeListBuilder.create().texOffs(151, 114).addBox(-4.200F, -3.400F, -4.800F, 8.500F, 6.500F, 9.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -0.800F, -2.200F, -0.0800F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_brow", CubeListBuilder.create().texOffs(112, 150).addBox(-3.400F, -1.200F, -4.400F, 7.000F, 2.500F, 9.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -3.800F, -2.000F, -0.1200F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_beak_upper", CubeListBuilder.create().texOffs(179, 150).addBox(-2.800F, -2.000F, -7.200F, 5.500F, 4.000F, 7.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -0.400F, -6.400F, -0.0600F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_beak_hook", CubeListBuilder.create().texOffs(178, 180).addBox(-1.800F, -0.800F, -2.600F, 3.500F, 4.000F, 3.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -0.200F, -13.400F, 0.1400F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_cheek_cyan_l", CubeListBuilder.create().texOffs(64, 191).addBox(-0.600F, -2.400F, 0.000F, 6.500F, 3.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(-4.100F, -0.600F, -4.200F, 0.0500F, -1.4200F, 0.1400F));
        b_head.addOrReplaceChild("h_ear_l", CubeListBuilder.create().texOffs(221, 180).addBox(-0.800F, -3.200F, 0.000F, 13.500F, 5.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(-4.200F, -2.400F, -0.200F, -0.2200F, -1.2800F, 0.2600F));
        b_head.addOrReplaceChild("h_jaw_tuft_l", CubeListBuilder.create().texOffs(79, 191).addBox(-0.600F, -1.600F, 0.000F, 6.000F, 3.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(-4.000F, 1.400F, -0.600F, 0.1800F, -1.4500F, 0.1000F));
        b_head.addOrReplaceChild("h_cheek_cyan_r", CubeListBuilder.create().texOffs(64, 191).mirror(true).addBox(-5.800F, -2.400F, 0.000F, 6.500F, 3.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(4.100F, -0.600F, -4.200F, 0.0500F, 1.4200F, -0.1400F));
        b_head.addOrReplaceChild("h_ear_r", CubeListBuilder.create().texOffs(221, 180).mirror(true).addBox(-12.600F, -3.200F, 0.000F, 13.500F, 5.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(4.200F, -2.400F, -0.200F, -0.2200F, 1.2800F, -0.2600F));
        b_head.addOrReplaceChild("h_jaw_tuft_r", CubeListBuilder.create().texOffs(79, 191).mirror(true).addBox(-5.200F, -1.600F, 0.000F, 6.000F, 3.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(4.000F, 1.400F, -0.600F, 0.1800F, 1.4500F, -0.1000F));
        PartDefinition b_jaw = b_head.addOrReplaceChild("jaw", CubeListBuilder.create(), PartPose.offset(0.000F, 3.500F, -1.000F));
        b_jaw.addOrReplaceChild("j_lower", CubeListBuilder.create().texOffs(38, 133).addBox(-2.600F, -1.100F, -11.400F, 5.000F, 2.500F, 12.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, 0.200F, -0.400F, -0.0500F, 0.0000F, 0.0000F));
        b_jaw.addOrReplaceChild("j_mouth", CubeListBuilder.create().texOffs(109, 166).addBox(-2.000F, -1.300F, -9.800F, 4.000F, 1.000F, 9.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -0.200F, -0.600F, -0.0500F, 0.0000F, 0.0000F));
        b_jaw.addOrReplaceChild("j_chin_blade", CubeListBuilder.create().texOffs(24, 180).addBox(-1.400F, 0.000F, -2.400F, 3.000F, 5.000F, 4.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 0.600F, -10.800F, 0.3200F, 0.0000F, 0.0000F));
        PartDefinition b_crest_horn = b_head.addOrReplaceChild("crest_horn", CubeListBuilder.create(), PartPose.offset(0.000F, -3.500F, -3.100F));
        b_crest_horn.addOrReplaceChild("cr_base_front", CubeListBuilder.create().texOffs(66, 166).addBox(-1.500F, -8.200F, -1.500F, 3.000F, 9.000F, 3.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -0.200F, -3.800F, -0.2000F, 0.0000F, 0.0000F));
        b_crest_horn.addOrReplaceChild("cr_base_back", CubeListBuilder.create().texOffs(161, 166).addBox(-1.400F, -7.600F, -1.400F, 3.000F, 8.000F, 3.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -0.400F, 2.200F, -0.1000F, 0.0000F, 0.0000F));
        b_crest_horn.addOrReplaceChild("cr_base_arch", CubeListBuilder.create().texOffs(1, 166).addBox(-1.600F, -2.200F, -4.400F, 3.000F, 3.500F, 8.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -7.600F, -1.000F, 0.1400F, 0.0000F, 0.0000F));
        PartDefinition b_crest_mid = b_crest_horn.addOrReplaceChild("crest_mid", CubeListBuilder.create(), PartPose.offset(0.000F, -7.500F, 2.100F));
        b_crest_mid.addOrReplaceChild("cr_mid_core", CubeListBuilder.create().texOffs(1, 114).addBox(-1.350F, -8.800F, -3.400F, 2.500F, 9.500F, 7.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -0.200F, -3.600F, -0.1800F, 0.0000F, 0.0000F));
        PartDefinition b_crest_tip = b_crest_mid.addOrReplaceChild("crest_tip", CubeListBuilder.create(), PartPose.offset(0.000F, -8.000F, 5.000F));
        b_crest_tip.addOrReplaceChild("cr_tip_flame", CubeListBuilder.create().texOffs(26, 166).addBox(-4.400F, -11.200F, 0.000F, 9.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(0.000F, 0.400F, -7.800F, -0.1600F, 0.0000F, 0.0000F));
        b_crest_tip.addOrReplaceChild("cr_tip_side", CubeListBuilder.create().texOffs(46, 166).addBox(-4.600F, -11.200F, 0.000F, 9.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(0.000F, 0.400F, -7.800F, 0.0000F, 1.5708F, 0.1600F));
        PartDefinition b_wing_l_upper = b_chest.addOrReplaceChild("wing_l_upper", CubeListBuilder.create(), PartPose.offset(-11.000F, -2.500F, 0.500F));
        b_wing_l_upper.addOrReplaceChild("wu_arm_l", CubeListBuilder.create().texOffs(94, 2).addBox(-3.200F, -3.000F, -12.500F, 6.500F, 6.000F, 25.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-11.000F, -4.200F, -3.200F, 0.3400F, -1.8500F, 0.0000F));
        b_wing_l_upper.addOrReplaceChild("wu_mem_l", CubeListBuilder.create().texOffs(93, 93).addBox(-1.000F, -1.500F, 0.000F, 24.000F, 17.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(-2.000F, -0.400F, 2.200F, 1.3200F, -0.2800F, 0.2400F));
        PartDefinition b_wing_l_forearm = b_wing_l_upper.addOrReplaceChild("wing_l_forearm", CubeListBuilder.create(), PartPose.offset(-22.000F, -8.500F, -6.500F));
        b_wing_l_forearm.addOrReplaceChild("wf_arm_l", CubeListBuilder.create().texOffs(159, 2).addBox(-2.400F, -2.200F, -13.000F, 5.000F, 4.500F, 26.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-11.500F, -2.500F, 4.200F, 0.1800F, -1.1800F, 0.0000F));
        b_wing_l_forearm.addOrReplaceChild("wf_wrist_l", CubeListBuilder.create().texOffs(138, 166).addBox(-2.000F, -2.000F, -3.200F, 4.000F, 4.000F, 6.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(-2.400F, -1.600F, -2.600F, 0.2800F, -0.4500F, 0.0000F));
        b_wing_l_forearm.addOrReplaceChild("wf_claw1_l", CubeListBuilder.create().texOffs(54, 180).addBox(-1.100F, -1.100F, -4.200F, 2.000F, 2.000F, 5.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(-3.800F, 0.800F, -6.200F, 0.4200F, -0.2200F, 0.0000F));
        b_wing_l_forearm.addOrReplaceChild("wf_claw2_l", CubeListBuilder.create().texOffs(193, 180).addBox(-0.900F, -0.900F, -3.600F, 2.000F, 2.000F, 4.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(-1.600F, 1.400F, -5.600F, 0.5200F, 0.1200F, 0.0000F));
        b_wing_l_forearm.addOrReplaceChild("wf_mem_l", CubeListBuilder.create().texOffs(133, 38).addBox(-1.000F, -1.500F, 0.000F, 27.000F, 25.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(-1.200F, -1.600F, 2.600F, 1.3600F, 0.3400F, 0.1200F));
        PartDefinition b_wing_l_fan = b_wing_l_forearm.addOrReplaceChild("wing_l_fan", CubeListBuilder.create(), PartPose.offset(-23.000F, -5.000F, 9.000F));
        b_wing_l_fan.addOrReplaceChild("wfn_spar_l", CubeListBuilder.create().texOffs(1, 69).addBox(-1.500F, -1.300F, -9.500F, 3.000F, 2.500F, 19.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-8.200F, -1.800F, 3.400F, 0.1400F, -1.1200F, 0.0000F));
        b_wing_l_fan.addOrReplaceChild("wfn_scythe_l", CubeListBuilder.create().texOffs(2, 2).addBox(-1.000F, -2.500F, 0.000F, 45.000F, 34.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(-1.000F, -2.400F, 2.000F, 1.3800F, 0.4400F, 0.0800F));
        PartDefinition b_wing_r_upper = b_chest.addOrReplaceChild("wing_r_upper", CubeListBuilder.create(), PartPose.offset(11.000F, -2.500F, 0.500F));
        b_wing_r_upper.addOrReplaceChild("wu_arm_r", CubeListBuilder.create().texOffs(94, 2).mirror(true).addBox(-3.200F, -3.000F, -12.500F, 6.500F, 6.000F, 25.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(11.000F, -4.200F, -3.200F, 0.3400F, 1.8500F, 0.0000F));
        b_wing_r_upper.addOrReplaceChild("wu_mem_r", CubeListBuilder.create().texOffs(93, 93).mirror(true).addBox(-23.000F, -1.500F, 0.000F, 24.000F, 17.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(2.000F, -0.400F, 2.200F, 1.3200F, 0.2800F, -0.2400F));
        PartDefinition b_wing_r_forearm = b_wing_r_upper.addOrReplaceChild("wing_r_forearm", CubeListBuilder.create(), PartPose.offset(22.000F, -8.500F, -6.500F));
        b_wing_r_forearm.addOrReplaceChild("wf_arm_r", CubeListBuilder.create().texOffs(159, 2).mirror(true).addBox(-2.400F, -2.200F, -13.000F, 5.000F, 4.500F, 26.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(11.500F, -2.500F, 4.200F, 0.1800F, 1.1800F, 0.0000F));
        b_wing_r_forearm.addOrReplaceChild("wf_wrist_r", CubeListBuilder.create().texOffs(138, 166).mirror(true).addBox(-2.000F, -2.000F, -3.200F, 4.000F, 4.000F, 6.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(2.400F, -1.600F, -2.600F, 0.2800F, 0.4500F, 0.0000F));
        b_wing_r_forearm.addOrReplaceChild("wf_claw1_r", CubeListBuilder.create().texOffs(54, 180).mirror(true).addBox(-1.100F, -1.100F, -4.200F, 2.000F, 2.000F, 5.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(3.800F, 0.800F, -6.200F, 0.4200F, 0.2200F, 0.0000F));
        b_wing_r_forearm.addOrReplaceChild("wf_claw2_r", CubeListBuilder.create().texOffs(193, 180).mirror(true).addBox(-0.900F, -0.900F, -3.600F, 2.000F, 2.000F, 4.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(1.600F, 1.400F, -5.600F, 0.5200F, -0.1200F, 0.0000F));
        b_wing_r_forearm.addOrReplaceChild("wf_mem_r", CubeListBuilder.create().texOffs(133, 38).mirror(true).addBox(-26.000F, -1.500F, 0.000F, 27.000F, 25.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(1.200F, -1.600F, 2.600F, 1.3600F, -0.3400F, -0.1200F));
        PartDefinition b_wing_r_fan = b_wing_r_forearm.addOrReplaceChild("wing_r_fan", CubeListBuilder.create(), PartPose.offset(23.000F, -5.000F, 9.000F));
        b_wing_r_fan.addOrReplaceChild("wfn_spar_r", CubeListBuilder.create().texOffs(1, 69).mirror(true).addBox(-1.500F, -1.300F, -9.500F, 3.000F, 2.500F, 19.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(8.200F, -1.800F, 3.400F, 0.1400F, 1.1200F, 0.0000F));
        b_wing_r_fan.addOrReplaceChild("wfn_scythe_r", CubeListBuilder.create().texOffs(2, 2).mirror(true).addBox(-44.000F, -2.500F, 0.000F, 45.000F, 34.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.025F)), PartPose.offsetAndRotation(1.000F, -2.400F, 2.000F, 1.3800F, -0.4400F, -0.0800F));
        PartDefinition b_saddle = b_torso.addOrReplaceChild("saddle", CubeListBuilder.create(), PartPose.offset(0.000F, -6.500F, -1.500F));
        b_saddle.addOrReplaceChild("sd_seat", CubeListBuilder.create().texOffs(175, 133).addBox(-6.200F, -1.800F, -5.600F, 12.500F, 3.000F, 11.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -0.400F, 0.000F, 0.1600F, 0.0000F, 0.0000F));
        b_saddle.addOrReplaceChild("sd_pommel", CubeListBuilder.create().texOffs(114, 180).addBox(-4.400F, -3.600F, -1.600F, 9.000F, 3.500F, 3.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -1.800F, -4.800F, 0.3500F, 0.0000F, 0.0000F));
        b_saddle.addOrReplaceChild("sd_cantle", CubeListBuilder.create().texOffs(85, 180).addBox(-5.200F, -3.800F, -1.600F, 10.500F, 4.000F, 3.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -1.400F, 4.800F, -0.2800F, 0.0000F, 0.0000F));
        PartDefinition b_leg_l_thigh = b_pelvis.addOrReplaceChild("leg_l_thigh", CubeListBuilder.create(), PartPose.offset(-8.800F, 0.000F, -1.000F));
        b_leg_l_thigh.addOrReplaceChild("leg_l_thigh_core", CubeListBuilder.create().texOffs(187, 69).addBox(-3.800F, -2.600F, -4.200F, 7.500F, 11.000F, 8.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-0.400F, 3.000F, -1.400F, -0.4400F, 0.0000F, 0.1000F));
        PartDefinition b_leg_l_shin = b_leg_l_thigh.addOrReplaceChild("leg_l_shin", CubeListBuilder.create(), PartPose.offset(-1.200F, 7.500F, -4.500F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_knee", CubeListBuilder.create().texOffs(201, 166).addBox(-3.000F, -2.400F, -3.400F, 6.000F, 5.000F, 5.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, 0.000F, -1.600F, 0.2400F, 0.0000F, 0.0000F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_core", CubeListBuilder.create().texOffs(221, 93).addBox(-2.600F, -1.400F, -3.000F, 5.000F, 10.500F, 6.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 3.800F, 2.800F, 0.6800F, 0.0000F, 0.0000F));
        PartDefinition b_leg_l_meta = b_leg_l_shin.addOrReplaceChild("leg_l_meta", CubeListBuilder.create(), PartPose.offset(0.200F, 7.500F, 8.000F));
        b_leg_l_meta.addOrReplaceChild("leg_l_meta_core", CubeListBuilder.create().texOffs(31, 150).addBox(-2.000F, -1.200F, -2.200F, 4.000F, 9.500F, 4.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, 3.400F, -2.400F, -0.5800F, 0.0000F, 0.0000F));
        PartDefinition b_leg_l_talon = b_leg_l_meta.addOrReplaceChild("leg_l_talon", CubeListBuilder.create(), PartPose.offset(0.300F, 6.800F, -6.000F));
        b_leg_l_talon.addOrReplaceChild("leg_l_talon_pad", CubeListBuilder.create().texOffs(140, 180).addBox(-2.600F, -1.000F, -2.200F, 5.000F, 2.000F, 5.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, 0.200F, -0.800F, 0.0600F, 0.0000F, 0.0000F));
        b_leg_l_talon.addOrReplaceChild("leg_l_talon_toe_c", CubeListBuilder.create().texOffs(162, 180).addBox(-1.100F, -0.900F, -4.600F, 2.000F, 2.000F, 5.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 0.400F, -2.400F, 0.0800F, 0.0000F, 0.0000F));
        b_leg_l_talon.addOrReplaceChild("leg_l_talon_claw_c", CubeListBuilder.create().texOffs(42, 191).addBox(-0.800F, -0.800F, -3.000F, 1.500F, 2.000F, 3.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 0.600F, -6.800F, 0.3400F, 0.0000F, 0.0000F));
        b_leg_l_talon.addOrReplaceChild("leg_l_talon_toe_l", CubeListBuilder.create().texOffs(1, 191).addBox(-0.950F, -0.850F, -4.000F, 2.000F, 1.500F, 4.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(-2.200F, 0.400F, -1.800F, 0.0800F, 0.4200F, 0.0000F));
        b_leg_l_talon.addOrReplaceChild("leg_l_talon_claw_l", CubeListBuilder.create().texOffs(53, 191).addBox(-0.700F, -0.750F, -2.600F, 1.500F, 1.500F, 3.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-3.800F, 0.600F, -5.200F, 0.3400F, 0.4200F, 0.0000F));
        b_leg_l_talon.addOrReplaceChild("leg_l_talon_toe_r", CubeListBuilder.create().texOffs(1, 191).addBox(-0.950F, -0.850F, -4.000F, 2.000F, 1.500F, 4.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(2.200F, 0.400F, -1.800F, 0.0800F, -0.4200F, 0.0000F));
        b_leg_l_talon.addOrReplaceChild("leg_l_talon_claw_r", CubeListBuilder.create().texOffs(53, 191).addBox(-0.700F, -0.750F, -2.600F, 1.500F, 1.500F, 3.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(3.800F, 0.600F, -5.200F, 0.3400F, -0.4200F, 0.0000F));
        b_leg_l_talon.addOrReplaceChild("leg_l_talon_heel", CubeListBuilder.create().texOffs(29, 191).addBox(-0.900F, -0.800F, 0.000F, 2.000F, 1.500F, 3.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, 0.500F, 1.600F, -0.2200F, 0.0000F, 0.0000F));
        PartDefinition b_leg_r_thigh = b_pelvis.addOrReplaceChild("leg_r_thigh", CubeListBuilder.create(), PartPose.offset(8.800F, 0.000F, -1.000F));
        b_leg_r_thigh.addOrReplaceChild("leg_r_thigh_core", CubeListBuilder.create().texOffs(187, 69).mirror(true).addBox(-3.800F, -2.600F, -4.200F, 7.500F, 11.000F, 8.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.400F, 3.000F, -1.400F, -0.4400F, 0.0000F, -0.1000F));
        PartDefinition b_leg_r_shin = b_leg_r_thigh.addOrReplaceChild("leg_r_shin", CubeListBuilder.create(), PartPose.offset(1.200F, 7.500F, -4.500F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_knee", CubeListBuilder.create().texOffs(201, 166).mirror(true).addBox(-3.000F, -2.400F, -3.400F, 6.000F, 5.000F, 5.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, 0.000F, -1.600F, 0.2400F, 0.0000F, 0.0000F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_core", CubeListBuilder.create().texOffs(221, 93).mirror(true).addBox(-2.600F, -1.400F, -3.000F, 5.000F, 10.500F, 6.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 3.800F, 2.800F, 0.6800F, 0.0000F, 0.0000F));
        PartDefinition b_leg_r_meta = b_leg_r_shin.addOrReplaceChild("leg_r_meta", CubeListBuilder.create(), PartPose.offset(-0.200F, 7.500F, 8.000F));
        b_leg_r_meta.addOrReplaceChild("leg_r_meta_core", CubeListBuilder.create().texOffs(31, 150).mirror(true).addBox(-2.000F, -1.200F, -2.200F, 4.000F, 9.500F, 4.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, 3.400F, -2.400F, -0.5800F, 0.0000F, 0.0000F));
        PartDefinition b_leg_r_talon = b_leg_r_meta.addOrReplaceChild("leg_r_talon", CubeListBuilder.create(), PartPose.offset(-0.300F, 6.800F, -6.000F));
        b_leg_r_talon.addOrReplaceChild("leg_r_talon_pad", CubeListBuilder.create().texOffs(140, 180).mirror(true).addBox(-2.600F, -1.000F, -2.200F, 5.000F, 2.000F, 5.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, 0.200F, -0.800F, 0.0600F, 0.0000F, 0.0000F));
        b_leg_r_talon.addOrReplaceChild("leg_r_talon_toe_c", CubeListBuilder.create().texOffs(162, 180).mirror(true).addBox(-1.100F, -0.900F, -4.600F, 2.000F, 2.000F, 5.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 0.400F, -2.400F, 0.0800F, 0.0000F, 0.0000F));
        b_leg_r_talon.addOrReplaceChild("leg_r_talon_claw_c", CubeListBuilder.create().texOffs(42, 191).mirror(true).addBox(-0.800F, -0.800F, -3.000F, 1.500F, 2.000F, 3.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 0.600F, -6.800F, 0.3400F, 0.0000F, 0.0000F));
        b_leg_r_talon.addOrReplaceChild("leg_r_talon_toe_l", CubeListBuilder.create().texOffs(1, 191).mirror(true).addBox(-0.950F, -0.850F, -4.000F, 2.000F, 1.500F, 4.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(-2.200F, 0.400F, -1.800F, 0.0800F, 0.4200F, 0.0000F));
        b_leg_r_talon.addOrReplaceChild("leg_r_talon_claw_l", CubeListBuilder.create().texOffs(53, 191).mirror(true).addBox(-0.700F, -0.750F, -2.600F, 1.500F, 1.500F, 3.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(-3.800F, 0.600F, -5.200F, 0.3400F, 0.4200F, 0.0000F));
        b_leg_r_talon.addOrReplaceChild("leg_r_talon_toe_r", CubeListBuilder.create().texOffs(1, 191).mirror(true).addBox(-0.950F, -0.850F, -4.000F, 2.000F, 1.500F, 4.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(2.200F, 0.400F, -1.800F, 0.0800F, -0.4200F, 0.0000F));
        b_leg_r_talon.addOrReplaceChild("leg_r_talon_claw_r", CubeListBuilder.create().texOffs(53, 191).mirror(true).addBox(-0.700F, -0.750F, -2.600F, 1.500F, 1.500F, 3.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(3.800F, 0.600F, -5.200F, 0.3400F, -0.4200F, 0.0000F));
        b_leg_r_talon.addOrReplaceChild("leg_r_talon_heel", CubeListBuilder.create().texOffs(29, 191).mirror(true).addBox(-0.900F, -0.800F, 0.000F, 2.000F, 1.500F, 3.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, 0.500F, 1.600F, -0.2200F, 0.0000F, 0.0000F));
        PartDefinition b_tail_1 = b_pelvis.addOrReplaceChild("tail_1", CubeListBuilder.create(), PartPose.offset(0.000F, 0.500F, 6.000F));
        b_tail_1.addOrReplaceChild("tail_1_top", CubeListBuilder.create().texOffs(1, 93).addBox(-4.800F, -3.800F, -6.750F, 9.500F, 5.500F, 13.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, 0.800F, 5.800F, -0.1400F, 0.0000F, 0.0000F));
        b_tail_1.addOrReplaceChild("tail_1_bot", CubeListBuilder.create().texOffs(68, 114).addBox(-3.840F, 0.000F, -6.480F, 7.500F, 3.000F, 13.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 2.016F, 5.800F, -0.1400F, 0.0000F, 0.0000F));
        PartDefinition b_tail_2 = b_tail_1.addOrReplaceChild("tail_2", CubeListBuilder.create(), PartPose.offset(0.000F, 2.000F, 12.000F));
        b_tail_2.addOrReplaceChild("tail_2_top", CubeListBuilder.create().texOffs(49, 93).addBox(-3.800F, -3.100F, -6.750F, 7.500F, 4.500F, 13.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, 0.600F, 6.000F, -0.0600F, 0.0000F, 0.0000F));
        b_tail_2.addOrReplaceChild("tail_2_bot", CubeListBuilder.create().texOffs(111, 114).addBox(-3.040F, 0.000F, -6.480F, 6.000F, 2.500F, 13.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 1.592F, 6.000F, -0.0600F, 0.0000F, 0.0000F));
        PartDefinition b_tail_3 = b_tail_2.addOrReplaceChild("tail_3", CubeListBuilder.create(), PartPose.offset(0.000F, 1.000F, 12.500F));
        b_tail_3.addOrReplaceChild("tail_3_top", CubeListBuilder.create().texOffs(143, 93).addBox(-2.900F, -2.400F, -6.750F, 6.000F, 3.500F, 13.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -0.200F, 6.200F, 0.0800F, 0.0000F, 0.0000F));
        b_tail_3.addOrReplaceChild("tail_3_bot", CubeListBuilder.create().texOffs(1, 133).addBox(-2.320F, 0.000F, -6.480F, 4.500F, 2.000F, 13.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 0.568F, 6.200F, 0.0800F, 0.0000F, 0.0000F));
        PartDefinition b_tail_4 = b_tail_3.addOrReplaceChild("tail_4", CubeListBuilder.create(), PartPose.offset(0.000F, -1.000F, 13.000F));
        b_tail_4.addOrReplaceChild("tail_4_top", CubeListBuilder.create().texOffs(189, 114).addBox(-2.100F, -1.800F, -6.750F, 4.000F, 2.500F, 13.500F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -0.800F, 6.200F, 0.1800F, 0.0000F, 0.0000F));
        b_tail_4.addOrReplaceChild("tail_4_bot", CubeListBuilder.create().texOffs(74, 133).addBox(-1.680F, 0.000F, -6.480F, 3.500F, 1.500F, 13.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -0.224F, 6.200F, 0.1800F, 0.0000F, 0.0000F));
        PartDefinition b_tail_5 = b_tail_4.addOrReplaceChild("tail_5", CubeListBuilder.create(), PartPose.offset(0.000F, -2.500F, 12.500F));
        b_tail_5.addOrReplaceChild("tail_5_top", CubeListBuilder.create().texOffs(142, 133).addBox(-1.300F, -1.200F, -6.500F, 2.500F, 1.500F, 13.000F, new CubeDeformation(inflate)), PartPose.offsetAndRotation(0.000F, -1.200F, 5.800F, 0.2400F, 0.0000F, 0.0000F));
        b_tail_5.addOrReplaceChild("tail_5_bot", CubeListBuilder.create().texOffs(224, 133).addBox(-1.040F, 0.000F, -6.240F, 2.000F, 1.000F, 12.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -0.816F, 5.800F, 0.2400F, 0.0000F, 0.0000F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
