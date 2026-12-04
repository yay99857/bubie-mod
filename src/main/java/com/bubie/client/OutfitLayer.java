package com.bubie.client;

import com.bubie.entity.BubieEntity;
import com.bubie.entity.Outfit;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Draws the 3D pieces of the worn outfit. The empty head/torso of the outfit model copy the pose of the animated
 * Bubie model, so hats sit on the monitor and collars on the body through every pose, and the face screen below
 * is never covered.
 */
public class OutfitLayer extends RenderLayer<BubieEntity, BubieModel> {
    private final BubieOutfitModel model;

    public OutfitLayer(RenderLayerParent<BubieEntity, BubieModel> parent, BubieOutfitModel model) {
        super(parent);
        this.model = model;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, BubieEntity bubie, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        Outfit outfit = bubie.getLook().outfitType();
        if (bubie.isInvisible() || outfit == Outfit.NONE) return;
        model.setup(bubie, limbSwingAmount, ageInTicks);
        model.head().copyFrom(getParentModel().head());
        model.torso().copyFrom(getParentModel().torso());
        model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(outfit.texture3d())),
                light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
