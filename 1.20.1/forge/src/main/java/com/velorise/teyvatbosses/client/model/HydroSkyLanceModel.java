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

/** Solid 3D Native Mojang Model for HydroSkyLanceEntity (Tidebreaker-styled Triple Lancestrike Lance). */
public class HydroSkyLanceModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("hydro_sky_lance"), "main");

    public final ModelPart root;
    public final ModelPart ring_spin;

    public HydroSkyLanceModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        this.ring_spin = this.root.getChild("ring_spin");
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = build_root(rootDef, inflate);
        PartDefinition b_ring_spin = build_ring_spin(b_root, inflate);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static PartDefinition build_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("root", CubeListBuilder.create()
                .texOffs(2, 4).addBox(-1.740F, -75.980F, -1.740F, 3.480F, 2.900F, 3.480F, new CubeDeformation(inflate + 0.000F))
                .texOffs(36, 4).addBox(-1.230F, -73.312F, -1.230F, 2.460F, 14.384F, 2.460F, new CubeDeformation(inflate + 0.006F))
                .texOffs(46, 4).addBox(-1.624F, -68.208F, -1.624F, 3.248F, 1.856F, 3.248F, new CubeDeformation(inflate + 0.008F))
                .texOffs(60, 4).addBox(-1.624F, -59.856F, -1.624F, 3.248F, 2.088F, 3.248F, new CubeDeformation(inflate + 0.010F))
                .texOffs(74, 4).addBox(-1.346F, -58.464F, -1.346F, 2.692F, 16.124F, 2.692F, new CubeDeformation(inflate + 0.000F))
                .texOffs(94, 4).addBox(-1.798F, -51.040F, -1.798F, 3.596F, 2.320F, 3.596F, new CubeDeformation(inflate + 0.004F))
                .texOffs(108, 4).addBox(-2.436F, -43.500F, -2.436F, 4.872F, 3.480F, 4.872F, new CubeDeformation(inflate + 0.006F))
                .texOffs(152, 4).addBox(-3.596F, -37.352F, -3.596F, 7.192F, 1.856F, 7.192F, new CubeDeformation(inflate + 0.010F))
                .texOffs(42, 24).addBox(-3.132F, -26.680F, -1.021F, 6.264F, 12.180F, 2.042F, new CubeDeformation(inflate + 0.006F))
                .texOffs(84, 24).addBox(-1.914F, -15.660F, -0.754F, 3.828F, 9.280F, 1.508F, new CubeDeformation(inflate + 0.002F))
                , PartPose.offset(0.000F, 24.000F, 0.000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(16, 4).addBox(-1.624F, -2.320F, -1.624F, 3.248F, 4.640F, 3.248F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -77.952F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(30, 4).addBox(-0.928F, -1.972F, -0.928F, 1.856F, 3.944F, 1.856F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -81.780F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(84, 4).addBox(-1.218F, -7.540F, -1.218F, 2.436F, 15.080F, 2.436F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -50.460F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(126, 4).addBox(-3.248F, -2.320F, -3.248F, 6.496F, 4.640F, 6.496F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -38.512F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(182, 4).addBox(-4.640F, -1.856F, -1.276F, 5.104F, 3.248F, 2.552F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.784F, -39.440F, 0.000F, -0.0000F, 0.0000F, -0.4189F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(198, 4).addBox(-2.552F, -1.276F, -0.812F, 3.016F, 2.088F, 1.624F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-6.728F, -41.180F, 0.000F, -0.0000F, 0.0000F, -0.6632F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(208, 4).addBox(-0.464F, -1.856F, -1.276F, 5.104F, 3.248F, 2.552F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(2.784F, -39.440F, 0.000F, -0.0000F, 0.0000F, 0.4189F));
        part.addOrReplaceChild("c_15", CubeListBuilder.create().texOffs(224, 4).addBox(-0.464F, -1.276F, -0.812F, 3.016F, 2.088F, 1.624F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(6.728F, -41.180F, 0.000F, -0.0000F, 0.0000F, 0.6632F));
        part.addOrReplaceChild("c_16", CubeListBuilder.create().texOffs(234, 4).addBox(-1.160F, -1.392F, -3.712F, 2.320F, 2.900F, 4.176F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -39.208F, -2.784F, 0.3840F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_17", CubeListBuilder.create().texOffs(2, 24).addBox(-1.160F, -1.392F, -0.464F, 2.320F, 2.900F, 4.176F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, -39.208F, 2.784F, -0.3840F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_18", CubeListBuilder.create().texOffs(16, 24).addBox(-1.160F, -5.336F, -0.882F, 2.204F, 10.672F, 1.764F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.784F, -30.856F, 0.000F, -0.0000F, 0.0000F, 0.1396F));
        part.addOrReplaceChild("c_19", CubeListBuilder.create().texOffs(24, 24).addBox(-1.044F, -5.336F, -0.882F, 2.204F, 10.672F, 1.764F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(2.784F, -30.856F, 0.000F, -0.0000F, 0.0000F, -0.1396F));
        part.addOrReplaceChild("c_20", CubeListBuilder.create().texOffs(32, 24).addBox(-1.450F, -2.320F, -1.450F, 2.900F, 4.640F, 2.900F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -30.740F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_22", CubeListBuilder.create().texOffs(60, 24).addBox(-1.160F, -8.526F, -1.566F, 2.320F, 17.052F, 3.132F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -18.386F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_23", CubeListBuilder.create().texOffs(72, 24).addBox(-0.580F, -5.568F, -0.522F, 1.160F, 11.252F, 1.044F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-3.132F, -20.532F, 0.000F, -0.0000F, 0.0000F, 0.0873F));
        part.addOrReplaceChild("c_24", CubeListBuilder.create().texOffs(78, 24).addBox(-0.580F, -5.568F, -0.522F, 1.160F, 11.252F, 1.044F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.132F, -20.532F, 0.000F, -0.0000F, 0.0000F, -0.0873F));
        part.addOrReplaceChild("c_26", CubeListBuilder.create().texOffs(94, 24).addBox(-0.986F, -3.770F, -0.986F, 1.972F, 7.540F, 1.972F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -3.770F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_27", CubeListBuilder.create().texOffs(100, 24).addBox(-0.696F, -0.696F, -0.696F, 1.392F, 1.392F, 1.392F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-4.872F, -22.156F, -3.248F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_28", CubeListBuilder.create().texOffs(106, 24).addBox(-0.696F, -0.696F, -0.696F, 1.392F, 1.392F, 1.392F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(5.104F, -32.016F, 2.552F, -0.0000F, 0.7854F, -0.0000F));
        return part;
    }

    private static PartDefinition build_ring_spin(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("ring_spin", CubeListBuilder.create()
                , PartPose.offset(0.000F, -34.500F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(112, 24).addBox(-8.000F, -0.900F, -0.900F, 16.000F, 1.800F, 1.800F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(148, 24).addBox(-8.000F, -0.900F, -0.900F, 16.000F, 1.800F, 1.800F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.0000F, -0.7854F, -0.0000F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
