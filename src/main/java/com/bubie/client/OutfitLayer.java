package com.bubie.client;

import com.bubie.entity.Outfit;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Draws the 3D pieces of the worn outfit on top of the Bubie model.
 */
public class OutfitLayer extends RenderLayer<BubieRenderState, BubieModel> {
    private final BubieOutfitModel model;

    public OutfitLayer(RenderLayerParent<BubieRenderState, BubieModel> parent, BubieOutfitModel model) {
        super(parent);
        this.model = model;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, BubieRenderState state, float yRot, float xRot) {
        Outfit outfit = state.look.outfitType();
        if (state.isInvisible || outfit == Outfit.NONE || outfit.texture3d() == null) return;
        collector.order(1).submitModel(model, state, pose, model.renderType(outfit.texture3d()),
                light, OverlayTexture.NO_OVERLAY, state.outlineColor);
    }
}
