// Overhauled Genshin-accurate CryoRegisvineModel (158 cubes, 512x512 Box-UV + Emissive)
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
                .texOffs(2, 2).addBox(-6.000F, -6.200F, -6.000F, 12.000F, 6.000F, 12.000F, new CubeDeformation(inflate + 0.000F))
                , PartPose.offset(0.000F, -0.000F, 0.000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(52, 2).addBox(-4.500F, -2.500F, -4.500F, 9.000F, 5.000F, 9.000F, new CubeDeformation(inflate + 0.018F)), PartPose.offsetAndRotation(0.000F, -7.500F, 0.000F, -0.0000F, 0.3927F, -0.0000F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(90, 2).addBox(-7.000F, -1.000F, -7.000F, 14.000F, 2.000F, 14.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -1.000F, 0.000F, -0.0000F, 0.7854F, -0.0000F));
        part.addOrReplaceChild("root_m0_0", CubeListBuilder.create().texOffs(148, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + 0.714F, inflate + 0.474F, inflate + 0.714F)), PartPose.offsetAndRotation(1.729F, -7.600F, 6.056F, 2.2339F, 0.3365F, 0.0000F));
        part.addOrReplaceChild("root_m0_1", CubeListBuilder.create().texOffs(162, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + 0.396F, inflate + 0.572F, inflate + 0.396F)), PartPose.offsetAndRotation(3.616F, -7.600F, 10.382F, 0.9328F, 0.4825F, 0.0000F));
        part.addOrReplaceChild("root_m0_2", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + 0.478F, inflate + 0.606F, inflate + 0.478F)), PartPose.offsetAndRotation(5.858F, -3.200F, 13.688F, 0.5534F, 0.7681F, 0.0000F));
        part.addOrReplaceChild("root_m0_3", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + 0.174F, inflate + -0.611F, inflate + 0.174F)), PartPose.offsetAndRotation(7.987F, 1.100F, 15.216F, 0.5656F, 1.2182F, 0.0000F));
        part.addOrReplaceChild("root_m1_0", CubeListBuilder.create().texOffs(148, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + 0.075F, inflate + -0.344F, inflate + 0.075F)), PartPose.offsetAndRotation(4.997F, -6.200F, 2.843F, 2.0655F, 0.9935F, 0.0000F));
        part.addOrReplaceChild("root_m1_1", CubeListBuilder.create().texOffs(162, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + -0.148F, inflate + -0.013F, inflate + -0.148F)), PartPose.offsetAndRotation(8.007F, -5.700F, 5.105F, 0.9076F, 0.8613F, 0.0000F));
        part.addOrReplaceChild("root_m1_2", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + 0.101F, inflate + -0.214F, inflate + 0.101F)), PartPose.offsetAndRotation(10.107F, -2.300F, 7.343F, 0.5551F, 0.5776F, 0.0000F));
        part.addOrReplaceChild("root_m1_3", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + -0.173F, inflate + -1.014F, inflate + -0.173F)), PartPose.offsetAndRotation(10.874F, 1.000F, 9.117F, 0.5171F, 0.1565F, 0.0000F));
        part.addOrReplaceChild("root_m2_0", CubeListBuilder.create().texOffs(148, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + 0.459F, inflate + 0.177F, inflate + 0.459F)), PartPose.offsetAndRotation(5.609F, -7.100F, -2.752F, 2.1786F, 2.0980F, 0.0000F));
        part.addOrReplaceChild("root_m2_1", CubeListBuilder.create().texOffs(162, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + 0.176F, inflate + 0.280F, inflate + 0.176F)), PartPose.offsetAndRotation(9.104F, -6.900F, -5.217F, 0.8987F, 2.2727F, 0.0000F));
        part.addOrReplaceChild("root_m2_2", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + 0.358F, inflate + 0.302F, inflate + 0.358F)), PartPose.offsetAndRotation(11.472F, -2.850F, -7.826F, 0.5476F, 2.6017F, 0.0000F));
        part.addOrReplaceChild("root_m2_3", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + 0.086F, inflate + -0.765F, inflate + 0.086F)), PartPose.offsetAndRotation(12.272F, 1.050F, -10.081F, 0.5858F, 3.0795F, 0.0000F));
        part.addOrReplaceChild("root_m3_0", CubeListBuilder.create().texOffs(148, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + -0.246F, inflate + -0.867F, inflate + -0.246F)), PartPose.offsetAndRotation(2.819F, -5.100F, -4.488F, 1.8921F, 2.5307F, 0.0000F));
        part.addOrReplaceChild("root_m3_1", CubeListBuilder.create().texOffs(162, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + -0.424F, inflate + -0.565F, inflate + -0.424F)), PartPose.offsetAndRotation(4.607F, -4.350F, -6.781F, 0.8457F, 2.4245F, 0.0000F));
        part.addOrReplaceChild("root_m3_2", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + -0.125F, inflate + -0.725F, inflate + -0.125F)), PartPose.offsetAndRotation(6.275F, -1.650F, -8.415F, 0.5727F, 2.2275F, 0.0000F));
        part.addOrReplaceChild("root_m3_3", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + -0.295F, inflate + -1.288F, inflate + -0.295F)), PartPose.offsetAndRotation(7.575F, 1.000F, -9.172F, 0.4570F, 1.8920F, 0.0000F));
        part.addOrReplaceChild("root_m4_0", CubeListBuilder.create().texOffs(148, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + -0.000F, inflate + -0.523F, inflate + -0.000F)), PartPose.offsetAndRotation(-3.272F, -5.800F, -4.605F, 1.9990F, -2.4700F, 0.0000F));
        part.addOrReplaceChild("root_m4_1", CubeListBuilder.create().texOffs(162, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + -0.268F, inflate + -0.236F, inflate + -0.268F)), PartPose.offsetAndRotation(-5.583F, -5.200F, -7.183F, 0.8862F, -2.3499F, 0.0000F));
        part.addOrReplaceChild("root_m4_2", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + -0.002F, inflate + -0.406F, inflate + -0.002F)), PartPose.offsetAndRotation(-7.715F, -2.050F, -8.922F, 0.5432F, -2.1006F, 0.0000F));
        part.addOrReplaceChild("root_m4_3", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + -0.202F, inflate + -1.152F, inflate + -0.202F)), PartPose.offsetAndRotation(-9.313F, 1.000F, -9.556F, 0.4898F, -1.7154F, 0.0000F));
        part.addOrReplaceChild("root_m5_0", CubeListBuilder.create().texOffs(148, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + 0.813F, inflate + 0.678F, inflate + 0.813F)), PartPose.offsetAndRotation(-6.453F, -8.000F, -1.377F, 2.2644F, -1.8436F, 0.0000F));
        part.addOrReplaceChild("root_m5_1", CubeListBuilder.create().texOffs(162, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + 0.480F, inflate + 0.716F, inflate + 0.480F)), PartPose.offsetAndRotation(-11.073F, -8.100F, -3.077F, 0.9272F, -1.9988F, 0.0000F));
        part.addOrReplaceChild("root_m5_2", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + 0.546F, inflate + 0.789F, inflate + 0.546F)), PartPose.offsetAndRotation(-14.577F, -3.400F, -5.229F, 0.5269F, -2.3137F, 0.0000F));
        part.addOrReplaceChild("root_m5_3", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + 0.226F, inflate + -0.459F, inflate + 0.226F)), PartPose.offsetAndRotation(-16.264F, 1.200F, -7.433F, 0.5898F, -2.7255F, 0.0000F));
        part.addOrReplaceChild("root_m6_0", CubeListBuilder.create().texOffs(148, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + -0.090F, inflate + -0.653F, inflate + -0.090F)), PartPose.offsetAndRotation(-3.725F, -5.500F, 4.113F, 1.9709F, -0.6604F, 0.0000F));
        part.addOrReplaceChild("root_m6_1", CubeListBuilder.create().texOffs(162, 2).addBox(-1.500F, -3.000F, -1.500F, 3.000F, 6.000F, 3.000F, new CubeDeformation(inflate + -0.288F, inflate + -0.368F, inflate + -0.288F)), PartPose.offsetAndRotation(-5.519F, -4.900F, 6.848F, 0.8966F, -0.4995F, 0.0000F));
        part.addOrReplaceChild("root_m6_2", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + -0.011F, inflate + -0.429F, inflate + -0.011F)), PartPose.offsetAndRotation(-6.511F, -1.900F, 9.348F, 0.5712F, -0.1957F, 0.0000F));
        part.addOrReplaceChild("root_m6_3", CubeListBuilder.create().texOffs(176, 2).addBox(-1.000F, -3.000F, -1.000F, 2.000F, 6.000F, 2.000F, new CubeDeformation(inflate + -0.261F, inflate + -1.197F, inflate + -0.261F)), PartPose.offsetAndRotation(-6.531F, 1.000F, 11.169F, 0.5732F, 0.2513F, 0.0000F));
        part.addOrReplaceChild("root_b0", CubeListBuilder.create().texOffs(186, 2).addBox(-2.000F, -2.000F, -3.000F, 4.000F, 4.000F, 6.000F, new CubeDeformation(inflate + 0.306F, inflate + 0.058F, inflate + 2.554F)), PartPose.offsetAndRotation(5.055F, -0.700F, 6.958F, -0.6043F, 0.6283F, 0.0000F));
        part.addOrReplaceChild("root_b1", CubeListBuilder.create().texOffs(186, 2).addBox(-2.000F, -2.000F, -3.000F, 4.000F, 4.000F, 6.000F, new CubeDeformation(inflate + -0.385F, inflate + -0.557F, inflate + 1.362F)), PartPose.offsetAndRotation(7.395F, -0.550F, 0.258F, -0.6128F, 1.5359F, 0.0000F));
        part.addOrReplaceChild("root_b2", CubeListBuilder.create().texOffs(186, 2).addBox(-2.000F, -2.000F, -3.000F, 4.000F, 4.000F, 6.000F, new CubeDeformation(inflate + 0.034F, inflate + -0.182F, inflate + 2.152F)), PartPose.offsetAndRotation(6.057F, -0.600F, -5.453F, -0.6116F, 2.3038F, 0.0000F));
        part.addOrReplaceChild("root_b3", CubeListBuilder.create().texOffs(186, 2).addBox(-2.000F, -2.000F, -3.000F, 4.000F, 4.000F, 6.000F, new CubeDeformation(inflate + -0.583F, inflate + -0.731F, inflate + 0.695F)), PartPose.offsetAndRotation(2.510F, -0.400F, -6.212F, -0.5880F, 2.7576F, 0.0000F));
        part.addOrReplaceChild("root_b4", CubeListBuilder.create().texOffs(186, 2).addBox(-2.000F, -2.000F, -3.000F, 4.000F, 4.000F, 6.000F, new CubeDeformation(inflate + -0.224F, inflate + -0.416F, inflate + 1.833F)), PartPose.offsetAndRotation(-6.146F, -0.600F, -4.802F, -0.6070F, -2.2340F, 0.0000F));
        part.addOrReplaceChild("root_b5", CubeListBuilder.create().texOffs(186, 2).addBox(-2.000F, -2.000F, -3.000F, 4.000F, 4.000F, 6.000F, new CubeDeformation(inflate + 0.380F, inflate + 0.124F, inflate + 2.900F)), PartPose.offsetAndRotation(-8.607F, -0.600F, 2.797F, -0.5829F, -1.2566F, 0.0000F));
        part.addOrReplaceChild("root_b6", CubeListBuilder.create().texOffs(186, 2).addBox(-2.000F, -2.000F, -3.000F, 4.000F, 4.000F, 6.000F, new CubeDeformation(inflate + -0.496F, inflate + -0.656F, inflate + 1.153F)), PartPose.offsetAndRotation(-2.209F, -0.500F, 6.800F, -0.6030F, -0.3142F, 0.0000F));
        part.addOrReplaceChild("c_27", CubeListBuilder.create().texOffs(208, 2).addBox(-4.500F, -3.500F, 0.000F, 9.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(2.457F, -13.122F, 4.256F, -0.4887F, 0.5236F, -0.0000F));
        part.addOrReplaceChild("c_28", CubeListBuilder.create().texOffs(228, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(4.383F, -15.461F, 7.591F, -1.2915F, 0.5236F, -0.0000F));
        part.addOrReplaceChild("c_29", CubeListBuilder.create().texOffs(252, 2).addBox(-4.500F, -4.000F, 0.000F, 9.000F, 8.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(6.902F, -13.957F, 11.954F, -2.1642F, 0.5236F, -0.0000F));
        part.addOrReplaceChild("c_30", CubeListBuilder.create().texOffs(272, 2).addBox(-4.000F, -3.000F, 0.000F, 8.000F, 6.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.090F)), PartPose.offsetAndRotation(2.434F, -12.584F, 4.215F, -0.4887F, 0.5236F, -0.0000F));
        part.addOrReplaceChild("c_31", CubeListBuilder.create().texOffs(290, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.090F)), PartPose.offsetAndRotation(4.264F, -14.793F, 7.385F, -1.2915F, 0.5236F, -0.0000F));
        part.addOrReplaceChild("c_32", CubeListBuilder.create().texOffs(208, 2).addBox(-4.500F, -3.500F, 0.000F, 9.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(4.915F, -12.422F, 0.000F, -0.4887F, 1.5708F, -0.0000F));
        part.addOrReplaceChild("c_33", CubeListBuilder.create().texOffs(228, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(8.765F, -14.761F, 0.000F, -1.2915F, 1.5708F, -0.0000F));
        part.addOrReplaceChild("c_34", CubeListBuilder.create().texOffs(252, 2).addBox(-4.500F, -4.000F, 0.000F, 9.000F, 8.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(13.803F, -13.257F, 0.000F, -2.1642F, 1.5708F, -0.0000F));
        part.addOrReplaceChild("c_35", CubeListBuilder.create().texOffs(272, 2).addBox(-4.000F, -3.000F, 0.000F, 8.000F, 6.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.090F)), PartPose.offsetAndRotation(4.868F, -11.884F, 0.000F, -0.4887F, 1.5708F, -0.0000F));
        part.addOrReplaceChild("c_36", CubeListBuilder.create().texOffs(290, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.090F)), PartPose.offsetAndRotation(8.527F, -14.093F, 0.000F, -1.2915F, 1.5708F, -0.0000F));
        part.addOrReplaceChild("c_37", CubeListBuilder.create().texOffs(208, 2).addBox(-4.500F, -3.500F, 0.000F, 9.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(2.457F, -13.122F, -4.256F, -0.4887F, 2.6180F, -0.0000F));
        part.addOrReplaceChild("c_38", CubeListBuilder.create().texOffs(228, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(4.383F, -15.461F, -7.591F, -1.2915F, 2.6180F, -0.0000F));
        part.addOrReplaceChild("c_39", CubeListBuilder.create().texOffs(252, 2).addBox(-4.500F, -4.000F, 0.000F, 9.000F, 8.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(6.902F, -13.957F, -11.954F, -2.1642F, 2.6180F, -0.0000F));
        part.addOrReplaceChild("c_40", CubeListBuilder.create().texOffs(272, 2).addBox(-4.000F, -3.000F, 0.000F, 8.000F, 6.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.090F)), PartPose.offsetAndRotation(2.434F, -12.584F, -4.215F, -0.4887F, 2.6180F, -0.0000F));
        part.addOrReplaceChild("c_41", CubeListBuilder.create().texOffs(290, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.090F)), PartPose.offsetAndRotation(4.264F, -14.793F, -7.385F, -1.2915F, 2.6180F, -0.0000F));
        part.addOrReplaceChild("c_42", CubeListBuilder.create().texOffs(208, 2).addBox(-4.500F, -3.500F, 0.000F, 9.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-2.457F, -12.422F, -4.256F, -0.4887F, 3.6652F, -0.0000F));
        part.addOrReplaceChild("c_43", CubeListBuilder.create().texOffs(228, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-4.383F, -14.761F, -7.591F, -1.2915F, 3.6652F, -0.0000F));
        part.addOrReplaceChild("c_44", CubeListBuilder.create().texOffs(252, 2).addBox(-4.500F, -4.000F, 0.000F, 9.000F, 8.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-6.902F, -13.257F, -11.954F, -2.1642F, 3.6652F, -0.0000F));
        part.addOrReplaceChild("c_45", CubeListBuilder.create().texOffs(272, 2).addBox(-4.000F, -3.000F, 0.000F, 8.000F, 6.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.090F)), PartPose.offsetAndRotation(-2.434F, -11.884F, -4.215F, -0.4887F, 3.6652F, -0.0000F));
        part.addOrReplaceChild("c_46", CubeListBuilder.create().texOffs(290, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.090F)), PartPose.offsetAndRotation(-4.264F, -14.093F, -7.385F, -1.2915F, 3.6652F, -0.0000F));
        part.addOrReplaceChild("c_47", CubeListBuilder.create().texOffs(208, 2).addBox(-4.500F, -3.500F, 0.000F, 9.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-4.915F, -13.122F, -0.000F, -0.4887F, 4.7124F, -0.0000F));
        part.addOrReplaceChild("c_48", CubeListBuilder.create().texOffs(228, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-8.765F, -15.461F, -0.000F, -1.2915F, 4.7124F, -0.0000F));
        part.addOrReplaceChild("c_49", CubeListBuilder.create().texOffs(252, 2).addBox(-4.500F, -4.000F, 0.000F, 9.000F, 8.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-13.803F, -13.957F, -0.000F, -2.1642F, 4.7124F, -0.0000F));
        part.addOrReplaceChild("c_50", CubeListBuilder.create().texOffs(272, 2).addBox(-4.000F, -3.000F, 0.000F, 8.000F, 6.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.090F)), PartPose.offsetAndRotation(-4.868F, -12.584F, -0.000F, -0.4887F, 4.7124F, -0.0000F));
        part.addOrReplaceChild("c_51", CubeListBuilder.create().texOffs(290, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.090F)), PartPose.offsetAndRotation(-8.527F, -14.793F, -0.000F, -1.2915F, 4.7124F, -0.0000F));
        part.addOrReplaceChild("c_52", CubeListBuilder.create().texOffs(208, 2).addBox(-4.500F, -3.500F, 0.000F, 9.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-2.457F, -12.422F, 4.256F, -0.4887F, 5.7596F, -0.0000F));
        part.addOrReplaceChild("c_53", CubeListBuilder.create().texOffs(228, 2).addBox(-5.500F, -3.500F, 0.000F, 11.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-4.383F, -14.761F, 7.591F, -1.2915F, 5.7596F, -0.0000F));
        part.addOrReplaceChild("c_54", CubeListBuilder.create().texOffs(252, 2).addBox(-4.500F, -4.000F, 0.000F, 9.000F, 8.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-6.902F, -13.257F, 11.954F, -2.1642F, 5.7596F, -0.0000F));
        part.addOrReplaceChild("c_55", CubeListBuilder.create().texOffs(272, 2).addBox(-4.000F, -3.000F, 0.000F, 8.000F, 6.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.090F)), PartPose.offsetAndRotation(-2.434F, -11.884F, 4.215F, -0.4887F, 5.7596F, -0.0000F));
        part.addOrReplaceChild("c_56", CubeListBuilder.create().texOffs(290, 2).addBox(-5.000F, -3.500F, 0.000F, 10.000F, 7.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.090F)), PartPose.offsetAndRotation(-4.264F, -14.093F, 7.385F, -1.2915F, 5.7596F, -0.0000F));
        return part;
    }

    private static PartDefinition build_root_core(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("root_core", CubeListBuilder.create()
                , PartPose.offset(0.000F, -6.800F, -7.800F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(312, 2).addBox(-3.000F, -3.000F, -1.500F, 6.000F, 6.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.600F, 0.800F, 0.2793F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(332, 2).addBox(-2.000F, -2.000F, -1.500F, 4.000F, 4.000F, 3.000F, new CubeDeformation(inflate + 0.018F)), PartPose.offsetAndRotation(0.000F, -0.600F, 0.000F, 0.2793F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(348, 2).addBox(-1.000F, -1.000F, -1.000F, 2.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -0.600F, -0.600F, 0.2793F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(358, 2).addBox(-2.500F, -1.500F, -0.500F, 5.000F, 3.000F, 1.000F, new CubeDeformation(inflate + 0.054F)), PartPose.offsetAndRotation(-2.600F, -3.200F, 1.600F, 0.3142F, 0.2793F, -0.4887F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(358, 2).addBox(-2.500F, -1.500F, -0.500F, 5.000F, 3.000F, 1.000F, new CubeDeformation(inflate + 0.072F)), PartPose.offsetAndRotation(2.600F, -3.200F, 1.600F, 0.3142F, -0.2793F, 0.4887F));
        return part;
    }

    private static PartDefinition build_stem_1(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("stem_1", CubeListBuilder.create()
                , PartPose.offset(0.000F, -8.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(372, 2).addBox(-4.500F, -4.500F, -4.500F, 9.000F, 9.000F, 9.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -3.100F, 0.900F, -0.2826F, 0.1396F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(410, 2).addBox(-4.000F, -3.500F, -4.000F, 8.000F, 7.000F, 8.000F, new CubeDeformation(inflate + 0.018F)), PartPose.offsetAndRotation(0.000F, -8.200F, 2.800F, -0.4636F, 0.1047F, -0.0000F));
        return part;
    }

    private static PartDefinition build_stem_2(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("stem_2", CubeListBuilder.create()
                , PartPose.offset(0.000F, -10.000F, 3.700F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(444, 2).addBox(-3.500F, -3.500F, -3.500F, 7.000F, 7.000F, 7.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -1.800F, 0.900F, -0.4636F, 0.0698F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(474, 2).addBox(-3.000F, -5.500F, -3.000F, 6.000F, 11.000F, 6.000F, new CubeDeformation(inflate + 0.018F)), PartPose.offsetAndRotation(0.000F, -7.650F, 3.400F, -0.3715F, 0.0349F, -0.0000F));
        return part;
    }

    private static PartDefinition build_stem_3(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("stem_3", CubeListBuilder.create()
                , PartPose.offset(0.000F, -11.600F, 5.300F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(2, 22).addBox(-3.000F, -5.000F, -3.000F, 6.000F, 10.000F, 6.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -3.650F, -1.300F, 0.2355F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(28, 22).addBox(-2.500F, -5.000F, -2.500F, 5.000F, 10.000F, 5.000F, new CubeDeformation(inflate + 0.018F)), PartPose.offsetAndRotation(0.000F, -10.200F, -4.700F, 0.7288F, 0.0000F, -0.0000F));
        return part;
    }

    private static PartDefinition build_neck(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("neck", CubeListBuilder.create()
                , PartPose.offset(0.000F, -13.300F, -7.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(50, 22).addBox(-2.500F, -4.000F, -2.500F, 5.000F, 8.000F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.400F, -2.900F, 1.3171F, 0.0000F, -0.0000F));
        return part;
    }

    private static PartDefinition build_corolla_head(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("corolla_head", CubeListBuilder.create()
                .texOffs(98, 22).addBox(-2.500F, -2.500F, 1.200F, 5.000F, 5.000F, 4.000F, new CubeDeformation(inflate + 0.018F))
                , PartPose.offset(0.000F, -1.100F, -6.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(72, 22).addBox(-3.500F, -3.500F, -2.500F, 7.000F, 7.000F, 5.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.500F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(118, 22).addBox(-0.500F, -2.500F, -0.500F, 1.000F, 5.000F, 1.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -4.600F, -2.800F, -0.4538F, 0.0000F, 0.0000F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(124, 22).addBox(-0.500F, -3.000F, -0.500F, 1.000F, 6.000F, 1.000F, new CubeDeformation(inflate + 0.054F)), PartPose.offsetAndRotation(3.677F, -3.677F, -2.800F, -0.4538F, 0.0000F, 0.7854F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(118, 22).addBox(-0.500F, -2.500F, -0.500F, 1.000F, 5.000F, 1.000F, new CubeDeformation(inflate + 0.072F)), PartPose.offsetAndRotation(4.600F, -0.000F, -2.800F, -0.4538F, 0.0000F, 1.5708F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(124, 22).addBox(-0.500F, -3.000F, -0.500F, 1.000F, 6.000F, 1.000F, new CubeDeformation(inflate + 0.090F)), PartPose.offsetAndRotation(3.677F, 3.677F, -2.800F, -0.4538F, 0.0000F, 2.3562F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(118, 22).addBox(-0.500F, -2.500F, -0.500F, 1.000F, 5.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, 4.600F, -2.800F, -0.4538F, 0.0000F, 3.1416F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(124, 22).addBox(-0.500F, -3.000F, -0.500F, 1.000F, 6.000F, 1.000F, new CubeDeformation(inflate + 0.018F)), PartPose.offsetAndRotation(-3.677F, 3.677F, -2.800F, -0.4538F, 0.0000F, 3.9270F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(118, 22).addBox(-0.500F, -2.500F, -0.500F, 1.000F, 5.000F, 1.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(-4.600F, -0.000F, -2.800F, -0.4538F, 0.0000F, 4.7124F));
        part.addOrReplaceChild("c_9", CubeListBuilder.create().texOffs(124, 22).addBox(-0.500F, -3.000F, -0.500F, 1.000F, 6.000F, 1.000F, new CubeDeformation(inflate + 0.054F)), PartPose.offsetAndRotation(-3.677F, -3.677F, -2.800F, -0.4538F, 0.0000F, 5.4978F));
        part.addOrReplaceChild("c_10", CubeListBuilder.create().texOffs(130, 22).addBox(-2.000F, -0.500F, -0.500F, 4.000F, 1.000F, 1.000F, new CubeDeformation(inflate + 0.072F)), PartPose.offsetAndRotation(-5.000F, -0.600F, -4.200F, -0.0000F, 0.0000F, 0.3142F));
        part.addOrReplaceChild("c_11", CubeListBuilder.create().texOffs(130, 22).addBox(-2.000F, -0.500F, -0.500F, 4.000F, 1.000F, 1.000F, new CubeDeformation(inflate + 0.090F)), PartPose.offsetAndRotation(5.000F, -0.600F, -4.200F, -0.0000F, 0.0000F, -0.3142F));
        part.addOrReplaceChild("c_12", CubeListBuilder.create().texOffs(56, 100).addBox(-5.500F, -7.500F, 0.000F, 11.000F, 15.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(6.809F, 8.211F, 6.908F, -0.4189F, 0.3142F, 2.3736F));
        part.addOrReplaceChild("c_13", CubeListBuilder.create().texOffs(80, 100).addBox(-5.500F, -8.000F, 0.000F, 11.000F, 16.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(13.493F, 17.754F, 13.891F, -0.7330F, 0.4189F, 2.1991F));
        part.addOrReplaceChild("c_14", CubeListBuilder.create().texOffs(104, 100).addBox(-5.500F, -7.500F, 0.000F, 11.000F, 15.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-6.809F, 8.211F, 6.908F, -0.4189F, -0.3142F, -2.3736F));
        part.addOrReplaceChild("c_15", CubeListBuilder.create().texOffs(128, 100).addBox(-5.500F, -8.000F, 0.000F, 11.000F, 16.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-13.493F, 17.754F, 13.891F, -0.7330F, -0.4189F, -2.1991F));
        part.addOrReplaceChild("c_16", CubeListBuilder.create().texOffs(152, 100).addBox(-4.500F, -6.000F, 0.000F, 9.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(0.000F, -6.525F, 6.437F, -0.4189F, 0.0000F, -0.0000F));
        part.addOrReplaceChild("c_17", CubeListBuilder.create().texOffs(172, 100).addBox(-4.500F, -6.000F, 0.000F, 9.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(0.000F, -14.775F, 12.169F, -0.7679F, 0.0000F, -0.0000F));
        return part;
    }

    private static PartDefinition build_corolla_core(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("corolla_core", CubeListBuilder.create()
                , PartPose.offset(0.000F, -0.000F, -5.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(190, 22).addBox(-3.000F, -3.000F, -1.500F, 6.000F, 6.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(0.000F, -0.000F, 0.400F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(332, 2).addBox(-2.000F, -2.000F, -1.500F, 4.000F, 4.000F, 3.000F, new CubeDeformation(inflate + 0.018F)), PartPose.offsetAndRotation(0.000F, -0.000F, -0.400F, -0.0000F, 0.0000F, -0.7854F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(348, 2).addBox(-1.000F, -1.000F, -1.000F, 2.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(0.000F, -0.000F, -1.100F, -0.0000F, 0.0000F, -0.7854F));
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
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(210, 22).addBox(-1.500F, -6.000F, -1.000F, 3.000F, 12.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.459F, -2.791F, -2.332F, 0.2094F, 0.1396F, 0.9425F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(222, 22).addBox(-9.000F, -6.500F, 0.000F, 18.000F, 13.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(3.459F, -2.791F, -2.332F, 0.2094F, 0.1396F, 0.9425F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(260, 22).addBox(-1.000F, -6.000F, -1.000F, 2.000F, 12.000F, 2.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(10.761F, -9.764F, -4.082F, 0.1396F, 0.1047F, 0.7330F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(270, 22).addBox(-10.000F, -6.500F, 0.000F, 20.000F, 13.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(10.761F, -9.764F, -4.082F, 0.1396F, 0.1047F, 0.7330F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(312, 22).addBox(-1.000F, -5.500F, -1.000F, 2.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.072F)), PartPose.offsetAndRotation(16.224F, -17.761F, -4.920F, 0.0349F, 0.0698F, 0.4887F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(322, 22).addBox(-8.500F, -6.000F, 0.000F, 17.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(16.224F, -17.761F, -4.920F, 0.0349F, 0.0698F, 0.4887F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(358, 22).addBox(-0.500F, -5.500F, -0.500F, 1.000F, 11.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(19.282F, -26.437F, -4.721F, -0.0698F, 0.0349F, 0.2094F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(364, 22).addBox(-6.500F, -6.000F, 0.000F, 13.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(19.282F, -26.437F, -4.721F, -0.0698F, 0.0349F, 0.2094F));
        return part;
    }

    private static PartDefinition build_petal_ul(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("petal_ul", CubeListBuilder.create()
                , PartPose.offset(-4.000F, -3.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(210, 22).addBox(-1.500F, -6.000F, -1.000F, 3.000F, 12.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.459F, -2.791F, -2.332F, 0.2094F, -0.1396F, -0.9425F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(2, 62).addBox(-9.000F, -6.500F, 0.000F, 18.000F, 13.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-3.459F, -2.791F, -2.332F, 0.2094F, -0.1396F, -0.9425F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(260, 22).addBox(-1.000F, -6.000F, -1.000F, 2.000F, 12.000F, 2.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(-10.761F, -9.764F, -4.082F, 0.1396F, -0.1047F, -0.7330F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(42, 62).addBox(-10.000F, -6.500F, 0.000F, 20.000F, 13.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-10.761F, -9.764F, -4.082F, 0.1396F, -0.1047F, -0.7330F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(312, 22).addBox(-1.000F, -5.500F, -1.000F, 2.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.072F)), PartPose.offsetAndRotation(-16.224F, -17.761F, -4.920F, 0.0349F, -0.0698F, -0.4887F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(86, 62).addBox(-8.500F, -6.000F, 0.000F, 17.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-16.224F, -17.761F, -4.920F, 0.0349F, -0.0698F, -0.4887F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(358, 22).addBox(-0.500F, -5.500F, -0.500F, 1.000F, 11.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-19.282F, -26.437F, -4.721F, -0.0698F, -0.0349F, -0.2094F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(124, 62).addBox(-6.500F, -6.000F, 0.000F, 13.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-19.282F, -26.437F, -4.721F, -0.0698F, -0.0349F, -0.2094F));
        return part;
    }

    private static PartDefinition build_petal_lr(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("petal_lr", CubeListBuilder.create()
                , PartPose.offset(4.000F, 3.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(392, 22).addBox(-1.500F, -5.500F, -1.000F, 3.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.143F, 2.397F, -2.229F, 0.2094F, 0.1396F, 2.2340F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(404, 22).addBox(-8.000F, -6.000F, 0.000F, 16.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(3.143F, 2.397F, -2.229F, 0.2094F, 0.1396F, 2.2340F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(312, 22).addBox(-1.000F, -5.500F, -1.000F, 2.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(11.087F, 6.836F, -3.807F, 0.1396F, 0.1047F, 1.9897F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(438, 22).addBox(-9.000F, -6.000F, 0.000F, 18.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(11.087F, 6.836F, -3.807F, 0.1396F, 0.1047F, 1.9897F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(312, 22).addBox(-1.000F, -5.500F, -1.000F, 2.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.072F)), PartPose.offsetAndRotation(19.973F, 9.021F, -4.576F, 0.0349F, 0.0698F, 1.6755F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(156, 62).addBox(-8.000F, -6.000F, 0.000F, 16.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(19.973F, 9.021F, -4.576F, 0.0349F, 0.0698F, 1.6755F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(476, 22).addBox(-0.500F, -5.000F, -0.500F, 1.000F, 10.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(28.606F, 8.384F, -4.412F, -0.0698F, 0.0349F, 1.3265F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(482, 22).addBox(-6.000F, -5.500F, 0.000F, 12.000F, 11.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(28.606F, 8.384F, -4.412F, -0.0698F, 0.0349F, 1.3265F));
        return part;
    }

    private static PartDefinition build_petal_ll(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("petal_ll", CubeListBuilder.create()
                , PartPose.offset(-4.000F, 3.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(392, 22).addBox(-1.500F, -5.500F, -1.000F, 3.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.143F, 2.397F, -2.229F, 0.2094F, -0.1396F, -2.2340F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(2, 80).addBox(-8.000F, -6.000F, 0.000F, 16.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-3.143F, 2.397F, -2.229F, 0.2094F, -0.1396F, -2.2340F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(312, 22).addBox(-1.000F, -5.500F, -1.000F, 2.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.036F)), PartPose.offsetAndRotation(-11.087F, 6.836F, -3.807F, 0.1396F, -0.1047F, -1.9897F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(38, 80).addBox(-9.000F, -6.000F, 0.000F, 18.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-11.087F, 6.836F, -3.807F, 0.1396F, -0.1047F, -1.9897F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(312, 22).addBox(-1.000F, -5.500F, -1.000F, 2.000F, 11.000F, 2.000F, new CubeDeformation(inflate + 0.072F)), PartPose.offsetAndRotation(-19.973F, 9.021F, -4.576F, 0.0349F, -0.0698F, -1.6755F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(78, 80).addBox(-8.000F, -6.000F, 0.000F, 16.000F, 12.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-19.973F, 9.021F, -4.576F, 0.0349F, -0.0698F, -1.6755F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(476, 22).addBox(-0.500F, -5.000F, -0.500F, 1.000F, 10.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-28.606F, 8.384F, -4.412F, -0.0698F, -0.0349F, -1.3265F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(114, 80).addBox(-6.000F, -5.500F, 0.000F, 12.000F, 11.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-28.606F, 8.384F, -4.412F, -0.0698F, -0.0349F, -1.3265F));
        return part;
    }

    private static PartDefinition build_back_sepal_r(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("back_sepal_r", CubeListBuilder.create()
                , PartPose.offset(5.000F, -4.000F, 5.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(142, 22).addBox(-6.000F, -7.500F, 0.000F, 12.000F, 15.000F, 0.000F, new CubeDeformation(inflate + 0.500F, inflate + 0.300F, inflate + 0.060F)), PartPose.offsetAndRotation(1.584F, -4.423F, 1.299F, -0.3142F, -0.2443F, 0.5585F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(166, 22).addBox(-6.000F, -8.000F, 0.000F, 12.000F, 16.000F, 0.000F, new CubeDeformation(inflate + 0.500F, inflate + 0.300F, inflate + 0.060F)), PartPose.offsetAndRotation(7.097F, -15.118F, 7.497F, -0.6632F, -0.3491F, 0.7330F));
        return part;
    }

    private static PartDefinition build_back_sepal_l(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("back_sepal_l", CubeListBuilder.create()
                , PartPose.offset(-5.000F, -4.000F, 5.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(2, 100).addBox(-6.000F, -7.500F, 0.000F, 12.000F, 15.000F, 0.000F, new CubeDeformation(inflate + 0.500F, inflate + 0.300F, inflate + 0.060F)), PartPose.offsetAndRotation(-1.584F, -4.423F, 1.299F, -0.3142F, 0.2443F, -0.5585F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(28, 100).addBox(-6.000F, -8.000F, 0.000F, 12.000F, 16.000F, 0.000F, new CubeDeformation(inflate + 0.500F, inflate + 0.300F, inflate + 0.060F)), PartPose.offsetAndRotation(-7.097F, -15.118F, 7.497F, -0.6632F, 0.3491F, -0.7330F));
        return part;
    }

    private static PartDefinition build_lash_r_base(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_r_base", CubeListBuilder.create()
                , PartPose.offset(6.000F, -0.000F, 2.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(2, 40).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.000F, -0.800F, 0.000F, -0.0000F, 0.0000F, -0.2443F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(2, 40).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.018F)), PartPose.offsetAndRotation(9.000F, -1.200F, 0.000F, -0.0000F, 0.0000F, 0.1745F));
        return part;
    }

    private static PartDefinition build_lash_r_mid(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_r_mid", CubeListBuilder.create()
                , PartPose.offset(12.000F, -1.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(126, 40).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(3.000F, 0.400F, 0.000F, -0.0000F, 0.0000F, 0.1047F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(174, 40).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.018F)), PartPose.offsetAndRotation(9.000F, -0.800F, 0.000F, -0.0000F, 0.0000F, -0.3840F));
        return part;
    }

    private static PartDefinition build_lash_r_tip(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_r_tip", CubeListBuilder.create()
                , PartPose.offset(12.000F, -2.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(22, 40).addBox(-1.500F, -1.500F, -1.500F, 3.000F, 3.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(1.200F, -0.400F, 0.000F, -0.0000F, 0.0000F, -0.4538F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(36, 40).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.850F, inflate + 0.750F, inflate + 0.060F)), PartPose.offsetAndRotation(2.400F, -3.900F, 0.000F, -0.0000F, 1.1519F, -0.2443F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(36, 40).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.850F, inflate + 0.750F, inflate + 0.060F)), PartPose.offsetAndRotation(3.300F, 3.000F, 0.000F, -0.0000F, 1.1519F, -3.3859F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(36, 40).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.850F, inflate + 0.750F, inflate + 0.060F)), PartPose.offsetAndRotation(2.800F, -0.500F, -3.500F, -1.5708F, 1.1519F, -0.2443F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(36, 40).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.850F, inflate + 0.750F, inflate + 0.060F)), PartPose.offsetAndRotation(2.800F, -0.500F, 3.500F, 1.5708F, 1.1519F, -0.2443F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(48, 40).addBox(-3.000F, -1.000F, -1.000F, 6.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.090F)), PartPose.offsetAndRotation(4.975F, -2.241F, 0.000F, -0.0000F, 0.0000F, -0.4538F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(66, 40).addBox(-3.000F, -0.500F, -0.500F, 6.000F, 1.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(9.469F, -4.433F, 0.000F, -0.0000F, 0.0000F, -0.4538F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(82, 40).addBox(-6.000F, -1.500F, 0.000F, 12.000F, 3.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(7.312F, -3.381F, 0.000F, -0.0000F, 0.0000F, -0.4538F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(82, 40).addBox(-6.000F, -1.500F, 0.000F, 12.000F, 3.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(7.312F, -3.381F, 0.000F, -1.5708F, 0.0000F, -0.4538F));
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
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(2, 40).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.000F, -0.800F, 0.000F, -0.0000F, 0.0000F, 0.2443F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(2, 40).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.018F)), PartPose.offsetAndRotation(-9.000F, -1.200F, 0.000F, -0.0000F, 0.0000F, -0.1745F));
        return part;
    }

    private static PartDefinition build_lash_l_mid(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_l_mid", CubeListBuilder.create()
                , PartPose.offset(-12.000F, -1.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(150, 40).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-3.000F, 0.400F, 0.000F, -0.0000F, 0.0000F, -0.1047F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(174, 40).addBox(-3.500F, -1.000F, -1.000F, 7.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.018F)), PartPose.offsetAndRotation(-9.000F, -0.800F, 0.000F, -0.0000F, 0.0000F, 0.3840F));
        return part;
    }

    private static PartDefinition build_lash_l_tip(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_l_tip", CubeListBuilder.create()
                , PartPose.offset(-12.000F, -2.000F, 0.000F));
        part.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(22, 40).addBox(-1.500F, -1.500F, -1.500F, 3.000F, 3.000F, 3.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-1.200F, -0.400F, 0.000F, -0.0000F, 0.0000F, 0.4538F));
        part.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(36, 40).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.850F, inflate + 0.750F, inflate + 0.060F)), PartPose.offsetAndRotation(-2.400F, -3.900F, 0.000F, -0.0000F, -1.1519F, 0.2443F));
        part.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(36, 40).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.850F, inflate + 0.750F, inflate + 0.060F)), PartPose.offsetAndRotation(-3.300F, 3.000F, 0.000F, -0.0000F, -1.1519F, 3.3859F));
        part.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(36, 40).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.850F, inflate + 0.750F, inflate + 0.060F)), PartPose.offsetAndRotation(-2.800F, -0.500F, -3.500F, -1.5708F, -1.1519F, 0.2443F));
        part.addOrReplaceChild("c_4", CubeListBuilder.create().texOffs(36, 40).addBox(-2.500F, -3.500F, 0.000F, 5.000F, 7.000F, 0.000F, new CubeDeformation(inflate + 0.850F, inflate + 0.750F, inflate + 0.060F)), PartPose.offsetAndRotation(-2.800F, -0.500F, 3.500F, 1.5708F, -1.1519F, 0.2443F));
        part.addOrReplaceChild("c_5", CubeListBuilder.create().texOffs(48, 40).addBox(-3.000F, -1.000F, -1.000F, 6.000F, 2.000F, 2.000F, new CubeDeformation(inflate + 0.090F)), PartPose.offsetAndRotation(-4.975F, -2.241F, 0.000F, -0.0000F, 0.0000F, 0.4538F));
        part.addOrReplaceChild("c_6", CubeListBuilder.create().texOffs(66, 40).addBox(-3.000F, -0.500F, -0.500F, 6.000F, 1.000F, 1.000F, new CubeDeformation(inflate + 0.000F)), PartPose.offsetAndRotation(-9.469F, -4.433F, 0.000F, -0.0000F, 0.0000F, 0.4538F));
        part.addOrReplaceChild("c_7", CubeListBuilder.create().texOffs(82, 40).addBox(-6.000F, -1.500F, 0.000F, 12.000F, 3.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-7.312F, -3.381F, 0.000F, -0.0000F, 0.0000F, 0.4538F));
        part.addOrReplaceChild("c_8", CubeListBuilder.create().texOffs(82, 40).addBox(-6.000F, -1.500F, 0.000F, 12.000F, 3.000F, 0.000F, new CubeDeformation(inflate, inflate, inflate + 0.060F)), PartPose.offsetAndRotation(-7.312F, -3.381F, 0.000F, -1.5708F, 0.0000F, 0.4538F));
        return part;
    }

    private static PartDefinition build_lash_beam_l(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("lash_beam_l", CubeListBuilder.create()
                , PartPose.offset(-4.000F, -1.000F, -1.000F));
        return part;
    }

    private static PartDefinition build_frost_ring(PartDefinition parent, float inflate) {
        return parent.addOrReplaceChild("frost_ring", CubeListBuilder.create(),
                PartPose.offset(0.000F, -1.000F, 0.000F));
    }

    private static PartDefinition build_fx_anchor(PartDefinition parent, float inflate) {
        PartDefinition part = parent.addOrReplaceChild("fx_anchor", CubeListBuilder.create()
                , PartPose.offset(0.000F, -45.580F, -34.380F));
        return part;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
