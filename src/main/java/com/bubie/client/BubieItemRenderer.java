package com.bubie.client;

import com.bubie.Bubie;
import com.bubie.entity.BubieEntity;
import com.bubie.entity.JobType;
import com.bubie.entity.Look;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The Bubie item's icon is the Bubie folded into it, in 3D: its face colours, its outfit, its job's hat and the tool
 * in its hand, the way Easy Villagers shows the villager it holds, so each one can be told apart in the inventory. A
 * new Bubie (nothing folded in yet) shows the plain one.
 * <p>
 * Each look is drawn by a Bubie made on the client and never added to the world, kept in a small cache.
 */
public final class BubieItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final int CACHE = 64;
    @Nullable
    private static BubieItemRenderer instance;

    private final Map<String, BubieEntity> models = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, BubieEntity> eldest) {
            return size() > CACHE;
        }
    };
    @Nullable
    private ClientLevel cachedFor;

    private BubieItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    /** Made on first use: the dispatchers it needs don't exist yet when renderers are registered. */
    public static BubieItemRenderer get() {
        if (instance == null) instance = new BubieItemRenderer();
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;
        BubieEntity bubie = model(level, stack);
        if (bubie == null) return;
        EntityRenderer<? super BubieEntity> renderer = mc.getEntityRenderDispatcher().getRenderer(bubie);

        pose.pushPose();
        pose.translate(0.5F, 0.02F, 0.5F);
        if (context == ItemDisplayContext.GUI) {
            // a three-quarter view, a little bigger than a block, so the face and the hat read in a slot
            pose.mulPose(Axis.YP.rotationDegrees(-25F));
            pose.scale(0.95F, 0.95F, 0.95F);
        }
        renderer.render(bubie, 0F, 0F, pose, buffers, light);
        pose.popPose();
    }

    /** The Bubie that shows this stack: its saved look, job and tool, or a plain new one. */
    @Nullable
    private BubieEntity model(ClientLevel level, ItemStack stack) {
        if (level != cachedFor) {
            models.clear();
            cachedFor = level;
        }
        CompoundTag data = data(stack);
        CompoundTag lookTag = data != null && data.contains("Look") ? data.getCompound("Look") : null;
        JobType job = data != null && data.contains("Job") ? JobType.byId(data.getByte("Job")) : JobType.NONE;
        CompoundTag toolTag = data != null && data.contains("Tool") ? data.getCompound("Tool") : null;
        String key = (lookTag == null ? "-" : lookTag.toString()) + "|" + job.ordinal() + "|"
                + (toolTag == null ? "-" : toolTag.getString("id"));
        BubieEntity cached = models.get(key);
        if (cached != null) return cached;
        BubieEntity bubie = Bubie.BUBIE_ENTITY.get().create(level);
        if (bubie == null) return null;
        Look look = lookTag != null ? Look.load(lookTag) : Look.DEFAULT;
        ItemStack tool = toolTag != null ? ItemStack.parseOptional(level.registryAccess(), toolTag) : ItemStack.EMPTY;
        bubie.showAsItem(look, job, tool);
        bubie.setYRot(0F);
        bubie.yBodyRot = 0F;
        bubie.yHeadRot = 0F;
        models.put(key, bubie);
        return bubie;
    }

    @Nullable
    private static CompoundTag data(ItemStack stack) {
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) return null;
        CompoundTag root = custom.copyTag();
        return root.contains("Bubie") ? root.getCompound("Bubie") : null;
    }
}
