// v8.4 @cloniaa Clean-Sharp PrimoGeovishapModel (159 solid cubes, 19 bones, 256x256 Box-UV with 512x512 HD 2x textures)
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
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.08F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partDef = mesh.getRoot();
        CubeDeformation deform = inflate == 0.0F ? CubeDeformation.NONE : new CubeDeformation(inflate);

        PartDefinition root = partDef.addOrReplaceChild("root",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -24.0F, 0.0F));

        PartDefinition torso = body.addOrReplaceChild("torso",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -1.5F, -1.0F));
        torso.addOrReplaceChild("chest_core",
                CubeListBuilder.create().texOffs(0, 0).addBox(-13.0F, -8.0F, -9.5F, 26.0F, 16.0F, 19.0F, deform),
                PartPose.offsetAndRotation(0.0F, -6.4F, -7.2F, 0.34F, 0.0F, 0.0F));
        torso.addOrReplaceChild("chest_sternum",
                CubeListBuilder.create().texOffs(0, 107).addBox(-10.0F, -6.0F, -3.5F, 20.0F, 12.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.2F, -14.4F, 0.24F, 0.0F, 0.0F));
        torso.addOrReplaceChild("waist_abdomen",
                CubeListBuilder.create().texOffs(91, 0).addBox(-9.0F, -5.5F, -8.5F, 18.0F, 11.0F, 17.0F, deform),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.8F, 0.32F, 0.0F, 0.0F));
        torso.addOrReplaceChild("pelvis_core",
                CubeListBuilder.create().texOffs(162, 0).addBox(-8.5F, -5.0F, -7.5F, 17.0F, 10.0F, 15.0F, deform),
                PartPose.offsetAndRotation(0.0F, 2.8F, 9.6F, 0.22F, 0.0F, 0.0F));
        torso.addOrReplaceChild("flank_rib_r",
                CubeListBuilder.create().texOffs(0, 61).addBox(-2.5F, -4.5F, -7.0F, 5.0F, 9.0F, 14.0F, deform),
                PartPose.offsetAndRotation(11.2F, -3.4F, -2.0F, 0.36F, 0.14F, 0.22F));
        torso.addOrReplaceChild("flank_rib_l",
                CubeListBuilder.create().texOffs(0, 61).mirror(true).addBox(-2.5F, -4.5F, -7.0F, 5.0F, 9.0F, 14.0F, deform),
                PartPose.offsetAndRotation(-11.2F, -3.4F, -2.0F, 0.36F, -0.14F, -0.22F));
        torso.addOrReplaceChild("hip_drape_r",
                CubeListBuilder.create().texOffs(84, 85).addBox(-2.0F, -4.0F, -6.5F, 4.0F, 8.0F, 13.0F, deform),
                PartPose.offsetAndRotation(8.8F, 0.4F, 9.6F, 0.44F, 0.18F, 0.3F));
        torso.addOrReplaceChild("hip_drape_l",
                CubeListBuilder.create().texOffs(84, 85).mirror(true).addBox(-2.0F, -4.0F, -6.5F, 4.0F, 8.0F, 13.0F, deform),
                PartPose.offsetAndRotation(-8.8F, 0.4F, 9.6F, 0.44F, -0.18F, -0.3F));
        torso.addOrReplaceChild("carapace_front",
                CubeListBuilder.create().texOffs(0, 36).addBox(-14.0F, -4.0F, -8.0F, 28.0F, 8.0F, 16.0F, deform),
                PartPose.offsetAndRotation(0.0F, -14.6F, -8.4F, 0.38F, 0.0F, 0.0F));
        torso.addOrReplaceChild("carapace_mid",
                CubeListBuilder.create().texOffs(121, 61).addBox(-12.0F, -3.5F, -7.0F, 24.0F, 7.0F, 14.0F, deform),
                PartPose.offsetAndRotation(0.0F, -10.0F, 2.4F, 0.5F, 0.0F, 0.0F));
        torso.addOrReplaceChild("carapace_rear",
                CubeListBuilder.create().texOffs(96, 107).addBox(-9.5F, -3.0F, -6.0F, 19.0F, 6.0F, 12.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.8F, 11.6F, 0.58F, 0.0F, 0.0F));
        torso.addOrReplaceChild("shld_cowl_r",
                CubeListBuilder.create().texOffs(198, 61).addBox(-5.0F, -4.0F, -6.5F, 10.0F, 8.0F, 13.0F, deform),
                PartPose.offsetAndRotation(13.4F, -12.0F, -9.4F, 0.28F, 0.16F, 0.34F));
        torso.addOrReplaceChild("shld_cowl_l",
                CubeListBuilder.create().texOffs(198, 61).mirror(true).addBox(-5.0F, -4.0F, -6.5F, 10.0F, 8.0F, 13.0F, deform),
                PartPose.offsetAndRotation(-13.4F, -12.0F, -9.4F, 0.28F, -0.16F, -0.34F));
        torso.addOrReplaceChild("fin_c1_b",
                CubeListBuilder.create().texOffs(186, 85).addBox(-2.5F, -10.0F, -4.5F, 5.0F, 11.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.0F, -16.6F, -4.0F, -0.56F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c1_t",
                CubeListBuilder.create().texOffs(122, 163).addBox(-1.5F, -17.0F, -2.0F, 3.0F, 8.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.0F, -16.6F, -4.0F, -0.56F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c2_b",
                CubeListBuilder.create().texOffs(0, 127).addBox(-2.0F, -9.0F, -4.0F, 4.0F, 10.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.0F, -11.2F, 4.4F, -0.72F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c2_t",
                CubeListBuilder.create().texOffs(67, 177).addBox(-1.5F, -15.0F, -1.5F, 3.0F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.0F, -11.2F, 4.4F, -0.72F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c3_b",
                CubeListBuilder.create().texOffs(172, 146).addBox(-2.0F, -6.0F, -3.5F, 4.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, -5.0F, 11.8F, -0.88F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_c3_t",
                CubeListBuilder.create().texOffs(202, 177).addBox(-1.0F, -11.0F, -1.5F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.0F, -5.0F, 11.8F, -0.88F, 0.0F, 0.0F));
        torso.addOrReplaceChild("fin_in1_b_r",
                CubeListBuilder.create().texOffs(186, 85).addBox(-2.0F, -10.0F, -4.5F, 4.0F, 11.0F, 9.0F, deform),
                PartPose.offsetAndRotation(7.8F, -15.4F, -6.2F, -0.44F, 0.18F, 0.44F));
        torso.addOrReplaceChild("fin_in1_b_l",
                CubeListBuilder.create().texOffs(186, 85).mirror(true).addBox(-2.0F, -10.0F, -4.5F, 4.0F, 11.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-7.8F, -15.4F, -6.2F, -0.44F, -0.18F, -0.44F));
        torso.addOrReplaceChild("fin_in1_t_r",
                CubeListBuilder.create().texOffs(122, 163).addBox(-1.5F, -17.0F, -2.0F, 3.0F, 8.0F, 5.0F, deform),
                PartPose.offsetAndRotation(7.8F, -15.4F, -6.2F, -0.44F, 0.18F, 0.44F));
        torso.addOrReplaceChild("fin_in1_t_l",
                CubeListBuilder.create().texOffs(122, 163).mirror(true).addBox(-1.5F, -17.0F, -2.0F, 3.0F, 8.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-7.8F, -15.4F, -6.2F, -0.44F, -0.18F, -0.44F));
        torso.addOrReplaceChild("fin_in2_b_r",
                CubeListBuilder.create().texOffs(0, 127).addBox(-2.0F, -8.0F, -4.0F, 4.0F, 9.0F, 8.0F, deform),
                PartPose.offsetAndRotation(8.4F, -10.4F, 2.2F, -0.62F, 0.22F, 0.58F));
        torso.addOrReplaceChild("fin_in2_b_l",
                CubeListBuilder.create().texOffs(0, 127).mirror(true).addBox(-2.0F, -8.0F, -4.0F, 4.0F, 9.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-8.4F, -10.4F, 2.2F, -0.62F, -0.22F, -0.58F));
        torso.addOrReplaceChild("fin_in2_t_r",
                CubeListBuilder.create().texOffs(67, 177).addBox(-1.0F, -14.0F, -1.5F, 2.0F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(8.4F, -10.4F, 2.2F, -0.62F, 0.22F, 0.58F));
        torso.addOrReplaceChild("fin_in2_t_l",
                CubeListBuilder.create().texOffs(67, 177).mirror(true).addBox(-1.0F, -14.0F, -1.5F, 2.0F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-8.4F, -10.4F, 2.2F, -0.62F, -0.22F, -0.58F));
        torso.addOrReplaceChild("fin_in3_b_r",
                CubeListBuilder.create().texOffs(172, 146).addBox(-1.5F, -6.0F, -3.5F, 3.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(6.8F, -5.0F, 9.8F, -0.78F, 0.24F, 0.7F));
        torso.addOrReplaceChild("fin_in3_b_l",
                CubeListBuilder.create().texOffs(172, 146).mirror(true).addBox(-1.5F, -6.0F, -3.5F, 3.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-6.8F, -5.0F, 9.8F, -0.78F, -0.24F, -0.7F));
        torso.addOrReplaceChild("fin_in3_t_r",
                CubeListBuilder.create().texOffs(202, 177).addBox(-1.0F, -10.0F, -1.5F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(6.8F, -5.0F, 9.8F, -0.78F, 0.24F, 0.7F));
        torso.addOrReplaceChild("fin_in3_t_l",
                CubeListBuilder.create().texOffs(202, 177).mirror(true).addBox(-1.0F, -10.0F, -1.5F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-6.8F, -5.0F, 9.8F, -0.78F, -0.24F, -0.7F));
        torso.addOrReplaceChild("fin_out1_b_r",
                CubeListBuilder.create().texOffs(0, 127).addBox(-2.0F, -8.0F, -4.0F, 4.0F, 9.0F, 8.0F, deform),
                PartPose.offsetAndRotation(13.0F, -10.2F, -4.8F, -0.38F, 0.24F, 0.9F));
        torso.addOrReplaceChild("fin_out1_b_l",
                CubeListBuilder.create().texOffs(0, 127).mirror(true).addBox(-2.0F, -8.0F, -4.0F, 4.0F, 9.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-13.0F, -10.2F, -4.8F, -0.38F, -0.24F, -0.9F));
        torso.addOrReplaceChild("fin_out1_t_r",
                CubeListBuilder.create().texOffs(67, 177).addBox(-1.0F, -13.0F, -1.5F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(13.0F, -10.2F, -4.8F, -0.38F, 0.24F, 0.9F));
        torso.addOrReplaceChild("fin_out1_t_l",
                CubeListBuilder.create().texOffs(67, 177).mirror(true).addBox(-1.0F, -13.0F, -1.5F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-13.0F, -10.2F, -4.8F, -0.38F, -0.24F, -0.9F));
        torso.addOrReplaceChild("fin_out2_b_r",
                CubeListBuilder.create().texOffs(172, 146).addBox(-1.5F, -6.0F, -3.5F, 3.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(11.2F, -6.2F, 3.2F, -0.56F, 0.28F, 0.98F));
        torso.addOrReplaceChild("fin_out2_b_l",
                CubeListBuilder.create().texOffs(172, 146).mirror(true).addBox(-1.5F, -6.0F, -3.5F, 3.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-11.2F, -6.2F, 3.2F, -0.56F, -0.28F, -0.98F));
        torso.addOrReplaceChild("fin_out2_t_r",
                CubeListBuilder.create().texOffs(202, 177).addBox(-1.0F, -10.0F, -1.5F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(11.2F, -6.2F, 3.2F, -0.56F, 0.28F, 0.98F));
        torso.addOrReplaceChild("fin_out2_t_l",
                CubeListBuilder.create().texOffs(202, 177).mirror(true).addBox(-1.0F, -10.0F, -1.5F, 2.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-11.2F, -6.2F, 3.2F, -0.56F, -0.28F, -0.98F));

        PartDefinition neck = torso.addOrReplaceChild("neck",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -11.5F, -15.5F));
        neck.addOrReplaceChild("neck_core",
                CubeListBuilder.create().texOffs(144, 36).addBox(-8.0F, -5.5F, -6.0F, 16.0F, 11.0F, 12.0F, deform),
                PartPose.offsetAndRotation(0.0F, -0.4F, -1.0F, -0.1F, 0.0F, 0.0F));
        neck.addOrReplaceChild("neck_hood",
                CubeListBuilder.create().texOffs(119, 85).addBox(-10.0F, -3.5F, -6.5F, 20.0F, 7.0F, 13.0F, deform),
                PartPose.offsetAndRotation(0.0F, -6.0F, -0.2F, 0.28F, 0.0F, 0.0F));
        neck.addOrReplaceChild("mane_crown_b_r",
                CubeListBuilder.create().texOffs(91, 127).addBox(-2.0F, -9.0F, -3.5F, 4.0F, 10.0F, 7.0F, deform),
                PartPose.offsetAndRotation(5.4F, -6.2F, -1.2F, -0.54F, 0.22F, 0.34F));
        neck.addOrReplaceChild("mane_crown_b_l",
                CubeListBuilder.create().texOffs(91, 127).mirror(true).addBox(-2.0F, -9.0F, -3.5F, 4.0F, 10.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-5.4F, -6.2F, -1.2F, -0.54F, -0.22F, -0.34F));
        neck.addOrReplaceChild("mane_crown_t_r",
                CubeListBuilder.create().texOffs(82, 177).addBox(-1.0F, -15.0F, -1.5F, 2.0F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(5.4F, -6.2F, -1.2F, -0.54F, 0.22F, 0.34F));
        neck.addOrReplaceChild("mane_crown_t_l",
                CubeListBuilder.create().texOffs(82, 177).mirror(true).addBox(-1.0F, -15.0F, -1.5F, 2.0F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-5.4F, -6.2F, -1.2F, -0.54F, -0.22F, -0.34F));
        neck.addOrReplaceChild("mane_mid_b_r",
                CubeListBuilder.create().texOffs(207, 127).addBox(-2.0F, -8.0F, -3.5F, 4.0F, 9.0F, 7.0F, deform),
                PartPose.offsetAndRotation(8.2F, -3.0F, -1.8F, -0.44F, 0.24F, 0.74F));
        neck.addOrReplaceChild("mane_mid_b_l",
                CubeListBuilder.create().texOffs(207, 127).mirror(true).addBox(-2.0F, -8.0F, -3.5F, 4.0F, 9.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-8.2F, -3.0F, -1.8F, -0.44F, -0.24F, -0.74F));
        neck.addOrReplaceChild("mane_mid_t_r",
                CubeListBuilder.create().texOffs(215, 177).addBox(-1.0F, -13.0F, -1.5F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(8.2F, -3.0F, -1.8F, -0.44F, 0.24F, 0.74F));
        neck.addOrReplaceChild("mane_mid_t_l",
                CubeListBuilder.create().texOffs(215, 177).mirror(true).addBox(-1.0F, -13.0F, -1.5F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-8.2F, -3.0F, -1.8F, -0.44F, -0.24F, -0.74F));
        neck.addOrReplaceChild("mane_low_b_r",
                CubeListBuilder.create().texOffs(103, 163).addBox(-1.5F, -6.0F, -3.0F, 3.0F, 7.0F, 6.0F, deform),
                PartPose.offsetAndRotation(8.0F, 0.8F, -2.4F, -0.3F, 0.26F, 1.16F));
        neck.addOrReplaceChild("mane_low_b_l",
                CubeListBuilder.create().texOffs(103, 163).mirror(true).addBox(-1.5F, -6.0F, -3.0F, 3.0F, 7.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-8.0F, 0.8F, -2.4F, -0.3F, -0.26F, -1.16F));
        neck.addOrReplaceChild("mane_low_t_r",
                CubeListBuilder.create().texOffs(205, 190).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 5.0F, 3.0F, deform),
                PartPose.offsetAndRotation(8.0F, 0.8F, -2.4F, -0.3F, 0.26F, 1.16F));
        neck.addOrReplaceChild("mane_low_t_l",
                CubeListBuilder.create().texOffs(205, 190).mirror(true).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 5.0F, 3.0F, deform),
                PartPose.offsetAndRotation(-8.0F, 0.8F, -2.4F, -0.3F, -0.26F, -1.16F));

        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -1.8F, -5.6F));
        head.addOrReplaceChild("skull",
                CubeListBuilder.create().texOffs(159, 107).addBox(-6.0F, -4.0F, -5.0F, 12.0F, 8.0F, 10.0F, deform),
                PartPose.offsetAndRotation(0.0F, -1.0F, -2.2F, 0.14F, 0.0F, 0.0F));
        head.addOrReplaceChild("forehead_crest",
                CubeListBuilder.create().texOffs(38, 177).addBox(-2.5F, -1.0F, -4.5F, 5.0F, 2.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.4F, -5.4F, 0.52F, 0.0F, 0.0F));
        head.addOrReplaceChild("head_crest_b",
                CubeListBuilder.create().texOffs(103, 163).addBox(-2.0F, -7.0F, -3.5F, 4.0F, 8.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, -4.4F, -0.4F, -0.56F, 0.0F, 0.0F));
        head.addOrReplaceChild("head_crest_t",
                CubeListBuilder.create().texOffs(215, 177).addBox(-1.0F, -12.0F, -1.5F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.0F, -4.4F, -0.4F, -0.56F, 0.0F, 0.0F));
        head.addOrReplaceChild("cheek_plate_r",
                CubeListBuilder.create().texOffs(195, 146).addBox(-1.5F, -6.5F, -3.5F, 3.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(6.2F, 0.0F, -1.4F, -0.28F, 0.36F, 0.5F));
        head.addOrReplaceChild("cheek_plate_l",
                CubeListBuilder.create().texOffs(195, 146).mirror(true).addBox(-1.5F, -6.5F, -3.5F, 3.0F, 7.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-6.2F, 0.0F, -1.4F, -0.28F, -0.36F, -0.5F));
        head.addOrReplaceChild("brow_ridge_r",
                CubeListBuilder.create().texOffs(193, 163).addBox(-1.5F, -1.5F, -4.5F, 3.0F, 3.0F, 9.0F, deform),
                PartPose.offsetAndRotation(4.0F, -2.4F, -5.4F, 0.28F, 0.24F, -0.44F));
        head.addOrReplaceChild("brow_ridge_l",
                CubeListBuilder.create().texOffs(193, 163).mirror(true).addBox(-1.5F, -1.5F, -4.5F, 3.0F, 3.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-4.0F, -2.4F, -5.4F, 0.28F, -0.24F, 0.44F));
        head.addOrReplaceChild("snout_bridge",
                CubeListBuilder.create().texOffs(0, 190).addBox(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.2F, -8.2F, 0.26F, 0.0F, 0.0F));
        head.addOrReplaceChild("snout_nose",
                CubeListBuilder.create().texOffs(229, 190).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.8F, -11.6F, -0.12F, 0.0F, 0.0F));
        head.addOrReplaceChild("upper_palate",
                CubeListBuilder.create().texOffs(121, 177).addBox(-3.5F, -0.5F, -4.0F, 7.0F, 2.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.0F, 1.8F, -7.2F, 0.16F, 0.0F, 0.0F));
        head.addOrReplaceChild("upper_canine_r",
                CubeListBuilder.create().texOffs(248, 190).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F, deform),
                PartPose.offsetAndRotation(2.7F, 2.1F, -11.0F, 0.2F, 0.0F, -0.08F));
        head.addOrReplaceChild("upper_canine_l",
                CubeListBuilder.create().texOffs(248, 190).mirror(true).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 3.0F, 1.0F, deform),
                PartPose.offsetAndRotation(-2.7F, 2.1F, -11.0F, 0.2F, -0.0F, 0.08F));
        head.addOrReplaceChild("upper_side_fang_r",
                CubeListBuilder.create().texOffs(27, 200).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 2.0F, 1.0F, deform),
                PartPose.offsetAndRotation(3.2F, 2.0F, -8.2F, 0.12F, 0.0F, -0.1F));
        head.addOrReplaceChild("upper_side_fang_l",
                CubeListBuilder.create().texOffs(27, 200).mirror(true).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 2.0F, 1.0F, deform),
                PartPose.offsetAndRotation(-3.2F, 2.0F, -8.2F, 0.12F, -0.0F, 0.1F));
        head.addOrReplaceChild("upper_incisors",
                CubeListBuilder.create().texOffs(5, 200).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 2.0F, 1.0F, deform),
                PartPose.offsetAndRotation(0.0F, 2.1F, -11.4F, 0.22F, 0.0F, 0.0F));

        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 3.2F, -1.0F));
        jaw.addOrReplaceChild("jaw_armor",
                CubeListBuilder.create().texOffs(156, 163).addBox(-4.5F, -1.5F, -4.5F, 9.0F, 3.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.0F, 1.4F, -4.8F, 0.06F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("jaw_cheek_strut_r",
                CubeListBuilder.create().texOffs(228, 177).addBox(-1.0F, -3.5F, -2.0F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(4.8F, -0.6F, -3.2F, -0.34F, 0.14F, 0.12F));
        jaw.addOrReplaceChild("jaw_cheek_strut_l",
                CubeListBuilder.create().texOffs(228, 177).mirror(true).addBox(-1.0F, -3.5F, -2.0F, 2.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-4.8F, -0.6F, -3.2F, -0.34F, -0.14F, -0.12F));
        jaw.addOrReplaceChild("chin_front",
                CubeListBuilder.create().texOffs(27, 190).addBox(-3.5F, -2.0F, -2.5F, 7.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.0F, 2.4F, -9.2F, -0.18F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("chin_point",
                CubeListBuilder.create().texOffs(186, 190).addBox(-2.5F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.0F, 4.6F, -10.2F, 0.28F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("jaw_maw",
                CubeListBuilder.create().texOffs(152, 177).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 2.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.0F, -0.1F, -4.8F, 0.04F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("jaw_tongue",
                CubeListBuilder.create().texOffs(165, 190).addBox(-2.0F, -1.0F, -3.0F, 4.0F, 2.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.0F, -0.6F, -6.2F, -0.18F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("lower_canine_r",
                CubeListBuilder.create().texOffs(0, 200).addBox(-0.5F, -2.5F, -0.5F, 1.0F, 3.0F, 1.0F, deform),
                PartPose.offsetAndRotation(2.5F, -0.8F, -9.8F, -0.28F, 0.0F, 0.08F));
        jaw.addOrReplaceChild("lower_canine_l",
                CubeListBuilder.create().texOffs(0, 200).mirror(true).addBox(-0.5F, -2.5F, -0.5F, 1.0F, 3.0F, 1.0F, deform),
                PartPose.offsetAndRotation(-2.5F, -0.8F, -9.8F, -0.28F, -0.0F, -0.08F));
        jaw.addOrReplaceChild("lower_side_fang_r",
                CubeListBuilder.create().texOffs(32, 200).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, deform),
                PartPose.offsetAndRotation(3.0F, -0.8F, -7.0F, -0.14F, 0.0F, 0.1F));
        jaw.addOrReplaceChild("lower_side_fang_l",
                CubeListBuilder.create().texOffs(32, 200).mirror(true).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, deform),
                PartPose.offsetAndRotation(-3.0F, -0.8F, -7.0F, -0.14F, -0.0F, -0.1F));
        jaw.addOrReplaceChild("lower_incisors",
                CubeListBuilder.create().texOffs(16, 200).addBox(-2.0F, -1.5F, -0.5F, 4.0F, 2.0F, 1.0F, deform),
                PartPose.offsetAndRotation(0.0F, -0.8F, -10.2F, -0.22F, 0.0F, 0.0F));

        PartDefinition arm_right = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create(),
                PartPose.offset(17.5F, -6.5F, -10.0F));
        arm_right.addOrReplaceChild("shld_glow_core_r",
                CubeListBuilder.create().texOffs(204, 107).addBox(-4.5F, -4.5F, -4.5F, 9.0F, 9.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-0.6F, 0.6F, 0.2F, -0.14F, 0.0F, 0.12F));
        arm_right.addOrReplaceChild("shld_armor_cap_r",
                CubeListBuilder.create().texOffs(25, 127).addBox(-3.5F, -3.5F, -5.0F, 7.0F, 7.0F, 10.0F, deform),
                PartPose.offsetAndRotation(2.6F, 2.4F, 0.4F, -0.16F, 0.1F, 0.22F));
        arm_right.addOrReplaceChild("bicep_r",
                CubeListBuilder.create().texOffs(47, 85).addBox(-4.5F, -6.0F, -4.5F, 9.0F, 12.0F, 9.0F, deform),
                PartPose.offsetAndRotation(1.2F, 7.6F, 1.0F, -0.22F, 0.0F, 0.1F));
        arm_right.addOrReplaceChild("bicep_shard_r",
                CubeListBuilder.create().texOffs(71, 190).addBox(-2.0F, -2.5F, -2.0F, 4.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(3.8F, 7.8F, -2.6F, -0.18F, 0.22F, 0.18F));

        PartDefinition forearm_right = arm_right.addOrReplaceChild("forearm_right",
                CubeListBuilder.create(),
                PartPose.offset(2.5F, 11.5F, 1.5F));
        forearm_right.addOrReplaceChild("gauntlet_inner_r",
                CubeListBuilder.create().texOffs(201, 36).addBox(-5.5F, -6.0F, -5.5F, 11.0F, 12.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-0.6F, 2.6F, 0.2F, 0.24F, -0.06F, -0.08F));
        forearm_right.addOrReplaceChild("gauntlet_shield_r",
                CubeListBuilder.create().texOffs(39, 61).addBox(-4.0F, -6.5F, -5.0F, 8.0F, 13.0F, 10.0F, deform),
                PartPose.offsetAndRotation(3.4F, 2.4F, -2.0F, 0.3F, -0.18F, 0.18F));
        forearm_right.addOrReplaceChild("elbow_shield_b_r",
                CubeListBuilder.create().texOffs(60, 127).addBox(-3.0F, -5.5F, -4.5F, 6.0F, 8.0F, 9.0F, deform),
                PartPose.offsetAndRotation(4.6F, -2.4F, 1.6F, -0.42F, -0.16F, 0.34F));
        forearm_right.addOrReplaceChild("elbow_shield_t_r",
                CubeListBuilder.create().texOffs(218, 163).addBox(-2.0F, -4.5F, -3.0F, 4.0F, 6.0F, 6.0F, deform),
                PartPose.offsetAndRotation(5.4F, -6.6F, 3.0F, -0.48F, -0.16F, 0.38F));
        forearm_right.addOrReplaceChild("wrist_glow_r",
                CubeListBuilder.create().texOffs(216, 146).addBox(-4.5F, -2.0F, -4.5F, 9.0F, 4.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.4F, 8.6F, -2.4F, 0.14F, -0.06F, -0.04F));
        forearm_right.addOrReplaceChild("wrist_cuff_r",
                CubeListBuilder.create().texOffs(37, 163).addBox(-4.5F, -2.5F, -4.0F, 9.0F, 5.0F, 8.0F, deform),
                PartPose.offsetAndRotation(2.6F, 9.2F, -3.4F, 0.2F, -0.14F, 0.16F));
        forearm_right.addOrReplaceChild("hand_palm_r",
                CubeListBuilder.create().texOffs(79, 146).addBox(-5.0F, -2.5F, -4.5F, 10.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.2F, 12.2F, -3.6F, 0.06F, -0.1F, -0.04F));
        forearm_right.addOrReplaceChild("hand_back_r",
                CubeListBuilder.create().texOffs(38, 146).addBox(-5.5F, -2.5F, -4.5F, 11.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(1.0F, 11.4F, -4.4F, 0.18F, -0.12F, 0.08F));
        forearm_right.addOrReplaceChild("claw_in_k_r",
                CubeListBuilder.create().texOffs(88, 190).addBox(-1.5F, -2.0F, -2.5F, 3.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-3.2F, 13.4F, -8.2F, 0.34F, 0.22F, -0.08F));
        forearm_right.addOrReplaceChild("claw_in_t_r",
                CubeListBuilder.create().texOffs(216, 190).addBox(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-3.6F, 15.2F, -10.8F, 0.72F, 0.22F, -0.08F));
        forearm_right.addOrReplaceChild("claw_mid_k_r",
                CubeListBuilder.create().texOffs(183, 177).addBox(-1.5F, -2.0F, -3.0F, 3.0F, 4.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.6F, 13.4F, -8.8F, 0.36F, -0.06F, 0.0F));
        forearm_right.addOrReplaceChild("claw_mid_t_r",
                CubeListBuilder.create().texOffs(216, 190).addBox(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.6F, 15.2F, -11.6F, 0.76F, -0.06F, 0.0F));
        forearm_right.addOrReplaceChild("claw_out_k_r",
                CubeListBuilder.create().texOffs(88, 190).addBox(-1.5F, -2.0F, -2.5F, 3.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(4.4F, 13.4F, -7.8F, 0.34F, -0.34F, 0.12F));
        forearm_right.addOrReplaceChild("claw_out_t_r",
                CubeListBuilder.create().texOffs(216, 190).addBox(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(5.2F, 15.0F, -10.2F, 0.72F, -0.34F, 0.12F));
        forearm_right.addOrReplaceChild("thumb_k_r",
                CubeListBuilder.create().texOffs(88, 190).addBox(-1.5F, -2.0F, -2.5F, 3.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-5.4F, 13.2F, -3.8F, 0.2F, 0.82F, 0.18F));
        forearm_right.addOrReplaceChild("thumb_t_r",
                CubeListBuilder.create().texOffs(216, 190).addBox(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-7.0F, 14.8F, -5.2F, 0.58F, 0.92F, 0.24F));

        PartDefinition arm_left = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create(),
                PartPose.offset(-17.5F, -6.5F, -10.0F));
        arm_left.addOrReplaceChild("shld_glow_core_l",
                CubeListBuilder.create().texOffs(204, 107).mirror(true).addBox(-4.5F, -4.5F, -4.5F, 9.0F, 9.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.6F, 0.6F, 0.2F, -0.14F, -0.0F, -0.12F));
        arm_left.addOrReplaceChild("shld_armor_cap_l",
                CubeListBuilder.create().texOffs(25, 127).mirror(true).addBox(-3.5F, -3.5F, -5.0F, 7.0F, 7.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-2.6F, 2.4F, 0.4F, -0.16F, -0.1F, -0.22F));
        arm_left.addOrReplaceChild("bicep_l",
                CubeListBuilder.create().texOffs(47, 85).mirror(true).addBox(-4.5F, -6.0F, -4.5F, 9.0F, 12.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-1.2F, 7.6F, 1.0F, -0.22F, -0.0F, -0.1F));
        arm_left.addOrReplaceChild("bicep_shard_l",
                CubeListBuilder.create().texOffs(71, 190).mirror(true).addBox(-2.0F, -2.5F, -2.0F, 4.0F, 5.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-3.8F, 7.8F, -2.6F, -0.18F, -0.22F, -0.18F));

        PartDefinition forearm_left = arm_left.addOrReplaceChild("forearm_left",
                CubeListBuilder.create(),
                PartPose.offset(-2.5F, 11.5F, 1.5F));
        forearm_left.addOrReplaceChild("gauntlet_inner_l",
                CubeListBuilder.create().texOffs(201, 36).mirror(true).addBox(-5.5F, -6.0F, -5.5F, 11.0F, 12.0F, 11.0F, deform),
                PartPose.offsetAndRotation(0.6F, 2.6F, 0.2F, 0.24F, 0.06F, 0.08F));
        forearm_left.addOrReplaceChild("gauntlet_shield_l",
                CubeListBuilder.create().texOffs(39, 61).mirror(true).addBox(-4.0F, -6.5F, -5.0F, 8.0F, 13.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-3.4F, 2.4F, -2.0F, 0.3F, 0.18F, -0.18F));
        forearm_left.addOrReplaceChild("elbow_shield_b_l",
                CubeListBuilder.create().texOffs(60, 127).mirror(true).addBox(-3.0F, -5.5F, -4.5F, 6.0F, 8.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-4.6F, -2.4F, 1.6F, -0.42F, 0.16F, -0.34F));
        forearm_left.addOrReplaceChild("elbow_shield_t_l",
                CubeListBuilder.create().texOffs(218, 163).mirror(true).addBox(-2.0F, -4.5F, -3.0F, 4.0F, 6.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-5.4F, -6.6F, 3.0F, -0.48F, 0.16F, -0.38F));
        forearm_left.addOrReplaceChild("wrist_glow_l",
                CubeListBuilder.create().texOffs(216, 146).mirror(true).addBox(-4.5F, -2.0F, -4.5F, 9.0F, 4.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-0.4F, 8.6F, -2.4F, 0.14F, 0.06F, 0.04F));
        forearm_left.addOrReplaceChild("wrist_cuff_l",
                CubeListBuilder.create().texOffs(37, 163).mirror(true).addBox(-4.5F, -2.5F, -4.0F, 9.0F, 5.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-2.6F, 9.2F, -3.4F, 0.2F, 0.14F, -0.16F));
        forearm_left.addOrReplaceChild("hand_palm_l",
                CubeListBuilder.create().texOffs(79, 146).mirror(true).addBox(-5.0F, -2.5F, -4.5F, 10.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-0.2F, 12.2F, -3.6F, 0.06F, 0.1F, 0.04F));
        forearm_left.addOrReplaceChild("hand_back_l",
                CubeListBuilder.create().texOffs(38, 146).mirror(true).addBox(-5.5F, -2.5F, -4.5F, 11.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-1.0F, 11.4F, -4.4F, 0.18F, 0.12F, -0.08F));
        forearm_left.addOrReplaceChild("claw_in_k_l",
                CubeListBuilder.create().texOffs(88, 190).mirror(true).addBox(-1.5F, -2.0F, -2.5F, 3.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(3.2F, 13.4F, -8.2F, 0.34F, -0.22F, 0.08F));
        forearm_left.addOrReplaceChild("claw_in_t_l",
                CubeListBuilder.create().texOffs(216, 190).mirror(true).addBox(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(3.6F, 15.2F, -10.8F, 0.72F, -0.22F, 0.08F));
        forearm_left.addOrReplaceChild("claw_mid_k_l",
                CubeListBuilder.create().texOffs(183, 177).mirror(true).addBox(-1.5F, -2.0F, -3.0F, 3.0F, 4.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-0.6F, 13.4F, -8.8F, 0.36F, 0.06F, -0.0F));
        forearm_left.addOrReplaceChild("claw_mid_t_l",
                CubeListBuilder.create().texOffs(216, 190).mirror(true).addBox(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-0.6F, 15.2F, -11.6F, 0.76F, 0.06F, -0.0F));
        forearm_left.addOrReplaceChild("claw_out_k_l",
                CubeListBuilder.create().texOffs(88, 190).mirror(true).addBox(-1.5F, -2.0F, -2.5F, 3.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-4.4F, 13.4F, -7.8F, 0.34F, 0.34F, -0.12F));
        forearm_left.addOrReplaceChild("claw_out_t_l",
                CubeListBuilder.create().texOffs(216, 190).mirror(true).addBox(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-5.2F, 15.0F, -10.2F, 0.72F, 0.34F, -0.12F));
        forearm_left.addOrReplaceChild("thumb_k_l",
                CubeListBuilder.create().texOffs(88, 190).mirror(true).addBox(-1.5F, -2.0F, -2.5F, 3.0F, 4.0F, 5.0F, deform),
                PartPose.offsetAndRotation(5.4F, 13.2F, -3.8F, 0.2F, -0.82F, -0.18F));
        forearm_left.addOrReplaceChild("thumb_t_l",
                CubeListBuilder.create().texOffs(216, 190).mirror(true).addBox(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 4.0F, deform),
                PartPose.offsetAndRotation(7.0F, 14.8F, -5.2F, 0.58F, -0.92F, -0.24F));

        PartDefinition leg_right = torso.addOrReplaceChild("leg_right",
                CubeListBuilder.create(),
                PartPose.offset(13.0F, 4.0F, 11.0F));
        leg_right.addOrReplaceChild("thigh_r",
                CubeListBuilder.create().texOffs(76, 61).addBox(-5.5F, -5.5F, -5.5F, 11.0F, 11.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-0.4F, 2.4F, -0.4F, 0.22F, -0.08F, 0.08F));
        leg_right.addOrReplaceChild("knee_armor_r",
                CubeListBuilder.create().texOffs(72, 163).addBox(-4.5F, -3.5F, -3.0F, 9.0F, 7.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.6F, 5.8F, -3.8F, -0.26F, -0.1F, 0.06F));

        PartDefinition shin_right = leg_right.addOrReplaceChild("shin_right",
                CubeListBuilder.create(),
                PartPose.offset(0.5F, 8.5F, -1.5F));
        shin_right.addOrReplaceChild("shin_r",
                CubeListBuilder.create().texOffs(114, 127).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.2F, 3.0F, 0.0F, -0.2F, 0.0F, 0.06F));
        shin_right.addOrReplaceChild("ankle_core_r",
                CubeListBuilder.create().texOffs(0, 163).addBox(-4.5F, -2.0F, -4.5F, 9.0F, 4.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.2F, 7.6F, -1.8F, 0.0F, -0.06F, 0.0F));
        shin_right.addOrReplaceChild("toe_in_r",
                CubeListBuilder.create().texOffs(105, 190).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-2.2F, 9.2F, -5.2F, 0.12F, 0.38F, 0.0F));
        shin_right.addOrReplaceChild("toe_mid_r",
                CubeListBuilder.create().texOffs(52, 190).addBox(-1.5F, -1.5F, -5.5F, 3.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.2F, 9.2F, -5.6F, 0.1F, -0.04F, 0.0F));
        shin_right.addOrReplaceChild("toe_out_r",
                CubeListBuilder.create().texOffs(122, 190).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(2.4F, 9.2F, -5.0F, 0.12F, -0.42F, 0.0F));

        PartDefinition leg_left = torso.addOrReplaceChild("leg_left",
                CubeListBuilder.create(),
                PartPose.offset(-13.0F, 4.0F, 11.0F));
        leg_left.addOrReplaceChild("thigh_l",
                CubeListBuilder.create().texOffs(76, 61).mirror(true).addBox(-5.5F, -5.5F, -5.5F, 11.0F, 11.0F, 11.0F, deform),
                PartPose.offsetAndRotation(0.4F, 2.4F, -0.4F, 0.22F, 0.08F, -0.08F));
        leg_left.addOrReplaceChild("knee_armor_l",
                CubeListBuilder.create().texOffs(72, 163).mirror(true).addBox(-4.5F, -3.5F, -3.0F, 9.0F, 7.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-0.6F, 5.8F, -3.8F, -0.26F, 0.1F, -0.06F));

        PartDefinition shin_left = leg_left.addOrReplaceChild("shin_left",
                CubeListBuilder.create(),
                PartPose.offset(-0.5F, 8.5F, -1.5F));
        shin_left.addOrReplaceChild("shin_l",
                CubeListBuilder.create().texOffs(114, 127).mirror(true).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-0.2F, 3.0F, 0.0F, -0.2F, -0.0F, -0.06F));
        shin_left.addOrReplaceChild("ankle_core_l",
                CubeListBuilder.create().texOffs(0, 163).mirror(true).addBox(-4.5F, -2.0F, -4.5F, 9.0F, 4.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-0.2F, 7.6F, -1.8F, 0.0F, 0.06F, -0.0F));
        shin_left.addOrReplaceChild("toe_in_l",
                CubeListBuilder.create().texOffs(105, 190).mirror(true).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(2.2F, 9.2F, -5.2F, 0.12F, -0.38F, -0.0F));
        shin_left.addOrReplaceChild("toe_mid_l",
                CubeListBuilder.create().texOffs(52, 190).mirror(true).addBox(-1.5F, -1.5F, -5.5F, 3.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-0.2F, 9.2F, -5.6F, 0.1F, 0.04F, -0.0F));
        shin_left.addOrReplaceChild("toe_out_l",
                CubeListBuilder.create().texOffs(122, 190).mirror(true).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-2.4F, 9.2F, -5.0F, 0.12F, 0.42F, -0.0F));

        PartDefinition tail_1 = torso.addOrReplaceChild("tail_1",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 3.0F, 16.5F));
        tail_1.addOrReplaceChild("t1_body",
                CubeListBuilder.create().texOffs(89, 36).addBox(-6.0F, -4.5F, -4.0F, 12.0F, 9.0F, 15.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.2F, 2.5F, 0.08F, 0.0F, 0.0F));
        tail_1.addOrReplaceChild("t1_fin",
                CubeListBuilder.create().texOffs(19, 146).addBox(-1.5F, -8.5F, -3.0F, 3.0F, 9.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.0F, -4.2F, 5.4F, -0.78F, 0.0F, 0.0F));
        tail_1.addOrReplaceChild("t1_drape_r",
                CubeListBuilder.create().texOffs(180, 127).addBox(-1.5F, -3.0F, -5.0F, 3.0F, 6.0F, 10.0F, deform),
                PartPose.offsetAndRotation(5.8F, -0.4F, 5.4F, 0.18F, 0.26F, 0.56F));
        tail_1.addOrReplaceChild("t1_drape_l",
                CubeListBuilder.create().texOffs(180, 127).mirror(true).addBox(-1.5F, -3.0F, -5.0F, 3.0F, 6.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-5.8F, -0.4F, 5.4F, 0.18F, -0.26F, -0.56F));

        PartDefinition tail_2 = tail_1.addOrReplaceChild("tail_2",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.5F, 12.5F));
        tail_2.addOrReplaceChild("t2_body",
                CubeListBuilder.create().texOffs(0, 85).addBox(-4.5F, -3.5F, -3.5F, 9.0F, 7.0F, 14.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.5F, 0.02F, 0.0F, 0.0F));
        tail_2.addOrReplaceChild("t2_fin",
                CubeListBuilder.create().texOffs(139, 163).addBox(-1.5F, -7.0F, -2.5F, 3.0F, 8.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.2F, 5.2F, -0.82F, 0.0F, 0.0F));
        tail_2.addOrReplaceChild("t2_drape_r",
                CubeListBuilder.create().texOffs(147, 146).addBox(-1.5F, -2.5F, -4.5F, 3.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(4.4F, -0.4F, 5.0F, 0.14F, 0.26F, 0.58F));
        tail_2.addOrReplaceChild("t2_drape_l",
                CubeListBuilder.create().texOffs(147, 146).mirror(true).addBox(-1.5F, -2.5F, -4.5F, 3.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-4.4F, -0.4F, 5.0F, 0.14F, -0.26F, -0.58F));

        PartDefinition tail_3 = tail_2.addOrReplaceChild("tail_3",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.5F, 11.5F));
        tail_3.addOrReplaceChild("t3_body",
                CubeListBuilder.create().texOffs(55, 107).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 6.0F, 13.0F, deform),
                PartPose.offsetAndRotation(0.0F, -0.4F, 2.5F, -0.08F, 0.0F, 0.0F));
        tail_3.addOrReplaceChild("t3_fin",
                CubeListBuilder.create().texOffs(139, 163).addBox(-1.5F, -6.5F, -2.5F, 3.0F, 7.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.6F, 4.8F, -0.86F, 0.0F, 0.0F));

        PartDefinition tail_4 = tail_3.addOrReplaceChild("tail_4",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.2F, 10.5F));
        tail_4.addOrReplaceChild("t4_shaft",
                CubeListBuilder.create().texOffs(147, 127).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 10.0F, deform),
                PartPose.offsetAndRotation(0.0F, -0.8F, 2.5F, -0.18F, 0.0F, 0.0F));
        tail_4.addOrReplaceChild("t4_pinecone",
                CubeListBuilder.create().texOffs(118, 146).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.4F, 11.4F, -0.18F, 0.0F, 0.7854F));
        tail_4.addOrReplaceChild("t4_petal_u_b",
                CubeListBuilder.create().texOffs(0, 177).addBox(-3.5F, -9.5F, -1.0F, 7.0F, 10.0F, 2.0F, deform),
                PartPose.offsetAndRotation(0.0F, -4.6F, 7.6F, -0.98F, 0.0F, 0.0F));
        tail_4.addOrReplaceChild("t4_petal_u_t",
                CubeListBuilder.create().texOffs(139, 190).addBox(-2.0F, -15.5F, -0.94F, 4.0F, 7.0F, 1.88F, deform),
                PartPose.offsetAndRotation(0.0F, -4.6F, 7.6F, -0.98F, 0.0F, 0.0F));
        tail_4.addOrReplaceChild("t4_petal_d_b",
                CubeListBuilder.create().texOffs(19, 177).addBox(-3.5F, -9.5F, -1.0F, 7.0F, 10.0F, 2.0F, deform),
                PartPose.offsetAndRotation(0.0F, 1.0F, 8.4F, -2.38F, 0.0F, 0.0F));
        tail_4.addOrReplaceChild("t4_petal_d_t",
                CubeListBuilder.create().texOffs(152, 190).addBox(-2.0F, -15.5F, -0.94F, 4.0F, 7.0F, 1.88F, deform),
                PartPose.offsetAndRotation(0.0F, 1.0F, 8.4F, -2.38F, 0.0F, 0.0F));
        tail_4.addOrReplaceChild("t4_petal_ul_b_r",
                CubeListBuilder.create().texOffs(230, 127).addBox(-1.0F, -8.5F, -3.5F, 2.0F, 9.0F, 7.0F, deform),
                PartPose.offsetAndRotation(3.2F, -3.4F, 7.8F, -1.34F, 0.0F, 0.62F));
        tail_4.addOrReplaceChild("t4_petal_ul_b_l",
                CubeListBuilder.create().texOffs(230, 127).mirror(true).addBox(-1.0F, -8.5F, -3.5F, 2.0F, 9.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-3.2F, -3.4F, 7.8F, -1.34F, -0.0F, -0.62F));
        tail_4.addOrReplaceChild("t4_petal_ul_t_r",
                CubeListBuilder.create().texOffs(95, 177).addBox(-0.94F, -14.5F, -2.0F, 1.88F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(3.2F, -3.4F, 7.8F, -1.34F, 0.0F, 0.62F));
        tail_4.addOrReplaceChild("t4_petal_ul_t_l",
                CubeListBuilder.create().texOffs(95, 177).mirror(true).addBox(-0.94F, -14.5F, -2.0F, 1.88F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-3.2F, -3.4F, 7.8F, -1.34F, -0.0F, -0.62F));
        tail_4.addOrReplaceChild("t4_petal_dl_b_r",
                CubeListBuilder.create().texOffs(0, 146).addBox(-1.0F, -8.5F, -3.5F, 2.0F, 9.0F, 7.0F, deform),
                PartPose.offsetAndRotation(3.2F, 0.4F, 8.4F, -2.04F, 0.0F, 0.62F));
        tail_4.addOrReplaceChild("t4_petal_dl_b_l",
                CubeListBuilder.create().texOffs(0, 146).mirror(true).addBox(-1.0F, -8.5F, -3.5F, 2.0F, 9.0F, 7.0F, deform),
                PartPose.offsetAndRotation(-3.2F, 0.4F, 8.4F, -2.04F, -0.0F, -0.62F));
        tail_4.addOrReplaceChild("t4_petal_dl_t_r",
                CubeListBuilder.create().texOffs(108, 177).addBox(-0.94F, -14.5F, -2.0F, 1.88F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(3.2F, 0.4F, 8.4F, -2.04F, 0.0F, 0.62F));
        tail_4.addOrReplaceChild("t4_petal_dl_t_l",
                CubeListBuilder.create().texOffs(108, 177).mirror(true).addBox(-0.94F, -14.5F, -2.0F, 1.88F, 7.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-3.2F, 0.4F, 8.4F, -2.04F, -0.0F, -0.62F));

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
