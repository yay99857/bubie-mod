package com.bubie.client;

import com.bubie.Bubie;
import com.bubie.entity.BubieEntity;
import com.bubie.entity.JobType;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * The hat of a Bubie's profession, the way a villager shows what it does: you look at the base and know who is the
 * farmer, the miner, the courier and the guard from far away. Only the hat changes, so the hoodie the player picked
 * stays his own; a chosen outfit always wins and hides the hat.
 * <p>
 * Every hat lives in one 128x128 atlas (textures/entity/outfit/job_hats.png, painted by tools/gen_textures.py), in its
 * own model because the outfit atlas is 64x64 and a model normalises UVs by its layer's texture size.
 */
public class BubieJobHatModel extends HierarchicalModel<BubieEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Bubie.id("bubie_job_hat"), "main");

    private final ModelPart root, head;
    private final ModelPart[] all;

    public BubieJobHatModel(ModelPart root) {
        this.root = root;
        head = root.getChild("head");
        ModelPart hat = head.getChild("job_hat");
        all = new ModelPart[]{
                hat.getChild("straw_brim"), hat.getChild("straw_crown"),
                hat.getChild("cowboy_brim"), hat.getChild("cowboy_crown"),
                hat.getChild("miner_dome"), hat.getChild("miner_lamp"),
                hat.getChild("hard_dome"), hat.getChild("hard_brim"),
                hat.getChild("beanie_cap"), hat.getChild("beanie_fold"), hat.getChild("beanie_pom"),
                hat.getChild("cap_crown"), hat.getChild("cap_visor"),
                hat.getChild("helm_dome"), hat.getChild("helm_nose"),
                hat.getChild("bandana_band"), hat.getChild("bandana_knot")};
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition head = mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        PartDefinition job = head.addOrReplaceChild("job_hat", CubeListBuilder.create(), PartPose.ZERO);

        job.addOrReplaceChild("straw_brim",
                CubeListBuilder.create().texOffs(0, 0).addBox(-8.5F, -9.5F, -6.5F, 17, 1, 13), PartPose.ZERO);
        job.addOrReplaceChild("straw_crown",
                CubeListBuilder.create().texOffs(64, 0).addBox(-4.5F, -12.5F, -2.5F, 9, 3, 5), PartPose.ZERO);

        job.addOrReplaceChild("cowboy_brim",
                CubeListBuilder.create().texOffs(0, 16).addBox(-8.5F, -9.5F, -6.5F, 17, 1, 13), PartPose.ZERO);
        job.addOrReplaceChild("cowboy_crown",
                CubeListBuilder.create().texOffs(64, 16).addBox(-4.0F, -13.0F, -3.0F, 8, 4, 6), PartPose.ZERO);

        job.addOrReplaceChild("miner_dome",
                CubeListBuilder.create().texOffs(0, 32).addBox(-6.5F, -11.5F, -4.5F, 13, 2, 9), PartPose.ZERO);
        job.addOrReplaceChild("miner_lamp",
                CubeListBuilder.create().texOffs(48, 32).addBox(-1.0F, -10.5F, -6.0F, 2, 2, 2), PartPose.ZERO);

        job.addOrReplaceChild("hard_dome",
                CubeListBuilder.create().texOffs(0, 44).addBox(-6.5F, -11.5F, -4.5F, 13, 2, 9), PartPose.ZERO);
        job.addOrReplaceChild("hard_brim",
                CubeListBuilder.create().texOffs(48, 44).addBox(-6.5F, -9.5F, -5.5F, 13, 1, 11), PartPose.ZERO);

        job.addOrReplaceChild("beanie_cap",
                CubeListBuilder.create().texOffs(0, 58).addBox(-6.5F, -11.0F, -4.5F, 13, 2, 9), PartPose.ZERO);
        job.addOrReplaceChild("beanie_fold",
                CubeListBuilder.create().texOffs(48, 58).addBox(-6.5F, -9.5F, -4.5F, 13, 1, 9), PartPose.ZERO);
        job.addOrReplaceChild("beanie_pom",
                CubeListBuilder.create().texOffs(64, 94).addBox(-1.0F, -13.0F, -1.0F, 2, 2, 2), PartPose.ZERO);

        job.addOrReplaceChild("cap_crown",
                CubeListBuilder.create().texOffs(0, 70).addBox(-6.5F, -11.0F, -4.5F, 13, 2, 9), PartPose.ZERO);
        job.addOrReplaceChild("cap_visor",
                CubeListBuilder.create().texOffs(48, 70).addBox(-5.5F, -9.5F, -7.0F, 11, 1, 3), PartPose.ZERO);

        job.addOrReplaceChild("helm_dome",
                CubeListBuilder.create().texOffs(0, 82).addBox(-6.5F, -11.5F, -4.5F, 13, 2, 9), PartPose.ZERO);
        job.addOrReplaceChild("helm_nose",
                CubeListBuilder.create().texOffs(48, 82).addBox(-1.0F, -10.5F, -6.0F, 2, 3, 2), PartPose.ZERO);

        job.addOrReplaceChild("bandana_band",
                CubeListBuilder.create().texOffs(0, 94).addBox(-7.0F, -9.5F, -5.0F, 14, 2, 10), PartPose.ZERO);
        job.addOrReplaceChild("bandana_knot",
                CubeListBuilder.create().texOffs(52, 94).addBox(-1.0F, -9.0F, -6.0F, 2, 2, 2), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** Resets the pieces and shows the hat of that job (none for jobs still without one). */
    public void setup(com.bubie.entity.BubieEntity bubie) {
        root.getAllParts().forEach(ModelPart::resetPose);
        for (ModelPart part : all) part.visible = false;
        switch (bubie.getJob()) {
            case FARMER -> show(0, 1);
            case RANCHER -> show(2, 3);
            case MINER -> show(4, 5);
            case QUARRY, BUILDER -> show(6, 7);
            case LUMBERJACK -> show(8, 9, 10);
            case COURIER -> show(11, 12);
            case GUARD -> show(13, 14);
            case DIGGER, COLLECTOR -> show(15, 16);
            default -> {
            }
        }
    }

    private void show(int... indexes) {
        for (int i : indexes) all[i].visible = true;
    }

    public ModelPart head() {
        return head;
    }

    @Override
    public void setupAnim(BubieEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                          float headPitch) {
    }

    @Override
    public ModelPart root() {
        return root;
    }
}
