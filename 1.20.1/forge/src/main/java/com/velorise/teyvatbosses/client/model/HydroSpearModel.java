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

/** Solid 3D Native Mojang Model for HydroSpearProjectile (Tidebreaker-styled Genshin Hydro Lance). */
public class HydroSpearModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(TeyvatBossesConstants.id("hydro_spear"), "main");

    public final ModelPart root;
    public final ModelPart vortex_ring;

    public HydroSpearModel(ModelPart rootPart) {
        this.root = rootPart.getChild("root");
        this.vortex_ring = this.root.getChild("vortex_ring");
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = build_root(rootDef, inflate);
        PartDefinition b_vortex_ring = build_vortex_ring(b_root, inflate);
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static PartDefinition build_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("root", CubeListBuilder.create()
                .texOffs(2, 4).addBox(-1.560F, -1.560F, 8.320F, 3.120F, 3.120F, 2.600F, new CubeDeformation(inflate + 0.000F))
                .texOffs(38, 4).addBox(-1.102F, -1.102F, -4.368F, 2.204F, 2.204F, 12.896F, new CubeDeformation(inflate + 0.006F))
                .texOffs(68, 4).addBox(-1.456F, -1.456F, 2.288F, 2.912F, 2.912F, 1.664F, new CubeDeformation(inflate + 0.008F))
                .texOffs(76, 4).addBox(-1.456F, -1.456F, -5.408F, 2.912F, 2.912F, 1.872F, new CubeDeformation(inflate + 0.010F))
                .texOffs(84, 4).addBox(-1.206F, -1.206F, -19.240F, 2.412F, 2.412F, 14.456F, new CubeDeformation(inflate + 0.000F))
                .texOffs(150, 4).addBox(-1.612F, -1.612F, -13.520F, 3.224F, 3.224F, 2.080F, new CubeDeformation(inflate + 0.004F))
                .texOffs(162, 4).addBox(-2.184F, -2.184F, -21.320F, 4.368F, 4.368F, 3.120F, new CubeDeformation(inflate + 0.006F))
                .texOffs(198, 4).addBox(-3.224F, -3.224F, -25.376F, 6.448F, 6.448F, 1.664F, new CubeDeformation(inflate + 0.010F))
                .texOffs(88, 22).addBox(-2.808F, -0.915F, -44.200F, 5.616F, 1.830F, 10.920F, new CubeDeformation(inflate + 0.006F))
                .texOffs(204, 22).addBox(-1.716F, -0.676F, -51.480F, 3.432F, 1.352F, 8.320F, new CubeDeformation(inflate + 0.002F))
                , PartPose.offset(0.000F, 0.000F, 0.000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(14, 4).addBox(-1.456F, -1.456F, -2.080F, 2.912F, 2.912F, 4.160F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.000F, 12.688F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(28, 4).addBox(-0.832F, -0.832F, -1.768F, 1.664F, 1.664F, 3.536F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.000F, 16.120F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(118, 4).addBox(-1.092F, -1.092F, -6.760F, 2.184F, 2.184F, 13.520F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.000F, -11.960F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(178, 4).addBox(-2.912F, -2.912F, -2.080F, 5.824F, 5.824F, 4.160F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -0.000F, -22.672F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(214, 4).addBox(-4.160F, -1.144F, -1.248F, 4.576F, 2.288F, 2.912F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.496F, -0.000F, -21.840F, -0.0000F, -0.4189F, -0.0000F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(228, 4).addBox(-2.288F, -0.728F, -0.728F, 2.704F, 1.456F, 1.872F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-6.032F, -0.000F, -20.280F, -0.0000F, -0.6632F, -0.0000F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(236, 4).addBox(-0.416F, -1.144F, -1.248F, 4.576F, 2.288F, 2.912F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(2.496F, -0.000F, -21.840F, -0.0000F, 0.4189F, -0.0000F));
        part.addOrReplaceChild("c_15", CubeListBuilder.create().texOffs(2, 22).addBox(-0.416F, -0.728F, -0.728F, 2.704F, 1.456F, 1.872F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(6.032F, -0.000F, -20.280F, -0.0000F, 0.6632F, -0.0000F));
        part.addOrReplaceChild("c_16", CubeListBuilder.create().texOffs(10, 22).addBox(-1.040F, -3.328F, -1.352F, 2.080F, 3.744F, 2.600F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -2.496F, -22.048F, 0.3840F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_17", CubeListBuilder.create().texOffs(20, 22).addBox(-1.040F, -0.416F, -1.352F, 2.080F, 3.744F, 2.600F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(0.000F, 2.496F, -22.048F, -0.3840F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_18", CubeListBuilder.create().texOffs(30, 22).addBox(-1.040F, -0.790F, -4.784F, 1.976F, 1.580F, 9.568F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.496F, -0.000F, -29.536F, -0.0000F, 0.1396F, -0.0000F));
        part.addOrReplaceChild("c_19", CubeListBuilder.create().texOffs(52, 22).addBox(-0.936F, -0.790F, -4.784F, 1.976F, 1.580F, 9.568F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(2.496F, -0.000F, -29.536F, -0.0000F, -0.1396F, -0.0000F));
        part.addOrReplaceChild("c_20", CubeListBuilder.create().texOffs(74, 22).addBox(-1.300F, -1.300F, -2.080F, 2.600F, 2.600F, 4.160F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.000F, -29.640F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_22", CubeListBuilder.create().texOffs(120, 22).addBox(-1.040F, -1.404F, -7.644F, 2.080F, 2.808F, 15.288F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(0.000F, -0.000F, -40.716F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_23", CubeListBuilder.create().texOffs(156, 22).addBox(-0.520F, -0.468F, -5.096F, 1.040F, 0.936F, 10.088F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-2.808F, -0.000F, -38.792F, -0.0000F, 0.0873F, -0.0000F));
        part.addOrReplaceChild("c_24", CubeListBuilder.create().texOffs(180, 22).addBox(-0.520F, -0.468F, -5.096F, 1.040F, 0.936F, 10.088F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.808F, -0.000F, -38.792F, -0.0000F, -0.0873F, -0.0000F));
        part.addOrReplaceChild("c_26", CubeListBuilder.create().texOffs(228, 22).addBox(-0.884F, -0.884F, -3.380F, 1.768F, 1.768F, 6.760F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.000F, -53.820F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_27", CubeListBuilder.create().texOffs(244, 22).addBox(-0.624F, -0.624F, -0.624F, 1.248F, 1.248F, 1.248F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-4.368F, -2.912F, -37.336F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_28", CubeListBuilder.create().texOffs(250, 22).addBox(-0.624F, -0.624F, -0.624F, 1.248F, 1.248F, 1.248F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(4.576F, 2.288F, -28.496F, -0.0000F, 0.0000F, -0.7854F));
        return part;
    }

    private static PartDefinition build_vortex_ring(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("vortex_ring", CubeListBuilder.create()
                , PartPose.offset(0.000F, -0.000F, -20.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(2, 41).addBox(-5.500F, -0.600F, -1.500F, 11.000F, 1.200F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.0000F, 0.3142F, -0.7854F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(32, 41).addBox(-5.500F, -0.600F, -1.500F, 11.000F, 1.200F, 3.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.0000F, -0.3142F, 0.7854F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(62, 41).addBox(-5.500F, -0.600F, -1.500F, 11.000F, 1.200F, 3.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.000F, -0.0000F, 0.3142F, -2.3562F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
