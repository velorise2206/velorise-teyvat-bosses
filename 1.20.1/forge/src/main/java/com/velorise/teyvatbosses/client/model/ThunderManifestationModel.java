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
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.085F); }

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
        return LayerDefinition.create(mesh, 512, 512);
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
                , PartPose.offset(0.000F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(40, 2).addBox(-5.400F, -3.900F, -4.500F, 10.800F, 7.800F, 9.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -5.800F, -0.800F, 0.1745F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(148, 2).addBox(-4.400F, -3.500F, -4.200F, 8.800F, 7.000F, 8.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.400F, -0.200F, -0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(326, 2).addBox(-3.400F, -3.300F, -3.500F, 6.800F, 6.600F, 7.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 5.000F, 0.800F, -0.2094F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(182, 37).addBox(-3.000F, -3.700F, -1.200F, 6.000F, 7.400F, 2.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -4.200F, -5.000F, 0.2443F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(50, 94).addBox(-1.900F, -1.600F, -1.100F, 3.800F, 3.200F, 2.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -8.000F, -4.400F, 0.2443F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(384, 50).addBox(-2.400F, -3.300F, -1.100F, 4.800F, 6.600F, 2.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, 0.200F, -4.400F, -0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(314, 62).addBox(-2.300F, -2.900F, -1.100F, 4.600F, 5.800F, 2.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 4.800F, -2.600F, -0.2443F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(224, 103).addBox(-1.600F, -1.600F, -0.700F, 3.200F, 3.200F, 1.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 6.600F, -3.500F, -0.2094F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(492, 103).addBox(-1.100F, -1.100F, -0.600F, 2.200F, 2.200F, 1.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 6.600F, -3.900F, -0.2094F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(158, 37).addBox(-3.900F, -3.900F, -1.400F, 7.800F, 7.800F, 2.800F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -4.800F, 3.800F, -0.2094F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(292, 50).addBox(-2.800F, -3.500F, -1.300F, 5.600F, 7.000F, 2.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 1.000F, 4.200F, 0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(296, 62).addBox(-2.300F, -2.800F, -1.200F, 4.600F, 5.600F, 2.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, 5.800F, 4.000F, 0.2094F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(366, 50).addBox(-2.500F, -3.100F, -1.500F, 5.000F, 6.200F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.800F, -5.600F, -4.200F, 0.2094F, -0.3491F, -0.2094F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(348, 50).addBox(-2.500F, -3.100F, -1.500F, 5.000F, 6.200F, 3.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(3.800F, -5.600F, -4.200F, 0.2094F, 0.3491F, 0.2094F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(236, 2).addBox(-1.700F, -3.700F, -3.500F, 3.400F, 7.400F, 7.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-5.400F, -3.600F, -0.400F, 0.1047F, -0.1396F, -0.1745F));
        part.addOrReplaceChild("c_15", CubeListBuilder.create().texOffs(212, 2).addBox(-1.700F, -3.700F, -3.500F, 3.400F, 7.400F, 7.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(5.400F, -3.600F, -0.400F, 0.1047F, 0.1396F, 0.1745F));
        part.addOrReplaceChild("c_16", CubeListBuilder.create().texOffs(480, 2).addBox(-1.500F, -3.200F, -3.000F, 3.000F, 6.400F, 6.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-4.400F, 1.800F, 0.600F, -0.1396F, -0.1047F, -0.2443F));
        part.addOrReplaceChild("c_17", CubeListBuilder.create().texOffs(460, 2).addBox(-1.500F, -3.200F, -3.000F, 3.000F, 6.400F, 6.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(4.400F, 1.800F, 0.600F, -0.1396F, 0.1047F, 0.2443F));
        part.addOrReplaceChild("c_18", CubeListBuilder.create().texOffs(274, 22).addBox(-1.400F, -2.900F, -2.700F, 2.800F, 5.800F, 5.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.400F, 5.800F, 0.800F, -0.1745F, -0.1396F, -0.2094F));
        part.addOrReplaceChild("c_19", CubeListBuilder.create().texOffs(254, 22).addBox(-1.400F, -2.900F, -2.700F, 2.800F, 5.800F, 5.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(3.400F, 5.800F, 0.800F, -0.1745F, 0.1396F, 0.2094F));
        part.addOrReplaceChild("c_20", CubeListBuilder.create().texOffs(330, 50).addBox(-2.400F, -3.500F, -1.400F, 4.800F, 7.000F, 2.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-4.400F, -5.600F, 3.400F, -0.2094F, 0.3491F, 0.2443F));
        part.addOrReplaceChild("c_21", CubeListBuilder.create().texOffs(312, 50).addBox(-2.400F, -3.500F, -1.400F, 4.800F, 7.000F, 2.800F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(4.400F, -5.600F, 3.400F, -0.2094F, -0.3491F, -0.2443F));
        part.addOrReplaceChild("c_22", CubeListBuilder.create().texOffs(418, 50).addBox(-1.900F, -3.300F, -1.200F, 3.800F, 6.600F, 2.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-3.800F, 0.200F, 3.800F, 0.1047F, 0.2793F, 0.2094F));
        part.addOrReplaceChild("c_23", CubeListBuilder.create().texOffs(402, 50).addBox(-1.900F, -3.300F, -1.200F, 3.800F, 6.600F, 2.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(3.800F, 0.200F, 3.800F, 0.1047F, -0.2793F, -0.2094F));
        part.addOrReplaceChild("c_24", CubeListBuilder.create().texOffs(114, 84).addBox(-1.200F, -2.900F, -1.000F, 2.400F, 5.800F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.800F, 3.600F, -2.800F, -0.1745F, -0.3491F, -0.2793F));
        part.addOrReplaceChild("c_25", CubeListBuilder.create().texOffs(102, 84).addBox(-1.200F, -2.900F, -1.000F, 2.400F, 5.800F, 2.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(2.800F, 3.600F, -2.800F, -0.1745F, 0.3491F, 0.2793F));
        part.addOrReplaceChild("c_26", CubeListBuilder.create().texOffs(452, 84).addBox(-2.200F, -2.000F, -1.200F, 4.400F, 4.000F, 2.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-3.200F, -8.400F, 3.200F, -0.2793F, 0.3142F, 0.3491F));
        part.addOrReplaceChild("c_27", CubeListBuilder.create().texOffs(434, 84).addBox(-2.200F, -2.000F, -1.200F, 4.400F, 4.000F, 2.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(3.200F, -8.400F, 3.200F, -0.2793F, -0.3142F, -0.3491F));
        return part;
    }
    private static PartDefinition build_collar(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("collar", CubeListBuilder.create()
                , PartPose.offset(0.000F, -9.000F, 0.200F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(174, 74).addBox(-4.200F, -1.800F, -1.700F, 8.400F, 3.600F, 3.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.600F, -2.800F, 0.2094F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(134, 50).addBox(-4.600F, -2.600F, -1.600F, 9.200F, 5.200F, 3.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -1.600F, 3.000F, -0.2443F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(332, 74).addBox(-3.879F, -1.700F, -1.600F, 7.758F, 3.400F, 3.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-6.300F, -0.700F, -1.900F, 0.0000F, 0.1580F, 0.1599F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(306, 74).addBox(-3.879F, -1.700F, -1.600F, 7.758F, 3.400F, 3.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(6.300F, -0.700F, -1.900F, 0.0000F, -0.1580F, -0.1599F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(186, 103).addBox(-3.679F, -1.100F, -1.100F, 7.357F, 2.200F, 2.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-12.200F, -2.200F, -0.900F, 0.0000F, 0.1667F, 0.3430F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(162, 103).addBox(-3.679F, -1.100F, -1.100F, 7.357F, 2.200F, 2.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(12.200F, -2.200F, -0.900F, 0.0000F, -0.1667F, -0.3430F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(404, 84).addBox(-4.710F, -1.400F, -1.900F, 9.419F, 2.800F, 3.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.700F, 0.600F, -0.400F, 0.0000F, 0.1510F, 0.1527F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(374, 84).addBox(-4.710F, -1.400F, -1.900F, 9.419F, 2.800F, 3.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(7.700F, 0.600F, -0.400F, 0.0000F, -0.1510F, -0.1527F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(382, 74).addBox(-3.889F, -2.300F, -1.200F, 7.777F, 4.600F, 2.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-5.800F, -3.200F, 3.600F, 0.0000F, 0.1894F, 0.4637F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(358, 74).addBox(-3.889F, -2.300F, -1.200F, 7.777F, 4.600F, 2.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(5.800F, -3.200F, 3.600F, 0.0000F, -0.1894F, -0.4637F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(414, 103).addBox(-3.760F, -1.300F, -0.900F, 7.521F, 2.600F, 1.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-11.100F, -6.300F, 4.800F, 0.0000F, 0.1960F, 0.5973F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(392, 103).addBox(-3.760F, -1.300F, -0.900F, 7.521F, 2.600F, 1.800F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(11.100F, -6.300F, 4.800F, 0.0000F, -0.1960F, -0.5973F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(370, 103).addBox(-3.972F, -1.200F, -0.900F, 7.944F, 2.400F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.000F, -1.400F, 3.900F, 0.0000F, 0.0892F, 0.3028F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(348, 103).addBox(-3.972F, -1.200F, -0.900F, 7.944F, 2.400F, 1.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(6.000F, -1.400F, 3.900F, 0.0000F, -0.0892F, -0.3028F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(214, 62).addBox(-2.978F, -1.900F, -2.300F, 5.956F, 3.800F, 4.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-6.700F, 1.100F, 0.900F, 0.0000F, 0.1171F, 0.1974F));
        part.addOrReplaceChild("c_15", CubeListBuilder.create().texOffs(190, 62).addBox(-2.978F, -1.900F, -2.300F, 5.956F, 3.800F, 4.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(6.700F, 1.100F, 0.900F, 0.0000F, -0.1171F, -0.1974F));
        part.addOrReplaceChild("c_16", CubeListBuilder.create().texOffs(136, 111).addBox(-3.505F, -1.000F, -0.800F, 7.009F, 2.000F, 1.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-11.200F, -1.500F, 3.300F, 0.0000F, 0.2379F, 0.2450F));
        part.addOrReplaceChild("c_17", CubeListBuilder.create().texOffs(114, 111).addBox(-3.505F, -1.000F, -0.800F, 7.009F, 2.000F, 1.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(11.200F, -1.500F, 3.300F, 0.0000F, -0.2379F, -0.2450F));
        return part;
    }
    private static PartDefinition build_head(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(2, 2).addBox(-4.300F, -4.400F, -4.200F, 8.600F, 8.800F, 8.400F, new CubeDeformation(inflate + 0.000F))
                .texOffs(260, 2).addBox(-4.900F, -3.300F, -3.500F, 9.800F, 6.600F, 7.000F, new CubeDeformation(inflate + 0.002F))
                .texOffs(118, 2).addBox(-3.300F, -4.900F, -3.500F, 6.600F, 9.800F, 7.000F, new CubeDeformation(inflate + 0.004F))
                .texOffs(82, 2).addBox(-3.500F, -3.500F, -4.800F, 7.000F, 7.000F, 9.600F, new CubeDeformation(inflate + 0.006F))
                .texOffs(238, 103).addBox(-2.000F, -1.700F, -5.500F, 4.000F, 4.000F, 1.200F, new CubeDeformation(inflate + 0.010F))
                .texOffs(164, 50).addBox(-3.200F, 3.100F, -3.300F, 6.400F, 2.200F, 6.200F, new CubeDeformation(inflate + 0.010F))
                , PartPose.offset(0.000F, -14.800F, -0.800F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(466, 74).addBox(-2.600F, -2.600F, -0.700F, 5.200F, 5.200F, 1.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.300F, -4.500F, 0.0000F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(2, 111).addBox(-1.700F, -1.700F, -0.500F, 3.400F, 3.400F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.300F, -5.100F, 0.0000F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(110, 22).addBox(-3.900F, -1.200F, -4.400F, 7.800F, 2.400F, 8.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -4.500F, 0.400F, -0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(470, 84).addBox(-2.100F, -1.800F, -1.100F, 4.200F, 3.600F, 2.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -3.100F, -3.800F, -0.2443F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(132, 37).addBox(-4.400F, -3.900F, -1.500F, 8.800F, 7.800F, 3.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -1.400F, 4.100F, 0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(406, 74).addBox(-3.700F, -2.300F, -1.400F, 7.400F, 4.600F, 2.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 2.600F, 3.700F, -0.1745F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(380, 2).addBox(-1.200F, -2.800F, -3.800F, 2.400F, 5.600F, 7.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-4.500F, -2.000F, -0.400F, 0.0000F, -0.1745F, 0.2094F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(356, 2).addBox(-1.200F, -2.800F, -3.800F, 2.400F, 5.600F, 7.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.500F, -2.000F, -0.400F, 0.0000F, 0.1745F, -0.2094F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(222, 37).addBox(-1.100F, -2.300F, -3.000F, 2.200F, 4.600F, 6.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-4.300F, 1.600F, -1.200F, 0.0000F, -0.2443F, -0.1745F));
        part.addOrReplaceChild("c_15", CubeListBuilder.create().texOffs(202, 37).addBox(-1.100F, -2.300F, -3.000F, 2.200F, 4.600F, 6.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(4.300F, 1.600F, -1.200F, 0.0000F, 0.2443F, 0.1745F));
        part.addOrReplaceChild("c_16", CubeListBuilder.create().texOffs(452, 103).addBox(-1.900F, -1.000F, -1.300F, 3.800F, 2.000F, 2.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-2.600F, -3.400F, -2.800F, -0.1745F, -0.2793F, -0.3840F));
        part.addOrReplaceChild("c_17", CubeListBuilder.create().texOffs(436, 103).addBox(-1.900F, -1.000F, -1.300F, 3.800F, 2.000F, 2.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(2.600F, -3.400F, -2.800F, -0.1745F, 0.2793F, 0.3840F));
        part.addOrReplaceChild("c_18", CubeListBuilder.create().texOffs(390, 37).addBox(-1.300F, -3.200F, -1.800F, 2.600F, 6.400F, 3.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-4.300F, -0.600F, 3.300F, 0.1047F, 0.3491F, 0.1396F));
        part.addOrReplaceChild("c_19", CubeListBuilder.create().texOffs(374, 37).addBox(-1.300F, -3.200F, -1.800F, 2.600F, 6.400F, 3.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.300F, -0.600F, 3.300F, 0.1047F, -0.3491F, -0.1396F));
        return part;
    }
    private static PartDefinition build_ear_l(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("ear_l", CubeListBuilder.create()
                , PartPose.offset(-3.400F, -4.200F, 0.800F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(260, 37).addBox(-1.700F, -3.210F, -1.600F, 3.400F, 6.420F, 3.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-1.100F, -1.800F, 0.200F, -0.0798F, 0.0000F, -0.2838F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(476, 50).addBox(-1.500F, -3.353F, -1.400F, 3.000F, 6.705F, 2.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-1.900F, -6.800F, 0.700F, -0.1148F, 0.0000F, -0.0384F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(412, 62).addBox(-1.200F, -3.128F, -1.000F, 2.400F, 6.256F, 2.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-1.650F, -11.800F, 1.300F, -0.1230F, 0.0000F, 0.1449F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(86, 94).addBox(-0.750F, -2.112F, -0.600F, 1.500F, 4.224F, 1.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-0.950F, -15.800F, 1.800F, -0.1215F, 0.0000F, 0.2154F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(362, 62).addBox(-1.600F, -3.054F, -0.900F, 3.200F, 6.107F, 1.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.200F, -2.300F, -0.200F, -0.0840F, 0.0000F, -0.2552F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(388, 62).addBox(-1.400F, -3.107F, -0.800F, 2.800F, 6.213F, 1.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-0.600F, -7.000F, 0.300F, -0.1239F, 0.0000F, -0.0831F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(156, 84).addBox(-1.000F, -2.592F, -0.600F, 2.000F, 5.184F, 1.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.700F, -11.400F, 0.900F, -0.1487F, 0.0000F, 0.0499F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(500, 37).addBox(-0.700F, -4.188F, -0.800F, 1.400F, 8.375F, 1.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-1.900F, -4.300F, -0.600F, -0.0536F, 0.0000F, -0.1344F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(122, 62).addBox(-1.100F, -3.887F, -0.900F, 2.200F, 7.774F, 1.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-2.300F, -3.800F, 2.000F, -0.2454F, 0.0000F, -0.3515F));
        return part;
    }
    private static PartDefinition build_ear_r(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("ear_r", CubeListBuilder.create()
                , PartPose.offset(3.400F, -4.200F, 0.800F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(242, 37).addBox(-1.700F, -3.210F, -1.600F, 3.400F, 6.420F, 3.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(1.100F, -1.800F, 0.200F, -0.0798F, -0.0000F, 0.2838F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(462, 50).addBox(-1.500F, -3.353F, -1.400F, 3.000F, 6.705F, 2.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(1.900F, -6.800F, 0.700F, -0.1148F, -0.0000F, 0.0384F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(400, 62).addBox(-1.200F, -3.128F, -1.000F, 2.400F, 6.256F, 2.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(1.650F, -11.800F, 1.300F, -0.1230F, -0.0000F, -0.1449F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(76, 94).addBox(-0.750F, -2.112F, -0.600F, 1.500F, 4.224F, 1.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.950F, -15.800F, 1.800F, -0.1215F, -0.0000F, -0.2154F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(348, 62).addBox(-1.600F, -3.054F, -0.900F, 3.200F, 6.107F, 1.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-0.200F, -2.300F, -0.200F, -0.0840F, -0.0000F, 0.2552F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(376, 62).addBox(-1.400F, -3.107F, -0.800F, 2.800F, 6.213F, 1.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.600F, -7.000F, 0.300F, -0.1239F, -0.0000F, 0.0831F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(146, 84).addBox(-1.000F, -2.592F, -0.600F, 2.000F, 5.184F, 1.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.700F, -11.400F, 0.900F, -0.1487F, -0.0000F, -0.0499F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(490, 37).addBox(-0.700F, -4.188F, -0.800F, 1.400F, 8.375F, 1.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(1.900F, -4.300F, -0.600F, -0.0536F, -0.0000F, 0.1344F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(110, 62).addBox(-1.100F, -3.887F, -0.900F, 2.200F, 7.774F, 1.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(2.300F, -3.800F, 2.000F, -0.2454F, -0.0000F, 0.3515F));
        return part;
    }
    private static PartDefinition build_tail_upper(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("tail_upper", CubeListBuilder.create()
                , PartPose.offset(0.000F, 9.000F, 0.200F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(296, 2).addBox(-3.300F, -3.300F, -3.100F, 6.600F, 6.600F, 6.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.200F, 0.200F, -0.0698F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(278, 62).addBox(-2.500F, -2.900F, -1.100F, 5.000F, 5.800F, 2.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 0.600F, -2.800F, -0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(210, 103).addBox(-1.700F, -2.000F, -0.700F, 3.400F, 4.000F, 1.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 1.200F, -3.700F, -0.1047F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(480, 103).addBox(-1.100F, -1.300F, -0.600F, 2.200F, 2.600F, 1.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, 1.200F, -4.100F, -0.1047F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(272, 50).addBox(-2.700F, -3.100F, -1.100F, 5.400F, 6.200F, 2.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.400F, 3.000F, 0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(468, 103).addBox(-1.200F, -1.500F, -0.600F, 2.400F, 3.000F, 1.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, 0.800F, 3.800F, 0.1047F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(348, 22).addBox(-1.400F, -3.200F, -2.400F, 2.800F, 6.400F, 4.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.800F, -0.400F, 0.000F, -0.0698F, -0.1745F, -0.1745F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(330, 22).addBox(-1.400F, -3.200F, -2.400F, 2.800F, 6.400F, 4.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(3.800F, -0.400F, 0.000F, -0.0698F, 0.1745F, 0.1745F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(136, 84).addBox(-1.000F, -2.600F, -1.000F, 2.000F, 5.200F, 2.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-3.200F, 1.400F, -1.800F, -0.1047F, -0.2793F, -0.2443F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(126, 84).addBox(-1.000F, -2.600F, -1.000F, 2.000F, 5.200F, 2.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(3.200F, 1.400F, -1.800F, -0.1047F, 0.2793F, 0.2443F));
        return part;
    }
    private static PartDefinition build_tail_lower(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("tail_lower", CubeListBuilder.create()
                .texOffs(250, 50).addBox(-2.200F, -2.500F, -2.100F, 4.400F, 4.400F, 4.200F, new CubeDeformation(inflate + 0.000F))
                , PartPose.offset(0.000F, 5.500F, 0.000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(186, 2).addBox(-3.300F, -4.700F, -2.200F, 6.600F, 9.400F, 4.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 4.900F, 0.000F, -0.0349F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(104, 37).addBox(-4.300F, -3.100F, -1.700F, 8.600F, 6.200F, 3.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 3.700F, 0.000F, -0.0349F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(234, 22).addBox(-2.600F, -4.400F, -1.100F, 5.200F, 8.800F, 2.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, 5.100F, -2.000F, -0.0698F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(214, 22).addBox(-2.600F, -4.400F, -1.100F, 5.200F, 8.800F, 2.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 5.100F, 2.000F, 0.0349F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(90, 84).addBox(-1.100F, -3.000F, -0.600F, 2.200F, 6.000F, 1.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, 4.300F, -2.800F, -0.0698F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(194, 22).addBox(-2.500F, -3.900F, -1.600F, 5.000F, 7.800F, 3.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 11.300F, 0.200F, -0.0698F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(332, 62).addBox(-1.600F, -2.800F, -1.100F, 3.200F, 5.600F, 2.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 16.300F, 0.600F, -0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(66, 94).addBox(-0.900F, -2.200F, -0.700F, 1.800F, 4.400F, 1.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 19.900F, 1.000F, -0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(390, 22).addBox(-1.300F, -4.900F, -0.900F, 2.600F, 9.800F, 1.800F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, 10.100F, 2.000F, -0.0698F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(2, 84).addBox(-1.900F, -2.400F, -1.200F, 3.800F, 4.800F, 2.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-4.200F, 1.500F, 0.000F, 0.0000F, -0.1745F, -0.4189F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(484, 74).addBox(-1.900F, -2.400F, -1.200F, 3.800F, 4.800F, 2.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(4.200F, 1.500F, 0.000F, 0.0000F, 0.1745F, 0.4189F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(378, 22).addBox(-1.000F, -4.300F, -1.100F, 2.000F, 8.600F, 2.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.400F, 6.900F, 0.200F, -0.0349F, -0.1396F, 0.2443F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(366, 22).addBox(-1.000F, -4.300F, -1.100F, 2.000F, 8.600F, 2.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(3.400F, 6.900F, 0.200F, -0.0349F, 0.1396F, -0.2443F));
        return part;
    }
    private static PartDefinition build_side_fin_l(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("side_fin_l", CubeListBuilder.create()
                , PartPose.offset(-3.200F, -3.000F, 0.600F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(358, 37).addBox(-1.600F, -3.749F, -1.300F, 3.200F, 7.499F, 2.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-1.900F, 1.700F, 1.000F, 0.2766F, 0.0000F, 0.4794F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(476, 37).addBox(-1.400F, -3.905F, -1.100F, 2.800F, 7.811F, 2.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-4.100F, 6.900F, 2.900F, 0.3688F, 0.0000F, 0.3217F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(98, 62).addBox(-1.100F, -3.787F, -0.800F, 2.200F, 7.573F, 1.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-5.500F, 12.300F, 5.100F, 0.3810F, 0.0000F, 0.1831F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(474, 62).addBox(-0.700F, -3.171F, -0.550F, 1.400F, 6.343F, 1.100F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-6.200F, 17.300F, 7.100F, 0.3718F, 0.0000F, 0.0867F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(74, 62).addBox(-1.400F, -3.531F, -0.800F, 2.800F, 7.062F, 1.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-2.700F, 3.200F, 1.400F, 0.2943F, 0.0000F, 0.4297F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(50, 62).addBox(-1.300F, -3.676F, -0.700F, 2.600F, 7.353F, 1.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-4.500F, 8.200F, 3.200F, 0.3555F, 0.0000F, 0.2630F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(454, 62).addBox(-1.000F, -3.468F, -0.600F, 2.000F, 6.936F, 1.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.500F, 13.300F, 5.200F, 0.3780F, 0.0000F, 0.1194F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(78, 84).addBox(-1.200F, -2.657F, -0.900F, 2.400F, 5.314F, 1.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-2.300F, 0.300F, -0.100F, 0.2239F, 0.0000F, 0.5248F));
        return part;
    }
    private static PartDefinition build_side_fin_r(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("side_fin_r", CubeListBuilder.create()
                , PartPose.offset(3.200F, -3.000F, 0.600F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(342, 37).addBox(-1.600F, -3.749F, -1.300F, 3.200F, 7.499F, 2.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(1.900F, 1.700F, 1.000F, 0.2766F, -0.0000F, -0.4794F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(462, 37).addBox(-1.400F, -3.905F, -1.100F, 2.800F, 7.811F, 2.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.100F, 6.900F, 2.900F, 0.3688F, -0.0000F, -0.3217F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(86, 62).addBox(-1.100F, -3.787F, -0.800F, 2.200F, 7.573F, 1.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(5.500F, 12.300F, 5.100F, 0.3810F, -0.0000F, -0.1831F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(464, 62).addBox(-0.700F, -3.171F, -0.550F, 1.400F, 6.343F, 1.100F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(6.200F, 17.300F, 7.100F, 0.3718F, -0.0000F, -0.0867F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(62, 62).addBox(-1.400F, -3.531F, -0.800F, 2.800F, 7.062F, 1.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(2.700F, 3.200F, 1.400F, 0.2943F, -0.0000F, -0.4297F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(38, 62).addBox(-1.300F, -3.676F, -0.700F, 2.600F, 7.353F, 1.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(4.500F, 8.200F, 3.200F, 0.3555F, -0.0000F, -0.2630F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(444, 62).addBox(-1.000F, -3.468F, -0.600F, 2.000F, 6.936F, 1.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(5.500F, 13.300F, 5.200F, 0.3780F, -0.0000F, -0.1194F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(66, 84).addBox(-1.200F, -2.657F, -0.900F, 2.400F, 5.314F, 1.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(2.300F, 0.300F, -0.100F, 0.2239F, -0.0000F, -0.5248F));
        return part;
    }
    private static PartDefinition build_wing_l_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_l_root", CubeListBuilder.create()
                , PartPose.offset(-5.500F, -6.500F, 0.600F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(280, 74).addBox(-3.870F, -1.700F, -1.800F, 7.740F, 3.400F, 3.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.100F, -0.800F, 0.500F, 0.0000F, 0.1609F, 0.2292F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(228, 74).addBox(-3.693F, -1.600F, -1.700F, 7.387F, 3.200F, 3.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-7.400F, -1.700F, 1.550F, 0.0000F, 0.2199F, 0.0689F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(326, 103).addBox(-3.375F, -1.000F, -1.200F, 6.750F, 2.000F, 2.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-6.100F, -3.200F, 1.300F, 0.0000F, 0.1758F, 0.1068F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(70, 37).addBox(-5.556F, -3.100F, -1.700F, 11.112F, 6.200F, 3.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-4.600F, 2.500F, 1.300F, 0.0000F, 0.1890F, 0.0426F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(222, 50).addBox(-4.588F, -3.200F, -1.400F, 9.177F, 6.400F, 2.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-6.900F, 3.100F, 1.600F, 0.0000F, 0.2072F, 0.0525F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(32, 74).addBox(-5.279F, -2.200F, -1.100F, 10.557F, 4.400F, 2.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-5.300F, 6.800F, 1.400F, 0.0000F, 0.1798F, -0.0227F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(30, 103).addBox(-4.358F, -0.900F, -1.700F, 8.716F, 1.800F, 3.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.700F, 3.100F, 1.600F, 0.0000F, 0.2183F, -0.0555F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(146, 74).addBox(-4.602F, -2.200F, -1.100F, 9.204F, 4.400F, 2.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-4.200F, 1.300F, 2.500F, 0.0000F, 0.1773F, 0.0513F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(34, 94).addBox(-2.000F, -2.000F, -1.400F, 4.000F, 4.000F, 2.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-3.900F, 4.100F, 0.400F, 0.0000F, 0.1745F, 0.7854F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(2, 94).addBox(-1.400F, -1.400F, -1.700F, 2.800F, 2.800F, 3.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-3.900F, 4.100F, 0.400F, 0.0000F, 0.1745F, 0.0000F));
        return part;
    }
    private static PartDefinition build_wing_l_talon(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_l_talon", CubeListBuilder.create()
                , PartPose.offset(-5.000F, 4.000F, -0.400F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(312, 22).addBox(-2.500F, -4.376F, -1.400F, 5.000F, 8.752F, 2.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.500F, 3.000F, 1.800F, 0.1792F, 0.0000F, 0.5042F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(20, 22).addBox(-2.300F, -4.574F, -1.200F, 4.600F, 9.148F, 2.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-5.500F, 9.000F, 3.300F, 0.2587F, 0.0000F, 0.4241F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(448, 37).addBox(-1.900F, -4.237F, -1.000F, 3.800F, 8.473F, 2.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-7.800F, 15.100F, 5.100F, 0.2798F, 0.0000F, 0.2915F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(26, 62).addBox(-1.300F, -3.878F, -0.750F, 2.600F, 7.757F, 1.500F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-9.200F, 20.900F, 6.900F, 0.3065F, 0.0000F, 0.1766F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(434, 62).addBox(-0.750F, -3.004F, -0.550F, 1.500F, 6.008F, 1.100F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-9.800F, 25.900F, 8.500F, 0.3077F, 0.0000F, 0.0454F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(326, 37).addBox(-2.300F, -4.249F, -0.900F, 4.600F, 8.498F, 1.800F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-1.200F, 4.400F, 1.800F, 0.1817F, 0.0000F, 0.4773F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(294, 37).addBox(-2.400F, -4.340F, -0.900F, 4.800F, 8.681F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-4.000F, 10.300F, 3.300F, 0.2686F, 0.0000F, 0.4089F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(420, 37).addBox(-2.000F, -4.054F, -0.750F, 4.000F, 8.108F, 1.500F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-6.200F, 16.200F, 5.100F, 0.2882F, 0.0000F, 0.3009F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(2, 62).addBox(-1.400F, -3.634F, -0.600F, 2.800F, 7.268F, 1.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-7.800F, 21.700F, 6.900F, 0.3225F, 0.0000F, 0.2630F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(54, 84).addBox(-1.500F, -2.680F, -1.000F, 3.000F, 5.361F, 2.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-0.900F, 1.700F, 0.600F, 0.1770F, 0.0000F, 0.4637F));
        return part;
    }
    private static PartDefinition build_wing_l_mid(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_l_mid", CubeListBuilder.create()
                , PartPose.offset(-6.500F, 4.000F, 0.800F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(280, 84).addBox(-5.673F, -1.500F, -1.600F, 11.345F, 3.000F, 3.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.100F, -5.100F, 2.300F, 0.0000F, 0.2388F, -0.0887F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(344, 94).addBox(-6.518F, -1.400F, -1.400F, 13.036F, 2.800F, 2.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-16.000F, -3.500F, 4.750F, 0.0000F, 0.2749F, -0.2356F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(278, 103).addBox(-4.136F, -1.000F, -1.100F, 8.273F, 2.000F, 2.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-9.200F, -7.000F, 2.800F, 0.0000F, 0.2302F, 0.0880F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(74, 22).addBox(-6.361F, -3.600F, -1.600F, 12.721F, 7.200F, 3.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-7.400F, -1.000F, 2.500F, 0.0000F, 0.2520F, -0.1391F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(36, 50).addBox(-6.468F, -3.400F, -1.400F, 12.935F, 6.800F, 2.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-16.800F, 0.700F, 5.150F, 0.0000F, 0.2770F, -0.1974F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(256, 94).addBox(-10.893F, -1.100F, -1.300F, 21.787F, 2.200F, 2.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-12.100F, -2.400F, 3.900F, 0.0000F, 0.2648F, -0.1634F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(432, 2).addBox(-4.400F, -4.400F, -1.900F, 8.800F, 8.800F, 3.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-12.200F, 1.100F, 3.800F, 0.0000F, 0.2793F, 0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(448, 74).addBox(-1.500F, -1.500F, -2.050F, 3.000F, 3.000F, 4.100F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-12.200F, 1.100F, 3.800F, 0.0000F, 0.2793F, 0.7854F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(150, 94).addBox(-10.838F, -0.800F, -1.800F, 21.677F, 1.600F, 3.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-12.400F, 1.400F, 4.000F, 0.0000F, 0.2721F, -0.1616F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(2, 37).addBox(-6.346F, -3.900F, -1.200F, 12.692F, 7.800F, 2.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-7.500F, 5.400F, 2.700F, 0.0000F, 0.2569F, -0.1419F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(436, 22).addBox(-6.413F, -3.700F, -1.100F, 12.827F, 7.400F, 2.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-16.700F, 6.900F, 5.350F, 0.0000F, 0.2841F, -0.1618F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(206, 84).addBox(-8.002F, -2.100F, -0.900F, 16.003F, 4.200F, 1.800F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-11.700F, 9.400F, 4.000F, 0.0000F, 0.2686F, -0.1073F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(170, 22).addBox(-3.800F, -4.199F, -1.100F, 7.600F, 8.397F, 2.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-14.800F, 10.100F, 5.600F, 0.1840F, 0.0000F, -0.1244F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(448, 50).addBox(-1.800F, -3.773F, -0.750F, 3.600F, 7.547F, 1.500F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-13.700F, 16.100F, 6.800F, 0.2049F, 0.0000F, -0.2450F));
        return part;
    }
    private static PartDefinition build_wing_l_outer(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_l_outer", CubeListBuilder.create()
                , PartPose.offset(-20.000F, 2.500F, 5.400F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(476, 94).addBox(-5.707F, -1.400F, -1.300F, 11.414F, 2.800F, 2.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-4.600F, -3.600F, 2.150F, 0.0000F, 0.3204F, -0.2784F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(412, 94).addBox(-5.782F, -1.200F, -1.100F, 11.563F, 2.400F, 2.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-13.000F, -1.300F, 5.300F, 0.0000F, 0.3732F, -0.2562F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(42, 111).addBox(-5.250F, -1.000F, -0.850F, 10.501F, 2.000F, 1.700F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-21.000F, 0.300F, 8.800F, 0.0000F, 0.4391F, -0.1309F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(92, 111).addBox(-3.901F, -0.750F, -0.600F, 7.803F, 1.500F, 1.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-27.500F, 0.200F, 12.100F, 0.0000F, 0.4969F, 0.2187F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(102, 50).addBox(-5.668F, -3.100F, -1.200F, 11.335F, 6.200F, 2.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-4.800F, 0.200F, 2.500F, 0.0000F, 0.3344F, -0.2337F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(344, 84).addBox(-5.526F, -2.500F, -1.000F, 11.052F, 5.000F, 2.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-13.100F, 1.900F, 5.600F, 0.0000F, 0.3672F, -0.1691F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(136, 103).addBox(-4.939F, -1.800F, -0.750F, 9.877F, 3.600F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-20.800F, 2.500F, 8.900F, 0.0000F, 0.4410F, 0.0278F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(162, 62).addBox(-5.465F, -3.400F, -1.000F, 10.929F, 6.800F, 2.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-4.900F, 5.400F, 2.700F, 0.0000F, 0.3473F, -0.1454F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(90, 74).addBox(-5.233F, -2.600F, -0.800F, 10.466F, 5.200F, 1.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-12.900F, 5.800F, 5.800F, 0.0000F, 0.3889F, 0.0513F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(84, 103).addBox(-4.901F, -1.700F, -0.600F, 9.801F, 3.400F, 1.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-20.300F, 4.700F, 9.000F, 0.0000F, 0.4168F, 0.2517F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(258, 62).addBox(-3.300F, -3.325F, -0.900F, 6.600F, 6.651F, 1.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-5.500F, 7.500F, 3.500F, 0.1937F, 0.0000F, -0.1974F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(30, 84).addBox(-1.500F, -2.787F, -0.600F, 3.000F, 5.574F, 1.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-4.300F, 12.000F, 4.500F, 0.2318F, 0.0000F, -0.3367F));
        return part;
    }
    private static PartDefinition build_wing_r_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_r_root", CubeListBuilder.create()
                , PartPose.offset(5.500F, -6.500F, 0.600F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(254, 74).addBox(-3.870F, -1.700F, -1.800F, 7.740F, 3.400F, 3.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.100F, -0.800F, 0.500F, 0.0000F, -0.1609F, -0.2292F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(202, 74).addBox(-3.693F, -1.600F, -1.700F, 7.387F, 3.200F, 3.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(7.400F, -1.700F, 1.550F, 0.0000F, -0.2199F, -0.0689F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(304, 103).addBox(-3.375F, -1.000F, -1.200F, 6.750F, 2.000F, 2.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(6.100F, -3.200F, 1.300F, 0.0000F, -0.1758F, -0.1068F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(36, 37).addBox(-5.556F, -3.100F, -1.700F, 11.112F, 6.200F, 3.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(4.600F, 2.500F, 1.300F, 0.0000F, -0.1890F, -0.0426F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(194, 50).addBox(-4.588F, -3.200F, -1.400F, 9.177F, 6.400F, 2.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(6.900F, 3.100F, 1.600F, 0.0000F, -0.2072F, -0.0525F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(2, 74).addBox(-5.279F, -2.200F, -1.100F, 10.557F, 4.400F, 2.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(5.300F, 6.800F, 1.400F, 0.0000F, -0.1798F, 0.0227F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(2, 103).addBox(-4.358F, -0.900F, -1.700F, 8.716F, 1.800F, 3.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(7.700F, 3.100F, 1.600F, 0.0000F, -0.2183F, 0.0555F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(118, 74).addBox(-4.602F, -2.200F, -1.100F, 9.204F, 4.400F, 2.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.200F, 1.300F, 2.500F, 0.0000F, -0.1773F, -0.0513F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(18, 94).addBox(-2.000F, -2.000F, -1.400F, 4.000F, 4.000F, 2.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(3.900F, 4.100F, 0.400F, 0.0000F, -0.1745F, -0.7854F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(488, 84).addBox(-1.400F, -1.400F, -1.700F, 2.800F, 2.800F, 3.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(3.900F, 4.100F, 0.400F, 0.0000F, -0.1745F, 0.0000F));
        return part;
    }
    private static PartDefinition build_wing_r_talon(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_r_talon", CubeListBuilder.create()
                , PartPose.offset(5.000F, 4.000F, -0.400F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(294, 22).addBox(-2.500F, -4.376F, -1.400F, 5.000F, 8.752F, 2.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.500F, 3.000F, 1.800F, 0.1792F, -0.0000F, -0.5042F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(2, 22).addBox(-2.300F, -4.574F, -1.200F, 4.600F, 9.148F, 2.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(5.500F, 9.000F, 3.300F, 0.2587F, -0.0000F, -0.4241F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(434, 37).addBox(-1.900F, -4.237F, -1.000F, 3.800F, 8.473F, 2.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(7.800F, 15.100F, 5.100F, 0.2798F, -0.0000F, -0.2915F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(14, 62).addBox(-1.300F, -3.878F, -0.750F, 2.600F, 7.757F, 1.500F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(9.200F, 20.900F, 6.900F, 0.3065F, -0.0000F, -0.1766F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(424, 62).addBox(-0.750F, -3.004F, -0.550F, 1.500F, 6.008F, 1.100F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(9.800F, 25.900F, 8.500F, 0.3077F, -0.0000F, -0.0454F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(310, 37).addBox(-2.300F, -4.249F, -0.900F, 4.600F, 8.498F, 1.800F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(1.200F, 4.400F, 1.800F, 0.1817F, -0.0000F, -0.4773F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(278, 37).addBox(-2.400F, -4.340F, -0.900F, 4.800F, 8.681F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(4.000F, 10.300F, 3.300F, 0.2686F, -0.0000F, -0.4089F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(406, 37).addBox(-2.000F, -4.054F, -0.750F, 4.000F, 8.108F, 1.500F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(6.200F, 16.200F, 5.100F, 0.2882F, -0.0000F, -0.3009F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(490, 50).addBox(-1.400F, -3.634F, -0.600F, 2.800F, 7.268F, 1.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(7.800F, 21.700F, 6.900F, 0.3225F, -0.0000F, -0.2630F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(42, 84).addBox(-1.500F, -2.680F, -1.000F, 3.000F, 5.361F, 2.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.900F, 1.700F, 0.600F, 0.1770F, -0.0000F, -0.4637F));
        return part;
    }
    private static PartDefinition build_wing_r_mid(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_r_mid", CubeListBuilder.create()
                , PartPose.offset(6.500F, 4.000F, 0.800F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(246, 84).addBox(-5.673F, -1.500F, -1.600F, 11.345F, 3.000F, 3.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(7.100F, -5.100F, 2.300F, 0.0000F, -0.2388F, 0.0887F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(308, 94).addBox(-6.518F, -1.400F, -1.400F, 13.036F, 2.800F, 2.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(16.000F, -3.500F, 4.750F, 0.0000F, -0.2749F, 0.2356F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(252, 103).addBox(-4.136F, -1.000F, -1.100F, 8.273F, 2.000F, 2.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(9.200F, -7.000F, 2.800F, 0.0000F, -0.2302F, -0.0880F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(38, 22).addBox(-6.361F, -3.600F, -1.600F, 12.721F, 7.200F, 3.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(7.400F, -1.000F, 2.500F, 0.0000F, -0.2520F, 0.1391F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(2, 50).addBox(-6.468F, -3.400F, -1.400F, 12.935F, 6.800F, 2.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(16.800F, 0.700F, 5.150F, 0.0000F, -0.2770F, 0.1974F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(204, 94).addBox(-10.893F, -1.100F, -1.300F, 21.787F, 2.200F, 2.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(12.100F, -2.400F, 3.900F, 0.0000F, -0.2648F, 0.1634F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(404, 2).addBox(-4.400F, -4.400F, -1.900F, 8.800F, 8.800F, 3.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(12.200F, 1.100F, 3.800F, 0.0000F, -0.2793F, 0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(430, 74).addBox(-1.500F, -1.500F, -2.050F, 3.000F, 3.000F, 4.100F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(12.200F, 1.100F, 3.800F, 0.0000F, -0.2793F, -0.7854F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(96, 94).addBox(-10.838F, -0.800F, -1.800F, 21.677F, 1.600F, 3.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(12.400F, 1.400F, 4.000F, 0.0000F, -0.2721F, 0.1616F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(470, 22).addBox(-6.346F, -3.900F, -1.200F, 12.692F, 7.800F, 2.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(7.500F, 5.400F, 2.700F, 0.0000F, -0.2569F, 0.1419F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(402, 22).addBox(-6.413F, -3.700F, -1.100F, 12.827F, 7.400F, 2.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(16.700F, 6.900F, 5.350F, 0.0000F, -0.2841F, 0.1618F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(166, 84).addBox(-8.002F, -2.100F, -0.900F, 16.003F, 4.200F, 1.800F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(11.700F, 9.400F, 4.000F, 0.0000F, -0.2686F, 0.1073F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(146, 22).addBox(-3.800F, -4.199F, -1.100F, 7.600F, 8.397F, 2.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(14.800F, 10.100F, 5.600F, 0.1840F, -0.0000F, 0.1244F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(434, 50).addBox(-1.800F, -3.773F, -0.750F, 3.600F, 7.547F, 1.500F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(13.700F, 16.100F, 6.800F, 0.2049F, -0.0000F, 0.2450F));
        return part;
    }
    private static PartDefinition build_wing_r_outer(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("wing_r_outer", CubeListBuilder.create()
                , PartPose.offset(20.000F, 2.500F, 5.400F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(444, 94).addBox(-5.707F, -1.400F, -1.300F, 11.414F, 2.800F, 2.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(4.600F, -3.600F, 2.150F, 0.0000F, -0.3204F, 0.2784F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(380, 94).addBox(-5.782F, -1.200F, -1.100F, 11.563F, 2.400F, 2.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(13.000F, -1.300F, 5.300F, 0.0000F, -0.3732F, 0.2562F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(14, 111).addBox(-5.250F, -1.000F, -0.850F, 10.501F, 2.000F, 1.700F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(21.000F, 0.300F, 8.800F, 0.0000F, -0.4391F, 0.1309F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(70, 111).addBox(-3.901F, -0.750F, -0.600F, 7.803F, 1.500F, 1.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(27.500F, 0.200F, 12.100F, 0.0000F, -0.4969F, -0.2187F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(70, 50).addBox(-5.668F, -3.100F, -1.200F, 11.335F, 6.200F, 2.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(4.800F, 0.200F, 2.500F, 0.0000F, -0.3344F, 0.2337F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(314, 84).addBox(-5.526F, -2.500F, -1.000F, 11.052F, 5.000F, 2.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(13.100F, 1.900F, 5.600F, 0.0000F, -0.3672F, 0.1691F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(110, 103).addBox(-4.939F, -1.800F, -0.750F, 9.877F, 3.600F, 1.500F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(20.800F, 2.500F, 8.900F, 0.0000F, -0.4410F, -0.0278F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(134, 62).addBox(-5.465F, -3.400F, -1.000F, 10.929F, 6.800F, 2.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.900F, 5.400F, 2.700F, 0.0000F, -0.3473F, 0.1454F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(62, 74).addBox(-5.233F, -2.600F, -0.800F, 10.466F, 5.200F, 1.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(12.900F, 5.800F, 5.800F, 0.0000F, -0.3889F, -0.0513F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(58, 103).addBox(-4.901F, -1.700F, -0.600F, 9.801F, 3.400F, 1.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(20.300F, 4.700F, 9.000F, 0.0000F, -0.4168F, -0.2517F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(238, 62).addBox(-3.300F, -3.325F, -0.900F, 6.600F, 6.651F, 1.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(5.500F, 7.500F, 3.500F, 0.1937F, -0.0000F, 0.1974F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(18, 84).addBox(-1.500F, -2.787F, -0.600F, 3.000F, 5.574F, 1.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(4.300F, 12.000F, 4.500F, 0.2318F, -0.0000F, 0.3367F));
        return part;
    }
    private static PartDefinition build_orbit_ring(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("orbit_ring", CubeListBuilder.create()
                , PartPose.offset(0.000F, -1.000F, 1.000F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // Animations are driven by BedrockAnimationLoader in ThunderManifestationRenderer.
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
