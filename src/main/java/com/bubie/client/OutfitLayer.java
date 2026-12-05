package com.bubie.client;

import com.bubie.Bubie;
import com.bubie.entity.JobType;
import com.bubie.entity.Outfit;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

/**
 * Draws the 3D pieces of the worn outfit on top of the Bubie model, or with no outfit on, the hat of its job. A chosen
 * outfit always wins over the job hat (the two would clip), and the look editor can turn the job hat off.
 */
public class OutfitLayer extends RenderLayer<BubieRenderState, BubieModel> {
    /** Every profession hat lives in this one atlas (tools/gen_textures.py). */
    private static final Identifier JOB_HATS = Bubie.id("textures/entity/outfit/job_hats.png");
    private final BubieOutfitModel model;
    private final BubieJobHatModel hats, lamp;

    public OutfitLayer(RenderLayerParent<BubieRenderState, BubieModel> parent, BubieOutfitModel model,
                       BubieJobHatModel hats, BubieJobHatModel lamp) {
        super(parent);
        this.model = model;
        this.hats = hats;
        this.lamp = lamp;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, BubieRenderState state, float yRot, float xRot) {
        if (state.isInvisible) return;
        Outfit outfit = state.look.outfitType();
        if (outfit != Outfit.NONE) {
            if (outfit.texture3d() == null) return;
            collector.order(1).submitModel(model, state, pose, model.renderType(outfit.texture3d()),
                    light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            return;
        }
        if (state.look.hideJobHat() || !BubieJobHatModel.hasHat(state.job)) return;
        // the hat flashes red with the Bubie when it is hit (a Dummy is hit a lot)
        int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
        collector.order(1).submitModel(hats, state, pose, hats.renderType(JOB_HATS), light, overlay, state.outlineColor);
        if (state.job == JobType.MINER) {
            // the head lamp is lit: drawn again at full brightness, so it shines in a dark tunnel
            collector.order(2).submitModel(lamp, state, pose, lamp.renderType(JOB_HATS), LightCoordsUtil.FULL_BRIGHT,
                    overlay, state.outlineColor);
        }
    }
}
