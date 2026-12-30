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

/**
 * Native Mojang hierarchical model for Anemo Hypostasis (Beth).
 * Built around 8 rune-carved outer shell cubes (2x2x2 dormant cube), a glowing faceted
 * Anemo crystal core, a rotating wireframe cage, and 4 orbiting mini energy cubes.
 */
public class AnemoHypostasisModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("anemo_hypostasis"), "main");

    public final ModelPart root;
    private final Map<String, ModelPart> bones = new HashMap<>();
    private final Map<String, PartPose> initialPoses = new HashMap<>();

    public AnemoHypostasisModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        ModelPart bodyPivot = this.root.getChild("body_pivot");
        registerBone("root", this.root);
        registerBone("body_pivot", bodyPivot);
        registerBone("core_group", bodyPivot.getChild("core_group"));
        registerBone("core_frame", bodyPivot.getChild("core_frame"));

        ModelPart shellRing = bodyPivot.getChild("shell_ring");
        registerBone("shell_ring", shellRing);
        for (int i = 0; i < 8; i++) {
            registerBone("shell_" + i, shellRing.getChild("shell_" + i));
        }
        for (int i = 0; i < 4; i++) {
            registerBone("mini_" + i, bodyPivot.getChild("mini_" + i));
        }
    }

    private void registerBone(String name, ModelPart part) {
        bones.put(name, part);
        initialPoses.put(name, part.storePose());
    }

    public ModelPart getBone(String name) {
        return bones.get(name);
    }

    public void resetPose() {
        for (Map.Entry<String, ModelPart> e : bones.entrySet()) {
            PartPose pose = initialPoses.get(e.getKey());
            if (pose != null) {
                e.getValue().loadPose(pose);
            }
            e.getValue().visible = true;
            e.getValue().xScale = 1.0F;
            e.getValue().yScale = 1.0F;
            e.getValue().zScale = 1.0F;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();

        // MC model space: Y=24 is ground; negative Y goes upward.
        PartDefinition root = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition bodyPivot = root.addOrReplaceChild("body_pivot", CubeListBuilder.create(), PartPose.offset(0.0F, -20.0F, 0.0F));

        // Inner glowing Anemo crystal core (multi-faceted octahedron silhouette)
        PartDefinition coreGroup = bodyPivot.addOrReplaceChild("core_group",
                CubeListBuilder.create()
                        .texOffs(0, 64).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F, CubeDeformation.NONE)
                        .texOffs(48, 64).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7853982F, 0.0F, 0.7853982F));
        coreGroup.addOrReplaceChild("core_facet_a",
                CubeListBuilder.create().texOffs(48, 64).addBox(-4.2F, -4.2F, -4.2F, 8.4F, 8.4F, 8.4F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7853982F, 0.7853982F, 0.0F));
        coreGroup.addOrReplaceChild("core_facet_b",
                CubeListBuilder.create().texOffs(48, 64).addBox(-3.8F, -3.8F, -3.8F, 7.6F, 7.6F, 7.6F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7853982F, 0.7853982F));

        // Rotating luminous wireframe cage around core + diagonal corner energy braces
        PartDefinition coreFrame = bodyPivot.addOrReplaceChild("core_frame",
                CubeListBuilder.create()
                        .texOffs(0, 96).addBox(-8.5F, -8.5F, -0.5F, 17.0F, 1.0F, 1.0F)
                        .texOffs(0, 96).addBox(-8.5F, 7.5F, -0.5F, 17.0F, 1.0F, 1.0F)
                        .texOffs(0, 96).addBox(-8.5F, -7.5F, -0.5F, 1.0F, 15.0F, 1.0F)
                        .texOffs(0, 96).addBox(7.5F, -7.5F, -0.5F, 1.0F, 15.0F, 1.0F)
                        .texOffs(0, 96).addBox(-0.5F, -8.5F, -8.5F, 1.0F, 1.0F, 17.0F)
                        .texOffs(0, 96).addBox(-0.5F, 7.5F, -8.5F, 1.0F, 1.0F, 17.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7853982F, 0.0F));
        coreFrame.addOrReplaceChild("core_brace_a",
                CubeListBuilder.create().texOffs(0, 96).addBox(-11.0F, -0.5F, -0.5F, 22.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7853982F, 0.7853982F));
        coreFrame.addOrReplaceChild("core_brace_b",
                CubeListBuilder.create().texOffs(0, 96).addBox(-11.0F, -0.5F, -0.5F, 22.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7853982F, -0.7853982F));

        // 8 Outer Shell Cubes (16x16x16 each + outward-only beveled rune plaques, corner stone clasp & wind-shard flatPlane)
        PartDefinition shellRing = bodyPivot.addOrReplaceChild("shell_ring", CubeListBuilder.create(), PartPose.ZERO);
        float[][] shellOffsets = {
                {-9.0F, -9.0F, -9.0F, 0,  0},   // 0: top-right-front
                { 9.0F, -9.0F, -9.0F, 0,  32},  // 1: top-left-front
                {-9.0F, -9.0F,  9.0F, 64, 0},   // 2: top-right-back
                { 9.0F, -9.0F,  9.0F, 64, 32},  // 3: top-left-back
                {-9.0F,  9.0F, -9.0F, 64, 32},  // 4: bot-right-front
                { 9.0F,  9.0F, -9.0F, 64, 0},   // 5: bot-left-front
                {-9.0F,  9.0F,  9.0F, 0,  32},  // 6: bot-right-back
                { 9.0F,  9.0F,  9.0F, 0,  0},   // 7: bot-left-back
        };
        for (int i = 0; i < 8; i++) {
            float[] s = shellOffsets[i];
            float sx = Math.signum(s[0]);
            float sy = Math.signum(s[1]);
            float sz = Math.signum(s[2]);
            PartDefinition shell = shellRing.addOrReplaceChild("shell_" + i,
                    CubeListBuilder.create()
                            .texOffs((int) s[3], (int) s[4])
                            .addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F, CubeDeformation.NONE),
                    PartPose.offset(s[0], s[1], s[2]));
            // 3 outward beveled rune relief plaques (never on interior seam faces so dormant 2x2x2 cube locks cleanly)
            shell.addOrReplaceChild("shell_" + i + "_plaque_z",
                    CubeListBuilder.create().texOffs(60, 82).addBox(-6.0F, -6.0F, -1.0F, 12.0F, 12.0F, 2.0F, new CubeDeformation(-0.2F)),
                    PartPose.offset(0.0F, 0.0F, sz * 7.8F));
            shell.addOrReplaceChild("shell_" + i + "_plaque_x",
                    CubeListBuilder.create().texOffs(60, 82).addBox(-6.0F, -6.0F, -1.0F, 12.0F, 12.0F, 2.0F, new CubeDeformation(-0.2F)),
                    PartPose.offsetAndRotation(sx * 7.8F, 0.0F, 0.0F, 0.0F, 1.5707963F, 0.0F));
            shell.addOrReplaceChild("shell_" + i + "_plaque_y",
                    CubeListBuilder.create().texOffs(60, 82).addBox(-6.0F, -6.0F, -1.0F, 12.0F, 12.0F, 2.0F, new CubeDeformation(-0.2F)),
                    PartPose.offsetAndRotation(0.0F, sy * 7.8F, 0.0F, 1.5707963F, 0.0F, 0.0F));
            // Outward carved corner clasp
            shell.addOrReplaceChild("shell_" + i + "_clasp",
                    CubeListBuilder.create().texOffs(60, 100).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.35F)),
                    PartPose.offset(sx * 6.4F, sy * 6.4F, sz * 6.4F));
            // Floating outer emerald wind-shard flatPlane
            shell.addOrReplaceChild("shell_" + i + "_shard",
                    CubeListBuilder.create().texOffs(98, 82).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 0.0F, new CubeDeformation(0.0F, 0.0F, 0.02F)),
                    PartPose.offsetAndRotation(sx * 9.8F, sy * 9.8F, sz * 9.8F, sy * -0.45F, sx * sz * 0.7854F, 0.0F));
        }

        // 4 Small orbiting energy cubes + wind-shard flatPlanes
        float[][] miniOffsets = {
                {-22.0F, -4.0F, 0.0F},
                { 22.0F, -4.0F, 0.0F},
                {  0.0F, -4.0F, -22.0F},
                {  0.0F, -4.0F,  22.0F}
        };
        for (int i = 0; i < 4; i++) {
            PartDefinition mini = bodyPivot.addOrReplaceChild("mini_" + i,
                    CubeListBuilder.create()
                            .texOffs(80, 64)
                            .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, CubeDeformation.NONE),
                    PartPose.offset(miniOffsets[i][0], miniOffsets[i][1], miniOffsets[i][2]));
            mini.addOrReplaceChild("mini_" + i + "_shard",
                    CubeListBuilder.create()
                            .texOffs(98, 82)
                            .addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 0.0F, new CubeDeformation(0.0F, 0.0F, 0.02F)),
                    PartPose.offsetAndRotation(0.0F, -5.2F, 0.0F, 0.25F, 0.7854F, 0.0F));
        }

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // Driven by AnemoHypostasisAnimations in AnemoHypostasisRenderer for 60/144 FPS pose blending.
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
