// v6 Pro-Sculpted PrimoGeovishapModel (142 cubes/planes, 19 bones, 256x256 1:1 Box-UV)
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
                PartPose.offset(0.0F, -23.0F, 0.0F));

        PartDefinition torso = body.addOrReplaceChild("torso",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        torso.addOrReplaceChild("chest_core",
                CubeListBuilder.create().texOffs(0, 0).addBox(-13.0F, -8.0F, -9.5F, 26.0F, 16.0F, 19.0F, deform),
                PartPose.offsetAndRotation(0.0F, -6.5F, -7.2F, 0.36F, 0.0F, 0.0F));
        torso.addOrReplaceChild("chest_sternum",
                CubeListBuilder.create().texOffs(61, 132).addBox(-9.0F, -5.5F, -3.5F, 18.0F, 11.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.2F, -14.2F, 0.28F, 0.0F, 0.0F));
        torso.addOrReplaceChild("waist_abdomen",
                CubeListBuilder.create().texOffs(116, 0).addBox(-9.5F, -5.5F, -8.5F, 19.0F, 11.0F, 17.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.8F, 0.5F, 0.34F, 0.0F, 0.0F));
        torso.addOrReplaceChild("pelvis_core",
                CubeListBuilder.create().texOffs(0, 36).addBox(-9.0F, -5.5F, -7.5F, 18.0F, 11.0F, 15.0F, deform),
                PartPose.offsetAndRotation(0.0F, 2.8F, 9.5F, 0.24F, 0.0F, 0.0F));
        torso.addOrReplaceChild("flank_rib_r",
                CubeListBuilder.create().texOffs(104, 63).addBox(-2.5F, -4.5F, -7.0F, 5.0F, 9.0F, 14.0F, deform),
                PartPose.offsetAndRotation(11.2F, -3.5F, -2.0F, 0.38F, 0.14F, 0.24F));
        torso.addOrReplaceChild("flank_rib_l",
                CubeListBuilder.create().texOffs(104, 63).mirror(true).addBox(-2.5F, -4.5F, -7.0F, 5.0F, 9.0F, 14.0F, deform),
                PartPose.offsetAndRotation(-11.2F, -3.5F, -2.0F, 0.38F, -0.14F, -0.24F));
        torso.addOrReplaceChild("hip_plate_r",
                CubeListBuilder.create().texOffs(226, 110).addBox(-2.0F, -4.0F, -5.5F, 4.0F, 8.0F, 11.0F, deform),
                PartPose.offsetAndRotation(9.2F, 1.2F, 8.2F, 0.26F, 0.1F, 0.2F));
        torso.addOrReplaceChild("hip_plate_l",
                CubeListBuilder.create().texOffs(226, 110).mirror(true).addBox(-2.0F, -4.0F, -5.5F, 4.0F, 8.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-9.2F, 1.2F, 8.2F, 0.26F, -0.1F, -0.2F));
        torso.addOrReplaceChild("carapace_front",
                CubeListBuilder.create().texOffs(88, 36).addBox(-13.5F, -4.0F, -8.0F, 27.0F, 8.0F, 16.0F, deform),
                PartPose.offsetAndRotation(0.0F, -14.8F, -8.8F, 0.4F, 0.0F, 0.0F));
        torso.addOrReplaceChild("carapace_mid",
                CubeListBuilder.create().texOffs(56, 87).addBox(-11.5F, -3.5F, -7.0F, 23.0F, 7.0F, 14.0F, deform),
                PartPose.offsetAndRotation(0.0F, -10.2F, 2.5F, 0.52F, 0.0F, 0.0F));
        torso.addOrReplaceChild("carapace_rear",
                CubeListBuilder.create().texOffs(0, 132).addBox(-9.0F, -3.0F, -6.0F, 18.0F, 6.0F, 12.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.8F, 11.8F, 0.6F, 0.0F, 0.0F));
        torso.addOrReplaceChild("shld_cowl_r",
                CubeListBuilder.create().texOffs(131, 87).addBox(-5.0F, -4.0F, -6.5F, 10.0F, 8.0F, 13.0F, deform),
                PartPose.offsetAndRotation(13.2F, -12.0F, -9.8F, 0.3F, 0.16F, 0.34F));
        torso.addOrReplaceChild("shld_cowl_l",
                CubeListBuilder.create().texOffs(131, 87).mirror(true).addBox(-5.0F, -4.0F, -6.5F, 10.0F, 8.0F, 13.0F, deform),
                PartPose.offsetAndRotation(-13.2F, -12.0F, -9.8F, 0.3F, -0.16F, -0.34F));
        torso.addOrReplaceChild("spire_c1_sock",
                CubeListBuilder.create().texOffs(37, 168).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 6.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.0F, -16.8F, -4.0F, -0.42F, 0.0F, 0.0F));
        torso.addOrReplaceChild("spire_c1_xa",
                CubeListBuilder.create().texOffs(86, 110).addBox(-6.0F, -19.0F, 0.0F, 12.0F, 20.0F, 0.0F, deform),
                PartPose.offsetAndRotation(0.0F, -16.8F, -4.0F, -0.42F, 0.0F, 0.0F));
        torso.addOrReplaceChild("spire_c1_xb",
                CubeListBuilder.create().texOffs(91, 0).addBox(0.0F, -19.0F, -6.0F, 0.0F, 20.0F, 12.0F, deform),
                PartPose.offsetAndRotation(0.0F, -16.8F, -4.0F, -0.42F, 0.0F, 0.0F));
        torso.addOrReplaceChild("spire_c2_sock",
                CubeListBuilder.create().texOffs(69, 181).addBox(-2.5F, -4.0F, -2.5F, 5.0F, 5.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.0F, -11.4F, 4.8F, -0.58F, 0.0F, 0.0F));
        torso.addOrReplaceChild("spire_c2_xa",
                CubeListBuilder.create().texOffs(178, 132).addBox(-5.0F, -16.0F, 0.0F, 10.0F, 17.0F, 0.0F, deform),
                PartPose.offsetAndRotation(0.0F, -11.4F, 4.8F, -0.58F, 0.0F, 0.0F));
        torso.addOrReplaceChild("spire_c2_xb",
                CubeListBuilder.create().texOffs(212, 0).addBox(0.0F, -16.0F, -5.0F, 0.0F, 17.0F, 10.0F, deform),
                PartPose.offsetAndRotation(0.0F, -11.4F, 4.8F, -0.58F, 0.0F, 0.0F));
        torso.addOrReplaceChild("spire_c3_sock",
                CubeListBuilder.create().texOffs(23, 193).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.0F, -5.2F, 12.2F, -0.76F, 0.0F, 0.0F));
        torso.addOrReplaceChild("spire_c3_xa",
                CubeListBuilder.create().texOffs(205, 151).addBox(-4.0F, -12.0F, 0.0F, 8.0F, 13.0F, 0.0F, deform),
                PartPose.offsetAndRotation(0.0F, -5.2F, 12.2F, -0.76F, 0.0F, 0.0F));
        torso.addOrReplaceChild("spire_c3_xb",
                CubeListBuilder.create().texOffs(0, 110).addBox(0.0F, -12.0F, -4.0F, 0.0F, 13.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.0F, -5.2F, 12.2F, -0.76F, 0.0F, 0.0F));
        torso.addOrReplaceChild("spire_shld_sock_r",
                CubeListBuilder.create().texOffs(37, 168).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 6.0F, 6.0F, deform),
                PartPose.offsetAndRotation(9.4F, -15.8F, -6.0F, -0.32F, 0.0F, 0.48F));
        torso.addOrReplaceChild("spire_shld_sock_l",
                CubeListBuilder.create().texOffs(37, 168).mirror(true).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 6.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-9.4F, -15.8F, -6.0F, -0.32F, -0.0F, -0.48F));
        torso.addOrReplaceChild("spire_shld_xa_r",
                CubeListBuilder.create().texOffs(86, 110).addBox(-6.0F, -20.0F, 0.0F, 12.0F, 21.0F, 0.0F, deform),
                PartPose.offsetAndRotation(9.4F, -15.8F, -6.0F, -0.32F, 0.0F, 0.48F));
        torso.addOrReplaceChild("spire_shld_xa_l",
                CubeListBuilder.create().texOffs(86, 110).mirror(true).addBox(-6.0F, -20.0F, 0.0F, 12.0F, 21.0F, 0.0F, deform),
                PartPose.offsetAndRotation(-9.4F, -15.8F, -6.0F, -0.32F, -0.0F, -0.48F));
        torso.addOrReplaceChild("spire_shld_xb_r",
                CubeListBuilder.create().texOffs(91, 0).addBox(0.0F, -20.0F, -6.0F, 0.0F, 21.0F, 12.0F, deform),
                PartPose.offsetAndRotation(9.4F, -15.8F, -6.0F, -0.32F, 0.0F, 0.48F));
        torso.addOrReplaceChild("spire_shld_xb_l",
                CubeListBuilder.create().texOffs(91, 0).mirror(true).addBox(-0.0F, -20.0F, -6.0F, 0.0F, 21.0F, 12.0F, deform),
                PartPose.offsetAndRotation(-9.4F, -15.8F, -6.0F, -0.32F, -0.0F, -0.48F));
        torso.addOrReplaceChild("spire_mid_sock_r",
                CubeListBuilder.create().texOffs(69, 181).addBox(-2.5F, -4.0F, -2.5F, 5.0F, 5.0F, 5.0F, deform),
                PartPose.offsetAndRotation(8.8F, -10.8F, 2.6F, -0.5F, 0.0F, 0.56F));
        torso.addOrReplaceChild("spire_mid_sock_l",
                CubeListBuilder.create().texOffs(69, 181).mirror(true).addBox(-2.5F, -4.0F, -2.5F, 5.0F, 5.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-8.8F, -10.8F, 2.6F, -0.5F, -0.0F, -0.56F));
        torso.addOrReplaceChild("spire_mid_xa_r",
                CubeListBuilder.create().texOffs(178, 132).addBox(-5.0F, -16.0F, 0.0F, 10.0F, 17.0F, 0.0F, deform),
                PartPose.offsetAndRotation(8.8F, -10.8F, 2.6F, -0.5F, 0.0F, 0.56F));
        torso.addOrReplaceChild("spire_mid_xa_l",
                CubeListBuilder.create().texOffs(178, 132).mirror(true).addBox(-5.0F, -16.0F, 0.0F, 10.0F, 17.0F, 0.0F, deform),
                PartPose.offsetAndRotation(-8.8F, -10.8F, 2.6F, -0.5F, -0.0F, -0.56F));
        torso.addOrReplaceChild("spire_mid_xb_r",
                CubeListBuilder.create().texOffs(212, 0).addBox(0.0F, -16.0F, -5.0F, 0.0F, 17.0F, 10.0F, deform),
                PartPose.offsetAndRotation(8.8F, -10.8F, 2.6F, -0.5F, 0.0F, 0.56F));
        torso.addOrReplaceChild("spire_mid_xb_l",
                CubeListBuilder.create().texOffs(212, 0).mirror(true).addBox(-0.0F, -16.0F, -5.0F, 0.0F, 17.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-8.8F, -10.8F, 2.6F, -0.5F, -0.0F, -0.56F));
        torso.addOrReplaceChild("spire_rear_sock_r",
                CubeListBuilder.create().texOffs(23, 193).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(6.8F, -5.4F, 10.0F, -0.66F, 0.0F, 0.62F));
        torso.addOrReplaceChild("spire_rear_sock_l",
                CubeListBuilder.create().texOffs(23, 193).mirror(true).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-6.8F, -5.4F, 10.0F, -0.66F, -0.0F, -0.62F));
        torso.addOrReplaceChild("spire_rear_xa_r",
                CubeListBuilder.create().texOffs(205, 151).addBox(-4.0F, -12.0F, 0.0F, 8.0F, 13.0F, 0.0F, deform),
                PartPose.offsetAndRotation(6.8F, -5.4F, 10.0F, -0.66F, 0.0F, 0.62F));
        torso.addOrReplaceChild("spire_rear_xa_l",
                CubeListBuilder.create().texOffs(205, 151).mirror(true).addBox(-4.0F, -12.0F, 0.0F, 8.0F, 13.0F, 0.0F, deform),
                PartPose.offsetAndRotation(-6.8F, -5.4F, 10.0F, -0.66F, -0.0F, -0.62F));
        torso.addOrReplaceChild("spire_rear_xb_r",
                CubeListBuilder.create().texOffs(0, 110).addBox(0.0F, -12.0F, -4.0F, 0.0F, 13.0F, 8.0F, deform),
                PartPose.offsetAndRotation(6.8F, -5.4F, 10.0F, -0.66F, 0.0F, 0.62F));
        torso.addOrReplaceChild("spire_rear_xb_l",
                CubeListBuilder.create().texOffs(0, 110).mirror(true).addBox(-0.0F, -12.0F, -4.0F, 0.0F, 13.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-6.8F, -5.4F, 10.0F, -0.66F, -0.0F, -0.62F));

        PartDefinition neck = torso.addOrReplaceChild("neck",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -11.5F, -13.5F));
        neck.addOrReplaceChild("neck_core",
                CubeListBuilder.create().texOffs(0, 63).addBox(-8.0F, -5.5F, -6.0F, 16.0F, 11.0F, 12.0F, deform),
                PartPose.offsetAndRotation(0.0F, -0.5F, -1.0F, -0.1F, 0.0F, 0.0F));
        neck.addOrReplaceChild("neck_mane_hood",
                CubeListBuilder.create().texOffs(17, 110).addBox(-10.5F, -3.5F, -6.5F, 21.0F, 7.0F, 13.0F, deform),
                PartPose.offsetAndRotation(0.0F, -6.2F, -0.2F, 0.3F, 0.0F, 0.0F));
        neck.addOrReplaceChild("mane_up_root_r",
                CubeListBuilder.create().texOffs(218, 168).addBox(-2.0F, -5.0F, -2.5F, 4.0F, 6.0F, 5.0F, deform),
                PartPose.offsetAndRotation(6.2F, -6.5F, -1.2F, -0.36F, 0.26F, 0.44F));
        neck.addOrReplaceChild("mane_up_root_l",
                CubeListBuilder.create().texOffs(218, 168).mirror(true).addBox(-2.0F, -5.0F, -2.5F, 4.0F, 6.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-6.2F, -6.5F, -1.2F, -0.36F, -0.26F, -0.44F));
        neck.addOrReplaceChild("mane_up_fin_a_r",
                CubeListBuilder.create().texOffs(155, 132).addBox(-5.5F, -16.0F, 0.0F, 11.0F, 17.0F, 0.0F, deform),
                PartPose.offsetAndRotation(6.4F, -6.8F, -1.2F, -0.36F, 0.26F, 0.44F));
        neck.addOrReplaceChild("mane_up_fin_a_l",
                CubeListBuilder.create().texOffs(155, 132).mirror(true).addBox(-5.5F, -16.0F, 0.0F, 11.0F, 17.0F, 0.0F, deform),
                PartPose.offsetAndRotation(-6.4F, -6.8F, -1.2F, -0.36F, -0.26F, -0.44F));
        neck.addOrReplaceChild("mane_up_fin_b_r",
                CubeListBuilder.create().texOffs(189, 0).addBox(0.0F, -16.0F, -5.5F, 0.0F, 17.0F, 11.0F, deform),
                PartPose.offsetAndRotation(6.4F, -6.8F, -1.2F, -0.36F, 0.26F, 0.44F));
        neck.addOrReplaceChild("mane_up_fin_b_l",
                CubeListBuilder.create().texOffs(189, 0).mirror(true).addBox(-0.0F, -16.0F, -5.5F, 0.0F, 17.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-6.4F, -6.8F, -1.2F, -0.36F, -0.26F, -0.44F));
        neck.addOrReplaceChild("mane_mid_root_r",
                CubeListBuilder.create().texOffs(90, 181).addBox(-2.0F, -4.5F, -2.5F, 4.0F, 5.0F, 5.0F, deform),
                PartPose.offsetAndRotation(8.8F, -3.2F, -1.8F, -0.26F, 0.22F, 0.86F));
        neck.addOrReplaceChild("mane_mid_root_l",
                CubeListBuilder.create().texOffs(90, 181).mirror(true).addBox(-2.0F, -4.5F, -2.5F, 4.0F, 5.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-8.8F, -3.2F, -1.8F, -0.26F, -0.22F, -0.86F));
        neck.addOrReplaceChild("mane_mid_fin_a_r",
                CubeListBuilder.create().texOffs(33, 151).addBox(-5.0F, -14.0F, 0.0F, 10.0F, 15.0F, 0.0F, deform),
                PartPose.offsetAndRotation(9.0F, -3.4F, -1.8F, -0.26F, 0.22F, 0.86F));
        neck.addOrReplaceChild("mane_mid_fin_a_l",
                CubeListBuilder.create().texOffs(33, 151).mirror(true).addBox(-5.0F, -14.0F, 0.0F, 10.0F, 15.0F, 0.0F, deform),
                PartPose.offsetAndRotation(-9.0F, -3.4F, -1.8F, -0.26F, -0.22F, -0.86F));
        neck.addOrReplaceChild("mane_mid_fin_b_r",
                CubeListBuilder.create().texOffs(67, 36).addBox(0.0F, -14.0F, -5.0F, 0.0F, 15.0F, 10.0F, deform),
                PartPose.offsetAndRotation(9.0F, -3.4F, -1.8F, -0.26F, 0.22F, 0.86F));
        neck.addOrReplaceChild("mane_mid_fin_b_l",
                CubeListBuilder.create().texOffs(67, 36).mirror(true).addBox(-0.0F, -14.0F, -5.0F, 0.0F, 15.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-9.0F, -3.4F, -1.8F, -0.26F, -0.22F, -0.86F));
        neck.addOrReplaceChild("mane_low_fin_a_r",
                CubeListBuilder.create().texOffs(112, 168).addBox(-4.5F, -11.0F, 0.0F, 9.0F, 12.0F, 0.0F, deform),
                PartPose.offsetAndRotation(8.6F, 0.8F, -2.4F, -0.16F, 0.22F, 1.24F));
        neck.addOrReplaceChild("mane_low_fin_a_l",
                CubeListBuilder.create().texOffs(112, 168).mirror(true).addBox(-4.5F, -11.0F, 0.0F, 9.0F, 12.0F, 0.0F, deform),
                PartPose.offsetAndRotation(-8.6F, 0.8F, -2.4F, -0.16F, -0.22F, -1.24F));
        neck.addOrReplaceChild("mane_low_fin_b_r",
                CubeListBuilder.create().texOffs(225, 87).addBox(0.0F, -11.0F, -4.5F, 0.0F, 12.0F, 9.0F, deform),
                PartPose.offsetAndRotation(8.6F, 0.8F, -2.4F, -0.16F, 0.22F, 1.24F));
        neck.addOrReplaceChild("mane_low_fin_b_l",
                CubeListBuilder.create().texOffs(225, 87).mirror(true).addBox(-0.0F, -11.0F, -4.5F, 0.0F, 12.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-8.6F, 0.8F, -2.4F, -0.16F, -0.22F, -1.24F));

        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -2.0F, -5.8F));
        head.addOrReplaceChild("skull",
                CubeListBuilder.create().texOffs(136, 110).addBox(-6.5F, -4.0F, -5.5F, 13.0F, 8.0F, 11.0F, deform),
                PartPose.offsetAndRotation(0.0F, -0.8F, -2.2F, 0.1F, 0.0F, 0.0F));
        head.addOrReplaceChild("cheek_armor_r",
                CubeListBuilder.create().texOffs(182, 151).addBox(-1.5F, -2.5F, -4.0F, 3.0F, 5.0F, 8.0F, deform),
                PartPose.offsetAndRotation(6.2F, 0.4F, -1.8F, 0.14F, 0.34F, 0.18F));
        head.addOrReplaceChild("cheek_armor_l",
                CubeListBuilder.create().texOffs(182, 151).mirror(true).addBox(-1.5F, -2.5F, -4.0F, 3.0F, 5.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-6.2F, 0.4F, -1.8F, 0.14F, -0.34F, -0.18F));
        head.addOrReplaceChild("cheek_fin_r",
                CubeListBuilder.create().texOffs(112, 168).addBox(-4.0F, -8.5F, 0.0F, 8.0F, 9.0F, 0.0F, deform),
                PartPose.offsetAndRotation(7.2F, 0.2F, 0.5F, -0.15F, 0.45F, 0.65F));
        head.addOrReplaceChild("cheek_fin_l",
                CubeListBuilder.create().texOffs(112, 168).mirror(true).addBox(-4.0F, -8.5F, 0.0F, 8.0F, 9.0F, 0.0F, deform),
                PartPose.offsetAndRotation(-7.2F, 0.2F, 0.5F, -0.15F, -0.45F, -0.65F));
        head.addOrReplaceChild("snout",
                CubeListBuilder.create().texOffs(166, 168).addBox(-4.0F, -2.0F, -4.5F, 8.0F, 4.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.5F, -8.4F, 0.18F, 0.0F, 0.0F));
        head.addOrReplaceChild("snout_tip",
                CubeListBuilder.create().texOffs(57, 193).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, deform),
                PartPose.offsetAndRotation(0.0F, 1.0F, -12.6F, 0.34F, 0.0F, 0.0F));
        head.addOrReplaceChild("snout_ridge",
                CubeListBuilder.create().texOffs(46, 181).addBox(-2.0F, -1.5F, -4.0F, 4.0F, 3.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, -1.4F, -8.8F, 0.26F, 0.0F, 0.0F));
        head.addOrReplaceChild("upper_canine_r",
                CubeListBuilder.create().texOffs(89, 193).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 3.0F, 2.0F, deform),
                PartPose.offsetAndRotation(2.9F, 2.3F, -11.0F, 0.14F, 0.0F, -0.08F));
        head.addOrReplaceChild("upper_canine_l",
                CubeListBuilder.create().texOffs(89, 193).mirror(true).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 3.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-2.9F, 2.3F, -11.0F, 0.14F, -0.0F, 0.08F));
        head.addOrReplaceChild("upper_fangs",
                CubeListBuilder.create().texOffs(192, 181).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 2.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.0F, 2.5F, -8.2F, 0.16F, 0.0F, 0.0F));
        head.addOrReplaceChild("brow_crest_r",
                CubeListBuilder.create().texOffs(62, 168).addBox(-1.5F, -1.5F, -4.5F, 3.0F, 3.0F, 9.0F, deform),
                PartPose.offsetAndRotation(4.2F, -3.0F, -5.0F, 0.3F, 0.36F, -0.42F));
        head.addOrReplaceChild("brow_crest_l",
                CubeListBuilder.create().texOffs(62, 168).mirror(true).addBox(-1.5F, -1.5F, -4.5F, 3.0F, 3.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-4.2F, -3.0F, -5.0F, 0.3F, -0.36F, 0.42F));
        head.addOrReplaceChild("brow_horn_fin_r",
                CubeListBuilder.create().texOffs(237, 168).addBox(-3.5F, -10.0F, 0.0F, 7.0F, 11.0F, 0.0F, deform),
                PartPose.offsetAndRotation(5.6F, -5.2F, 0.4F, -0.62F, 0.36F, 0.38F));
        head.addOrReplaceChild("brow_horn_fin_l",
                CubeListBuilder.create().texOffs(237, 168).mirror(true).addBox(-3.5F, -10.0F, 0.0F, 7.0F, 11.0F, 0.0F, deform),
                PartPose.offsetAndRotation(-5.6F, -5.2F, 0.4F, -0.62F, -0.36F, -0.38F));
        head.addOrReplaceChild("crown_root",
                CubeListBuilder.create().texOffs(40, 193).addBox(-2.0F, -3.5F, -2.0F, 4.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.0F, -4.5F, -0.6F, -0.42F, 0.0F, 0.0F));
        head.addOrReplaceChild("crown_fin_a",
                CubeListBuilder.create().texOffs(37, 87).addBox(0.0F, -12.0F, -4.5F, 0.0F, 13.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.0F, -4.8F, -0.6F, -0.46F, 0.0F, 0.0F));
        head.addOrReplaceChild("crown_fin_b",
                CubeListBuilder.create().texOffs(112, 168).addBox(-4.0F, -12.0F, 0.0F, 8.0F, 13.0F, 0.0F, deform),
                PartPose.offsetAndRotation(0.0F, -4.8F, -0.6F, -0.46F, 0.0F, 0.0F));

        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 3.3F, -1.0F));
        jaw.addOrReplaceChild("jaw_armor",
                CubeListBuilder.create().texOffs(110, 151).addBox(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F, deform),
                PartPose.offsetAndRotation(0.0F, 1.3F, -5.4F, -0.02F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("chin_prow",
                CubeListBuilder.create().texOffs(0, 193).addBox(-3.0F, -1.5F, -2.5F, 6.0F, 3.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.0F, 2.2F, -10.2F, -0.28F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("jaw_maw",
                CubeListBuilder.create().texOffs(131, 168).addBox(-4.0F, -1.0F, -4.5F, 8.0F, 2.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.0F, -0.3F, -5.2F, 0.02F, 0.0F, 0.0F));
        jaw.addOrReplaceChild("lower_canine_r",
                CubeListBuilder.create().texOffs(98, 193).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 3.0F, 2.0F, deform),
                PartPose.offsetAndRotation(2.6F, -1.1F, -9.0F, -0.2F, 0.0F, 0.08F));
        jaw.addOrReplaceChild("lower_canine_l",
                CubeListBuilder.create().texOffs(98, 193).mirror(true).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 3.0F, 2.0F, deform),
                PartPose.offsetAndRotation(-2.6F, -1.1F, -9.0F, -0.2F, -0.0F, -0.08F));
        jaw.addOrReplaceChild("lower_fangs",
                CubeListBuilder.create().texOffs(219, 181).addBox(-3.0F, 0.0F, -3.5F, 6.0F, 2.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.0F, -5.8F, 0.0F, 0.0F, 0.0F));

        PartDefinition arm_left = torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create(),
                PartPose.offset(-14.5F, -6.5F, -10.5F));
        arm_left.addOrReplaceChild("deltoid_l",
                CubeListBuilder.create().texOffs(162, 63).mirror(true).addBox(-5.5F, -5.0F, -5.5F, 11.0F, 11.0F, 11.0F, deform),
                PartPose.offsetAndRotation(0.4F, 1.2F, 0.5F, -0.18F, -0.0F, -0.16F));
        arm_left.addOrReplaceChild("bicep_l",
                CubeListBuilder.create().texOffs(0, 87).mirror(true).addBox(-4.5F, -6.5F, -4.5F, 9.0F, 13.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-1.4F, 7.6F, 1.2F, -0.24F, -0.0F, -0.12F));
        arm_left.addOrReplaceChild("elbow_blade_l",
                CubeListBuilder.create().texOffs(109, 181).mirror(true).addBox(-1.5F, -5.0F, -2.0F, 3.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(-4.2F, 9.4F, 3.6F, -0.54F, -0.22F, -0.34F));
        arm_left.addOrReplaceChild("elbow_fin_l",
                CubeListBuilder.create().texOffs(0, 181).mirror(true).addBox(-3.5F, -10.5F, 0.0F, 7.0F, 11.0F, 0.0F, deform),
                PartPose.offsetAndRotation(-4.5F, 9.2F, 4.0F, -0.56F, -0.24F, -0.36F));

        PartDefinition forearm_left = arm_left.addOrReplaceChild("forearm_left",
                CubeListBuilder.create(),
                PartPose.offset(-2.5F, 13.0F, -1.0F));
        forearm_left.addOrReplaceChild("gauntlet_l",
                CubeListBuilder.create().texOffs(57, 63).mirror(true).addBox(-6.0F, -6.0F, -5.5F, 12.0F, 12.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-0.8F, 3.2F, -0.6F, 0.26F, 0.08F, 0.06F));
        forearm_left.addOrReplaceChild("gauntlet_shield_l",
                CubeListBuilder.create().texOffs(111, 110).mirror(true).addBox(-1.5F, -5.5F, -4.5F, 3.0F, 11.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-5.6F, 3.4F, -0.8F, 0.28F, 0.1F, -0.22F));
        forearm_left.addOrReplaceChild("wrist_glow_l",
                CubeListBuilder.create().texOffs(0, 168).mirror(true).addBox(-4.5F, -1.5F, -4.5F, 9.0F, 3.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-0.6F, 8.8F, -2.4F, 0.14F, -0.0F, 0.04F));
        forearm_left.addOrReplaceChild("knuckle_fist_l",
                CubeListBuilder.create().texOffs(112, 132).mirror(true).addBox(-5.5F, -4.0F, -5.0F, 11.0F, 8.0F, 10.0F, deform),
                PartPose.offsetAndRotation(-0.4F, 12.6F, -3.6F, 0.04F, 0.12F, 0.04F));
        forearm_left.addOrReplaceChild("fist_knuckles_l",
                CubeListBuilder.create().texOffs(15, 181).mirror(true).addBox(-5.0F, -2.5F, -2.5F, 10.0F, 5.0F, 5.0F, deform),
                PartPose.offsetAndRotation(-0.4F, 14.0F, -7.8F, 0.36F, 0.12F, 0.04F));
        forearm_left.addOrReplaceChild("fist_thumb_l",
                CubeListBuilder.create().texOffs(197, 168).mirror(true).addBox(-2.0F, -2.5F, -3.5F, 4.0F, 5.0F, 6.0F, deform),
                PartPose.offsetAndRotation(5.6F, 13.6F, -4.2F, 0.18F, -0.72F, -0.14F));

        PartDefinition arm_right = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create(),
                PartPose.offset(14.5F, -6.5F, -10.5F));
        arm_right.addOrReplaceChild("deltoid_r",
                CubeListBuilder.create().texOffs(162, 63).addBox(-5.5F, -5.0F, -5.5F, 11.0F, 11.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-0.4F, 1.2F, 0.5F, -0.18F, 0.0F, 0.16F));
        arm_right.addOrReplaceChild("bicep_r",
                CubeListBuilder.create().texOffs(0, 87).addBox(-4.5F, -6.5F, -4.5F, 9.0F, 13.0F, 9.0F, deform),
                PartPose.offsetAndRotation(1.4F, 7.6F, 1.2F, -0.24F, 0.0F, 0.12F));
        arm_right.addOrReplaceChild("elbow_blade_r",
                CubeListBuilder.create().texOffs(109, 181).addBox(-1.5F, -5.0F, -2.0F, 3.0F, 6.0F, 4.0F, deform),
                PartPose.offsetAndRotation(4.2F, 9.4F, 3.6F, -0.54F, 0.22F, 0.34F));
        arm_right.addOrReplaceChild("elbow_fin_r",
                CubeListBuilder.create().texOffs(0, 181).addBox(-3.5F, -10.5F, 0.0F, 7.0F, 11.0F, 0.0F, deform),
                PartPose.offsetAndRotation(4.5F, 9.2F, 4.0F, -0.56F, 0.24F, 0.36F));

        PartDefinition forearm_right = arm_right.addOrReplaceChild("forearm_right",
                CubeListBuilder.create(),
                PartPose.offset(2.5F, 13.0F, -1.0F));
        forearm_right.addOrReplaceChild("gauntlet_r",
                CubeListBuilder.create().texOffs(57, 63).addBox(-6.0F, -6.0F, -5.5F, 12.0F, 12.0F, 11.0F, deform),
                PartPose.offsetAndRotation(0.8F, 3.2F, -0.6F, 0.26F, -0.08F, -0.06F));
        forearm_right.addOrReplaceChild("gauntlet_shield_r",
                CubeListBuilder.create().texOffs(111, 110).addBox(-1.5F, -5.5F, -4.5F, 3.0F, 11.0F, 9.0F, deform),
                PartPose.offsetAndRotation(5.6F, 3.4F, -0.8F, 0.28F, -0.1F, 0.22F));
        forearm_right.addOrReplaceChild("wrist_glow_r",
                CubeListBuilder.create().texOffs(0, 168).addBox(-4.5F, -1.5F, -4.5F, 9.0F, 3.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.6F, 8.8F, -2.4F, 0.14F, 0.0F, -0.04F));
        forearm_right.addOrReplaceChild("knuckle_fist_r",
                CubeListBuilder.create().texOffs(112, 132).addBox(-5.5F, -4.0F, -5.0F, 11.0F, 8.0F, 10.0F, deform),
                PartPose.offsetAndRotation(0.4F, 12.6F, -3.6F, 0.04F, -0.12F, -0.04F));
        forearm_right.addOrReplaceChild("fist_knuckles_r",
                CubeListBuilder.create().texOffs(15, 181).addBox(-5.0F, -2.5F, -2.5F, 10.0F, 5.0F, 5.0F, deform),
                PartPose.offsetAndRotation(0.4F, 14.0F, -7.8F, 0.36F, -0.12F, -0.04F));
        forearm_right.addOrReplaceChild("fist_thumb_r",
                CubeListBuilder.create().texOffs(197, 168).addBox(-2.0F, -2.5F, -3.5F, 4.0F, 5.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-5.6F, 13.6F, -4.2F, 0.18F, 0.72F, 0.14F));

        PartDefinition leg_left = torso.addOrReplaceChild("leg_left",
                CubeListBuilder.create(),
                PartPose.offset(-11.5F, 4.5F, 10.5F));
        leg_left.addOrReplaceChild("thigh_l",
                CubeListBuilder.create().texOffs(207, 63).mirror(true).addBox(-5.5F, -5.5F, -5.5F, 11.0F, 11.0F, 11.0F, deform),
                PartPose.offsetAndRotation(0.4F, 2.4F, -0.4F, 0.22F, 0.08F, -0.08F));
        leg_left.addOrReplaceChild("knee_guard_l",
                CubeListBuilder.create().texOffs(151, 151).mirror(true).addBox(-4.5F, -3.5F, -3.0F, 9.0F, 7.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-0.6F, 5.8F, -3.8F, -0.26F, 0.1F, -0.06F));
        leg_left.addOrReplaceChild("knee_fin_l",
                CubeListBuilder.create().texOffs(237, 168).mirror(true).addBox(-3.0F, -8.0F, 0.0F, 6.0F, 9.0F, 0.0F, deform),
                PartPose.offsetAndRotation(-4.0F, 4.8F, -1.8F, -0.36F, -0.24F, -0.44F));

        PartDefinition shin_left = leg_left.addOrReplaceChild("shin_left",
                CubeListBuilder.create(),
                PartPose.offset(-1.0F, 7.2F, 1.5F));
        shin_left.addOrReplaceChild("shin_l",
                CubeListBuilder.create().texOffs(214, 132).mirror(true).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(-0.2F, 3.0F, 0.0F, -0.2F, -0.0F, -0.06F));
        shin_left.addOrReplaceChild("foot_l",
                CubeListBuilder.create().texOffs(54, 151).mirror(true).addBox(-4.5F, -2.5F, -4.5F, 9.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-0.2F, 8.2F, -2.2F, 0.0F, 0.06F, -0.0F));
        shin_left.addOrReplaceChild("toe_in_l",
                CubeListBuilder.create().texOffs(158, 181).mirror(true).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(2.2F, 9.2F, -5.2F, 0.12F, -0.38F, -0.0F));
        shin_left.addOrReplaceChild("toe_mid_l",
                CubeListBuilder.create().texOffs(139, 181).mirror(true).addBox(-1.5F, -1.5F, -5.5F, 3.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-0.2F, 9.2F, -5.6F, 0.1F, 0.04F, -0.0F));
        shin_left.addOrReplaceChild("toe_out_l",
                CubeListBuilder.create().texOffs(175, 181).mirror(true).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-2.4F, 9.2F, -5.0F, 0.12F, 0.42F, -0.0F));

        PartDefinition leg_right = torso.addOrReplaceChild("leg_right",
                CubeListBuilder.create(),
                PartPose.offset(11.5F, 4.5F, 10.5F));
        leg_right.addOrReplaceChild("thigh_r",
                CubeListBuilder.create().texOffs(207, 63).addBox(-5.5F, -5.5F, -5.5F, 11.0F, 11.0F, 11.0F, deform),
                PartPose.offsetAndRotation(-0.4F, 2.4F, -0.4F, 0.22F, -0.08F, 0.08F));
        leg_right.addOrReplaceChild("knee_guard_r",
                CubeListBuilder.create().texOffs(151, 151).addBox(-4.5F, -3.5F, -3.0F, 9.0F, 7.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.6F, 5.8F, -3.8F, -0.26F, -0.1F, 0.06F));
        leg_right.addOrReplaceChild("knee_fin_r",
                CubeListBuilder.create().texOffs(237, 168).addBox(-3.0F, -8.0F, 0.0F, 6.0F, 9.0F, 0.0F, deform),
                PartPose.offsetAndRotation(4.0F, 4.8F, -1.8F, -0.36F, 0.24F, 0.44F));

        PartDefinition shin_right = leg_right.addOrReplaceChild("shin_right",
                CubeListBuilder.create(),
                PartPose.offset(1.0F, 7.2F, 1.5F));
        shin_right.addOrReplaceChild("shin_r",
                CubeListBuilder.create().texOffs(214, 132).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.2F, 3.0F, 0.0F, -0.2F, 0.0F, 0.06F));
        shin_right.addOrReplaceChild("foot_r",
                CubeListBuilder.create().texOffs(54, 151).addBox(-4.5F, -2.5F, -4.5F, 9.0F, 5.0F, 9.0F, deform),
                PartPose.offsetAndRotation(0.2F, 8.2F, -2.2F, 0.0F, -0.06F, 0.0F));
        shin_right.addOrReplaceChild("toe_in_r",
                CubeListBuilder.create().texOffs(158, 181).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(-2.2F, 9.2F, -5.2F, 0.12F, 0.38F, 0.0F));
        shin_right.addOrReplaceChild("toe_mid_r",
                CubeListBuilder.create().texOffs(139, 181).addBox(-1.5F, -1.5F, -5.5F, 3.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(0.2F, 9.2F, -5.6F, 0.1F, -0.04F, 0.0F));
        shin_right.addOrReplaceChild("toe_out_r",
                CubeListBuilder.create().texOffs(175, 181).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 3.0F, 6.0F, deform),
                PartPose.offsetAndRotation(2.4F, 9.2F, -5.0F, 0.12F, -0.42F, 0.0F));

        PartDefinition tail_1 = torso.addOrReplaceChild("tail_1",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 5.5F, 16.0F));
        tail_1.addOrReplaceChild("t1_body",
                CubeListBuilder.create().texOffs(175, 36).addBox(-6.0F, -4.5F, -4.0F, 12.0F, 9.0F, 15.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.2F, 2.5F, 0.12F, 0.0F, 0.0F));
        tail_1.addOrReplaceChild("t1_sp_sock",
                CubeListBuilder.create().texOffs(23, 193).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 4.0F, 4.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.6F, 5.2F, -0.65F, 0.0F, 0.0F));
        tail_1.addOrReplaceChild("t1_sp_xa",
                CubeListBuilder.create().texOffs(205, 151).addBox(-4.0F, -11.0F, 0.0F, 8.0F, 12.0F, 0.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.6F, 5.2F, -0.65F, 0.0F, 0.0F));
        tail_1.addOrReplaceChild("t1_sp_xb",
                CubeListBuilder.create().texOffs(0, 110).addBox(0.0F, -11.0F, -4.0F, 0.0F, 12.0F, 8.0F, deform),
                PartPose.offsetAndRotation(0.0F, -3.6F, 5.2F, -0.65F, 0.0F, 0.0F));
        tail_1.addOrReplaceChild("t1_flank_fin_r",
                CubeListBuilder.create().texOffs(237, 168).addBox(-3.5F, -9.0F, 0.0F, 7.0F, 10.0F, 0.0F, deform),
                PartPose.offsetAndRotation(5.8F, -0.8F, 5.5F, -0.28F, 0.56F, 1.15F));
        tail_1.addOrReplaceChild("t1_flank_fin_l",
                CubeListBuilder.create().texOffs(237, 168).mirror(true).addBox(-3.5F, -9.0F, 0.0F, 7.0F, 10.0F, 0.0F, deform),
                PartPose.offsetAndRotation(-5.8F, -0.8F, 5.5F, -0.28F, -0.56F, -1.15F));

        PartDefinition tail_2 = tail_1.addOrReplaceChild("tail_2",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 1.8F, 10.5F));
        tail_2.addOrReplaceChild("t2_body",
                CubeListBuilder.create().texOffs(178, 87).addBox(-4.5F, -3.5F, -3.5F, 9.0F, 7.0F, 14.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.2F, 2.5F, 0.1F, 0.0F, 0.0F));
        tail_2.addOrReplaceChild("t2_sp_sock",
                CubeListBuilder.create().texOffs(76, 193).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 3.0F, 3.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.8F, 5.2F, -0.7F, 0.0F, 0.0F));
        tail_2.addOrReplaceChild("t2_sp_xa",
                CubeListBuilder.create().texOffs(124, 181).addBox(-3.5F, -9.0F, 0.0F, 7.0F, 10.0F, 0.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.8F, 5.2F, -0.7F, 0.0F, 0.0F));
        tail_2.addOrReplaceChild("t2_sp_xb",
                CubeListBuilder.create().texOffs(199, 132).addBox(0.0F, -9.0F, -3.5F, 0.0F, 10.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.8F, 5.2F, -0.7F, 0.0F, 0.0F));
        tail_2.addOrReplaceChild("t2_flank_fin_r",
                CubeListBuilder.create().texOffs(237, 168).addBox(-3.0F, -7.5F, 0.0F, 6.0F, 8.0F, 0.0F, deform),
                PartPose.offsetAndRotation(4.5F, -0.6F, 5.2F, -0.3F, 0.58F, 1.18F));
        tail_2.addOrReplaceChild("t2_flank_fin_l",
                CubeListBuilder.create().texOffs(237, 168).mirror(true).addBox(-3.0F, -7.5F, 0.0F, 6.0F, 8.0F, 0.0F, deform),
                PartPose.offsetAndRotation(-4.5F, -0.6F, 5.2F, -0.3F, -0.58F, -1.18F));

        PartDefinition tail_3 = tail_2.addOrReplaceChild("tail_3",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 1.2F, 10.5F));
        tail_3.addOrReplaceChild("t3_body",
                CubeListBuilder.create().texOffs(185, 110).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 6.0F, 13.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.2F, 2.5F, 0.08F, 0.0F, 0.0F));
        tail_3.addOrReplaceChild("t3_sp_sock",
                CubeListBuilder.create().texOffs(76, 193).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 3.0F, 3.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.2F, 4.8F, -0.74F, 0.0F, 0.0F));
        tail_3.addOrReplaceChild("t3_sp_xa",
                CubeListBuilder.create().texOffs(124, 181).addBox(-3.5F, -8.0F, 0.0F, 7.0F, 9.0F, 0.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.2F, 4.8F, -0.74F, 0.0F, 0.0F));
        tail_3.addOrReplaceChild("t3_sp_xb",
                CubeListBuilder.create().texOffs(199, 132).addBox(0.0F, -8.0F, -3.5F, 0.0F, 9.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.2F, 4.8F, -0.74F, 0.0F, 0.0F));

        PartDefinition tail_4 = tail_3.addOrReplaceChild("tail_4",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.8F, 10.0F));
        tail_4.addOrReplaceChild("t4_shaft",
                CubeListBuilder.create().texOffs(0, 151).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 10.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.5F, 0.0F, 0.0F, 0.0F));
        tail_4.addOrReplaceChild("t4_crystal_core",
                CubeListBuilder.create().texOffs(87, 168).addBox(-2.5F, -2.5F, -3.0F, 5.0F, 5.0F, 7.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.0F, 10.2F, 0.0F, 0.0F, 0.7854F));
        tail_4.addOrReplaceChild("t4_tip_a",
                CubeListBuilder.create().texOffs(178, 132).addBox(-5.0F, -13.0F, 0.0F, 10.0F, 14.0F, 0.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.0F, 10.5F, -1.5708F, 0.7854F, 0.0F));
        tail_4.addOrReplaceChild("t4_tip_b",
                CubeListBuilder.create().texOffs(212, 0).addBox(0.0F, -13.0F, -5.0F, 0.0F, 14.0F, 10.0F, deform),
                PartPose.offsetAndRotation(0.0F, 0.0F, 10.5F, -1.5708F, 0.7854F, 0.0F));
        tail_4.addOrReplaceChild("t4_petal_u",
                CubeListBuilder.create().texOffs(91, 151).addBox(-4.5F, -13.0F, 0.0F, 9.0F, 14.0F, 0.0F, deform),
                PartPose.offsetAndRotation(0.0F, -2.6F, 6.8F, -1.12F, 0.0F, 0.0F));
        tail_4.addOrReplaceChild("t4_petal_d",
                CubeListBuilder.create().texOffs(91, 151).addBox(-4.5F, -13.0F, 0.0F, 9.0F, 14.0F, 0.0F, deform),
                PartPose.offsetAndRotation(0.0F, 2.6F, 6.8F, -2.02F, 0.0F, 0.0F));
        tail_4.addOrReplaceChild("t4_petal_s_r",
                CubeListBuilder.create().texOffs(143, 63).addBox(0.0F, -13.0F, -4.5F, 0.0F, 14.0F, 9.0F, deform),
                PartPose.offsetAndRotation(2.6F, 0.0F, 6.8F, -1.5708F, 0.0F, 0.45F));
        tail_4.addOrReplaceChild("t4_petal_s_l",
                CubeListBuilder.create().texOffs(143, 63).mirror(true).addBox(-0.0F, -13.0F, -4.5F, 0.0F, 14.0F, 9.0F, deform),
                PartPose.offsetAndRotation(-2.6F, 0.0F, 6.8F, -1.5708F, -0.0F, -0.45F));

        PartDefinition fx_anchor = body.addOrReplaceChild("fx_anchor",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -12.5F, -39.0F));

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
