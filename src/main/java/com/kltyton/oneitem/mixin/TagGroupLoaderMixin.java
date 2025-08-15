package com.kltyton.oneitem.mixin;

import com.kltyton.oneitem.Oneitem;
import net.minecraft.registry.tag.TagGroupLoader;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.registry.tag.TagEntry;
import net.minecraft.resource.ResourceManager;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.*;

@Mixin(TagGroupLoader.class)
public abstract class TagGroupLoaderMixin {

    @Inject(method = "loadTags", at = @At("RETURN"))
    private void oneitem$replaceTagItems(ResourceManager resourceManager,
                                         CallbackInfoReturnable<Map<Identifier, List<TagGroupLoader.TrackedEntry>>> cir) {
        Map<Identifier, List<TagGroupLoader.TrackedEntry>> tags = cir.getReturnValue();

        for (Map.Entry<Identifier, List<TagGroupLoader.TrackedEntry>> tagEntry : tags.entrySet()) {
            List<TagGroupLoader.TrackedEntry> entries = tagEntry.getValue();

            Set<Identifier> existingIds = new HashSet<>();
            for (TagGroupLoader.TrackedEntry tracked : entries) {
                if (!tracked.entry().tag) {
                    existingIds.add(tracked.entry().id);
                }
            }

            List<TagGroupLoader.TrackedEntry> toAdd = new ArrayList<>();
            Iterator<TagGroupLoader.TrackedEntry> iterator = entries.iterator();

            while (iterator.hasNext()) {
                TagGroupLoader.TrackedEntry tracked = iterator.next();

                if (!tracked.entry().tag) {
                    Identifier fromId = tracked.entry().id;
                    if (Oneitem.ITEM_ID_MAP.containsKey(fromId)) {
                        Identifier toId = Oneitem.ITEM_ID_MAP.get(fromId);

                        if (existingIds.contains(toId)) {
                            iterator.remove();
                        } else {
                            boolean required = tracked.entry().required;
                            TagEntry newEntry = required ? TagEntry.create(toId) : TagEntry.createOptional(toId);
                            iterator.remove();
                            toAdd.add(new TagGroupLoader.TrackedEntry(newEntry, tracked.source()));
                            existingIds.add(toId);
                        }
                    }
                }
            }

            entries.addAll(toAdd);
        }
    }
}