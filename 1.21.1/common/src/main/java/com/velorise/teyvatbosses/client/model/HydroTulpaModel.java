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

public class HydroTulpaModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("hydro_tulpa"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE =
            new ModelLayerLocation(TeyvatBossesConstants.id("hydro_tulpa"), "emissive");
    public static final String[] ALL_BONES = { "root", "vortex_base", "vortex_mid", "hip_fin_l", "hip_fin_r", "torso", "chest", "neck", "head", "crest", "pauldron_l", "pauldron_r", "arm_l_upper", "arm_l_fore", "arm_l_hand", "arm_r_upper", "arm_r_fore", "arm_r_hand", "weapon_spear", "weapon_sword", "weapon_hammer" };

    private final ModelPart root;
    private final Map<String, ModelPart> bones = new HashMap<>();
    private final Map<String, PartPose> initialPoses = new HashMap<>();

    public HydroTulpaModel(ModelPart rootPart) {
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

    private void hideBone(String name) {
        ModelPart p = bones.get(name);
        if (p != null) { p.xScale = 0.0F; p.yScale = 0.0F; p.zScale = 0.0F; }
    }

    public void resetPose() {
        for (Map.Entry<String, ModelPart> e : bones.entrySet()) {
            PartPose pose = initialPoses.get(e.getKey());
            ModelPart p = e.getValue();
            if (pose != null) p.loadPose(pose);
            p.xScale = 1.0F; p.yScale = 1.0F; p.zScale = 1.0F;
            p.visible = true;
        }
        hideBone("weapon_spear");
        hideBone("weapon_sword");
        hideBone("weapon_hammer");
    }

    public void copyPoseFrom(HydroTulpaModel<?> other) {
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
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.09F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = build_root(rootDef, inflate);
        PartDefinition b_vortex_base = build_vortex_base(b_root, inflate);
        PartDefinition b_vortex_mid = build_vortex_mid(b_vortex_base, inflate);
        PartDefinition b_hip_fin_l = build_hip_fin_l(b_vortex_mid, inflate);
        PartDefinition b_hip_fin_r = build_hip_fin_r(b_vortex_mid, inflate);
        PartDefinition b_torso = build_torso(b_vortex_mid, inflate);
        PartDefinition b_chest = build_chest(b_torso, inflate);
        PartDefinition b_neck = build_neck(b_chest, inflate);
        PartDefinition b_head = build_head(b_neck, inflate);
        PartDefinition b_crest = build_crest(b_head, inflate);
        PartDefinition b_pauldron_l = build_pauldron_l(b_chest, inflate);
        PartDefinition b_pauldron_r = build_pauldron_r(b_chest, inflate);
        PartDefinition b_arm_l_upper = build_arm_l_upper(b_chest, inflate);
        PartDefinition b_arm_l_fore = build_arm_l_fore(b_arm_l_upper, inflate);
        PartDefinition b_arm_l_hand = build_arm_l_hand(b_arm_l_fore, inflate);
        PartDefinition b_arm_r_upper = build_arm_r_upper(b_chest, inflate);
        PartDefinition b_arm_r_fore = build_arm_r_fore(b_arm_r_upper, inflate);
        PartDefinition b_arm_r_hand = build_arm_r_hand(b_arm_r_fore, inflate);
        PartDefinition b_weapon_spear = build_weapon_spear(b_arm_r_hand, inflate);
        PartDefinition b_weapon_sword = build_weapon_sword(b_arm_l_hand, inflate);
        PartDefinition b_weapon_hammer = build_weapon_hammer(b_arm_r_hand, inflate);
        return LayerDefinition.create(mesh, 512, 512);
    }
    private static PartDefinition build_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("root", CubeListBuilder.create()
                , PartPose.offset(0.000F, 24.000F, 0.000F));
        return part;
    }
    private static PartDefinition build_vortex_base(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("vortex_base", CubeListBuilder.create()
                .texOffs(126, 37).addBox(-7.800F, -1.200F, -7.400F, 15.600F, 3.600F, 15.600F, new CubeDeformation(inflate + 0.000F))
                , PartPose.offset(0.000F, -2.000F, 0.000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(286, 37).addBox(-7.400F, -1.800F, -7.400F, 14.800F, 3.600F, 14.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 0.200F, 0.400F, 0.0000F, 0.7854F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(134, 60).addBox(-6.300F, -1.800F, -6.300F, 12.600F, 3.600F, 12.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -2.200F, 0.400F, 0.0000F, 0.3142F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(378, 60).addBox(-6.000F, -1.800F, -6.000F, 12.000F, 3.600F, 12.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -2.600F, 0.400F, 0.0000F, 1.0996F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(2, 80).addBox(-5.100F, -1.800F, -5.100F, 10.200F, 3.600F, 10.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -5.400F, 0.400F, 0.0000F, 0.5934F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(388, 80).addBox(-4.800F, -1.800F, -4.800F, 9.600F, 3.600F, 9.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, -5.800F, 0.400F, 0.0000F, 1.3788F, 0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(380, 97).addBox(-1.600F, -3.800F, -2.200F, 3.200F, 7.600F, 4.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.600F, -2.400F, -3.200F, 0.4189F, -0.4189F, -0.3840F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(360, 97).addBox(-1.600F, -3.800F, -2.200F, 3.200F, 7.600F, 4.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(7.600F, -2.400F, -3.200F, 0.4189F, 0.4189F, 0.3840F));
        return part;
    }
    private static PartDefinition build_vortex_mid(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("vortex_mid", CubeListBuilder.create()
                , PartPose.offset(0.000F, -8.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(232, 97).addBox(-4.300F, -1.900F, -4.300F, 8.600F, 3.800F, 8.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.600F, 0.800F, -0.1396F, 0.2094F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(194, 97).addBox(-4.100F, -1.900F, -4.100F, 8.200F, 3.800F, 8.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -1.000F, 0.800F, -0.1396F, 0.9948F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(70, 113).addBox(-3.800F, -1.900F, -3.800F, 7.600F, 3.800F, 7.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -3.800F, 0.800F, -0.1396F, 0.4538F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(36, 113).addBox(-3.600F, -1.900F, -3.600F, 7.200F, 3.800F, 7.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -4.200F, 0.800F, -0.1396F, 1.2392F, 0.0000F));
        return part;
    }
    private static PartDefinition build_hip_fin_l(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("hip_fin_l", CubeListBuilder.create()
                , PartPose.offset(-6.500F, -3.500F, 0.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(492, 113).addBox(-1.800F, -2.945F, -1.900F, 3.600F, 5.890F, 3.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.800F, 2.600F, 0.800F, 0.2138F, 0.0000F, -0.9708F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(456, 113).addBox(-1.600F, -2.613F, -1.700F, 3.200F, 5.226F, 3.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-3.500F, -0.500F, -0.400F, 0.3414F, 0.0000F, -0.4182F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(386, 127).addBox(-1.200F, -2.459F, -1.300F, 2.400F, 4.918F, 2.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-3.600F, -4.000F, -1.800F, 0.3637F, 0.0000F, 0.3906F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(428, 127).addBox(-1.100F, -1.600F, -1.100F, 2.200F, 3.200F, 2.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-1.700F, -7.100F, -3.300F, -0.2443F, -0.3142F, 0.4887F));
        return part;
    }
    private static PartDefinition build_hip_fin_r(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("hip_fin_r", CubeListBuilder.create()
                , PartPose.offset(6.500F, -3.500F, 0.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(474, 113).addBox(-1.800F, -2.945F, -1.900F, 3.600F, 5.890F, 3.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.800F, 2.600F, 0.800F, 0.2138F, 0.0000F, 0.9708F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(438, 113).addBox(-1.600F, -2.613F, -1.700F, 3.200F, 5.226F, 3.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(3.500F, -0.500F, -0.400F, 0.3414F, 0.0000F, 0.4182F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(372, 127).addBox(-1.200F, -2.459F, -1.300F, 2.400F, 4.918F, 2.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(3.600F, -4.000F, -1.800F, 0.3637F, 0.0000F, -0.3906F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(414, 127).addBox(-1.100F, -1.600F, -1.100F, 2.200F, 3.200F, 2.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(1.700F, -7.100F, -3.300F, -0.2443F, 0.3142F, -0.4887F));
        return part;
    }
    private static PartDefinition build_torso(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("torso", CubeListBuilder.create()
                , PartPose.offset(0.000F, -6.500F, 1.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(188, 60).addBox(-4.800F, -3.400F, -4.600F, 9.600F, 6.800F, 9.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.100F, -0.400F, -0.2793F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(468, 37).addBox(-4.100F, -3.400F, -5.200F, 8.200F, 6.800F, 10.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -1.500F, -0.400F, -0.2793F, 0.3840F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(192, 37).addBox(-6.700F, -3.900F, -5.700F, 13.400F, 7.800F, 11.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -6.300F, -1.600F, -0.4538F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(2, 37).addBox(-5.700F, -3.900F, -6.300F, 11.400F, 7.800F, 12.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -6.700F, -1.600F, -0.4538F, 0.3142F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(214, 113).addBox(-3.800F, -3.700F, -1.600F, 7.600F, 7.400F, 3.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -3.900F, -6.800F, -0.3840F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(298, 127).addBox(-2.500F, -2.400F, -1.400F, 5.000F, 4.800F, 2.800F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, 0.500F, -5.600F, -0.2094F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(102, 60).addBox(-2.400F, -4.000F, -4.800F, 4.800F, 8.000F, 9.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.800F, -6.100F, -0.800F, -0.4189F, -0.2094F, 0.2793F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(70, 60).addBox(-2.400F, -4.000F, -4.800F, 4.800F, 8.000F, 9.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(6.800F, -6.100F, -0.800F, -0.4189F, 0.2094F, -0.2793F));
        return part;
    }
    private static PartDefinition build_chest(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("chest", CubeListBuilder.create()
                , PartPose.offset(0.000F, -10.000F, -3.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(308, 2).addBox(-9.300F, -5.400F, -6.800F, 18.600F, 10.800F, 13.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.900F, -1.900F, -0.6283F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(184, 2).addBox(-7.900F, -5.900F, -7.600F, 15.800F, 11.800F, 15.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -2.500F, -1.900F, -0.6283F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(348, 37).addBox(-8.200F, -4.300F, -4.800F, 16.400F, 8.600F, 9.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -6.300F, 4.700F, -0.7679F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(428, 60).addBox(-5.800F, -3.400F, -4.200F, 11.600F, 6.800F, 8.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -9.700F, 3.700F, -0.8378F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(270, 97).addBox(-5.200F, -3.800F, -2.100F, 10.400F, 7.600F, 4.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -0.300F, -8.300F, -0.5585F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(400, 127).addBox(-1.700F, -2.200F, -0.900F, 3.400F, 4.400F, 1.800F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, -1.100F, -10.100F, -0.5585F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(270, 80).addBox(-3.900F, -4.100F, -2.700F, 7.800F, 8.200F, 5.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.200F, -2.100F, -7.300F, -0.5585F, -0.3491F, 0.2443F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(240, 80).addBox(-3.900F, -4.100F, -2.700F, 7.800F, 8.200F, 5.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(6.200F, -2.100F, -7.300F, -0.5585F, 0.3491F, -0.2443F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(90, 37).addBox(-2.900F, -4.600F, -5.300F, 5.800F, 9.200F, 10.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-10.400F, -2.900F, -0.100F, -0.5236F, -0.1745F, 0.3491F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(54, 37).addBox(-2.900F, -4.600F, -5.300F, 5.800F, 9.200F, 10.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(10.400F, -2.900F, -0.100F, -0.5236F, 0.1745F, -0.3491F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(332, 97).addBox(-2.800F, -2.700F, -3.400F, 5.600F, 5.400F, 6.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-6.800F, -8.900F, 5.100F, -0.7330F, 0.3142F, -0.3142F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(304, 97).addBox(-2.800F, -2.700F, -3.400F, 5.600F, 5.400F, 6.800F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(6.800F, -8.900F, 5.100F, -0.7330F, -0.3142F, 0.3142F));
        return part;
    }
    private static PartDefinition build_neck(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("neck", CubeListBuilder.create()
                , PartPose.offset(0.000F, -5.500F, -8.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(230, 60).addBox(-4.600F, -3.800F, -4.400F, 9.200F, 7.600F, 8.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.200F, -0.900F, -0.9076F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(104, 113).addBox(-4.100F, -2.700F, -2.700F, 8.200F, 5.400F, 5.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 1.200F, -3.100F, -0.7679F, 0.0000F, 0.0000F));
        return part;
    }
    private static PartDefinition build_head(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("head", CubeListBuilder.create()
                , PartPose.offset(0.000F, 0.500F, -5.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(246, 37).addBox(-4.400F, -4.900F, -4.700F, 8.800F, 9.800F, 9.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.100F, -0.100F, -0.2443F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(90, 97).addBox(-3.800F, -4.200F, -2.200F, 7.600F, 8.400F, 4.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -2.900F, -3.700F, -0.2094F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(324, 113).addBox(-2.600F, -3.300F, -1.900F, 5.200F, 6.600F, 3.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 3.100F, -4.500F, 0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(210, 127).addBox(-1.400F, -2.800F, -1.300F, 2.800F, 5.600F, 2.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, 7.900F, -3.900F, 0.3142F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(106, 127).addBox(-3.100F, -3.100F, -0.800F, 6.200F, 6.200F, 1.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.700F, -6.000F, -0.1047F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(280, 127).addBox(-3.000F, -3.000F, -0.700F, 6.000F, 6.000F, 1.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, 0.700F, -6.700F, -0.1047F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(354, 60).addBox(-2.000F, -4.800F, -3.400F, 4.000F, 9.600F, 6.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-4.800F, -1.300F, -1.300F, -0.2443F, -0.4538F, 0.3142F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(330, 60).addBox(-2.000F, -4.800F, -3.400F, 4.000F, 9.600F, 6.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.800F, -1.300F, -1.300F, -0.2443F, 0.4538F, -0.3142F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(366, 80).addBox(-1.900F, -4.300F, -2.800F, 3.800F, 8.600F, 5.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-7.600F, -4.900F, 2.900F, -0.4887F, -0.4887F, -0.3840F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(344, 80).addBox(-1.900F, -4.300F, -2.800F, 3.800F, 8.600F, 5.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(7.600F, -4.900F, 2.900F, -0.4887F, 0.4887F, 0.3840F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(436, 97).addBox(-1.400F, -3.800F, -2.100F, 2.800F, 7.600F, 4.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-3.600F, -7.700F, -0.700F, -0.4189F, -0.3142F, -0.3142F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(418, 97).addBox(-1.400F, -3.800F, -2.100F, 2.800F, 7.600F, 4.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(3.600F, -7.700F, -0.700F, -0.4189F, 0.3142F, 0.3142F));
        return part;
    }
    private static PartDefinition build_crest(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("crest", CubeListBuilder.create()
                , PartPose.offset(0.000F, -7.500F, 2.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(436, 37).addBox(-2.500F, -4.400F, -4.600F, 5.000F, 8.800F, 9.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.600F, -0.200F, -0.4887F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(472, 60).addBox(-1.700F, -4.400F, -3.400F, 3.400F, 8.800F, 6.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -7.800F, 2.600F, -0.5934F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(262, 113).addBox(-0.900F, -3.700F, -2.000F, 1.800F, 7.400F, 4.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -13.600F, 5.400F, -0.6632F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(442, 127).addBox(-1.100F, -2.400F, -1.000F, 2.200F, 4.800F, 2.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -2.200F, -4.400F, -0.4538F, 0.0000F, 0.0000F));
        return part;
    }
    private static PartDefinition build_pauldron_l(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("pauldron_l", CubeListBuilder.create()
                , PartPose.offset(-11.000F, -9.500F, -1.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(84, 80).addBox(-3.921F, -2.700F, -4.300F, 7.842F, 5.400F, 8.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(1.700F, -0.400F, -1.100F, 0.0000F, 0.1878F, 0.1911F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(2, 113).addBox(-4.058F, -2.200F, -3.400F, 8.115F, 4.400F, 6.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-4.500F, -1.800F, 0.400F, 0.0000F, 0.2740F, 0.2525F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(252, 127).addBox(-3.946F, -1.400F, -2.100F, 7.891F, 2.800F, 4.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-10.200F, -4.300F, 2.200F, 0.0000F, 0.2820F, 0.5791F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(408, 113).addBox(-3.705F, -1.800F, -2.600F, 7.411F, 3.600F, 5.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(1.100F, -5.100F, -0.500F, 0.0000F, 0.1278F, 0.7400F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(68, 127).addBox(-6.452F, -1.900F, -2.200F, 12.905F, 3.800F, 4.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-1.700F, -1.200F, 4.800F, 0.0000F, 0.1653F, 0.1864F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(358, 127).addBox(-1.500F, -2.400F, -1.200F, 3.000F, 4.800F, 2.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-2.000F, -0.600F, -4.300F, -0.3840F, -0.2793F, 0.7854F));
        return part;
    }
    private static PartDefinition build_pauldron_r(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("pauldron_r", CubeListBuilder.create()
                , PartPose.offset(11.000F, -9.500F, -1.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(48, 80).addBox(-3.921F, -2.700F, -4.300F, 7.842F, 5.400F, 8.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-1.700F, -0.400F, -1.100F, 0.0000F, -0.1878F, -0.1911F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(454, 97).addBox(-4.058F, -2.200F, -3.400F, 8.115F, 4.400F, 6.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.500F, -1.800F, 0.400F, 0.0000F, -0.2740F, -0.2525F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(224, 127).addBox(-3.946F, -1.400F, -2.100F, 7.891F, 2.800F, 4.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(10.200F, -4.300F, 2.200F, 0.0000F, -0.2820F, -0.5791F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(378, 113).addBox(-3.705F, -1.800F, -2.600F, 7.411F, 3.600F, 5.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-1.100F, -5.100F, -0.500F, 0.0000F, -0.1278F, -0.7400F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(30, 127).addBox(-6.452F, -1.900F, -2.200F, 12.905F, 3.800F, 4.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(1.700F, -1.200F, 4.800F, 0.0000F, -0.1653F, -0.1864F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(344, 127).addBox(-1.500F, -2.400F, -1.200F, 3.000F, 4.800F, 2.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(2.000F, -0.600F, -4.300F, -0.3840F, 0.2793F, -0.7854F));
        return part;
    }
    private static PartDefinition build_arm_l_upper(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("arm_l_upper", CubeListBuilder.create()
                , PartPose.offset(-13.500F, -4.500F, 0.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(36, 60).addBox(-3.700F, -4.691F, -3.700F, 7.400F, 9.382F, 7.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.200F, 1.400F, 0.300F, 0.1347F, 0.0000F, 0.9978F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(300, 60).addBox(-3.300F, -4.745F, -3.300F, 6.600F, 9.489F, 6.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-7.800F, 6.200F, 1.100F, 0.0798F, 0.0000F, 0.7288F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(210, 80).addBox(-3.100F, -3.600F, -3.100F, 6.200F, 7.200F, 6.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-3.900F, 2.600F, -0.400F, -0.2094F, -0.1745F, -0.7679F));
        return part;
    }
    private static PartDefinition build_arm_l_fore(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("arm_l_fore", CubeListBuilder.create()
                , PartPose.offset(-10.000F, 9.000F, 1.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(150, 80).addBox(-3.500F, -3.575F, -3.500F, 7.000F, 7.150F, 7.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-1.500F, 2.000F, -1.300F, -0.3662F, 0.0000F, 0.5667F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(32, 97).addBox(-3.200F, -3.428F, -3.200F, 6.400F, 6.855F, 6.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-4.000F, 6.200F, -3.700F, -0.5501F, 0.0000F, 0.5028F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(322, 80).addBox(-1.700F, -4.300F, -2.700F, 3.400F, 8.600F, 5.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-4.300F, 1.400F, 0.100F, -0.4538F, -0.3142F, -0.5236F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(362, 113).addBox(-1.200F, -3.200F, -1.900F, 2.400F, 6.400F, 3.800F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-6.300F, -1.800F, 1.700F, -0.5585F, -0.3840F, -0.6981F));
        return part;
    }
    private static PartDefinition build_arm_l_hand(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("arm_l_hand", CubeListBuilder.create()
                , PartPose.offset(-5.000F, 8.000F, -5.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(460, 80).addBox(-3.700F, -3.900F, -2.600F, 7.400F, 7.800F, 5.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.900F, 1.400F, -0.900F, -0.3142F, -0.4538F, -0.4189F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(188, 113).addBox(-3.100F, -3.200F, -2.200F, 6.200F, 6.400F, 4.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-2.100F, 2.600F, -1.700F, -0.3142F, -0.4538F, -0.4189F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(196, 127).addBox(-1.300F, -2.600F, -1.300F, 2.600F, 5.200F, 2.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(2.100F, 2.800F, -4.900F, -0.6283F, -0.3491F, 0.4887F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(168, 127).addBox(-1.300F, -2.900F, -1.300F, 2.600F, 5.800F, 2.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-0.700F, 6.600F, -4.700F, -0.5236F, -0.3491F, -0.1396F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(16, 127).addBox(-1.300F, -3.100F, -1.300F, 2.600F, 6.200F, 2.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-3.700F, 7.200F, -2.700F, -0.3142F, -0.3491F, -0.4887F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(140, 127).addBox(-1.300F, -2.900F, -1.300F, 2.600F, 5.800F, 2.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-5.700F, 5.800F, -0.100F, -0.0698F, -0.3491F, -0.8029F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(330, 127).addBox(-1.300F, -2.500F, -1.300F, 2.600F, 5.000F, 2.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.100F, 3.400F, 2.300F, 0.2443F, -0.3491F, -1.0821F));
        return part;
    }
    private static PartDefinition build_arm_r_upper(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("arm_r_upper", CubeListBuilder.create()
                , PartPose.offset(13.500F, -4.500F, 0.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(2, 60).addBox(-3.700F, -4.691F, -3.700F, 7.400F, 9.382F, 7.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.200F, 1.400F, 0.300F, 0.1347F, 0.0000F, -0.9978F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(270, 60).addBox(-3.300F, -4.745F, -3.300F, 6.600F, 9.489F, 6.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(7.800F, 6.200F, 1.100F, 0.0798F, 0.0000F, -0.7288F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(180, 80).addBox(-3.100F, -3.600F, -3.100F, 6.200F, 7.200F, 6.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(3.900F, 2.600F, -0.400F, -0.2094F, 0.1745F, 0.7679F));
        return part;
    }
    private static PartDefinition build_arm_r_fore(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("arm_r_fore", CubeListBuilder.create()
                , PartPose.offset(10.000F, 9.000F, 1.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(120, 80).addBox(-3.500F, -3.575F, -3.500F, 7.000F, 7.150F, 7.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(1.500F, 2.000F, -1.300F, -0.3662F, 0.0000F, -0.5667F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(2, 97).addBox(-3.200F, -3.428F, -3.200F, 6.400F, 6.855F, 6.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.000F, 6.200F, -3.700F, -0.5501F, 0.0000F, -0.5028F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(300, 80).addBox(-1.700F, -4.300F, -2.700F, 3.400F, 8.600F, 5.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(4.300F, 1.400F, 0.100F, -0.4538F, 0.3142F, 0.5236F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(346, 113).addBox(-1.200F, -3.200F, -1.900F, 2.400F, 6.400F, 3.800F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(6.300F, -1.800F, 1.700F, -0.5585F, 0.3840F, 0.6981F));
        return part;
    }
    private static PartDefinition build_arm_r_hand(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("arm_r_hand", CubeListBuilder.create()
                , PartPose.offset(5.000F, 8.000F, -5.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(430, 80).addBox(-3.700F, -3.900F, -2.600F, 7.400F, 7.800F, 5.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.900F, 1.400F, -0.900F, -0.3142F, 0.4538F, 0.4189F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(162, 113).addBox(-3.100F, -3.200F, -2.200F, 6.200F, 6.400F, 4.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(2.100F, 2.600F, -1.700F, -0.3142F, 0.4538F, 0.4189F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(182, 127).addBox(-1.300F, -2.600F, -1.300F, 2.600F, 5.200F, 2.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-2.100F, 2.800F, -4.900F, -0.6283F, 0.3491F, -0.4887F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(154, 127).addBox(-1.300F, -2.900F, -1.300F, 2.600F, 5.800F, 2.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.700F, 6.600F, -4.700F, -0.5236F, 0.3491F, 0.1396F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(2, 127).addBox(-1.300F, -3.100F, -1.300F, 2.600F, 6.200F, 2.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(3.700F, 7.200F, -2.700F, -0.3142F, 0.3491F, 0.4887F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(126, 127).addBox(-1.300F, -2.900F, -1.300F, 2.600F, 5.800F, 2.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(5.700F, 5.800F, -0.100F, -0.0698F, 0.3491F, 0.8029F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(316, 127).addBox(-1.300F, -2.500F, -1.300F, 2.600F, 5.000F, 2.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(6.100F, 3.400F, 2.300F, 0.2443F, 0.3491F, 1.0821F));
        return part;
    }
    private static PartDefinition build_weapon_spear(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("weapon_spear", CubeListBuilder.create()
                .texOffs(70, 2).addBox(-1.200F, 1.300F, -24.000F, 2.400F, 2.400F, 28.000F, new CubeDeformation(inflate + 0.000F))
                , PartPose.offset(0.000F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(300, 113).addBox(-3.000F, -3.000F, -2.200F, 6.000F, 6.000F, 4.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 2.500F, -20.500F, 0.0000F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(418, 2).addBox(-2.200F, -2.200F, -8.500F, 4.400F, 4.400F, 17.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 2.500F, -30.000F, 0.0000F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(136, 113).addBox(-1.100F, -1.100F, -4.250F, 2.200F, 2.200F, 8.500F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, 2.500F, -40.500F, 0.0000F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(276, 113).addBox(-1.700F, -1.700F, -3.250F, 3.400F, 3.400F, 6.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 2.500F, 5.500F, 0.0000F, 0.0000F, 0.7854F));
        return part;
    }
    private static PartDefinition build_weapon_sword(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("weapon_sword", CubeListBuilder.create()
                .texOffs(62, 97).addBox(-1.400F, -0.300F, -9.500F, 2.800F, 3.600F, 10.000F, new CubeDeformation(inflate + 0.000F))
                .texOffs(400, 97).addBox(-1.900F, -2.900F, -11.600F, 3.800F, 8.800F, 3.200F, new CubeDeformation(inflate + 0.002F))
                .texOffs(376, 2).addBox(-1.100F, -2.600F, -27.500F, 2.200F, 7.600F, 17.000F, new CubeDeformation(inflate + 0.004F))
                , PartPose.offset(0.000F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(404, 37).addBox(-0.900F, -3.000F, -6.500F, 1.800F, 6.000F, 13.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, 0.200F, -31.500F, -0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(240, 113).addBox(-0.700F, -1.800F, -3.750F, 1.400F, 3.600F, 7.500F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -1.200F, -40.000F, -0.2443F, 0.0000F, 0.0000F));
        return part;
    }
    private static PartDefinition build_weapon_hammer(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("weapon_hammer", CubeListBuilder.create()
                .texOffs(2, 2).addBox(-1.600F, 0.400F, -28.500F, 3.200F, 3.200F, 29.000F, new CubeDeformation(inflate + 0.000F))
                .texOffs(134, 2).addBox(-5.750F, -6.250F, -35.250F, 11.500F, 16.500F, 11.500F, new CubeDeformation(inflate + 0.002F))
                .texOffs(156, 97).addBox(-4.300F, -8.700F, -33.800F, 8.600F, 3.800F, 8.600F, new CubeDeformation(inflate + 0.006F))
                .texOffs(118, 97).addBox(-4.300F, 8.900F, -33.800F, 8.600F, 3.800F, 8.600F, new CubeDeformation(inflate + 0.008F))
                , PartPose.offset(0.000F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(250, 2).addBox(-6.750F, -6.250F, -6.750F, 13.500F, 12.500F, 13.500F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 2.000F, -29.500F, 0.0000F, 0.0000F, 0.7854F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
