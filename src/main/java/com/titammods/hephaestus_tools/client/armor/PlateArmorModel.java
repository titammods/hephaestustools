package com.titammods.hephaestus_tools.client.armor;

import com.titammods.hephaestus_tools.HephaestusTools;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

public class PlateArmorModel {

    public static final ModelLayerLocation HELMET = layer("helmet");
    public static final ModelLayerLocation CHESTPLATE = layer("chestplate");
    public static final ModelLayerLocation LEGGINGS = layer("leggings");
    public static final ModelLayerLocation BOOTS = layer("boots");

    private static final PartPose RIGHT_ARM = PartPose.offset(-5.0F, 2.0F, 0.0F);
    private static final PartPose LEFT_ARM = PartPose.offset(5.0F, 2.0F, 0.0F);
    private static final PartPose RIGHT_LEG = PartPose.offset(-1.9F, 12.0F, 0.0F);
    private static final PartPose LEFT_LEG = PartPose.offset(1.9F, 12.0F, 0.0F);

    private PlateArmorModel() {}

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(HephaestusTools.MOD_ID, "plate_armor"), name);
    }

    private static LayerDefinition build(CubeListBuilder head, CubeListBuilder body, CubeListBuilder rightArm,
                                         CubeListBuilder leftArm, CubeListBuilder rightLeg, CubeListBuilder leftLeg,
                                         boolean helmetExtras, boolean armExtras) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition headPart = root.addOrReplaceChild("head", head, PartPose.ZERO);
        headPart.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", body, PartPose.ZERO);
        PartDefinition rightArmPart = root.addOrReplaceChild("right_arm", rightArm, RIGHT_ARM);
        PartDefinition leftArmPart = root.addOrReplaceChild("left_arm", leftArm, LEFT_ARM);
        root.addOrReplaceChild("right_leg", rightLeg, RIGHT_LEG);
        root.addOrReplaceChild("left_leg", leftLeg, LEFT_LEG);
        if (helmetExtras) {
            headPart.addOrReplaceChild("visor", CubeListBuilder.create()
                            .texOffs(32, 45).addBox(-4.6875F, -2.5F, -2F, 9.375F, 5F, 4F, new CubeDeformation(0F)),
                    PartPose.offsetAndRotation(0F, -6.81605F, -3.16593F, -0.20944F, 0F, 0F));
        }
        if (armExtras) {
            rightArmPart.addOrReplaceChild("right_pauldron", CubeListBuilder.create()
                            .texOffs(32, 32).addBox(-5F, -1F, -3F, 5F, 7F, 6F, new CubeDeformation(0F)),
                    PartPose.offsetAndRotation(1F, -2F, 0F, 0F, 0F, -0.17453F));
            leftArmPart.addOrReplaceChild("left_pauldron", CubeListBuilder.create()
                            .texOffs(32, 32).mirror().addBox(0F, -1F, -3F, 5F, 7F, 6F, new CubeDeformation(0F)).mirror(false),
                    PartPose.offsetAndRotation(-1F, -2F, 0F, 0F, 0F, 0.17453F));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createHelmetLayer() {
        return build(CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-4F, -8F, -4F, 8F, 8F, 8F, new CubeDeformation(0.31F))
                        .texOffs(0, 32).addBox(-4F, -8F, -4F, 8F, 8F, 8F, new CubeDeformation(0.7F)),
                CubeListBuilder.create(), CubeListBuilder.create(), CubeListBuilder.create(),
                CubeListBuilder.create(), CubeListBuilder.create(), true, false);
    }

    public static LayerDefinition createChestplateLayer() {
        return build(CubeListBuilder.create(),
                CubeListBuilder.create()
                        .texOffs(32, 16).addBox(-4F, 0F, -2F, 8F, 12F, 4F, new CubeDeformation(0.31F)),
                CubeListBuilder.create()
                        .texOffs(56, 22).addBox(-3.625F, 3F, -2.5625F, 2.625F, 5F, 5.125F, new CubeDeformation(0F))
                        .texOffs(32, 54).addBox(-3F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(0.31F)),
                CubeListBuilder.create()
                        .texOffs(56, 22).mirror().addBox(1F, 3F, -2.5625F, 2.625F, 5F, 5.125F, new CubeDeformation(0F)).mirror(false)
                        .texOffs(32, 54).mirror().addBox(-1F, -2F, -2F, 4F, 12F, 4F, new CubeDeformation(0.31F)).mirror(false),
                CubeListBuilder.create(), CubeListBuilder.create(), false, true);
    }

    public static LayerDefinition createLeggingsLayer() {
        return build(CubeListBuilder.create(), CubeListBuilder.create(), CubeListBuilder.create(), CubeListBuilder.create(),
                CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-2F, -1.6875F, -2F, 4F, 10F, 4F, new CubeDeformation(0.7F))
                        .texOffs(48, 54).addBox(-2F, 0F, -2F, 4F, 8F, 4F, new CubeDeformation(0.31F)),
                CubeListBuilder.create()
                        .texOffs(56, 0).mirror().addBox(-2F, -1.6875F, -2F, 4F, 10F, 4F, new CubeDeformation(0.7F)).mirror(false)
                        .texOffs(48, 54).mirror().addBox(-2F, 0F, -2F, 4F, 8F, 4F, new CubeDeformation(0.31F)).mirror(false),
                false, false);
    }

    public static LayerDefinition createBootsLayer() {
        return build(CubeListBuilder.create(), CubeListBuilder.create(), CubeListBuilder.create(), CubeListBuilder.create(),
                CubeListBuilder.create()
                        .texOffs(56, 14).addBox(-2F, 8F, -2F, 4F, 4F, 4F, new CubeDeformation(0.33F))
                        .texOffs(54, 32).addBox(-2F, 7F, -2F, 4F, 5F, 4F, new CubeDeformation(0.5F)),
                CubeListBuilder.create()
                        .texOffs(56, 14).mirror().addBox(-2F, 8F, -2F, 4F, 4F, 4F, new CubeDeformation(0.33F)).mirror(false)
                        .texOffs(54, 32).mirror().addBox(-2F, 7F, -2F, 4F, 5F, 4F, new CubeDeformation(0.5F)).mirror(false),
                false, false);
    }
}