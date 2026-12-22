// v4 High-Detail Sculpted Full-Block PrimoGeovishapModel (142 cubes, 19 bones, 512x512 1:1 Box-UV)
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
            "root", "body", "torso", "neck", "head", "jaw",
            "arm_left", "forearm_left", "arm_right", "forearm_right",
            "leg_left", "shin_left", "leg_right", "shin_right",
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

    public ModelPart getBone(String name) { return bones.get(name); }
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
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.115F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partDef = mesh.getRoot();
        CubeDeformation deform = inflate == 0.0F ? CubeDeformation.NONE : new CubeDeformation(inflate);

        PartDefinition root = partDef.addOrReplaceChild("root",
                CubeListBuilder.create()
                , PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                , PartPose.offset(0.0F, -23.0F, 0.0F));

        PartDefinition torso = body.addOrReplaceChild("torso",
                CubeListBuilder.create()
                , PartPose.offset(0.0F, 0.0F, 0.0F));
        torso.addOrReplaceChild("chest_upper",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-13.5F, -9.0F, -11.0F, 27.0F, 18.0F, 22.0F, deform),
                PartPose.offsetAndRotation(0.0F, -6.2F, -7.2F, 0.42F, 0.0F, 0.0F));
        torso.addOrReplaceChild("pelvis_low",
                CubeListBuilder.create()
                        .texOffs(196, 0).addBox(-11.0F, -7.0F, -9.0F, 22.0F, 14.0F, 18.0F, deform),
                PartPose.offsetAndRotation(0.0F, 1.8F, 9.0F, 0.34F, 0.0F, 0.0F));
        torso.addOrReplaceChild("chest_armor",
                CubeListBuilder.create()
                        .texOffs(67, 66).addBox(-11.5F, -6.0F, -4.0F, 23.0F, 12.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.5F, -14.8F, 0.24F, 0.0F, 0.0F));
        torso.addOrReplaceChild("belly_core",
                CubeListBuilder.create()
                        .texOffs(99, 0).addBox(-9.5F, -3.5F, -14.0F, 19.0F, 7.0F, 29.0F, deform),
                PartPose.offsetAndRotation(0.0F, 3.6F, -0.5F, 0.4F, 0.0F, 0.0F));
        torso.addOrReplaceChild("hump_front",
                CubeListBuilder.create()
                        .texOffs(277, 0).addBox(-14.0F, -4.5F, -8.5F, 28.0F, 9.0F, 17.0F, deform),
                PartPose.offsetAndRotation(0.0F, -15.8F, -8.5F, 0.46F, 0.0F, 0.0F));
        torso.addOrReplaceChild("hump_mid",
                CubeListBuilder.create()
                        .texOffs(45, 41).addBox(-12.5F, -4.0F, -7.5F, 25.0F, 8.0F, 15.0F, deform),
                PartPose.offsetAndRotation(0.0F, -10.8F, 2.5F, 0.56F, 0.0F, 0.0F));
        torso.addOrReplaceChild("hump_rear",
                CubeListBuilder.create()
                        .texOffs(0, 66).addBox(-10.0F, -3.5F, -6.5F, 20.0F, 7.0F, 13.0F, deform),
                PartPose.offsetAndRotation(0.0F, -4.2F, 12.2F, 0.64F, 0.0F, 0.0F));
        torso.addOrReplaceChild("shld_cowl_r",
                CubeListBuilder.create()
                        .texOffs(126, 41).addBox(-5.5F, -4.5F, -7.0F, 11.0F, 9.0F, 14.0F, deform),
                PartPose.offsetAndRotation(13.0F, -12.8F, -10.0F, 0.34F, 0.14F, 0.3F));
        torso.addOrReplaceChild("shld_trim_r",
                CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-4.0F, -3.0F, -5.5F, 8.0F, 6.0F, 11.0F, deform),
                PartPose.offsetAndRotation(14.2F, -15.4F, -9.0F, 0.14F, 0.16F, 0.42F));
        torso.addOrReplaceChild("flank_rib_r1",
                CubeListBuilder.create()
                        .texOffs(302, 66).addBox(-3.0F, -3.5F, -5.5F, 6.0F, 7.0F, 11.0F, deform),
                PartPose.offsetAndRotation(12.4F, -6.5F, 0.0F, 0.46F, 0.1F, 0.26F));
        torso.addOrReplaceChild("flank_rib_r2",
                CubeListBuilder.create()
                        .texOffs(479, 87).addBox(-3.0F, -3.0F, -4.5F, 6.0F, 6.0F, 9.0F, deform),
                PartPose.offsetAndRotation(10.8F, -1.2F, 8.8F, 0.52F, 0.08F, 0.22F));
        torso.addOrReplaceChild("shld_cowl_l",
                CubeListBuilder.create()
                        .texOffs(126, 41).addBox(-5.5F, -4.5F, -7.0F, 11.0F, 9.0F, 14.0F, deform),
                PartPose.offsetAndRotation(-13.0F, -12.8F, -10.0F, 0.34F, -0.14F, -0.3F));
        torso.addOrReplaceChild("shld_trim_l",
                CubeListBuilder.create()
                        .texOffs(0, 87).addBox(-4.0F, -3.0F, -5.5F, 8.0F, 6.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-14.2F, -15.4F, -9.0F, 0.14F, -0.16F, -0.42F));
        torso.addOrReplaceChild("flank_rib_l1",
                CubeListBuilder.create()
                        .texOffs(302, 66).addBox(-3.0F, -3.5F, -5.5F, 6.0F, 7.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-12.4F, -6.5F, 0.0F, 0.46F, -0.1F, -0.26F));
        torso.addOrReplaceChild("flank_rib_l2",
                CubeListBuilder.create()
                        .texOffs(479, 87).addBox(-3.0F, -3.0F, -4.5F, 6.0F, 6.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-10.8F, -1.2F, 8.8F, 0.52F, -0.08F, -0.22F));
        torso.addOrReplaceChild("fin_c0_b",
                CubeListBuilder.create()
                        .texOffs(31, 105).addBox(-3.0F, -5.85F, -4.0F, 6.0F, 7.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.0F, -18.2F, -10.5F, -0.24F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c0_m",
                CubeListBuilder.create()
                        .texOffs(249, 121).addBox(-2.0F, -10.4F, -3.0F, 4.0F, 5.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.0F, -18.2F, -10.5F, -0.24F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c0_t",
                CubeListBuilder.create()
                        .texOffs(36, 134).addBox(-1.5F, -13.52F, -2.0F, 3.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.0F, -18.2F, -10.5F, -0.24F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c1_b",
                CubeListBuilder.create()
                        .texOffs(337, 66).addBox(-3.0F, -7.65F, -4.5F, 6.0F, 9.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.0F, -16.8F, -1.8F, -0.44F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c1_m",
                CubeListBuilder.create()
                        .texOffs(282, 105).addBox(-2.0F, -13.6F, -3.5F, 4.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, -16.8F, -1.8F, -0.44F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c1_t",
                CubeListBuilder.create()
                        .texOffs(419, 121).addBox(-1.5F, -17.68F, -2.5F, 3.0F, 5.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.0F, -16.8F, -1.8F, -0.44F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c2_b",
                CubeListBuilder.create()
                        .texOffs(294, 87).addBox(-2.5F, -6.75F, -4.0F, 5.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.0F, -11.5F, 6.2F, -0.62F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c2_m",
                CubeListBuilder.create()
                        .texOffs(149, 121).addBox(-1.5F, -12.0F, -3.0F, 3.0F, 6.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.0F, -11.5F, 6.2F, -0.62F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c2_t",
                CubeListBuilder.create()
                        .texOffs(51, 134).addBox(-1.0F, -15.6F, -2.0F, 2.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.0F, -11.5F, 6.2F, -0.62F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c3_b",
                CubeListBuilder.create()
                        .texOffs(232, 105).addBox(-2.5F, -5.4F, -3.5F, 5.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, -5.4F, 13.5F, -0.82F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c3_m",
                CubeListBuilder.create()
                        .texOffs(436, 121).addBox(-1.5F, -9.6F, -2.5F, 3.0F, 5.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.0F, -5.4F, 13.5F, -0.82F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c3_t",
                CubeListBuilder.create()
                        .texOffs(92, 134).addBox(-1.0F, -12.48F, -1.5F, 2.0F, 4.0F, 3.0F, deform),
                PartPose.offsetAndRotation(0.0F, -5.4F, 13.5F, -0.82F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_r1_b",
                CubeListBuilder.create()
                        .texOffs(294, 87).addBox(-2.5F, -6.3F, -4.0F, 5.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(8.5F, -16.2F, -5.8F, -0.36F, 0.24F, 0.46F));
        torso.addOrReplaceChild("fin_r1_m",
                CubeListBuilder.create()
                        .texOffs(149, 121).addBox(-1.5F, -11.2F, -3.0F, 3.0F, 6.0F, 6.0F, deform),
                PartPose.offsetAndRotation(8.5F, -16.2F, -5.8F, -0.36F, 0.24F, 0.46F));
        torso.addOrReplaceChild("fin_r1_t",
                CubeListBuilder.create()
                        .texOffs(51, 134).addBox(-1.0F, -14.56F, -2.0F, 2.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(8.5F, -16.2F, -5.8F, -0.36F, 0.24F, 0.46F));
        torso.addOrReplaceChild("fin_r2_b",
                CubeListBuilder.create()
                        .texOffs(294, 87).addBox(-2.5F, -6.3F, -4.0F, 5.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(8.2F, -10.6F, 3.8F, -0.58F, 0.26F, 0.52F));
        torso.addOrReplaceChild("fin_r2_m",
                CubeListBuilder.create()
                        .texOffs(149, 121).addBox(-1.5F, -11.2F, -3.0F, 3.0F, 6.0F, 6.0F, deform),
                PartPose.offsetAndRotation(8.2F, -10.6F, 3.8F, -0.58F, 0.26F, 0.52F));
        torso.addOrReplaceChild("fin_r2_t",
                CubeListBuilder.create()
                        .texOffs(51, 134).addBox(-1.0F, -14.56F, -2.0F, 2.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(8.2F, -10.6F, 3.8F, -0.58F, 0.26F, 0.52F));
        torso.addOrReplaceChild("fin_l1_b",
                CubeListBuilder.create()
                        .texOffs(294, 87).addBox(-2.5F, -6.3F, -4.0F, 5.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-8.5F, -16.2F, -5.8F, -0.36F, -0.24F, -0.46F));
        torso.addOrReplaceChild("fin_l1_m",
                CubeListBuilder.create()
                        .texOffs(149, 121).addBox(-1.5F, -11.2F, -3.0F, 3.0F, 6.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-8.5F, -16.2F, -5.8F, -0.36F, -0.24F, -0.46F));
        torso.addOrReplaceChild("fin_l1_t",
                CubeListBuilder.create()
                        .texOffs(51, 134).addBox(-1.0F, -14.56F, -2.0F, 2.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-8.5F, -16.2F, -5.8F, -0.36F, -0.24F, -0.46F));
        torso.addOrReplaceChild("fin_l2_b",
                CubeListBuilder.create()
                        .texOffs(294, 87).addBox(-2.5F, -6.3F, -4.0F, 5.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-8.2F, -10.6F, 3.8F, -0.58F, -0.26F, -0.52F));
        torso.addOrReplaceChild("fin_l2_m",
                CubeListBuilder.create()
                        .texOffs(149, 121).addBox(-1.5F, -11.2F, -3.0F, 3.0F, 6.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-8.2F, -10.6F, 3.8F, -0.58F, -0.26F, -0.52F));
        torso.addOrReplaceChild("fin_l2_t",
                CubeListBuilder.create()
                        .texOffs(51, 134).addBox(-1.0F, -14.56F, -2.0F, 2.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-8.2F, -10.6F, 3.8F, -0.58F, -0.26F, -0.52F));

        PartDefinition neck = torso.addOrReplaceChild("neck",
                CubeListBuilder.create()
                , PartPose.offset(0.0F, -11.5F, -14.5F));
        neck.addOrReplaceChild("neck_mass",
                CubeListBuilder.create()
                        .texOffs(368, 0).addBox(-8.5F, -6.5F, -6.5F, 17.0F, 13.0F, 13.0F, deform),
                PartPose.offsetAndRotation(0.0F, -0.5F, -1.5F, -0.14F, 0.0F, 0.0F));
        neck.addOrReplaceChild("neck_throat",
                CubeListBuilder.create()
                        .texOffs(140, 87).addBox(-6.5F, -2.5F, -5.5F, 13.0F, 5.0F, 11.0F, deform),
                PartPose.offsetAndRotation(0.0F, 4.8F, -2.5F, -0.1F, 0.0F, 0.0F));
        neck.addOrReplaceChild("neck_ruff",
                CubeListBuilder.create()
                        .texOffs(192, 66).addBox(-9.5F, -3.5F, -5.5F, 19.0F, 7.0F, 11.0F, deform),
                PartPose.offsetAndRotation(0.0F, -6.2F, -1.0F, 0.24F, 0.0F, 0.0F));
        neck.addOrReplaceChild("neck_crest",
                CubeListBuilder.create()
                        .texOffs(321, 87).addBox(-6.0F, -3.0F, -4.5F, 12.0F, 6.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.0F, -7.2F, 2.5F, 0.34F, 0.0F, 0.0F));

        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(259, 41).addBox(-6.5F, -5.5F, -8.5F, 13.0F, 10.0F, 12.0F, deform)
                , PartPose.offset(0.0F, -3.0F, -7.5F));
        head.addOrReplaceChild("eye_r",
                CubeListBuilder.create()
                        .texOffs(185, 134).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F, deform),
                PartPose.offsetAndRotation(4.4F, -1.2F, -8.9F, 0.12F, 0.28F, -0.26F));
        head.addOrReplaceChild("eye_l",
                CubeListBuilder.create()
                        .texOffs(185, 134).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-4.4F, -1.2F, -8.9F, 0.12F, -0.28F, 0.26F));
        head.addOrReplaceChild("snout_upper",
                CubeListBuilder.create()
                        .texOffs(305, 105).addBox(-4.5F, -2.5F, -6.5F, 9.0F, 5.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.2F, -7.2F, 0.14F, 0.0F, 0.0F));
        head.addOrReplaceChild("snout_mid",
                CubeListBuilder.create()
                        .texOffs(199, 121).addBox(-3.0F, -2.0F, -5.5F, 6.0F, 4.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.9F, -11.4F, 0.24F, 0.0F, 0.0F));
        head.addOrReplaceChild("snout_tip",
                CubeListBuilder.create()
                        .texOffs(17, 134).addBox(-2.0F, -1.5F, -4.0F, 4.0F, 3.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.0F, 1.8F, -14.8F, 0.42F, 0.0F, 0.0F));
        head.addOrReplaceChild("forehead_v",
                CubeListBuilder.create()
                        .texOffs(375, 105).addBox(-2.5F, -3.0F, -4.5F, 5.0F, 5.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.2F, -6.8F, 0.48F, 0.0F, 0.0F));
        head.addOrReplaceChild("forehead_pt",
                CubeListBuilder.create()
                        .texOffs(474, 121).addBox(-1.5F, -2.0F, -3.5F, 3.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.0F, -1.5F, -10.0F, 0.4F, 0.0F, 0.0F));
        head.addOrReplaceChild("brow_scowl_r",
                CubeListBuilder.create()
                        .texOffs(402, 105).addBox(-1.5F, -1.5F, -4.5F, 3.0F, 3.0F, 10.0F, deform),
                PartPose.offsetAndRotation(4.2F, -3.2F, -5.6F, 0.28F, 0.24F, -0.34F));
        head.addOrReplaceChild("brow_horn_r",
                CubeListBuilder.create()
                        .texOffs(0, 105).addBox(-2.0F, -2.0F, -4.5F, 4.0F, 4.0F, 11.0F, deform),
                PartPose.offsetAndRotation(5.0F, -5.0F, -3.6F, 0.4F, 0.34F, 0.28F));
        head.addOrReplaceChild("mane_side_r",
                CubeListBuilder.create()
                        .texOffs(165, 66).addBox(-2.5F, -6.0F, -4.0F, 5.0F, 11.0F, 8.0F, deform),
                PartPose.offsetAndRotation(6.6F, -2.0F, 0.8F, -0.32F, 0.28F, 0.52F));
        head.addOrReplaceChild("mane_cheek_r",
                CubeListBuilder.create()
                        .texOffs(89, 105).addBox(-2.0F, -4.5F, -3.5F, 4.0F, 8.0F, 7.0F, deform),
                PartPose.offsetAndRotation(6.4F, 1.8F, -1.8F, -0.14F, 0.22F, 1.05F));
        head.addOrReplaceChild("jaw_hinge_r",
                CubeListBuilder.create()
                        .texOffs(291, 121).addBox(-1.5F, -2.5F, -3.0F, 3.0F, 5.0F, 6.0F, deform),
                PartPose.offsetAndRotation(5.2F, 2.2F, -4.8F, 0.2F, 0.18F, 0.2F));
        head.addOrReplaceChild("fang_f_r",
                CubeListBuilder.create()
                        .texOffs(140, 134).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 3.0F, 2.0F, deform),
                PartPose.offsetAndRotation(2.2F, 2.8F, -13.6F, 0.18F, 0.0F, 0.0F));
        head.addOrReplaceChild("fang_b_r",
                CubeListBuilder.create()
                        .texOffs(167, 134).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, deform),
                PartPose.offsetAndRotation(3.4F, 2.4F, -10.2F, 0.12F, 0.0F, 0.0F));
        head.addOrReplaceChild("brow_scowl_l",
                CubeListBuilder.create()
                        .texOffs(402, 105).addBox(-1.5F, -1.5F, -4.5F, 3.0F, 3.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-4.2F, -3.2F, -5.6F, 0.28F, -0.24F, 0.34F));
        head.addOrReplaceChild("brow_horn_l",
                CubeListBuilder.create()
                        .texOffs(0, 105).addBox(-2.0F, -2.0F, -4.5F, 4.0F, 4.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-5.0F, -5.0F, -3.6F, 0.4F, -0.34F, -0.28F));
        head.addOrReplaceChild("mane_side_l",
                CubeListBuilder.create()
                        .texOffs(165, 66).addBox(-2.5F, -6.0F, -4.0F, 5.0F, 11.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-6.6F, -2.0F, 0.8F, -0.32F, -0.28F, -0.52F));
        head.addOrReplaceChild("mane_cheek_l",
                CubeListBuilder.create()
                        .texOffs(89, 105).addBox(-2.0F, -4.5F, -3.5F, 4.0F, 8.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-6.4F, 1.8F, -1.8F, -0.14F, -0.22F, -1.05F));
        head.addOrReplaceChild("jaw_hinge_l",
                CubeListBuilder.create()
                        .texOffs(291, 121).addBox(-1.5F, -2.5F, -3.0F, 3.0F, 5.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-5.2F, 2.2F, -4.8F, 0.2F, -0.18F, -0.2F));
        head.addOrReplaceChild("fang_f_l",
                CubeListBuilder.create()
                        .texOffs(140, 134).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 3.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-2.2F, 2.8F, -13.6F, 0.18F, 0.0F, 0.0F));
        head.addOrReplaceChild("fang_b_l",
                CubeListBuilder.create()
                        .texOffs(167, 134).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-3.4F, 2.4F, -10.2F, 0.12F, 0.0F, 0.0F));
        head.addOrReplaceChild("mane_crown_b",
                CubeListBuilder.create()
                        .texOffs(429, 105).addBox(-3.0F, -4.95F, -3.5F, 6.0F, 6.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, -5.2F, -0.5F, -0.44F, 0.0F, 0.0F));
        head.addOrReplaceChild("mane_crown_m",
                CubeListBuilder.create()
                        .texOffs(381, 121).addBox(-2.0F, -8.8F, -2.5F, 4.0F, 5.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.0F, -5.2F, -0.5F, -0.44F, 0.0F, 0.0F));
        head.addOrReplaceChild("mane_crown_t",
                CubeListBuilder.create()
                        .texOffs(114, 134).addBox(-1.5F, -11.44F, -1.5F, 3.0F, 3.0F, 3.0F, deform),
                PartPose.offsetAndRotation(0.0F, -5.2F, -0.5F, -0.44F, 0.0F, 0.0F));

        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(364, 87).addBox(-4.0F, -1.0F, -12.0F, 8.0F, 3.0F, 12.0F, deform)
                , PartPose.offset(0.0F, 4.0F, -1.0F));
        jaw.addOrReplaceChild("maw_tongue",
                CubeListBuilder.create()
                        .texOffs(35, 121).addBox(-3.0F, -1.5F, -9.5F, 6.0F, 2.0F, 10.0F, deform),
                PartPose.offsetAndRotation(0.0F, -0.6F, -1.5F, 0.04F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("chin_armor",
                CubeListBuilder.create()
                        .texOffs(168, 121).addBox(-3.5F, -1.5F, -4.5F, 7.0F, 3.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.0F, 1.4F, -8.6F, 0.18F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("chin_prow",
                CubeListBuilder.create()
                        .texOffs(453, 121).addBox(-2.0F, -1.5F, -4.0F, 4.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.0F, 1.6F, -13.2F, -0.22F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("chin_point",
                CubeListBuilder.create()
                        .texOffs(127, 134).addBox(-1.0F, -1.0F, -2.5F, 2.0F, 2.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.0F, 1.0F, -16.0F, -0.34F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("lfang_r",
                CubeListBuilder.create()
                        .texOffs(167, 134).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 2.0F, 2.0F, deform),
                PartPose.offsetAndRotation(2.4F, -0.8F, -12.6F, -0.18F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("lfang_l",
                CubeListBuilder.create()
                        .texOffs(167, 134).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 2.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-2.4F, -0.8F, -12.6F, -0.18F, 0.0F, 0.0F));

        PartDefinition arm_left = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                , PartPose.offset(-14.5F, -6.5F, -11.0F));
        arm_left.addOrReplaceChild("deltoid_left",
                CubeListBuilder.create()
                        .texOffs(177, 41).addBox(-5.5F, -5.5F, -5.5F, 11.0F, 12.0F, 11.0F, deform),
                PartPose.offsetAndRotation(0.6F, 1.5F, 0.5F, -0.1F, 0.0F, -0.14F));
        arm_left.addOrReplaceChild("deltoid_cap_left",
                CubeListBuilder.create()
                        .texOffs(112, 105).addBox(-4.5F, -2.5F, -4.5F, 9.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-1.8F, -2.2F, 0.5F, 0.06F, 0.0F, -0.24F));
        arm_left.addOrReplaceChild("bicep_left",
                CubeListBuilder.create()
                        .texOffs(222, 41).addBox(-4.5F, -7.0F, -4.5F, 9.0F, 14.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-1.4F, 8.0F, 0.2F, -0.12F, 0.0F, -0.1F));
        arm_left.addOrReplaceChild("arm_band_left",
                CubeListBuilder.create()
                        .texOffs(405, 87).addBox(-5.0F, -2.5F, -5.0F, 10.0F, 5.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-1.8F, 5.8F, 0.2F, -0.1F, 0.0F, -0.12F));
        arm_left.addOrReplaceChild("elbow_guard_left",
                CubeListBuilder.create()
                        .texOffs(68, 121).addBox(-4.0F, -2.5F, -3.5F, 8.0F, 5.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-1.2F, 11.4F, 2.2F, -0.34F, 0.0F, -0.1F));
        arm_left.addOrReplaceChild("elbow_fin_left_b",
                CubeListBuilder.create()
                        .texOffs(310, 121).addBox(-2.0F, -4.5F, -2.5F, 4.0F, 6.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-4.6F, 9.6F, 2.5F, -0.56F, -0.22F, -0.44F));
        arm_left.addOrReplaceChild("elbow_fin_left_m",
                CubeListBuilder.create()
                        .texOffs(103, 134).addBox(-1.0F, -8.0F, -1.5F, 2.0F, 4.0F, 3.0F, deform),
                PartPose.offsetAndRotation(-4.6F, 9.6F, 2.5F, -0.56F, -0.22F, -0.44F));
        arm_left.addOrReplaceChild("elbow_fin_left_t",
                CubeListBuilder.create()
                        .texOffs(149, 134).addBox(-1.0F, -10.4F, -1.0F, 2.0F, 3.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-4.6F, 9.6F, 2.5F, -0.56F, -0.22F, -0.44F));

        PartDefinition forearm_left = arm_left.addOrReplaceChild("forearm_left",
                CubeListBuilder.create()
                , PartPose.offset(-2.5F, 13.2F, -1.0F));
        forearm_left.addOrReplaceChild("vambrace_left",
                CubeListBuilder.create()
                        .texOffs(0, 41).addBox(-5.5F, -6.5F, -5.5F, 11.0F, 13.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-0.6F, 3.5F, -1.2F, 0.14F, 0.06F, -0.08F));
        forearm_left.addOrReplaceChild("cuff_left",
                CubeListBuilder.create()
                        .texOffs(405, 87).addBox(-5.0F, -2.5F, -5.0F, 10.0F, 5.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-0.6F, 9.6F, -2.6F, 0.1F, 0.0F, -0.04F));
        forearm_left.addOrReplaceChild("palm_left",
                CubeListBuilder.create()
                        .texOffs(411, 66).addBox(-5.0F, -3.5F, -5.0F, 10.0F, 7.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-0.6F, 12.6F, -4.0F, 0.16F, 0.08F, -0.06F));
        forearm_left.addOrReplaceChild("knuckle_cap_left",
                CubeListBuilder.create()
                        .texOffs(329, 121).addBox(-4.5F, -2.0F, -3.0F, 9.0F, 4.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-0.6F, 10.6F, -6.4F, 0.42F, 0.06F, 0.0F));
        forearm_left.addOrReplaceChild("claw_in_left",
                CubeListBuilder.create()
                        .texOffs(270, 121).addBox(-1.0F, -1.5F, -6.5F, 2.0F, 3.0F, 8.0F, deform),
                PartPose.offsetAndRotation(3.0F, 13.4F, -7.0F, 0.48F, -0.26F, 0.0F));
        forearm_left.addOrReplaceChild("claw_mid_left",
                CubeListBuilder.create()
                        .texOffs(456, 105).addBox(-1.5F, -2.0F, -7.5F, 3.0F, 4.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-0.4F, 13.2F, -7.6F, 0.5F, 0.04F, 0.0F));
        forearm_left.addOrReplaceChild("claw_out_left",
                CubeListBuilder.create()
                        .texOffs(270, 121).addBox(-1.0F, -1.5F, -6.5F, 2.0F, 3.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-3.4F, 13.4F, -6.8F, 0.48F, 0.3F, 0.0F));
        forearm_left.addOrReplaceChild("thumb_base_left",
                CubeListBuilder.create()
                        .texOffs(493, 121).addBox(-2.0F, -2.0F, -2.5F, 4.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(4.4F, 12.6F, -3.8F, 0.28F, -1.1F, -0.2F));
        forearm_left.addOrReplaceChild("thumb_claw_left",
                CubeListBuilder.create()
                        .texOffs(400, 121).addBox(-1.0F, -1.5F, -5.5F, 2.0F, 3.0F, 7.0F, deform),
                PartPose.offsetAndRotation(5.8F, 13.8F, -4.2F, 0.56F, -1.15F, -0.15F));
        forearm_left.addOrReplaceChild("spur_base_left",
                CubeListBuilder.create()
                        .texOffs(493, 121).addBox(-2.0F, -2.0F, -2.5F, 4.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-4.6F, 12.2F, -0.8F, -0.22F, 1.15F, 0.2F));
        forearm_left.addOrReplaceChild("spur_claw_left",
                CubeListBuilder.create()
                        .texOffs(400, 121).addBox(-1.0F, -1.5F, -5.5F, 2.0F, 3.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-5.8F, 13.4F, -0.2F, -0.44F, 1.25F, 0.15F));

        PartDefinition arm_right = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                , PartPose.offset(14.5F, -6.5F, -11.0F));
        arm_right.addOrReplaceChild("deltoid_right",
                CubeListBuilder.create()
                        .texOffs(177, 41).addBox(-5.5F, -5.5F, -5.5F, 11.0F, 12.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-0.6F, 1.5F, 0.5F, -0.1F, 0.0F, 0.14F));
        arm_right.addOrReplaceChild("deltoid_cap_right",
                CubeListBuilder.create()
                        .texOffs(112, 105).addBox(-4.5F, -2.5F, -4.5F, 9.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(1.8F, -2.2F, 0.5F, 0.06F, 0.0F, 0.24F));
        arm_right.addOrReplaceChild("bicep_right",
                CubeListBuilder.create()
                        .texOffs(222, 41).addBox(-4.5F, -7.0F, -4.5F, 9.0F, 14.0F, 9.0F, deform),
                PartPose.offsetAndRotation(1.4F, 8.0F, 0.2F, -0.12F, 0.0F, 0.1F));
        arm_right.addOrReplaceChild("arm_band_right",
                CubeListBuilder.create()
                        .texOffs(405, 87).addBox(-5.0F, -2.5F, -5.0F, 10.0F, 5.0F, 10.0F, deform),
                PartPose.offsetAndRotation(1.8F, 5.8F, 0.2F, -0.1F, 0.0F, 0.12F));
        arm_right.addOrReplaceChild("elbow_guard_right",
                CubeListBuilder.create()
                        .texOffs(68, 121).addBox(-4.0F, -2.5F, -3.5F, 8.0F, 5.0F, 7.0F, deform),
                PartPose.offsetAndRotation(1.2F, 11.4F, 2.2F, -0.34F, 0.0F, 0.1F));
        arm_right.addOrReplaceChild("elbow_fin_right_b",
                CubeListBuilder.create()
                        .texOffs(310, 121).addBox(-2.0F, -4.5F, -2.5F, 4.0F, 6.0F, 5.0F, deform),
                PartPose.offsetAndRotation(4.6F, 9.6F, 2.5F, -0.56F, 0.22F, 0.44F));
        arm_right.addOrReplaceChild("elbow_fin_right_m",
                CubeListBuilder.create()
                        .texOffs(103, 134).addBox(-1.0F, -8.0F, -1.5F, 2.0F, 4.0F, 3.0F, deform),
                PartPose.offsetAndRotation(4.6F, 9.6F, 2.5F, -0.56F, 0.22F, 0.44F));
        arm_right.addOrReplaceChild("elbow_fin_right_t",
                CubeListBuilder.create()
                        .texOffs(149, 134).addBox(-1.0F, -10.4F, -1.0F, 2.0F, 3.0F, 2.0F, deform),
                PartPose.offsetAndRotation(4.6F, 9.6F, 2.5F, -0.56F, 0.22F, 0.44F));

        PartDefinition forearm_right = arm_right.addOrReplaceChild("forearm_right",
                CubeListBuilder.create()
                , PartPose.offset(2.5F, 13.2F, -1.0F));
        forearm_right.addOrReplaceChild("vambrace_right",
                CubeListBuilder.create()
                        .texOffs(0, 41).addBox(-5.5F, -6.5F, -5.5F, 11.0F, 13.0F, 11.0F, deform),
                PartPose.offsetAndRotation(0.6F, 3.5F, -1.2F, 0.14F, -0.06F, 0.08F));
        forearm_right.addOrReplaceChild("cuff_right",
                CubeListBuilder.create()
                        .texOffs(405, 87).addBox(-5.0F, -2.5F, -5.0F, 10.0F, 5.0F, 10.0F, deform),
                PartPose.offsetAndRotation(0.6F, 9.6F, -2.6F, 0.1F, 0.0F, 0.04F));
        forearm_right.addOrReplaceChild("palm_right",
                CubeListBuilder.create()
                        .texOffs(411, 66).addBox(-5.0F, -3.5F, -5.0F, 10.0F, 7.0F, 10.0F, deform),
                PartPose.offsetAndRotation(0.6F, 12.6F, -4.0F, 0.16F, -0.08F, 0.06F));
        forearm_right.addOrReplaceChild("knuckle_cap_right",
                CubeListBuilder.create()
                        .texOffs(329, 121).addBox(-4.5F, -2.0F, -3.0F, 9.0F, 4.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.6F, 10.6F, -6.4F, 0.42F, -0.06F, 0.0F));
        forearm_right.addOrReplaceChild("claw_in_right",
                CubeListBuilder.create()
                        .texOffs(270, 121).addBox(-1.0F, -1.5F, -6.5F, 2.0F, 3.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-3.0F, 13.4F, -7.0F, 0.48F, 0.26F, 0.0F));
        forearm_right.addOrReplaceChild("claw_mid_right",
                CubeListBuilder.create()
                        .texOffs(456, 105).addBox(-1.5F, -2.0F, -7.5F, 3.0F, 4.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.4F, 13.2F, -7.6F, 0.5F, -0.04F, 0.0F));
        forearm_right.addOrReplaceChild("claw_out_right",
                CubeListBuilder.create()
                        .texOffs(270, 121).addBox(-1.0F, -1.5F, -6.5F, 2.0F, 3.0F, 8.0F, deform),
                PartPose.offsetAndRotation(3.4F, 13.4F, -6.8F, 0.48F, -0.3F, 0.0F));
        forearm_right.addOrReplaceChild("thumb_base_right",
                CubeListBuilder.create()
                        .texOffs(493, 121).addBox(-2.0F, -2.0F, -2.5F, 4.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-4.4F, 12.6F, -3.8F, 0.28F, 1.1F, 0.2F));
        forearm_right.addOrReplaceChild("thumb_claw_right",
                CubeListBuilder.create()
                        .texOffs(400, 121).addBox(-1.0F, -1.5F, -5.5F, 2.0F, 3.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-5.8F, 13.8F, -4.2F, 0.56F, 1.15F, 0.15F));
        forearm_right.addOrReplaceChild("spur_base_right",
                CubeListBuilder.create()
                        .texOffs(493, 121).addBox(-2.0F, -2.0F, -2.5F, 4.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(4.6F, 12.2F, -0.8F, -0.22F, -1.15F, -0.2F));
        forearm_right.addOrReplaceChild("spur_claw_right",
                CubeListBuilder.create()
                        .texOffs(400, 121).addBox(-1.0F, -1.5F, -5.5F, 2.0F, 3.0F, 7.0F, deform),
                PartPose.offsetAndRotation(5.8F, 13.4F, -0.2F, -0.44F, -1.25F, -0.15F));

        PartDefinition leg_left = torso.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                , PartPose.offset(-11.5F, 4.5F, 11.0F));
        leg_left.addOrReplaceChild("haunch_left",
                CubeListBuilder.create()
                        .texOffs(359, 41).addBox(-5.5F, -5.5F, -5.5F, 11.0F, 11.0F, 11.0F, deform),
                PartPose.offsetAndRotation(0.4F, 2.4F, -0.4F, 0.22F, 0.08F, -0.08F));
        leg_left.addOrReplaceChild("thigh_plate_left",
                CubeListBuilder.create()
                        .texOffs(74, 87).addBox(-3.5F, -4.0F, -4.5F, 7.0F, 8.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-2.8F, 2.8F, 0.4F, 0.14F, -0.08F, -0.18F));
        leg_left.addOrReplaceChild("kneecap_left",
                CubeListBuilder.create()
                        .texOffs(149, 105).addBox(-4.0F, -4.0F, -3.0F, 8.0F, 8.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-0.6F, 6.4F, -4.0F, -0.28F, 0.1F, -0.06F));
        leg_left.addOrReplaceChild("knee_fin_left_b",
                CubeListBuilder.create()
                        .texOffs(36, 134).addBox(-1.5F, -3.15F, -2.0F, 3.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-3.6F, 5.2F, -2.0F, -0.36F, -0.26F, -0.5F));
        leg_left.addOrReplaceChild("knee_fin_left_m",
                CubeListBuilder.create()
                        .texOffs(158, 134).addBox(-1.0F, -5.6F, -1.0F, 2.0F, 3.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-3.6F, 5.2F, -2.0F, -0.36F, -0.26F, -0.5F));
        leg_left.addOrReplaceChild("knee_fin_left_t",
                CubeListBuilder.create()
                        .texOffs(176, 134).addBox(-1.0F, -7.28F, -1.0F, 2.0F, 2.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-3.6F, 5.2F, -2.0F, -0.36F, -0.26F, -0.5F));

        PartDefinition shin_left = leg_left.addOrReplaceChild("shin_left",
                CubeListBuilder.create()
                , PartPose.offset(-1.0F, 7.2F, 1.5F));
        shin_left.addOrReplaceChild("shin_b_left",
                CubeListBuilder.create()
                        .texOffs(228, 87).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-0.2F, 2.6F, 0.0F, -0.22F, 0.0F, -0.06F));
        shin_left.addOrReplaceChild("ankle_cuff_left",
                CubeListBuilder.create()
                        .texOffs(0, 121).addBox(-4.5F, -2.0F, -4.0F, 9.0F, 4.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-0.2F, 6.2F, -1.0F, -0.08F, 0.04F, 0.0F));
        shin_left.addOrReplaceChild("fpad_left",
                CubeListBuilder.create()
                        .texOffs(340, 105).addBox(-4.0F, -2.0F, -4.5F, 8.0F, 4.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-0.2F, 8.8F, -2.4F, 0.0F, 0.06F, 0.0F));
        shin_left.addOrReplaceChild("toe_in_left",
                CubeListBuilder.create()
                        .texOffs(0, 134).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(2.0F, 9.4F, -5.0F, 0.12F, -0.4F, 0.0F));
        shin_left.addOrReplaceChild("toe_mid_left",
                CubeListBuilder.create()
                        .texOffs(360, 121).addBox(-1.5F, -1.5F, -6.0F, 3.0F, 3.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-0.2F, 9.4F, -5.4F, 0.1F, 0.04F, 0.0F));
        shin_left.addOrReplaceChild("toe_out_left",
                CubeListBuilder.create()
                        .texOffs(0, 134).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-2.2F, 9.4F, -4.8F, 0.12F, 0.46F, 0.0F));

        PartDefinition leg_right = torso.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                , PartPose.offset(11.5F, 4.5F, 11.0F));
        leg_right.addOrReplaceChild("haunch_right",
                CubeListBuilder.create()
                        .texOffs(359, 41).addBox(-5.5F, -5.5F, -5.5F, 11.0F, 11.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-0.4F, 2.4F, -0.4F, 0.22F, -0.08F, 0.08F));
        leg_right.addOrReplaceChild("thigh_plate_right",
                CubeListBuilder.create()
                        .texOffs(74, 87).addBox(-3.5F, -4.0F, -4.5F, 7.0F, 8.0F, 9.0F, deform),
                PartPose.offsetAndRotation(2.8F, 2.8F, 0.4F, 0.14F, 0.08F, 0.18F));
        leg_right.addOrReplaceChild("kneecap_right",
                CubeListBuilder.create()
                        .texOffs(149, 105).addBox(-4.0F, -4.0F, -3.0F, 8.0F, 8.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.6F, 6.4F, -4.0F, -0.28F, -0.1F, 0.06F));
        leg_right.addOrReplaceChild("knee_fin_right_b",
                CubeListBuilder.create()
                        .texOffs(36, 134).addBox(-1.5F, -3.15F, -2.0F, 3.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(3.6F, 5.2F, -2.0F, -0.36F, 0.26F, 0.5F));
        leg_right.addOrReplaceChild("knee_fin_right_m",
                CubeListBuilder.create()
                        .texOffs(158, 134).addBox(-1.0F, -5.6F, -1.0F, 2.0F, 3.0F, 2.0F, deform),
                PartPose.offsetAndRotation(3.6F, 5.2F, -2.0F, -0.36F, 0.26F, 0.5F));
        leg_right.addOrReplaceChild("knee_fin_right_t",
                CubeListBuilder.create()
                        .texOffs(176, 134).addBox(-1.0F, -7.28F, -1.0F, 2.0F, 2.0F, 2.0F, deform),
                PartPose.offsetAndRotation(3.6F, 5.2F, -2.0F, -0.36F, 0.26F, 0.5F));

        PartDefinition shin_right = leg_right.addOrReplaceChild("shin_right",
                CubeListBuilder.create()
                , PartPose.offset(1.0F, 7.2F, 1.5F));
        shin_right.addOrReplaceChild("shin_b_right",
                CubeListBuilder.create()
                        .texOffs(228, 87).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.2F, 2.6F, 0.0F, -0.22F, 0.0F, 0.06F));
        shin_right.addOrReplaceChild("ankle_cuff_right",
                CubeListBuilder.create()
                        .texOffs(0, 121).addBox(-4.5F, -2.0F, -4.0F, 9.0F, 4.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.2F, 6.2F, -1.0F, -0.08F, -0.04F, 0.0F));
        shin_right.addOrReplaceChild("fpad_right",
                CubeListBuilder.create()
                        .texOffs(340, 105).addBox(-4.0F, -2.0F, -4.5F, 8.0F, 4.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.2F, 8.8F, -2.4F, 0.0F, -0.06F, 0.0F));
        shin_right.addOrReplaceChild("toe_in_right",
                CubeListBuilder.create()
                        .texOffs(0, 134).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-2.0F, 9.4F, -5.0F, 0.12F, 0.4F, 0.0F));
        shin_right.addOrReplaceChild("toe_mid_right",
                CubeListBuilder.create()
                        .texOffs(360, 121).addBox(-1.5F, -1.5F, -6.0F, 3.0F, 3.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.2F, 9.4F, -5.4F, 0.1F, -0.04F, 0.0F));
        shin_right.addOrReplaceChild("toe_out_right",
                CubeListBuilder.create()
                        .texOffs(0, 134).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(2.2F, 9.4F, -4.8F, 0.12F, -0.46F, 0.0F));

        PartDefinition tail_1 = torso.addOrReplaceChild("tail_1",
                CubeListBuilder.create()
                , PartPose.offset(0.0F, 5.5F, 16.5F));
        tail_1.addOrReplaceChild("t1_body",
                CubeListBuilder.create()
                        .texOffs(429, 0).addBox(-6.0F, -4.5F, -4.0F, 12.0F, 9.0F, 16.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.2F, 2.0F, 0.12F, 0.0F, 0.0F));
        tail_1.addOrReplaceChild("t1_belly",
                CubeListBuilder.create()
                        .texOffs(253, 66).addBox(-4.5F, -1.5F, -3.5F, 9.0F, 3.0F, 15.0F, deform),
                PartPose.offsetAndRotation(0.0F, 3.6F, 2.2F, 0.14F, 0.0F, 0.0F));
        tail_1.addOrReplaceChild("t1_skirt_r",
                CubeListBuilder.create()
                        .texOffs(178, 105).addBox(-2.5F, -3.0F, -4.0F, 5.0F, 6.0F, 8.0F, deform),
                PartPose.offsetAndRotation(5.8F, -1.2F, 0.2F, 0.18F, 0.24F, 0.3F));
        tail_1.addOrReplaceChild("t1_lat_r",
                CubeListBuilder.create()
                        .texOffs(107, 87).addBox(-2.0F, -2.5F, -5.0F, 4.0F, 5.0F, 12.0F, deform),
                PartPose.offsetAndRotation(6.4F, -2.2F, 6.2F, -0.34F, 0.58F, 0.52F));
        tail_1.addOrReplaceChild("t1_skirt_l",
                CubeListBuilder.create()
                        .texOffs(178, 105).addBox(-2.5F, -3.0F, -4.0F, 5.0F, 6.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-5.8F, -1.2F, 0.2F, 0.18F, -0.24F, -0.3F));
        tail_1.addOrReplaceChild("t1_lat_l",
                CubeListBuilder.create()
                        .texOffs(107, 87).addBox(-2.0F, -2.5F, -5.0F, 4.0F, 5.0F, 12.0F, deform),
                PartPose.offsetAndRotation(-6.4F, -2.2F, 6.2F, -0.34F, -0.58F, -0.52F));
        tail_1.addOrReplaceChild("t1_fin_b",
                CubeListBuilder.create()
                        .texOffs(232, 105).addBox(-2.5F, -5.4F, -3.5F, 5.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.8F, 5.4F, -0.68F, 0.0F, 0.0F));
        tail_1.addOrReplaceChild("t1_fin_m",
                CubeListBuilder.create()
                        .texOffs(436, 121).addBox(-1.5F, -9.6F, -2.5F, 3.0F, 5.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.8F, 5.4F, -0.68F, 0.0F, 0.0F));
        tail_1.addOrReplaceChild("t1_fin_t",
                CubeListBuilder.create()
                        .texOffs(92, 134).addBox(-1.0F, -12.48F, -1.5F, 2.0F, 4.0F, 3.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.8F, 5.4F, -0.68F, 0.0F, 0.0F));

        PartDefinition tail_2 = tail_1.addOrReplaceChild("tail_2",
                CubeListBuilder.create()
                , PartPose.offset(0.0F, 2.0F, 10.0F));
        tail_2.addOrReplaceChild("t2_body",
                CubeListBuilder.create()
                        .texOffs(310, 41).addBox(-4.5F, -3.5F, -4.0F, 9.0F, 7.0F, 15.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.2F, 2.5F, 0.1F, 0.0F, 0.0F));
        tail_2.addOrReplaceChild("t2_belly",
                CubeListBuilder.create()
                        .texOffs(368, 66).addBox(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 14.0F, deform),
                PartPose.offsetAndRotation(0.0F, 2.8F, 2.6F, 0.12F, 0.0F, 0.0F));
        tail_2.addOrReplaceChild("t2_lat_r",
                CubeListBuilder.create()
                        .texOffs(60, 105).addBox(-1.5F, -2.0F, -5.0F, 3.0F, 4.0F, 11.0F, deform),
                PartPose.offsetAndRotation(5.0F, -1.8F, 6.0F, -0.36F, 0.62F, 0.56F));
        tail_2.addOrReplaceChild("t2_lat_l",
                CubeListBuilder.create()
                        .texOffs(60, 105).addBox(-1.5F, -2.0F, -5.0F, 3.0F, 4.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-5.0F, -1.8F, 6.0F, -0.36F, -0.62F, -0.56F));
        tail_2.addOrReplaceChild("t2_fin_b",
                CubeListBuilder.create()
                        .texOffs(128, 121).addBox(-2.0F, -4.5F, -3.0F, 4.0F, 6.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.0F, 5.6F, -0.72F, 0.0F, 0.0F));
        tail_2.addOrReplaceChild("t2_fin_m",
                CubeListBuilder.create()
                        .texOffs(64, 134).addBox(-1.0F, -8.0F, -2.0F, 2.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.0F, 5.6F, -0.72F, 0.0F, 0.0F));
        tail_2.addOrReplaceChild("t2_fin_t",
                CubeListBuilder.create()
                        .texOffs(149, 134).addBox(-1.0F, -10.4F, -1.0F, 2.0F, 3.0F, 2.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.0F, 5.6F, -0.72F, 0.0F, 0.0F));

        PartDefinition tail_3 = tail_2.addOrReplaceChild("tail_3",
                CubeListBuilder.create()
                , PartPose.offset(0.0F, 1.5F, 10.0F));
        tail_3.addOrReplaceChild("t3_body",
                CubeListBuilder.create()
                        .texOffs(404, 41).addBox(-3.5F, -3.0F, -4.0F, 7.0F, 6.0F, 15.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.2F, 2.5F, 0.08F, 0.0F, 0.0F));
        tail_3.addOrReplaceChild("t3_belly",
                CubeListBuilder.create()
                        .texOffs(189, 87).addBox(-2.5F, -1.0F, -3.5F, 5.0F, 2.0F, 14.0F, deform),
                PartPose.offsetAndRotation(0.0F, 2.2F, 2.6F, 0.1F, 0.0F, 0.0F));
        tail_3.addOrReplaceChild("t3_lat_r",
                CubeListBuilder.create()
                        .texOffs(205, 105).addBox(-1.5F, -2.0F, -4.5F, 3.0F, 4.0F, 10.0F, deform),
                PartPose.offsetAndRotation(4.0F, -1.4F, 5.8F, -0.38F, 0.66F, 0.6F));
        tail_3.addOrReplaceChild("t3_lat_l",
                CubeListBuilder.create()
                        .texOffs(205, 105).addBox(-1.5F, -2.0F, -4.5F, 3.0F, 4.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-4.0F, -1.4F, 5.8F, -0.38F, -0.66F, -0.6F));
        tail_3.addOrReplaceChild("t3_fin_b",
                CubeListBuilder.create()
                        .texOffs(381, 121).addBox(-2.0F, -4.05F, -2.5F, 4.0F, 5.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.4F, 5.4F, -0.76F, 0.0F, 0.0F));
        tail_3.addOrReplaceChild("t3_fin_m",
                CubeListBuilder.create()
                        .texOffs(103, 134).addBox(-1.0F, -7.2F, -1.5F, 2.0F, 4.0F, 3.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.4F, 5.4F, -0.76F, 0.0F, 0.0F));
        tail_3.addOrReplaceChild("t3_fin_t",
                CubeListBuilder.create()
                        .texOffs(149, 134).addBox(-1.0F, -9.36F, -1.0F, 2.0F, 3.0F, 2.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.4F, 5.4F, -0.76F, 0.0F, 0.0F));

        PartDefinition tail_4 = tail_3.addOrReplaceChild("tail_4",
                CubeListBuilder.create()
                        .texOffs(39, 87).addBox(-3.0F, -3.0F, -3.5F, 6.0F, 6.0F, 11.0F, deform)
                , PartPose.offset(0.0F, 1.0F, 10.0F));
        tail_4.addOrReplaceChild("t4_core",
                CubeListBuilder.create()
                        .texOffs(261, 87).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 10.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.0F, 10.2F, 0.0F, 0.0F, 0.7854F));
        tail_4.addOrReplaceChild("t4_mid",
                CubeListBuilder.create()
                        .texOffs(226, 121).addBox(-2.0F, -2.0F, -3.5F, 4.0F, 4.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.0F, 15.8F, 0.0F, 0.0F, 0.7854F));
        tail_4.addOrReplaceChild("t4_tip",
                CubeListBuilder.create()
                        .texOffs(77, 134).addBox(-1.0F, -1.0F, -2.5F, 2.0F, 2.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.0F, 19.6F, 0.0F, 0.0F, 0.7854F));
        tail_4.addOrReplaceChild("t4_guard_u",
                CubeListBuilder.create()
                        .texOffs(99, 121).addBox(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.2F, 4.8F, 0.86F, 0.0F, 0.0F));
        tail_4.addOrReplaceChild("t4_guard_d",
                CubeListBuilder.create()
                        .texOffs(99, 121).addBox(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.0F, 2.2F, 4.8F, -0.86F, 0.0F, 0.0F));
        tail_4.addOrReplaceChild("t4_guard_r",
                CubeListBuilder.create()
                        .texOffs(257, 105).addBox(-1.5F, -2.5F, -2.5F, 3.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(2.2F, 0.0F, 4.8F, 0.0F, 0.86F, 0.0F));
        tail_4.addOrReplaceChild("t4_guard_l",
                CubeListBuilder.create()
                        .texOffs(257, 105).addBox(-1.5F, -2.5F, -2.5F, 3.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-2.2F, 0.0F, 4.8F, 0.0F, -0.86F, 0.0F));
        tail_4.addOrReplaceChild("t4_u",
                CubeListBuilder.create()
                        .texOffs(452, 66).addBox(-3.0F, -1.5F, -2.5F, 6.0F, 3.0F, 14.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.0F, 8.6F, 1.2F, 0.0F, 0.0F));
        tail_4.addOrReplaceChild("t4_d",
                CubeListBuilder.create()
                        .texOffs(452, 66).addBox(-3.0F, -1.5F, -2.5F, 6.0F, 3.0F, 14.0F, deform),
                PartPose.offsetAndRotation(0.0F, 2.0F, 8.6F, -1.2F, 0.0F, 0.0F));
        tail_4.addOrReplaceChild("t4_r",
                CubeListBuilder.create()
                        .texOffs(130, 66).addBox(-1.5F, -3.0F, -2.5F, 3.0F, 6.0F, 14.0F, deform),
                PartPose.offsetAndRotation(2.0F, 0.0F, 8.6F, 0.0F, 1.2F, 0.0F));
        tail_4.addOrReplaceChild("t4_l",
                CubeListBuilder.create()
                        .texOffs(130, 66).addBox(-1.5F, -3.0F, -2.5F, 3.0F, 6.0F, 14.0F, deform),
                PartPose.offsetAndRotation(-2.0F, 0.0F, 8.6F, 0.0F, -1.2F, 0.0F));
        tail_4.addOrReplaceChild("t4_ur",
                CubeListBuilder.create()
                        .texOffs(446, 87).addBox(-2.0F, -1.5F, -2.5F, 4.0F, 3.0F, 12.0F, deform),
                PartPose.offsetAndRotation(1.8F, -1.8F, 8.0F, 0.88F, 0.88F, 0.7854F));
        tail_4.addOrReplaceChild("t4_ul",
                CubeListBuilder.create()
                        .texOffs(446, 87).addBox(-2.0F, -1.5F, -2.5F, 4.0F, 3.0F, 12.0F, deform),
                PartPose.offsetAndRotation(-1.8F, -1.8F, 8.0F, 0.88F, -0.88F, -0.7854F));
        tail_4.addOrReplaceChild("t4_dr",
                CubeListBuilder.create()
                        .texOffs(446, 87).addBox(-2.0F, -1.5F, -2.5F, 4.0F, 3.0F, 12.0F, deform),
                PartPose.offsetAndRotation(1.8F, 1.8F, 8.0F, -0.88F, 0.88F, -0.7854F));
        tail_4.addOrReplaceChild("t4_dl",
                CubeListBuilder.create()
                        .texOffs(446, 87).addBox(-2.0F, -1.5F, -2.5F, 4.0F, 3.0F, 12.0F, deform),
                PartPose.offsetAndRotation(-1.8F, 1.8F, 8.0F, -0.88F, -0.88F, 0.7854F));

        PartDefinition fx_anchor = body.addOrReplaceChild("fx_anchor",
                CubeListBuilder.create()
                , PartPose.offset(0.0F, -12.5F, -39.0F));

        return LayerDefinition.create(mesh, 512, 512);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
