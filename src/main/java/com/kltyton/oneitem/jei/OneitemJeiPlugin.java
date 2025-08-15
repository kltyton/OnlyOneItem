package com.kltyton.oneitem.jei;
import com.kltyton.oneitem.Oneitem;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

//JEI 插件

@JeiPlugin
public class OneitemJeiPlugin implements IModPlugin {

    private static final Identifier JEI_PLUGIN_UID = new Identifier("oneitem", "jei_plugin");

    @Override
    public @NotNull Identifier getPluginUid() {
        return JEI_PLUGIN_UID;
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        IIngredientManager ingredientManager = jeiRuntime.getIngredientManager();

        Collection<ItemStack> allStacks = ingredientManager.getAllIngredients(VanillaTypes.ITEM_STACK);

        List<ItemStack> toRemove = new ArrayList<>();
        for (Identifier fromId : Oneitem.ITEM_ID_MAP.keySet()) {
            Item item = Registries.ITEM.get(fromId);
            if (item == Items.AIR) continue;

            for (ItemStack stack : allStacks) {
                if (stack.isOf(item)) {
                    toRemove.add(stack);
                }
            }
        }

        if (!toRemove.isEmpty()) {
            ingredientManager.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, toRemove);
        }
    }
}