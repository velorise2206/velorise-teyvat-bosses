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

public class HalfTulpaModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("half_tulpa"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE =
            new ModelLayerLocation(TeyvatBossesConstants.id("half_tulpa"), "emissive");
    public static final String[] ALL_BONES = { "root", "tail", "body", "head", "crest", "arm_l", "arm_r", "hand_l", "hand_r" };

    private final ModelPart root;
    private final Map<String, ModelPart> bones = new HashMap<>();
    private final Map<String, PartPose> initialPoses = new HashMap<>();

    public HalfTulpaModel(ModelPart rootPart) {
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

    }

    public void copyPoseFrom(HalfTulpaModel<?> other) {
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
        PartDefinition b_tail = build_tail(b_root, inflate);
        PartDefinition b_body = build_body(b_root, inflate);
        PartDefinition b_head = build_head(b_body, inflate);
        PartDefinition b_crest = build_crest(b_head, inflate);
        PartDefinition b_arm_l = build_arm_l(b_body, inflate);
        PartDefinition b_arm_r = build_arm_r(b_body, inflate);
        PartDefinition b_hand_l = build_hand_l(b_arm_l, inflate);
        PartDefinition b_hand_r = build_hand_r(b_arm_r, inflate);
        return LayerDefinition.create(mesh, 256, 256);
    }
    private static PartDefinition build_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("root", CubeListBuilder.create()
                , PartPose.offset(0.000F, 24.000F, 0.000F));
        return part;
    }
    private static PartDefinition build_tail(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("tail", CubeListBuilder.create()
                , PartPose.offset(0.000F, -5.000F, 1.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(122, 2).addBox(-3.800F, -2.800F, -3.800F, 7.600F, 5.600F, 7.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.200F, -0.100F, 0.2094F, 0.3927F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(102, 25).addBox(-2.600F, -2.400F, -2.600F, 5.200F, 4.800F, 5.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, 2.000F, 1.700F, 0.4189F, 0.7854F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(210, 25).addBox(-1.400F, -1.700F, -1.800F, 2.800F, 3.400F, 3.600F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 4.200F, 3.900F, 0.6283F, 0.0000F, 0.0000F));
        return part;
    }
    private static PartDefinition build_body(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("body", CubeListBuilder.create()
                , PartPose.offset(0.000F, -10.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(44, 2).addBox(-5.300F, -4.400F, -4.800F, 10.600F, 8.800F, 9.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.800F, -0.400F, -0.2443F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(2, 2).addBox(-4.400F, -4.800F, -5.300F, 8.800F, 9.600F, 10.600F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -2.000F, -0.400F, -0.2443F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(128, 25).addBox(-3.300F, -3.100F, -1.600F, 6.600F, 6.200F, 3.200F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -1.800F, -4.800F, -0.3142F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(30, 25).addBox(-2.800F, -2.200F, -3.100F, 5.600F, 4.400F, 6.200F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-6.800F, -5.800F, -1.200F, -0.2094F, -0.2793F, -0.3491F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(2, 25).addBox(-2.800F, -2.200F, -3.100F, 5.600F, 4.400F, 6.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(6.800F, -5.800F, -1.200F, -0.2094F, 0.2793F, 0.3491F));
        return part;
    }
    private static PartDefinition build_head(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("head", CubeListBuilder.create()
                , PartPose.offset(0.000F, -8.000F, -3.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(88, 2).addBox(-3.800F, -3.800F, -3.700F, 7.600F, 7.600F, 7.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.200F, -0.100F, -0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(80, 25).addBox(-3.000F, -3.700F, -1.600F, 6.000F, 7.400F, 3.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.400F, -3.100F, -0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(226, 25).addBox(-1.900F, -1.900F, -0.900F, 3.800F, 3.800F, 1.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, 0.200F, -4.300F, -0.1396F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(52, 39).addBox(-1.300F, -1.300F, -0.800F, 2.600F, 2.600F, 1.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, 0.200F, -4.700F, -0.1396F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(220, 2).addBox(-1.500F, -3.100F, -2.600F, 3.000F, 6.200F, 5.200F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-3.800F, -0.200F, -1.100F, -0.1396F, -0.3840F, 0.2443F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(200, 2).addBox(-1.500F, -3.100F, -2.600F, 3.000F, 6.200F, 5.200F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(3.800F, -0.200F, -1.100F, -0.1396F, 0.3840F, -0.2443F));
        return part;
    }
    private static PartDefinition build_crest(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("crest", CubeListBuilder.create()
                , PartPose.offset(0.000F, -5.000F, 1.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(58, 25).addBox(-1.800F, -2.700F, -2.700F, 3.600F, 5.400F, 5.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.200F, 0.100F, -0.4538F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(196, 25).addBox(-1.000F, -2.200F, -1.600F, 2.000F, 4.400F, 3.200F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -3.600F, 1.500F, -0.5585F, 0.0000F, 0.0000F));
        return part;
    }
    private static PartDefinition build_arm_l(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("arm_l", CubeListBuilder.create()
                , PartPose.offset(-7.000F, -4.000F, -1.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(178, 2).addBox(-2.300F, -3.600F, -2.400F, 4.600F, 7.200F, 4.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-1.600F, 2.400F, -0.600F, -0.1396F, -0.1396F, -0.4538F));
        return part;
    }
    private static PartDefinition build_arm_r(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("arm_r", CubeListBuilder.create()
                , PartPose.offset(7.000F, -4.000F, -1.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(156, 2).addBox(-2.300F, -3.600F, -2.400F, 4.600F, 7.200F, 4.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(1.600F, 2.400F, -0.600F, -0.1396F, 0.1396F, 0.4538F));
        return part;
    }
    private static PartDefinition build_hand_l(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("hand_l", CubeListBuilder.create()
                , PartPose.offset(-3.500F, 5.500F, -1.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(174, 25).addBox(-2.100F, -2.200F, -2.300F, 4.200F, 4.400F, 4.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-0.100F, 0.300F, -0.500F, -0.2094F, -0.1745F, -0.1745F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(42, 39).addBox(-0.900F, -1.700F, -0.900F, 1.800F, 3.400F, 1.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-0.700F, 3.300F, -1.700F, -0.3142F, -0.1745F, -0.1047F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(22, 39).addBox(-0.900F, -1.900F, -0.900F, 1.800F, 3.800F, 1.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-1.100F, 3.500F, 0.100F, 0.0000F, -0.1745F, -0.2443F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(2, 39).addBox(-0.800F, -1.600F, -0.800F, 1.600F, 3.200F, 1.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-0.500F, 3.100F, 1.700F, 0.2793F, -0.1745F, -0.3491F));
        return part;
    }
    private static PartDefinition build_hand_r(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("hand_r", CubeListBuilder.create()
                , PartPose.offset(3.500F, 5.500F, -1.500F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(152, 25).addBox(-2.100F, -2.200F, -2.300F, 4.200F, 4.400F, 4.600F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.100F, 0.300F, -0.500F, -0.2094F, 0.1745F, 0.1745F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(32, 39).addBox(-0.900F, -1.700F, -0.900F, 1.800F, 3.400F, 1.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.700F, 3.300F, -1.700F, -0.3142F, 0.1745F, 0.1047F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(12, 39).addBox(-0.900F, -1.900F, -0.900F, 1.800F, 3.800F, 1.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(1.100F, 3.500F, 0.100F, 0.0000F, 0.1745F, 0.2443F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(240, 25).addBox(-0.800F, -1.600F, -0.800F, 1.600F, 3.200F, 1.600F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.500F, 3.100F, 1.700F, 0.2793F, 0.1745F, 0.3491F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
