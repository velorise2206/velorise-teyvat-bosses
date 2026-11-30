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

public class ThunderManifestationModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(TeyvatBossesConstants.id("thunder_manifestation"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE = new ModelLayerLocation(TeyvatBossesConstants.id("thunder_manifestation"), "emissive");
    public static final String[] ALL_BONES = { "root", "body", "torso", "collar", "head", "ear_l", "ear_r", "tail_upper", "tail_lower", "side_fin_l", "side_fin_r", "wing_l_root", "wing_l_talon", "wing_l_mid", "wing_l_outer", "wing_r_root", "wing_r_talon", "wing_r_mid", "wing_r_outer", "orbit_ring" };

    private final ModelPart root;
    private final Map<String, ModelPart> bones = new HashMap<>();
    private final Map<String, PartPose> initialPoses = new HashMap<>();

    public ThunderManifestationModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        collectBones("root", this.root);
    }

    private void collectBones(String name, ModelPart part) {
        bones.put(name, part);
        initialPoses.put(name, part.storePose());
        for (String childName : ALL_BONES) {
            if (part.hasChild(childName)) collectBones(childName, part.getChild(childName));
        }
    }

    public ModelPart getBone(String name) { return bones.get(name); }
    public PartPose getInitialPose(String name) { return initialPoses.get(name); }

    public void resetPose() {
        for (Map.Entry<String, ModelPart> e : bones.entrySet()) {
            PartPose pose = initialPoses.get(e.getKey());
            ModelPart part = e.getValue();
            if (pose != null) part.loadPose(pose);
            part.xScale = 1.0F;
            part.yScale = 1.0F;
            part.zScale = 1.0F;
            part.visible = true;
        }
        // Genshin Archive proportional scaling: slender tall torso, tall ears, long pointed tail, sleek extended wings
        applyBoneScale("torso",        0.84F, 1.16F, 0.88F);
        applyBoneScale("collar",       0.88F, 1.05F, 0.90F);
        applyBoneScale("head",         0.94F, 1.02F, 0.94F);
        applyBoneScale("ear_l",        0.88F, 1.18F, 0.90F);
        applyBoneScale("ear_r",        0.88F, 1.18F, 0.90F);
        applyBoneScale("tail_upper",   0.84F, 1.24F, 0.86F);
        applyBoneScale("tail_lower",   0.78F, 1.38F, 0.82F);
        applyBoneScale("wing_l_root",  1.22F, 1.04F, 1.00F);
        applyBoneScale("wing_r_root",  1.22F, 1.04F, 1.00F);
        applyBoneScale("wing_l_outer", 1.16F, 1.04F, 1.00F);
        applyBoneScale("wing_r_outer", 1.16F, 1.04F, 1.00F);
    }

    private void applyBoneScale(String name, float sx, float sy, float sz) {
        ModelPart p = bones.get(name);
        if (p != null) {
            p.xScale = sx;
            p.yScale = sy;
            p.zScale = sz;
        }
    }

    public void copyPoseFrom(ThunderManifestationModel<?> other) {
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
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.055F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = build_root(rootDef, inflate);
        PartDefinition b_body = build_body(b_root, inflate);
        PartDefinition b_torso = build_torso(b_body, inflate);
        PartDefinition b_collar = build_collar(b_torso, inflate);
        PartDefinition b_head = build_head(b_torso, inflate);
        PartDefinition b_ear_l = build_ear_l(b_head, inflate);
        PartDefinition b_ear_r = build_ear_r(b_head, inflate);
        PartDefinition b_tail_upper = build_tail_upper(b_torso, inflate);
        PartDefinition b_tail_lower = build_tail_lower(b_tail_upper, inflate);
        PartDefinition b_side_fin_l = build_side_fin_l(b_tail_upper, inflate);
        PartDefinition b_side_fin_r = build_side_fin_r(b_tail_upper, inflate);
        PartDefinition b_wing_l_root = build_wing_l_root(b_torso, inflate);
        PartDefinition b_wing_l_talon = build_wing_l_talon(b_wing_l_root, inflate);
        PartDefinition b_wing_l_mid = build_wing_l_mid(b_wing_l_root, inflate);
        PartDefinition b_wing_l_outer = build_wing_l_outer(b_wing_l_mid, inflate);
        PartDefinition b_wing_r_root = build_wing_r_root(b_torso, inflate);
        PartDefinition b_wing_r_talon = build_wing_r_talon(b_wing_r_root, inflate);
        PartDefinition b_wing_r_mid = build_wing_r_mid(b_wing_r_root, inflate);
        PartDefinition b_wing_r_outer = build_wing_r_outer(b_wing_r_mid, inflate);
        PartDefinition b_orbit_ring = build_orbit_ring(b_body, inflate);
        return LayerDefinition.create(mesh, 1024, 1024);
    }
    private static PartDefinition build_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("root", CubeListBuilder.create()
                , PartPose.offset(0.000F, 24.000F, 0.000F));
        return part;
    }
    private static PartDefinition build_body(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("body", CubeListBuilder.create()
                , PartPose.offset(0.000F, -32.000F, 0.000F));
        return part;
    }
    private static PartDefinition build_torso(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(888, 2).addBox(-1.600F, -1.800F, 1.400F, 3.200F, 7.000F, 1.400F, new CubeDeformation(inflate + 0.000F))
                , PartPose.offset(0.000F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(573, 2).addBox(-4.200F, -3.400F, -2.800F, 8.400F, 6.800F, 5.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -5.800F, -0.400F, -0.1047F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(2, 33).addBox(-2.200F, -2.400F, -1.200F, 4.200F, 4.800F, 2.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-2.800F, -6.600F, -2.400F, -0.1396F, -0.3142F, 0.2094F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(18, 33).addBox(-2.000F, -2.400F, -1.200F, 4.200F, 4.800F, 2.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(2.800F, -6.600F, -2.400F, -0.1396F, 0.3142F, -0.2094F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(730, 2).addBox(-0.900F, -3.200F, -2.100F, 1.700F, 6.400F, 4.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-4.000F, -4.000F, 0.100F, -0.1047F, 0.0000F, 0.1745F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(744, 2).addBox(-0.800F, -3.200F, -2.100F, 1.700F, 6.400F, 4.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(4.000F, -4.000F, 0.100F, -0.1047F, 0.0000F, -0.1745F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(683, 33).addBox(-1.500F, -1.500F, -0.800F, 3.000F, 3.000F, 1.500F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, -6.700F, -3.600F, -0.1047F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(953, 33).addBox(-0.900F, -0.900F, -0.450F, 1.800F, 1.800F, 0.850F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -6.700F, -4.200F, -0.1047F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(805, 2).addBox(-3.200F, -3.600F, -0.900F, 6.400F, 7.100F, 1.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -5.000F, 2.700F, 0.1396F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(34, 33).addBox(-1.900F, -2.700F, -0.900F, 3.800F, 5.400F, 1.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-3.500F, -5.500F, 2.500F, 0.1396F, 0.3142F, -0.2443F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(48, 33).addBox(-1.900F, -2.700F, -0.900F, 3.800F, 5.400F, 1.800F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(3.500F, -5.500F, 2.500F, 0.1396F, -0.3142F, 0.2443F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(758, 2).addBox(-3.400F, -2.200F, -2.500F, 6.800F, 4.400F, 5.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -0.600F, -0.300F, -0.0698F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(784, 2).addBox(-2.600F, -2.000F, -2.100F, 5.200F, 4.000F, 4.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, 3.200F, -0.200F, 0.0698F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_collar(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("collar", CubeListBuilder.create()
                .texOffs(934, 2).addBox(-4.600F, -1.400F, -2.800F, 9.200F, 2.200F, 5.400F, new CubeDeformation(inflate + 0.000F))
                , PartPose.offset(0.000F, -9.000F, 0.200F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(598, 33).addBox(-4.300F, -1.000F, -1.400F, 7.700F, 2.000F, 2.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-7.200F, -1.000F, 0.600F, 0.2443F, 0.3840F, -0.3840F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(621, 33).addBox(-3.400F, -1.000F, -1.400F, 7.700F, 2.000F, 2.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(7.200F, -1.000F, 0.600F, 0.2443F, -0.3840F, 0.3840F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(416, 33).addBox(-3.300F, -1.600F, -1.200F, 6.300F, 3.000F, 2.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-6.200F, 0.400F, 2.400F, 0.3142F, 0.4189F, -0.2443F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(436, 33).addBox(-3.000F, -1.600F, -1.200F, 6.300F, 3.000F, 2.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(6.200F, 0.400F, 2.400F, 0.3142F, -0.4189F, 0.2443F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(603, 2).addBox(-11.400F, -7.500F, -0.100F, 14.900F, 11.000F, 0.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-5.000F, -0.500F, 1.600F, 0.2443F, 0.3142F, -0.0698F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(636, 2).addBox(-3.500F, -7.500F, -0.100F, 14.900F, 11.000F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(5.000F, -0.500F, 1.600F, 0.2443F, -0.3142F, 0.0698F));
        return part;
    }
    private static PartDefinition build_head(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(344, 2).addBox(-3.800F, -3.600F, -3.000F, 7.600F, 7.200F, 7.000F, new CubeDeformation(inflate + 0.000F))
                .texOffs(680, 2).addBox(-4.600F, -2.600F, -2.000F, 9.200F, 5.200F, 5.000F, new CubeDeformation(inflate + 0.002F))
                .texOffs(425, 2).addBox(-3.000F, -4.400F, -2.000F, 6.000F, 8.800F, 5.000F, new CubeDeformation(inflate + 0.004F))
                .texOffs(394, 2).addBox(-3.000F, -2.600F, -3.500F, 6.000F, 5.200F, 8.100F, new CubeDeformation(inflate + 0.006F))
                .texOffs(659, 33).addBox(-2.200F, -2.000F, -3.750F, 4.400F, 4.000F, 0.650F, new CubeDeformation(inflate + 0.008F))
                .texOffs(944, 33).addBox(-1.300F, -1.200F, -4.050F, 2.600F, 2.400F, 0.550F, new CubeDeformation(inflate + 0.000F))
                , PartPose.offset(0.000F, -14.800F, -0.800F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(672, 33).addBox(-1.900F, -1.700F, -0.350F, 3.800F, 3.400F, 0.650F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, -0.000F, -3.500F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(168, 33).addBox(-1.100F, -3.000F, -0.900F, 2.200F, 5.200F, 1.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -4.000F, -3.200F, 0.2793F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(961, 33).addBox(-0.500F, -1.800F, -0.350F, 1.000F, 3.400F, 0.550F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -4.000F, -3.900F, 0.2793F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(456, 33).addBox(-2.000F, -1.400F, -1.200F, 3.600F, 2.600F, 2.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-2.400F, -3.400F, -2.200F, 0.1396F, 0.2443F, -0.4189F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(471, 33).addBox(-1.600F, -1.400F, -1.200F, 3.600F, 2.600F, 2.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(2.400F, -3.400F, -2.200F, 0.1396F, -0.2443F, 0.4189F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(991, 2).addBox(-1.000F, -1.600F, -2.400F, 2.000F, 3.200F, 4.800F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-3.800F, -3.000F, 1.200F, -0.1745F, 0.1396F, -0.2094F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(1007, 2).addBox(-1.000F, -1.600F, -2.400F, 2.000F, 3.200F, 4.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.800F, -3.000F, 1.200F, -0.1745F, -0.1396F, 0.2094F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(966, 2).addBox(-4.200F, -2.400F, -1.400F, 8.400F, 4.600F, 2.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -3.000F, 3.600F, -0.3142F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(644, 33).addBox(-2.200F, -1.400F, -0.900F, 4.400F, 3.000F, 1.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.400F, 4.300F, -0.3840F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_ear_l(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("ear_l", CubeListBuilder.create()
                , PartPose.offset(-3.400F, -4.200F, 0.800F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(62, 33).addBox(-1.400F, -3.000F, -1.300F, 2.800F, 5.200F, 2.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.600F, -0.400F, -0.100F, -0.1047F, 0.2793F, 0.2443F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(918, 2).addBox(-0.700F, -3.600F, -0.800F, 1.400F, 7.100F, 1.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-2.500F, -4.000F, 0.000F, -0.1396F, 0.3142F, 0.2094F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(449, 2).addBox(-5.000F, -10.600F, -0.100F, 8.000F, 13.400F, 0.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-0.200F, -0.000F, -0.400F, -0.1047F, 0.2793F, 0.1047F));
        return part;
    }
    private static PartDefinition build_ear_r(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("ear_r", CubeListBuilder.create()
                , PartPose.offset(3.400F, -4.200F, 0.800F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(75, 33).addBox(-1.400F, -3.000F, -1.300F, 2.800F, 5.200F, 2.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.600F, -0.400F, -0.100F, -0.1047F, -0.2793F, -0.2443F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(926, 2).addBox(-0.700F, -3.600F, -0.800F, 1.400F, 7.100F, 1.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(2.500F, -4.000F, 0.000F, -0.1396F, -0.3142F, -0.2094F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(468, 2).addBox(-3.000F, -10.600F, -0.100F, 8.000F, 13.400F, 0.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.200F, -0.000F, -0.400F, -0.1047F, -0.2793F, -0.1047F));
        return part;
    }
    private static PartDefinition build_tail_upper(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("tail_upper", CubeListBuilder.create()
                .texOffs(711, 2).addBox(-2.200F, -4.200F, -2.100F, 4.400F, 6.600F, 3.800F, new CubeDeformation(inflate + 0.000F))
                , PartPose.offset(0.000F, 9.000F, 0.200F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(860, 2).addBox(-0.900F, -2.300F, -2.000F, 1.800F, 4.600F, 4.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-2.700F, -2.300F, -0.400F, 0.1047F, 0.2094F, 0.2793F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(874, 2).addBox(-0.900F, -2.300F, -2.000F, 1.800F, 4.600F, 4.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(2.700F, -2.300F, -0.400F, 0.1047F, -0.2094F, -0.2793F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(486, 33).addBox(-0.900F, -1.900F, -1.000F, 1.800F, 3.800F, 2.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-3.500F, -3.300F, -0.400F, -0.0000F, 0.2443F, 0.5934F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(496, 33).addBox(-0.900F, -1.900F, -1.000F, 1.800F, 3.800F, 2.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(3.500F, -3.300F, -0.400F, -0.0000F, -0.2443F, -0.5934F));
        return part;
    }
    private static PartDefinition build_tail_lower(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("tail_lower", CubeListBuilder.create()
                , PartPose.offset(0.000F, 5.500F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(669, 2).addBox(-1.200F, -5.100F, -0.900F, 2.400F, 10.100F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 2.000F, 0.000F, -0.1047F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(270, 2).addBox(-7.200F, -4.400F, -0.100F, 14.400F, 21.200F, 0.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.500F, 0.000F, -0.1047F, 0.0000F, -0.0000F));
        return part;
    }
    private static PartDefinition build_side_fin_l(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("side_fin_l", CubeListBuilder.create()
                , PartPose.offset(-3.200F, -3.000F, 0.600F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(302, 2).addBox(-6.700F, -4.500F, -0.100F, 9.200F, 15.300F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.300F, 1.000F, -0.400F, -0.1047F, 0.3142F, 0.1047F));
        return part;
    }
    private static PartDefinition build_side_fin_r(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("side_fin_r", CubeListBuilder.create()
                , PartPose.offset(3.200F, -3.000F, 0.600F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(323, 2).addBox(-2.500F, -4.500F, -0.100F, 9.200F, 15.300F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.300F, 1.000F, -0.400F, -0.1047F, -0.3142F, -0.1047F));
        return part;
    }
    private static PartDefinition build_wing_l_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_l_root", CubeListBuilder.create()
                , PartPose.offset(-5.500F, -6.500F, 0.600F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(487, 2).addBox(-13.500F, -6.500F, -0.100F, 20.000F, 12.000F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-4.500F, 2.000F, 0.200F, 0.0698F, 0.2443F, 0.0698F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(324, 33).addBox(-4.300F, -1.300F, -1.600F, 8.300F, 2.600F, 3.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-3.700F, 1.600F, -0.200F, -0.0000F, 0.2094F, 0.2793F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(268, 33).addBox(-5.000F, -1.300F, -1.400F, 9.800F, 2.600F, 2.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-11.500F, 3.400F, 0.400F, -0.0000F, 0.2793F, 0.2094F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(196, 33).addBox(-7.100F, -1.500F, -1.300F, 14.200F, 3.000F, 2.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-8.200F, 4.800F, 0.700F, -0.0000F, 0.2443F, 0.2443F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(88, 33).addBox(-0.800F, -1.000F, -0.800F, 1.600F, 5.800F, 1.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-2.700F, 4.100F, -1.400F, -0.0000F, 0.2443F, 0.1745F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(900, 2).addBox(-0.800F, -1.000F, -0.800F, 1.600F, 6.600F, 1.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-7.100F, 5.300F, -0.900F, -0.0000F, 0.2443F, 0.3491F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(178, 33).addBox(-0.800F, -1.000F, -0.800F, 1.600F, 5.400F, 1.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-11.300F, 6.500F, -0.200F, -0.0000F, 0.2443F, 0.4887F));
        return part;
    }
    private static PartDefinition build_wing_l_talon(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_l_talon", CubeListBuilder.create()
                .texOffs(824, 2).addBox(-2.700F, -0.700F, -1.600F, 4.800F, 4.800F, 3.200F, new CubeDeformation(inflate + 0.000F))
                .texOffs(106, 33).addBox(-1.700F, 0.300F, -2.050F, 2.800F, 2.800F, 4.000F, new CubeDeformation(inflate + 0.004F))
                , PartPose.offset(-5.000F, 4.000F, -0.400F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(374, 33).addBox(-2.800F, -1.000F, -1.800F, 5.600F, 2.000F, 3.700F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-0.300F, 0.100F, -0.100F, -0.0000F, 0.1745F, 0.2443F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(138, 33).addBox(-1.100F, -1.100F, -2.100F, 2.200F, 2.200F, 4.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-0.300F, 1.700F, -0.050F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(376, 2).addBox(-0.900F, -6.400F, -0.800F, 1.800F, 12.800F, 1.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-3.800F, 10.100F, 0.100F, -0.1047F, 0.2443F, 0.3491F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(2, 2).addBox(-13.000F, -3.500F, -0.100F, 18.500F, 28.000F, 0.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-0.500F, 2.000F, 0.200F, -0.1047F, 0.2443F, 0.3491F));
        return part;
    }
    private static PartDefinition build_wing_l_mid(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_l_mid", CubeListBuilder.create()
                , PartPose.offset(-6.500F, 4.000F, 0.800F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(506, 33).addBox(-20.000F, -0.900F, -0.900F, 20.000F, 2.600F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.0698F, 0.2793F, 0.1047F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(774, 33).addBox(-18.000F, -1.700F, -0.600F, 16.000F, 1.600F, 1.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.0698F, 0.2793F, 0.1047F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(694, 33).addBox(-19.000F, 5.900F, -0.550F, 17.500F, 1.600F, 1.100F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.0698F, 0.2793F, 0.1047F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(178, 2).addBox(-20.200F, -5.000F, -0.100F, 21.700F, 25.500F, 0.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.0698F, 0.2793F, 0.1047F));
        return part;
    }
    private static PartDefinition build_wing_l_outer(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_l_outer", CubeListBuilder.create()
                , PartPose.offset(-20.000F, 2.500F, 5.400F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(848, 33).addBox(-32.500F, 3.300F, -0.650F, 12.700F, 2.600F, 1.300F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(20.000F, -2.500F, -5.400F, -0.0698F, 0.2793F, 0.1047F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(908, 33).addBox(-38.500F, 5.500F, -0.450F, 7.000F, 1.800F, 0.900F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(20.000F, -2.500F, -5.400F, -0.0698F, 0.2793F, 0.1047F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(82, 2).addBox(-42.500F, -5.000F, -0.100F, 22.500F, 25.500F, 0.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(20.000F, -2.500F, -5.400F, -0.0698F, 0.2793F, 0.1047F));
        return part;
    }
    private static PartDefinition build_wing_r_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_r_root", CubeListBuilder.create()
                , PartPose.offset(5.500F, -6.500F, 0.600F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(530, 2).addBox(-6.500F, -6.500F, -0.100F, 20.000F, 12.000F, 0.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(4.500F, 2.000F, 0.200F, 0.0698F, -0.2443F, -0.0698F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(349, 33).addBox(-4.000F, -1.300F, -1.600F, 8.300F, 2.600F, 3.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(3.700F, 1.600F, -0.200F, -0.0000F, -0.2094F, -0.2793F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(296, 33).addBox(-4.800F, -1.300F, -1.400F, 9.800F, 2.600F, 2.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(11.500F, 3.400F, 0.400F, -0.0000F, -0.2793F, -0.2094F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(232, 33).addBox(-7.100F, -1.500F, -1.300F, 14.200F, 3.000F, 2.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(8.200F, 4.800F, 0.700F, -0.0000F, -0.2443F, -0.2443F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(97, 33).addBox(-0.800F, -1.000F, -0.800F, 1.600F, 5.800F, 1.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(2.700F, 4.100F, -1.400F, -0.0000F, -0.2443F, -0.1745F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(909, 2).addBox(-0.800F, -1.000F, -0.800F, 1.600F, 6.600F, 1.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(7.100F, 5.300F, -0.900F, -0.0000F, -0.2443F, -0.3491F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(187, 33).addBox(-0.800F, -1.000F, -0.800F, 1.600F, 5.400F, 1.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(11.300F, 6.500F, -0.200F, -0.0000F, -0.2443F, -0.4887F));
        return part;
    }
    private static PartDefinition build_wing_r_talon(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_r_talon", CubeListBuilder.create()
                .texOffs(842, 2).addBox(-2.100F, -0.700F, -1.600F, 4.800F, 4.800F, 3.200F, new CubeDeformation(inflate + 0.000F))
                .texOffs(122, 33).addBox(-1.100F, 0.300F, -2.050F, 2.800F, 2.800F, 4.000F, new CubeDeformation(inflate + 0.004F))
                , PartPose.offset(5.000F, 4.000F, -0.400F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(395, 33).addBox(-2.800F, -1.000F, -1.800F, 5.600F, 2.000F, 3.700F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.300F, 0.100F, -0.100F, -0.0000F, -0.1745F, -0.2443F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(153, 33).addBox(-1.100F, -1.100F, -2.100F, 2.200F, 2.200F, 4.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.300F, 1.700F, -0.050F, -0.0000F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(385, 2).addBox(-0.900F, -6.400F, -0.800F, 1.800F, 12.800F, 1.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(3.800F, 10.100F, 0.100F, -0.1047F, -0.2443F, -0.3491F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(42, 2).addBox(-5.500F, -3.500F, -0.100F, 18.500F, 28.000F, 0.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.500F, 2.000F, 0.200F, -0.1047F, -0.2443F, -0.3491F));
        return part;
    }
    private static PartDefinition build_wing_r_mid(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_r_mid", CubeListBuilder.create()
                , PartPose.offset(6.500F, 4.000F, 0.800F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(552, 33).addBox(0.000F, -0.900F, -0.900F, 20.000F, 2.600F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.0698F, -0.2793F, -0.1047F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(811, 33).addBox(2.000F, -1.700F, -0.600F, 16.000F, 1.600F, 1.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.0698F, -0.2793F, -0.1047F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(734, 33).addBox(1.500F, 5.900F, -0.550F, 17.500F, 1.600F, 1.100F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.0698F, -0.2793F, -0.1047F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(224, 2).addBox(-1.500F, -5.000F, -0.100F, 21.700F, 25.500F, 0.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.0698F, -0.2793F, -0.1047F));
        return part;
    }
    private static PartDefinition build_wing_r_outer(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_r_outer", CubeListBuilder.create()
                , PartPose.offset(20.000F, 2.500F, 5.400F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(878, 33).addBox(19.800F, 3.300F, -0.650F, 12.700F, 2.600F, 1.300F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-20.000F, -2.500F, -5.400F, -0.0698F, -0.2793F, -0.1047F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(926, 33).addBox(31.500F, 5.500F, -0.450F, 7.000F, 1.800F, 0.900F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-20.000F, -2.500F, -5.400F, -0.0698F, -0.2793F, -0.1047F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(130, 2).addBox(20.000F, -5.000F, -0.100F, 22.500F, 25.500F, 0.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-20.000F, -2.500F, -5.400F, -0.0698F, -0.2793F, -0.1047F));
        return part;
    }
    private static PartDefinition build_orbit_ring(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("orbit_ring", CubeListBuilder.create()
                , PartPose.offset(0.000F, -1.000F, 1.000F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
