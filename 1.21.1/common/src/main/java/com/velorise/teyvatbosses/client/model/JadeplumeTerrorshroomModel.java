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
 * Sculpted 27-bone, 141-element model for Boss #7 Jadeplume Terrorshroom.
 * Converted 1:1 from {@code models/jadeplume_terrorshroom.bbmodel} with exact Mojang
 * {@code (-rx, +ry, -rz)} rotations and 1024x1024 repacked box-UV atlas.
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
                , PartPose.offset(0.000F, -24.500F, 1.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(46, 46).addBox(-1.200F, -2.400F, -4.350F, 2.400F, 4.800F, 8.700F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(5.600F, 0.100F, 0.850F, -0.1047F, 0.0000F, 0.3840F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(24, 46).addBox(-1.200F, -2.400F, -4.350F, 2.400F, 4.800F, 8.700F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-5.600F, 0.100F, 0.850F, -0.1047F, 0.0000F, -0.3840F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(2, 28).addBox(-5.200F, -3.400F, -5.350F, 10.400F, 6.800F, 10.700F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.300F, 0.850F, -0.1047F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_torso(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("torso", CubeListBuilder.create()
                , PartPose.offset(0.000F, -1.500F, 0.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(818, 2).addBox(-1.500F, -2.200F, -6.500F, 3.000F, 4.400F, 13.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(6.300F, -2.000F, 1.000F, -0.1396F, -0.1047F, 0.4538F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(784, 2).addBox(-1.500F, -2.200F, -6.500F, 3.000F, 4.400F, 13.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-6.300F, -2.000F, 1.000F, -0.1396F, 0.1047F, -0.4538F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(652, 2).addBox(-5.600F, -1.700F, -7.050F, 11.200F, 3.400F, 14.100F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -4.100F, 1.050F, -0.1047F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(256, 2).addBox(-1.300F, -3.600F, -6.750F, 2.600F, 7.200F, 13.500F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(6.100F, 0.200F, -0.250F, -0.1745F, 0.0000F, 0.3142F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(224, 2).addBox(-1.300F, -3.600F, -6.750F, 2.600F, 7.200F, 13.500F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(-6.100F, 0.200F, -0.250F, -0.1745F, 0.0000F, -0.3142F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(704, 2).addBox(-4.000F, -1.900F, -7.150F, 8.000F, 3.800F, 14.300F, new CubeDeformation(inflate + 0.020F)), PartPose.offsetAndRotation(0.000F, 5.300F, -2.150F, -0.2443F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(2, 2).addBox(-5.600F, -4.900F, -7.650F, 11.200F, 9.800F, 15.300F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 1.100F, -0.350F, -0.1745F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_chest(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("chest", CubeListBuilder.create()
                , PartPose.offset(0.000F, -3.000F, -6.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(440, 46).addBox(-2.400F, -9.500F, 0.000F, 4.600F, 10.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate * 0.85F)), PartPose.offsetAndRotation(7.200F, -1.000F, -4.800F, 0.4887F, -0.6632F, 0.4189F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(430, 46).addBox(-2.200F, -9.500F, 0.000F, 4.600F, 10.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate * 0.85F)), PartPose.offsetAndRotation(-7.200F, -1.000F, -4.800F, 0.4887F, 0.6632F, -0.4189F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(420, 46).addBox(-2.100F, -9.700F, 0.000F, 4.200F, 10.200F, 0.000F, new CubeDeformation(inflate, inflate, inflate * 0.85F)), PartPose.offsetAndRotation(3.500F, -2.000F, 4.600F, 0.6283F, -0.4538F, 0.3142F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(410, 46).addBox(-2.100F, -9.700F, 0.000F, 4.200F, 10.200F, 0.000F, new CubeDeformation(inflate, inflate, inflate * 0.85F)), PartPose.offsetAndRotation(-3.500F, -2.000F, 4.600F, 0.6283F, 0.4538F, -0.3142F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(352, 46).addBox(-2.100F, -10.700F, 0.000F, 4.200F, 11.200F, 0.000F, new CubeDeformation(inflate, inflate, inflate * 0.85F)), PartPose.offsetAndRotation(3.500F, -2.000F, 0.200F, 0.6283F, -0.4538F, 0.3142F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(342, 46).addBox(-2.100F, -10.700F, 0.000F, 4.200F, 11.200F, 0.000F, new CubeDeformation(inflate, inflate, inflate * 0.85F)), PartPose.offsetAndRotation(-3.500F, -2.000F, 0.200F, 0.6283F, 0.4538F, -0.3142F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(400, 46).addBox(-2.100F, -10.000F, 0.000F, 4.200F, 10.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate * 0.85F)), PartPose.offsetAndRotation(3.500F, -2.000F, -4.200F, 0.6283F, -0.4538F, 0.3142F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(390, 46).addBox(-2.100F, -10.000F, 0.000F, 4.200F, 10.500F, 0.000F, new CubeDeformation(inflate, inflate, inflate * 0.85F)), PartPose.offsetAndRotation(-3.500F, -2.000F, -4.200F, 0.6283F, 0.4538F, -0.3142F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(710, 28).addBox(-1.600F, -2.400F, -5.000F, 3.200F, 4.800F, 10.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(6.400F, 0.400F, -1.500F, -0.2793F, -0.2094F, 0.4887F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(682, 28).addBox(-1.600F, -2.400F, -5.000F, 3.200F, 4.800F, 10.000F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(-6.400F, 0.400F, -1.500F, -0.2793F, 0.2094F, -0.4887F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(522, 28).addBox(-5.400F, -1.800F, -5.600F, 10.800F, 3.600F, 11.200F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -2.000F, -1.600F, -0.2443F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(480, 28).addBox(-1.200F, -3.750F, -4.150F, 2.400F, 7.500F, 8.300F, new CubeDeformation(inflate + 0.020F)), PartPose.offsetAndRotation(5.600F, 2.250F, -3.650F, -0.4538F, -0.2094F, 0.3491F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(458, 28).addBox(-1.200F, -3.750F, -4.150F, 2.400F, 7.500F, 8.300F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.600F, 2.250F, -3.650F, -0.4538F, 0.2094F, -0.3491F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(156, 46).addBox(-3.600F, -3.150F, -2.700F, 7.200F, 6.300F, 5.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -3.650F, -9.500F, -0.4189F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(396, 28).addBox(-4.400F, -4.350F, -3.500F, 8.800F, 8.700F, 7.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.150F, -7.700F, -0.7330F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_15", CubeListBuilder.create().texOffs(374, 2).addBox(-5.400F, -4.500F, -4.850F, 10.800F, 9.000F, 9.700F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 4.000F, -3.350F, -0.4538F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_neck_1(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("neck_1", CubeListBuilder.create()
                , PartPose.offset(0.000F, -5.000F, -7.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(944, 2).addBox(-0.100F, -0.000F, -5.800F, 0.200F, 6.800F, 11.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(6.800F, -4.400F, -1.100F, -0.0000F, 0.0000F, -0.4887F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(920, 2).addBox(-0.100F, -0.000F, -5.800F, 0.200F, 6.800F, 11.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-6.800F, -4.400F, -1.100F, -0.0000F, 0.0000F, 0.4887F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(888, 46).addBox(-6.800F, -0.000F, -0.100F, 13.600F, 6.800F, 0.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -4.400F, 4.700F, 0.4887F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(860, 46).addBox(-6.800F, -0.000F, -0.100F, 13.600F, 6.800F, 0.200F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -4.400F, -6.900F, -0.4887F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(428, 28).addBox(-3.800F, -4.250F, -3.500F, 7.600F, 8.500F, 7.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -3.250F, -0.200F, -0.2443F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_neck_2(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("neck_2", CubeListBuilder.create()
                , PartPose.offset(0.000F, -7.500F, -1.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(802, 28).addBox(-0.100F, -0.000F, -4.800F, 0.200F, 5.800F, 9.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(5.400F, -1.100F, 0.000F, -0.0000F, 0.0000F, -0.3840F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(782, 28).addBox(-0.100F, -0.000F, -4.800F, 0.200F, 5.800F, 9.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-5.400F, -1.100F, 0.000F, -0.0000F, 0.0000F, 0.3840F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(938, 46).addBox(-5.400F, -0.000F, -0.100F, 10.800F, 5.800F, 0.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -1.100F, 4.800F, 0.3840F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(916, 46).addBox(-5.400F, -0.000F, -0.100F, 10.800F, 5.800F, 0.200F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -1.100F, -4.800F, -0.3840F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(964, 28).addBox(-0.100F, -0.000F, -4.000F, 0.200F, 5.200F, 8.000F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(4.300F, -4.700F, -0.200F, -0.0000F, 0.0000F, -0.3142F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(946, 28).addBox(-0.100F, -0.000F, -4.000F, 0.200F, 5.200F, 8.000F, new CubeDeformation(inflate + 0.020F)), PartPose.offsetAndRotation(-4.300F, -4.700F, -0.200F, -0.0000F, 0.0000F, 0.3142F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(978, 46).addBox(-4.300F, -0.000F, -0.100F, 8.600F, 5.200F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -4.700F, 3.800F, 0.3142F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(960, 46).addBox(-4.300F, -0.000F, -0.100F, 8.600F, 5.200F, 0.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -4.700F, -4.200F, -0.3142F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(2, 46).addBox(-2.800F, -3.750F, -2.650F, 5.600F, 7.500F, 5.300F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -3.250F, -0.150F, -0.1047F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_head(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(128, 46).addBox(-3.100F, -2.800F, -4.000F, 6.200F, 4.600F, 7.000F, new CubeDeformation(inflate + 0.004F))
                , PartPose.offset(0.000F, -6.500F, -0.500F));
        // Sculpted 3D curved cheek whiskers / streamers (4 tapered segments per side: orange -> cream-gold tip)
        part.addOrReplaceChild("w_r0", CubeListBuilder.create().texOffs(10, 148).addBox(-0.600F, 0.000F, -0.600F, 1.200F, 6.000F, 1.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(2.900F, 0.400F, -4.400F, -0.1800F, -0.1600F, -0.4200F));
        part.addOrReplaceChild("w_r1", CubeListBuilder.create().texOffs(30, 148).addBox(-0.550F, 0.000F, -0.550F, 1.100F, 6.200F, 1.100F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(5.200F, 5.500F, -5.300F, -0.1000F, -0.1200F, -0.1400F));
        part.addOrReplaceChild("w_r2", CubeListBuilder.create().texOffs(50, 148).addBox(-0.500F, 0.000F, -0.500F, 1.000F, 6.000F, 1.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(6.000F, 11.400F, -5.800F, 0.0800F, -0.0600F, 0.2400F));
        part.addOrReplaceChild("w_r3", CubeListBuilder.create().texOffs(70, 148).addBox(-0.380F, 0.000F, -0.380F, 0.760F, 5.200F, 0.760F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(4.650F, 17.000F, -5.300F, 0.2200F, 0.0000F, 0.5600F));
        part.addOrReplaceChild("w_l0", CubeListBuilder.create().texOffs(10, 148).addBox(-0.600F, 0.000F, -0.600F, 1.200F, 6.000F, 1.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-2.900F, 0.400F, -4.400F, -0.1800F, 0.1600F, 0.4200F));
        part.addOrReplaceChild("w_l1", CubeListBuilder.create().texOffs(30, 148).addBox(-0.550F, 0.000F, -0.550F, 1.100F, 6.200F, 1.100F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-5.200F, 5.500F, -5.300F, -0.1000F, 0.1200F, 0.1400F));
        part.addOrReplaceChild("w_l2", CubeListBuilder.create().texOffs(50, 148).addBox(-0.500F, 0.000F, -0.500F, 1.000F, 6.000F, 1.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-6.000F, 11.400F, -5.800F, 0.0800F, 0.0600F, -0.2400F));
        part.addOrReplaceChild("w_l3", CubeListBuilder.create().texOffs(70, 148).addBox(-0.380F, 0.000F, -0.380F, 0.760F, 5.200F, 0.760F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-4.650F, 17.000F, -5.300F, 0.2200F, 0.0000F, -0.5600F));
        // Sculpted 3-tier downward-curving raptor beak (tucked sleekly under forehead hex shield)
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(10, 86).addBox(-1.400F, -1.000F, -3.100F, 2.800F, 2.000F, 3.300F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.750F, -3.200F, 0.3840F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(58, 60).addBox(-0.400F, -0.700F, -1.200F, 0.800F, 1.400F, 2.400F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(3.000F, -0.700F, -2.500F, -0.2094F, -0.1745F, -0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(52, 60).addBox(-0.400F, -0.700F, -1.200F, 0.800F, 1.400F, 2.400F, new CubeDeformation(inflate + 0.020F)), PartPose.offsetAndRotation(-3.000F, -0.700F, -2.500F, -0.2094F, 0.1745F, -0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(34, 86).addBox(-0.900F, -0.800F, -2.600F, 1.800F, 1.600F, 2.700F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 0.350F, -5.700F, 0.6632F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(56, 86).addBox(-0.500F, -0.550F, -2.200F, 1.000F, 1.100F, 2.300F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 1.950F, -7.450F, 0.9774F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(100, 86).addBox(-0.500F, -1.000F, -1.400F, 1.000F, 2.000F, 2.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(2.200F, 0.350F, -3.800F, 0.2094F, -0.3491F, 0.1222F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(100, 86).addBox(-0.500F, -1.000F, -1.400F, 1.000F, 2.000F, 2.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-2.200F, 0.350F, -3.800F, 0.2094F, 0.3491F, -0.1222F));
        return part;
    }
    private static PartDefinition build_jaw(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("jaw", CubeListBuilder.create()
                , PartPose.offset(0.000F, 1.100F, -2.400F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(76, 86).addBox(-0.850F, -0.500F, -4.100F, 1.700F, 1.000F, 4.300F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.350F, -0.600F, 0.4538F, 0.0000F, 0.0000F));
        return part;
    }
    private static PartDefinition build_crest_cap(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("crest_cap", CubeListBuilder.create()
                , PartPose.offset(0.000F, -3.000F, 0.500F));
        // 4-tier sculpted 3D central lotus-bud crown dome
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(10, 110).addBox(-3.200F, -2.300F, -2.600F, 6.400F, 4.600F, 5.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -1.800F, -0.600F, -0.1800F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(44, 110).addBox(-3.700F, -2.600F, -2.300F, 7.400F, 5.200F, 4.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -5.800F, 0.200F, -0.2600F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(78, 110).addBox(-2.800F, -2.300F, -1.800F, 5.600F, 4.600F, 3.600F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -9.800F, 1.300F, -0.3400F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(106, 110).addBox(-1.400F, -1.900F, -1.100F, 2.800F, 3.800F, 2.200F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, -13.400F, 2.600F, -0.4400F, 0.0000F, 0.0000F));
        // 3-tier 3D beveled forehead brow shield
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(126, 110).addBox(-2.200F, -2.400F, -0.900F, 4.400F, 4.800F, 1.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.600F, -3.800F, 0.2200F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(150, 110).addBox(-2.700F, -2.200F, -0.800F, 5.400F, 4.400F, 1.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -4.400F, -3.100F, 0.2800F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(174, 110).addBox(-1.300F, -1.300F, -0.600F, 2.600F, 2.600F, 1.200F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, -7.400F, -2.200F, 0.3400F, 0.0000F, 0.0000F));
        // 4 sculpted 3D side-temple petals
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(192, 110).addBox(-0.700F, -4.100F, -1.900F, 1.400F, 8.200F, 3.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(3.600F, -4.400F, -2.200F, -0.1200F, -0.3800F, 0.3400F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(192, 110).addBox(-0.700F, -4.100F, -1.900F, 1.400F, 8.200F, 3.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-3.600F, -4.400F, -2.200F, -0.1200F, 0.3800F, -0.3400F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(214, 110).addBox(-0.750F, -4.800F, -2.200F, 1.500F, 9.600F, 4.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(5.000F, -3.200F, -0.200F, -0.1800F, -0.6200F, 0.5600F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(214, 110).addBox(-0.750F, -4.800F, -2.200F, 1.500F, 9.600F, 4.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-5.000F, -3.200F, -0.200F, -0.1800F, 0.6200F, -0.5600F));
        // 6-segment 3D curved spiral plumes (sweeping back & curling into warm orange-gold tips)
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(238, 110).addBox(-0.500F, -0.600F, -2.400F, 1.000F, 1.200F, 4.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(2.400F, -1.600F, 2.600F, 0.2800F, 0.2600F, -0.1800F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(238, 110).addBox(-0.500F, -0.600F, -2.400F, 1.000F, 1.200F, 4.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-2.400F, -1.600F, 2.600F, 0.2800F, -0.2600F, 0.1800F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(260, 110).addBox(-0.450F, -0.550F, -2.200F, 0.900F, 1.100F, 4.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(3.400F, -3.400F, 6.600F, 0.7200F, 0.2200F, -0.1400F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(260, 110).addBox(-0.450F, -0.550F, -2.200F, 0.900F, 1.100F, 4.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-3.400F, -3.400F, 6.600F, 0.7200F, -0.2200F, 0.1400F));
        part.addOrReplaceChild("c_15", CubeListBuilder.create().texOffs(280, 110).addBox(-0.400F, -1.300F, -1.200F, 0.800F, 2.600F, 2.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.000F, -6.400F, 9.200F, 1.6500F, 0.1500F, 0.0000F));
        part.addOrReplaceChild("c_16", CubeListBuilder.create().texOffs(280, 110).addBox(-0.400F, -1.300F, -1.200F, 0.800F, 2.600F, 2.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-4.000F, -6.400F, 9.200F, 1.6500F, -0.1500F, 0.0000F));
        return part;
    }
    private static PartDefinition build_wing_l_base(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_l_base", CubeListBuilder.create()
                , PartPose.offset(-7.600F, -0.000F, -4.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(230, 46).addBox(-1.100F, -1.800F, -4.150F, 2.200F, 3.600F, 8.300F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.700F, 1.000F, -1.150F, -0.3142F, 0.2793F, -0.2094F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(836, 46).addBox(-0.900F, -1.550F, -2.150F, 1.800F, 3.100F, 4.300F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-1.700F, 2.950F, -6.150F, -0.5585F, 0.3840F, -0.3142F));
        return part;
    }
    private static PartDefinition build_wing_r_base(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_r_base", CubeListBuilder.create()
                , PartPose.offset(7.600F, -0.000F, -4.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(252, 46).addBox(-1.100F, -1.800F, -4.150F, 2.200F, 3.600F, 8.300F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.700F, 1.000F, -1.150F, -0.3142F, -0.2793F, 0.2094F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(848, 46).addBox(-0.900F, -1.550F, -2.150F, 1.800F, 3.100F, 4.300F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(1.700F, 2.950F, -6.150F, -0.5585F, -0.3840F, 0.3142F));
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
    private static PartDefinition build_leg_l_thigh(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("leg_l_thigh", CubeListBuilder.create()
                , PartPose.offset(-6.800F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(70, 60).addBox(0.550F, -1.000F, -0.900F, -1.100F, 2.000F, 1.800F, new CubeDeformation(inflate * 0.85F, inflate, inflate)), PartPose.offsetAndRotation(-4.150F, 1.500F, 2.100F, -0.0000F, 0.0000F, -0.3491F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(64, 60).addBox(0.550F, -1.000F, -0.900F, -1.100F, 2.000F, 1.800F, new CubeDeformation(inflate * 0.85F, inflate, inflate)), PartPose.offsetAndRotation(-4.150F, 1.700F, -0.900F, -0.0000F, 0.0000F, -0.3491F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(858, 28).addBox(-2.800F, -3.200F, -3.600F, 5.600F, 6.400F, 7.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 7.500F, 0.000F, -0.3491F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(738, 28).addBox(1.100F, -3.200F, -4.100F, -2.200F, 6.400F, 8.200F, new CubeDeformation(inflate * 0.85F, inflate, inflate)), PartPose.offsetAndRotation(-3.300F, 1.500F, 0.100F, -0.2793F, 0.0000F, -0.2793F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(852, 2).addBox(-3.400F, -3.900F, -5.100F, 6.800F, 7.800F, 10.200F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 1.600F, 0.100F, -0.2793F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_leg_l_shin(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("leg_l_shin", CubeListBuilder.create()
                , PartPose.offset(0.000F, 10.500F, 0.800F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(736, 46).addBox(0.800F, -2.600F, -1.900F, -1.600F, 5.200F, 3.800F, new CubeDeformation(inflate * 0.85F, inflate, inflate)), PartPose.offsetAndRotation(-2.600F, 2.800F, -2.300F, 0.2094F, 0.0000F, -0.2443F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(640, 46).addBox(-2.800F, -2.600F, -1.600F, 5.600F, 5.200F, 3.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 2.200F, -3.200F, 0.2793F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(362, 46).addBox(0.900F, -2.500F, -2.700F, -1.800F, 5.000F, 5.400F, new CubeDeformation(inflate * 0.85F, inflate, inflate)), PartPose.offsetAndRotation(-2.900F, 8.900F, -1.500F, 0.0698F, 0.0000F, -0.3840F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(808, 46).addBox(-2.400F, -2.500F, -1.300F, 4.800F, 5.000F, 2.600F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 8.900F, -4.300F, -0.3840F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(182, 46).addBox(-2.900F, -2.500F, -3.100F, 5.800F, 5.000F, 6.200F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 7.300F, -1.300F, 0.1047F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(274, 46).addBox(-2.300F, -3.300F, -2.500F, 4.600F, 6.600F, 5.000F, new CubeDeformation(inflate + 0.020F)), PartPose.offsetAndRotation(0.000F, 2.500F, -1.100F, 0.2094F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_leg_l_foot(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("leg_l_foot", CubeListBuilder.create()
                .texOffs(68, 46).addBox(-3.300F, 0.100F, -5.100F, 6.600F, 3.200F, 8.400F, new CubeDeformation(inflate + 0.016F))
                , PartPose.offset(0.000F, 10.500F, -1.300F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(20, 60).addBox(-2.600F, -1.200F, -1.400F, 5.200F, 2.400F, 2.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 2.300F, 3.300F, 0.2793F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(604, 46).addBox(0.850F, -1.000F, -3.500F, -1.700F, 2.000F, 7.000F, new CubeDeformation(inflate * 0.85F, inflate, inflate)), PartPose.offsetAndRotation(3.250F, 2.500F, -1.000F, -0.0000F, 0.0000F, 0.2793F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(546, 46).addBox(1.000F, -1.100F, -3.700F, -2.000F, 2.200F, 7.400F, new CubeDeformation(inflate * 0.85F, inflate, inflate)), PartPose.offsetAndRotation(-3.400F, 2.400F, -1.000F, -0.0000F, 0.0000F, -0.3142F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(996, 46).addBox(-2.800F, -1.200F, -1.600F, 5.600F, 2.400F, 3.200F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 2.300F, -5.300F, -0.2793F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_leg_r_thigh(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("leg_r_thigh", CubeListBuilder.create()
                , PartPose.offset(6.800F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(82, 60).addBox(-0.550F, -1.000F, -0.900F, 1.100F, 2.000F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(4.150F, 1.500F, 2.100F, -0.0000F, 0.0000F, 0.3491F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(76, 60).addBox(-0.550F, -1.000F, -0.900F, 1.100F, 2.000F, 1.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(4.150F, 1.700F, -0.900F, -0.0000F, 0.0000F, 0.3491F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(884, 28).addBox(-2.800F, -3.200F, -3.600F, 5.600F, 6.400F, 7.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 7.500F, 0.000F, -0.3491F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(760, 28).addBox(-1.100F, -3.200F, -4.100F, 2.200F, 6.400F, 8.200F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(3.300F, 1.500F, 0.100F, -0.2793F, 0.0000F, 0.2793F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(886, 2).addBox(-3.400F, -3.900F, -5.100F, 6.800F, 7.800F, 10.200F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 1.600F, 0.100F, -0.2793F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_leg_r_shin(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("leg_r_shin", CubeListBuilder.create()
                , PartPose.offset(0.000F, 10.500F, 0.800F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(746, 46).addBox(-0.800F, -2.600F, -1.900F, 1.600F, 5.200F, 3.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.600F, 2.800F, -2.300F, 0.2094F, 0.0000F, 0.2443F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(658, 46).addBox(-2.800F, -2.600F, -1.600F, 5.600F, 5.200F, 3.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 2.200F, -3.200F, 0.2793F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(376, 46).addBox(-0.900F, -2.500F, -2.700F, 1.800F, 5.000F, 5.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(2.900F, 8.900F, -1.500F, 0.0698F, 0.0000F, 0.3840F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(822, 46).addBox(-2.400F, -2.500F, -1.300F, 4.800F, 5.000F, 2.600F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 8.900F, -4.300F, -0.3840F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(206, 46).addBox(-2.900F, -2.500F, -3.100F, 5.800F, 5.000F, 6.200F, new CubeDeformation(inflate + 0.016F)), PartPose.offsetAndRotation(0.000F, 7.300F, -1.300F, 0.1047F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(294, 46).addBox(-2.300F, -3.300F, -2.500F, 4.600F, 6.600F, 5.000F, new CubeDeformation(inflate + 0.020F)), PartPose.offsetAndRotation(0.000F, 2.500F, -1.100F, 0.2094F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_leg_r_foot(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("leg_r_foot", CubeListBuilder.create()
                .texOffs(98, 46).addBox(-3.300F, 0.100F, -5.100F, 6.600F, 3.200F, 8.400F, new CubeDeformation(inflate + 0.016F))
                , PartPose.offset(0.000F, 10.500F, -1.300F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(36, 60).addBox(-2.600F, -1.200F, -1.400F, 5.200F, 2.400F, 2.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 2.300F, 3.300F, 0.2793F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(622, 46).addBox(-0.850F, -1.000F, -3.500F, 1.700F, 2.000F, 7.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-3.250F, 2.500F, -1.000F, -0.0000F, 0.0000F, -0.2793F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(566, 46).addBox(-1.000F, -1.100F, -3.700F, 2.000F, 2.200F, 7.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(3.400F, 2.400F, -1.000F, -0.0000F, 0.0000F, 0.3142F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(2, 60).addBox(-2.800F, -1.200F, -1.600F, 5.600F, 2.400F, 3.200F, new CubeDeformation(inflate + 0.012F)), PartPose.offsetAndRotation(0.000F, 2.300F, -5.300F, -0.2793F, 0.0000F, -0.0000F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // Driven by BedrockAnimationLoader + JadeplumeTerrorshroomRenderer
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
