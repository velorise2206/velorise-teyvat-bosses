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

/**
 * Colossal ceremonial Hydro Lance model shared by thrown spears, sky lances,
 * and held Hydro Tulpa weapon renders. Grip is centered at (0, 0, 0),
 * broad crystalline spearhead points along -Z, tapered counter-spike along +Z.
 */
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
        CubeDeformation deform = new CubeDeformation(inflate);

        PartDefinition b_root = rootDef.addOrReplaceChild("root", CubeListBuilder.create()
                // Reinforced shaft & grip collars
                .texOffs(0, 0).addBox(-1.20F, -1.20F, -25.00F, 2.40F, 2.40F, 40.00F, deform)
                .texOffs(0, 46).addBox(-1.60F, -1.60F, -5.80F, 3.20F, 3.20F, 2.20F, deform)
                .texOffs(14, 46).addBox(-1.60F, -1.60F, 3.80F, 3.20F, 3.20F, 2.20F, deform)
                .texOffs(28, 46).addBox(-1.85F, -1.85F, -21.50F, 3.70F, 3.70F, 5.20F, deform)
                .texOffs(50, 46).addBox(-1.80F, -1.80F, 13.00F, 3.60F, 3.60F, 3.60F, deform)
                // Broad crystalline spearhead shoulders & razor bevel taper
                .texOffs(92, 36).addBox(-3.60F, -0.75F, -44.50F, 7.20F, 1.50F, 15.50F, deform)
                .texOffs(92, 58).addBox(-2.50F, -0.62F, -53.00F, 5.00F, 1.24F, 12.00F, deform)
                .texOffs(92, 76).addBox(-1.40F, -0.50F, -57.50F, 2.80F, 1.00F, 8.00F, deform),
                PartPose.ZERO);

        // Long tapered rear counter-spike tail
        b_root.addOrReplaceChild("pommel_base", CubeListBuilder.create()
                .texOffs(0, 62).addBox(-1.30F, -1.30F, 0.00F, 2.60F, 2.60F, 8.20F, deform),
                PartPose.offsetAndRotation(0.00F, 0.00F, 16.00F, 0.0000F, 0.0000F, 0.7854F));
        b_root.addOrReplaceChild("pommel_tip", CubeListBuilder.create()
                .texOffs(24, 62).addBox(-0.82F, -0.82F, 0.00F, 1.64F, 1.64F, 9.20F, deform),
                PartPose.offsetAndRotation(0.00F, 0.00F, 23.40F, 0.0000F, 0.0000F, 0.7854F));

        // Sculpted winged cross-guard & dorsal/ventral hydro crests
        b_root.addOrReplaceChild("guard_core", CubeListBuilder.create()
                .texOffs(48, 62).addBox(-2.70F, -2.70F, -3.10F, 5.40F, 5.40F, 6.20F, deform),
                PartPose.offsetAndRotation(0.00F, 0.00F, -25.50F, 0.0000F, 0.0000F, 0.7854F));
        b_root.addOrReplaceChild("guard_wing_l", CubeListBuilder.create()
                .texOffs(0, 82).addBox(-1.05F, -1.25F, -11.50F, 2.10F, 2.50F, 13.20F, deform),
                PartPose.offsetAndRotation(-3.30F, 0.00F, -26.00F, 0.0000F, -0.3800F, 0.0000F));
        b_root.addOrReplaceChild("guard_wing_r", CubeListBuilder.create()
                .texOffs(0, 82).mirror(true).addBox(-1.05F, -1.25F, -11.50F, 2.10F, 2.50F, 13.20F, deform),
                PartPose.offsetAndRotation(3.30F, 0.00F, -26.00F, 0.0000F, 0.3800F, 0.0000F));
        b_root.addOrReplaceChild("guard_crest_top", CubeListBuilder.create()
                .texOffs(36, 82).addBox(-0.85F, -1.65F, -10.00F, 1.70F, 3.30F, 11.40F, deform),
                PartPose.offsetAndRotation(0.00F, -2.40F, -25.80F, 0.2600F, 0.0000F, 0.0000F));
        b_root.addOrReplaceChild("guard_crest_bot", CubeListBuilder.create()
                .texOffs(36, 82).addBox(-0.85F, -1.65F, -10.00F, 1.70F, 3.30F, 11.40F, deform),
                PartPose.offsetAndRotation(0.00F, 2.40F, -25.80F, -0.2600F, 0.0000F, 0.0000F));

        // Faceted crystalline central spine & needle tip
        b_root.addOrReplaceChild("blade_spine", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-1.45F, -1.45F, -28.00F, 2.90F, 2.90F, 28.00F, deform),
                PartPose.offsetAndRotation(0.00F, 0.00F, -26.00F, 0.0000F, 0.0000F, 0.7854F));
        b_root.addOrReplaceChild("blade_tip", CubeListBuilder.create()
                .texOffs(92, 90).addBox(-1.15F, -1.15F, -8.50F, 2.30F, 2.30F, 10.00F, deform),
                PartPose.offsetAndRotation(0.00F, 0.00F, -52.00F, 0.0000F, 0.0000F, 0.7854F));

        // 4-vane spinning Hydro vortex ring around guard
        PartDefinition b_vortex_ring = b_root.addOrReplaceChild("vortex_ring", CubeListBuilder.create(),
                PartPose.offset(0.00F, 0.00F, -25.50F));
        b_vortex_ring.addOrReplaceChild("fin_0", CubeListBuilder.create()
                .texOffs(0, 106).addBox(-0.55F, -0.45F, -3.60F, 1.10F, 0.90F, 7.20F, deform),
                PartPose.offsetAndRotation(0.00F, 4.20F, 0.00F, 0.1400F, 0.0000F, 0.0000F));
        b_vortex_ring.addOrReplaceChild("fin_1", CubeListBuilder.create()
                .texOffs(0, 106).addBox(-0.55F, -0.45F, -3.60F, 1.10F, 0.90F, 7.20F, deform),
                PartPose.offsetAndRotation(0.00F, -4.20F, 0.00F, -0.1400F, 0.0000F, 0.0000F));
        b_vortex_ring.addOrReplaceChild("fin_2", CubeListBuilder.create()
                .texOffs(0, 106).addBox(-0.55F, -0.45F, -3.60F, 1.10F, 0.90F, 7.20F, deform),
                PartPose.offsetAndRotation(4.20F, 0.00F, 0.00F, 0.0000F, -0.1400F, 0.0000F));
        b_vortex_ring.addOrReplaceChild("fin_3", CubeListBuilder.create()
                .texOffs(0, 106).addBox(-0.55F, -0.45F, -3.60F, 1.10F, 0.90F, 7.20F, deform),
                PartPose.offsetAndRotation(-4.20F, 0.00F, 0.00F, 0.0000F, 0.1400F, 0.0000F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
