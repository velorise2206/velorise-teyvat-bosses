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
 * Jadeplume Terrorshroom v5.1 (1:1 Official Genshin Reference Texture) (27-bone model, clean 2-cube hooked raptor beak,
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
        b_pelvis.addOrReplaceChild("p_core", CubeListBuilder.create().texOffs(164, 52).addBox(-5.800F, -3.500F, -4.500F, 11.500F, 7.500F, 9.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.500F, 0.000F, 0.1000F, 0.0000F, 0.0000F));
        b_pelvis.addOrReplaceChild("p_rump", CubeListBuilder.create().texOffs(28, 91).addBox(-5.000F, -3.800F, -2.500F, 10.000F, 7.000F, 6.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -1.500F, 5.200F, -0.2200F, 0.0000F, 0.0000F));
        b_pelvis.addOrReplaceChild("p_belly", CubeListBuilder.create().texOffs(2, 107).addBox(-4.600F, -1.600F, -4.200F, 9.000F, 3.500F, 8.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 3.800F, -0.400F, 0.1800F, 0.0000F, 0.0000F));
        b_pelvis.addOrReplaceChild("p_hip_l", CubeListBuilder.create().texOffs(222, 72).addBox(-1.800F, -3.000F, -4.200F, 3.500F, 6.000F, 8.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(-6.000F, 0.000F, 0.200F, 0.0500F, 0.0000F, 0.1600F));
        b_pelvis.addOrReplaceChild("p_thorn_l1", CubeListBuilder.create().texOffs(89, 132).addBox(-0.800F, -1.400F, -0.800F, 1.500F, 3.000F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.800F, -0.800F, -1.600F, 0.2500F, 0.0000F, 0.9500F));
        b_pelvis.addOrReplaceChild("p_thorn_l2", CubeListBuilder.create().texOffs(114, 132).addBox(-0.700F, -1.200F, -0.700F, 1.500F, 2.500F, 1.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(-7.600F, -1.800F, 1.800F, -0.2000F, 0.0000F, 1.0200F));
        b_pelvis.addOrReplaceChild("p_hip_r", CubeListBuilder.create().texOffs(222, 72).mirror().addBox(-1.800F, -3.000F, -4.200F, 3.500F, 6.000F, 8.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(6.000F, 0.000F, 0.200F, 0.0500F, 0.0000F, -0.1600F));
        b_pelvis.addOrReplaceChild("p_thorn_r1", CubeListBuilder.create().texOffs(89, 132).addBox(-0.800F, -1.400F, -0.800F, 1.500F, 3.000F, 1.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(7.800F, -0.800F, -1.600F, 0.2500F, 0.0000F, -0.9500F));
        b_pelvis.addOrReplaceChild("p_thorn_r2", CubeListBuilder.create().texOffs(114, 132).addBox(-0.700F, -1.200F, -0.700F, 1.500F, 2.500F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(7.600F, -1.800F, 1.800F, -0.2000F, 0.0000F, -1.0200F));
        PartDefinition b_torso = b_pelvis.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offset(0.000F, -1.500F, 0.500F));
        b_torso.addOrReplaceChild("t_core", CubeListBuilder.create().texOffs(2, 2).addBox(-6.200F, -5.200F, -7.200F, 12.500F, 10.000F, 14.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.800F, -0.800F, 0.1000F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_keel", CubeListBuilder.create().texOffs(99, 29).addBox(-5.000F, -3.000F, -6.500F, 10.000F, 6.000F, 13.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 3.400F, -2.000F, 0.2000F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_saddle", CubeListBuilder.create().texOffs(114, 52).addBox(-5.600F, -1.800F, -6.600F, 11.000F, 3.500F, 13.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -6.800F, -0.200F, 0.1000F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_tail_collar", CubeListBuilder.create().texOffs(76, 107).addBox(-5.800F, -3.200F, -2.400F, 11.500F, 6.500F, 5.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -4.400F, 6.200F, -0.2200F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("t_flank_l", CubeListBuilder.create().texOffs(222, 2).addBox(-1.800F, -4.000F, -6.200F, 3.500F, 8.000F, 12.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.400F, -1.800F, -1.000F, 0.1000F, 0.0000F, 0.1400F));
        b_torso.addOrReplaceChild("t_frill_l1", CubeListBuilder.create().texOffs(2, 121).addBox(-3.800F, -8.800F, 0.000F, 7.500F, 9.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-2.400F, -7.200F, -2.600F, -0.5200F, 0.4200F, -0.4600F));
        b_torso.addOrReplaceChild("t_frill_l2", CubeListBuilder.create().texOffs(135, 121).addBox(-3.400F, -7.800F, 0.000F, 7.000F, 8.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-2.800F, -7.000F, 1.400F, -0.7200F, 0.3600F, -0.5200F));
        b_torso.addOrReplaceChild("t_spur_l", CubeListBuilder.create().texOffs(166, 121).addBox(-1.000F, -5.200F, -1.100F, 2.000F, 5.500F, 2.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(-3.000F, -6.200F, 5.800F, -0.8200F, 0.2200F, -0.2400F));
        b_torso.addOrReplaceChild("t_flank_r", CubeListBuilder.create().texOffs(222, 2).mirror().addBox(-1.800F, -4.000F, -6.200F, 3.500F, 8.000F, 12.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(6.400F, -1.800F, -1.000F, 0.1000F, 0.0000F, -0.1400F));
        b_torso.addOrReplaceChild("t_frill_r1", CubeListBuilder.create().texOffs(2, 121).mirror().addBox(-3.800F, -8.800F, 0.000F, 7.500F, 9.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(2.400F, -7.200F, -2.600F, -0.5200F, -0.4200F, 0.4600F));
        b_torso.addOrReplaceChild("t_frill_r2", CubeListBuilder.create().texOffs(135, 121).mirror().addBox(-3.400F, -7.800F, 0.000F, 7.000F, 8.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(2.800F, -7.000F, 1.400F, -0.7200F, -0.3600F, 0.5200F));
        b_torso.addOrReplaceChild("t_spur_r", CubeListBuilder.create().texOffs(166, 121).mirror().addBox(-1.000F, -5.200F, -1.100F, 2.000F, 5.500F, 2.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(3.000F, -6.200F, 5.800F, -0.8200F, -0.2200F, 0.2400F));
        b_torso.addOrReplaceChild("t_mantle_c", CubeListBuilder.create().texOffs(70, 121).addBox(-5.200F, -7.800F, 0.000F, 10.500F, 8.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -5.600F, 7.400F, -0.5800F, 0.0000F, 0.0000F));
        PartDefinition b_chest = b_torso.addOrReplaceChild("chest", CubeListBuilder.create(), PartPose.offset(0.000F, -3.000F, -6.500F));
        b_chest.addOrReplaceChild("ch_core", CubeListBuilder.create().texOffs(134, 2).addBox(-5.800F, -5.600F, -5.000F, 11.500F, 11.000F, 10.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.600F, -2.000F, 0.2400F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_breast", CubeListBuilder.create().texOffs(192, 72).addBox(-4.600F, -4.800F, -2.400F, 9.000F, 9.500F, 5.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -0.400F, -6.800F, 0.3200F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_keel", CubeListBuilder.create().texOffs(95, 91).addBox(-3.800F, -2.400F, -3.800F, 7.500F, 5.000F, 7.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, 3.800F, -4.200F, 0.4800F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_shld_cap", CubeListBuilder.create().texOffs(39, 107).addBox(-5.000F, -2.200F, -3.800F, 10.000F, 4.500F, 7.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -6.200F, -3.600F, 0.3000F, 0.0000F, 0.0000F));
        b_chest.addOrReplaceChild("ch_side_l", CubeListBuilder.create().texOffs(42, 52).addBox(-1.800F, -4.600F, -4.200F, 3.500F, 9.000F, 8.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.800F, -1.400F, -2.200F, 0.2400F, 0.2400F, 0.1400F));
        b_chest.addOrReplaceChild("ch_side_r", CubeListBuilder.create().texOffs(42, 52).mirror().addBox(-1.800F, -4.600F, -4.200F, 3.500F, 9.000F, 8.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(5.800F, -1.400F, -2.200F, 0.2400F, -0.2400F, -0.1400F));
        PartDefinition b_neck_1 = b_chest.addOrReplaceChild("neck_1", CubeListBuilder.create(), PartPose.offset(0.000F, -5.000F, -7.500F));
        b_neck_1.addOrReplaceChild("n1_core", CubeListBuilder.create().texOffs(88, 72).addBox(-3.600F, -7.800F, -3.200F, 7.000F, 9.000F, 6.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.600F, -0.500F, 0.2000F, 0.0000F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_back", CubeListBuilder.create().texOffs(181, 107).addBox(-2.800F, -7.400F, -1.600F, 5.500F, 8.500F, 3.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -0.800F, 2.800F, 0.1800F, 0.0000F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff_0", CubeListBuilder.create().texOffs(195, 121).addBox(-4.000F, 0.000F, 0.000F, 8.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -2.600F, -3.700F, 1.0800F, 0.0000F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff_1", CubeListBuilder.create().texOffs(195, 121).addBox(-4.000F, 0.000F, 0.000F, 8.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(3.291F, -2.600F, -2.100F, 1.0800F, 1.0472F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff_2", CubeListBuilder.create().texOffs(195, 121).addBox(-4.000F, 0.000F, 0.000F, 8.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(3.291F, -2.600F, 1.100F, 1.0800F, 2.0944F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff_3", CubeListBuilder.create().texOffs(195, 121).addBox(-4.000F, 0.000F, 0.000F, 8.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -2.600F, 2.700F, 1.0800F, 3.1416F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff_4", CubeListBuilder.create().texOffs(195, 121).addBox(-4.000F, 0.000F, 0.000F, 8.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-3.291F, -2.600F, 1.100F, 1.0800F, 4.1888F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff_5", CubeListBuilder.create().texOffs(195, 121).addBox(-4.000F, 0.000F, 0.000F, 8.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-3.291F, -2.600F, -2.100F, 1.0800F, 5.2360F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff2_0", CubeListBuilder.create().texOffs(46, 132).addBox(-3.200F, 0.000F, 0.000F, 6.500F, 6.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(1.540F, -6.200F, -3.543F, 1.0200F, 0.5200F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff2_1", CubeListBuilder.create().texOffs(46, 132).addBox(-3.200F, 0.000F, 0.000F, 6.500F, 6.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(3.100F, -6.200F, -1.210F, 1.0200F, 1.5672F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff2_2", CubeListBuilder.create().texOffs(46, 132).addBox(-3.200F, 0.000F, 0.000F, 6.500F, 6.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(1.560F, -6.200F, 1.133F, 1.0200F, 2.6144F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff2_3", CubeListBuilder.create().texOffs(46, 132).addBox(-3.200F, 0.000F, 0.000F, 6.500F, 6.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-1.540F, -6.200F, 1.143F, 1.0200F, 3.6616F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff2_4", CubeListBuilder.create().texOffs(46, 132).addBox(-3.200F, 0.000F, 0.000F, 6.500F, 6.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-3.100F, -6.200F, -1.190F, 1.0200F, 4.7088F, 0.0000F));
        b_neck_1.addOrReplaceChild("n1_ruff2_5", CubeListBuilder.create().texOffs(46, 132).addBox(-3.200F, 0.000F, 0.000F, 6.500F, 6.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-1.560F, -6.200F, -3.533F, 1.0200F, 5.7560F, 0.0000F));
        PartDefinition b_neck_2 = b_neck_1.addOrReplaceChild("neck_2", CubeListBuilder.create(), PartPose.offset(0.000F, -7.500F, -1.500F));
        b_neck_2.addOrReplaceChild("n2_core", CubeListBuilder.create().texOffs(181, 91).addBox(-2.800F, -7.000F, -2.500F, 5.500F, 8.000F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.500F, -0.200F, 0.0800F, 0.0000F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_0", CubeListBuilder.create().texOffs(76, 132).addBox(-2.700F, 0.000F, 0.000F, 5.500F, 5.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -2.800F, -2.600F, 0.9800F, 0.0000F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_1", CubeListBuilder.create().texOffs(76, 132).addBox(-2.700F, 0.000F, 0.000F, 5.500F, 5.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(2.378F, -2.800F, -1.080F, 0.9800F, 1.2566F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_2", CubeListBuilder.create().texOffs(76, 132).addBox(-2.700F, 0.000F, 0.000F, 5.500F, 5.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(1.469F, -2.800F, 1.380F, 0.9800F, 2.5133F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_3", CubeListBuilder.create().texOffs(76, 132).addBox(-2.700F, 0.000F, 0.000F, 5.500F, 5.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-1.469F, -2.800F, 1.380F, 0.9800F, 3.7699F, 0.0000F));
        b_neck_2.addOrReplaceChild("n2_ruff_4", CubeListBuilder.create().texOffs(76, 132).addBox(-2.700F, 0.000F, 0.000F, 5.500F, 5.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-2.378F, -2.800F, -1.080F, 0.9800F, 5.0265F, 0.0000F));
        PartDefinition b_head = b_neck_2.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.000F, -6.500F, -0.500F));
        b_head.addOrReplaceChild("h_skull", CubeListBuilder.create().texOffs(111, 107).addBox(-3.000F, -2.500F, -3.200F, 6.000F, 5.000F, 6.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.350F, -0.600F, 0.0000F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_visor_plate", CubeListBuilder.create().texOffs(46, 121).addBox(-2.500F, -0.800F, -3.200F, 5.000F, 1.500F, 6.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -2.350F, -1.450F, 0.0800F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_beak_upper", CubeListBuilder.create().texOffs(213, 121).addBox(-1.400F, -0.900F, -4.600F, 3.000F, 2.000F, 5.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -1.000F, -3.100F, 0.0700F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_beak_hook", CubeListBuilder.create().texOffs(105, 132).addBox(-0.900F, -0.100F, -1.500F, 2.000F, 2.500F, 1.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -0.920F, -6.950F, 0.0600F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("h_whisk_l", CubeListBuilder.create().texOffs(27, 72).addBox(-2.600F, 0.000F, 0.000F, 6.000F, 16.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-3.150F, 0.100F, -1.900F, -0.1000F, 0.2800F, -0.1800F));
        b_head.addOrReplaceChild("h_whisk_r", CubeListBuilder.create().texOffs(27, 72).mirror().addBox(-2.600F, 0.000F, 0.000F, 6.000F, 16.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(3.150F, 0.100F, -1.900F, -0.1000F, -0.2800F, 0.1800F));
        PartDefinition b_jaw = b_head.addOrReplaceChild("jaw", CubeListBuilder.create(), PartPose.offset(0.000F, 1.500F, -2.000F));
        b_jaw.addOrReplaceChild("j_lower", CubeListBuilder.create().texOffs(61, 132).addBox(-1.100F, -0.500F, -4.200F, 2.000F, 1.000F, 4.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.250F, -1.550F, 0.0400F, 0.0000F, 0.0000F));
        PartDefinition b_crest_cap = b_head.addOrReplaceChild("crest_cap", CubeListBuilder.create(), PartPose.offset(0.000F, -3.000F, 0.500F));
        b_crest_cap.addOrReplaceChild("cr_core", CubeListBuilder.create().texOffs(151, 121).addBox(-1.800F, -3.600F, -1.400F, 3.500F, 4.500F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.200F, 0.200F, -0.3800F, 0.0000F, 0.0000F));
        b_crest_cap.addOrReplaceChild("cr_blade_f", CubeListBuilder.create().texOffs(2, 72).addBox(-5.800F, -16.800F, 0.000F, 11.500F, 17.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -1.600F, 0.800F, -0.4200F, 0.0000F, 0.0000F));
        b_crest_cap.addOrReplaceChild("cr_pet_lf", CubeListBuilder.create().texOffs(204, 91).addBox(-4.200F, -12.800F, 0.000F, 8.500F, 13.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-3.000F, -1.200F, 1.200F, -0.4800F, 0.4200F, -0.3400F));
        b_crest_cap.addOrReplaceChild("cr_ant_l", CubeListBuilder.create().texOffs(160, 107).addBox(-1.100F, -11.400F, 0.000F, 9.500F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-1.450F, -1.400F, 0.850F, -0.1800F, -1.2400F, -0.1200F));
        b_crest_cap.addOrReplaceChild("cr_pet_rf", CubeListBuilder.create().texOffs(204, 91).mirror().addBox(-4.200F, -12.800F, 0.000F, 8.500F, 13.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(3.000F, -1.200F, 1.200F, -0.4800F, -0.4200F, 0.3400F));
        b_crest_cap.addOrReplaceChild("cr_ant_r", CubeListBuilder.create().texOffs(160, 107).mirror().addBox(-8.300F, -11.400F, 0.000F, 9.500F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(1.450F, -1.400F, 0.850F, -0.1800F, 1.2400F, 0.1200F));
        PartDefinition b_wing_l_base = b_chest.addOrReplaceChild("wing_l_base", CubeListBuilder.create(), PartPose.offset(-7.600F, 0.000F, -4.500F));
        b_wing_l_base.addOrReplaceChild("w_root_l", CubeListBuilder.create().texOffs(157, 91).addBox(-1.600F, -2.200F, -1.600F, 3.000F, 4.500F, 8.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 0.000F, 2.600F, -0.1600F, -0.4200F, 0.2200F));
        b_wing_l_base.addOrReplaceChild("w_frond_l", CubeListBuilder.create().texOffs(200, 107).addBox(-1.000F, -7.000F, 0.000F, 14.000F, 10.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-1.600F, -0.400F, 1.800F, 0.0800F, -1.8500F, 0.1400F));
        b_wing_l_base.addOrReplaceChild("w_frond2_l", CubeListBuilder.create().texOffs(93, 121).addBox(-1.000F, -6.000F, 0.000F, 10.000F, 8.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(-1.200F, -2.200F, 3.200F, 0.1400F, -1.7800F, 0.2200F));
        PartDefinition b_wing_r_base = b_chest.addOrReplaceChild("wing_r_base", CubeListBuilder.create(), PartPose.offset(7.600F, 0.000F, -4.500F));
        b_wing_r_base.addOrReplaceChild("w_root_r", CubeListBuilder.create().texOffs(157, 91).mirror().addBox(-1.600F, -2.200F, -1.600F, 3.000F, 4.500F, 8.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 0.000F, 2.600F, -0.1600F, 0.4200F, -0.2200F));
        b_wing_r_base.addOrReplaceChild("w_frond_r", CubeListBuilder.create().texOffs(200, 107).mirror().addBox(-13.000F, -7.000F, 0.000F, 14.000F, 10.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(1.600F, -0.400F, 1.800F, 0.0800F, 1.8500F, -0.1400F));
        b_wing_r_base.addOrReplaceChild("w_frond2_r", CubeListBuilder.create().texOffs(93, 121).mirror().addBox(-9.000F, -6.000F, 0.000F, 10.000F, 8.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(1.200F, -2.200F, 3.200F, 0.1400F, 1.7800F, -0.2200F));
        PartDefinition b_tail_fan_root = b_torso.addOrReplaceChild("tail_fan_root", CubeListBuilder.create(), PartPose.offset(0.000F, -3.000F, 9.000F));
        b_tail_fan_root.addOrReplaceChild("tf_hub", CubeListBuilder.create().texOffs(62, 91).addBox(-4.800F, -3.200F, -3.000F, 9.500F, 6.500F, 6.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.200F, 0.200F, -0.2600F, 0.0000F, 0.0000F));
        b_tail_fan_root.addOrReplaceChild("tf_cap", CubeListBuilder.create().texOffs(230, 107).addBox(-3.600F, -2.400F, -2.200F, 7.000F, 5.000F, 4.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -1.800F, 2.400F, -0.3800F, 0.0000F, 0.0000F));
        PartDefinition b_feather_c = b_tail_fan_root.addOrReplaceChild("feather_c", CubeListBuilder.create(), PartPose.offset(0.000F, -0.500F, 1.000F));
        b_feather_c.addOrReplaceChild("feather_c_sp_0", CubeListBuilder.create().texOffs(200, 29).addBox(-1.728F, -16.960F, -0.500F, 3.500F, 17.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.500F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_sp_1", CubeListBuilder.create().texOffs(88, 29).addBox(-1.512F, -18.550F, -0.450F, 3.000F, 18.500F, 1.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -9.943F, 13.785F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_sp_2", CubeListBuilder.create().texOffs(224, 29).addBox(-1.188F, -18.020F, -0.350F, 2.500F, 18.000F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -26.226F, 21.686F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_th_1", CubeListBuilder.create().texOffs(97, 132).addBox(-0.850F, -1.600F, -0.850F, 1.500F, 3.000F, 1.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -20.145F, 14.985F, 0.3500F, 0.7850F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_th_2", CubeListBuilder.create().texOffs(89, 132).addBox(-0.750F, -1.400F, -0.750F, 1.500F, 3.000F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -32.533F, 20.886F, -0.2500F, 0.7850F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_bl_0f", CubeListBuilder.create().texOffs(60, 29).addBox(-6.480F, -18.656F, 0.000F, 13.000F, 19.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_bl_1f", CubeListBuilder.create().texOffs(2, 29).addBox(-7.290F, -20.034F, 0.000F, 14.500F, 21.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -9.943F, 13.685F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_c.addOrReplaceChild("feather_c_bl_2f", CubeListBuilder.create().texOffs(105, 2).addBox(-6.750F, -22.525F, 0.000F, 13.500F, 22.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -26.226F, 21.586F, 0.0400F, 0.0000F, 0.0000F));
        PartDefinition b_feather_l1 = b_tail_fan_root.addOrReplaceChild("feather_l1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, 0.1400F, -0.5400F));
        b_feather_l1.addOrReplaceChild("feather_l1_sp_0", CubeListBuilder.create().texOffs(94, 52).addBox(-1.600F, -15.680F, -0.500F, 3.000F, 15.500F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.500F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_sp_1", CubeListBuilder.create().texOffs(213, 29).addBox(-1.400F, -17.150F, -0.450F, 3.000F, 17.000F, 1.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -9.147F, 12.783F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_sp_2", CubeListBuilder.create().texOffs(106, 52).addBox(-1.100F, -16.660F, -0.350F, 2.000F, 16.500F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -24.163F, 20.087F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_th_1", CubeListBuilder.create().texOffs(97, 132).addBox(-0.850F, -1.600F, -0.850F, 1.500F, 3.000F, 1.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -18.579F, 13.983F, 0.3500F, 0.7850F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_th_2", CubeListBuilder.create().texOffs(89, 132).addBox(-0.750F, -1.400F, -0.750F, 1.500F, 3.000F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -29.994F, 19.287F, -0.2500F, 0.7850F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_bl_0f", CubeListBuilder.create().texOffs(68, 52).addBox(-6.000F, -17.248F, 0.000F, 12.000F, 18.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_bl_1f", CubeListBuilder.create().texOffs(147, 29).addBox(-6.750F, -18.522F, 0.000F, 13.500F, 19.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -9.147F, 12.683F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_l1.addOrReplaceChild("feather_l1_bl_2f", CubeListBuilder.create().texOffs(33, 29).addBox(-6.250F, -20.825F, 0.000F, 12.500F, 21.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -24.163F, 19.987F, 0.0400F, 0.0000F, 0.0000F));
        PartDefinition b_feather_r1 = b_tail_fan_root.addOrReplaceChild("feather_r1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, -0.1400F, 0.5400F));
        b_feather_r1.addOrReplaceChild("feather_r1_sp_0", CubeListBuilder.create().texOffs(94, 52).addBox(-1.600F, -15.680F, -0.500F, 3.000F, 15.500F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.500F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_sp_1", CubeListBuilder.create().texOffs(213, 29).addBox(-1.400F, -17.150F, -0.450F, 3.000F, 17.000F, 1.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -9.147F, 12.783F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_sp_2", CubeListBuilder.create().texOffs(106, 52).addBox(-1.100F, -16.660F, -0.350F, 2.000F, 16.500F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -24.163F, 20.087F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_th_1", CubeListBuilder.create().texOffs(97, 132).addBox(-0.850F, -1.600F, -0.850F, 1.500F, 3.000F, 1.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -18.579F, 13.983F, 0.3500F, 0.7850F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_th_2", CubeListBuilder.create().texOffs(89, 132).addBox(-0.750F, -1.400F, -0.750F, 1.500F, 3.000F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -29.994F, 19.287F, -0.2500F, 0.7850F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_bl_0f", CubeListBuilder.create().texOffs(68, 52).mirror().addBox(-6.000F, -17.248F, 0.000F, 12.000F, 18.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_bl_1f", CubeListBuilder.create().texOffs(147, 29).mirror().addBox(-6.750F, -18.522F, 0.000F, 13.500F, 19.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -9.147F, 12.683F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_r1.addOrReplaceChild("feather_r1_bl_2f", CubeListBuilder.create().texOffs(33, 29).mirror().addBox(-6.250F, -20.825F, 0.000F, 12.500F, 21.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -24.163F, 19.987F, 0.0400F, 0.0000F, 0.0000F));
        PartDefinition b_feather_l2 = b_tail_fan_root.addOrReplaceChild("feather_l2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, 0.2600F, -1.1600F));
        b_feather_l2.addOrReplaceChild("feather_l2_sp_0", CubeListBuilder.create().texOffs(141, 72).addBox(-1.440F, -14.080F, -0.500F, 3.000F, 14.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.500F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_sp_1", CubeListBuilder.create().texOffs(41, 72).addBox(-1.260F, -15.400F, -0.450F, 2.500F, 15.500F, 1.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -8.152F, 11.529F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_sp_2", CubeListBuilder.create().texOffs(153, 72).addBox(-0.990F, -14.960F, -0.350F, 2.000F, 15.000F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -21.585F, 18.089F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_th_1", CubeListBuilder.create().texOffs(97, 132).addBox(-0.850F, -1.600F, -0.850F, 1.500F, 3.000F, 1.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -16.622F, 12.729F, 0.3500F, 0.7850F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_th_2", CubeListBuilder.create().texOffs(89, 132).addBox(-0.750F, -1.400F, -0.750F, 1.500F, 3.000F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -26.821F, 17.289F, -0.2500F, 0.7850F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_bl_0f", CubeListBuilder.create().texOffs(117, 72).addBox(-5.400F, -15.488F, 0.000F, 11.000F, 16.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_bl_1f", CubeListBuilder.create().texOffs(208, 52).addBox(-6.075F, -16.632F, 0.000F, 12.000F, 17.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -8.152F, 11.429F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_l2.addOrReplaceChild("feather_l2_bl_2f", CubeListBuilder.create().texOffs(176, 29).addBox(-5.625F, -18.700F, 0.000F, 11.000F, 18.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -21.585F, 17.989F, 0.0400F, 0.0000F, 0.0000F));
        PartDefinition b_feather_r2 = b_tail_fan_root.addOrReplaceChild("feather_r2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, -0.2600F, 1.1600F));
        b_feather_r2.addOrReplaceChild("feather_r2_sp_0", CubeListBuilder.create().texOffs(141, 72).addBox(-1.440F, -14.080F, -0.500F, 3.000F, 14.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.500F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_sp_1", CubeListBuilder.create().texOffs(41, 72).addBox(-1.260F, -15.400F, -0.450F, 2.500F, 15.500F, 1.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -8.152F, 11.529F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_sp_2", CubeListBuilder.create().texOffs(153, 72).addBox(-0.990F, -14.960F, -0.350F, 2.000F, 15.000F, 1.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.000F, -21.585F, 18.089F, 0.0400F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_th_1", CubeListBuilder.create().texOffs(97, 132).addBox(-0.850F, -1.600F, -0.850F, 1.500F, 3.000F, 1.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -16.622F, 12.729F, 0.3500F, 0.7850F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_th_2", CubeListBuilder.create().texOffs(89, 132).addBox(-0.750F, -1.400F, -0.750F, 1.500F, 3.000F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -26.821F, 17.289F, -0.2500F, 0.7850F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_bl_0f", CubeListBuilder.create().texOffs(117, 72).mirror().addBox(-5.400F, -15.488F, 0.000F, 11.000F, 16.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, 0.000F, 0.300F, -0.9000F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_bl_1f", CubeListBuilder.create().texOffs(208, 52).mirror().addBox(-6.075F, -16.632F, 0.000F, 12.000F, 17.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -8.152F, 11.429F, -0.4400F, 0.0000F, 0.0000F));
        b_feather_r2.addOrReplaceChild("feather_r2_bl_2f", CubeListBuilder.create().texOffs(176, 29).mirror().addBox(-5.625F, -18.700F, 0.000F, 11.000F, 18.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -21.585F, 17.989F, 0.0400F, 0.0000F, 0.0000F));
        PartDefinition b_feather_l3 = b_tail_fan_root.addOrReplaceChild("feather_l3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, 0.0800F, -0.2700F));
        b_feather_l3.addOrReplaceChild("feather_l3_w0_f", CubeListBuilder.create().texOffs(2, 52).addBox(-9.600F, -17.820F, 0.000F, 19.000F, 18.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, 0.000F, 1.300F, -0.8000F, 0.0000F, 0.0000F));
        b_feather_l3.addOrReplaceChild("feather_l3_w1_f", CubeListBuilder.create().texOffs(58, 2).addBox(-11.200F, -22.680F, 0.000F, 22.500F, 22.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -11.615F, 13.783F, -0.3200F, 0.0000F, 0.0000F));
        PartDefinition b_feather_r3 = b_tail_fan_root.addOrReplaceChild("feather_r3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, -0.0800F, 0.2700F));
        b_feather_r3.addOrReplaceChild("feather_r3_w0_f", CubeListBuilder.create().texOffs(2, 52).mirror().addBox(-9.600F, -17.820F, 0.000F, 19.000F, 18.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, 0.000F, 1.300F, -0.8000F, 0.0000F, 0.0000F));
        b_feather_r3.addOrReplaceChild("feather_r3_w1_f", CubeListBuilder.create().texOffs(58, 2).mirror().addBox(-11.200F, -22.680F, 0.000F, 22.500F, 22.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -11.615F, 13.783F, -0.3200F, 0.0000F, 0.0000F));
        PartDefinition b_web_l2 = b_tail_fan_root.addOrReplaceChild("web_l2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, 0.2000F, -0.8400F));
        b_web_l2.addOrReplaceChild("web_l2_w0_f", CubeListBuilder.create().texOffs(51, 72).addBox(-8.700F, -16.170F, 0.000F, 17.500F, 16.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, 0.000F, 1.300F, -0.8000F, 0.0000F, 0.0000F));
        b_web_l2.addOrReplaceChild("web_l2_w1_f", CubeListBuilder.create().texOffs(179, 2).addBox(-10.150F, -20.580F, 0.000F, 20.500F, 20.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -10.466F, 12.600F, -0.3200F, 0.0000F, 0.0000F));
        PartDefinition b_web_r2 = b_tail_fan_root.addOrReplaceChild("web_r2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, 0.0000F, -0.2000F, 0.8400F));
        b_web_r2.addOrReplaceChild("web_r2_w0_f", CubeListBuilder.create().texOffs(51, 72).mirror().addBox(-8.700F, -16.170F, 0.000F, 17.500F, 16.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, 0.000F, 1.300F, -0.8000F, 0.0000F, 0.0000F));
        b_web_r2.addOrReplaceChild("web_r2_w1_f", CubeListBuilder.create().texOffs(179, 2).mirror().addBox(-10.150F, -20.580F, 0.000F, 20.500F, 20.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.160F)), PartPose.offsetAndRotation(0.000F, -10.466F, 12.600F, -0.3200F, 0.0000F, 0.0000F));
        PartDefinition b_leg_l_thigh = b_pelvis.addOrReplaceChild("leg_l_thigh", CubeListBuilder.create(), PartPose.offset(-6.800F, 0.000F, 0.000F));
        b_leg_l_thigh.addOrReplaceChild("leg_l_thigh_top", CubeListBuilder.create().texOffs(161, 72).addBox(-3.400F, -3.600F, -3.800F, 7.000F, 7.500F, 7.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 1.000F, 0.200F, 0.1200F, 0.0000F, 0.1200F));
        b_leg_l_thigh.addOrReplaceChild("leg_l_thigh_mid", CubeListBuilder.create().texOffs(2, 91).addBox(-2.800F, -3.400F, -3.200F, 5.500F, 7.500F, 6.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(-0.600F, 6.600F, 0.600F, 0.1600F, 0.0000F, 0.0800F));
        b_leg_l_thigh.addOrReplaceChild("leg_l_thigh_thorn1", CubeListBuilder.create().texOffs(114, 132).addBox(-0.750F, -1.200F, -0.750F, 1.500F, 2.500F, 1.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(-3.800F, 1.800F, -1.600F, 0.2000F, 0.0000F, 1.0000F));
        b_leg_l_thigh.addOrReplaceChild("leg_l_thigh_thorn2", CubeListBuilder.create().texOffs(122, 132).addBox(-0.700F, -1.100F, -0.700F, 1.500F, 2.000F, 1.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(-3.400F, 4.800F, 2.000F, -0.2500F, 0.0000F, 0.9500F));
        PartDefinition b_leg_l_shin = b_leg_l_thigh.addOrReplaceChild("leg_l_shin", CubeListBuilder.create(), PartPose.offset(0.000F, 10.500F, 0.800F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_up", CubeListBuilder.create().texOffs(138, 107).addBox(-2.400F, -3.200F, -2.500F, 5.000F, 6.500F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 2.600F, 0.200F, -0.1200F, 0.0000F, 0.0000F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_flare", CubeListBuilder.create().texOffs(127, 91).addBox(-3.400F, -2.900F, -3.400F, 7.000F, 6.000F, 7.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(-0.400F, 7.000F, -0.600F, -0.0800F, 0.0000F, 0.0000F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_cuff_f", CubeListBuilder.create().texOffs(2, 132).addBox(-3.600F, -1.400F, -1.400F, 7.000F, 3.000F, 3.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(-0.400F, 9.600F, -3.600F, 0.3800F, 0.0000F, 0.0000F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_cuff_b", CubeListBuilder.create().texOffs(24, 132).addBox(-3.400F, -1.400F, -1.400F, 7.000F, 3.000F, 3.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(-0.400F, 9.500F, 2.200F, -0.3400F, 0.0000F, 0.0000F));
        b_leg_l_shin.addOrReplaceChild("leg_l_shin_thorn", CubeListBuilder.create().texOffs(122, 132).addBox(-0.650F, -1.000F, -0.650F, 1.500F, 2.000F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.000F, 5.600F, -1.000F, 0.1500F, 0.0000F, 1.0000F));
        PartDefinition b_leg_l_foot = b_leg_l_shin.addOrReplaceChild("leg_l_foot", CubeListBuilder.create(), PartPose.offset(0.000F, 10.500F, -1.300F));
        b_leg_l_foot.addOrReplaceChild("leg_l_foot_pad", CubeListBuilder.create().texOffs(19, 121).addBox(-3.200F, -1.100F, -3.000F, 6.500F, 2.000F, 6.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 0.500F, -1.200F, 0.1000F, 0.0000F, 0.0000F));
        b_leg_l_foot.addOrReplaceChild("leg_l_foot_toe_c", CubeListBuilder.create().texOffs(115, 121).addBox(-1.900F, -1.300F, -2.600F, 4.000F, 2.500F, 5.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(-0.400F, 1.500F, -5.000F, 0.1000F, 0.0000F, 0.0000F));
        b_leg_l_foot.addOrReplaceChild("leg_l_foot_toe_l", CubeListBuilder.create().texOffs(231, 121).addBox(-1.600F, -1.200F, -2.300F, 3.000F, 2.500F, 4.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(-3.000F, 1.500F, -4.000F, 0.1000F, -0.4400F, 0.0000F));
        b_leg_l_foot.addOrReplaceChild("leg_l_foot_toe_r", CubeListBuilder.create().texOffs(231, 121).addBox(-1.600F, -1.200F, -2.300F, 3.000F, 2.500F, 4.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(2.200F, 1.500F, -4.000F, 0.1000F, 0.4400F, 0.0000F));
        b_leg_l_foot.addOrReplaceChild("leg_l_foot_heel", CubeListBuilder.create().texOffs(176, 121).addBox(-2.200F, -1.200F, -2.000F, 4.500F, 2.500F, 4.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 1.400F, 3.400F, -0.1000F, 0.0000F, 0.0000F));
        PartDefinition b_leg_r_thigh = b_pelvis.addOrReplaceChild("leg_r_thigh", CubeListBuilder.create(), PartPose.offset(6.800F, 0.000F, 0.000F));
        b_leg_r_thigh.addOrReplaceChild("leg_r_thigh_top", CubeListBuilder.create().texOffs(161, 72).mirror().addBox(-3.400F, -3.600F, -3.800F, 7.000F, 7.500F, 7.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 1.000F, 0.200F, 0.1200F, 0.0000F, -0.1200F));
        b_leg_r_thigh.addOrReplaceChild("leg_r_thigh_mid", CubeListBuilder.create().texOffs(2, 91).mirror().addBox(-2.800F, -3.400F, -3.200F, 5.500F, 7.500F, 6.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.600F, 6.600F, 0.600F, 0.1600F, 0.0000F, -0.0800F));
        b_leg_r_thigh.addOrReplaceChild("leg_r_thigh_thorn1", CubeListBuilder.create().texOffs(114, 132).addBox(-0.750F, -1.200F, -0.750F, 1.500F, 2.500F, 1.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(3.800F, 1.800F, -1.600F, 0.2000F, 0.0000F, -1.0000F));
        b_leg_r_thigh.addOrReplaceChild("leg_r_thigh_thorn2", CubeListBuilder.create().texOffs(122, 132).addBox(-0.700F, -1.100F, -0.700F, 1.500F, 2.000F, 1.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(3.400F, 4.800F, 2.000F, -0.2500F, 0.0000F, -0.9500F));
        PartDefinition b_leg_r_shin = b_leg_r_thigh.addOrReplaceChild("leg_r_shin", CubeListBuilder.create(), PartPose.offset(0.000F, 10.500F, 0.800F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_up", CubeListBuilder.create().texOffs(138, 107).mirror().addBox(-2.400F, -3.200F, -2.500F, 5.000F, 6.500F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 2.600F, 0.200F, -0.1200F, 0.0000F, 0.0000F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_flare", CubeListBuilder.create().texOffs(127, 91).mirror().addBox(-3.400F, -2.900F, -3.400F, 7.000F, 6.000F, 7.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.400F, 7.000F, -0.600F, -0.0800F, 0.0000F, 0.0000F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_cuff_f", CubeListBuilder.create().texOffs(2, 132).mirror().addBox(-3.600F, -1.400F, -1.400F, 7.000F, 3.000F, 3.000F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(0.400F, 9.600F, -3.600F, 0.3800F, 0.0000F, 0.0000F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_cuff_b", CubeListBuilder.create().texOffs(24, 132).mirror().addBox(-3.400F, -1.400F, -1.400F, 7.000F, 3.000F, 3.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.400F, 9.500F, 2.200F, -0.3400F, 0.0000F, 0.0000F));
        b_leg_r_shin.addOrReplaceChild("leg_r_shin_thorn", CubeListBuilder.create().texOffs(122, 132).addBox(-0.650F, -1.000F, -0.650F, 1.500F, 2.000F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.000F, 5.600F, -1.000F, 0.1500F, 0.0000F, -1.0000F));
        PartDefinition b_leg_r_foot = b_leg_r_shin.addOrReplaceChild("leg_r_foot", CubeListBuilder.create(), PartPose.offset(0.000F, 10.500F, -1.300F));
        b_leg_r_foot.addOrReplaceChild("leg_r_foot_pad", CubeListBuilder.create().texOffs(19, 121).mirror().addBox(-3.200F, -1.100F, -3.000F, 6.500F, 2.000F, 6.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 0.500F, -1.200F, 0.1000F, 0.0000F, 0.0000F));
        b_leg_r_foot.addOrReplaceChild("leg_r_foot_toe_c", CubeListBuilder.create().texOffs(115, 121).mirror().addBox(-1.900F, -1.300F, -2.600F, 4.000F, 2.500F, 5.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.400F, 1.500F, -5.000F, 0.1000F, 0.0000F, 0.0000F));
        b_leg_r_foot.addOrReplaceChild("leg_r_foot_toe_l", CubeListBuilder.create().texOffs(231, 121).mirror().addBox(-1.600F, -1.200F, -2.300F, 3.000F, 2.500F, 4.500F, new CubeDeformation(inflate + 0.024F)), PartPose.offsetAndRotation(-2.200F, 1.500F, -4.000F, 0.1000F, -0.4400F, 0.0000F));
        b_leg_r_foot.addOrReplaceChild("leg_r_foot_toe_r", CubeListBuilder.create().texOffs(231, 121).mirror().addBox(-1.600F, -1.200F, -2.300F, 3.000F, 2.500F, 4.500F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(3.000F, 1.500F, -4.000F, 0.1000F, 0.4400F, 0.0000F));
        b_leg_r_foot.addOrReplaceChild("leg_r_foot_heel", CubeListBuilder.create().texOffs(176, 121).mirror().addBox(-2.200F, -1.200F, -2.000F, 4.500F, 2.500F, 4.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 1.400F, 3.400F, -0.1000F, 0.0000F, 0.0000F));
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
