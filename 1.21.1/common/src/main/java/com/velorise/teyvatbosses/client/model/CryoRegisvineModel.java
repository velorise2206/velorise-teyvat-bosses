// Overhauled Genshin-accurate CryoRegisvineModel (179 cubes, 512x512 Box-UV + Emissive)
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

public class CryoRegisvineModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(TeyvatBossesConstants.id("cryo_regisvine"), "main");
    public static final ModelLayerLocation LAYER_LOCATION_EMISSIVE = new ModelLayerLocation(TeyvatBossesConstants.id("cryo_regisvine"), "emissive");
    public static final String[] ALL_BONES = { "root", "root_base", "root_core", "stem_1", "stem_2", "stem_3", "neck", "corolla_head", "corolla_core", "rotary_beam", "petal_ur", "petal_ul", "petal_lr", "petal_ll", "back_sepal_r", "back_sepal_l", "lash_r_base", "lash_r_mid", "lash_r_tip", "lash_beam_r", "lash_l_base", "lash_l_mid", "lash_l_tip", "lash_beam_l", "frost_ring", "fx_anchor" };

    public final ModelPart root;
    private final Map<String, ModelPart> bones = new HashMap<>();
    private final Map<String, PartPose> initialPoses = new HashMap<>();

    public CryoRegisvineModel(ModelPart rootPart) {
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

    public ModelPart getBone(String name) {
        return bones.get(name);
    }

    public PartPose getInitialPose(String name) {
        return initialPoses.get(name);
    }

    public void resetPose() {
        for (Map.Entry<String, ModelPart> entry : bones.entrySet()) {
            PartPose pose = initialPoses.get(entry.getKey());
            if (pose != null) entry.getValue().loadPose(pose);
            entry.getValue().visible = true;
            entry.getValue().xScale = 1.0F;
            entry.getValue().yScale = 1.0F;
            entry.getValue().zScale = 1.0F;
        }
    }

    public void copyPoseFrom(CryoRegisvineModel<?> other) {
        for (Map.Entry<String, ModelPart> entry : bones.entrySet()) {
            ModelPart srcPart = other.getBone(entry.getKey());
            if (srcPart != null) {
                ModelPart dst = entry.getValue();
                dst.copyFrom(srcPart);
                dst.visible = srcPart.visible;
                dst.xScale = srcPart.xScale;
                dst.yScale = srcPart.yScale;
                dst.zScale = srcPart.zScale;
            }
        }
    }

    public static LayerDefinition createBodyLayer() { return createLayer(0.0F); }
    public static LayerDefinition createEmissiveLayer() { return createLayer(0.06F); }

    private static LayerDefinition createLayer(float inflate) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition b_root = build_root(rootDef, inflate);
        PartDefinition b_root_base = build_root_base(b_root, inflate);
        PartDefinition b_root_core = build_root_core(b_root_base, inflate);
        PartDefinition b_stem_1 = build_stem_1(b_root_base, inflate);
        PartDefinition b_stem_2 = build_stem_2(b_stem_1, inflate);
        PartDefinition b_stem_3 = build_stem_3(b_stem_2, inflate);
        PartDefinition b_neck = build_neck(b_stem_3, inflate);
        PartDefinition b_corolla_head = build_corolla_head(b_neck, inflate);
        PartDefinition b_corolla_core = build_corolla_core(b_corolla_head, inflate);
        PartDefinition b_rotary_beam = build_rotary_beam(b_corolla_head, inflate);
        PartDefinition b_petal_ur = build_petal_ur(b_corolla_head, inflate);
        PartDefinition b_petal_ul = build_petal_ul(b_corolla_head, inflate);
        PartDefinition b_petal_lr = build_petal_lr(b_corolla_head, inflate);
        PartDefinition b_petal_ll = build_petal_ll(b_corolla_head, inflate);
        PartDefinition b_back_sepal_r = build_back_sepal_r(b_corolla_head, inflate);
        PartDefinition b_back_sepal_l = build_back_sepal_l(b_corolla_head, inflate);
        PartDefinition b_lash_r_base = build_lash_r_base(b_corolla_head, inflate);
        PartDefinition b_lash_r_mid = build_lash_r_mid(b_lash_r_base, inflate);
        PartDefinition b_lash_r_tip = build_lash_r_tip(b_lash_r_mid, inflate);
        PartDefinition b_lash_beam_r = build_lash_beam_r(b_lash_r_tip, inflate);
        PartDefinition b_lash_l_base = build_lash_l_base(b_corolla_head, inflate);
        PartDefinition b_lash_l_mid = build_lash_l_mid(b_lash_l_base, inflate);
        PartDefinition b_lash_l_tip = build_lash_l_tip(b_lash_l_mid, inflate);
        PartDefinition b_lash_beam_l = build_lash_beam_l(b_lash_l_tip, inflate);
        PartDefinition b_frost_ring = build_frost_ring(b_root, inflate);
        PartDefinition b_fx_anchor = build_fx_anchor(b_root, inflate);
        return LayerDefinition.create(mesh, 512, 512);
    }

    private static PartDefinition build_root(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("root", CubeListBuilder.create()
                , PartPose.offset(0.000F, 24.000F, 0.000F));
        return part;
    }

    private static PartDefinition build_root_base(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("root_base", CubeListBuilder.create()
                .texOffs(2, 2).addBox(-6.500F, -7.000F, -6.500F, 13.000F, 7.000F, 13.000F, new CubeDeformation(inflate + 0.000F))
                , PartPose.offset(0.000F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(56, 2).addBox(-5.000F, -2.000F, -5.000F, 10.000F, 4.000F, 10.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -7.800F, 0.000F, -0.0000F, 0.3927F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(98, 2).addBox(-1.500F, -4.000F, -1.500F, 3.000F, 8.000F, 3.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(2.336F, -4.600F, 7.190F, -0.7330F, 0.3142F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(112, 2).addBox(-1.500F, -1.500F, -2.500F, 3.000F, 3.000F, 5.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(3.801F, -1.400F, 11.698F, -0.0698F, 0.4189F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(98, 2).addBox(-1.500F, -4.000F, -1.500F, 3.000F, 8.000F, 3.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(5.631F, -4.600F, 4.091F, -0.7330F, 0.9425F, -0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(112, 2).addBox(-1.500F, -1.500F, -2.500F, 3.000F, 3.000F, 5.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(8.737F, -1.400F, 6.348F, -0.0698F, 0.8552F, -0.0000F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(98, 2).addBox(-1.500F, -4.000F, -1.500F, 3.000F, 8.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(7.560F, -4.600F, 0.000F, -0.7330F, 1.5708F, -0.0000F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(112, 2).addBox(-1.500F, -1.500F, -2.500F, 3.000F, 3.000F, 5.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(12.300F, -1.400F, 0.000F, -0.0698F, 1.6755F, -0.0000F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(98, 2).addBox(-1.500F, -4.000F, -1.500F, 3.000F, 8.000F, 3.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(5.631F, -4.600F, -4.091F, -0.7330F, 2.1991F, -0.0000F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(112, 2).addBox(-1.500F, -1.500F, -2.500F, 3.000F, 3.000F, 5.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(8.737F, -1.400F, -6.348F, -0.0698F, 2.1118F, -0.0000F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(98, 2).addBox(-1.500F, -4.000F, -1.500F, 3.000F, 8.000F, 3.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(2.336F, -4.600F, -7.190F, -0.7330F, 2.8274F, -0.0000F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(112, 2).addBox(-1.500F, -1.500F, -2.500F, 3.000F, 3.000F, 5.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(3.801F, -1.400F, -11.698F, -0.0698F, 2.9322F, -0.0000F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(98, 2).addBox(-1.500F, -4.000F, -1.500F, 3.000F, 8.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.151F, -4.600F, -6.619F, -0.7330F, 3.4558F, -0.0000F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(112, 2).addBox(-1.500F, -1.500F, -2.500F, 3.000F, 3.000F, 5.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-3.337F, -1.400F, -10.271F, -0.0698F, 3.3685F, -0.0000F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(98, 2).addBox(-1.500F, -4.000F, -1.500F, 3.000F, 8.000F, 3.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-6.116F, -4.600F, -4.444F, -0.7330F, 4.0841F, -0.0000F));
        part.addOrReplaceChild("c_15", CubeListBuilder.create().texOffs(112, 2).addBox(-1.500F, -1.500F, -2.500F, 3.000F, 3.000F, 5.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-9.951F, -1.400F, -7.230F, -0.0698F, 4.1888F, -0.0000F));
        part.addOrReplaceChild("c_16", CubeListBuilder.create().texOffs(98, 2).addBox(-1.500F, -4.000F, -1.500F, 3.000F, 8.000F, 3.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-6.960F, -4.600F, -0.000F, -0.7330F, 4.7124F, -0.0000F));
        part.addOrReplaceChild("c_17", CubeListBuilder.create().texOffs(112, 2).addBox(-1.500F, -1.500F, -2.500F, 3.000F, 3.000F, 5.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-10.800F, -1.400F, -0.000F, -0.0698F, 4.6251F, -0.0000F));
        part.addOrReplaceChild("c_18", CubeListBuilder.create().texOffs(98, 2).addBox(-1.500F, -4.000F, -1.500F, 3.000F, 8.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.116F, -4.600F, 4.444F, -0.7330F, 5.3407F, -0.0000F));
        part.addOrReplaceChild("c_19", CubeListBuilder.create().texOffs(112, 2).addBox(-1.500F, -1.500F, -2.500F, 3.000F, 3.000F, 5.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-9.951F, -1.400F, 7.230F, -0.0698F, 5.4454F, -0.0000F));
        part.addOrReplaceChild("c_20", CubeListBuilder.create().texOffs(98, 2).addBox(-1.500F, -4.000F, -1.500F, 3.000F, 8.000F, 3.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-2.151F, -4.600F, 6.619F, -0.7330F, 5.9690F, -0.0000F));
        part.addOrReplaceChild("c_21", CubeListBuilder.create().texOffs(112, 2).addBox(-1.500F, -1.500F, -2.500F, 3.000F, 3.000F, 5.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-3.337F, -1.400F, 10.271F, -0.0698F, 5.8818F, -0.0000F));
        part.addOrReplaceChild("c_22", CubeListBuilder.create().texOffs(130, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.415F, -11.428F, 5.830F, -0.7679F, 0.3927F, -0.0000F));
        part.addOrReplaceChild("c_23", CubeListBuilder.create().texOffs(152, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(4.096F, -12.502F, 9.890F, -1.6057F, 0.3927F, -0.0000F));
        part.addOrReplaceChild("c_24", CubeListBuilder.create().texOffs(176, 2).addBox(-5.000F, -4.500F, 0.000F, 10.000F, 9.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(6.020F, -9.648F, 14.533F, -2.3387F, 0.3927F, -0.0000F));
        part.addOrReplaceChild("c_25", CubeListBuilder.create().texOffs(198, 2).addBox(-4.500F, -3.000F, 0.000F, 9.000F, 6.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.388F, -10.706F, 5.766F, -0.7679F, 0.3927F, -0.0000F));
        part.addOrReplaceChild("c_26", CubeListBuilder.create().texOffs(218, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.986F, -11.713F, 9.623F, -1.6057F, 0.3927F, -0.0000F));
        part.addOrReplaceChild("c_27", CubeListBuilder.create().texOffs(130, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(5.830F, -10.628F, 2.415F, -0.7679F, 1.1781F, -0.0000F));
        part.addOrReplaceChild("c_28", CubeListBuilder.create().texOffs(152, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(9.890F, -11.702F, 4.096F, -1.6057F, 1.1781F, -0.0000F));
        part.addOrReplaceChild("c_29", CubeListBuilder.create().texOffs(176, 2).addBox(-5.000F, -4.500F, 0.000F, 10.000F, 9.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(14.533F, -8.848F, 6.020F, -2.3387F, 1.1781F, -0.0000F));
        part.addOrReplaceChild("c_30", CubeListBuilder.create().texOffs(198, 2).addBox(-4.500F, -3.000F, 0.000F, 9.000F, 6.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(5.766F, -9.906F, 2.388F, -0.7679F, 1.1781F, -0.0000F));
        part.addOrReplaceChild("c_31", CubeListBuilder.create().texOffs(218, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(9.623F, -10.913F, 3.986F, -1.6057F, 1.1781F, -0.0000F));
        part.addOrReplaceChild("c_32", CubeListBuilder.create().texOffs(130, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(5.830F, -11.428F, -2.415F, -0.7679F, 1.9635F, -0.0000F));
        part.addOrReplaceChild("c_33", CubeListBuilder.create().texOffs(152, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(9.890F, -12.502F, -4.096F, -1.6057F, 1.9635F, -0.0000F));
        part.addOrReplaceChild("c_34", CubeListBuilder.create().texOffs(176, 2).addBox(-5.000F, -4.500F, 0.000F, 10.000F, 9.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(14.533F, -9.648F, -6.020F, -2.3387F, 1.9635F, -0.0000F));
        part.addOrReplaceChild("c_35", CubeListBuilder.create().texOffs(198, 2).addBox(-4.500F, -3.000F, 0.000F, 9.000F, 6.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(5.766F, -10.706F, -2.388F, -0.7679F, 1.9635F, -0.0000F));
        part.addOrReplaceChild("c_36", CubeListBuilder.create().texOffs(218, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(9.623F, -11.713F, -3.986F, -1.6057F, 1.9635F, -0.0000F));
        part.addOrReplaceChild("c_37", CubeListBuilder.create().texOffs(130, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.415F, -10.628F, -5.830F, -0.7679F, 2.7489F, -0.0000F));
        part.addOrReplaceChild("c_38", CubeListBuilder.create().texOffs(152, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(4.096F, -11.702F, -9.890F, -1.6057F, 2.7489F, -0.0000F));
        part.addOrReplaceChild("c_39", CubeListBuilder.create().texOffs(176, 2).addBox(-5.000F, -4.500F, 0.000F, 10.000F, 9.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(6.020F, -8.848F, -14.533F, -2.3387F, 2.7489F, -0.0000F));
        part.addOrReplaceChild("c_40", CubeListBuilder.create().texOffs(198, 2).addBox(-4.500F, -3.000F, 0.000F, 9.000F, 6.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.388F, -9.906F, -5.766F, -0.7679F, 2.7489F, -0.0000F));
        part.addOrReplaceChild("c_41", CubeListBuilder.create().texOffs(218, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.986F, -10.913F, -9.623F, -1.6057F, 2.7489F, -0.0000F));
        part.addOrReplaceChild("c_42", CubeListBuilder.create().texOffs(130, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.415F, -11.428F, -5.830F, -0.7679F, 3.5343F, -0.0000F));
        part.addOrReplaceChild("c_43", CubeListBuilder.create().texOffs(152, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-4.096F, -12.502F, -9.890F, -1.6057F, 3.5343F, -0.0000F));
        part.addOrReplaceChild("c_44", CubeListBuilder.create().texOffs(176, 2).addBox(-5.000F, -4.500F, 0.000F, 10.000F, 9.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.020F, -9.648F, -14.533F, -2.3387F, 3.5343F, -0.0000F));
        part.addOrReplaceChild("c_45", CubeListBuilder.create().texOffs(198, 2).addBox(-4.500F, -3.000F, 0.000F, 9.000F, 6.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.388F, -10.706F, -5.766F, -0.7679F, 3.5343F, -0.0000F));
        part.addOrReplaceChild("c_46", CubeListBuilder.create().texOffs(218, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.986F, -11.713F, -9.623F, -1.6057F, 3.5343F, -0.0000F));
        part.addOrReplaceChild("c_47", CubeListBuilder.create().texOffs(130, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.830F, -10.628F, -2.415F, -0.7679F, 4.3197F, -0.0000F));
        part.addOrReplaceChild("c_48", CubeListBuilder.create().texOffs(152, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-9.890F, -11.702F, -4.096F, -1.6057F, 4.3197F, -0.0000F));
        part.addOrReplaceChild("c_49", CubeListBuilder.create().texOffs(176, 2).addBox(-5.000F, -4.500F, 0.000F, 10.000F, 9.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-14.533F, -8.848F, -6.020F, -2.3387F, 4.3197F, -0.0000F));
        part.addOrReplaceChild("c_50", CubeListBuilder.create().texOffs(198, 2).addBox(-4.500F, -3.000F, 0.000F, 9.000F, 6.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.766F, -9.906F, -2.388F, -0.7679F, 4.3197F, -0.0000F));
        part.addOrReplaceChild("c_51", CubeListBuilder.create().texOffs(218, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-9.623F, -10.913F, -3.986F, -1.6057F, 4.3197F, -0.0000F));
        part.addOrReplaceChild("c_52", CubeListBuilder.create().texOffs(130, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.830F, -11.428F, 2.415F, -0.7679F, 5.1051F, -0.0000F));
        part.addOrReplaceChild("c_53", CubeListBuilder.create().texOffs(152, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-9.890F, -12.502F, 4.096F, -1.6057F, 5.1051F, -0.0000F));
        part.addOrReplaceChild("c_54", CubeListBuilder.create().texOffs(176, 2).addBox(-5.000F, -4.500F, 0.000F, 10.000F, 9.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-14.533F, -9.648F, 6.020F, -2.3387F, 5.1051F, -0.0000F));
        part.addOrReplaceChild("c_55", CubeListBuilder.create().texOffs(198, 2).addBox(-4.500F, -3.000F, 0.000F, 9.000F, 6.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-5.766F, -10.706F, 2.388F, -0.7679F, 5.1051F, -0.0000F));
        part.addOrReplaceChild("c_56", CubeListBuilder.create().texOffs(218, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-9.623F, -11.713F, 3.986F, -1.6057F, 5.1051F, -0.0000F));
        part.addOrReplaceChild("c_57", CubeListBuilder.create().texOffs(130, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.415F, -10.628F, 5.830F, -0.7679F, 5.8905F, -0.0000F));
        part.addOrReplaceChild("c_58", CubeListBuilder.create().texOffs(152, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-4.096F, -11.702F, 9.890F, -1.6057F, 5.8905F, -0.0000F));
        part.addOrReplaceChild("c_59", CubeListBuilder.create().texOffs(176, 2).addBox(-5.000F, -4.500F, 0.000F, 10.000F, 9.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.020F, -8.848F, 14.533F, -2.3387F, 5.8905F, -0.0000F));
        part.addOrReplaceChild("c_60", CubeListBuilder.create().texOffs(198, 2).addBox(-4.500F, -3.000F, 0.000F, 9.000F, 6.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.388F, -9.906F, 5.766F, -0.7679F, 5.8905F, -0.0000F));
        part.addOrReplaceChild("c_61", CubeListBuilder.create().texOffs(218, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.986F, -10.913F, 9.623F, -1.6057F, 5.8905F, -0.0000F));
        return part;
    }

    private static PartDefinition build_root_core(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("root_core", CubeListBuilder.create()
                , PartPose.offset(0.000F, -7.000F, -10.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(240, 2).addBox(-3.000F, -3.000F, -1.500F, 6.000F, 6.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.600F, 0.800F, 0.2793F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(260, 2).addBox(-2.000F, -2.000F, -1.500F, 4.000F, 4.000F, 3.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.600F, 0.000F, 0.2793F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(276, 2).addBox(-1.000F, -1.000F, -1.000F, 2.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.600F, -0.600F, 0.2793F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(286, 2).addBox(-2.500F, -1.500F, -0.500F, 5.000F, 3.000F, 1.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-2.600F, -3.200F, 1.600F, 0.3142F, 0.2793F, -0.4887F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(286, 2).addBox(-2.500F, -1.500F, -0.500F, 5.000F, 3.000F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(2.600F, -3.200F, 1.600F, 0.3142F, -0.2793F, 0.4887F));
        return part;
    }

    private static PartDefinition build_stem_1(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("stem_1", CubeListBuilder.create()
                , PartPose.offset(0.000F, -8.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(300, 2).addBox(-4.500F, -4.500F, -4.500F, 9.000F, 9.000F, 9.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -3.100F, 0.900F, -0.2826F, 0.1396F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(338, 2).addBox(-4.000F, -3.500F, -4.000F, 8.000F, 7.000F, 8.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -8.200F, 2.800F, -0.4636F, 0.1047F, -0.0000F));
        return part;
    }

    private static PartDefinition build_stem_2(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("stem_2", CubeListBuilder.create()
                , PartPose.offset(0.000F, -10.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(372, 2).addBox(-3.500F, -3.500F, -3.500F, 7.000F, 7.000F, 7.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.800F, 4.600F, -0.4636F, 0.0698F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(402, 2).addBox(-3.000F, -5.500F, -3.000F, 6.000F, 11.000F, 6.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -7.650F, 7.100F, -0.3715F, 0.0349F, -0.0000F));
        return part;
    }

    private static PartDefinition build_stem_3(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("stem_3", CubeListBuilder.create()
                , PartPose.offset(0.000F, -10.000F, -1.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(428, 2).addBox(-3.000F, -5.000F, -3.000F, 6.000F, 10.000F, 6.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -5.250F, 8.700F, 0.2355F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(454, 2).addBox(-2.500F, -5.000F, -2.500F, 5.000F, 10.000F, 5.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -11.800F, 5.300F, 0.7288F, 0.0000F, -0.0000F));
        return part;
    }

    private static PartDefinition build_neck(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("neck", CubeListBuilder.create()
                , PartPose.offset(0.000F, -10.000F, -1.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(476, 2).addBox(-2.500F, -4.000F, -2.500F, 5.000F, 8.000F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -5.300F, 1.100F, 1.3171F, 0.0000F, -0.0000F));
        return part;
    }

    private static PartDefinition build_corolla_head(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("corolla_head", CubeListBuilder.create()
                .texOffs(28, 24).addBox(-2.500F, -2.500F, 1.200F, 5.000F, 5.000F, 4.000F, new CubeDeformation(inflate + 0.002F))
                , PartPose.offset(0.000F, -6.000F, -2.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(2, 24).addBox(-3.500F, -3.500F, -2.500F, 7.000F, 7.000F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.500F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(48, 24).addBox(-0.500F, -2.500F, -0.500F, 1.000F, 5.000F, 1.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -4.600F, -2.800F, -0.4538F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(54, 24).addBox(-0.500F, -3.000F, -0.500F, 1.000F, 6.000F, 1.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(3.677F, -3.677F, -2.800F, -0.4538F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(48, 24).addBox(-0.500F, -2.500F, -0.500F, 1.000F, 5.000F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(4.600F, -0.000F, -2.800F, -0.4538F, 0.0000F, 1.5708F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(54, 24).addBox(-0.500F, -3.000F, -0.500F, 1.000F, 6.000F, 1.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(3.677F, 3.677F, -2.800F, -0.4538F, 0.0000F, 2.3562F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(48, 24).addBox(-0.500F, -2.500F, -0.500F, 1.000F, 5.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 4.600F, -2.800F, -0.4538F, 0.0000F, 3.1416F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(54, 24).addBox(-0.500F, -3.000F, -0.500F, 1.000F, 6.000F, 1.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-3.677F, 3.677F, -2.800F, -0.4538F, 0.0000F, 3.9270F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(48, 24).addBox(-0.500F, -2.500F, -0.500F, 1.000F, 5.000F, 1.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(-4.600F, -0.000F, -2.800F, -0.4538F, 0.0000F, 4.7124F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(54, 24).addBox(-0.500F, -3.000F, -0.500F, 1.000F, 6.000F, 1.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-3.677F, -3.677F, -2.800F, -0.4538F, 0.0000F, 5.4978F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(60, 24).addBox(-2.000F, -0.500F, -0.500F, 4.000F, 1.000F, 1.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-5.000F, -0.600F, -4.200F, -0.0000F, 0.0000F, 0.3142F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(60, 24).addBox(-2.000F, -0.500F, -0.500F, 4.000F, 1.000F, 1.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(5.000F, -0.600F, -4.200F, -0.0000F, 0.0000F, -0.3142F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(72, 24).addBox(-5.500F, -7.500F, 0.000F, 11.000F, 15.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(6.809F, 8.211F, 6.908F, -0.4189F, 0.3142F, 2.3736F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(96, 24).addBox(-5.500F, -8.000F, 0.000F, 11.000F, 16.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(13.493F, 17.754F, 13.891F, -0.7330F, 0.4189F, 2.1991F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(72, 24).addBox(-5.500F, -7.500F, 0.000F, 11.000F, 15.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-6.809F, 8.211F, 6.908F, -0.4189F, -0.3142F, -2.3736F));
        part.addOrReplaceChild("c_15", CubeListBuilder.create().texOffs(96, 24).addBox(-5.500F, -8.000F, 0.000F, 11.000F, 16.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-13.493F, 17.754F, 13.891F, -0.7330F, -0.4189F, -2.1991F));
        part.addOrReplaceChild("c_16", CubeListBuilder.create().texOffs(72, 24).addBox(-4.500F, -6.000F, 0.000F, 9.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -6.525F, 6.437F, -0.4189F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_17", CubeListBuilder.create().texOffs(96, 24).addBox(-4.500F, -6.000F, 0.000F, 9.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -14.775F, 12.169F, -0.7679F, 0.0000F, -0.0000F));
        return part;
    }

    private static PartDefinition build_corolla_core(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("corolla_core", CubeListBuilder.create()
                , PartPose.offset(0.000F, -0.000F, -5.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(120, 24).addBox(-3.000F, -3.000F, -1.500F, 6.000F, 6.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.400F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(260, 2).addBox(-2.000F, -2.000F, -1.500F, 4.000F, 4.000F, 3.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(0.000F, -0.000F, -0.400F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(276, 2).addBox(-1.000F, -1.000F, -1.000F, 2.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(0.000F, -0.000F, -1.100F, -0.0000F, 0.0000F, -0.7854F));
        return part;
    }

    private static PartDefinition build_rotary_beam(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("rotary_beam", CubeListBuilder.create()
                , PartPose.offset(0.000F, -0.000F, -7.000F));
        return part;
    }

    private static PartDefinition build_petal_ur(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("petal_ur", CubeListBuilder.create()
                , PartPose.offset(4.000F, -3.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(140, 24).addBox(-1.500F, -6.000F, -1.000F, 3.000F, 12.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.459F, -2.791F, -2.332F, 0.2094F, 0.1396F, 0.9425F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(152, 24).addBox(-7.500F, -6.500F, 0.000F, 15.000F, 13.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.459F, -2.791F, -2.332F, 0.2094F, 0.1396F, 0.9425F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(184, 24).addBox(-6.500F, -6.000F, 0.000F, 13.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.595F, -2.798F, -1.800F, 0.2094F, 0.5934F, 0.9425F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(212, 24).addBox(-1.000F, -6.000F, -1.000F, 2.000F, 12.000F, 2.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(10.761F, -9.764F, -4.082F, 0.1396F, 0.1047F, 0.7330F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(222, 24).addBox(-8.000F, -6.500F, 0.000F, 16.000F, 13.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(10.761F, -9.764F, -4.082F, 0.1396F, 0.1047F, 0.7330F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(256, 24).addBox(-7.000F, -6.000F, 0.000F, 14.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(10.854F, -9.783F, -3.540F, 0.1396F, 0.5585F, 0.7330F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(286, 24).addBox(-1.000F, -5.500F, -1.000F, 2.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(16.224F, -17.761F, -4.920F, 0.0349F, 0.0698F, 0.4887F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(296, 24).addBox(-7.000F, -6.000F, 0.000F, 14.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(16.224F, -17.761F, -4.920F, 0.0349F, 0.0698F, 0.4887F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(326, 24).addBox(-6.000F, -5.500F, 0.000F, 12.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(16.267F, -17.760F, -4.372F, 0.0349F, 0.5236F, 0.4887F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(352, 24).addBox(-0.500F, -5.500F, -0.500F, 1.000F, 11.000F, 1.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(19.282F, -26.437F, -4.721F, -0.0698F, 0.0349F, 0.2094F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(358, 24).addBox(-5.000F, -6.000F, 0.000F, 10.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(19.282F, -26.437F, -4.721F, -0.0698F, 0.0349F, 0.2094F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(380, 24).addBox(-4.000F, -5.500F, 0.000F, 8.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(19.292F, -26.395F, -4.173F, -0.0698F, 0.4887F, 0.2094F));
        return part;
    }

    private static PartDefinition build_petal_ul(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("petal_ul", CubeListBuilder.create()
                , PartPose.offset(-4.000F, -3.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(140, 24).addBox(-1.500F, -6.000F, -1.000F, 3.000F, 12.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.459F, -2.791F, -2.332F, 0.2094F, -0.1396F, -0.9425F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(152, 24).addBox(-7.500F, -6.500F, 0.000F, 15.000F, 13.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.459F, -2.791F, -2.332F, 0.2094F, -0.1396F, -0.9425F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(184, 24).addBox(-6.500F, -6.000F, 0.000F, 13.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.595F, -2.798F, -1.800F, 0.2094F, -0.5934F, -0.9425F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(212, 24).addBox(-1.000F, -6.000F, -1.000F, 2.000F, 12.000F, 2.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-10.761F, -9.764F, -4.082F, 0.1396F, -0.1047F, -0.7330F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(222, 24).addBox(-8.000F, -6.500F, 0.000F, 16.000F, 13.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-10.761F, -9.764F, -4.082F, 0.1396F, -0.1047F, -0.7330F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(256, 24).addBox(-7.000F, -6.000F, 0.000F, 14.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-10.854F, -9.783F, -3.540F, 0.1396F, -0.5585F, -0.7330F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(286, 24).addBox(-1.000F, -5.500F, -1.000F, 2.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-16.224F, -17.761F, -4.920F, 0.0349F, -0.0698F, -0.4887F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(296, 24).addBox(-7.000F, -6.000F, 0.000F, 14.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-16.224F, -17.761F, -4.920F, 0.0349F, -0.0698F, -0.4887F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(326, 24).addBox(-6.000F, -5.500F, 0.000F, 12.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-16.267F, -17.760F, -4.372F, 0.0349F, -0.5236F, -0.4887F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(352, 24).addBox(-0.500F, -5.500F, -0.500F, 1.000F, 11.000F, 1.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-19.282F, -26.437F, -4.721F, -0.0698F, -0.0349F, -0.2094F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(358, 24).addBox(-5.000F, -6.000F, 0.000F, 10.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-19.282F, -26.437F, -4.721F, -0.0698F, -0.0349F, -0.2094F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(380, 24).addBox(-4.000F, -5.500F, 0.000F, 8.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-19.292F, -26.395F, -4.173F, -0.0698F, -0.4887F, -0.2094F));
        return part;
    }

    private static PartDefinition build_petal_lr(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("petal_lr", CubeListBuilder.create()
                , PartPose.offset(4.000F, 3.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(398, 24).addBox(-1.500F, -5.500F, -1.000F, 3.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.143F, 2.397F, -2.229F, 0.2094F, 0.1396F, 2.2340F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(296, 24).addBox(-7.000F, -6.000F, 0.000F, 14.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.143F, 2.397F, -2.229F, 0.2094F, 0.1396F, 2.2340F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(326, 24).addBox(-6.000F, -5.500F, 0.000F, 12.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.187F, 2.526F, -1.697F, 0.2094F, 0.5934F, 2.2340F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(286, 24).addBox(-1.000F, -5.500F, -1.000F, 2.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(11.087F, 6.836F, -3.807F, 0.1396F, 0.1047F, 1.9897F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(410, 24).addBox(-7.500F, -6.000F, 0.000F, 15.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(11.087F, 6.836F, -3.807F, 0.1396F, 0.1047F, 1.9897F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(442, 24).addBox(-6.500F, -5.500F, 0.000F, 13.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(11.134F, 6.919F, -3.265F, 0.1396F, 0.5585F, 1.9897F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(286, 24).addBox(-1.000F, -5.500F, -1.000F, 2.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(19.973F, 9.021F, -4.576F, 0.0349F, 0.0698F, 1.6755F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(470, 24).addBox(-6.500F, -6.000F, 0.000F, 13.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(19.973F, 9.021F, -4.576F, 0.0349F, 0.0698F, 1.6755F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(2, 42).addBox(-5.500F, -5.500F, 0.000F, 11.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(19.988F, 9.061F, -4.028F, 0.0349F, 0.5236F, 1.6755F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(26, 42).addBox(-0.500F, -5.000F, -0.500F, 1.000F, 10.000F, 1.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(28.606F, 8.384F, -4.412F, -0.0698F, 0.0349F, 1.3265F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(32, 42).addBox(-4.500F, -5.500F, 0.000F, 9.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(28.606F, 8.384F, -4.412F, -0.0698F, 0.0349F, 1.3265F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(52, 42).addBox(-3.500F, -5.000F, 0.000F, 7.000F, 10.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(28.574F, 8.412F, -3.864F, -0.0698F, 0.4887F, 1.3265F));
        return part;
    }

    private static PartDefinition build_petal_ll(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("petal_ll", CubeListBuilder.create()
                , PartPose.offset(-4.000F, 3.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(398, 24).addBox(-1.500F, -5.500F, -1.000F, 3.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.143F, 2.397F, -2.229F, 0.2094F, -0.1396F, -2.2340F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(296, 24).addBox(-7.000F, -6.000F, 0.000F, 14.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.143F, 2.397F, -2.229F, 0.2094F, -0.1396F, -2.2340F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(326, 24).addBox(-6.000F, -5.500F, 0.000F, 12.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.187F, 2.526F, -1.697F, 0.2094F, -0.5934F, -2.2340F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(286, 24).addBox(-1.000F, -5.500F, -1.000F, 2.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-11.087F, 6.836F, -3.807F, 0.1396F, -0.1047F, -1.9897F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(410, 24).addBox(-7.500F, -6.000F, 0.000F, 15.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-11.087F, 6.836F, -3.807F, 0.1396F, -0.1047F, -1.9897F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(442, 24).addBox(-6.500F, -5.500F, 0.000F, 13.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-11.134F, 6.919F, -3.265F, 0.1396F, -0.5585F, -1.9897F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(286, 24).addBox(-1.000F, -5.500F, -1.000F, 2.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-19.973F, 9.021F, -4.576F, 0.0349F, -0.0698F, -1.6755F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(470, 24).addBox(-6.500F, -6.000F, 0.000F, 13.000F, 12.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-19.973F, 9.021F, -4.576F, 0.0349F, -0.0698F, -1.6755F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(2, 42).addBox(-5.500F, -5.500F, 0.000F, 11.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-19.988F, 9.061F, -4.028F, 0.0349F, -0.5236F, -1.6755F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(26, 42).addBox(-0.500F, -5.000F, -0.500F, 1.000F, 10.000F, 1.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(-28.606F, 8.384F, -4.412F, -0.0698F, -0.0349F, -1.3265F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(32, 42).addBox(-4.500F, -5.500F, 0.000F, 9.000F, 11.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-28.606F, 8.384F, -4.412F, -0.0698F, -0.0349F, -1.3265F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(52, 42).addBox(-3.500F, -5.000F, 0.000F, 7.000F, 10.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-28.574F, 8.412F, -3.864F, -0.0698F, -0.4887F, -1.3265F));
        return part;
    }

    private static PartDefinition build_back_sepal_r(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("back_sepal_r", CubeListBuilder.create()
                , PartPose.offset(5.000F, -4.000F, 5.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(72, 24).addBox(-6.000F, -7.500F, 0.000F, 12.000F, 15.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(1.584F, -4.423F, 1.299F, -0.3142F, -0.2443F, 0.5585F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(96, 24).addBox(-6.000F, -8.000F, 0.000F, 12.000F, 16.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(7.097F, -15.118F, 7.497F, -0.6632F, -0.3491F, 0.7330F));
        return part;
    }

    private static PartDefinition build_back_sepal_l(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("back_sepal_l", CubeListBuilder.create()
                , PartPose.offset(-5.000F, -4.000F, 5.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(72, 24).addBox(-6.000F, -7.500F, 0.000F, 12.000F, 15.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-1.584F, -4.423F, 1.299F, -0.3142F, 0.2443F, -0.5585F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(96, 24).addBox(-6.000F, -8.000F, 0.000F, 12.000F, 16.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.097F, -15.118F, 7.497F, -0.6632F, 0.3491F, -0.7330F));
        return part;
    }

    private static PartDefinition build_lash_r_base(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_r_base", CubeListBuilder.create()
                , PartPose.offset(6.000F, -0.000F, 2.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(68, 42).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.000F, -0.800F, 0.000F, -0.0000F, 0.0000F, -0.2443F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(68, 42).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(9.000F, -1.200F, 0.000F, -0.0000F, 0.0000F, 0.1745F));
        return part;
    }

    private static PartDefinition build_lash_r_mid(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_r_mid", CubeListBuilder.create()
                , PartPose.offset(12.000F, -1.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(68, 42).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.000F, 0.400F, 0.000F, -0.0000F, 0.0000F, 0.1047F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(68, 42).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(9.000F, -0.800F, 0.000F, -0.0000F, 0.0000F, -0.3840F));
        return part;
    }

    private static PartDefinition build_lash_r_tip(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_r_tip", CubeListBuilder.create()
                , PartPose.offset(12.000F, -2.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(88, 42).addBox(-1.500F, -1.500F, -1.500F, 3.000F, 3.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(1.200F, -0.400F, 0.000F, -0.0000F, 0.0000F, -0.4538F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(102, 42).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.400F, -3.900F, 0.000F, -0.0000F, 1.1519F, -0.2443F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(102, 42).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.300F, 3.000F, 0.000F, -0.0000F, 1.1519F, -3.3859F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(102, 42).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.800F, -0.500F, -3.500F, -1.5708F, 1.1519F, -0.2443F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(102, 42).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(2.800F, -0.500F, 3.500F, 1.5708F, 1.1519F, -0.2443F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(114, 42).addBox(-3.000F, -1.000F, -1.000F, 6.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(4.975F, -2.241F, 0.000F, -0.0000F, 0.0000F, -0.4538F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(132, 42).addBox(-3.000F, -0.500F, -0.500F, 6.000F, 1.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(9.469F, -4.433F, 0.000F, -0.0000F, 0.0000F, -0.4538F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(148, 42).addBox(-6.000F, -1.500F, 0.000F, 12.000F, 3.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(7.312F, -3.381F, 0.000F, -0.0000F, 0.0000F, -0.4538F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(148, 42).addBox(-6.000F, -1.500F, 0.000F, 12.000F, 3.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(7.312F, -3.381F, 0.000F, -1.5708F, 0.0000F, -0.4538F));
        return part;
    }

    private static PartDefinition build_lash_beam_r(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_beam_r", CubeListBuilder.create()
                , PartPose.offset(4.000F, -1.000F, -1.000F));
        return part;
    }

    private static PartDefinition build_lash_l_base(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_l_base", CubeListBuilder.create()
                , PartPose.offset(-6.000F, -0.000F, 2.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(68, 42).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.000F, -0.800F, 0.000F, -0.0000F, 0.0000F, 0.2443F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(68, 42).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-9.000F, -1.200F, 0.000F, -0.0000F, 0.0000F, -0.1745F));
        return part;
    }

    private static PartDefinition build_lash_l_mid(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_l_mid", CubeListBuilder.create()
                , PartPose.offset(-12.000F, -1.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(68, 42).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.000F, 0.400F, 0.000F, -0.0000F, 0.0000F, -0.1047F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(68, 42).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(-9.000F, -0.800F, 0.000F, -0.0000F, 0.0000F, 0.3840F));
        return part;
    }

    private static PartDefinition build_lash_l_tip(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_l_tip", CubeListBuilder.create()
                , PartPose.offset(-12.000F, -2.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(88, 42).addBox(-1.500F, -1.500F, -1.500F, 3.000F, 3.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-1.200F, -0.400F, 0.000F, -0.0000F, 0.0000F, 0.4538F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(102, 42).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.400F, -3.900F, 0.000F, -0.0000F, -1.1519F, 0.2443F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(102, 42).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.300F, 3.000F, 0.000F, -0.0000F, -1.1519F, 3.3859F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(102, 42).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.800F, -0.500F, -3.500F, -1.5708F, -1.1519F, 0.2443F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(102, 42).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-2.800F, -0.500F, 3.500F, 1.5708F, -1.1519F, 0.2443F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(114, 42).addBox(-3.000F, -1.000F, -1.000F, 6.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-4.975F, -2.241F, 0.000F, -0.0000F, 0.0000F, 0.4538F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(132, 42).addBox(-3.000F, -0.500F, -0.500F, 6.000F, 1.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-9.469F, -4.433F, 0.000F, -0.0000F, 0.0000F, 0.4538F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(148, 42).addBox(-6.000F, -1.500F, 0.000F, 12.000F, 3.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.312F, -3.381F, 0.000F, -0.0000F, 0.0000F, 0.4538F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(148, 42).addBox(-6.000F, -1.500F, 0.000F, 12.000F, 3.000F, 0.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-7.312F, -3.381F, 0.000F, -1.5708F, 0.0000F, 0.4538F));
        return part;
    }

    private static PartDefinition build_lash_beam_l(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_beam_l", CubeListBuilder.create()
                , PartPose.offset(-4.000F, -1.000F, -1.000F));
        return part;
    }

    private static PartDefinition build_frost_ring(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("frost_ring", CubeListBuilder.create()
                , PartPose.offset(0.000F, -1.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(174, 42).addBox(-1.500F, -4.500F, -1.500F, 3.000F, 9.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -3.500F, 24.000F, 0.3142F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(174, 42).addBox(-1.500F, -4.500F, -1.500F, 3.000F, 9.000F, 3.000F, new CubeDeformation(inflate + 0.002F)), PartPose.offsetAndRotation(20.785F, -3.500F, 12.000F, 0.3142F, 1.0472F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(174, 42).addBox(-1.500F, -4.500F, -1.500F, 3.000F, 9.000F, 3.000F, new CubeDeformation(inflate + 0.004F)), PartPose.offsetAndRotation(20.785F, -3.500F, -12.000F, 0.3142F, 2.0944F, -0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(174, 42).addBox(-1.500F, -4.500F, -1.500F, 3.000F, 9.000F, 3.000F, new CubeDeformation(inflate + 0.006F)), PartPose.offsetAndRotation(0.000F, -3.500F, -24.000F, 0.3142F, 3.1416F, -0.0000F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(174, 42).addBox(-1.500F, -4.500F, -1.500F, 3.000F, 9.000F, 3.000F, new CubeDeformation(inflate + 0.008F)), PartPose.offsetAndRotation(-20.785F, -3.500F, -12.000F, 0.3142F, 4.1888F, -0.0000F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(174, 42).addBox(-1.500F, -4.500F, -1.500F, 3.000F, 9.000F, 3.000F, new CubeDeformation(inflate + 0.010F)), PartPose.offsetAndRotation(-20.785F, -3.500F, 12.000F, 0.3142F, 5.2360F, -0.0000F));
        return part;
    }

    private static PartDefinition build_fx_anchor(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("fx_anchor", CubeListBuilder.create()
                , PartPose.offset(0.000F, -45.580F, -34.380F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
