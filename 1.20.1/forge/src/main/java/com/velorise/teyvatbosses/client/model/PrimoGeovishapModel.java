// PrimoGeovishapModel v3 (26-bone articulated quadruped rig: pelvis/waist/chest spine, 2-segment neck, wrist paws & ankle feet, 163 cubes)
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

public class PrimoGeovishapModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(TeyvatBossesConstants.id("primo_geovishap"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE = new ModelLayerLocation(TeyvatBossesConstants.id("primo_geovishap"), "emissive");

    public static final String[] ALL_BONES = {
            "root", "body", "pelvis", "waist", "chest",
            "neck", "neck_upper", "head", "jaw",
            "arm_left", "forearm_left", "paw_left",
            "arm_right", "forearm_right", "paw_right",
            "leg_left", "shin_left", "foot_left",
            "leg_right", "shin_right", "foot_right",
            "tail_1", "tail_2", "tail_3", "tail_4", "fx_anchor"
    };

    private final ModelPart root;
    private final Map<String, ModelPart> bones = new HashMap<>();
    private final Map<String, PartPose> initialPoses = new HashMap<>();

    public PrimoGeovishapModel(ModelPart rootPart) {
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

    public ModelPart getBone(String name) {
        if ("torso".equals(name)) return bones.get("chest");
        return bones.get(name);
    }
    public PartPose getInitialPose(String name) { return initialPoses.get(name); }

    public void resetPose() {
        for (Map.Entry<String, ModelPart> e : bones.entrySet()) {
            PartPose pose = initialPoses.get(e.getKey());
            if (pose != null) e.getValue().loadPose(pose);
            e.getValue().visible = true;
        }
    }

    public void copyPoseFrom(PrimoGeovishapModel<?> other) {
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
        PartDefinition partDef = mesh.getRoot();
        CubeDeformation deform = inflate == 0.0F ? CubeDeformation.NONE : new CubeDeformation(inflate);

        PartDefinition root = partDef.addOrReplaceChild("root",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, 24.00F, 0.00F));

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, -24.00F, 0.00F));

        PartDefinition pelvis = body.addOrReplaceChild("pelvis",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, 0.30F, 9.00F));
        pelvis.addOrReplaceChild("pelvis_core",
                CubeListBuilder.create().texOffs(162, 0).addBox(-8.50F, -5.00F, -7.50F, 17.0F, 10.0F, 15.0F, deform),
                PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, -0.3400F, 0.0000F, 0.0000F));
        pelvis.addOrReplaceChild("belly_keel_aft",
                CubeListBuilder.create().texOffs(123, 204).addBox(-7.00F, -2.00F, -6.50F, 14.0F, 4.0F, 13.0F, deform),
                PartPose.offsetAndRotation(0.00F, 2.30F, -5.60F, -0.3800F, 0.0000F, 0.0000F));
        pelvis.addOrReplaceChild("hip_drape_r",
                CubeListBuilder.create().texOffs(84, 85).addBox(-2.00F, -4.00F, -6.50F, 4.0F, 8.0F, 13.0F, deform),
                PartPose.offsetAndRotation(8.80F, -1.40F, -0.60F, -0.3600F, 0.1800F, 0.2800F));
        pelvis.addOrReplaceChild("hip_drape_l",
                CubeListBuilder.create().texOffs(84, 85).mirror(true).addBox(-2.00F, -4.00F, -6.50F, 4.0F, 8.0F, 13.0F, deform),
                PartPose.offsetAndRotation(-8.80F, -1.40F, -0.60F, -0.3600F, -0.1800F, -0.2800F));
        pelvis.addOrReplaceChild("carapace_rear",
                CubeListBuilder.create().texOffs(96, 107).addBox(-9.50F, -3.00F, -6.00F, 19.0F, 6.0F, 12.0F, deform),
                PartPose.offsetAndRotation(0.00F, -5.20F, 0.40F, -0.3600F, 0.0000F, 0.0000F));
        pelvis.addOrReplaceChild("fin_c3_b",
                CubeListBuilder.create().texOffs(172, 146).addBox(-2.00F, -6.00F, -3.50F, 4.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.00F, -5.90F, 1.80F, -0.8800F, 0.0000F, 0.0000F));
        pelvis.addOrReplaceChild("fin_c3_t",
                CubeListBuilder.create().texOffs(202, 177).addBox(-1.00F, -11.00F, -1.50F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.00F, -5.90F, 1.80F, -0.8800F, 0.0000F, 0.0000F));
        pelvis.addOrReplaceChild("fin_in3_b_r",
                CubeListBuilder.create().texOffs(48, 225).addBox(-1.50F, -6.00F, -3.50F, 3.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(6.80F, -5.90F, -0.20F, -0.7800F, 0.2400F, 0.7000F));
        pelvis.addOrReplaceChild("fin_in3_b_l",
                CubeListBuilder.create().texOffs(48, 225).mirror(true).addBox(-1.50F, -6.00F, -3.50F, 3.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-6.80F, -5.90F, -0.20F, -0.7800F, -0.2400F, -0.7000F));
        pelvis.addOrReplaceChild("fin_in3_t_r",
                CubeListBuilder.create().texOffs(221, 225).addBox(-1.00F, -10.00F, -1.50F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(6.80F, -5.90F, -0.20F, -0.7800F, 0.2400F, 0.7000F));
        pelvis.addOrReplaceChild("fin_in3_t_l",
                CubeListBuilder.create().texOffs(221, 225).mirror(true).addBox(-1.00F, -10.00F, -1.50F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-6.80F, -5.90F, -0.20F, -0.7800F, -0.2400F, -0.7000F));

        PartDefinition waist = pelvis.addOrReplaceChild("waist",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, -1.80F, -7.50F));
        waist.addOrReplaceChild("waist_abdomen",
                CubeListBuilder.create().texOffs(91, 0).addBox(-9.00F, -5.50F, -8.50F, 18.0F, 11.0F, 17.0F, deform),
                PartPose.offsetAndRotation(0.00F, -1.60F, -1.00F, -0.4200F, 0.0000F, 0.0000F));
        waist.addOrReplaceChild("flank_rib_r",
                CubeListBuilder.create().texOffs(0, 61).addBox(-2.50F, -4.50F, -7.00F, 5.0F, 9.0F, 14.0F, deform),
                PartPose.offsetAndRotation(11.20F, -3.00F, -3.50F, -0.4200F, 0.1400F, 0.2200F));
        waist.addOrReplaceChild("flank_rib_l",
                CubeListBuilder.create().texOffs(0, 61).mirror(true).addBox(-2.50F, -4.50F, -7.00F, 5.0F, 9.0F, 14.0F, deform),
                PartPose.offsetAndRotation(-11.20F, -3.00F, -3.50F, -0.4200F, -0.1400F, -0.2200F));
        waist.addOrReplaceChild("carapace_mid",
                CubeListBuilder.create().texOffs(121, 61).addBox(-12.00F, -3.50F, -7.00F, 24.0F, 7.0F, 14.0F, deform),
                PartPose.offsetAndRotation(0.00F, -7.40F, -0.50F, -0.4200F, 0.0000F, 0.0000F));
        waist.addOrReplaceChild("fin_c2_b",
                CubeListBuilder.create().texOffs(0, 127).addBox(-2.00F, -9.00F, -4.00F, 4.0F, 10.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.00F, -10.20F, 1.90F, -0.7200F, 0.0000F, 0.0000F));
        waist.addOrReplaceChild("fin_c2_t",
                CubeListBuilder.create().texOffs(67, 177).addBox(-1.50F, -15.00F, -1.50F, 3.0F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.00F, -10.20F, 1.90F, -0.7200F, 0.0000F, 0.0000F));
        waist.addOrReplaceChild("fin_in2_b_r",
                CubeListBuilder.create().texOffs(178, 204).addBox(-2.00F, -8.00F, -4.00F, 4.0F, 9.0F, 8.0F, deform),
                PartPose.offsetAndRotation(8.40F, -9.40F, -0.30F, -0.6200F, 0.2200F, 0.5800F));
        waist.addOrReplaceChild("fin_in2_b_l",
                CubeListBuilder.create().texOffs(178, 204).mirror(true).addBox(-2.00F, -8.00F, -4.00F, 4.0F, 9.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-8.40F, -9.40F, -0.30F, -0.6200F, -0.2200F, -0.5800F));
        waist.addOrReplaceChild("fin_in2_t_r",
                CubeListBuilder.create().texOffs(182, 225).addBox(-1.00F, -14.00F, -1.50F, 2.0F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(8.40F, -9.40F, -0.30F, -0.6200F, 0.2200F, 0.5800F));
        waist.addOrReplaceChild("fin_in2_t_l",
                CubeListBuilder.create().texOffs(182, 225).mirror(true).addBox(-1.00F, -14.00F, -1.50F, 2.0F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-8.40F, -9.40F, -0.30F, -0.6200F, -0.2200F, -0.5800F));
        waist.addOrReplaceChild("fin_out2_b_r",
                CubeListBuilder.create().texOffs(48, 225).addBox(-1.50F, -6.00F, -3.50F, 3.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(11.20F, -5.30F, 0.70F, -0.5600F, 0.2800F, 0.9800F));
        waist.addOrReplaceChild("fin_out2_b_l",
                CubeListBuilder.create().texOffs(48, 225).mirror(true).addBox(-1.50F, -6.00F, -3.50F, 3.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-11.20F, -5.30F, 0.70F, -0.5600F, -0.2800F, -0.9800F));
        waist.addOrReplaceChild("fin_out2_t_r",
                CubeListBuilder.create().texOffs(221, 225).addBox(-1.00F, -10.00F, -1.50F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(11.20F, -5.30F, 0.70F, -0.5600F, 0.2800F, 0.9800F));
        waist.addOrReplaceChild("fin_out2_t_l",
                CubeListBuilder.create().texOffs(221, 225).mirror(true).addBox(-1.00F, -10.00F, -1.50F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-11.20F, -5.30F, 0.70F, -0.5600F, -0.2800F, -0.9800F));

        PartDefinition chest = waist.addOrReplaceChild("chest",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, -4.00F, -7.50F));
        chest.addOrReplaceChild("chest_core",
                CubeListBuilder.create().texOffs(0, 0).addBox(-12.00F, -7.50F, -9.50F, 24.0F, 15.0F, 19.0F, deform),
                PartPose.offsetAndRotation(0.00F, -2.40F, -1.00F, -0.4200F, 0.0000F, 0.0000F));
        chest.addOrReplaceChild("chest_sternum",
                CubeListBuilder.create().texOffs(0, 107).addBox(-10.00F, -5.50F, -3.50F, 20.0F, 11.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.00F, -1.50F, -10.00F, 0.3400F, 0.0000F, 0.0000F));
        chest.addOrReplaceChild("belly_keel_fwd",
                CubeListBuilder.create().texOffs(62, 204).addBox(-8.00F, -2.00F, -7.00F, 16.0F, 4.0F, 14.0F, deform),
                PartPose.offsetAndRotation(0.00F, 5.10F, -0.40F, -0.4400F, 0.0000F, 0.0000F));
        chest.addOrReplaceChild("carapace_front",
                CubeListBuilder.create().texOffs(0, 36).addBox(-14.00F, -4.00F, -8.00F, 28.0F, 8.0F, 16.0F, deform),
                PartPose.offsetAndRotation(0.00F, -7.60F, -1.80F, -0.4400F, 0.0000F, 0.0000F));
        chest.addOrReplaceChild("shld_cowl_r",
                CubeListBuilder.create().texOffs(198, 61).addBox(-5.00F, -4.00F, -6.50F, 10.0F, 8.0F, 13.0F, deform),
                PartPose.offsetAndRotation(13.20F, -6.80F, -3.80F, -0.3200F, 0.1600F, 0.3400F));
        chest.addOrReplaceChild("shld_cowl_l",
                CubeListBuilder.create().texOffs(198, 61).mirror(true).addBox(-5.00F, -4.00F, -6.50F, 10.0F, 8.0F, 13.0F, deform),
                PartPose.offsetAndRotation(-13.20F, -6.80F, -3.80F, -0.3200F, -0.1600F, -0.3400F));
        chest.addOrReplaceChild("fin_c1_b",
                CubeListBuilder.create().texOffs(186, 85).addBox(-2.50F, -10.00F, -4.50F, 5.0F, 11.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.00F, -11.60F, 1.00F, -0.5600F, 0.0000F, 0.0000F));
        chest.addOrReplaceChild("fin_c1_t",
                CubeListBuilder.create().texOffs(122, 163).addBox(-1.50F, -17.00F, -2.00F, 3.0F, 8.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.00F, -11.60F, 1.00F, -0.5600F, 0.0000F, 0.0000F));
        chest.addOrReplaceChild("fin_in1_b_r",
                CubeListBuilder.create().texOffs(0, 204).addBox(-2.00F, -10.00F, -4.50F, 4.0F, 11.0F, 9.0F, deform),
                PartPose.offsetAndRotation(7.80F, -10.40F, -1.20F, -0.4400F, 0.1800F, 0.4400F));
        chest.addOrReplaceChild("fin_in1_b_l",
                CubeListBuilder.create().texOffs(0, 204).mirror(true).addBox(-2.00F, -10.00F, -4.50F, 4.0F, 11.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-7.80F, -10.40F, -1.20F, -0.4400F, -0.1800F, -0.4400F));
        chest.addOrReplaceChild("fin_in1_t_r",
                CubeListBuilder.create().texOffs(122, 163).addBox(-1.50F, -17.00F, -2.00F, 3.0F, 8.0F, 5.0F, deform),
                PartPose.offsetAndRotation(7.80F, -10.40F, -1.20F, -0.4400F, 0.1800F, 0.4400F));
        chest.addOrReplaceChild("fin_in1_t_l",
                CubeListBuilder.create().texOffs(122, 163).mirror(true).addBox(-1.50F, -17.00F, -2.00F, 3.0F, 8.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-7.80F, -10.40F, -1.20F, -0.4400F, -0.1800F, -0.4400F));
        chest.addOrReplaceChild("fin_out1_b_r",
                CubeListBuilder.create().texOffs(203, 204).addBox(-2.00F, -8.00F, -4.00F, 4.0F, 9.0F, 8.0F, deform),
                PartPose.offsetAndRotation(13.00F, -5.20F, 0.20F, -0.3800F, 0.2400F, 0.9000F));
        chest.addOrReplaceChild("fin_out1_b_l",
                CubeListBuilder.create().texOffs(203, 204).mirror(true).addBox(-2.00F, -8.00F, -4.00F, 4.0F, 9.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-13.00F, -5.20F, 0.20F, -0.3800F, -0.2400F, -0.9000F));
        chest.addOrReplaceChild("fin_out1_t_r",
                CubeListBuilder.create().texOffs(195, 225).addBox(-1.00F, -13.00F, -1.50F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(13.00F, -5.20F, 0.20F, -0.3800F, 0.2400F, 0.9000F));
        chest.addOrReplaceChild("fin_out1_t_l",
                CubeListBuilder.create().texOffs(195, 225).mirror(true).addBox(-1.00F, -13.00F, -1.50F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-13.00F, -5.20F, 0.20F, -0.3800F, -0.2400F, -0.9000F));

        PartDefinition neck = chest.addOrReplaceChild("neck",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, -7.50F, -10.50F));
        neck.addOrReplaceChild("neck_core",
                CubeListBuilder.create().texOffs(144, 36).addBox(-8.00F, -5.50F, -6.00F, 16.0F, 11.0F, 12.0F, deform),
                PartPose.offsetAndRotation(0.00F, -0.40F, -1.00F, -0.1000F, 0.0000F, 0.0000F));
        neck.addOrReplaceChild("neck_hood",
                CubeListBuilder.create().texOffs(119, 85).addBox(-10.00F, -3.50F, -6.50F, 20.0F, 7.0F, 13.0F, deform),
                PartPose.offsetAndRotation(0.00F, -5.80F, -0.20F, -0.1800F, 0.0000F, 0.0000F));
        neck.addOrReplaceChild("mane_low_b_r",
                CubeListBuilder.create().texOffs(69, 225).addBox(-1.50F, -6.00F, -3.00F, 3.0F, 7.0F, 6.0F, deform),
                PartPose.offsetAndRotation(8.00F, 0.80F, -2.40F, -0.3000F, 0.2600F, 1.1600F));
        neck.addOrReplaceChild("mane_low_b_l",
                CubeListBuilder.create().texOffs(69, 225).mirror(true).addBox(-1.50F, -6.00F, -3.00F, 3.0F, 7.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-8.00F, 0.80F, -2.40F, -0.3000F, -0.2600F, -1.1600F));
        neck.addOrReplaceChild("mane_low_t_r",
                CubeListBuilder.create().texOffs(205, 190).addBox(-1.00F, -10.00F, -1.00F, 2.0F, 5.0F, 3.0F, deform),
                PartPose.offsetAndRotation(8.00F, 0.80F, -2.40F, -0.3000F, 0.2600F, 1.1600F));
        neck.addOrReplaceChild("mane_low_t_l",
                CubeListBuilder.create().texOffs(205, 190).mirror(true).addBox(-1.00F, -10.00F, -1.00F, 2.0F, 5.0F, 3.0F, deform),
                PartPose.offsetAndRotation(-8.00F, 0.80F, -2.40F, -0.3000F, -0.2600F, -1.1600F));

        PartDefinition neck_upper = neck.addOrReplaceChild("neck_upper",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, -0.90F, -2.80F));
        neck_upper.addOrReplaceChild("mane_crown_b_r",
                CubeListBuilder.create().texOffs(91, 127).addBox(-2.00F, -9.00F, -3.50F, 4.0F, 10.0F, 7.0F, deform),
                PartPose.offsetAndRotation(5.40F, -5.30F, 1.60F, -0.5400F, 0.2200F, 0.3400F));
        neck_upper.addOrReplaceChild("mane_crown_b_l",
                CubeListBuilder.create().texOffs(91, 127).mirror(true).addBox(-2.00F, -9.00F, -3.50F, 4.0F, 10.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-5.40F, -5.30F, 1.60F, -0.5400F, -0.2200F, -0.3400F));
        neck_upper.addOrReplaceChild("mane_crown_t_r",
                CubeListBuilder.create().texOffs(82, 177).addBox(-1.00F, -15.00F, -1.50F, 2.0F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(5.40F, -5.30F, 1.60F, -0.5400F, 0.2200F, 0.3400F));
        neck_upper.addOrReplaceChild("mane_crown_t_l",
                CubeListBuilder.create().texOffs(82, 177).mirror(true).addBox(-1.00F, -15.00F, -1.50F, 2.0F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-5.40F, -5.30F, 1.60F, -0.5400F, -0.2200F, -0.3400F));
        neck_upper.addOrReplaceChild("mane_mid_b_r",
                CubeListBuilder.create().texOffs(207, 127).addBox(-2.00F, -8.00F, -3.50F, 4.0F, 9.0F, 7.0F, deform),
                PartPose.offsetAndRotation(8.20F, -2.10F, 1.00F, -0.4400F, 0.2400F, 0.7400F));
        neck_upper.addOrReplaceChild("mane_mid_b_l",
                CubeListBuilder.create().texOffs(207, 127).mirror(true).addBox(-2.00F, -8.00F, -3.50F, 4.0F, 9.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-8.20F, -2.10F, 1.00F, -0.4400F, -0.2400F, -0.7400F));
        neck_upper.addOrReplaceChild("mane_mid_t_r",
                CubeListBuilder.create().texOffs(215, 177).addBox(-1.00F, -13.00F, -1.50F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(8.20F, -2.10F, 1.00F, -0.4400F, 0.2400F, 0.7400F));
        neck_upper.addOrReplaceChild("mane_mid_t_l",
                CubeListBuilder.create().texOffs(215, 177).mirror(true).addBox(-1.00F, -13.00F, -1.50F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-8.20F, -2.10F, 1.00F, -0.4400F, -0.2400F, -0.7400F));

        PartDefinition head = neck_upper.addOrReplaceChild("head",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, -0.90F, -2.80F));
        head.addOrReplaceChild("skull",
                CubeListBuilder.create().texOffs(159, 107).addBox(-5.25F, -3.75F, -4.75F, 10.5F, 7.5F, 9.5F, deform),
                PartPose.offsetAndRotation(0.00F, -0.80F, -2.00F, 0.1400F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("forehead_crest",
                CubeListBuilder.create().texOffs(38, 177).addBox(-2.75F, -1.10F, -4.50F, 5.5F, 2.2F, 9.0F, deform),
                PartPose.offsetAndRotation(0.00F, -3.55F, -5.10F, 0.4600F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("head_crest_b",
                CubeListBuilder.create().texOffs(0, 225).addBox(-2.00F, -7.00F, -3.50F, 4.0F, 8.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.00F, -4.40F, -0.40F, -0.5600F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("head_crest_t",
                CubeListBuilder.create().texOffs(215, 177).addBox(-1.00F, -12.00F, -1.50F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.00F, -4.40F, -0.40F, -0.5600F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("cheek_plate_r",
                CubeListBuilder.create().texOffs(195, 146).addBox(-1.50F, -6.50F, -3.50F, 3.0F, 6.8F, 7.0F, deform),
                PartPose.offsetAndRotation(5.95F, 0.10F, 0.30F, -0.2600F, 0.4600F, 0.5400F));
        head.addOrReplaceChild("cheek_plate_l",
                CubeListBuilder.create().texOffs(195, 146).mirror(true).addBox(-1.50F, -6.50F, -3.50F, 3.0F, 6.8F, 7.0F, deform),
                PartPose.offsetAndRotation(-5.95F, 0.10F, 0.30F, -0.2600F, -0.4600F, -0.5400F));
        head.addOrReplaceChild("brow_ridge_r",
                CubeListBuilder.create().texOffs(193, 163).addBox(-1.30F, -1.00F, -4.25F, 2.6F, 2.0F, 8.5F, deform),
                PartPose.offsetAndRotation(3.90F, -3.05F, -5.60F, 0.2400F, 0.3400F, -0.3400F));
        head.addOrReplaceChild("brow_ridge_l",
                CubeListBuilder.create().texOffs(193, 163).mirror(true).addBox(-1.30F, -1.00F, -4.25F, 2.6F, 2.0F, 8.5F, deform),
                PartPose.offsetAndRotation(-3.90F, -3.05F, -5.60F, 0.2400F, -0.3400F, 0.3400F));
        head.addOrReplaceChild("eye_r",
                CubeListBuilder.create().texOffs(146, 240).addBox(-1.00F, -1.00F, -1.00F, 2.0F, 2.0F, 2.0F, deform),
                PartPose.offsetAndRotation(3.95F, -1.15F, -6.85F, 0.0800F, 0.4200F, -0.1000F));
        head.addOrReplaceChild("eye_l",
                CubeListBuilder.create().texOffs(146, 240).mirror(true).addBox(-1.00F, -1.00F, -1.00F, 2.0F, 2.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-3.95F, -1.15F, -6.85F, 0.0800F, -0.4200F, 0.1000F));
        head.addOrReplaceChild("snout_bridge",
                CubeListBuilder.create().texOffs(0, 190).addBox(-3.00F, -1.30F, -3.00F, 6.0F, 2.6F, 6.0F, deform),
                PartPose.offsetAndRotation(0.00F, -0.35F, -8.10F, 0.2200F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("snout_nose",
                CubeListBuilder.create().texOffs(229, 190).addBox(-2.30F, -1.20F, -1.70F, 4.6F, 2.4F, 3.4F, deform),
                PartPose.offsetAndRotation(0.00F, 0.30F, -11.50F, -0.1000F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("upper_palate",
                CubeListBuilder.create().texOffs(0, 241).addBox(-2.00F, -0.50F, -3.00F, 4.0F, 1.4F, 6.0F, deform),
                PartPose.offsetAndRotation(0.00F, 1.75F, -7.20F, 0.1400F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("upper_canine_r",
                CubeListBuilder.create().texOffs(248, 190).addBox(-0.40F, -0.50F, -0.40F, 0.8F, 2.3F, 0.8F, deform),
                PartPose.offsetAndRotation(1.90F, 1.95F, -10.65F, 0.2000F, 0.0000F, -0.1000F));
        head.addOrReplaceChild("upper_canine_l",
                CubeListBuilder.create().texOffs(248, 190).mirror(true).addBox(-0.40F, -0.50F, -0.40F, 0.8F, 2.3F, 0.8F, deform),
                PartPose.offsetAndRotation(-1.90F, 1.95F, -10.65F, 0.2000F, 0.0000F, 0.1000F));
        head.addOrReplaceChild("upper_side_fang_r",
                CubeListBuilder.create().texOffs(27, 200).addBox(-0.40F, -0.50F, -0.40F, 0.8F, 1.6F, 0.8F, deform),
                PartPose.offsetAndRotation(2.15F, 2.00F, -7.85F, 0.1200F, 0.0000F, -0.1200F));
        head.addOrReplaceChild("upper_side_fang_l",
                CubeListBuilder.create().texOffs(27, 200).mirror(true).addBox(-0.40F, -0.50F, -0.40F, 0.8F, 1.6F, 0.8F, deform),
                PartPose.offsetAndRotation(-2.15F, 2.00F, -7.85F, 0.1200F, 0.0000F, 0.1200F));
        head.addOrReplaceChild("upper_incisors",
                CubeListBuilder.create().texOffs(67, 241).addBox(-1.10F, -0.50F, -0.40F, 2.2F, 1.1F, 0.8F, deform),
                PartPose.offsetAndRotation(0.00F, 1.85F, -11.35F, 0.2200F, 0.0000F, 0.0000F));

        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, 3.20F, -1.00F));
        jaw.addOrReplaceChild("jaw_armor",
                CubeListBuilder.create().texOffs(156, 163).addBox(-4.50F, -1.50F, -4.50F, 9.0F, 3.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.00F, 2.35F, -4.80F, 0.0600F, 0.0000F, 0.0000F));
        jaw.addOrReplaceChild("jaw_cheek_strut_r",
                CubeListBuilder.create().texOffs(228, 177).addBox(-1.00F, -3.50F, -2.00F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(4.80F, -0.50F, -3.55F, -0.3400F, 0.1400F, 0.1200F));
        jaw.addOrReplaceChild("jaw_cheek_strut_l",
                CubeListBuilder.create().texOffs(228, 177).mirror(true).addBox(-1.00F, -3.50F, -2.00F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-4.80F, -0.50F, -3.55F, -0.3400F, -0.1400F, -0.1200F));
        jaw.addOrReplaceChild("chin_front",
                CubeListBuilder.create().texOffs(27, 190).addBox(-3.50F, -2.00F, -2.50F, 7.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.00F, 3.15F, -9.50F, -0.1800F, 0.0000F, 0.0000F));
        jaw.addOrReplaceChild("chin_point",
                CubeListBuilder.create().texOffs(186, 190).addBox(-2.50F, -2.00F, -2.00F, 5.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.00F, 5.20F, -10.35F, 0.2800F, 0.0000F, 0.0000F));
        jaw.addOrReplaceChild("jaw_maw",
                CubeListBuilder.create().texOffs(25, 241).addBox(-2.00F, -0.80F, -3.10F, 4.0F, 1.6F, 6.2F, deform),
                PartPose.offsetAndRotation(0.00F, 0.78F, -4.95F, 0.0400F, 0.0000F, 0.0000F));
        jaw.addOrReplaceChild("jaw_tongue",
                CubeListBuilder.create().texOffs(50, 241).addBox(-1.50F, -0.50F, -2.50F, 3.0F, 1.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.00F, 0.12F, -5.60F, -0.0800F, 0.0000F, 0.0000F));
        jaw.addOrReplaceChild("lower_canine_r",
                CubeListBuilder.create().texOffs(0, 200).addBox(-0.50F, -2.50F, -0.50F, 1.0F, 3.0F, 1.0F, deform),
                PartPose.offsetAndRotation(1.90F, -0.20F, -9.55F, -0.2800F, 0.0000F, 0.1000F));
        jaw.addOrReplaceChild("lower_canine_l",
                CubeListBuilder.create().texOffs(0, 200).mirror(true).addBox(-0.50F, -2.50F, -0.50F, 1.0F, 3.0F, 1.0F, deform),
                PartPose.offsetAndRotation(-1.90F, -0.20F, -9.55F, -0.2800F, 0.0000F, -0.1000F));
        jaw.addOrReplaceChild("lower_side_fang_r",
                CubeListBuilder.create().texOffs(32, 200).addBox(-0.50F, -1.50F, -0.50F, 1.0F, 2.0F, 1.0F, deform),
                PartPose.offsetAndRotation(2.15F, -0.10F, -6.65F, -0.1400F, 0.0000F, 0.1200F));
        jaw.addOrReplaceChild("lower_side_fang_l",
                CubeListBuilder.create().texOffs(32, 200).mirror(true).addBox(-0.50F, -1.50F, -0.50F, 1.0F, 2.0F, 1.0F, deform),
                PartPose.offsetAndRotation(-2.15F, -0.10F, -6.65F, -0.1400F, 0.0000F, -0.1200F));
        jaw.addOrReplaceChild("lower_incisors",
                CubeListBuilder.create().texOffs(76, 241).addBox(-1.00F, -1.50F, -0.50F, 2.0F, 2.0F, 1.0F, deform),
                PartPose.offsetAndRotation(0.00F, -0.05F, -10.25F, -0.2200F, 0.0000F, 0.0000F));

        PartDefinition arm_right = chest.addOrReplaceChild("arm_right",
                CubeListBuilder.create(),
                PartPose.offset(17.50F, -2.50F, -5.00F));
        arm_right.addOrReplaceChild("shld_joint_r",
                CubeListBuilder.create().texOffs(204, 107).addBox(-4.00F, -4.00F, -4.00F, 8.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-0.80F, 0.70F, 0.30F, -0.1400F, 0.0000F, 0.1200F));
        arm_right.addOrReplaceChild("shld_crystal_main_r",
                CubeListBuilder.create().texOffs(71, 190).addBox(-2.00F, -2.50F, -2.00F, 4.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.80F, -3.10F, -1.20F, -0.3400F, 0.2400F, 0.4800F));
        arm_right.addOrReplaceChild("shld_crystal_tip_r",
                CubeListBuilder.create().texOffs(195, 225).addBox(-1.00F, -5.00F, -1.50F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(1.60F, -4.80F, -0.80F, -0.4400F, 0.2600F, 0.5600F));
        arm_right.addOrReplaceChild("shld_crystal_side_r",
                CubeListBuilder.create().texOffs(221, 225).addBox(-1.00F, -4.00F, -1.50F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(3.30F, -1.40F, -2.10F, -0.1800F, 0.4200F, 0.8800F));
        arm_right.addOrReplaceChild("shld_armor_cap_r",
                CubeListBuilder.create().texOffs(25, 127).addBox(-3.50F, -3.50F, -5.00F, 7.0F, 7.0F, 10.0F, deform),
                PartPose.offsetAndRotation(2.60F, 2.40F, 0.40F, -0.1600F, 0.1000F, 0.2200F));
        arm_right.addOrReplaceChild("bicep_r",
                CubeListBuilder.create().texOffs(47, 85).addBox(-4.50F, -6.00F, -4.50F, 9.0F, 12.0F, 9.0F, deform),
                PartPose.offsetAndRotation(1.20F, 7.60F, 1.00F, -0.2200F, 0.0000F, 0.1000F));
        arm_right.addOrReplaceChild("bicep_shard_r",
                CubeListBuilder.create().texOffs(71, 190).addBox(-2.00F, -2.50F, -2.00F, 4.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(3.80F, 7.80F, -2.60F, -0.1800F, 0.2200F, 0.1800F));

        PartDefinition forearm_right = arm_right.addOrReplaceChild("forearm_right",
                CubeListBuilder.create(),
                PartPose.offset(2.50F, 11.50F, 1.50F));
        forearm_right.addOrReplaceChild("gauntlet_inner_r",
                CubeListBuilder.create().texOffs(201, 36).addBox(-5.50F, -6.00F, -5.50F, 11.0F, 12.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-0.60F, 3.85F, 0.20F, 0.2400F, -0.0600F, -0.0800F));
        forearm_right.addOrReplaceChild("gauntlet_shield_r",
                CubeListBuilder.create().texOffs(39, 61).addBox(-4.00F, -6.50F, -5.00F, 8.0F, 13.0F, 10.0F, deform),
                PartPose.offsetAndRotation(3.40F, 3.65F, -2.00F, 0.3000F, -0.1800F, 0.1800F));
        forearm_right.addOrReplaceChild("elbow_shield_b_r",
                CubeListBuilder.create().texOffs(60, 127).addBox(-3.00F, -5.50F, -4.50F, 6.0F, 8.0F, 9.0F, deform),
                PartPose.offsetAndRotation(4.60F, -2.40F, 1.60F, -0.4200F, -0.1600F, 0.3400F));
        forearm_right.addOrReplaceChild("elbow_shield_t_r",
                CubeListBuilder.create().texOffs(218, 163).addBox(-2.00F, -4.50F, -3.00F, 4.0F, 6.0F, 6.0F, deform),
                PartPose.offsetAndRotation(5.40F, -6.60F, 3.00F, -0.4800F, -0.1600F, 0.3800F));

        PartDefinition paw_right = forearm_right.addOrReplaceChild("paw_right",
                CubeListBuilder.create(),
                PartPose.offset(0.40F, 11.35F, -2.40F));
        paw_right.addOrReplaceChild("wrist_joint_r",
                CubeListBuilder.create().texOffs(216, 146).addBox(-4.00F, -2.00F, -4.00F, 8.0F, 4.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.00F, 0.15F, -0.10F, 0.1400F, -0.0600F, -0.0400F));
        paw_right.addOrReplaceChild("wrist_shard_out_r",
                CubeListBuilder.create().texOffs(221, 225).addBox(-1.00F, -4.20F, -1.50F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(4.50F, 0.70F, -0.80F, -0.3600F, -0.2800F, 0.8200F));
        paw_right.addOrReplaceChild("wrist_shard_back_r",
                CubeListBuilder.create().texOffs(221, 225).addBox(-1.00F, -3.80F, -1.50F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(3.00F, -0.40F, 2.40F, -0.6800F, -0.1600F, 0.4800F));
        paw_right.addOrReplaceChild("wrist_cuff_r",
                CubeListBuilder.create().texOffs(37, 163).addBox(-4.50F, -2.50F, -4.00F, 9.0F, 5.0F, 8.0F, deform),
                PartPose.offsetAndRotation(2.20F, 0.60F, -1.00F, 0.2000F, -0.1400F, 0.1600F));
        paw_right.addOrReplaceChild("hand_palm_r",
                CubeListBuilder.create().texOffs(79, 146).addBox(-5.00F, -2.50F, -4.50F, 10.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-0.20F, 3.60F, -1.20F, 0.0600F, -0.1000F, -0.0400F));
        paw_right.addOrReplaceChild("hand_back_r",
                CubeListBuilder.create().texOffs(38, 146).addBox(-5.50F, -2.50F, -4.50F, 11.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.60F, 2.80F, -2.00F, 0.1800F, -0.1200F, 0.0800F));
        paw_right.addOrReplaceChild("claw_in_k_r",
                CubeListBuilder.create().texOffs(88, 190).addBox(-1.50F, -2.00F, -2.50F, 3.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-3.60F, 4.80F, -5.80F, 0.3400F, 0.2200F, -0.0800F));
        paw_right.addOrReplaceChild("claw_in_t_r",
                CubeListBuilder.create().texOffs(216, 190).addBox(-1.00F, -1.50F, -2.00F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-4.00F, 6.60F, -8.40F, 0.7200F, 0.2200F, -0.0800F));
        paw_right.addOrReplaceChild("claw_mid_k_r",
                CubeListBuilder.create().texOffs(183, 177).addBox(-1.50F, -2.00F, -3.00F, 3.0F, 4.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.20F, 4.80F, -6.40F, 0.3600F, -0.0600F, 0.0000F));
        paw_right.addOrReplaceChild("claw_mid_t_r",
                CubeListBuilder.create().texOffs(216, 190).addBox(-1.00F, -1.50F, -2.00F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.20F, 6.60F, -9.20F, 0.7600F, -0.0600F, 0.0000F));
        paw_right.addOrReplaceChild("claw_out_k_r",
                CubeListBuilder.create().texOffs(88, 190).addBox(-1.50F, -2.00F, -2.50F, 3.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(4.00F, 4.80F, -5.40F, 0.3400F, -0.3400F, 0.1200F));
        paw_right.addOrReplaceChild("claw_out_t_r",
                CubeListBuilder.create().texOffs(216, 190).addBox(-1.00F, -1.50F, -2.00F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(4.80F, 6.40F, -7.80F, 0.7200F, -0.3400F, 0.1200F));
        paw_right.addOrReplaceChild("thumb_k_r",
                CubeListBuilder.create().texOffs(88, 190).addBox(-1.50F, -2.00F, -2.50F, 3.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-5.80F, 4.60F, -1.40F, 0.2000F, 0.8200F, 0.1800F));
        paw_right.addOrReplaceChild("thumb_t_r",
                CubeListBuilder.create().texOffs(216, 190).addBox(-1.00F, -1.50F, -2.00F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-7.40F, 6.20F, -2.80F, 0.5800F, 0.9200F, 0.2400F));

        PartDefinition arm_left = chest.addOrReplaceChild("arm_left",
                CubeListBuilder.create(),
                PartPose.offset(-17.50F, -2.50F, -5.00F));
        arm_left.addOrReplaceChild("shld_joint_l",
                CubeListBuilder.create().texOffs(204, 107).mirror(true).addBox(-4.00F, -4.00F, -4.00F, 8.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.80F, 0.70F, 0.30F, -0.1400F, 0.0000F, -0.1200F));
        arm_left.addOrReplaceChild("shld_crystal_main_l",
                CubeListBuilder.create().texOffs(71, 190).mirror(true).addBox(-2.00F, -2.50F, -2.00F, 4.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-0.80F, -3.10F, -1.20F, -0.3400F, -0.2400F, -0.4800F));
        arm_left.addOrReplaceChild("shld_crystal_tip_l",
                CubeListBuilder.create().texOffs(195, 225).mirror(true).addBox(-1.00F, -5.00F, -1.50F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-1.60F, -4.80F, -0.80F, -0.4400F, -0.2600F, -0.5600F));
        arm_left.addOrReplaceChild("shld_crystal_side_l",
                CubeListBuilder.create().texOffs(221, 225).mirror(true).addBox(-1.00F, -4.00F, -1.50F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-3.30F, -1.40F, -2.10F, -0.1800F, -0.4200F, -0.8800F));
        arm_left.addOrReplaceChild("shld_armor_cap_l",
                CubeListBuilder.create().texOffs(25, 127).mirror(true).addBox(-3.50F, -3.50F, -5.00F, 7.0F, 7.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-2.60F, 2.40F, 0.40F, -0.1600F, -0.1000F, -0.2200F));
        arm_left.addOrReplaceChild("bicep_l",
                CubeListBuilder.create().texOffs(47, 85).mirror(true).addBox(-4.50F, -6.00F, -4.50F, 9.0F, 12.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-1.20F, 7.60F, 1.00F, -0.2200F, -0.0000F, -0.1000F));
        arm_left.addOrReplaceChild("bicep_shard_l",
                CubeListBuilder.create().texOffs(71, 190).mirror(true).addBox(-2.00F, -2.50F, -2.00F, 4.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-3.80F, 7.80F, -2.60F, -0.1800F, -0.2200F, -0.1800F));

        PartDefinition forearm_left = arm_left.addOrReplaceChild("forearm_left",
                CubeListBuilder.create(),
                PartPose.offset(-2.50F, 11.50F, 1.50F));
        forearm_left.addOrReplaceChild("gauntlet_inner_l",
                CubeListBuilder.create().texOffs(201, 36).mirror(true).addBox(-5.50F, -6.00F, -5.50F, 11.0F, 12.0F, 11.0F, deform),
                PartPose.offsetAndRotation(0.60F, 3.85F, 0.20F, 0.2400F, 0.0600F, 0.0800F));
        forearm_left.addOrReplaceChild("gauntlet_shield_l",
                CubeListBuilder.create().texOffs(39, 61).mirror(true).addBox(-4.00F, -6.50F, -5.00F, 8.0F, 13.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-3.40F, 3.65F, -2.00F, 0.3000F, 0.1800F, -0.1800F));
        forearm_left.addOrReplaceChild("elbow_shield_b_l",
                CubeListBuilder.create().texOffs(60, 127).mirror(true).addBox(-3.00F, -5.50F, -4.50F, 6.0F, 8.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-4.60F, -2.40F, 1.60F, -0.4200F, 0.1600F, -0.3400F));
        forearm_left.addOrReplaceChild("elbow_shield_t_l",
                CubeListBuilder.create().texOffs(218, 163).mirror(true).addBox(-2.00F, -4.50F, -3.00F, 4.0F, 6.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-5.40F, -6.60F, 3.00F, -0.4800F, 0.1600F, -0.3800F));

        PartDefinition paw_left = forearm_left.addOrReplaceChild("paw_left",
                CubeListBuilder.create(),
                PartPose.offset(-0.40F, 11.35F, -2.40F));
        paw_left.addOrReplaceChild("wrist_joint_l",
                CubeListBuilder.create().texOffs(216, 146).mirror(true).addBox(-4.00F, -2.00F, -4.00F, 8.0F, 4.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.00F, 0.15F, -0.10F, 0.1400F, 0.0600F, 0.0400F));
        paw_left.addOrReplaceChild("wrist_shard_out_l",
                CubeListBuilder.create().texOffs(221, 225).mirror(true).addBox(-1.00F, -4.20F, -1.50F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-4.50F, 0.70F, -0.80F, -0.3600F, 0.2800F, -0.8200F));
        paw_left.addOrReplaceChild("wrist_shard_back_l",
                CubeListBuilder.create().texOffs(221, 225).mirror(true).addBox(-1.00F, -3.80F, -1.50F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-3.00F, -0.40F, 2.40F, -0.6800F, 0.1600F, -0.4800F));
        paw_left.addOrReplaceChild("wrist_cuff_l",
                CubeListBuilder.create().texOffs(37, 163).mirror(true).addBox(-4.50F, -2.50F, -4.00F, 9.0F, 5.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-2.20F, 0.60F, -1.00F, 0.2000F, 0.1400F, -0.1600F));
        paw_left.addOrReplaceChild("hand_palm_l",
                CubeListBuilder.create().texOffs(79, 146).mirror(true).addBox(-5.00F, -2.50F, -4.50F, 10.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.20F, 3.60F, -1.20F, 0.0600F, 0.1000F, 0.0400F));
        paw_left.addOrReplaceChild("hand_back_l",
                CubeListBuilder.create().texOffs(38, 146).mirror(true).addBox(-5.50F, -2.50F, -4.50F, 11.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-0.60F, 2.80F, -2.00F, 0.1800F, 0.1200F, -0.0800F));
        paw_left.addOrReplaceChild("claw_in_k_l",
                CubeListBuilder.create().texOffs(88, 190).mirror(true).addBox(-1.50F, -2.00F, -2.50F, 3.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(3.60F, 4.80F, -5.80F, 0.3400F, -0.2200F, 0.0800F));
        paw_left.addOrReplaceChild("claw_in_t_l",
                CubeListBuilder.create().texOffs(216, 190).mirror(true).addBox(-1.00F, -1.50F, -2.00F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(4.00F, 6.60F, -8.40F, 0.7200F, -0.2200F, 0.0800F));
        paw_left.addOrReplaceChild("claw_mid_k_l",
                CubeListBuilder.create().texOffs(183, 177).mirror(true).addBox(-1.50F, -2.00F, -3.00F, 3.0F, 4.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-0.20F, 4.80F, -6.40F, 0.3600F, 0.0600F, -0.0000F));
        paw_left.addOrReplaceChild("claw_mid_t_l",
                CubeListBuilder.create().texOffs(216, 190).mirror(true).addBox(-1.00F, -1.50F, -2.00F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-0.20F, 6.60F, -9.20F, 0.7600F, 0.0600F, -0.0000F));
        paw_left.addOrReplaceChild("claw_out_k_l",
                CubeListBuilder.create().texOffs(88, 190).mirror(true).addBox(-1.50F, -2.00F, -2.50F, 3.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-4.00F, 4.80F, -5.40F, 0.3400F, 0.3400F, -0.1200F));
        paw_left.addOrReplaceChild("claw_out_t_l",
                CubeListBuilder.create().texOffs(216, 190).mirror(true).addBox(-1.00F, -1.50F, -2.00F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-4.80F, 6.40F, -7.80F, 0.7200F, 0.3400F, -0.1200F));
        paw_left.addOrReplaceChild("thumb_k_l",
                CubeListBuilder.create().texOffs(88, 190).mirror(true).addBox(-1.50F, -2.00F, -2.50F, 3.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(5.80F, 4.60F, -1.40F, 0.2000F, -0.8200F, -0.1800F));
        paw_left.addOrReplaceChild("thumb_t_l",
                CubeListBuilder.create().texOffs(216, 190).mirror(true).addBox(-1.00F, -1.50F, -2.00F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(7.40F, 6.20F, -2.80F, 0.5800F, -0.9200F, -0.2400F));

        PartDefinition leg_right = pelvis.addOrReplaceChild("leg_right",
                CubeListBuilder.create(),
                PartPose.offset(13.00F, 2.20F, 1.00F));
        leg_right.addOrReplaceChild("thigh_r",
                CubeListBuilder.create().texOffs(27, 204).addBox(-4.00F, -5.00F, -4.50F, 8.0F, 10.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-1.20F, 2.60F, -0.60F, 0.3400F, -0.1000F, 0.1200F));
        leg_right.addOrReplaceChild("thigh_plate_r",
                CubeListBuilder.create().texOffs(228, 204).addBox(-1.50F, -4.00F, -4.00F, 3.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(2.90F, 1.80F, 0.20F, 0.3800F, -0.1400F, 0.2400F));
        leg_right.addOrReplaceChild("knee_armor_r",
                CubeListBuilder.create().texOffs(157, 225).addBox(-3.50F, -3.00F, -2.50F, 7.0F, 6.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.40F, 6.20F, -3.40F, -0.2800F, -0.1000F, 0.0800F));

        PartDefinition shin_right = leg_right.addOrReplaceChild("shin_right",
                CubeListBuilder.create(),
                PartPose.offset(0.50F, 8.50F, -1.50F));
        shin_right.addOrReplaceChild("shin_r",
                CubeListBuilder.create().texOffs(23, 225).addBox(-3.00F, -4.50F, -3.00F, 6.0F, 9.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.20F, 4.20F, 0.40F, -0.2400F, 0.0000F, 0.0600F));

        PartDefinition foot_right = shin_right.addOrReplaceChild("foot_right",
                CubeListBuilder.create(),
                PartPose.offset(0.20F, 9.78F, -1.60F));
        foot_right.addOrReplaceChild("ankle_core_r",
                CubeListBuilder.create().texOffs(124, 225).addBox(-4.00F, -2.00F, -4.00F, 8.0F, 4.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.0000F, -0.0600F, 0.0000F));
        foot_right.addOrReplaceChild("toe_in_r",
                CubeListBuilder.create().texOffs(105, 190).addBox(-1.00F, -1.50F, -5.00F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-2.40F, 1.45F, -3.60F, 0.0500F, 0.3800F, 0.0000F));
        foot_right.addOrReplaceChild("toe_mid_r",
                CubeListBuilder.create().texOffs(52, 190).addBox(-1.50F, -1.50F, -5.50F, 3.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.00F, 1.45F, -4.00F, 0.0500F, -0.0400F, 0.0000F));
        foot_right.addOrReplaceChild("toe_out_r",
                CubeListBuilder.create().texOffs(122, 190).addBox(-1.00F, -1.50F, -5.00F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(2.20F, 1.45F, -3.40F, 0.0500F, -0.4200F, 0.0000F));

        PartDefinition leg_left = pelvis.addOrReplaceChild("leg_left",
                CubeListBuilder.create(),
                PartPose.offset(-13.00F, 2.20F, 1.00F));
        leg_left.addOrReplaceChild("thigh_l",
                CubeListBuilder.create().texOffs(27, 204).mirror(true).addBox(-4.00F, -5.00F, -4.50F, 8.0F, 10.0F, 9.0F, deform),
                PartPose.offsetAndRotation(1.20F, 2.60F, -0.60F, 0.3400F, 0.1000F, -0.1200F));
        leg_left.addOrReplaceChild("thigh_plate_l",
                CubeListBuilder.create().texOffs(228, 204).mirror(true).addBox(-1.50F, -4.00F, -4.00F, 3.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-2.90F, 1.80F, 0.20F, 0.3800F, 0.1400F, -0.2400F));
        leg_left.addOrReplaceChild("knee_armor_l",
                CubeListBuilder.create().texOffs(157, 225).mirror(true).addBox(-3.50F, -3.00F, -2.50F, 7.0F, 6.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-0.40F, 6.20F, -3.40F, -0.2800F, 0.1000F, -0.0800F));

        PartDefinition shin_left = leg_left.addOrReplaceChild("shin_left",
                CubeListBuilder.create(),
                PartPose.offset(-0.50F, 8.50F, -1.50F));
        shin_left.addOrReplaceChild("shin_l",
                CubeListBuilder.create().texOffs(23, 225).mirror(true).addBox(-3.00F, -4.50F, -3.00F, 6.0F, 9.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-0.20F, 4.20F, 0.40F, -0.2400F, 0.0000F, -0.0600F));

        PartDefinition foot_left = shin_left.addOrReplaceChild("foot_left",
                CubeListBuilder.create(),
                PartPose.offset(-0.20F, 9.78F, -1.60F));
        foot_left.addOrReplaceChild("ankle_core_l",
                CubeListBuilder.create().texOffs(124, 225).mirror(true).addBox(-4.00F, -2.00F, -4.00F, 8.0F, 4.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.00F, 0.00F, 0.00F, 0.0000F, 0.0600F, 0.0000F));
        foot_left.addOrReplaceChild("toe_in_l",
                CubeListBuilder.create().texOffs(105, 190).mirror(true).addBox(-1.00F, -1.50F, -5.00F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(2.40F, 1.45F, -3.60F, 0.0500F, -0.3800F, 0.0000F));
        foot_left.addOrReplaceChild("toe_mid_l",
                CubeListBuilder.create().texOffs(52, 190).mirror(true).addBox(-1.50F, -1.50F, -5.50F, 3.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.00F, 1.45F, -4.00F, 0.0500F, 0.0400F, 0.0000F));
        foot_left.addOrReplaceChild("toe_out_l",
                CubeListBuilder.create().texOffs(122, 190).mirror(true).addBox(-1.00F, -1.50F, -5.00F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-2.20F, 1.45F, -3.40F, 0.0500F, 0.4200F, 0.0000F));

        PartDefinition tail_1 = pelvis.addOrReplaceChild("tail_1",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, 1.20F, 6.50F));
        tail_1.addOrReplaceChild("t1_body",
                CubeListBuilder.create().texOffs(89, 36).addBox(-6.00F, -4.50F, -4.00F, 12.0F, 9.0F, 15.0F, deform),
                PartPose.offsetAndRotation(0.00F, 0.20F, 2.50F, 0.0600F, 0.0000F, 0.0000F));
        tail_1.addOrReplaceChild("t1_fin",
                CubeListBuilder.create().texOffs(19, 146).addBox(-1.50F, -8.50F, -3.00F, 3.0F, 9.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.00F, -4.10F, 5.40F, -0.7800F, 0.0000F, 0.0000F));
        tail_1.addOrReplaceChild("t1_drape_r",
                CubeListBuilder.create().texOffs(180, 127).addBox(-1.50F, -3.00F, -5.00F, 3.0F, 6.0F, 10.0F, deform),
                PartPose.offsetAndRotation(5.70F, -0.40F, 5.40F, 0.1400F, 0.2400F, 0.5200F));
        tail_1.addOrReplaceChild("t1_drape_l",
                CubeListBuilder.create().texOffs(180, 127).mirror(true).addBox(-1.50F, -3.00F, -5.00F, 3.0F, 6.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-5.70F, -0.40F, 5.40F, 0.1400F, -0.2400F, -0.5200F));

        PartDefinition tail_2 = tail_1.addOrReplaceChild("tail_2",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, -0.35F, 12.20F));
        tail_2.addOrReplaceChild("t2_body",
                CubeListBuilder.create().texOffs(0, 85).addBox(-4.50F, -3.50F, -3.50F, 9.0F, 7.0F, 14.0F, deform),
                PartPose.offsetAndRotation(0.00F, 0.00F, 2.50F, 0.0800F, 0.0000F, 0.0000F));
        tail_2.addOrReplaceChild("t2_fin",
                CubeListBuilder.create().texOffs(139, 163).addBox(-1.50F, -7.00F, -2.50F, 3.0F, 8.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.00F, -3.40F, 5.20F, -0.8200F, 0.0000F, 0.0000F));
        tail_2.addOrReplaceChild("t2_drape_r",
                CubeListBuilder.create().texOffs(147, 146).addBox(-1.50F, -2.50F, -4.50F, 3.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(4.30F, -0.50F, 5.00F, 0.1200F, 0.2400F, 0.5400F));
        tail_2.addOrReplaceChild("t2_drape_l",
                CubeListBuilder.create().texOffs(147, 146).mirror(true).addBox(-1.50F, -2.50F, -4.50F, 3.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-4.30F, -0.50F, 5.00F, 0.1200F, -0.2400F, -0.5400F));

        PartDefinition tail_3 = tail_2.addOrReplaceChild("tail_3",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, -0.75F, 11.40F));
        tail_3.addOrReplaceChild("t3_body",
                CubeListBuilder.create().texOffs(55, 107).addBox(-3.50F, -3.00F, -3.50F, 7.0F, 6.0F, 13.0F, deform),
                PartPose.offsetAndRotation(0.00F, 0.00F, 2.50F, 0.1200F, 0.0000F, 0.0000F));
        tail_3.addOrReplaceChild("t3_fin",
                CubeListBuilder.create().texOffs(88, 225).addBox(-1.50F, -6.50F, -2.50F, 3.0F, 7.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.00F, -3.20F, 4.80F, -0.8400F, 0.0000F, 0.0000F));

        PartDefinition tail_4 = tail_3.addOrReplaceChild("tail_4",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, -1.05F, 10.60F));
        tail_4.addOrReplaceChild("t4_shaft",
                CubeListBuilder.create().texOffs(147, 127).addBox(-3.00F, -3.00F, -3.00F, 6.0F, 6.0F, 10.0F, deform),
                PartPose.offsetAndRotation(0.00F, 0.00F, 2.50F, 0.1600F, 0.0000F, 0.0000F));
        tail_4.addOrReplaceChild("t4_cheek_r",
                CubeListBuilder.create().texOffs(96, 177).addBox(-1.50F, -2.00F, -2.50F, 3.0F, 4.0F, 6.0F, deform),
                PartPose.offsetAndRotation(3.00F, -0.55F, 5.80F, 0.1800F, 0.2400F, 0.1500F));
        tail_4.addOrReplaceChild("t4_cheek_l",
                CubeListBuilder.create().texOffs(96, 177).mirror(true).addBox(-1.50F, -2.00F, -2.50F, 3.0F, 4.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-3.00F, -0.55F, 5.80F, 0.1800F, -0.2400F, -0.1500F));
        tail_4.addOrReplaceChild("t4_cheek_u",
                CubeListBuilder.create().texOffs(116, 177).addBox(-2.00F, -1.50F, -2.50F, 4.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.00F, -3.20F, 5.40F, 0.3400F, 0.0000F, 0.0000F));
        tail_4.addOrReplaceChild("t4_pinecone",
                CubeListBuilder.create().texOffs(100, 240).addBox(-3.00F, -3.00F, -4.00F, 6.0F, 6.0F, 10.0F, deform),
                PartPose.offsetAndRotation(0.00F, -1.85F, 13.80F, 0.1600F, 0.0000F, 0.7854F));
        tail_4.addOrReplaceChild("t4_pinecone_tip",
                CubeListBuilder.create().texOffs(134, 240).addBox(-2.00F, -2.00F, -2.00F, 4.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.00F, -2.72F, 19.30F, 0.1600F, 0.0000F, 0.7854F));
        tail_4.addOrReplaceChild("t4_petal_u_b",
                CubeListBuilder.create().texOffs(105, 225).addBox(-3.00F, -9.00F, -1.00F, 6.0F, 10.0F, 2.0F, deform),
                PartPose.offsetAndRotation(0.00F, -3.15F, 8.70F, -0.8200F, 0.0000F, 0.0000F));
        tail_4.addOrReplaceChild("t4_petal_u_t",
                CubeListBuilder.create().texOffs(208, 225).addBox(-1.50F, -13.50F, -1.00F, 3.0F, 6.0F, 2.0F, deform),
                PartPose.offsetAndRotation(0.00F, -3.15F, 8.70F, -0.8200F, 0.0000F, 0.0000F));
        tail_4.addOrReplaceChild("t4_petal_ul_r_b",
                CubeListBuilder.create().texOffs(105, 225).addBox(-3.00F, -9.00F, -1.00F, 6.0F, 10.0F, 2.0F, deform),
                PartPose.offsetAndRotation(1.85F, -2.10F, 8.85F, -0.8200F, 0.0000F, 1.0472F));
        tail_4.addOrReplaceChild("t4_petal_ul_r_t",
                CubeListBuilder.create().texOffs(208, 225).addBox(-1.50F, -13.50F, -1.00F, 3.0F, 6.0F, 2.0F, deform),
                PartPose.offsetAndRotation(1.85F, -2.10F, 8.85F, -0.8200F, 0.0000F, 1.0472F));
        tail_4.addOrReplaceChild("t4_petal_dl_r_b",
                CubeListBuilder.create().texOffs(105, 225).addBox(-3.00F, -9.00F, -1.00F, 6.0F, 10.0F, 2.0F, deform),
                PartPose.offsetAndRotation(1.85F, -0.00F, 9.15F, -0.8200F, 0.0000F, 2.0944F));
        tail_4.addOrReplaceChild("t4_petal_dl_r_t",
                CubeListBuilder.create().texOffs(208, 225).addBox(-1.50F, -13.50F, -1.00F, 3.0F, 6.0F, 2.0F, deform),
                PartPose.offsetAndRotation(1.85F, -0.00F, 9.15F, -0.8200F, 0.0000F, 2.0944F));
        tail_4.addOrReplaceChild("t4_petal_d_b",
                CubeListBuilder.create().texOffs(105, 225).addBox(-3.00F, -9.00F, -1.00F, 6.0F, 10.0F, 2.0F, deform),
                PartPose.offsetAndRotation(0.00F, 1.05F, 9.35F, -0.8200F, 0.0000F, 3.1416F));
        tail_4.addOrReplaceChild("t4_petal_d_t",
                CubeListBuilder.create().texOffs(208, 225).addBox(-1.50F, -13.50F, -1.00F, 3.0F, 6.0F, 2.0F, deform),
                PartPose.offsetAndRotation(0.00F, 1.05F, 9.35F, -0.8200F, 0.0000F, 3.1416F));
        tail_4.addOrReplaceChild("t4_petal_dl_l_b",
                CubeListBuilder.create().texOffs(105, 225).mirror(true).addBox(-3.00F, -9.00F, -1.00F, 6.0F, 10.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-1.85F, -0.00F, 9.15F, -0.8200F, 0.0000F, -2.0944F));
        tail_4.addOrReplaceChild("t4_petal_dl_l_t",
                CubeListBuilder.create().texOffs(208, 225).mirror(true).addBox(-1.50F, -13.50F, -1.00F, 3.0F, 6.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-1.85F, -0.00F, 9.15F, -0.8200F, 0.0000F, -2.0944F));
        tail_4.addOrReplaceChild("t4_petal_ul_l_b",
                CubeListBuilder.create().texOffs(105, 225).mirror(true).addBox(-3.00F, -9.00F, -1.00F, 6.0F, 10.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-1.85F, -2.10F, 8.85F, -0.8200F, 0.0000F, -1.0472F));
        tail_4.addOrReplaceChild("t4_petal_ul_l_t",
                CubeListBuilder.create().texOffs(208, 225).mirror(true).addBox(-1.50F, -13.50F, -1.00F, 3.0F, 6.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-1.85F, -2.10F, 8.85F, -0.8200F, 0.0000F, -1.0472F));

        PartDefinition fx_anchor = body.addOrReplaceChild("fx_anchor",
                CubeListBuilder.create(),
                PartPose.offset(0.00F, -11.50F, -39.00F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
