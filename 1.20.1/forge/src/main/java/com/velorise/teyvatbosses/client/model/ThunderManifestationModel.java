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
 * Thunder Manifestation v7 — Fuller Genshin body proportions, brighter royal-violet palette & crisp high-contrast wing rib linework (4x HD 1024px).
 * Preserves all 20 animation bones and exact pivot offsets for 15 Blockbench clips.
 */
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
        PartDefinition b_root = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.000F, 24.000F, 0.000F));
        PartDefinition b_body = b_root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.000F, -32.000F, 0.000F));
        PartDefinition b_torso = b_body.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offset(0.000F, 0.000F, 0.000F));
        b_torso.addOrReplaceChild("torso_c0", CubeListBuilder.create().texOffs(28, 76).addBox(-3.000F, -3.400F, -2.400F, 6.000F, 6.800F, 4.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -4.600F, -0.500F, 0.2094F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("torso_c1", CubeListBuilder.create().texOffs(53, 76).addBox(-2.400F, -3.600F, -2.000F, 4.800F, 7.200F, 4.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 1.000F, -0.100F, -0.1396F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("torso_c2", CubeListBuilder.create().texOffs(100, 92).addBox(-1.700F, -2.700F, -1.500F, 3.400F, 5.400F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 6.400F, 0.600F, -0.2443F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("torso_c3", CubeListBuilder.create().texOffs(87, 2).addBox(-7.200F, -10.800F, -0.000F, 14.400F, 21.600F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(0.000F, 0.400F, -3.050F, 0.0524F, 0.0000F, 0.0000F));
        b_torso.addOrReplaceChild("torso_c4", CubeListBuilder.create().texOffs(119, 2).addBox(-6.900F, -10.800F, -0.000F, 13.800F, 21.600F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(0.000F, 0.400F, 2.450F, -0.0524F, 0.0000F, 0.0000F));
        PartDefinition b_collar = b_torso.addOrReplaceChild("collar", CubeListBuilder.create(), PartPose.offset(0.000F, -9.000F, 0.200F));
        b_collar.addOrReplaceChild("collar_c0", CubeListBuilder.create().texOffs(132, 92).addBox(-2.300F, -1.800F, -2.000F, 4.600F, 3.600F, 4.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.400F, -0.200F, 0.0000F, 0.0000F, 0.0000F));
        b_collar.addOrReplaceChild("collar_c1", CubeListBuilder.create().texOffs(171, 57).addBox(-8.200F, -5.700F, -0.000F, 16.400F, 11.400F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(-7.200F, -1.200F, 0.350F, -0.2094F, 0.2793F, 0.1396F));
        b_collar.addOrReplaceChild("collar_c2", CubeListBuilder.create().texOffs(185, 76).addBox(-6.800F, -4.700F, -0.000F, 13.600F, 9.400F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(-6.200F, -2.600F, 1.650F, -0.3142F, 0.4189F, 0.2443F));
        b_collar.addOrReplaceChild("collar_c3", CubeListBuilder.create().texOffs(207, 57).addBox(-8.200F, -5.700F, -0.000F, 16.400F, 11.400F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(7.200F, -1.200F, 0.350F, -0.2094F, -0.2793F, -0.1396F));
        b_collar.addOrReplaceChild("collar_c4", CubeListBuilder.create().texOffs(216, 76).addBox(-6.800F, -4.700F, -0.000F, 13.600F, 9.400F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(6.200F, -2.600F, 1.650F, -0.3142F, -0.4189F, -0.2443F));
        PartDefinition b_head = b_torso.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.000F, -14.800F, -0.800F));
        b_head.addOrReplaceChild("head_c0", CubeListBuilder.create().texOffs(70, 57).addBox(-3.200F, -3.200F, -3.100F, 6.400F, 6.400F, 6.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.400F, -0.300F, 0.0000F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("head_c1", CubeListBuilder.create().texOffs(2, 92).addBox(-3.700F, -2.500F, -2.500F, 7.400F, 5.000F, 5.000F, new CubeDeformation(inflate + -0.030F)), PartPose.offsetAndRotation(0.000F, 0.400F, -0.300F, 0.0000F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("head_c2", CubeListBuilder.create().texOffs(148, 57).addBox(-2.500F, -3.700F, -2.500F, 5.000F, 7.400F, 5.000F, new CubeDeformation(inflate + -0.030F)), PartPose.offsetAndRotation(0.000F, 0.400F, -0.300F, 0.0000F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("head_c3", CubeListBuilder.create().texOffs(2, 76).addBox(-2.500F, -2.500F, -3.100F, 5.000F, 5.000F, 6.200F, new CubeDeformation(inflate + -0.030F)), PartPose.offsetAndRotation(0.000F, 0.400F, -0.300F, 0.0000F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("head_c4", CubeListBuilder.create().texOffs(160, 76).addBox(-2.900F, -2.900F, -2.600F, 5.800F, 5.800F, 5.200F, new CubeDeformation(inflate + -0.050F)), PartPose.offsetAndRotation(0.000F, 0.400F, -0.300F, 0.0000F, 0.0000F, 0.7854F));
        b_head.addOrReplaceChild("head_c5", CubeListBuilder.create().texOffs(124, 57).addBox(-5.100F, -6.300F, -0.000F, 10.200F, 12.600F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(0.000F, -0.800F, -3.750F, 0.0000F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("head_c6", CubeListBuilder.create().texOffs(99, 57).addBox(-5.300F, -6.400F, -0.000F, 10.600F, 12.800F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(0.000F, -0.800F, 3.200F, 0.0000F, 0.0000F, 0.0000F));
        b_head.addOrReplaceChild("head_c7", CubeListBuilder.create().texOffs(153, 92).addBox(-3.000F, -1.000F, -2.500F, 6.000F, 2.000F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -3.200F, 0.300F, -0.1047F, 0.0000F, 0.0000F));
        PartDefinition b_ear_l = b_head.addOrReplaceChild("ear_l", CubeListBuilder.create(), PartPose.offset(-3.400F, -4.200F, 0.800F));
        b_ear_l.addOrReplaceChild("ear_l_c0", CubeListBuilder.create().texOffs(203, 34).addBox(-3.900F, -7.500F, -0.000F, 7.800F, 15.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(-0.350F, -3.100F, -0.220F, -0.1745F, -0.2443F, -0.1047F));
        b_ear_l.addOrReplaceChild("ear_l_c1", CubeListBuilder.create().texOffs(222, 34).addBox(-3.900F, -7.500F, -0.000F, 7.800F, 15.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(-0.350F, -3.100F, 0.140F, -0.1745F, -0.2443F, -0.1047F));
        b_ear_l.addOrReplaceChild("ear_l_c2", CubeListBuilder.create().texOffs(210, 92).addBox(-0.800F, -2.200F, -0.300F, 1.600F, 4.400F, 0.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.450F, -1.000F, 0.500F, -0.1745F, -0.2443F, -0.1047F));
        PartDefinition b_ear_r = b_head.addOrReplaceChild("ear_r", CubeListBuilder.create(), PartPose.offset(3.400F, -4.200F, 0.800F));
        b_ear_r.addOrReplaceChild("ear_r_c0", CubeListBuilder.create().texOffs(2, 57).addBox(-3.900F, -7.500F, -0.000F, 7.800F, 15.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(0.350F, -3.100F, -0.220F, -0.1745F, 0.2443F, 0.1047F));
        b_ear_r.addOrReplaceChild("ear_r_c1", CubeListBuilder.create().texOffs(21, 57).addBox(-3.900F, -7.500F, -0.000F, 7.800F, 15.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(0.350F, -3.100F, 0.140F, -0.1745F, 0.2443F, 0.1047F));
        b_ear_r.addOrReplaceChild("ear_r_c2", CubeListBuilder.create().texOffs(218, 92).addBox(-0.800F, -2.200F, -0.300F, 1.600F, 4.400F, 0.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.450F, -1.000F, 0.500F, -0.1745F, 0.2443F, 0.1047F));
        PartDefinition b_tail_upper = b_torso.addOrReplaceChild("tail_upper", CubeListBuilder.create(), PartPose.offset(0.000F, 9.000F, 0.200F));
        b_tail_upper.addOrReplaceChild("tail_upper_c0", CubeListBuilder.create().texOffs(83, 92).addBox(-1.800F, -2.900F, -1.600F, 3.600F, 5.800F, 3.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.200F, 0.500F, -0.1396F, 0.0000F, 0.0000F));
        b_tail_upper.addOrReplaceChild("tail_upper_c1", CubeListBuilder.create().texOffs(30, 92).addBox(-4.600F, -4.900F, -0.000F, 9.200F, 9.800F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(0.000F, 0.400F, -1.350F, -0.0873F, 0.0000F, 0.0000F));
        b_tail_upper.addOrReplaceChild("tail_upper_c2", CubeListBuilder.create().texOffs(52, 92).addBox(-4.600F, -4.900F, -0.000F, 9.200F, 9.800F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(0.000F, 0.400F, 2.250F, -0.0873F, 0.0000F, 0.0000F));
        PartDefinition b_tail_lower = b_tail_upper.addOrReplaceChild("tail_lower", CubeListBuilder.create(), PartPose.offset(0.000F, 5.500F, 0.000F));
        b_tail_lower.addOrReplaceChild("tail_lower_c0", CubeListBuilder.create().texOffs(58, 2).addBox(-6.300F, -11.700F, -0.000F, 12.600F, 23.400F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(0.000F, 9.400F, -0.200F, -0.1745F, 0.0000F, 0.0000F));
        b_tail_lower.addOrReplaceChild("tail_lower_c1", CubeListBuilder.create().texOffs(74, 92).addBox(-0.800F, -4.100F, -0.525F, 1.600F, 8.200F, 1.050F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 5.400F, 0.000F, -0.1745F, 0.0000F, 0.0000F));
        PartDefinition b_side_fin_l = b_tail_upper.addOrReplaceChild("side_fin_l", CubeListBuilder.create(), PartPose.offset(-3.200F, -3.000F, 0.600F));
        b_side_fin_l.addOrReplaceChild("side_fin_l_c0", CubeListBuilder.create().texOffs(40, 57).addBox(-3.000F, -7.400F, -0.000F, 6.000F, 14.800F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(-1.000F, 4.600F, 0.400F, 0.1396F, -0.1745F, -0.3142F));
        PartDefinition b_side_fin_r = b_tail_upper.addOrReplaceChild("side_fin_r", CubeListBuilder.create(), PartPose.offset(3.200F, -3.000F, 0.600F));
        b_side_fin_r.addOrReplaceChild("side_fin_r_c0", CubeListBuilder.create().texOffs(55, 57).addBox(-3.000F, -7.400F, -0.000F, 6.000F, 14.800F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(1.000F, 4.600F, 0.400F, 0.1396F, 0.1745F, 0.3142F));
        PartDefinition b_wing_l_root = b_torso.addOrReplaceChild("wing_l_root", CubeListBuilder.create(), PartPose.offset(-5.500F, -6.500F, 0.600F));
        b_wing_l_root.addOrReplaceChild("wing_l_root_c0", CubeListBuilder.create().texOffs(74, 76).addBox(-9.800F, -5.300F, -0.000F, 19.600F, 10.600F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(-6.400F, 3.200F, 0.150F, 0.0698F, 0.2094F, 0.3491F));
        b_wing_l_root.addOrReplaceChild("wing_l_root_c1", CubeListBuilder.create().texOffs(134, 106).addBox(-5.600F, -0.750F, -0.525F, 11.200F, 1.500F, 1.050F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.600F, 2.000F, 0.800F, 0.0698F, 0.2094F, 0.3840F));
        b_wing_l_root.addOrReplaceChild("wing_l_root_c2", CubeListBuilder.create().texOffs(178, 92).addBox(-2.000F, -2.000F, -1.100F, 4.000F, 4.000F, 2.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.200F, 5.600F, -0.350F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition b_wing_l_talon = b_wing_l_root.addOrReplaceChild("wing_l_talon", CubeListBuilder.create(), PartPose.offset(-5.000F, 4.000F, -0.400F));
        b_wing_l_talon.addOrReplaceChild("wing_l_talon_c0", CubeListBuilder.create().texOffs(2, 2).addBox(-6.100F, -14.000F, -0.000F, 12.200F, 28.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(-4.800F, 13.000F, 0.400F, 0.1047F, 0.1745F, 0.3142F));
        b_wing_l_talon.addOrReplaceChild("wing_l_talon_c1", CubeListBuilder.create().texOffs(116, 92).addBox(-0.700F, -3.800F, -0.425F, 1.400F, 7.600F, 0.850F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-1.400F, 4.400F, 0.850F, 0.1047F, 0.1745F, 0.3840F));
        PartDefinition b_wing_l_mid = b_wing_l_root.addOrReplaceChild("wing_l_mid", CubeListBuilder.create(), PartPose.offset(-6.500F, 4.000F, 0.800F));
        b_wing_l_mid.addOrReplaceChild("wing_l_mid_c0", CubeListBuilder.create().texOffs(150, 2).addBox(-12.800F, -9.400F, -0.000F, 25.600F, 18.800F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(-10.800F, 3.800F, 2.200F, 0.0698F, 0.2793F, 0.2443F));
        b_wing_l_mid.addOrReplaceChild("wing_l_mid_c1", CubeListBuilder.create().texOffs(2, 106).addBox(-7.200F, -0.750F, -0.475F, 14.400F, 1.500F, 0.950F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-10.200F, -0.800F, 2.650F, 0.0698F, 0.2793F, 0.2443F));
        PartDefinition b_wing_l_outer = b_wing_l_mid.addOrReplaceChild("wing_l_outer", CubeListBuilder.create(), PartPose.offset(-20.000F, 2.500F, 5.400F));
        b_wing_l_outer.addOrReplaceChild("wing_l_outer_c0", CubeListBuilder.create().texOffs(57, 34).addBox(-17.400F, -8.800F, -0.000F, 34.800F, 17.600F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(-14.000F, 3.600F, 2.900F, 0.0349F, 0.2793F, 0.1396F));
        b_wing_l_outer.addOrReplaceChild("wing_l_outer_c1", CubeListBuilder.create().texOffs(70, 106).addBox(-6.700F, -0.700F, -0.450F, 13.400F, 1.400F, 0.900F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.200F, -0.800F, 1.850F, 0.0349F, 0.2793F, 0.1745F));
        b_wing_l_outer.addOrReplaceChild("wing_l_outer_c2", CubeListBuilder.create().texOffs(190, 106).addBox(-4.800F, -0.550F, -0.375F, 9.600F, 1.100F, 0.750F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-19.200F, 1.100F, 4.450F, 0.0349F, 0.2793F, 0.0349F));
        PartDefinition b_wing_r_root = b_torso.addOrReplaceChild("wing_r_root", CubeListBuilder.create(), PartPose.offset(5.500F, -6.500F, 0.600F));
        b_wing_r_root.addOrReplaceChild("wing_r_root_c0", CubeListBuilder.create().texOffs(117, 76).addBox(-9.800F, -5.300F, -0.000F, 19.600F, 10.600F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(6.400F, 3.200F, 0.150F, 0.0698F, -0.2094F, -0.3491F));
        b_wing_r_root.addOrReplaceChild("wing_r_root_c1", CubeListBuilder.create().texOffs(162, 106).addBox(-5.600F, -0.750F, -0.525F, 11.200F, 1.500F, 1.050F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(5.600F, 2.000F, 0.800F, 0.0698F, -0.2094F, -0.3840F));
        b_wing_r_root.addOrReplaceChild("wing_r_root_c2", CubeListBuilder.create().texOffs(194, 92).addBox(-2.000F, -2.000F, -1.100F, 4.000F, 4.000F, 2.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(5.200F, 5.600F, -0.350F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition b_wing_r_talon = b_wing_r_root.addOrReplaceChild("wing_r_talon", CubeListBuilder.create(), PartPose.offset(5.000F, 4.000F, -0.400F));
        b_wing_r_talon.addOrReplaceChild("wing_r_talon_c0", CubeListBuilder.create().texOffs(30, 2).addBox(-6.100F, -14.000F, -0.000F, 12.200F, 28.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(4.800F, 13.000F, 0.400F, 0.1047F, -0.1745F, -0.3142F));
        b_wing_r_talon.addOrReplaceChild("wing_r_talon_c1", CubeListBuilder.create().texOffs(124, 92).addBox(-0.700F, -3.800F, -0.425F, 1.400F, 7.600F, 0.850F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(1.400F, 4.400F, 0.850F, 0.1047F, -0.1745F, -0.3840F));
        PartDefinition b_wing_r_mid = b_wing_r_root.addOrReplaceChild("wing_r_mid", CubeListBuilder.create(), PartPose.offset(6.500F, 4.000F, 0.800F));
        b_wing_r_mid.addOrReplaceChild("wing_r_mid_c0", CubeListBuilder.create().texOffs(2, 34).addBox(-12.800F, -9.400F, -0.000F, 25.600F, 18.800F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(10.800F, 3.800F, 2.200F, 0.0698F, -0.2793F, -0.2443F));
        b_wing_r_mid.addOrReplaceChild("wing_r_mid_c1", CubeListBuilder.create().texOffs(36, 106).addBox(-7.200F, -0.750F, -0.475F, 14.400F, 1.500F, 0.950F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(10.200F, -0.800F, 2.650F, 0.0698F, -0.2793F, -0.2443F));
        PartDefinition b_wing_r_outer = b_wing_r_mid.addOrReplaceChild("wing_r_outer", CubeListBuilder.create(), PartPose.offset(20.000F, 2.500F, 5.400F));
        b_wing_r_outer.addOrReplaceChild("wing_r_outer_c0", CubeListBuilder.create().texOffs(130, 34).addBox(-17.400F, -8.800F, -0.000F, 34.800F, 17.600F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.030F)), PartPose.offsetAndRotation(14.000F, 3.600F, 2.900F, 0.0349F, -0.2793F, -0.1396F));
        b_wing_r_outer.addOrReplaceChild("wing_r_outer_c1", CubeListBuilder.create().texOffs(102, 106).addBox(-6.700F, -0.700F, -0.450F, 13.400F, 1.400F, 0.900F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(7.200F, -0.800F, 1.850F, 0.0349F, -0.2793F, -0.1745F));
        b_wing_r_outer.addOrReplaceChild("wing_r_outer_c2", CubeListBuilder.create().texOffs(214, 106).addBox(-4.800F, -0.550F, -0.375F, 9.600F, 1.100F, 0.750F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(19.200F, 1.100F, 4.450F, 0.0349F, -0.2793F, -0.0349F));
        PartDefinition b_orbit_ring = b_body.addOrReplaceChild("orbit_ring", CubeListBuilder.create(), PartPose.offset(0.000F, -1.000F, 1.000F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
