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

public class ThunderCagePillarModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(TeyvatBossesConstants.id("thunder_cage_pillar"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE = new ModelLayerLocation(TeyvatBossesConstants.id("thunder_cage_pillar"), "emissive");
    public static final String[] ALL_BONES = { "root" };

    private final ModelPart root;
    private final Map<String, ModelPart> bones = new HashMap<>();
    private final Map<String, PartPose> initialPoses = new HashMap<>();

    public ThunderCagePillarModel(ModelPart rootPart) {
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
    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.055F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = build_root(rootDef, inflate);
        return LayerDefinition.create(mesh, 256, 256);
    }
    private static PartDefinition build_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("root", CubeListBuilder.create()
                .texOffs(16, 2).addBox(-2.400F, -28.000F, -2.400F, 4.800F, 24.000F, 4.800F, new CubeDeformation(inflate + 0.002F))
                .texOffs(94, 2).addBox(-1.400F, -36.000F, -1.400F, 2.800F, 4.200F, 2.800F, new CubeDeformation(inflate + 0.008F))
                , PartPose.offset(0.000F, 24.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(2, 2).addBox(-1.400F, -14.000F, -1.400F, 2.800F, 28.000F, 2.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -16.000F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(38, 2).addBox(-3.200F, -2.100F, -3.200F, 6.400F, 4.200F, 6.400F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -2.100F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(66, 2).addBox(-3.200F, -2.100F, -3.200F, 6.400F, 4.200F, 6.400F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -29.900F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(156, 2).addBox(-4.200F, -0.800F, -1.200F, 8.400F, 1.600F, 2.400F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, -9.800F, 0.000F, -0.0000F, 0.4363F, -0.3142F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(108, 2).addBox(-4.200F, -0.800F, -1.200F, 8.400F, 1.600F, 2.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -16.800F, 0.000F, -0.0000F, 1.4835F, 0.3142F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(132, 2).addBox(-4.200F, -0.800F, -1.200F, 8.400F, 1.600F, 2.400F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -23.800F, 0.000F, -0.0000F, 2.5307F, -0.3142F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
