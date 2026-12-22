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
    public static final String[] ALL_BONES = { "root", "vortex_base", "vortex_mid", "hip_fin_l", "hip_fin_r", "torso", "chest", "neck", "head", "crest", "pauldron_l", "pauldron_r", "arm_l_upper", "arm_l_fore", "arm_l_hand", "weapon_sword", "arm_r_upper", "arm_r_fore", "arm_r_hand", "weapon_spear", "weapon_hammer" };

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
        PartDefinition b_weapon_sword = build_weapon_sword(b_arm_l_hand, inflate);
        PartDefinition b_arm_r_upper = build_arm_r_upper(b_chest, inflate);
        PartDefinition b_arm_r_fore = build_arm_r_fore(b_arm_r_upper, inflate);
        PartDefinition b_arm_r_hand = build_arm_r_hand(b_arm_r_fore, inflate);
        PartDefinition b_weapon_spear = build_weapon_spear(b_arm_r_hand, inflate);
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
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(286, 37).addBox(-7.400F, -1.800F, -7.400F, 14.800F, 3.600F, 14.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 0.200F, 0.400F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(134, 60).addBox(-6.300F, -1.800F, -6.300F, 12.600F, 3.600F, 12.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -2.200F, 0.400F, -0.0000F, 0.3142F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(378, 60).addBox(-6.000F, -1.800F, -6.000F, 12.000F, 3.600F, 12.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -2.600F, 0.400F, -0.0000F, 1.0996F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(2, 80).addBox(-5.100F, -1.800F, -5.100F, 10.200F, 3.600F, 10.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -5.400F, 0.400F, -0.0000F, 0.5934F, -0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(388, 80).addBox(-4.800F, -1.800F, -4.800F, 9.600F, 3.600F, 9.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, -5.800F, 0.400F, -0.0000F, 1.3788F, -0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(380, 97).addBox(-1.600F, -3.800F, -2.200F, 3.200F, 7.600F, 4.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.600F, -2.400F, -3.200F, 0.4189F, -0.4189F, -0.3840F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(360, 97).addBox(-1.600F, -3.800F, -2.200F, 3.200F, 7.600F, 4.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(7.600F, -2.400F, -3.200F, 0.4189F, 0.4189F, 0.3840F));
        return part;
    }

    private static PartDefinition build_vortex_mid(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("vortex_mid", CubeListBuilder.create()
                , PartPose.offset(0.000F, -8.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(232, 97).addBox(-4.300F, -1.900F, -4.300F, 8.600F, 3.800F, 8.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.600F, 0.800F, -0.1396F, 0.2094F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(194, 97).addBox(-4.100F, -1.900F, -4.100F, 8.200F, 3.800F, 8.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -1.000F, 0.800F, -0.1396F, 0.9948F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(70, 113).addBox(-3.800F, -1.900F, -3.800F, 7.600F, 3.800F, 7.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -3.800F, 0.800F, -0.1396F, 0.4538F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(36, 113).addBox(-3.600F, -1.900F, -3.600F, 7.200F, 3.800F, 7.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -4.200F, 0.800F, -0.1396F, 1.2392F, -0.0000F));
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
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(188, 60).addBox(-4.800F, -3.400F, -4.600F, 9.600F, 6.800F, 9.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.100F, -0.400F, -0.2793F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(468, 37).addBox(-4.100F, -3.400F, -5.200F, 8.200F, 6.800F, 10.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -1.500F, -0.400F, -0.2793F, 0.3840F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(192, 37).addBox(-6.700F, -3.900F, -5.700F, 13.400F, 7.800F, 11.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -6.300F, -1.600F, -0.4538F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(2, 37).addBox(-5.700F, -3.900F, -6.300F, 11.400F, 7.800F, 12.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -6.700F, -1.600F, -0.4538F, 0.3142F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(214, 113).addBox(-3.800F, -3.700F, -1.600F, 7.600F, 7.400F, 3.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -3.900F, -6.800F, -0.3840F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(298, 127).addBox(-2.500F, -2.400F, -1.400F, 5.000F, 4.800F, 2.800F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, 0.500F, -5.600F, -0.2094F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(102, 60).addBox(-2.400F, -4.000F, -4.800F, 4.800F, 8.000F, 9.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.800F, -6.100F, -0.800F, -0.4189F, -0.2094F, 0.2793F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(70, 60).addBox(-2.400F, -4.000F, -4.800F, 4.800F, 8.000F, 9.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(6.800F, -6.100F, -0.800F, -0.4189F, 0.2094F, -0.2793F));
        return part;
    }

    private static PartDefinition build_chest(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("chest", CubeListBuilder.create()
                , PartPose.offset(0.000F, -10.000F, -3.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(308, 2).addBox(-9.300F, -5.400F, -6.800F, 18.600F, 10.800F, 13.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.900F, -1.900F, -0.6283F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(184, 2).addBox(-7.900F, -5.900F, -7.600F, 15.800F, 11.800F, 15.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -2.500F, -1.900F, -0.6283F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(348, 37).addBox(-8.200F, -4.300F, -4.800F, 16.400F, 8.600F, 9.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -6.300F, 4.700F, -0.7679F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(428, 60).addBox(-5.800F, -3.400F, -4.200F, 11.600F, 6.800F, 8.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -9.700F, 3.700F, -0.8378F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(270, 97).addBox(-5.200F, -3.800F, -2.100F, 10.400F, 7.600F, 4.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -0.300F, -8.300F, -0.5585F, 0.0000F, -0.0000F));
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
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(230, 60).addBox(-4.600F, -3.800F, -4.400F, 9.200F, 7.600F, 8.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.200F, -0.900F, -0.9076F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(104, 113).addBox(-4.100F, -2.700F, -2.700F, 8.200F, 5.400F, 5.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 1.200F, -3.100F, -0.7679F, 0.0000F, -0.0000F));
        return part;
    }

    private static PartDefinition build_head(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("head", CubeListBuilder.create()
                , PartPose.offset(0.000F, 0.500F, -5.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(246, 37).addBox(-4.400F, -4.900F, -4.700F, 8.800F, 9.800F, 9.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.100F, -0.100F, -0.2443F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(90, 97).addBox(-3.800F, -4.200F, -2.200F, 7.600F, 8.400F, 4.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -2.900F, -3.700F, -0.2094F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(324, 113).addBox(-2.600F, -3.300F, -1.900F, 5.200F, 6.600F, 3.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 3.100F, -4.500F, 0.1396F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(210, 127).addBox(-1.400F, -2.800F, -1.300F, 2.800F, 5.600F, 2.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, 7.900F, -3.900F, 0.3142F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(106, 127).addBox(-3.100F, -3.100F, -0.800F, 6.200F, 6.200F, 1.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, 0.700F, -6.000F, -0.1047F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(280, 127).addBox(-3.000F, -3.000F, -0.700F, 6.000F, 6.000F, 1.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, 0.700F, -6.700F, -0.1047F, 0.0000F, -0.0000F));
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
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(436, 37).addBox(-2.500F, -4.400F, -4.600F, 5.000F, 8.800F, 9.200F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.600F, -0.200F, -0.4887F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(472, 60).addBox(-1.700F, -4.400F, -3.400F, 3.400F, 8.800F, 6.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -7.800F, 2.600F, -0.5934F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(262, 113).addBox(-0.900F, -3.700F, -2.000F, 1.800F, 7.400F, 4.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -13.600F, 5.400F, -0.6632F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(442, 127).addBox(-1.100F, -2.400F, -1.000F, 2.200F, 4.800F, 2.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -2.200F, -4.400F, -0.4538F, 0.0000F, -0.0000F));
        return part;
    }

    private static PartDefinition build_pauldron_l(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("pauldron_l", CubeListBuilder.create()
                , PartPose.offset(-11.000F, -9.500F, -1.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(84, 80).addBox(-3.921F, -2.700F, -4.300F, 7.842F, 5.400F, 8.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(1.700F, -0.400F, -1.100F, -0.0000F, 0.1878F, 0.1911F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(2, 113).addBox(-4.057F, -2.200F, -3.400F, 8.114F, 4.400F, 6.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-4.500F, -1.800F, 0.400F, -0.0000F, 0.2740F, 0.2525F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(252, 127).addBox(-3.946F, -1.400F, -2.100F, 7.892F, 2.800F, 4.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-10.200F, -4.300F, 2.200F, -0.0000F, 0.2820F, 0.5791F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(408, 113).addBox(-3.705F, -1.800F, -2.600F, 7.410F, 3.600F, 5.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(1.100F, -5.100F, -0.500F, -0.0000F, 0.1278F, 0.7400F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(68, 127).addBox(-6.452F, -1.900F, -2.200F, 12.904F, 3.800F, 4.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-1.700F, -1.200F, 4.800F, -0.0000F, 0.1653F, 0.1864F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(358, 127).addBox(-1.500F, -2.400F, -1.200F, 3.000F, 4.800F, 2.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-2.000F, -0.600F, -4.300F, -0.3840F, -0.2793F, 0.7854F));
        return part;
    }

    private static PartDefinition build_pauldron_r(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("pauldron_r", CubeListBuilder.create()
                , PartPose.offset(11.000F, -9.500F, -1.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(48, 80).addBox(-3.921F, -2.700F, -4.300F, 7.842F, 5.400F, 8.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-1.700F, -0.400F, -1.100F, -0.0000F, -0.1878F, -0.1911F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(454, 97).addBox(-4.057F, -2.200F, -3.400F, 8.114F, 4.400F, 6.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.500F, -1.800F, 0.400F, -0.0000F, -0.2740F, -0.2525F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(224, 127).addBox(-3.946F, -1.400F, -2.100F, 7.892F, 2.800F, 4.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(10.200F, -4.300F, 2.200F, -0.0000F, -0.2820F, -0.5791F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(378, 113).addBox(-3.705F, -1.800F, -2.600F, 7.410F, 3.600F, 5.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-1.100F, -5.100F, -0.500F, -0.0000F, -0.1278F, -0.7400F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(30, 127).addBox(-6.452F, -1.900F, -2.200F, 12.904F, 3.800F, 4.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(1.700F, -1.200F, 4.800F, -0.0000F, -0.1653F, -0.1864F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(344, 127).addBox(-1.500F, -2.400F, -1.200F, 3.000F, 4.800F, 2.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(2.000F, -0.600F, -4.300F, -0.3840F, 0.2793F, -0.7854F));
        return part;
    }

    private static PartDefinition build_arm_l_upper(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("arm_l_upper", CubeListBuilder.create()
                , PartPose.offset(-13.500F, -4.500F, 0.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(36, 60).addBox(-3.700F, -4.691F, -3.700F, 7.400F, 9.382F, 7.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.200F, 1.400F, 0.300F, 0.1347F, 0.0000F, 0.9978F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(300, 60).addBox(-3.300F, -4.745F, -3.300F, 6.600F, 9.490F, 6.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-7.800F, 6.200F, 1.100F, 0.0798F, 0.0000F, 0.7288F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(210, 80).addBox(-3.100F, -3.600F, -3.100F, 6.200F, 7.200F, 6.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-3.900F, 2.600F, -0.400F, -0.2094F, -0.1745F, -0.7679F));
        return part;
    }

    private static PartDefinition build_arm_l_fore(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("arm_l_fore", CubeListBuilder.create()
                , PartPose.offset(-10.000F, 9.000F, 1.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(150, 80).addBox(-3.500F, -3.575F, -3.500F, 7.000F, 7.150F, 7.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-1.500F, 2.000F, -1.300F, -0.3662F, 0.0000F, 0.5667F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(32, 97).addBox(-3.200F, -3.427F, -3.200F, 6.400F, 6.854F, 6.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-4.000F, 6.200F, -3.700F, -0.5501F, 0.0000F, 0.5028F));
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

    private static PartDefinition build_weapon_sword(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("weapon_sword", CubeListBuilder.create()
                .texOffs(2, 150).addBox(-1.458F, -1.458F, 4.374F, 2.916F, 2.916F, 2.430F, new CubeDeformation(inflate + 0.000F))
                .texOffs(22, 150).addBox(-1.053F, -1.053F, -4.212F, 2.106F, 2.106F, 8.586F, new CubeDeformation(inflate + 0.004F))
                .texOffs(44, 150).addBox(-1.458F, -1.458F, 2.268F, 2.916F, 2.916F, 0.972F, new CubeDeformation(inflate + 0.006F))
                .texOffs(52, 150).addBox(-1.458F, -1.458F, -3.888F, 2.916F, 2.916F, 1.296F, new CubeDeformation(inflate + 0.008F))
                .texOffs(60, 150).addBox(-1.944F, -2.592F, -9.396F, 3.888F, 5.184F, 5.508F, new CubeDeformation(inflate + 0.010F))
                .texOffs(78, 150).addBox(-2.349F, -1.620F, -8.424F, 4.698F, 3.240F, 3.564F, new CubeDeformation(inflate + 0.000F))
                .texOffs(132, 150).addBox(-1.296F, -1.944F, -11.664F, 2.592F, 3.888F, 2.592F, new CubeDeformation(inflate + 0.010F))
                .texOffs(142, 150).addBox(-0.972F, -1.782F, -21.546F, 1.944F, 3.564F, 10.530F, new CubeDeformation(inflate + 0.000F))
                .texOffs(166, 150).addBox(-0.567F, 1.620F, -22.032F, 1.134F, 1.620F, 11.340F, new CubeDeformation(inflate + 0.002F))
                .texOffs(192, 150).addBox(-0.567F, -2.754F, -21.546F, 1.134F, 1.134F, 10.854F, new CubeDeformation(inflate + 0.004F))
                .texOffs(216, 150).addBox(-0.891F, -0.810F, -32.076F, 1.782F, 3.726F, 11.016F, new CubeDeformation(inflate + 0.006F))
                .texOffs(242, 150).addBox(-0.486F, 2.754F, -32.724F, 0.972F, 1.944F, 11.664F, new CubeDeformation(inflate + 0.008F))
                .texOffs(268, 150).addBox(-0.486F, -1.782F, -31.428F, 0.972F, 1.134F, 10.368F, new CubeDeformation(inflate + 0.010F))
                .texOffs(328, 150).addBox(-0.648F, 4.536F, -19.116F, 1.296F, 1.296F, 1.620F, new CubeDeformation(inflate + 0.004F))
                .texOffs(334, 150).addBox(-0.648F, -4.860F, -30.132F, 1.296F, 1.296F, 1.620F, new CubeDeformation(inflate + 0.006F))
                , PartPose.offset(0.000F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(12, 150).addBox(-1.134F, -0.486F, -0.648F, 2.268F, 2.592F, 2.592F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 0.810F, 6.156F, -0.3927F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(94, 150).addBox(-1.296F, -0.324F, -1.620F, 2.592F, 4.860F, 3.240F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 2.592F, -7.128F, 0.3927F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(106, 150).addBox(-0.972F, -0.648F, -2.268F, 1.944F, 2.916F, 2.916F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 6.480F, -8.100F, -0.3927F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(114, 150).addBox(-1.296F, -4.212F, -1.458F, 2.592F, 4.536F, 2.916F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -2.592F, -6.642F, -0.3927F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(124, 150).addBox(-0.972F, -1.944F, -0.648F, 1.944F, 2.268F, 2.592F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -5.832F, -5.184F, 0.3927F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_18", CubeListBuilder.create().texOffs(292, 150).addBox(-0.567F, -1.296F, -9.396F, 1.134F, 3.564F, 9.720F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 0.324F, -32.076F, -0.3927F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_19", CubeListBuilder.create().texOffs(314, 150).addBox(-0.324F, -1.458F, -5.022F, 0.648F, 2.430F, 5.184F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.000F, -39.366F, -0.3927F, 0.0000F, -0.0000F));
        return part;
    }

    private static PartDefinition build_arm_r_upper(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("arm_r_upper", CubeListBuilder.create()
                , PartPose.offset(13.500F, -4.500F, 0.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(2, 60).addBox(-3.700F, -4.691F, -3.700F, 7.400F, 9.382F, 7.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.200F, 1.400F, 0.300F, 0.1347F, 0.0000F, -0.9978F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(270, 60).addBox(-3.300F, -4.745F, -3.300F, 6.600F, 9.490F, 6.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(7.800F, 6.200F, 1.100F, 0.0798F, 0.0000F, -0.7288F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(180, 80).addBox(-3.100F, -3.600F, -3.100F, 6.200F, 7.200F, 6.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(3.900F, 2.600F, -0.400F, -0.2094F, 0.1745F, 0.7679F));
        return part;
    }

    private static PartDefinition build_arm_r_fore(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("arm_r_fore", CubeListBuilder.create()
                , PartPose.offset(10.000F, 9.000F, 1.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(120, 80).addBox(-3.500F, -3.575F, -3.500F, 7.000F, 7.150F, 7.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(1.500F, 2.000F, -1.300F, -0.3662F, 0.0000F, -0.5667F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(2, 97).addBox(-3.200F, -3.427F, -3.200F, 6.400F, 6.854F, 6.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(4.000F, 6.200F, -3.700F, -0.5501F, 0.0000F, -0.5028F));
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
                .texOffs(324, 169).addBox(-1.650F, -1.650F, 8.800F, 3.300F, 3.300F, 2.750F, new CubeDeformation(inflate + 0.000F))
                .texOffs(362, 169).addBox(-1.166F, -1.166F, -4.620F, 2.332F, 2.332F, 13.640F, new CubeDeformation(inflate + 0.006F))
                .texOffs(394, 169).addBox(-1.540F, -1.540F, 2.420F, 3.080F, 3.080F, 1.760F, new CubeDeformation(inflate + 0.008F))
                .texOffs(404, 169).addBox(-1.540F, -1.540F, -5.720F, 3.080F, 3.080F, 1.980F, new CubeDeformation(inflate + 0.010F))
                .texOffs(414, 169).addBox(-1.276F, -1.276F, -20.350F, 2.552F, 2.552F, 15.290F, new CubeDeformation(inflate + 0.000F))
                .texOffs(484, 169).addBox(-1.705F, -1.705F, -14.300F, 3.410F, 3.410F, 2.200F, new CubeDeformation(inflate + 0.004F))
                .texOffs(496, 169).addBox(-2.310F, -2.310F, -22.550F, 4.620F, 4.620F, 3.300F, new CubeDeformation(inflate + 0.006F))
                .texOffs(24, 188).addBox(-3.410F, -3.410F, -26.840F, 6.820F, 6.820F, 1.760F, new CubeDeformation(inflate + 0.010F))
                .texOffs(174, 188).addBox(-2.970F, -0.968F, -46.750F, 5.940F, 1.936F, 11.550F, new CubeDeformation(inflate + 0.006F))
                .texOffs(294, 188).addBox(-1.815F, -0.715F, -54.450F, 3.630F, 1.430F, 8.800F, new CubeDeformation(inflate + 0.002F))
                , PartPose.offset(0.000F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(336, 169).addBox(-1.540F, -1.540F, -2.200F, 3.080F, 3.080F, 4.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.000F, 13.420F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(352, 169).addBox(-0.880F, -0.880F, -1.870F, 1.760F, 1.760F, 3.740F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.000F, 17.050F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(450, 169).addBox(-1.155F, -1.155F, -7.150F, 2.310F, 2.310F, 14.300F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.000F, -12.650F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(2, 188).addBox(-3.080F, -3.080F, -2.200F, 6.160F, 6.160F, 4.400F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -0.000F, -23.980F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(40, 188).addBox(-4.400F, -1.210F, -1.320F, 4.840F, 2.420F, 3.080F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.640F, -0.000F, -23.100F, -0.0000F, -0.4189F, -0.0000F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(56, 188).addBox(-2.420F, -0.770F, -0.770F, 2.860F, 1.540F, 1.980F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-6.380F, -0.000F, -21.450F, -0.0000F, -0.6632F, -0.0000F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(64, 188).addBox(-0.440F, -1.210F, -1.320F, 4.840F, 2.420F, 3.080F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(2.640F, -0.000F, -23.100F, -0.0000F, 0.4189F, -0.0000F));
        part.addOrReplaceChild("c_15", CubeListBuilder.create().texOffs(80, 188).addBox(-0.440F, -0.770F, -0.770F, 2.860F, 1.540F, 1.980F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(6.380F, -0.000F, -21.450F, -0.0000F, 0.6632F, -0.0000F));
        part.addOrReplaceChild("c_16", CubeListBuilder.create().texOffs(88, 188).addBox(-1.100F, -3.520F, -1.430F, 2.200F, 3.960F, 2.750F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -2.640F, -23.320F, 0.3840F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_17", CubeListBuilder.create().texOffs(98, 188).addBox(-1.100F, -0.440F, -1.430F, 2.200F, 3.960F, 2.750F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, 2.640F, -23.320F, -0.3840F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_18", CubeListBuilder.create().texOffs(108, 188).addBox(-1.100F, -0.836F, -5.060F, 2.090F, 1.672F, 10.120F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.640F, -0.000F, -31.240F, -0.0000F, 0.1396F, -0.0000F));
        part.addOrReplaceChild("c_19", CubeListBuilder.create().texOffs(134, 188).addBox(-0.990F, -0.836F, -5.060F, 2.090F, 1.672F, 10.120F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(2.640F, -0.000F, -31.240F, -0.0000F, -0.1396F, -0.0000F));
        part.addOrReplaceChild("c_20", CubeListBuilder.create().texOffs(160, 188).addBox(-1.375F, -1.375F, -2.200F, 2.750F, 2.750F, 4.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.000F, -31.350F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_22", CubeListBuilder.create().texOffs(208, 188).addBox(-1.100F, -1.485F, -8.085F, 2.200F, 2.970F, 16.170F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -0.000F, -43.065F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_23", CubeListBuilder.create().texOffs(246, 188).addBox(-0.550F, -0.495F, -5.390F, 1.100F, 0.990F, 10.670F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-2.970F, -0.000F, -41.030F, -0.0000F, 0.0873F, -0.0000F));
        part.addOrReplaceChild("c_24", CubeListBuilder.create().texOffs(270, 188).addBox(-0.550F, -0.495F, -5.390F, 1.100F, 0.990F, 10.670F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.970F, -0.000F, -41.030F, -0.0000F, -0.0873F, -0.0000F));
        part.addOrReplaceChild("c_26", CubeListBuilder.create().texOffs(318, 188).addBox(-0.935F, -0.935F, -3.575F, 1.870F, 1.870F, 7.150F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.000F, -56.925F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_27", CubeListBuilder.create().texOffs(336, 188).addBox(-0.660F, -0.660F, -0.660F, 1.320F, 1.320F, 1.320F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-4.620F, -3.080F, -39.490F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_28", CubeListBuilder.create().texOffs(342, 188).addBox(-0.660F, -0.660F, -0.660F, 1.320F, 1.320F, 1.320F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(4.840F, 2.420F, -30.140F, -0.0000F, 0.0000F, -0.7854F));
        return part;
    }

    private static PartDefinition build_weapon_hammer(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("weapon_hammer", CubeListBuilder.create()
                .texOffs(340, 150).addBox(-1.896F, -1.896F, 6.478F, 3.792F, 3.792F, 3.002F, new CubeDeformation(inflate + 0.000F))
                .texOffs(364, 150).addBox(-1.343F, -1.343F, -9.480F, 2.686F, 2.686F, 15.958F, new CubeDeformation(inflate + 0.004F))
                .texOffs(400, 150).addBox(-1.738F, -1.738F, -11.850F, 3.476F, 3.476F, 2.370F, new CubeDeformation(inflate + 0.006F))
                .texOffs(412, 150).addBox(-1.264F, -1.264F, -18.960F, 2.528F, 2.528F, 7.110F, new CubeDeformation(inflate + 0.008F))
                .texOffs(432, 150).addBox(-1.896F, -1.896F, -20.698F, 3.792F, 3.792F, 2.528F, new CubeDeformation(inflate + 0.010F))
                .texOffs(444, 150).addBox(-4.108F, -4.108F, -29.862F, 8.216F, 8.216F, 9.480F, new CubeDeformation(inflate + 0.000F))
                .texOffs(480, 150).addBox(-4.740F, -2.844F, -28.282F, 9.480F, 5.688F, 6.320F, new CubeDeformation(inflate + 0.002F))
                .texOffs(2, 169).addBox(-5.056F, -4.424F, -22.278F, 10.112F, 8.848F, 2.212F, new CubeDeformation(inflate + 0.004F))
                .texOffs(28, 169).addBox(-5.056F, -4.424F, -30.178F, 10.112F, 8.848F, 2.212F, new CubeDeformation(inflate + 0.006F))
                .texOffs(54, 169).addBox(-5.214F, 2.528F, -28.282F, 1.738F, 2.054F, 6.320F, new CubeDeformation(inflate + 0.008F))
                .texOffs(70, 169).addBox(3.476F, 2.528F, -28.282F, 1.738F, 2.054F, 6.320F, new CubeDeformation(inflate + 0.010F))
                .texOffs(86, 169).addBox(-5.214F, -4.582F, -28.282F, 1.738F, 2.054F, 6.320F, new CubeDeformation(inflate + 0.000F))
                .texOffs(102, 169).addBox(3.476F, -4.582F, -28.282F, 1.738F, 2.054F, 6.320F, new CubeDeformation(inflate + 0.002F))
                .texOffs(118, 169).addBox(-1.580F, -1.580F, -33.970F, 3.160F, 3.160F, 3.792F, new CubeDeformation(inflate + 0.004F))
                .texOffs(132, 169).addBox(-0.948F, -0.948F, -36.182F, 1.896F, 1.896F, 2.528F, new CubeDeformation(inflate + 0.006F))
                .texOffs(140, 169).addBox(-5.372F, 4.108F, -30.178F, 10.744F, 6.320F, 10.112F, new CubeDeformation(inflate + 0.008F))
                .texOffs(182, 169).addBox(-4.266F, 4.740F, -31.284F, 8.532F, 5.056F, 12.324F, new CubeDeformation(inflate + 0.010F))
                .texOffs(224, 169).addBox(-6.320F, 4.740F, -28.914F, 12.640F, 5.056F, 7.584F, new CubeDeformation(inflate + 0.000F))
                .texOffs(312, 169).addBox(-6.004F, 6.320F, -32.706F, 1.264F, 1.264F, 1.264F, new CubeDeformation(inflate + 0.008F))
                .texOffs(318, 169).addBox(4.740F, -7.584F, -18.486F, 1.264F, 1.264F, 1.264F, new CubeDeformation(inflate + 0.010F))
                , PartPose.offset(0.000F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(354, 150).addBox(-1.264F, -0.316F, -0.948F, 2.528F, 2.528F, 2.528F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 0.948F, 9.322F, -0.3927F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_19", CubeListBuilder.create().texOffs(264, 169).addBox(-2.212F, -4.740F, -3.160F, 4.424F, 5.056F, 6.320F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -4.108F, -25.122F, 0.3927F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_20", CubeListBuilder.create().texOffs(286, 169).addBox(-1.422F, -5.372F, -2.528F, 2.844F, 5.688F, 5.372F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -7.900F, -23.542F, 0.7854F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_21", CubeListBuilder.create().texOffs(302, 169).addBox(-0.948F, -3.476F, -1.580F, 1.896F, 3.792F, 3.160F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -11.692F, -20.698F, 0.7854F, 0.0000F, -0.0000F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
