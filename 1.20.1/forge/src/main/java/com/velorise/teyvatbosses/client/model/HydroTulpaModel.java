// Hydro Tulpa v3.0 - Alpha-cutout whirlpool waves + disciplined emissive + shaded Cataclysm fists + 512x512 HD (21 exact ALL_BONES)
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
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(TeyvatBossesConstants.id("hydro_tulpa"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE = new ModelLayerLocation(TeyvatBossesConstants.id("hydro_tulpa"), "emissive");
    public static final String[] ALL_BONES = {
            "root", "vortex_base", "vortex_mid", "hip_fin_l", "hip_fin_r", "torso", "chest", "neck", "head", "crest",
            "pauldron_l", "pauldron_r",
            "arm_l_upper", "arm_l_fore", "arm_l_hand", "hand_l_rig",
            "finger_l_1", "finger_l_1_tip", "finger_l_2", "finger_l_2_tip",
            "finger_l_3", "finger_l_3_tip", "finger_l_4", "finger_l_4_tip",
            "thumb_l", "thumb_l_tip", "weapon_sword",
            "arm_r_upper", "arm_r_fore", "arm_r_hand", "hand_r_rig",
            "finger_r_1", "finger_r_1_tip", "finger_r_2", "finger_r_2_tip",
            "finger_r_3", "finger_r_3_tip", "finger_r_4", "finger_r_4_tip",
            "thumb_r", "thumb_r_tip", "weapon_spear", "weapon_hammer"
    };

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
        CubeDeformation deform = new CubeDeformation(inflate);

        PartDefinition root = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.000F, 24.000F, 0.000F));

        PartDefinition vortex_base = root.addOrReplaceChild("vortex_base", CubeListBuilder.create(), PartPose.offset(0.000F, -2.000F, 0.000F));
        vortex_base.addOrReplaceChild("vb_core_0a", CubeListBuilder.create().texOffs(34, 82).addBox(-8.800F, -1.600F, -8.800F, 17.600F, 3.200F, 17.600F, deform), PartPose.offsetAndRotation(0.000F, 0.400F, 0.000F, 0.000F, 0.000F, 0.000F));
        vortex_base.addOrReplaceChild("vb_core_0b", CubeListBuilder.create().texOffs(140, 82).addBox(-8.200F, -1.800F, -8.200F, 16.400F, 3.200F, 16.400F, deform), PartPose.offsetAndRotation(0.000F, 0.300F, 0.000F, 0.000F, 0.785F, 0.000F));
        vortex_base.addOrReplaceChild("vb_core_1a", CubeListBuilder.create().texOffs(106, 130).addBox(-6.400F, -2.100F, -6.400F, 12.800F, 4.200F, 12.800F, deform), PartPose.offsetAndRotation(0.000F, -2.600F, 0.000F, 0.000F, 0.320F, 0.000F));
        vortex_base.addOrReplaceChild("vb_core_1b", CubeListBuilder.create().texOffs(107, 169).addBox(-6.000F, -2.000F, -6.000F, 12.000F, 4.000F, 12.000F, deform), PartPose.offsetAndRotation(0.000F, -2.800F, 0.000F, 0.000F, 1.105F, 0.000F));
        vortex_base.addOrReplaceChild("vb_core_2a", CubeListBuilder.create().texOffs(156, 169).addBox(-4.800F, -2.200F, -4.800F, 9.600F, 4.400F, 9.600F, deform), PartPose.offsetAndRotation(0.000F, -5.600F, 0.000F, 0.000F, 0.640F, 0.000F));
        vortex_base.addOrReplaceChild("vb_core_2b", CubeListBuilder.create().texOffs(76, 187).addBox(-4.500F, -2.000F, -4.500F, 9.000F, 4.000F, 9.000F, deform), PartPose.offsetAndRotation(0.000F, -5.800F, 0.000F, 0.000F, 1.425F, 0.000F));
        vortex_base.addOrReplaceChild("vb_wave_0", CubeListBuilder.create().texOffs(128, 227).addBox(-4.600F, -4.940F, 0.000F, 9.200F, 7.600F, 0.000F), PartPose.offsetAndRotation(0.000F, -0.800F, -8.400F, -0.520F, 0.420F, -0.140F));
        vortex_base.addOrReplaceChild("vb_wave_1", CubeListBuilder.create().texOffs(65, 237).addBox(-4.000F, -4.030F, 0.000F, 8.000F, 6.200F, 0.000F), PartPose.offsetAndRotation(5.374F, -0.800F, -5.374F, -0.400F, 1.205F, -0.140F));
        vortex_base.addOrReplaceChild("vb_wave_2", CubeListBuilder.create().texOffs(149, 227).addBox(-4.600F, -4.940F, 0.000F, 9.200F, 7.600F, 0.000F), PartPose.offsetAndRotation(8.400F, -0.800F, -0.000F, -0.520F, 1.991F, -0.140F));
        vortex_base.addOrReplaceChild("vb_wave_3", CubeListBuilder.create().texOffs(82, 237).addBox(-4.000F, -4.030F, 0.000F, 8.000F, 6.200F, 0.000F), PartPose.offsetAndRotation(5.374F, -0.800F, 5.374F, -0.400F, 2.776F, -0.140F));
        vortex_base.addOrReplaceChild("vb_wave_4", CubeListBuilder.create().texOffs(170, 227).addBox(-4.600F, -4.940F, 0.000F, 9.200F, 7.600F, 0.000F), PartPose.offsetAndRotation(0.000F, -0.800F, 8.400F, -0.520F, 3.562F, -0.140F));
        vortex_base.addOrReplaceChild("vb_wave_5", CubeListBuilder.create().texOffs(99, 237).addBox(-4.000F, -4.030F, 0.000F, 8.000F, 6.200F, 0.000F), PartPose.offsetAndRotation(-5.374F, -0.800F, 5.374F, -0.400F, 4.347F, -0.140F));
        vortex_base.addOrReplaceChild("vb_wave_6", CubeListBuilder.create().texOffs(191, 227).addBox(-4.600F, -4.940F, 0.000F, 9.200F, 7.600F, 0.000F), PartPose.offsetAndRotation(-8.400F, -0.800F, 0.000F, -0.520F, 5.132F, -0.140F));
        vortex_base.addOrReplaceChild("vb_wave_7", CubeListBuilder.create().texOffs(116, 237).addBox(-4.000F, -4.030F, 0.000F, 8.000F, 6.200F, 0.000F), PartPose.offsetAndRotation(-5.374F, -0.800F, -5.374F, -0.400F, 5.918F, -0.140F));
        vortex_base.addOrReplaceChild("vb_foam_floor", CubeListBuilder.create().texOffs(1, 53).addBox(-13.500F, 0.000F, -13.500F, 27.000F, 0.000F, 27.000F, deform), PartPose.offsetAndRotation(0.000F, 1.850F, 0.000F, 0.000F, 0.180F, 0.000F));

        PartDefinition vortex_mid = vortex_base.addOrReplaceChild("vortex_mid", CubeListBuilder.create(), PartPose.offset(0.000F, -8.000F, 0.000F));
        vortex_mid.addOrReplaceChild("vm_w0a", CubeListBuilder.create().texOffs(214, 169).addBox(-4.100F, -2.200F, -4.100F, 8.200F, 4.400F, 8.200F, deform), PartPose.offsetAndRotation(0.000F, -0.600F, 0.200F, -0.080F, 0.250F, 0.000F));
        vortex_mid.addOrReplaceChild("vm_w0b", CubeListBuilder.create().texOffs(1, 202).addBox(-3.800F, -2.000F, -3.800F, 7.600F, 4.000F, 7.600F, deform), PartPose.offsetAndRotation(0.000F, -0.800F, 0.200F, -0.080F, 1.035F, 0.000F));
        vortex_mid.addOrReplaceChild("vm_w1a", CubeListBuilder.create().texOffs(187, 187).addBox(-3.600F, -2.400F, -3.600F, 7.200F, 4.800F, 7.200F, deform), PartPose.offsetAndRotation(0.000F, -4.200F, 0.500F, -0.140F, 0.520F, 0.000F));
        vortex_mid.addOrReplaceChild("vm_w1b", CubeListBuilder.create().texOffs(65, 202).addBox(-3.300F, -2.200F, -3.300F, 6.600F, 4.400F, 6.600F, deform), PartPose.offsetAndRotation(0.000F, -4.400F, 0.500F, -0.140F, 1.305F, 0.000F));
        vortex_mid.addOrReplaceChild("vm_spray_0", CubeListBuilder.create().texOffs(212, 227).addBox(-4.200F, -4.500F, 0.000F, 8.400F, 7.200F, 0.000F), PartPose.offsetAndRotation(1.920F, -1.800F, -5.260F, -0.240F, 0.900F, -0.180F));
        vortex_mid.addOrReplaceChild("vm_spray_1", CubeListBuilder.create().texOffs(231, 227).addBox(-4.200F, -4.500F, 0.000F, 8.400F, 7.200F, 0.000F), PartPose.offsetAndRotation(5.260F, -1.800F, 1.920F, -0.240F, 2.471F, -0.180F));
        vortex_mid.addOrReplaceChild("vm_spray_2", CubeListBuilder.create().texOffs(1, 237).addBox(-4.200F, -4.500F, 0.000F, 8.400F, 7.200F, 0.000F), PartPose.offsetAndRotation(-1.920F, -1.800F, 5.260F, -0.240F, 4.042F, -0.180F));
        vortex_mid.addOrReplaceChild("vm_spray_3", CubeListBuilder.create().texOffs(20, 237).addBox(-4.200F, -4.500F, 0.000F, 8.400F, 7.200F, 0.000F), PartPose.offsetAndRotation(-5.260F, -1.800F, -1.920F, -0.240F, 5.612F, -0.180F));

        PartDefinition hip_fin_l = vortex_mid.addOrReplaceChild("hip_fin_l", CubeListBuilder.create(), PartPose.offset(-6.500F, -3.500F, 0.500F));
        hip_fin_l.addOrReplaceChild("hf_l_0", CubeListBuilder.create().texOffs(145, 215).addBox(-0.750F, -3.000F, -2.000F, 1.500F, 6.000F, 4.000F, deform), PartPose.offsetAndRotation(-0.400F, 2.200F, 0.400F, 0.240F, 0.220F, -0.860F));
        hip_fin_l.addOrReplaceChild("hf_l_1", CubeListBuilder.create().texOffs(158, 215).addBox(-0.750F, -3.000F, -1.800F, 1.500F, 6.000F, 3.600F, deform), PartPose.offsetAndRotation(-2.400F, -1.000F, -0.800F, 0.300F, 0.280F, -0.300F));
        hip_fin_l.addOrReplaceChild("hf_l_2", CubeListBuilder.create().texOffs(88, 227).addBox(-0.650F, -2.600F, -1.400F, 1.300F, 5.200F, 2.800F, deform), PartPose.offsetAndRotation(-2.300F, -4.200F, -2.000F, 0.280F, 0.340F, 0.300F));
        hip_fin_l.addOrReplaceChild("hf_l_tip", CubeListBuilder.create().texOffs(133, 237).addBox(-0.550F, -1.800F, -1.000F, 1.100F, 3.600F, 2.000F, deform), PartPose.offsetAndRotation(-0.800F, -6.500F, -2.900F, -0.220F, 0.260F, 0.620F));

        PartDefinition hip_fin_r = vortex_mid.addOrReplaceChild("hip_fin_r", CubeListBuilder.create(), PartPose.offset(6.500F, -3.500F, 0.500F));
        hip_fin_r.addOrReplaceChild("hf_r_0", CubeListBuilder.create().texOffs(145, 215).mirror(true).addBox(-0.750F, -3.000F, -2.000F, 1.500F, 6.000F, 4.000F, deform), PartPose.offsetAndRotation(0.400F, 2.200F, 0.400F, 0.240F, -0.220F, 0.860F));
        hip_fin_r.addOrReplaceChild("hf_r_1", CubeListBuilder.create().texOffs(158, 215).mirror(true).addBox(-0.750F, -3.000F, -1.800F, 1.500F, 6.000F, 3.600F, deform), PartPose.offsetAndRotation(2.400F, -1.000F, -0.800F, 0.300F, -0.280F, 0.300F));
        hip_fin_r.addOrReplaceChild("hf_r_2", CubeListBuilder.create().texOffs(88, 227).mirror(true).addBox(-0.650F, -2.600F, -1.400F, 1.300F, 5.200F, 2.800F, deform), PartPose.offsetAndRotation(2.300F, -4.200F, -2.000F, 0.280F, -0.340F, -0.300F));
        hip_fin_r.addOrReplaceChild("hf_r_tip", CubeListBuilder.create().texOffs(133, 237).mirror(true).addBox(-0.550F, -1.800F, -1.000F, 1.100F, 3.600F, 2.000F, deform), PartPose.offsetAndRotation(0.800F, -6.500F, -2.900F, -0.220F, -0.260F, -0.620F));

        PartDefinition torso = vortex_mid.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offset(0.000F, -6.500F, 1.000F));
        torso.addOrReplaceChild("to_low", CubeListBuilder.create().texOffs(159, 130).addBox(-5.200F, -3.600F, -4.800F, 10.400F, 7.200F, 9.600F, deform), PartPose.offsetAndRotation(0.000F, -1.600F, -0.400F, -0.280F, 0.000F, 0.000F));
        torso.addOrReplaceChild("to_low_b", CubeListBuilder.create().texOffs(202, 130).addBox(-4.600F, -3.600F, -5.000F, 9.200F, 7.200F, 10.000F, deform), PartPose.offsetAndRotation(0.000F, -1.600F, -0.400F, -0.280F, 0.420F, 0.000F));
        torso.addOrReplaceChild("to_mid", CubeListBuilder.create().texOffs(1, 108).addBox(-7.400F, -4.200F, -5.800F, 14.800F, 8.400F, 11.600F, deform), PartPose.offsetAndRotation(0.000F, -6.600F, -1.600F, -0.440F, 0.000F, 0.000F));
        torso.addOrReplaceChild("to_v_plate", CubeListBuilder.create().texOffs(173, 202).addBox(-3.900F, -4.200F, -1.400F, 7.800F, 8.400F, 2.800F, deform), PartPose.offsetAndRotation(0.000F, -4.200F, -6.600F, -0.360F, 0.000F, 0.000F));
        torso.addOrReplaceChild("to_v_tip", CubeListBuilder.create().texOffs(39, 237).addBox(-2.400F, -2.400F, -1.100F, 4.800F, 4.800F, 2.200F, deform), PartPose.offsetAndRotation(0.000F, -0.100F, -5.500F, -0.220F, 0.000F, 0.785F));
        torso.addOrReplaceChild("to_side_l", CubeListBuilder.create().texOffs(46, 130).addBox(-2.300F, -4.200F, -4.600F, 4.600F, 8.400F, 9.200F, deform), PartPose.offsetAndRotation(-7.400F, -6.200F, -0.800F, -0.400F, -0.220F, 0.260F));
        torso.addOrReplaceChild("to_side_r", CubeListBuilder.create().texOffs(46, 130).mirror(true).addBox(-2.300F, -4.200F, -4.600F, 4.600F, 8.400F, 9.200F, deform), PartPose.offsetAndRotation(7.400F, -6.200F, -0.800F, -0.400F, 0.220F, -0.260F));

        PartDefinition chest = torso.addOrReplaceChild("chest", CubeListBuilder.create(), PartPose.offset(0.000F, -10.000F, -3.500F));
        chest.addOrReplaceChild("ch_core", CubeListBuilder.create().texOffs(175, 53).addBox(-9.800F, -5.800F, -7.000F, 19.600F, 11.600F, 14.000F, deform), PartPose.offsetAndRotation(0.000F, -2.000F, -1.800F, -0.600F, 0.000F, 0.000F));
        chest.addOrReplaceChild("ch_hump", CubeListBuilder.create().texOffs(110, 53).addBox(-8.400F, -5.800F, -7.500F, 16.800F, 11.600F, 15.000F, deform), PartPose.offsetAndRotation(0.000F, -2.800F, -1.600F, -0.600F, 0.000F, 0.000F));
        chest.addOrReplaceChild("ch_upper_back", CubeListBuilder.create().texOffs(204, 108).addBox(-7.400F, -4.400F, -4.600F, 14.800F, 8.800F, 9.200F, deform), PartPose.offsetAndRotation(0.000F, -6.800F, 4.800F, -0.780F, 0.000F, 0.000F));
        chest.addOrReplaceChild("ch_armor_c", CubeListBuilder.create().texOffs(34, 202).addBox(-5.200F, -4.000F, -1.600F, 10.400F, 8.000F, 3.200F, deform), PartPose.offsetAndRotation(0.000F, -0.400F, -8.800F, -0.540F, 0.000F, 0.000F));
        chest.addOrReplaceChild("ch_armor_l", CubeListBuilder.create().texOffs(123, 202).addBox(-4.200F, -4.400F, -1.500F, 8.400F, 8.800F, 3.000F, deform), PartPose.offsetAndRotation(-6.600F, -2.400F, -7.400F, -0.540F, -0.360F, 0.280F));
        chest.addOrReplaceChild("ch_armor_r", CubeListBuilder.create().texOffs(123, 202).mirror(true).addBox(-4.200F, -4.400F, -1.500F, 8.400F, 8.800F, 3.000F, deform), PartPose.offsetAndRotation(6.600F, -2.400F, -7.400F, -0.540F, 0.360F, -0.280F));
        chest.addOrReplaceChild("ch_back_fan", CubeListBuilder.create().texOffs(220, 187).addBox(-5.800F, -5.000F, -1.300F, 11.600F, 10.000F, 2.600F, deform), PartPose.offsetAndRotation(0.000F, -8.800F, 6.200F, -0.820F, 0.000F, 0.000F));
        chest.addOrReplaceChild("ch_back_fan_low", CubeListBuilder.create().texOffs(80, 215).addBox(-3.800F, -3.400F, -1.100F, 7.600F, 6.800F, 2.200F, deform), PartPose.offsetAndRotation(0.000F, -5.200F, 8.200F, -0.880F, 0.000F, 0.000F));
        chest.addOrReplaceChild("ch_spk_ul", CubeListBuilder.create().texOffs(196, 202).addBox(-1.300F, -1.300F, -3.800F, 2.600F, 2.600F, 7.600F, deform), PartPose.offsetAndRotation(-4.400F, -4.600F, 8.600F, 0.350F, -0.280F, 0.000F));
        chest.addOrReplaceChild("ch_spk_ur", CubeListBuilder.create().texOffs(196, 202).mirror(true).addBox(-1.300F, -1.300F, -3.800F, 2.600F, 2.600F, 7.600F, deform), PartPose.offsetAndRotation(4.400F, -4.600F, 8.600F, 0.350F, 0.280F, 0.000F));
        chest.addOrReplaceChild("ch_spk_ll", CubeListBuilder.create().texOffs(103, 215).addBox(-1.100F, -1.100F, -3.400F, 2.200F, 2.200F, 6.800F, deform), PartPose.offsetAndRotation(-3.800F, -0.600F, 7.600F, 0.180F, -0.340F, 0.000F));
        chest.addOrReplaceChild("ch_spk_lr", CubeListBuilder.create().texOffs(103, 215).mirror(true).addBox(-1.100F, -1.100F, -3.400F, 2.200F, 2.200F, 6.800F, deform), PartPose.offsetAndRotation(3.800F, -0.600F, 7.600F, 0.180F, 0.340F, 0.000F));

        PartDefinition neck = chest.addOrReplaceChild("neck", CubeListBuilder.create(), PartPose.offset(0.000F, -5.500F, -8.000F));
        neck.addOrReplaceChild("nk_core", CubeListBuilder.create().texOffs(1, 150).addBox(-4.600F, -4.000F, -4.600F, 9.200F, 8.000F, 9.200F, deform), PartPose.offsetAndRotation(0.000F, -0.400F, -1.000F, -0.880F, 0.000F, 0.000F));
        neck.addOrReplaceChild("nk_front", CubeListBuilder.create().texOffs(94, 202).addBox(-4.000F, -3.000F, -3.000F, 8.000F, 6.000F, 6.000F, deform), PartPose.offsetAndRotation(0.000F, 1.200F, -3.400F, -0.740F, 0.000F, 0.000F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.000F, 0.500F, -5.000F));
        head.addOrReplaceChild("hd_skull", CubeListBuilder.create().texOffs(165, 108).addBox(-4.400F, -4.800F, -4.600F, 8.800F, 9.600F, 9.200F, deform), PartPose.offsetAndRotation(0.000F, -1.000F, -0.200F, -0.220F, 0.000F, 0.000F));
        head.addOrReplaceChild("hd_mask_top", CubeListBuilder.create().texOffs(34, 187).addBox(-4.200F, -4.600F, -1.700F, 8.400F, 9.200F, 3.400F, deform), PartPose.offsetAndRotation(0.000F, -2.600F, -3.800F, -0.200F, 0.000F, 0.000F));
        head.addOrReplaceChild("hd_mask_chin", CubeListBuilder.create().texOffs(219, 202).addBox(-2.600F, -3.600F, -1.500F, 5.200F, 7.200F, 3.000F, deform), PartPose.offsetAndRotation(0.000F, 3.600F, -4.200F, 0.160F, 0.000F, 0.000F));
        head.addOrReplaceChild("hd_beak_tip", CubeListBuilder.create().texOffs(75, 227).addBox(-1.300F, -3.000F, -1.100F, 2.600F, 6.000F, 2.200F, deform), PartPose.offsetAndRotation(0.000F, 8.200F, -3.400F, 0.300F, 0.000F, 0.000F));
        head.addOrReplaceChild("hd_eye_socket", CubeListBuilder.create().texOffs(22, 227).addBox(-3.300F, -3.300F, -0.900F, 6.600F, 6.600F, 1.800F, deform), PartPose.offsetAndRotation(0.000F, 0.600F, -5.800F, -0.100F, 0.000F, 0.785F));
        head.addOrReplaceChild("hd_eye_orb", CubeListBuilder.create().texOffs(41, 227).addBox(-3.100F, -3.100F, -0.700F, 6.200F, 6.200F, 1.400F, deform), PartPose.offsetAndRotation(0.000F, 0.600F, -6.500F, -0.100F, 0.000F, 0.000F));
        head.addOrReplaceChild("hd_cheek_l", CubeListBuilder.create().texOffs(38, 169).addBox(-1.700F, -4.600F, -3.100F, 3.400F, 9.200F, 6.200F, deform), PartPose.offsetAndRotation(-4.800F, -1.200F, -1.400F, -0.240F, -0.420F, 0.340F));
        head.addOrReplaceChild("hd_cheek_r", CubeListBuilder.create().texOffs(38, 169).mirror(true).addBox(-1.700F, -4.600F, -3.100F, 3.400F, 9.200F, 6.200F, deform), PartPose.offsetAndRotation(4.800F, -1.200F, -1.400F, -0.240F, 0.420F, -0.340F));
        head.addOrReplaceChild("hd_horn_l", CubeListBuilder.create().texOffs(197, 169).addBox(-1.500F, -4.600F, -2.500F, 3.000F, 9.200F, 5.000F, deform), PartPose.offsetAndRotation(-7.600F, -5.000F, 2.800F, -0.480F, -0.460F, -0.420F));
        head.addOrReplaceChild("hd_horn_r", CubeListBuilder.create().texOffs(197, 169).mirror(true).addBox(-1.500F, -4.600F, -2.500F, 3.000F, 9.200F, 5.000F, deform), PartPose.offsetAndRotation(7.600F, -5.000F, 2.800F, -0.480F, 0.460F, 0.420F));
        head.addOrReplaceChild("hd_gem_l", CubeListBuilder.create().texOffs(171, 215).addBox(-1.000F, -3.200F, -1.100F, 2.000F, 6.400F, 2.200F, deform), PartPose.offsetAndRotation(-3.600F, -7.200F, -0.800F, -0.420F, -0.250F, -0.280F));
        head.addOrReplaceChild("hd_gem_r", CubeListBuilder.create().texOffs(171, 215).mirror(true).addBox(-1.000F, -3.200F, -1.100F, 2.000F, 6.400F, 2.200F, deform), PartPose.offsetAndRotation(3.600F, -7.200F, -0.800F, -0.420F, 0.250F, 0.280F));

        PartDefinition crest = head.addOrReplaceChild("crest", CubeListBuilder.create(), PartPose.offset(0.000F, -7.500F, 2.500F));
        crest.addOrReplaceChild("cr_base", CubeListBuilder.create().texOffs(77, 130).addBox(-2.500F, -4.800F, -4.500F, 5.000F, 9.600F, 9.000F, deform), PartPose.offsetAndRotation(0.000F, -1.400F, -0.200F, -0.460F, 0.000F, 0.000F));
        crest.addOrReplaceChild("cr_mid", CubeListBuilder.create().texOffs(61, 169).addBox(-1.700F, -4.800F, -3.500F, 3.400F, 9.600F, 7.000F, deform), PartPose.offsetAndRotation(0.000F, -8.200F, 2.800F, -0.580F, 0.000F, 0.000F));
        crest.addOrReplaceChild("cr_tip", CubeListBuilder.create().texOffs(61, 187).addBox(-0.900F, -4.200F, -2.100F, 1.800F, 8.400F, 4.200F, deform), PartPose.offsetAndRotation(0.000F, -14.400F, 5.800F, -0.660F, 0.000F, 0.000F));
        crest.addOrReplaceChild("cr_brow", CubeListBuilder.create().texOffs(56, 237).addBox(-1.000F, -2.800F, -1.000F, 2.000F, 5.600F, 2.000F, deform), PartPose.offsetAndRotation(0.000F, -2.000F, -4.200F, -0.440F, 0.000F, 0.000F));

        PartDefinition pauldron_l = chest.addOrReplaceChild("pauldron_l", CubeListBuilder.create(), PartPose.offset(-11.000F, -9.500F, -1.000F));
        pauldron_l.addOrReplaceChild("pl_l_core", CubeListBuilder.create().texOffs(198, 150).addBox(-4.200F, -3.200F, -4.800F, 8.400F, 6.400F, 9.600F, deform), PartPose.offsetAndRotation(-1.600F, -0.400F, -1.000F, 0.000F, 0.180F, 0.200F));
        pauldron_l.addOrReplaceChild("pl_l_wing", CubeListBuilder.create().texOffs(113, 187).addBox(-4.800F, -2.400F, -3.800F, 9.600F, 4.800F, 7.600F, deform), PartPose.offsetAndRotation(4.800F, -2.000F, 0.400F, 0.000F, 0.260F, 0.280F));
        pauldron_l.addOrReplaceChild("pl_l_tip", CubeListBuilder.create().texOffs(99, 227).addBox(-4.200F, -1.500F, -2.400F, 8.400F, 3.000F, 4.800F, deform), PartPose.offsetAndRotation(10.800F, -4.800F, 2.200F, 0.000F, 0.280F, 0.600F));
        pauldron_l.addOrReplaceChild("pl_l_crest", CubeListBuilder.create().texOffs(51, 215).addBox(-3.600F, -2.000F, -3.000F, 7.200F, 4.000F, 6.000F, deform), PartPose.offsetAndRotation(-1.000F, -5.600F, -0.400F, 0.000F, 0.140F, 0.780F));
        pauldron_l.addOrReplaceChild("pl_l_rear", CubeListBuilder.create().texOffs(182, 215).addBox(-6.800F, -2.000F, -2.400F, 13.600F, 4.000F, 4.800F, deform), PartPose.offsetAndRotation(1.800F, -1.400F, 5.000F, 0.000F, 0.180F, 0.180F));
        pauldron_l.addOrReplaceChild("pl_l_under", CubeListBuilder.create().texOffs(1, 187).addBox(-3.600F, -2.600F, -3.600F, 7.200F, 5.200F, 7.200F, deform), PartPose.offsetAndRotation(2.000F, 2.800F, 0.200F, 0.150F, 0.200F, 0.350F));
        pauldron_l.addOrReplaceChild("pl_l_gem", CubeListBuilder.create().texOffs(60, 227).addBox(-1.600F, -2.600F, -1.200F, 3.200F, 5.200F, 2.400F, deform), PartPose.offsetAndRotation(2.200F, -0.600F, -5.600F, -0.360F, -0.280F, -0.785F));

        PartDefinition pauldron_r = chest.addOrReplaceChild("pauldron_r", CubeListBuilder.create(), PartPose.offset(11.000F, -9.500F, -1.000F));
        pauldron_r.addOrReplaceChild("pl_r_core", CubeListBuilder.create().texOffs(198, 150).mirror(true).addBox(-4.200F, -3.200F, -4.800F, 8.400F, 6.400F, 9.600F, deform), PartPose.offsetAndRotation(1.600F, -0.400F, -1.000F, 0.000F, -0.180F, -0.200F));
        pauldron_r.addOrReplaceChild("pl_r_wing", CubeListBuilder.create().texOffs(113, 187).mirror(true).addBox(-4.800F, -2.400F, -3.800F, 9.600F, 4.800F, 7.600F, deform), PartPose.offsetAndRotation(-4.800F, -2.000F, 0.400F, 0.000F, -0.260F, -0.280F));
        pauldron_r.addOrReplaceChild("pl_r_tip", CubeListBuilder.create().texOffs(99, 227).mirror(true).addBox(-4.200F, -1.500F, -2.400F, 8.400F, 3.000F, 4.800F, deform), PartPose.offsetAndRotation(-10.800F, -4.800F, 2.200F, 0.000F, -0.280F, -0.600F));
        pauldron_r.addOrReplaceChild("pl_r_crest", CubeListBuilder.create().texOffs(51, 215).mirror(true).addBox(-3.600F, -2.000F, -3.000F, 7.200F, 4.000F, 6.000F, deform), PartPose.offsetAndRotation(1.000F, -5.600F, -0.400F, 0.000F, -0.140F, -0.780F));
        pauldron_r.addOrReplaceChild("pl_r_rear", CubeListBuilder.create().texOffs(182, 215).mirror(true).addBox(-6.800F, -2.000F, -2.400F, 13.600F, 4.000F, 4.800F, deform), PartPose.offsetAndRotation(-1.800F, -1.400F, 5.000F, 0.000F, -0.180F, -0.180F));
        pauldron_r.addOrReplaceChild("pl_r_under", CubeListBuilder.create().texOffs(1, 187).mirror(true).addBox(-3.600F, -2.600F, -3.600F, 7.200F, 5.200F, 7.200F, deform), PartPose.offsetAndRotation(-2.000F, 2.800F, 0.200F, 0.150F, -0.200F, -0.350F));
        pauldron_r.addOrReplaceChild("pl_r_gem", CubeListBuilder.create().texOffs(60, 227).mirror(true).addBox(-1.600F, -2.600F, -1.200F, 3.200F, 5.200F, 2.400F, deform), PartPose.offsetAndRotation(-2.200F, -0.600F, -5.600F, -0.360F, 0.280F, 0.785F));

        PartDefinition arm_l_upper = chest.addOrReplaceChild("arm_l_upper", CubeListBuilder.create(), PartPose.offset(-13.500F, -4.500F, 0.500F));
        arm_l_upper.addOrReplaceChild("au_l_shaft", CubeListBuilder.create().texOffs(1, 82).addBox(-3.000F, -2.400F, -3.000F, 6.000F, 16.400F, 6.000F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.111F, 0.000F, 0.838F));

        PartDefinition arm_l_fore = arm_l_upper.addOrReplaceChild("arm_l_fore", CubeListBuilder.create(), PartPose.offset(-10.000F, 9.000F, 1.500F));
        arm_l_fore.addOrReplaceChild("af_l_shaft", CubeListBuilder.create().texOffs(107, 82).addBox(-2.900F, -2.200F, -2.900F, 5.800F, 13.800F, 5.800F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, -0.487F, 0.000F, 0.559F));
        arm_l_fore.addOrReplaceChild("af_l_gauntlet", CubeListBuilder.create().texOffs(120, 150).addBox(-3.600F, 4.400F, -3.600F, 7.200F, 7.400F, 7.200F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, -0.487F, 0.000F, 0.559F));
        arm_l_fore.addOrReplaceChild("af_l_bracer", CubeListBuilder.create().texOffs(56, 108).addBox(-1.200F, -1.500F, -2.200F, 2.400F, 10.800F, 4.400F, deform), PartPose.offsetAndRotation(-2.900F, 0.000F, 0.000F, -0.487F, 0.000F, 0.559F));

        PartDefinition arm_l_hand = arm_l_fore.addOrReplaceChild("arm_l_hand", CubeListBuilder.create(), PartPose.offset(-5.000F, 8.000F, -5.000F));
        arm_l_hand.addOrReplaceChild("ah_l_fist_core", CubeListBuilder.create().texOffs(42, 150).addBox(-3.900F, -1.200F, -2.800F, 7.800F, 6.600F, 5.800F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, -0.447F, 0.000F, 0.291F));
        arm_l_hand.addOrReplaceChild("ah_l_knuckle_plate", CubeListBuilder.create().texOffs(20, 215).addBox(-4.200F, 0.600F, -1.100F, 8.400F, 4.600F, 2.400F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 2.400F, -0.447F, 0.000F, 0.291F));

        // Cataclysm-style compact armored FIST rig (tightly clenched by default, articulated for combat flex/release)
        PartDefinition hand_l_rig = arm_l_hand.addOrReplaceChild("hand_l_rig", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, -0.447F, 0.000F, 0.291F));
        PartDefinition finger_l_1 = hand_l_rig.addOrReplaceChild("finger_l_1", CubeListBuilder.create().texOffs(124, 215).addBox(-0.980F, 0.000F, -1.150F, 1.960F, 3.200F, 2.300F, deform), PartPose.offsetAndRotation(2.900F, 5.100F, 1.050F, -0.950F, 0.000F, -0.020F));
        finger_l_1.addOrReplaceChild("finger_l_1_tip", CubeListBuilder.create().texOffs(20, 215).addBox(-0.920F, 0.000F, -1.050F, 1.840F, 2.900F, 2.100F, deform), PartPose.offsetAndRotation(0.000F, 2.900F, 0.000F, -1.100F, 0.000F, 0.000F));
        PartDefinition finger_l_2 = hand_l_rig.addOrReplaceChild("finger_l_2", CubeListBuilder.create().texOffs(124, 215).addBox(-1.000F, 0.000F, -1.200F, 2.000F, 3.400F, 2.400F, deform), PartPose.offsetAndRotation(0.950F, 5.200F, 1.150F, -0.980F, 0.000F, 0.000F));
        finger_l_2.addOrReplaceChild("finger_l_2_tip", CubeListBuilder.create().texOffs(20, 215).addBox(-0.940F, 0.000F, -1.050F, 1.880F, 3.000F, 2.100F, deform), PartPose.offsetAndRotation(0.000F, 3.100F, 0.000F, -1.120F, 0.000F, 0.000F));
        PartDefinition finger_l_3 = hand_l_rig.addOrReplaceChild("finger_l_3", CubeListBuilder.create().texOffs(124, 215).addBox(-0.980F, 0.000F, -1.150F, 1.960F, 3.200F, 2.300F, deform), PartPose.offsetAndRotation(-1.000F, 5.100F, 1.050F, -1.000F, 0.000F, 0.015F));
        finger_l_3.addOrReplaceChild("finger_l_3_tip", CubeListBuilder.create().texOffs(20, 215).addBox(-0.920F, 0.000F, -1.050F, 1.840F, 2.850F, 2.100F, deform), PartPose.offsetAndRotation(0.000F, 2.900F, 0.000F, -1.140F, 0.000F, 0.000F));
        PartDefinition finger_l_4 = hand_l_rig.addOrReplaceChild("finger_l_4", CubeListBuilder.create().texOffs(124, 215).addBox(-0.920F, 0.000F, -1.100F, 1.840F, 2.900F, 2.200F, deform), PartPose.offsetAndRotation(-2.850F, 4.900F, 0.900F, -1.040F, 0.000F, 0.030F));
        finger_l_4.addOrReplaceChild("finger_l_4_tip", CubeListBuilder.create().texOffs(20, 215).addBox(-0.860F, 0.000F, -1.000F, 1.720F, 2.600F, 2.000F, deform), PartPose.offsetAndRotation(0.000F, 2.650F, 0.000F, -1.160F, 0.000F, 0.000F));
        PartDefinition thumb_l = hand_l_rig.addOrReplaceChild("thumb_l", CubeListBuilder.create().texOffs(124, 215).addBox(-1.150F, 0.000F, -1.150F, 2.300F, 3.100F, 2.300F, deform), PartPose.offsetAndRotation(3.700F, 2.200F, -1.550F, -0.620F, 0.680F, 0.250F));
        thumb_l.addOrReplaceChild("thumb_l_tip", CubeListBuilder.create().texOffs(20, 215).addBox(-1.050F, 0.000F, -1.050F, 2.100F, 2.800F, 2.100F, deform), PartPose.offsetAndRotation(0.000F, 2.800F, 0.000F, -0.580F, 0.000F, 0.560F));

        PartDefinition weapon_sword = arm_l_hand.addOrReplaceChild("weapon_sword", CubeListBuilder.create(), PartPose.offset(0.000F, 0.000F, 0.000F));
        weapon_sword.addOrReplaceChild("ws_blade", CubeListBuilder.create().texOffs(175, 1).addBox(-1.300F, -2.200F, -28.000F, 2.600F, 4.400F, 24.000F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        weapon_sword.addOrReplaceChild("ws_guard", CubeListBuilder.create().texOffs(1, 215).addBox(-2.200F, -3.200F, -5.000F, 4.400F, 6.400F, 3.500F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        weapon_sword.addOrReplaceChild("ws_hilt", CubeListBuilder.create().texOffs(148, 202).addBox(-1.100F, -1.100F, -2.000F, 2.200F, 2.200F, 8.500F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));

        PartDefinition arm_r_upper = chest.addOrReplaceChild("arm_r_upper", CubeListBuilder.create(), PartPose.offset(13.500F, -4.500F, 0.500F));
        arm_r_upper.addOrReplaceChild("au_r_shaft", CubeListBuilder.create().texOffs(1, 82).mirror(true).addBox(-3.000F, -2.400F, -3.000F, 6.000F, 16.400F, 6.000F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.111F, 0.000F, -0.838F));

        PartDefinition arm_r_fore = arm_r_upper.addOrReplaceChild("arm_r_fore", CubeListBuilder.create(), PartPose.offset(10.000F, 9.000F, 1.500F));
        arm_r_fore.addOrReplaceChild("af_r_shaft", CubeListBuilder.create().texOffs(107, 82).mirror(true).addBox(-2.900F, -2.200F, -2.900F, 5.800F, 13.800F, 5.800F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, -0.487F, 0.000F, -0.559F));
        arm_r_fore.addOrReplaceChild("af_r_gauntlet", CubeListBuilder.create().texOffs(120, 150).mirror(true).addBox(-3.600F, 4.400F, -3.600F, 7.200F, 7.400F, 7.200F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, -0.487F, 0.000F, -0.559F));
        arm_r_fore.addOrReplaceChild("af_r_bracer", CubeListBuilder.create().texOffs(56, 108).mirror(true).addBox(-1.200F, -1.500F, -2.200F, 2.400F, 10.800F, 4.400F, deform), PartPose.offsetAndRotation(2.900F, 0.000F, 0.000F, -0.487F, 0.000F, -0.559F));

        PartDefinition arm_r_hand = arm_r_fore.addOrReplaceChild("arm_r_hand", CubeListBuilder.create(), PartPose.offset(5.000F, 8.000F, -5.000F));
        arm_r_hand.addOrReplaceChild("ah_r_fist_core", CubeListBuilder.create().texOffs(42, 150).mirror(true).addBox(-3.900F, -1.200F, -2.800F, 7.800F, 6.600F, 5.800F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, -0.447F, 0.000F, -0.291F));
        arm_r_hand.addOrReplaceChild("ah_r_knuckle_plate", CubeListBuilder.create().texOffs(20, 215).mirror(true).addBox(-4.200F, 0.600F, -1.100F, 8.400F, 4.600F, 2.400F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 2.400F, -0.447F, 0.000F, -0.291F));

        // Cataclysm-style compact armored FIST rig (tightly clenched by default, articulated for combat flex/release)
        PartDefinition hand_r_rig = arm_r_hand.addOrReplaceChild("hand_r_rig", CubeListBuilder.create(), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, -0.447F, 0.000F, -0.291F));
        PartDefinition finger_r_1 = hand_r_rig.addOrReplaceChild("finger_r_1", CubeListBuilder.create().texOffs(124, 215).mirror(true).addBox(-0.980F, 0.000F, -1.150F, 1.960F, 3.200F, 2.300F, deform), PartPose.offsetAndRotation(-2.900F, 5.100F, 1.050F, -0.950F, 0.000F, 0.020F));
        finger_r_1.addOrReplaceChild("finger_r_1_tip", CubeListBuilder.create().texOffs(20, 215).mirror(true).addBox(-0.920F, 0.000F, -1.050F, 1.840F, 2.900F, 2.100F, deform), PartPose.offsetAndRotation(0.000F, 2.900F, 0.000F, -1.100F, 0.000F, 0.000F));
        PartDefinition finger_r_2 = hand_r_rig.addOrReplaceChild("finger_r_2", CubeListBuilder.create().texOffs(124, 215).mirror(true).addBox(-1.000F, 0.000F, -1.200F, 2.000F, 3.400F, 2.400F, deform), PartPose.offsetAndRotation(-0.950F, 5.200F, 1.150F, -0.980F, 0.000F, 0.000F));
        finger_r_2.addOrReplaceChild("finger_r_2_tip", CubeListBuilder.create().texOffs(20, 215).mirror(true).addBox(-0.940F, 0.000F, -1.050F, 1.880F, 3.000F, 2.100F, deform), PartPose.offsetAndRotation(0.000F, 3.100F, 0.000F, -1.120F, 0.000F, 0.000F));
        PartDefinition finger_r_3 = hand_r_rig.addOrReplaceChild("finger_r_3", CubeListBuilder.create().texOffs(124, 215).mirror(true).addBox(-0.980F, 0.000F, -1.150F, 1.960F, 3.200F, 2.300F, deform), PartPose.offsetAndRotation(1.000F, 5.100F, 1.050F, -1.000F, 0.000F, -0.015F));
        finger_r_3.addOrReplaceChild("finger_r_3_tip", CubeListBuilder.create().texOffs(20, 215).mirror(true).addBox(-0.920F, 0.000F, -1.050F, 1.840F, 2.850F, 2.100F, deform), PartPose.offsetAndRotation(0.000F, 2.900F, 0.000F, -1.140F, 0.000F, 0.000F));
        PartDefinition finger_r_4 = hand_r_rig.addOrReplaceChild("finger_r_4", CubeListBuilder.create().texOffs(124, 215).mirror(true).addBox(-0.920F, 0.000F, -1.100F, 1.840F, 2.900F, 2.200F, deform), PartPose.offsetAndRotation(2.850F, 4.900F, 0.900F, -1.040F, 0.000F, -0.030F));
        finger_r_4.addOrReplaceChild("finger_r_4_tip", CubeListBuilder.create().texOffs(20, 215).mirror(true).addBox(-0.860F, 0.000F, -1.000F, 1.720F, 2.600F, 2.000F, deform), PartPose.offsetAndRotation(0.000F, 2.650F, 0.000F, -1.160F, 0.000F, 0.000F));
        PartDefinition thumb_r = hand_r_rig.addOrReplaceChild("thumb_r", CubeListBuilder.create().texOffs(124, 215).mirror(true).addBox(-1.150F, 0.000F, -1.150F, 2.300F, 3.100F, 2.300F, deform), PartPose.offsetAndRotation(-3.700F, 2.200F, -1.550F, -0.620F, -0.680F, -0.250F));
        thumb_r.addOrReplaceChild("thumb_r_tip", CubeListBuilder.create().texOffs(20, 215).mirror(true).addBox(-1.050F, 0.000F, -1.050F, 2.100F, 2.800F, 2.100F, deform), PartPose.offsetAndRotation(0.000F, 2.800F, 0.000F, -0.580F, 0.000F, -0.560F));

        PartDefinition weapon_spear = arm_r_hand.addOrReplaceChild("weapon_spear", CubeListBuilder.create(), PartPose.offset(0.000F, 0.000F, 0.000F));
        weapon_spear.addOrReplaceChild("wsp_shaft", CubeListBuilder.create().texOffs(1, 1).addBox(-1.100F, -1.100F, -38.000F, 2.200F, 2.200F, 48.000F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        weapon_spear.addOrReplaceChild("wsp_head", CubeListBuilder.create().texOffs(1, 130).addBox(-2.600F, -1.400F, -52.000F, 5.200F, 2.800F, 16.000F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        weapon_spear.addOrReplaceChild("wsp_guard", CubeListBuilder.create().texOffs(1, 227).addBox(-3.400F, -2.800F, -38.000F, 6.800F, 5.600F, 3.000F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));

        PartDefinition weapon_hammer = arm_r_hand.addOrReplaceChild("weapon_hammer", CubeListBuilder.create(), PartPose.offset(0.000F, 0.000F, 0.000F));
        weapon_hammer.addOrReplaceChild("wh_shaft", CubeListBuilder.create().texOffs(104, 1).addBox(-1.400F, -1.400F, -24.000F, 2.800F, 2.800F, 32.000F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        weapon_hammer.addOrReplaceChild("wh_head", CubeListBuilder.create().texOffs(79, 108).addBox(-5.800F, -4.600F, -30.000F, 11.600F, 9.200F, 10.000F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));
        weapon_hammer.addOrReplaceChild("wh_core", CubeListBuilder.create().texOffs(150, 187).addBox(-4.800F, 4.400F, -29.000F, 9.600F, 4.200F, 8.000F, deform), PartPose.offsetAndRotation(0.000F, 0.000F, 0.000F, 0.000F, 0.000F, 0.000F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
