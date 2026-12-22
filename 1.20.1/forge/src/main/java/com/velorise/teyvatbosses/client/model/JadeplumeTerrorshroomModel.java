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
 * Upgraded 27-bone model for Boss #7 Jadeplume Terrorshroom.
 * Preserves the original sculpted alpha-cutout tail fan while upgrading the plump mushroom body,
 * layered upturned wings, swept crest with curling tendrils, and flared mushroom-stalk legs
 * on a unified 1024x1024 atlas.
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
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.11F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = build_root(rootDef, inflate);
        PartDefinition b_pelvis = build_pelvis(b_root, inflate);
        PartDefinition b_torso = build_torso(b_pelvis, inflate);
        PartDefinition b_chest = build_chest(b_torso, inflate);
        PartDefinition b_neck_1 = build_neck_1(b_chest, inflate);
        PartDefinition b_neck_2 = build_neck_2(b_neck_1, inflate);
        PartDefinition b_head = build_head(b_neck_2, inflate);
        PartDefinition b_jaw = build_jaw(b_head, inflate);
        PartDefinition b_crest_cap = build_crest_cap(b_head, inflate);
        PartDefinition b_wing_l_base = build_wing_l_base(b_chest, inflate);
        PartDefinition b_wing_r_base = build_wing_r_base(b_chest, inflate);
        PartDefinition b_tail_fan_root = build_tail_fan_root(b_torso, inflate);
        PartDefinition b_feather_c = build_feather_c(b_tail_fan_root, inflate);
        PartDefinition b_feather_l1 = build_feather_l1(b_tail_fan_root, inflate);
        PartDefinition b_feather_r1 = build_feather_r1(b_tail_fan_root, inflate);
        PartDefinition b_feather_l2 = build_feather_l2(b_tail_fan_root, inflate);
        PartDefinition b_feather_r2 = build_feather_r2(b_tail_fan_root, inflate);
        PartDefinition b_feather_l3 = build_feather_l3(b_tail_fan_root, inflate);
        PartDefinition b_feather_r3 = build_feather_r3(b_tail_fan_root, inflate);
        PartDefinition b_web_l2 = build_web_l2(b_tail_fan_root, inflate);
        PartDefinition b_web_r2 = build_web_r2(b_tail_fan_root, inflate);
        PartDefinition b_leg_l_thigh = build_leg_l_thigh(b_pelvis, inflate);
        PartDefinition b_leg_l_shin = build_leg_l_shin(b_leg_l_thigh, inflate);
        PartDefinition b_leg_l_foot = build_leg_l_foot(b_leg_l_shin, inflate);
        PartDefinition b_leg_r_thigh = build_leg_r_thigh(b_pelvis, inflate);
        PartDefinition b_leg_r_shin = build_leg_r_shin(b_leg_r_thigh, inflate);
        PartDefinition b_leg_r_foot = build_leg_r_foot(b_leg_r_shin, inflate);
        return LayerDefinition.create(mesh, 1024, 1024);
    }

    private static PartDefinition build_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("root", CubeListBuilder.create()
                , PartPose.offset(0.000F, 24.000F, 0.000F));
        return part;
    }
    private static PartDefinition build_pelvis(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("pelvis", CubeListBuilder.create()
                .texOffs(346, 260).addBox(-7.200F, -4.800F, -6.100F, 14.400F, 8.600F, 12.600F, new CubeDeformation(inflate + 0.000F))
                , PartPose.offset(0.000F, -24.500F, 1.000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(854, 260).addBox(-5.800F, -2.600F, -5.300F, 11.600F, 5.200F, 10.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 2.700F, -0.600F, 0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(768, 292).addBox(-6.000F, -3.700F, -2.900F, 12.000F, 7.400F, 5.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -2.300F, 6.400F, -0.1745F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(114, 310).addBox(-4.400F, -1.700F, -4.300F, 8.800F, 3.400F, 8.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, 4.100F, 1.200F, 0.1745F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(500, 260).addBox(-2.100F, -3.800F, -5.200F, 4.200F, 7.600F, 10.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-7.000F, 0.100F, 0.200F, 0.0000F, 0.0000F, 0.1745F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(466, 260).addBox(-2.100F, -3.800F, -5.200F, 4.200F, 7.600F, 10.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(7.000F, 0.100F, 0.200F, 0.0000F, 0.0000F, -0.1745F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(266, 310).addBox(-2.200F, -2.500F, -3.800F, 4.400F, 5.000F, 7.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.400F, -3.100F, 4.200F, -0.1396F, 0.2094F, 0.2793F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(238, 310).addBox(-2.200F, -2.500F, -3.800F, 4.400F, 5.000F, 7.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(6.400F, -3.100F, 4.200F, -0.1396F, -0.2094F, -0.2793F));
        return part;
    }
    private static PartDefinition build_torso(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("torso", CubeListBuilder.create()
                , PartPose.offset(0.000F, -1.500F, 0.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(4, 260).addBox(-7.900F, -6.100F, -8.400F, 15.800F, 12.200F, 16.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -2.600F, -1.300F, 0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(218, 260).addBox(-6.700F, -3.600F, -7.100F, 13.400F, 7.200F, 14.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 2.600F, -3.300F, 0.1745F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(404, 260).addBox(-7.100F, -2.400F, -7.400F, 14.200F, 4.800F, 14.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -8.400F, 0.100F, 0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(754, 260).addBox(-5.600F, -1.600F, -6.300F, 11.200F, 3.200F, 12.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -9.800F, 0.900F, 0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(438, 292).addBox(-6.800F, -4.400F, -2.700F, 13.600F, 8.800F, 5.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -5.000F, 7.100F, -0.2094F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(416, 326).addBox(-5.700F, -2.100F, -2.300F, 11.400F, 4.200F, 4.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, -7.800F, 7.700F, -0.3142F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(176, 260).addBox(-2.100F, -5.200F, -7.100F, 4.200F, 10.400F, 14.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.600F, -1.800F, -1.500F, 0.1047F, 0.0000F, 0.1396F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(134, 260).addBox(-2.100F, -5.200F, -7.100F, 4.200F, 10.400F, 14.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(7.600F, -1.800F, -1.500F, 0.1047F, 0.0000F, -0.1396F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(42, 292).addBox(-2.600F, -1.900F, -5.900F, 5.200F, 3.800F, 11.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-6.600F, -7.800F, -1.100F, 0.1396F, -0.1745F, 0.2793F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(4, 292).addBox(-2.600F, -1.900F, -5.900F, 5.200F, 3.800F, 11.800F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(6.600F, -7.800F, -1.100F, 0.1396F, 0.1745F, -0.2793F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(512, 292).addBox(-2.300F, -2.200F, -4.800F, 4.600F, 4.400F, 9.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-7.200F, -5.600F, 3.300F, -0.1047F, -0.2094F, 0.3142F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(480, 292).addBox(-2.300F, -2.200F, -4.800F, 4.600F, 4.400F, 9.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(7.200F, -5.600F, 3.300F, -0.1047F, 0.2094F, -0.3142F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(186, 292).addBox(-1.100F, -1.400F, -6.200F, 2.200F, 2.800F, 12.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-8.000F, -4.000F, -0.300F, 0.1047F, -0.1396F, 0.2443F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(152, 292).addBox(-1.100F, -1.400F, -6.200F, 2.200F, 2.800F, 12.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(8.000F, -4.000F, -0.300F, 0.1047F, 0.1396F, -0.2443F));
        return part;
    }
    private static PartDefinition build_chest(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("chest", CubeListBuilder.create()
                , PartPose.offset(0.000F, -3.000F, -6.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(72, 260).addBox(-8.100F, -6.800F, -6.200F, 16.200F, 13.600F, 12.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.800F, -2.800F, 0.2094F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(576, 260).addBox(-6.600F, -5.700F, -2.900F, 13.200F, 11.400F, 5.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.600F, -8.400F, 0.2793F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(806, 260).addBox(-6.200F, -3.400F, -4.900F, 12.400F, 6.800F, 9.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 4.600F, -5.200F, 0.4189F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(966, 260).addBox(-6.400F, -3.400F, -4.300F, 12.800F, 6.800F, 8.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -7.200F, -5.400F, 0.3142F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(152, 310).addBox(-4.900F, -4.500F, -1.600F, 9.800F, 9.000F, 3.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -5.400F, -9.600F, 0.2443F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(388, 292).addBox(-7.200F, -2.600F, -4.100F, 14.400F, 5.200F, 8.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, -6.800F, 0.400F, 0.2443F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(312, 260).addBox(-2.200F, -5.900F, -5.300F, 4.400F, 11.800F, 10.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.400F, -1.400F, -3.400F, 0.2094F, 0.2443F, 0.1396F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(278, 260).addBox(-2.200F, -5.900F, -5.300F, 4.400F, 11.800F, 10.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(7.400F, -1.400F, -3.400F, 0.2094F, -0.2443F, -0.1396F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(362, 292).addBox(-2.600F, -4.800F, -2.600F, 5.200F, 9.600F, 5.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-5.600F, -1.600F, -7.600F, 0.2443F, 0.4189F, 0.1745F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(336, 292).addBox(-2.600F, -4.800F, -2.600F, 5.200F, 9.600F, 5.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(5.600F, -1.600F, -7.600F, 0.2443F, -0.4189F, -0.1745F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(942, 292).addBox(-2.600F, -2.400F, -4.200F, 5.200F, 4.800F, 8.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-7.200F, -5.800F, -1.200F, 0.2094F, 0.2443F, 0.2793F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(910, 292).addBox(-2.600F, -2.400F, -4.200F, 5.200F, 4.800F, 8.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(7.200F, -5.800F, -1.200F, 0.2094F, -0.2443F, -0.2793F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(520, 310).addBox(-2.100F, -3.700F, -2.100F, 4.200F, 7.400F, 4.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.400F, -6.200F, -7.600F, 0.2793F, 0.3840F, 0.2094F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(498, 310).addBox(-2.100F, -3.700F, -2.100F, 4.200F, 7.400F, 4.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(5.400F, -6.200F, -7.600F, 0.2793F, -0.3840F, -0.2094F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(60, 310).addBox(-2.100F, -2.600F, -3.900F, 4.200F, 5.200F, 7.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-8.000F, -3.800F, 0.600F, 0.1047F, 0.1745F, 0.2443F));
        part.addOrReplaceChild("c_15", CubeListBuilder.create().texOffs(32, 310).addBox(-2.100F, -2.600F, -3.900F, 4.200F, 5.200F, 7.800F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(8.000F, -3.800F, 0.600F, 0.1047F, -0.1745F, -0.2443F));
        part.addOrReplaceChild("c_16", CubeListBuilder.create().texOffs(424, 310).addBox(-2.400F, -2.700F, -3.200F, 4.800F, 5.400F, 6.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-6.200F, 2.800F, -7.000F, 0.3840F, 0.3142F, 0.2443F));
        part.addOrReplaceChild("c_17", CubeListBuilder.create().texOffs(398, 310).addBox(-2.400F, -2.700F, -3.200F, 4.800F, 5.400F, 6.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(6.200F, 2.800F, -7.000F, 0.3840F, -0.3142F, -0.2443F));
        part.addOrReplaceChild("c_18", CubeListBuilder.create().texOffs(260, 326).addBox(-2.200F, -2.300F, -2.900F, 4.400F, 4.600F, 5.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.200F, -8.800F, -5.800F, 0.3142F, 0.2793F, 0.2094F));
        part.addOrReplaceChild("c_19", CubeListBuilder.create().texOffs(236, 326).addBox(-2.200F, -2.300F, -2.900F, 4.400F, 4.600F, 5.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(5.200F, -8.800F, -5.800F, 0.3142F, -0.2793F, -0.2094F));
        return part;
    }
    private static PartDefinition build_neck_1(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("neck_1", CubeListBuilder.create()
                , PartPose.offset(0.000F, -5.000F, -7.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(534, 260).addBox(-5.200F, -4.100F, -4.400F, 10.400F, 8.200F, 8.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -3.800F, -0.500F, 0.2094F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(186, 326).addBox(-4.100F, -3.800F, -1.400F, 8.200F, 7.600F, 2.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -3.400F, -4.300F, 0.2443F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(832, 310).addBox(-4.500F, -3.700F, -1.600F, 9.000F, 7.400F, 3.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -4.600F, 3.700F, 0.1745F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(88, 326).addBox(-5.500F, -1.700F, -3.100F, 11.000F, 3.400F, 6.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -0.600F, -3.100F, 0.3491F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(744, 292).addBox(-1.600F, -3.800F, -3.300F, 3.200F, 7.600F, 6.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-5.000F, -3.800F, -0.900F, 0.2094F, 0.2793F, 0.1396F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(720, 292).addBox(-1.600F, -3.800F, -3.300F, 3.200F, 7.600F, 6.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(5.000F, -3.800F, -0.900F, 0.2094F, -0.2793F, -0.1396F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(54, 326).addBox(-1.200F, -4.100F, -1.100F, 2.400F, 8.200F, 2.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.200F, -0.600F, -3.300F, 0.3142F, 0.2094F, -0.2443F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(40, 326).addBox(-1.200F, -4.100F, -1.100F, 2.400F, 8.200F, 2.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(5.200F, -0.600F, -3.300F, 0.3142F, -0.2094F, 0.2443F));
        return part;
    }
    private static PartDefinition build_neck_2(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("neck_2", CubeListBuilder.create()
                , PartPose.offset(0.000F, -7.500F, -1.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(116, 292).addBox(-4.300F, -3.700F, -3.900F, 8.600F, 7.400F, 7.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -2.900F, -0.200F, 0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(452, 326).addBox(-3.300F, -3.400F, -1.200F, 6.600F, 6.800F, 2.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -2.500F, -3.600F, 0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(212, 326).addBox(-3.800F, -3.600F, -1.500F, 7.600F, 7.200F, 3.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -3.500F, 3.800F, 0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(602, 310).addBox(-4.900F, -1.600F, -3.700F, 9.800F, 3.200F, 7.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, 0.100F, -0.600F, 0.1745F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(562, 310).addBox(-1.300F, -3.400F, -2.900F, 2.600F, 6.800F, 5.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-4.200F, -2.700F, -0.400F, 0.1047F, 0.2443F, 0.1047F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(542, 310).addBox(-1.300F, -3.400F, -2.900F, 2.600F, 6.800F, 5.800F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(4.200F, -2.700F, -0.400F, 0.1047F, -0.2443F, -0.1047F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(634, 326).addBox(-1.100F, -3.700F, -1.000F, 2.200F, 7.400F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-4.400F, -0.100F, -2.600F, 0.2443F, 0.2443F, -0.1745F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(622, 326).addBox(-1.100F, -3.700F, -1.000F, 2.200F, 7.400F, 2.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.400F, -0.100F, -2.600F, 0.2443F, -0.2443F, 0.1745F));
        return part;
    }
    private static PartDefinition build_head(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(80, 292).addBox(-3.800F, -4.700F, -4.300F, 7.600F, 6.600F, 8.400F, new CubeDeformation(inflate + 0.000F))
                , PartPose.offset(0.000F, -6.500F, -0.500F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(158, 326).addBox(-3.400F, -2.400F, -2.600F, 6.800F, 4.800F, 5.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.200F, -2.300F, 0.0698F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(126, 326).addBox(-3.200F, -1.400F, -3.800F, 6.400F, 2.800F, 7.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -4.600F, 0.100F, -0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(822, 326).addBox(-2.100F, -1.700F, -2.200F, 4.200F, 3.400F, 4.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -0.200F, -5.700F, 0.1745F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(210, 340).addBox(-1.500F, -1.300F, -2.000F, 3.000F, 2.600F, 4.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.600F, -8.900F, 0.3491F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(242, 340).addBox(-0.900F, -0.900F, -1.600F, 1.800F, 1.800F, 3.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, 2.000F, -11.500F, 0.5934F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(284, 340).addBox(-0.700F, -0.900F, -1.200F, 1.400F, 1.800F, 2.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.800F, -1.200F, -3.300F, 0.0000F, -0.2443F, 0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(272, 340).addBox(-0.700F, -0.900F, -1.200F, 1.400F, 1.800F, 2.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(3.800F, -1.200F, -3.300F, 0.0000F, 0.2443F, 0.0000F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(40, 340).addBox(-0.900F, -0.800F, -2.800F, 1.800F, 1.600F, 5.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-3.600F, -2.600F, -2.500F, -0.1396F, -0.1745F, 0.0000F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(22, 340).addBox(-0.900F, -0.800F, -2.800F, 1.800F, 1.600F, 5.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(3.600F, -2.600F, -2.500F, -0.1396F, 0.1745F, 0.0000F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(574, 326).addBox(-1.100F, -1.800F, -2.800F, 2.200F, 3.600F, 5.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-4.200F, 0.800F, -0.700F, 0.1047F, -0.2094F, 0.2094F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(554, 326).addBox(-1.100F, -1.800F, -2.800F, 2.200F, 3.600F, 5.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(4.200F, 0.800F, -0.700F, 0.1047F, 0.2094F, -0.2094F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(592, 310).addBox(-1.000F, -5.032F, -0.900F, 2.000F, 10.063F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-4.800F, 4.800F, -3.000F, 0.0243F, 0.0000F, 0.2450F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(582, 310).addBox(-1.000F, -5.032F, -0.900F, 2.000F, 10.063F, 1.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.800F, 4.800F, -3.000F, 0.0243F, -0.0000F, -0.2450F));
        return part;
    }
    private static PartDefinition build_jaw(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(256, 340).addBox(-1.900F, -0.300F, -2.100F, 3.800F, 2.000F, 2.800F, new CubeDeformation(inflate + 0.004F))
                , PartPose.offset(0.000F, 1.500F, -2.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(154, 340).addBox(-1.700F, -0.900F, -2.200F, 3.400F, 1.800F, 4.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.100F, -2.900F, 0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(226, 340).addBox(-1.100F, -0.700F, -1.700F, 2.200F, 1.400F, 3.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 0.700F, -6.100F, 0.2443F, 0.0000F, 0.0000F));
        return part;
    }
    private static PartDefinition build_crest_cap(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("crest_cap", CubeListBuilder.create()
                , PartPose.offset(0.000F, -3.000F, 0.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(878, 292).addBox(-3.100F, -2.700F, -3.800F, 6.200F, 5.400F, 7.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -2.200F, -0.200F, -0.3840F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(88, 310).addBox(-2.500F, -3.200F, -3.200F, 5.000F, 6.400F, 6.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -6.400F, 2.000F, -0.5934F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(350, 326).addBox(-1.800F, -3.000F, -2.500F, 3.600F, 6.000F, 5.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -10.600F, 4.800F, -0.7679F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(876, 326).addBox(-1.100F, -2.400F, -1.700F, 2.200F, 4.800F, 3.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -13.800F, 7.800F, -0.9425F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(402, 326).addBox(-1.100F, -3.800F, -1.100F, 2.200F, 7.600F, 2.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -5.200F, -0.400F, -0.4887F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(328, 326).addBox(-2.300F, -2.600F, -2.200F, 4.600F, 5.200F, 4.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, -3.400F, 4.200F, -0.6632F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(22, 326).addBox(-1.200F, -3.400F, -2.500F, 2.400F, 6.800F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.200F, -3.600F, 1.400F, -0.4538F, -0.2793F, -0.2443F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(4, 326).addBox(-1.200F, -3.400F, -2.500F, 2.400F, 6.800F, 5.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(3.200F, -3.600F, 1.400F, -0.4538F, 0.2793F, 0.2443F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(608, 326).addBox(-0.900F, -2.700F, -1.800F, 1.800F, 5.400F, 3.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-3.600F, -1.800F, -0.600F, -0.3142F, -0.3491F, -0.1745F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(594, 326).addBox(-0.900F, -2.700F, -1.800F, 1.800F, 5.400F, 3.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(3.600F, -1.800F, -0.600F, -0.3142F, 0.3491F, 0.1745F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(78, 326).addBox(-0.900F, -4.654F, -0.900F, 1.800F, 9.309F, 1.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-3.600F, -5.300F, 1.400F, -0.4403F, 0.0000F, -0.2379F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(68, 326).addBox(-0.900F, -4.654F, -0.900F, 1.800F, 9.309F, 1.800F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(3.600F, -5.300F, 1.400F, -0.4403F, -0.0000F, 0.2379F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(656, 326).addBox(-0.900F, -3.742F, -0.900F, 1.800F, 7.484F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.300F, -10.100F, 5.400F, -0.9409F, 0.0000F, -0.5404F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(646, 326).addBox(-0.900F, -3.742F, -0.900F, 1.800F, 7.484F, 1.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(5.300F, -10.100F, 5.400F, -0.9409F, -0.0000F, 0.5404F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(906, 326).addBox(-1.100F, -2.925F, -1.100F, 2.200F, 5.851F, 2.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-5.700F, -9.900F, 9.300F, -0.7025F, 0.0000F, 2.8555F));
        part.addOrReplaceChild("c_15", CubeListBuilder.create().texOffs(892, 326).addBox(-1.100F, -2.925F, -1.100F, 2.200F, 5.851F, 2.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(5.700F, -9.900F, 9.300F, -0.7025F, -0.0000F, -2.8555F));
        return part;
    }
    private static PartDefinition build_wing_l_base(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_l_base", CubeListBuilder.create()
                , PartPose.offset(-7.600F, -0.000F, -4.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(720, 260).addBox(-2.100F, -3.100F, -5.042F, 4.200F, 6.200F, 10.083F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.400F, -2.400F, 3.000F, -0.2403F, -0.2985F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(934, 260).addBox(-1.800F, -3.000F, -5.008F, 3.600F, 6.000F, 10.016F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-4.100F, -2.000F, 10.300F, 0.1466F, -0.1733F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(308, 292).addBox(-1.400F, -2.600F, -4.822F, 2.800F, 5.200F, 9.643F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-4.900F, -4.900F, 16.900F, 0.6212F, -0.0935F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(474, 310).addBox(-1.000F, -1.800F, -4.157F, 2.000F, 3.600F, 8.314F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-4.900F, -9.400F, 21.700F, 0.8680F, 0.0454F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(4, 310).addBox(-1.200F, -1.600F, -4.926F, 2.400F, 3.200F, 9.852F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-3.200F, 1.400F, 4.000F, -0.1962F, -0.2510F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(210, 310).addBox(-1.100F, -1.400F, -4.840F, 2.200F, 2.800F, 9.681F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-4.500F, 1.300F, 11.200F, 0.2250F, -0.1276F, 0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(634, 292).addBox(-1.800F, -2.400F, -4.988F, 3.600F, 4.800F, 9.976F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.700F, 3.100F, 5.800F, -0.1185F, -0.2161F, 0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(692, 292).addBox(-1.400F, -2.200F, -4.815F, 2.800F, 4.400F, 9.630F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-3.800F, 2.100F, 13.200F, 0.3831F, -0.1077F, 0.0000F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(888, 310).addBox(-2.300F, -1.800F, -3.926F, 4.600F, 3.600F, 7.852F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-1.900F, -4.900F, 2.000F, -0.1508F, -0.3410F, 0.0000F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(574, 292).addBox(-0.800F, -1.100F, -5.920F, 1.600F, 2.200F, 11.839F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-3.800F, -2.000F, 6.900F, -0.0393F, -0.1974F, 0.0000F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(988, 310).addBox(-1.200F, -2.000F, -3.917F, 2.400F, 4.000F, 7.834F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-5.300F, -2.600F, 16.200F, 0.5732F, -0.2536F, 0.0000F));
        return part;
    }
    private static PartDefinition build_wing_r_base(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_r_base", CubeListBuilder.create()
                , PartPose.offset(7.600F, -0.000F, -4.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(686, 260).addBox(-2.100F, -3.100F, -5.042F, 4.200F, 6.200F, 10.083F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.400F, -2.400F, 3.000F, -0.2403F, 0.2985F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(902, 260).addBox(-1.800F, -3.000F, -5.008F, 3.600F, 6.000F, 10.016F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.100F, -2.000F, 10.300F, 0.1466F, 0.1733F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(280, 292).addBox(-1.400F, -2.600F, -4.822F, 2.800F, 5.200F, 9.643F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(4.900F, -4.900F, 16.900F, 0.6212F, 0.0935F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(450, 310).addBox(-1.000F, -1.800F, -4.157F, 2.000F, 3.600F, 8.314F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(4.900F, -9.400F, 21.700F, 0.8680F, -0.0454F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(974, 292).addBox(-1.200F, -1.600F, -4.926F, 2.400F, 3.200F, 9.852F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(3.200F, 1.400F, 4.000F, -0.1962F, 0.2510F, -0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(182, 310).addBox(-1.100F, -1.400F, -4.840F, 2.200F, 2.800F, 9.681F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(4.500F, 1.300F, 11.200F, 0.2250F, 0.1276F, -0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(604, 292).addBox(-1.800F, -2.400F, -4.988F, 3.600F, 4.800F, 9.976F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.700F, 3.100F, 5.800F, -0.1185F, 0.2161F, -0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(664, 292).addBox(-1.400F, -2.200F, -4.815F, 2.800F, 4.400F, 9.630F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(3.800F, 2.100F, 13.200F, 0.3831F, 0.1077F, -0.0000F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(860, 310).addBox(-2.300F, -1.800F, -3.926F, 4.600F, 3.600F, 7.852F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(1.900F, -4.900F, 2.000F, -0.1508F, 0.3410F, -0.0000F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(544, 292).addBox(-0.800F, -1.100F, -5.920F, 1.600F, 2.200F, 11.839F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(3.800F, -2.000F, 6.900F, -0.0393F, 0.1974F, -0.0000F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(964, 310).addBox(-1.200F, -2.000F, -3.917F, 2.400F, 4.000F, 7.834F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(5.300F, -2.600F, 16.200F, 0.5732F, 0.2536F, -0.0000F));
        return part;
    }
    private static PartDefinition build_leg_l_thigh(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("leg_l_thigh", CubeListBuilder.create()
                .texOffs(804, 310).addBox(-3.400F, 8.200F, -2.200F, 5.600F, 4.600F, 6.400F, new CubeDeformation(inflate + 0.010F))
                , PartPose.offset(-6.800F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(652, 260).addBox(-3.400F, -4.100F, -4.100F, 6.800F, 8.200F, 8.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 1.500F, 0.200F, 0.1396F, 0.0000F, 0.1047F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(250, 292).addBox(-2.900F, -3.800F, -3.600F, 5.800F, 7.600F, 7.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-0.600F, 6.900F, 0.600F, 0.1745F, 0.0000F, 0.0698F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(842, 292).addBox(-3.800F, -2.300F, -4.400F, 7.600F, 4.600F, 8.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-0.800F, -0.500F, 0.400F, 0.1047F, 0.0000F, 0.1745F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(534, 326).addBox(-2.600F, -3.200F, -1.500F, 5.200F, 6.400F, 3.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-0.600F, 2.700F, -3.400F, 0.2443F, 0.2094F, 0.1047F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(494, 326).addBox(-2.700F, -3.100F, -1.500F, 5.400F, 6.200F, 3.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-0.600F, 3.100F, 4.000F, -0.1047F, -0.1745F, 0.1396F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(386, 326).addBox(-0.900F, -2.600F, -2.400F, 1.800F, 5.200F, 4.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.600F, 5.100F, 0.200F, 0.1396F, 0.0000F, 0.1047F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(4, 340).addBox(-2.500F, -2.100F, -1.300F, 5.000F, 4.200F, 2.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-0.600F, 10.100F, -1.800F, 0.2094F, 0.0000F, 0.0000F));
        return part;
    }
    private static PartDefinition build_leg_l_shin(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("leg_l_shin", CubeListBuilder.create()
                .texOffs(742, 310).addBox(-4.000F, 7.200F, -4.600F, 7.200F, 4.000F, 7.200F, new CubeDeformation(inflate + 0.004F))
                , PartPose.offset(0.000F, 10.500F, 0.800F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(372, 310).addBox(-2.600F, -3.400F, -2.800F, 5.200F, 6.800F, 5.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 2.600F, 0.200F, -0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(320, 310).addBox(-2.800F, -3.100F, -2.900F, 5.600F, 6.200F, 5.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-0.400F, 6.600F, -0.600F, -0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(130, 340).addBox(-3.800F, -1.700F, -1.400F, 7.600F, 3.400F, 2.800F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-0.400F, 9.600F, -4.200F, 0.3142F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(82, 340).addBox(-3.600F, -1.700F, -1.400F, 7.200F, 3.400F, 2.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-0.400F, 9.400F, 2.200F, -0.3142F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(940, 310).addBox(-1.400F, -1.700F, -3.600F, 2.800F, 3.400F, 7.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-3.600F, 9.600F, -1.000F, 0.0000F, 0.0000F, 0.3142F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(306, 326).addBox(-1.300F, -1.600F, -3.400F, 2.600F, 3.200F, 6.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.800F, 9.600F, -1.000F, 0.0000F, 0.0000F, -0.3142F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(860, 326).addBox(-1.800F, -2.800F, -1.100F, 3.600F, 5.600F, 2.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-0.400F, 5.400F, -3.400F, -0.1047F, 0.0000F, 0.0000F));
        return part;
    }
    private static PartDefinition build_leg_l_foot(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("leg_l_foot", CubeListBuilder.create()
                .texOffs(674, 310).addBox(-4.100F, -0.100F, -3.700F, 7.400F, 3.200F, 7.600F, new CubeDeformation(inflate + 0.000F))
                .texOffs(696, 326).addBox(-3.700F, 1.900F, -3.400F, 6.600F, 1.600F, 7.000F, new CubeDeformation(inflate + 0.002F))
                , PartPose.offset(0.000F, 10.500F, -1.300F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(800, 326).addBox(-1.700F, -1.400F, -2.600F, 3.400F, 2.800F, 5.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-0.400F, 1.700F, -5.100F, 0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(974, 326).addBox(-1.500F, -1.300F, -2.400F, 3.000F, 2.600F, 4.800F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-3.200F, 1.700F, -4.100F, 0.1047F, -0.4189F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(938, 326).addBox(-1.500F, -1.300F, -2.400F, 3.000F, 2.600F, 4.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(2.200F, 1.700F, -4.100F, 0.1047F, 0.4189F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(192, 340).addBox(-1.900F, -1.300F, -2.000F, 3.800F, 2.600F, 4.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-0.400F, 1.500F, 4.700F, -0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(752, 326).addBox(-3.000F, -1.100F, -2.700F, 6.000F, 2.200F, 5.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.400F, 0.300F, -1.700F, 0.1396F, 0.0000F, 0.0000F));
        return part;
    }
    private static PartDefinition build_leg_r_thigh(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("leg_r_thigh", CubeListBuilder.create()
                .texOffs(776, 310).addBox(-2.200F, 8.200F, -2.200F, 5.600F, 4.600F, 6.400F, new CubeDeformation(inflate + 0.010F))
                , PartPose.offset(6.800F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(618, 260).addBox(-3.400F, -4.100F, -4.100F, 6.800F, 8.200F, 8.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 1.500F, 0.200F, 0.1396F, 0.0000F, -0.1047F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(220, 292).addBox(-2.900F, -3.800F, -3.600F, 5.800F, 7.600F, 7.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.600F, 6.900F, 0.600F, 0.1745F, 0.0000F, -0.0698F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(806, 292).addBox(-3.800F, -2.300F, -4.400F, 7.600F, 4.600F, 8.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.800F, -0.500F, 0.400F, 0.1047F, 0.0000F, -0.1745F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(514, 326).addBox(-2.600F, -3.200F, -1.500F, 5.200F, 6.400F, 3.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.600F, 2.700F, -3.400F, 0.2443F, -0.2094F, -0.1047F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(474, 326).addBox(-2.700F, -3.100F, -1.500F, 5.400F, 6.200F, 3.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.600F, 3.100F, 4.000F, -0.1047F, 0.1745F, -0.1396F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(370, 326).addBox(-0.900F, -2.600F, -2.400F, 1.800F, 5.200F, 4.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.600F, 5.100F, 0.200F, 0.1396F, 0.0000F, -0.1047F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(992, 326).addBox(-2.500F, -2.100F, -1.300F, 5.000F, 4.200F, 2.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.600F, 10.100F, -1.800F, 0.2094F, 0.0000F, 0.0000F));
        return part;
    }
    private static PartDefinition build_leg_r_shin(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("leg_r_shin", CubeListBuilder.create()
                .texOffs(708, 310).addBox(-3.200F, 7.200F, -4.600F, 7.200F, 4.000F, 7.200F, new CubeDeformation(inflate + 0.004F))
                , PartPose.offset(0.000F, 10.500F, 0.800F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(346, 310).addBox(-2.600F, -3.400F, -2.800F, 5.200F, 6.800F, 5.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 2.600F, 0.200F, -0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(294, 310).addBox(-2.800F, -3.100F, -2.900F, 5.600F, 6.200F, 5.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.400F, 6.600F, -0.600F, -0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(106, 340).addBox(-3.800F, -1.700F, -1.400F, 7.600F, 3.400F, 2.800F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.400F, 9.600F, -4.200F, 0.3142F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(58, 340).addBox(-3.600F, -1.700F, -1.400F, 7.200F, 3.400F, 2.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.400F, 9.400F, 2.200F, -0.3142F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(916, 310).addBox(-1.400F, -1.700F, -3.600F, 2.800F, 3.400F, 7.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(3.600F, 9.600F, -1.000F, 0.0000F, 0.0000F, -0.3142F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(284, 326).addBox(-1.300F, -1.600F, -3.400F, 2.600F, 3.200F, 6.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.800F, 9.600F, -1.000F, 0.0000F, 0.0000F, 0.3142F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(844, 326).addBox(-1.800F, -2.800F, -1.100F, 3.600F, 5.600F, 2.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.400F, 5.400F, -3.400F, -0.1047F, 0.0000F, 0.0000F));
        return part;
    }
    private static PartDefinition build_leg_r_foot(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("leg_r_foot", CubeListBuilder.create()
                .texOffs(640, 310).addBox(-3.300F, -0.100F, -3.700F, 7.400F, 3.200F, 7.600F, new CubeDeformation(inflate + 0.000F))
                .texOffs(666, 326).addBox(-2.900F, 1.900F, -3.400F, 6.600F, 1.600F, 7.000F, new CubeDeformation(inflate + 0.002F))
                , PartPose.offset(0.000F, 10.500F, -1.300F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(778, 326).addBox(-1.700F, -1.400F, -2.600F, 3.400F, 2.800F, 5.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.400F, 1.700F, -5.100F, 0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(956, 326).addBox(-1.500F, -1.300F, -2.400F, 3.000F, 2.600F, 4.800F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(3.200F, 1.700F, -4.100F, 0.1047F, 0.4189F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(920, 326).addBox(-1.500F, -1.300F, -2.400F, 3.000F, 2.600F, 4.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-2.200F, 1.700F, -4.100F, 0.1047F, -0.4189F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(174, 340).addBox(-1.900F, -1.300F, -2.000F, 3.800F, 2.600F, 4.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.400F, 1.500F, 4.700F, -0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(726, 326).addBox(-3.000F, -1.100F, -2.700F, 6.000F, 2.200F, 5.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.400F, 0.300F, -1.700F, 0.1396F, 0.0000F, 0.0000F));
        return part;
    }
    private static PartDefinition build_tail_fan_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("tail_fan_root", CubeListBuilder.create()
                , PartPose.offset(0.000F, -3.000F, 9.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(356, 28).addBox(-5.500F, -3.750F, -4.000F, 11.000F, 7.500F, 8.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.250F, 0.000F, -0.2793F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(910, 28).addBox(-1.600F, -4.250F, -2.750F, 3.200F, 8.500F, 5.500F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-5.600F, -2.250F, 0.250F, -0.1745F, 0.2618F, -0.3840F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(928, 28).addBox(-1.600F, -4.250F, -2.750F, 3.200F, 8.500F, 5.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(5.600F, -2.250F, 0.250F, -0.1745F, -0.2618F, 0.3840F));
        return part;
    }
    private static PartDefinition build_feather_c(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("feather_c", CubeListBuilder.create()
                , PartPose.offset(0.000F, -0.500F, 1.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(10, 170).addBox(-8.424F, -17.820F, -0.100F, 16.848F, 17.820F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.9425F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(56, 170).addBox(-9.288F, -19.440F, -0.100F, 18.576F, 19.440F, 0.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -9.979F, 13.900F, -0.4189F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(106, 170).addBox(-8.856F, -19.980F, -0.100F, 17.712F, 19.980F, 0.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -27.281F, 21.481F, 0.0698F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(362, 2).addBox(-1.800F, -17.820F, 0.200F, 3.600F, 17.820F, 2.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.9425F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(642, 2).addBox(-1.500F, -17.885F, 0.200F, 3.000F, 17.885F, 1.600F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -9.979F, 13.900F, -0.4189F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_feather_l1(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("feather_l1", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, -0.0000F, 0.1745F, -0.5934F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(154, 170).addBox(-7.800F, -16.500F, -0.100F, 15.600F, 16.500F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.9425F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(198, 170).addBox(-8.600F, -18.000F, -0.100F, 17.200F, 18.000F, 0.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -9.240F, 12.870F, -0.4189F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(244, 170).addBox(-8.200F, -18.500F, -0.100F, 16.400F, 18.500F, 0.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -25.260F, 19.890F, 0.0698F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(618, 2).addBox(-1.800F, -16.500F, 0.200F, 3.600F, 16.500F, 2.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.9425F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(986, 2).addBox(-1.500F, -16.560F, 0.200F, 3.000F, 16.560F, 1.600F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -9.240F, 12.870F, -0.4189F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_feather_r1(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("feather_r1", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, -0.0000F, -0.1745F, 0.5934F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(154, 170).addBox(-7.800F, -16.500F, -0.100F, 15.600F, 16.500F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.9425F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(198, 170).addBox(-8.600F, -18.000F, -0.100F, 17.200F, 18.000F, 0.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -9.240F, 12.870F, -0.4189F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(244, 170).addBox(-8.200F, -18.500F, -0.100F, 16.400F, 18.500F, 0.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -25.260F, 19.890F, 0.0698F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(630, 2).addBox(-1.800F, -16.500F, 0.200F, 3.600F, 16.500F, 2.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.9425F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(996, 2).addBox(-1.500F, -16.560F, 0.200F, 3.000F, 16.560F, 1.600F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -9.240F, 12.870F, -0.4189F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_feather_l2(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("feather_l2", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, -0.0000F, 0.3142F, -1.2566F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(288, 170).addBox(-7.020F, -14.850F, -0.100F, 14.040F, 14.850F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.9425F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(328, 170).addBox(-7.740F, -16.200F, -0.100F, 15.480F, 16.200F, 0.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -8.316F, 11.583F, -0.4189F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(370, 170).addBox(-7.380F, -16.650F, -0.100F, 14.760F, 16.650F, 0.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -22.734F, 17.901F, 0.0698F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(332, 28).addBox(-1.800F, -14.850F, 0.200F, 3.600F, 14.850F, 2.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.9425F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(502, 28).addBox(-1.500F, -14.904F, 0.200F, 3.000F, 14.904F, 1.600F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -8.316F, 11.583F, -0.4189F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_feather_r2(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("feather_r2", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, -0.0000F, -0.3142F, 1.2566F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(288, 170).addBox(-7.020F, -14.850F, -0.100F, 14.040F, 14.850F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.9425F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(328, 170).addBox(-7.740F, -16.200F, -0.100F, 15.480F, 16.200F, 0.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -8.316F, 11.583F, -0.4189F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(370, 170).addBox(-7.380F, -16.650F, -0.100F, 14.760F, 16.650F, 0.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -22.734F, 17.901F, 0.0698F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(344, 28).addBox(-1.800F, -14.850F, 0.200F, 3.600F, 14.850F, 2.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.9425F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(512, 28).addBox(-1.500F, -14.904F, 0.200F, 3.000F, 14.904F, 1.600F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -8.316F, 11.583F, -0.4189F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_feather_l3(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("feather_l3", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, -0.0000F, 0.0873F, -0.2967F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(10, 204).addBox(-7.980F, -17.125F, 1.400F, 15.960F, 16.625F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.8029F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(56, 204).addBox(-9.120F, -21.850F, -0.100F, 18.240F, 21.850F, 0.201F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -11.639F, 13.137F, -0.3142F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_feather_r3(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("feather_r3", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, -0.0000F, -0.0873F, 0.2967F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(10, 204).addBox(-7.980F, -17.125F, 1.400F, 15.960F, 16.625F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.8029F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(56, 204).addBox(-9.120F, -21.850F, -0.100F, 18.240F, 21.850F, 0.201F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -11.639F, 13.137F, -0.3142F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_web_l2(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("web_l2", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, -0.0000F, 0.2443F, -0.9250F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(106, 204).addBox(-6.888F, -14.850F, 1.400F, 13.776F, 14.350F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.8029F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(146, 204).addBox(-7.872F, -18.860F, -0.100F, 15.744F, 18.860F, 0.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -10.114F, 11.545F, -0.3142F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_web_r2(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("web_r2", CubeListBuilder.create()
                , PartPose.offsetAndRotation(0.000F, -0.500F, 1.000F, -0.0000F, -0.2443F, 0.9250F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(106, 204).addBox(-6.888F, -14.850F, 1.400F, 13.776F, 14.350F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.8029F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(146, 204).addBox(-7.872F, -18.860F, -0.100F, 15.744F, 18.860F, 0.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -10.114F, 11.545F, -0.3142F, 0.0000F, -0.0000F));
        return part;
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
