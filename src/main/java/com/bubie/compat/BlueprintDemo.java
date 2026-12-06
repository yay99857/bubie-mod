package com.bubie.compat;

import com.baseblueprint.BaseBlueprint;
import com.baseblueprint.BlueprintSettings;
import com.baseblueprint.ModComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/** The blueprint the demo's Builder gets: a 7×7 spruce base with low walls. Only called when Base Blueprint is loaded. */
public final class BlueprintDemo {
    private BlueprintDemo() {
    }

    public static ItemStack blueprint() {
        ItemStack stack = new ItemStack(BaseBlueprint.BLUEPRINT.get());
        stack.set(ModComponents.SETTINGS.get(), new BlueprintSettings(BlueprintSettings.Shape.SQUARE, 7, 7,
                BlueprintSettings.Floor.FILLED, 2, true, BlueprintSettings.Roof.NONE, false, BlueprintSettings.Pick.FLOOR));
        stack.set(ModComponents.MATERIAL.get(), Blocks.SPRUCE_PLANKS);
        return stack;
    }
}
