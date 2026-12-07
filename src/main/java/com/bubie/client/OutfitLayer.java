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
 * Draws the 3D pieces of the worn outfit, or with no outfit on, the hat of the Bubie's job. Their head and torso take
 * the pose the animated Bubie model has this frame, so hats sit on the monitor and collars on the body through every
 * pose. An outfit wears its own hat unless the look editor puts the job hat over it (then the outfit's head pieces
 * are hidden, the two would clip, and its body stays); in the bare hoodie the job hat shows unless turned off.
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
        // the parent model was just posed for this Bubie: the outfit and the hat copy its head and torso
        state.headPose = getParentModel().head().storePose();
        state.torsoPose = getParentModel().torso().storePose();
        Outfit outfit = state.look.outfitType();
        // a job without a hat never leaves the head bare: the outfit keeps its own hat then
        boolean jobHat = state.look.showsJobHat() && BubieJobHatModel.hasHat(state.job);
        state.bareHead = jobHat;
        if (outfit != Outfit.NONE && outfit.texture3d() != null) {
            collector.order(1).submitModel(model, state, pose, model.renderType(outfit.texture3d()),
                    light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
        if (!jobHat) return;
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
