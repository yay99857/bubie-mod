package com.bubie.client;

import com.bubie.Bubie;
import com.bubie.entity.BubieEntity;
import com.bubie.entity.Outfit;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * The 3D pieces of the outfits (hats, pompom, bell, collar), drawn on top of the animated {@link BubieModel}.
 * Each group is a child of an empty head/torso part whose pose is copied from the parent model every frame, so
 * the pieces follow every animation (walking, sitting, sleeping, waving, dancing) without touching the face screen.
 * Texture layout: the <id>_3d textures, painted by tools/gen_textures.py.
 */
public class BubieOutfitModel extends HierarchicalModel<BubieEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Bubie.id("bubie_outfit"), "main");

    private final ModelPart root, head, torso;
    private final ModelPart santaHat, santaPompom, elfHat, elfBell, elfCollar;
    private final ModelPart maidBand, maidFrillLeft, maidFrillRight;

    public BubieOutfitModel(ModelPart root) {
        this.root = root;
        head = root.getChild("head");
        torso = root.getChild("torso");
        santaHat = head.getChild("santa_hat");
        santaPompom = santaHat.getChild("tip").getChild("pompom");
        elfHat = head.getChild("elf_hat");
        elfBell = elfHat.getChild("tip").getChild("bell");
        elfCollar = torso.getChild("elf_collar");
        maidBand = head.getChild("maid_band");
        maidFrillLeft = maidBand.getChild("frill_left");
        maidFrillRight = maidBand.getChild("frill_right");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();
        PartDefinition head = parts.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.0F));
        PartDefinition torso = parts.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offset(0.0F, 21.0F, 0.0F));

        // Santa: a white fur band around the monitor, a red hat in steps leaning right, a pompom on the tip.
        PartDefinition santa = head.addOrReplaceChild("santa_hat", CubeListBuilder.create(), PartPose.ZERO);
        santa.addOrReplaceChild("brim",
                CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -9.5F, -4.5F, 13, 2, 9), PartPose.ZERO);
        santa.addOrReplaceChild("base",
                CubeListBuilder.create().texOffs(0, 12).addBox(-4.5F, -11.5F, -3.5F, 9, 2, 7), PartPose.ZERO);
        santa.addOrReplaceChild("middle",
                CubeListBuilder.create().texOffs(0, 22).addBox(-3.0F, -2.0F, -2.5F, 6, 2, 5),
                PartPose.offsetAndRotation(0.0F, -11.5F, 0.0F, 0.0F, 0.0F, 0.18F));
        PartDefinition santaTip = santa.addOrReplaceChild("tip",
                CubeListBuilder.create().texOffs(0, 30).addBox(-2.0F, -2.0F, -2.0F, 4, 2, 4),
                PartPose.offsetAndRotation(1.0F, -13.0F, 0.0F, 0.0F, 0.0F, 0.55F));
        santaTip.addOrReplaceChild("pompom",
                CubeListBuilder.create().texOffs(0, 37).addBox(-1.5F, -1.5F, -1.5F, 3, 3, 3),
                PartPose.offset(3.0F, -2.0F, 0.0F));

        // Elf: a red jagged band, a tall green hat leaning back, and a golden bell.
        PartDefinition elf = head.addOrReplaceChild("elf_hat", CubeListBuilder.create(), PartPose.ZERO);
        elf.addOrReplaceChild("brim",
                CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -9.5F, -4.5F, 13, 2, 9), PartPose.ZERO);
        elf.addOrReplaceChild("base",
                CubeListBuilder.create().texOffs(0, 12).addBox(-4.5F, -11.5F, -3.5F, 9, 2, 7), PartPose.ZERO);
        elf.addOrReplaceChild("middle",
                CubeListBuilder.create().texOffs(0, 22).addBox(-3.0F, -3.0F, -2.5F, 6, 3, 5),
                PartPose.offsetAndRotation(0.0F, -11.5F, 0.0F, 0.0F, 0.0F, -0.12F));
        PartDefinition elfTip = elf.addOrReplaceChild("tip",
                CubeListBuilder.create().texOffs(0, 31).addBox(-1.5F, -3.0F, -1.5F, 3, 3, 3),
                PartPose.offsetAndRotation(0.0F, -14.5F, -0.5F, -0.12F, 0.0F, -0.30F));
        elfTip.addOrReplaceChild("bell",
                CubeListBuilder.create().texOffs(0, 38).addBox(-1.0F, -1.0F, -1.0F, 2, 2, 2),
                PartPose.offset(0.0F, -3.0F, 0.0F));

        // Maid: a white ribbon band around the top of the monitor and two frills on its back corners.
        PartDefinition maid = head.addOrReplaceChild("maid_band", CubeListBuilder.create(), PartPose.ZERO);
        maid.addOrReplaceChild("band",
                CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -9.5F, -4.5F, 13, 2, 9), PartPose.ZERO);
        maid.addOrReplaceChild("frill_left",
                CubeListBuilder.create().texOffs(0, 12).addBox(-6.0F, -11.5F, 1.0F, 3, 2, 3), PartPose.ZERO);
        maid.addOrReplaceChild("frill_right",
                CubeListBuilder.create().texOffs(20, 12).addBox(3.0F, -11.5F, 1.0F, 3, 2, 3), PartPose.ZERO);


        // The elf's collar sits on the top of the torso, a thin lip slightly wider than the body.
        torso.addOrReplaceChild("elf_collar",
                CubeListBuilder.create().texOffs(0, 44).addBox(-3.5F, -4.5F, -2.5F, 7, 1, 5), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(BubieEntity bubie, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        setup(bubie, limbSwingAmount, ageInTicks, false);
    }



    /**
     * Resets the pieces, shows the group of the worn outfit and gives the pompom/bell a gentle swing. With
     * {@code bareHead} the outfit's head pieces stay hidden, so a job hat can sit there instead; its body pieces stay.
     */
    public void setup(BubieEntity bubie, float limbSwingAmount, float ageInTicks, boolean bareHead) {
        root.getAllParts().forEach(ModelPart::resetPose);
        Outfit outfit = bubie.getLook().outfitType();
        santaHat.visible = outfit == Outfit.SANTA && !bareHead;
        elfHat.visible = outfit == Outfit.ELF && !bareHead;
        elfCollar.visible = outfit == Outfit.ELF;
        maidBand.visible = outfit == Outfit.MAID && !bareHead;
        float walk = Math.min(1.0F, limbSwingAmount * 1.4F);
        float sway = Mth.sin(ageInTicks * 0.12F) * 0.07F + Mth.cos(ageInTicks * 0.40F) * 0.05F * walk;
        if (outfit == Outfit.SANTA) {
            santaPompom.zRot = sway * 1.4F;
            santaPompom.xRot = sway * 0.8F;
        } else if (outfit == Outfit.ELF) {
            elfBell.zRot = -sway;
            elfBell.xRot = sway * 0.6F;
        } else if (outfit == Outfit.MAID) {
            maidFrillLeft.zRot = sway;
            maidFrillRight.zRot = -sway;
        }
    }

    ModelPart head() {
        return head;
    }

    ModelPart torso() {
        return torso;
    }
}
