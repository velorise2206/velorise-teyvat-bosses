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

public class ThunderFeatherPlumeModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(TeyvatBossesConstants.id("thunder_feather_plume"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE = new ModelLayerLocation(TeyvatBossesConstants.id("thunder_feather_plume"), "emissive");
    public static final String[] ALL_BONES = { "root" };

    private final ModelPart root;
    private final Map<String, ModelPart> bones = new HashMap<>();
    private final Map<String, PartPose> initialPoses = new HashMap<>();

    public ThunderFeatherPlumeModel(ModelPart rootPart) {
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
                .texOffs(159, 2).addBox(-0.500F, -8.600F, -13.500F, 1.000F, 1.000F, 5.000F, new CubeDeformation(inflate + 0.002F))
                .texOffs(141, 2).addBox(-1.800F, -9.400F, 1.000F, 3.600F, 2.600F, 4.200F, new CubeDeformation(inflate + 0.004F))
                .texOffs(37, 2).addBox(-6.500F, -8.200F, -9.500F, 13.000F, 0.200F, 18.000F, new CubeDeformation(inflate + 0.006F))
                .texOffs(2, 2).addBox(-0.100F, -13.700F, -8.000F, 0.200F, 11.200F, 16.000F, new CubeDeformation(inflate + 0.008F))
                , PartPose.offset(0.000F, 24.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(101, 2).addBox(-0.900F, -0.900F, -8.500F, 1.800F, 1.800F, 17.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -8.100F, -0.500F, -0.0000F, 0.0000F, -0.7854F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
