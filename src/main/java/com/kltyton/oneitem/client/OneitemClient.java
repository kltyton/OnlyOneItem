package com.kltyton.oneitem.client;

import com.kltyton.oneitem.Oneitem;
import com.kltyton.oneitem.config.OneItemConfig;
import me.shedaniel.autoconfig.AutoConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Set;

public class OneitemClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        hideFromCreativeTabs();
        AutoConfig.getConfigScreen(OneItemConfig.class, null);
    }
    public static Screen getConfigScreen(Screen parent) {
        return AutoConfig.getConfigScreen(OneItemConfig.class, parent).get();
    }
    /**
     * 从所有创造物品栏移除旧物品
     */
    private void hideFromCreativeTabs() {

        final Set<Item> hiddenItems = new HashSet<>();

        for (Identifier fromId : Oneitem.ITEM_ID_MAP.keySet()) {
            Item item = Registries.ITEM.get(fromId);
            if (item != Items.AIR) {
                hiddenItems.add(item);
            }
        }

        for (Identifier tagId : Oneitem.TAG_ID_MAP.keySet()) {
            TagKey<Item> tagKey = TagKey.of(Registries.ITEM.getKey(), tagId);

            Registries.ITEM.getEntryList(tagKey).ifPresent(entryList -> {
                entryList.forEach(entry -> {
                    Item item = entry.value();
                    if (item != Items.AIR) {
                        hiddenItems.add(item);
                    }
                });
            });
        }



        ItemGroupEvents.MODIFY_ENTRIES_ALL.register((group, entries) -> {
            entries.getDisplayStacks().removeIf(stack -> hiddenItems.contains(stack.getItem()));
            entries.getSearchTabStacks().removeIf(stack -> hiddenItems.contains(stack.getItem()));
        });
    }
}
