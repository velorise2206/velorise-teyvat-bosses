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

public class ThunderStrikeProbeModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(TeyvatBossesConstants.id("thunder_strike_probe"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE = new ModelLayerLocation(TeyvatBossesConstants.id("thunder_strike_probe"), "emissive");
    public static final String[] ALL_BONES = { "root" };

    private final ModelPart root;
    private final Map<String, ModelPart> bones = new HashMap<>();
    private final Map<String, PartPose> initialPoses = new HashMap<>();

    public ThunderStrikeProbeModel(ModelPart rootPart) {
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
                .texOffs(98, 2).addBox(-0.600F, -22.500F, -0.600F, 1.200F, 5.000F, 1.200F, new CubeDeformation(inflate + 0.002F))
                .texOffs(105, 2).addBox(-4.600F, -11.700F, -4.600F, 9.200F, 1.200F, 1.200F, new CubeDeformation(inflate + 0.000F))
                .texOffs(128, 2).addBox(-4.600F, -11.700F, 3.400F, 9.200F, 1.200F, 1.200F, new CubeDeformation(inflate + 0.002F))
                .texOffs(62, 2).addBox(-4.600F, -11.700F, -3.400F, 1.200F, 1.200F, 6.800F, new CubeDeformation(inflate + 0.004F))
                .texOffs(80, 2).addBox(3.400F, -11.700F, -3.400F, 1.200F, 1.200F, 6.800F, new CubeDeformation(inflate + 0.006F))
                , PartPose.offset(0.000F, 24.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(2, 2).addBox(-1.200F, -8.750F, -1.200F, 2.400F, 17.500F, 2.400F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -9.250F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(38, 2).addBox(-1.400F, -6.000F, -0.900F, 2.800F, 12.000F, 1.800F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -9.000F, -2.500F, -0.2094F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(50, 2).addBox(-1.400F, -6.000F, -0.900F, 2.800F, 12.000F, 1.800F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -9.000F, 2.500F, 0.2094F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(14, 2).addBox(-0.900F, -6.000F, -1.400F, 1.800F, 12.000F, 2.800F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-2.500F, -9.000F, 0.000F, -0.0000F, 0.0000F, 0.2094F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(26, 2).addBox(-0.900F, -6.000F, -1.400F, 1.800F, 12.000F, 2.800F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(2.500F, -9.000F, 0.000F, -0.0000F, 0.0000F, -0.2094F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
