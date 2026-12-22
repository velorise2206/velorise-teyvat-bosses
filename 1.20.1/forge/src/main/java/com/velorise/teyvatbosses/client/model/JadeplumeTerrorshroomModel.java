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
 * Jadeplume Terrorshroom v3.1 (27-bone model, clean 2-cube hooked raptor beak,
 * flush emerald hex visor, painted skull eyes, dual-sided alpha-cutout peacock tail fan,
 * 3-tier ruffled collar, and 512x512 HD cel-shaded atlas).
 */
public class JadeplumeTerrorshroomModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("jadeplume_terrorshroom"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE =
            new ModelLayerLocation(TeyvatBossesConstants.id("jadeplume_terrorshroom"), "emissive");

    public static final String[] ALL_BONES = { "root", "pelvis", "torso", "chest", "neck_1", "neck_2", "head", "jaw", "crest_cap", "wing_l_base", "wing_r_base", "tail_fan_root", "feather_c", "feather_l1", "feather_r1", "feather_l2", "feather_r2", "feather_l3", "feather_r3", "web_l2", "web_r2", "leg_l_thigh", "leg_l_shin", "leg_l_foot", "leg_r_thigh", "leg_r_shin", "leg_r_foot" };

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
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.08F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.000F, 24.000F, 0.000F));
        PartDefinition b_pelvis = b_root.addOrReplaceChild("pelvis", CubeListBuilder.create(), PartPose.offset(0.000F, -24.500F, 1.000F));
        b_pelvis.addOrReplaceChild("p_core", CubeListBuilder.create().texOffs(140, 28).addBox(-5.800F, -3.500F, -4.500F, 11.600F, 7.600F, 9.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.500F, 0.000F, 0.1000F, 0.0000F, 0.0000F));
        b_pelvis.addOrReplaceChild("p_rump", CubeListBuilder.create().texOffs(147, 50).addBox(-5.000F, -3.800F, -2.500F, 10.000F, 7.200F, 6.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.500F, 5.200F, -0.2200F, 0.0000F, 0.0000F));
        b_pelvis.addOrReplaceChild("p_belly", CubeListBuilder.create().texOffs(86, 68).addBox(-4.600F, -1.600F, -4.200F, 9.200F, 3.600F, 8.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 3.800F, -0.400F, 0.1800F, 0.0000F, 0.0000F));
        b_pelvis.addOrReplaceChild("p_hip_l", CubeListBuilder.create().texOffs(120, 50).addBox(-1.800F, -3.000F, -4.200F, 3.600F, 6.200F, 8.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.000F, 0.000F, 0.200F, 0.0500F, 0.0000F, 0.1600F));
        b_pelvis.addOrReplaceChild("p_thorn_l1", CubeListBuilder.create().texOffs(164, 97).addBox(-0.800F, -1.400F, -0.800F, 1.600F, 2.800F, 1.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.800F, -0.800F, -1.600F, 0.2500F, 0.0000F, 0.9500F));
        b_pelvis.addOrReplaceChild("p_thorn_l2", CubeListBuilder.create().texOffs(164, 97).addBox(-0.700F, -1.200F, -0.700F, 1.400F, 2.400F, 1.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.600F, -1.800F, 1.800F, -0.2000F, 0.0000F, 1.0200F));
        b_pelvis.addOrReplaceChild("p_hip_r", CubeListBuilder.create().texOffs(120, 50).mirror().addBox(-1.800F, -3.000F, -4.200F, 3.600F, 6.200F, 8.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(6.000F, 0.000F, 0.200F, 0.0500F, 0.0000F, -0.1600F));
        b_pelvis.addOrReplaceChild("p_thorn_r1", CubeListBuilder.create().texOffs(164, 97).addBox(-0.800F, -1.400F, -0.800F, 1.600F, 2.800F, 1.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(7.800F, -0.800F, -1.600F, 0.2500F, 0.0000F, -0.9500F));
        b_pelvis.addOrReplaceChild("p_thorn_r2", CubeListBuilder.create().texOffs(164, 97).addBox(-0.700F, -1.200F, -0.700F, 1.400F, 2.400F, 1.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(7.600F, -1.800F, 1.800F, -0.2000F, 0.0000F, -1.0200F));
        PartDefinition b_torso = b_pelvis.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offset(0.000F, -1.500F, 0.500F));
        b_torso.addOrReplaceChild("t_core", CubeListBuilder.create().texOffs(1, 1).addBox(-6.200F, -5.200F, -7.200F, 12.400F, 10.200F, 14.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.800F, -0.800F, 0.1000F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_keel", CubeListBuilder.create().texOffs(53, 28).addBox(-5.000F, -3.000F, -6.500F, 10.000F, 5.800F, 13.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 3.400F, -2.000F, 0.2000F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_saddle", CubeListBuilder.create().texOffs(1, 50).addBox(-5.200F, -1.800F, -6.200F, 10.400F, 3.600F, 12.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -8.800F, -0.400F, 0.0800F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_tail_collar", CubeListBuilder.create().texOffs(21, 83).addBox(-5.800F, -3.200F, -2.400F, 11.600F, 6.400F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -4.600F, 6.800F, -0.2400F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_flank_l", CubeListBuilder.create().texOffs(181, 1).addBox(-1.800F, -4.000F, -6.200F, 3.600F, 8.000F, 12.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.400F, -1.800F, -1.000F, 0.1000F, 0.0000F, 0.1400F));
        b_torso.addOrReplaceChild("t_leaf_l1", CubeListBuilder.create().texOffs(36, 97).addBox(-3.000F, -8.000F, 0.000F, 6.000F, 8.000F, 0.000F), PartPose.offsetAndRotation(-5.000F, -6.600F, -2.500F, -0.9500F, -0.4200F, 0.3500F));
        b_torso.addOrReplaceChild("t_leaf_l2", CubeListBuilder.create().texOffs(96, 97).addBox(-2.800F, -7.000F, 0.000F, 5.600F, 7.000F, 0.000F), PartPose.offsetAndRotation(-4.400F, -7.200F, 2.200F, -1.1200F, -0.3200F, 0.2800F));
        b_torso.addOrReplaceChild("t_flank_r", CubeListBuilder.create().texOffs(181, 1).mirror().addBox(-1.800F, -4.000F, -6.200F, 3.600F, 8.000F, 12.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(6.400F, -1.800F, -1.000F, 0.1000F, 0.0000F, -0.1400F));
        b_torso.addOrReplaceChild("t_leaf_r1", CubeListBuilder.create().texOffs(36, 97).mirror().addBox(-3.000F, -8.000F, 0.000F, 6.000F, 8.000F, 0.000F), PartPose.offsetAndRotation(5.000F, -6.600F, -2.500F, -0.9500F, 0.4200F, -0.3500F));
        b_torso.addOrReplaceChild("t_leaf_r2", CubeListBuilder.create().texOffs(96, 97).mirror().addBox(-2.800F, -7.000F, 0.000F, 5.600F, 7.000F, 0.000F), PartPose.offsetAndRotation(4.400F, -7.200F, 2.200F, -1.1200F, 0.3200F, -0.2800F));
        b_torso.addOrReplaceChild("t_mantle_c", CubeListBuilder.create().texOffs(194, 83).addBox(-5.500F, -9.000F, 0.000F, 11.000F, 9.000F, 0.000F), PartPose.offsetAndRotation(0.000F, -6.200F, 8.200F, -0.3800F, 0.0000F, 0.0000F));
        PartDefinition b_chest = b_torso.addOrReplaceChild("chest", CubeListBuilder.create(), PartPose.offset(0.000F, -3.000F, -6.500F));
        b_chest.addOrReplaceChild("ch_core", CubeListBuilder.create().texOffs(136, 1).addBox(-5.800F, -5.600F, -5.000F, 11.600F, 11.200F, 10.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.600F, -2.000F, 0.2400F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_breast", CubeListBuilder.create().texOffs(182, 50).addBox(-4.600F, -4.800F, -2.400F, 9.200F, 9.600F, 4.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.400F, -6.800F, 0.3200F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_keel", CubeListBuilder.create().texOffs(162, 68).addBox(-3.800F, -2.400F, -3.800F, 7.600F, 4.800F, 7.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 3.800F, -4.200F, 0.4800F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_shld_cap", CubeListBuilder.create().texOffs(125, 68).addBox(-5.000F, -2.200F, -3.800F, 10.000F, 4.400F, 7.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -6.200F, -3.600F, 0.3000F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_side_l", CubeListBuilder.create().texOffs(100, 28).addBox(-1.800F, -4.600F, -4.200F, 3.600F, 9.200F, 8.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.800F, -1.400F, -2.200F, 0.2400F, 0.2400F, 0.1400F));
        b_chest.addOrReplaceChild("ch_side_r", CubeListBuilder.create().texOffs(100, 28).mirror().addBox(-1.800F, -4.600F, -4.200F, 3.600F, 9.200F, 8.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(5.800F, -1.400F, -2.200F, 0.2400F, -0.2400F, -0.1400F));
        PartDefinition b_neck_1 = b_chest.addOrReplaceChild("neck_1", CubeListBuilder.create(), PartPose.offset(0.000F, -5.000F, -7.500F));
        b_neck_1.addOrReplaceChild("n1_core", CubeListBuilder.create().texOffs(50, 50).addBox(-3.600F, -7.800F, -3.200F, 7.200F, 9.200F, 6.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.600F, -0.500F, 0.2000F, 0.0000F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_back", CubeListBuilder.create().texOffs(222, 68).addBox(-2.800F, -7.400F, -1.600F, 5.600F, 8.400F, 3.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.800F, 2.800F, 0.1800F, 0.0000F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff_0", CubeListBuilder.create().texOffs(27, 97).addBox(-4.000F, 0.000F, 0.000F, 8.000F, 7.200F, 0.000F), PartPose.offsetAndRotation(0.000F, -2.600F, -3.700F, 1.0800F, 0.0000F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff_1", CubeListBuilder.create().texOffs(27, 97).addBox(-4.000F, 0.000F, 0.000F, 8.000F, 7.200F, 0.000F), PartPose.offsetAndRotation(3.291F, -2.600F, -2.100F, 1.0800F, 1.0472F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff_2", CubeListBuilder.create().texOffs(27, 97).addBox(-4.000F, 0.000F, 0.000F, 8.000F, 7.200F, 0.000F), PartPose.offsetAndRotation(3.291F, -2.600F, 1.100F, 1.0800F, 2.0944F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff_3", CubeListBuilder.create().texOffs(27, 97).addBox(-4.000F, 0.000F, 0.000F, 8.000F, 7.200F, 0.000F), PartPose.offsetAndRotation(0.000F, -2.600F, 2.700F, 1.0800F, 3.1416F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff_4", CubeListBuilder.create().texOffs(27, 97).addBox(-4.000F, 0.000F, 0.000F, 8.000F, 7.200F, 0.000F), PartPose.offsetAndRotation(-3.291F, -2.600F, 1.100F, 1.0800F, 4.1888F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff_5", CubeListBuilder.create().texOffs(27, 97).addBox(-4.000F, 0.000F, 0.000F, 8.000F, 7.200F, 0.000F), PartPose.offsetAndRotation(-3.291F, -2.600F, -2.100F, 1.0800F, 5.2360F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff2_0", CubeListBuilder.create().texOffs(156, 97).addBox(-3.200F, 0.000F, 0.000F, 6.400F, 6.000F, 0.000F), PartPose.offsetAndRotation(1.540F, -6.200F, -3.543F, 1.0200F, 0.5200F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff2_1", CubeListBuilder.create().texOffs(156, 97).addBox(-3.200F, 0.000F, 0.000F, 6.400F, 6.000F, 0.000F), PartPose.offsetAndRotation(3.100F, -6.200F, -1.210F, 1.0200F, 1.5672F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff2_2", CubeListBuilder.create().texOffs(156, 97).addBox(-3.200F, 0.000F, 0.000F, 6.400F, 6.000F, 0.000F), PartPose.offsetAndRotation(1.560F, -6.200F, 1.133F, 1.0200F, 2.6144F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff2_3", CubeListBuilder.create().texOffs(156, 97).addBox(-3.200F, 0.000F, 0.000F, 6.400F, 6.000F, 0.000F), PartPose.offsetAndRotation(-1.540F, -6.200F, 1.143F, 1.0200F, 3.6616F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff2_4", CubeListBuilder.create().texOffs(156, 97).addBox(-3.200F, 0.000F, 0.000F, 6.400F, 6.000F, 0.000F), PartPose.offsetAndRotation(-3.100F, -6.200F, -1.190F, 1.0200F, 4.7088F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff2_5", CubeListBuilder.create().texOffs(156, 97).addBox(-3.200F, 0.000F, 0.000F, 6.400F, 6.000F, 0.000F), PartPose.offsetAndRotation(-1.560F, -6.200F, -3.533F, 1.0200F, 5.7560F, 0.0000F));
        PartDefinition b_neck_2 = b_neck_1.addOrReplaceChild("neck_2", CubeListBuilder.create(), PartPose.offset(0.000F, -7.500F, -1.500F));
        b_neck_2.addOrReplaceChild("n2_core", CubeListBuilder.create().texOffs(63, 68).addBox(-2.800F, -7.000F, -2.500F, 5.600F, 8.200F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.500F, -0.200F, 0.0800F, 0.0000F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_0", CubeListBuilder.create().texOffs(182, 97).addBox(-2.700F, 0.000F, 0.000F, 5.400F, 5.000F, 0.000F), PartPose.offsetAndRotation(0.000F, -2.800F, -2.600F, 0.9800F, 0.0000F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_1", CubeListBuilder.create().texOffs(182, 97).addBox(-2.700F, 0.000F, 0.000F, 5.400F, 5.000F, 0.000F), PartPose.offsetAndRotation(2.378F, -2.800F, -1.080F, 0.9800F, 1.2566F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_2", CubeListBuilder.create().texOffs(182, 97).addBox(-2.700F, 0.000F, 0.000F, 5.400F, 5.000F, 0.000F), PartPose.offsetAndRotation(1.469F, -2.800F, 1.380F, 0.9800F, 2.5133F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_3", CubeListBuilder.create().texOffs(182, 97).addBox(-2.700F, 0.000F, 0.000F, 5.400F, 5.000F, 0.000F), PartPose.offsetAndRotation(-1.469F, -2.800F, 1.380F, 0.9800F, 3.7699F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_4", CubeListBuilder.create().texOffs(182, 97).addBox(-2.700F, 0.000F, 0.000F, 5.400F, 5.000F, 0.000F), PartPose.offsetAndRotation(-2.378F, -2.800F, -1.080F, 0.9800F, 5.0265F, 0.0000F));
        PartDefinition b_head = b_neck_2.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.000F, -6.500F, -0.500F));
        b_head.addOrReplaceChild("h_skull", CubeListBuilder.create().texOffs(56, 83).addBox(-3.000F, -2.500F, -3.200F, 6.000F, 5.000F, 6.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.350F, -0.600F, 0.0000F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_visor_plate", CubeListBuilder.create().texOffs(206, 83).addBox(-2.500F, -0.800F, -3.200F, 5.000F, 1.500F, 6.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -2.350F, -1.450F, 0.0800F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_beak_upper", CubeListBuilder.create().texOffs(62, 97).addBox(-1.400F, -0.900F, -4.600F, 2.800F, 1.800F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.000F, -3.100F, 0.0700F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_beak_hook", CubeListBuilder.create().texOffs(173, 97).addBox(-0.900F, -0.100F, -1.500F, 1.800F, 2.400F, 1.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.920F, -6.950F, 0.0600F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_whisk_l", CubeListBuilder.create().texOffs(81, 50).addBox(-2.600F, 0.000F, 0.000F, 6.200F, 16.500F, 0.000F), PartPose.offsetAndRotation(-3.150F, 0.100F, -1.900F, -0.1000F, 0.2800F, -0.1800F));
        b_head.addOrReplaceChild("h_whisk_r", CubeListBuilder.create().texOffs(81, 50).mirror().addBox(-2.600F, 0.000F, 0.000F, 6.200F, 16.500F, 0.000F), PartPose.offsetAndRotation(3.150F, 0.100F, -1.900F, -0.1000F, -0.2800F, 0.1800F));
        PartDefinition b_jaw = b_head.addOrReplaceChild("jaw", CubeListBuilder.create(), PartPose.offset(0.000F, 1.500F, -2.000F));
        b_jaw.addOrReplaceChild("j_lower", CubeListBuilder.create().texOffs(79, 97).addBox(-1.100F, -0.500F, -4.200F, 2.200F, 1.200F, 4.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.250F, -1.550F, 0.0400F, 0.0000F, 0.0000F));
        PartDefinition b_crest_cap = b_head.addOrReplaceChild("crest_cap", CubeListBuilder.create(), PartPose.offset(0.000F, -3.000F, 0.500F));
        b_crest_cap.addOrReplaceChild("cr_core", CubeListBuilder.create().texOffs(1, 97).addBox(-1.800F, -3.600F, -1.400F, 3.600F, 4.400F, 2.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.200F, 0.200F, -0.3800F, 0.0000F, 0.0000F));
        b_crest_cap.addOrReplaceChild("cr_blade_f", CubeListBuilder.create().texOffs(227, 28).addBox(-5.800F, -16.800F, -0.220F, 11.600F, 17.200F, 0.000F), PartPose.offsetAndRotation(0.000F, -1.600F, 0.800F, -0.4200F, 0.0000F, 0.0000F));
        b_crest_cap.addOrReplaceChild("cr_blade_b", CubeListBuilder.create().texOffs(240, 28).addBox(-5.800F, -16.800F, 0.240F, 11.600F, 17.200F, 0.000F), PartPose.offsetAndRotation(0.000F, -1.600F, 0.800F, -0.4200F, 0.0000F, 0.0000F));
        b_crest_cap.addOrReplaceChild("cr_pet_lf", CubeListBuilder.create().texOffs(1, 83).addBox(-4.200F, -12.800F, -0.180F, 8.400F, 13.000F, 0.000F), PartPose.offsetAndRotation(-3.000F, -1.200F, 1.200F, -0.4800F, 0.4200F, -0.3400F));
        b_crest_cap.addOrReplaceChild("cr_pet_lb", CubeListBuilder.create().texOffs(11, 83).addBox(-4.200F, -12.800F, 0.220F, 8.400F, 13.000F, 0.000F), PartPose.offsetAndRotation(-3.000F, -1.200F, 1.200F, -0.4800F, 0.4200F, -0.3400F));
        b_crest_cap.addOrReplaceChild("cr_ant_l", CubeListBuilder.create().texOffs(243, 68).addBox(-1.100F, -11.400F, 0.000F, 9.400F, 12.200F, 0.000F), PartPose.offsetAndRotation(-1.450F, -1.400F, 0.850F, -0.1800F, -1.2400F, -0.1200F));
        b_crest_cap.addOrReplaceChild("cr_pet_rf", CubeListBuilder.create().texOffs(1, 83).mirror().addBox(-4.200F, -12.800F, -0.180F, 8.400F, 13.000F, 0.000F), PartPose.offsetAndRotation(3.000F, -1.200F, 1.200F, -0.4800F, -0.4200F, 0.3400F));
        b_crest_cap.addOrReplaceChild("cr_pet_rb", CubeListBuilder.create().texOffs(11, 83).mirror().addBox(-4.200F, -12.800F, 0.220F, 8.400F, 13.000F, 0.000F), PartPose.offsetAndRotation(3.000F, -1.200F, 1.200F, -0.4800F, -0.4200F, 0.3400F));
        b_crest_cap.addOrReplaceChild("cr_ant_r", CubeListBuilder.create().texOffs(243, 68).mirror().addBox(-1.100F, -11.400F, 0.000F, 9.400F, 12.200F, 0.000F), PartPose.offsetAndRotation(1.450F, -1.400F, 0.850F, -0.1800F, 1.2400F, 0.1200F));
        PartDefinition b_wing_l_base = b_chest.addOrReplaceChild("wing_l_base", CubeListBuilder.create(), PartPose.offset(-7.600F, 0.000F, -4.500F));
        b_wing_l_base.addOrReplaceChild("w_root_l", CubeListBuilder.create().texOffs(36, 68).addBox(-1.600F, -2.200F, -1.600F, 3.200F, 4.400F, 8.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 0.000F, 2.600F, -0.1600F, -0.4200F, 0.2200F));
        b_wing_l_base.addOrReplaceChild("w_frond_l", CubeListBuilder.create().texOffs(131, 83).addBox(-1.000F, -7.000F, 0.000F, 14.000F, 10.000F, 0.000F), PartPose.offsetAndRotation(-1.800F, -0.400F, 2.200F, 0.1200F, 1.0800F, -0.1800F));
        b_wing_l_base.addOrReplaceChild("w_frond2_l", CubeListBuilder.create().texOffs(16, 97).addBox(-1.000F, -6.000F, 0.000F, 10.000F, 8.000F, 0.000F), PartPose.offsetAndRotation(-1.200F, -2.600F, 4.000F, 0.2400F, 1.2200F, -0.3000F));
        PartDefinition b_wing_r_base = b_chest.addOrReplaceChild("wing_r_base", CubeListBuilder.create(), PartPose.offset(7.600F, 0.000F, -4.500F));
        b_wing_r_base.addOrReplaceChild("w_root_r", CubeListBuilder.create().texOffs(36, 68).mirror().addBox(-1.600F, -2.200F, -1.600F, 3.200F, 4.400F, 8.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 0.000F, 2.600F, -0.1600F, 0.4200F, -0.2200F));
        b_wing_r_base.addOrReplaceChild("w_frond_r", CubeListBuilder.create().texOffs(131, 83).mirror().addBox(-1.000F, -7.000F, 0.000F, 14.000F, 10.000F, 0.000F), PartPose.offsetAndRotation(1.800F, -0.400F, 2.200F, 0.1200F, -1.0800F, 0.1800F));
        b_wing_r_base.addOrReplaceChild("w_frond2_r", CubeListBuilder.create().texOffs(16, 97).mirror().addBox(-1.000F, -6.000F, 0.000F, 10.000F, 8.000F, 0.000F), PartPose.offsetAndRotation(1.200F, -2.600F, 4.000F, 0.2400F, -1.2200F, 0.3000F));
        PartDefinition b_tail_fan_root = b_torso.addOrReplaceChild("tail_fan_root", CubeListBuilder.create(), PartPose.offset(0.000F, -3.000F, 9.000F));
        b_tail_fan_root.addOrReplaceChild("tf_hub", CubeListBuilder.create().texOffs(1, 68).addBox(-4.800F, -3.200F, -3.000F, 9.600F, 6.400F, 6.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.200F, 0.200F, -0.2600F, 0.0000F, 0.0000F));
        b_tail_fan_root.addOrReplaceChild("tf_cap", CubeListBuilder.create().texOffs(104, 83).addBox(-3.600F, -2.400F, -2.200F, 7.200F, 4.800F, 4.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.800F, 2.400F, -0.3800F, 0.0000F, 0.0000F));
        PartDefinition b_feather_c = b_tail_fan_root.addOrReplaceChild("feather_c", CubeListBuilder.create(), PartPose.offset(0.000F, -0.500F, 1.000F));
        b_feather_c.addOrReplaceChild("feather_c_sp_0", CubeListBuilder.create().texOffs(127, 28).addBox(-1.728F, -16.960F, -0.500F, 3.456F, 16.960F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.500F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_sp_1", CubeListBuilder.create().texOffs(1, 28).addBox(-1.512F, -18.550F, -0.450F, 3.024F, 18.550F, 1.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -9.943F, 13.785F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_sp_2", CubeListBuilder.create().texOffs(14, 28).addBox(-1.188F, -18.020F, -0.350F, 2.376F, 18.020F, 1.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -26.226F, 21.686F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_th_1", CubeListBuilder.create().texOffs(147, 97).addBox(-0.850F, -1.600F, -0.850F, 1.700F, 3.200F, 1.700F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -20.145F, 14.985F, 0.3500F, 0.7850F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_th_2", CubeListBuilder.create().texOffs(164, 97).addBox(-0.750F, -1.400F, -0.750F, 1.500F, 2.800F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -32.533F, 20.886F, -0.2500F, 0.7850F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_bl_0f", CubeListBuilder.create().texOffs(25, 28).addBox(-6.480F, -18.656F, -0.350F, 12.960F, 19.504F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_bl_0b", CubeListBuilder.create().texOffs(39, 28).addBox(-6.480F, -18.656F, 0.250F, 12.960F, 19.504F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_bl_1f", CubeListBuilder.create().texOffs(216, 1).addBox(-7.290F, -20.034F, -0.350F, 14.580F, 20.776F, 0.000F), PartPose.offsetAndRotation(0.000F, -9.943F, 13.685F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_bl_1b", CubeListBuilder.create().texOffs(232, 1).addBox(-7.290F, -20.034F, 0.250F, 14.580F, 20.776F, 0.000F), PartPose.offsetAndRotation(0.000F, -9.943F, 13.685F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_bl_2f", CubeListBuilder.create().texOffs(106, 1).addBox(-6.750F, -22.525F, -0.300F, 13.500F, 22.525F, 0.000F), PartPose.offsetAndRotation(0.000F, -26.226F, 21.586F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_bl_2b", CubeListBuilder.create().texOffs(121, 1).addBox(-6.750F, -22.525F, 0.250F, 13.500F, 22.525F, 0.000F), PartPose.offsetAndRotation(0.000F, -26.226F, 21.586F, 0.0400F, 0.0000F, 0.0000F));
        PartDefinition b_feather_l1 = b_tail_fan_root.addOrReplaceChild("feather_l1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, 0.1400F, -0.5400F));
        b_feather_l1.addOrReplaceChild("feather_l1_sp_0", CubeListBuilder.create().texOffs(127, 28).addBox(-1.600F, -15.680F, -0.500F, 3.200F, 15.680F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.500F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_sp_1", CubeListBuilder.create().texOffs(1, 28).addBox(-1.400F, -17.150F, -0.450F, 2.800F, 17.150F, 1.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -9.147F, 12.783F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_sp_2", CubeListBuilder.create().texOffs(14, 28).addBox(-1.100F, -16.660F, -0.350F, 2.200F, 16.660F, 1.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -24.163F, 20.087F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_th_1", CubeListBuilder.create().texOffs(147, 97).addBox(-0.850F, -1.600F, -0.850F, 1.700F, 3.200F, 1.700F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -18.579F, 13.983F, 0.3500F, 0.7850F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_th_2", CubeListBuilder.create().texOffs(164, 97).addBox(-0.750F, -1.400F, -0.750F, 1.500F, 2.800F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -29.994F, 19.287F, -0.2500F, 0.7850F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_bl_0f", CubeListBuilder.create().texOffs(25, 28).addBox(-6.000F, -17.248F, -0.350F, 12.000F, 18.032F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_bl_0b", CubeListBuilder.create().texOffs(39, 28).addBox(-6.000F, -17.248F, 0.250F, 12.000F, 18.032F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_bl_1f", CubeListBuilder.create().texOffs(216, 1).addBox(-6.750F, -18.522F, -0.350F, 13.500F, 19.208F, 0.000F), PartPose.offsetAndRotation(0.000F, -9.147F, 12.683F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_bl_1b", CubeListBuilder.create().texOffs(232, 1).addBox(-6.750F, -18.522F, 0.250F, 13.500F, 19.208F, 0.000F), PartPose.offsetAndRotation(0.000F, -9.147F, 12.683F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_bl_2f", CubeListBuilder.create().texOffs(106, 1).addBox(-6.250F, -20.825F, -0.300F, 12.500F, 20.825F, 0.000F), PartPose.offsetAndRotation(0.000F, -24.163F, 19.987F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_bl_2b", CubeListBuilder.create().texOffs(121, 1).addBox(-6.250F, -20.825F, 0.250F, 12.500F, 20.825F, 0.000F), PartPose.offsetAndRotation(0.000F, -24.163F, 19.987F, 0.0400F, 0.0000F, 0.0000F));
        PartDefinition b_feather_r1 = b_tail_fan_root.addOrReplaceChild("feather_r1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, -0.1400F, 0.5400F));
        b_feather_r1.addOrReplaceChild("feather_r1_sp_0", CubeListBuilder.create().texOffs(127, 28).addBox(-1.600F, -15.680F, -0.500F, 3.200F, 15.680F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.500F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_sp_1", CubeListBuilder.create().texOffs(1, 28).addBox(-1.400F, -17.150F, -0.450F, 2.800F, 17.150F, 1.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -9.147F, 12.783F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_sp_2", CubeListBuilder.create().texOffs(14, 28).addBox(-1.100F, -16.660F, -0.350F, 2.200F, 16.660F, 1.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -24.163F, 20.087F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_th_1", CubeListBuilder.create().texOffs(147, 97).addBox(-0.850F, -1.600F, -0.850F, 1.700F, 3.200F, 1.700F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -18.579F, 13.983F, 0.3500F, 0.7850F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_th_2", CubeListBuilder.create().texOffs(164, 97).addBox(-0.750F, -1.400F, -0.750F, 1.500F, 2.800F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -29.994F, 19.287F, -0.2500F, 0.7850F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_bl_0f", CubeListBuilder.create().texOffs(25, 28).mirror().addBox(-6.000F, -17.248F, -0.350F, 12.000F, 18.032F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_bl_0b", CubeListBuilder.create().texOffs(39, 28).mirror().addBox(-6.000F, -17.248F, 0.250F, 12.000F, 18.032F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_bl_1f", CubeListBuilder.create().texOffs(216, 1).mirror().addBox(-6.750F, -18.522F, -0.350F, 13.500F, 19.208F, 0.000F), PartPose.offsetAndRotation(0.000F, -9.147F, 12.683F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_bl_1b", CubeListBuilder.create().texOffs(232, 1).mirror().addBox(-6.750F, -18.522F, 0.250F, 13.500F, 19.208F, 0.000F), PartPose.offsetAndRotation(0.000F, -9.147F, 12.683F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_bl_2f", CubeListBuilder.create().texOffs(106, 1).mirror().addBox(-6.250F, -20.825F, -0.300F, 12.500F, 20.825F, 0.000F), PartPose.offsetAndRotation(0.000F, -24.163F, 19.987F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_bl_2b", CubeListBuilder.create().texOffs(121, 1).mirror().addBox(-6.250F, -20.825F, 0.250F, 12.500F, 20.825F, 0.000F), PartPose.offsetAndRotation(0.000F, -24.163F, 19.987F, 0.0400F, 0.0000F, 0.0000F));
        PartDefinition b_feather_l2 = b_tail_fan_root.addOrReplaceChild("feather_l2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, 0.2600F, -1.1600F));
        b_feather_l2.addOrReplaceChild("feather_l2_sp_0", CubeListBuilder.create().texOffs(127, 28).addBox(-1.440F, -14.080F, -0.500F, 2.880F, 14.080F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.500F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_sp_1", CubeListBuilder.create().texOffs(1, 28).addBox(-1.260F, -15.400F, -0.450F, 2.520F, 15.400F, 1.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -8.152F, 11.529F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_sp_2", CubeListBuilder.create().texOffs(14, 28).addBox(-0.990F, -14.960F, -0.350F, 1.980F, 14.960F, 1.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -21.585F, 18.089F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_th_1", CubeListBuilder.create().texOffs(147, 97).addBox(-0.850F, -1.600F, -0.850F, 1.700F, 3.200F, 1.700F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -16.622F, 12.729F, 0.3500F, 0.7850F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_th_2", CubeListBuilder.create().texOffs(164, 97).addBox(-0.750F, -1.400F, -0.750F, 1.500F, 2.800F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -26.821F, 17.289F, -0.2500F, 0.7850F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_bl_0f", CubeListBuilder.create().texOffs(25, 28).addBox(-5.400F, -15.488F, -0.350F, 10.800F, 16.192F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_bl_0b", CubeListBuilder.create().texOffs(39, 28).addBox(-5.400F, -15.488F, 0.250F, 10.800F, 16.192F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_bl_1f", CubeListBuilder.create().texOffs(216, 1).addBox(-6.075F, -16.632F, -0.350F, 12.150F, 17.248F, 0.000F), PartPose.offsetAndRotation(0.000F, -8.152F, 11.429F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_bl_1b", CubeListBuilder.create().texOffs(232, 1).addBox(-6.075F, -16.632F, 0.250F, 12.150F, 17.248F, 0.000F), PartPose.offsetAndRotation(0.000F, -8.152F, 11.429F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_bl_2f", CubeListBuilder.create().texOffs(106, 1).addBox(-5.625F, -18.700F, -0.300F, 11.250F, 18.700F, 0.000F), PartPose.offsetAndRotation(0.000F, -21.585F, 17.989F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_bl_2b", CubeListBuilder.create().texOffs(121, 1).addBox(-5.625F, -18.700F, 0.250F, 11.250F, 18.700F, 0.000F), PartPose.offsetAndRotation(0.000F, -21.585F, 17.989F, 0.0400F, 0.0000F, 0.0000F));
        PartDefinition b_feather_r2 = b_tail_fan_root.addOrReplaceChild("feather_r2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, -0.2600F, 1.1600F));
        b_feather_r2.addOrReplaceChild("feather_r2_sp_0", CubeListBuilder.create().texOffs(127, 28).addBox(-1.440F, -14.080F, -0.500F, 2.880F, 14.080F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.500F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_sp_1", CubeListBuilder.create().texOffs(1, 28).addBox(-1.260F, -15.400F, -0.450F, 2.520F, 15.400F, 1.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -8.152F, 11.529F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_sp_2", CubeListBuilder.create().texOffs(14, 28).addBox(-0.990F, -14.960F, -0.350F, 1.980F, 14.960F, 1.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -21.585F, 18.089F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_th_1", CubeListBuilder.create().texOffs(147, 97).addBox(-0.850F, -1.600F, -0.850F, 1.700F, 3.200F, 1.700F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -16.622F, 12.729F, 0.3500F, 0.7850F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_th_2", CubeListBuilder.create().texOffs(164, 97).addBox(-0.750F, -1.400F, -0.750F, 1.500F, 2.800F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -26.821F, 17.289F, -0.2500F, 0.7850F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_bl_0f", CubeListBuilder.create().texOffs(25, 28).mirror().addBox(-5.400F, -15.488F, -0.350F, 10.800F, 16.192F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_bl_0b", CubeListBuilder.create().texOffs(39, 28).mirror().addBox(-5.400F, -15.488F, 0.250F, 10.800F, 16.192F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_bl_1f", CubeListBuilder.create().texOffs(216, 1).mirror().addBox(-6.075F, -16.632F, -0.350F, 12.150F, 17.248F, 0.000F), PartPose.offsetAndRotation(0.000F, -8.152F, 11.429F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_bl_1b", CubeListBuilder.create().texOffs(232, 1).mirror().addBox(-6.075F, -16.632F, 0.250F, 12.150F, 17.248F, 0.000F), PartPose.offsetAndRotation(0.000F, -8.152F, 11.429F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_bl_2f", CubeListBuilder.create().texOffs(106, 1).mirror().addBox(-5.625F, -18.700F, -0.300F, 11.250F, 18.700F, 0.000F), PartPose.offsetAndRotation(0.000F, -21.585F, 17.989F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_bl_2b", CubeListBuilder.create().texOffs(121, 1).mirror().addBox(-5.625F, -18.700F, 0.250F, 11.250F, 18.700F, 0.000F), PartPose.offsetAndRotation(0.000F, -21.585F, 17.989F, 0.0400F, 0.0000F, 0.0000F));
        PartDefinition b_feather_l3 = b_tail_fan_root.addOrReplaceChild("feather_l3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, 0.0800F, -0.2700F));
        b_feather_l3.addOrReplaceChild("feather_l3_w0_f", CubeListBuilder.create().texOffs(185, 28).addBox(-9.600F, -17.820F, -0.250F, 19.200F, 17.820F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 1.300F, -0.8000F, 0.0000F, 0.0000F));
        b_feather_l3.addOrReplaceChild("feather_l3_w0_b", CubeListBuilder.create().texOffs(206, 28).addBox(-9.600F, -17.820F, 0.350F, 19.200F, 17.820F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 1.300F, -0.8000F, 0.0000F, 0.0000F));
        b_feather_l3.addOrReplaceChild("feather_l3_w1_f", CubeListBuilder.create().texOffs(58, 1).addBox(-11.200F, -22.680F, -0.250F, 22.400F, 22.680F, 0.000F), PartPose.offsetAndRotation(0.000F, -11.615F, 13.783F, -0.3200F, 0.0000F, 0.0000F));
        b_feather_l3.addOrReplaceChild("feather_l3_w1_b", CubeListBuilder.create().texOffs(82, 1).addBox(-11.200F, -22.680F, 0.350F, 22.400F, 22.680F, 0.000F), PartPose.offsetAndRotation(0.000F, -11.615F, 13.783F, -0.3200F, 0.0000F, 0.0000F));
        PartDefinition b_feather_r3 = b_tail_fan_root.addOrReplaceChild("feather_r3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, -0.0800F, 0.2700F));
        b_feather_r3.addOrReplaceChild("feather_r3_w0_f", CubeListBuilder.create().texOffs(185, 28).mirror().addBox(-9.600F, -17.820F, -0.250F, 19.200F, 17.820F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 1.300F, -0.8000F, 0.0000F, 0.0000F));
        b_feather_r3.addOrReplaceChild("feather_r3_w0_b", CubeListBuilder.create().texOffs(206, 28).mirror().addBox(-9.600F, -17.820F, 0.350F, 19.200F, 17.820F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 1.300F, -0.8000F, 0.0000F, 0.0000F));
        b_feather_r3.addOrReplaceChild("feather_r3_w1_f", CubeListBuilder.create().texOffs(58, 1).mirror().addBox(-11.200F, -22.680F, -0.250F, 22.400F, 22.680F, 0.000F), PartPose.offsetAndRotation(0.000F, -11.615F, 13.783F, -0.3200F, 0.0000F, 0.0000F));
        b_feather_r3.addOrReplaceChild("feather_r3_w1_b", CubeListBuilder.create().texOffs(82, 1).mirror().addBox(-11.200F, -22.680F, 0.350F, 22.400F, 22.680F, 0.000F), PartPose.offsetAndRotation(0.000F, -11.615F, 13.783F, -0.3200F, 0.0000F, 0.0000F));
        PartDefinition b_web_l2 = b_tail_fan_root.addOrReplaceChild("web_l2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, 0.2000F, -0.8400F));
        b_web_l2.addOrReplaceChild("web_l2_w0_f", CubeListBuilder.create().texOffs(185, 28).addBox(-8.700F, -16.170F, -0.250F, 17.400F, 16.170F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 1.300F, -0.8000F, 0.0000F, 0.0000F));
        b_web_l2.addOrReplaceChild("web_l2_w0_b", CubeListBuilder.create().texOffs(206, 28).addBox(-8.700F, -16.170F, 0.350F, 17.400F, 16.170F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 1.300F, -0.8000F, 0.0000F, 0.0000F));
        b_web_l2.addOrReplaceChild("web_l2_w1_f", CubeListBuilder.create().texOffs(58, 1).addBox(-10.150F, -20.580F, -0.250F, 20.300F, 20.580F, 0.000F), PartPose.offsetAndRotation(0.000F, -10.466F, 12.600F, -0.3200F, 0.0000F, 0.0000F));
        b_web_l2.addOrReplaceChild("web_l2_w1_b", CubeListBuilder.create().texOffs(82, 1).addBox(-10.150F, -20.580F, 0.350F, 20.300F, 20.580F, 0.000F), PartPose.offsetAndRotation(0.000F, -10.466F, 12.600F, -0.3200F, 0.0000F, 0.0000F));
        PartDefinition b_web_r2 = b_tail_fan_root.addOrReplaceChild("web_r2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, -0.2000F, 0.8400F));
        b_web_r2.addOrReplaceChild("web_r2_w0_f", CubeListBuilder.create().texOffs(185, 28).mirror().addBox(-8.700F, -16.170F, -0.250F, 17.400F, 16.170F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 1.300F, -0.8000F, 0.0000F, 0.0000F));
        b_web_r2.addOrReplaceChild("web_r2_w0_b", CubeListBuilder.create().texOffs(206, 28).mirror().addBox(-8.700F, -16.170F, 0.350F, 17.400F, 16.170F, 0.000F), PartPose.offsetAndRotation(0.000F, 0.000F, 1.300F, -0.8000F, 0.0000F, 0.0000F));
        b_web_r2.addOrReplaceChild("web_r2_w1_f", CubeListBuilder.create().texOffs(58, 1).mirror().addBox(-10.150F, -20.580F, -0.250F, 20.300F, 20.580F, 0.000F), PartPose.offsetAndRotation(0.000F, -10.466F, 12.600F, -0.3200F, 0.0000F, 0.0000F));
        b_web_r2.addOrReplaceChild("web_r2_w1_b", CubeListBuilder.create().texOffs(82, 1).mirror().addBox(-10.150F, -20.580F, 0.350F, 20.300F, 20.580F, 0.000F), PartPose.offsetAndRotation(0.000F, -10.466F, 12.600F, -0.3200F, 0.0000F, 0.0000F));
        PartDefinition b_leg_l_thigh = b_pelvis.addOrReplaceChild("leg_l_thigh", CubeListBuilder.create(), PartPose.offset(-6.800F, 0.000F, 0.000F));
        b_leg_l_thigh.addOrReplaceChild("leg_l_thigh_top", CubeListBuilder.create().texOffs(89, 50).addBox(-3.400F, -3.600F, -3.800F, 6.800F, 7.600F, 7.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 1.000F, 0.200F, 0.1200F, 0.0000F, 0.1200F));
        b_leg_l_thigh.addOrReplaceChild("leg_l_thigh_mid", CubeListBuilder.create().texOffs(213, 50).addBox(-2.800F, -3.400F, -3.200F, 5.600F, 7.400F, 6.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.600F, 6.600F, 0.600F, 0.1600F, 0.0000F, 0.0800F));
        b_leg_l_thigh.addOrReplaceChild("leg_l_thigh_thorn1", CubeListBuilder.create().texOffs(164, 97).addBox(-0.750F, -1.200F, -0.750F, 1.500F, 2.400F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.800F, 1.800F, -1.600F, 0.2000F, 0.0000F, 1.0000F));
        b_leg_l_thigh.addOrReplaceChild("leg_l_thigh_thorn2", CubeListBuilder.create().texOffs(164, 97).addBox(-0.700F, -1.100F, -0.700F, 1.400F, 2.200F, 1.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.400F, 4.800F, 2.000F, -0.2500F, 0.0000F, 0.9500F));
        PartDefinition b_leg_l_shin = b_leg_l_thigh.addOrReplaceChild("leg_l_shin", CubeListBuilder.create(), PartPose.offset(0.000F, 10.500F, 0.800F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_up", CubeListBuilder.create().texOffs(83, 83).addBox(-2.400F, -3.200F, -2.500F, 4.800F, 6.600F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 2.600F, 0.200F, -0.1200F, 0.0000F, 0.0000F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_flare", CubeListBuilder.create().texOffs(195, 68).addBox(-3.000F, -2.800F, -3.100F, 6.000F, 5.600F, 6.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 7.000F, -0.600F, -0.0800F, 0.0000F, 0.0000F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_cuff_f", CubeListBuilder.create().texOffs(103, 97).addBox(-3.600F, -1.400F, -1.400F, 7.200F, 2.800F, 2.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 9.600F, -3.600F, 0.3800F, 0.0000F, 0.0000F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_cuff_b", CubeListBuilder.create().texOffs(126, 97).addBox(-3.400F, -1.400F, -1.400F, 6.800F, 2.800F, 2.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 9.500F, 2.200F, -0.3400F, 0.0000F, 0.0000F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_thorn", CubeListBuilder.create().texOffs(164, 97).addBox(-0.650F, -1.000F, -0.650F, 1.300F, 2.000F, 1.300F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.000F, 5.600F, -1.000F, 0.1500F, 0.0000F, 1.0000F));
        PartDefinition b_leg_l_foot = b_leg_l_shin.addOrReplaceChild("leg_l_foot", CubeListBuilder.create(), PartPose.offset(0.000F, 10.500F, -1.300F));
        b_leg_l_foot.addOrReplaceChild("leg_l_foot_pad", CubeListBuilder.create().texOffs(146, 83).addBox(-3.200F, -1.100F, -3.000F, 6.400F, 2.200F, 6.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 0.500F, -1.200F, 0.1000F, 0.0000F, 0.0000F));
        b_leg_l_foot.addOrReplaceChild("leg_l_foot_toe_c", CubeListBuilder.create().texOffs(173, 83).addBox(-1.900F, -1.300F, -2.600F, 3.800F, 2.600F, 5.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 1.500F, -5.000F, 0.1000F, 0.0000F, 0.0000F));
        b_leg_l_foot.addOrReplaceChild("leg_l_foot_toe_l", CubeListBuilder.create().texOffs(229, 83).addBox(-1.600F, -1.200F, -2.300F, 3.200F, 2.400F, 4.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.000F, 1.500F, -4.000F, 0.1000F, -0.4400F, 0.0000F));
        b_leg_l_foot.addOrReplaceChild("leg_l_foot_toe_r", CubeListBuilder.create().texOffs(229, 83).addBox(-1.600F, -1.200F, -2.300F, 3.200F, 2.400F, 4.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.200F, 1.500F, -4.000F, 0.1000F, 0.4400F, 0.0000F));
        b_leg_l_foot.addOrReplaceChild("leg_l_foot_heel", CubeListBuilder.create().texOffs(43, 97).addBox(-2.200F, -1.200F, -2.000F, 4.400F, 2.400F, 4.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 1.400F, 3.400F, -0.1000F, 0.0000F, 0.0000F));
        PartDefinition b_leg_r_thigh = b_pelvis.addOrReplaceChild("leg_r_thigh", CubeListBuilder.create(), PartPose.offset(6.800F, 0.000F, 0.000F));
        b_leg_r_thigh.addOrReplaceChild("leg_r_thigh_top", CubeListBuilder.create().texOffs(89, 50).mirror().addBox(-3.400F, -3.600F, -3.800F, 6.800F, 7.600F, 7.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 1.000F, 0.200F, 0.1200F, 0.0000F, -0.1200F));
        b_leg_r_thigh.addOrReplaceChild("leg_r_thigh_mid", CubeListBuilder.create().texOffs(213, 50).mirror().addBox(-2.800F, -3.400F, -3.200F, 5.600F, 7.400F, 6.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.600F, 6.600F, 0.600F, 0.1600F, 0.0000F, -0.0800F));
        b_leg_r_thigh.addOrReplaceChild("leg_r_thigh_thorn1", CubeListBuilder.create().texOffs(164, 97).addBox(-0.750F, -1.200F, -0.750F, 1.500F, 2.400F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.800F, 1.800F, -1.600F, 0.2000F, 0.0000F, -1.0000F));
        b_leg_r_thigh.addOrReplaceChild("leg_r_thigh_thorn2", CubeListBuilder.create().texOffs(164, 97).addBox(-0.700F, -1.100F, -0.700F, 1.400F, 2.200F, 1.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.400F, 4.800F, 2.000F, -0.2500F, 0.0000F, -0.9500F));
        PartDefinition b_leg_r_shin = b_leg_r_thigh.addOrReplaceChild("leg_r_shin", CubeListBuilder.create(), PartPose.offset(0.000F, 10.500F, 0.800F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_up", CubeListBuilder.create().texOffs(83, 83).mirror().addBox(-2.400F, -3.200F, -2.500F, 4.800F, 6.600F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 2.600F, 0.200F, -0.1200F, 0.0000F, 0.0000F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_flare", CubeListBuilder.create().texOffs(195, 68).mirror().addBox(-3.000F, -2.800F, -3.100F, 6.000F, 5.600F, 6.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 7.000F, -0.600F, -0.0800F, 0.0000F, 0.0000F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_cuff_f", CubeListBuilder.create().texOffs(103, 97).mirror().addBox(-3.600F, -1.400F, -1.400F, 7.200F, 2.800F, 2.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 9.600F, -3.600F, 0.3800F, 0.0000F, 0.0000F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_cuff_b", CubeListBuilder.create().texOffs(126, 97).mirror().addBox(-3.400F, -1.400F, -1.400F, 6.800F, 2.800F, 2.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 9.500F, 2.200F, -0.3400F, 0.0000F, 0.0000F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_thorn", CubeListBuilder.create().texOffs(164, 97).addBox(-0.650F, -1.000F, -0.650F, 1.300F, 2.000F, 1.300F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.000F, 5.600F, -1.000F, 0.1500F, 0.0000F, -1.0000F));
        PartDefinition b_leg_r_foot = b_leg_r_shin.addOrReplaceChild("leg_r_foot", CubeListBuilder.create(), PartPose.offset(0.000F, 10.500F, -1.300F));
        b_leg_r_foot.addOrReplaceChild("leg_r_foot_pad", CubeListBuilder.create().texOffs(146, 83).mirror().addBox(-3.200F, -1.100F, -3.000F, 6.400F, 2.200F, 6.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 0.500F, -1.200F, 0.1000F, 0.0000F, 0.0000F));
        b_leg_r_foot.addOrReplaceChild("leg_r_foot_toe_c", CubeListBuilder.create().texOffs(173, 83).mirror().addBox(-1.900F, -1.300F, -2.600F, 3.800F, 2.600F, 5.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 1.500F, -5.000F, 0.1000F, 0.0000F, 0.0000F));
        b_leg_r_foot.addOrReplaceChild("leg_r_foot_toe_l", CubeListBuilder.create().texOffs(229, 83).mirror().addBox(-1.600F, -1.200F, -2.300F, 3.200F, 2.400F, 4.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.200F, 1.500F, -4.000F, 0.1000F, -0.4400F, 0.0000F));
        b_leg_r_foot.addOrReplaceChild("leg_r_foot_toe_r", CubeListBuilder.create().texOffs(229, 83).mirror().addBox(-1.600F, -1.200F, -2.300F, 3.200F, 2.400F, 4.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.000F, 1.500F, -4.000F, 0.1000F, 0.4400F, 0.0000F));
        b_leg_r_foot.addOrReplaceChild("leg_r_foot_heel", CubeListBuilder.create().texOffs(43, 97).mirror().addBox(-2.200F, -1.200F, -2.000F, 4.400F, 2.400F, 4.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 1.400F, 3.400F, -0.1000F, 0.0000F, 0.0000F));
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
