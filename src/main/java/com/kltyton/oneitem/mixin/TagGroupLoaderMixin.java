package com.kltyton.oneitem.mixin;

import com.kltyton.oneitem.Oneitem;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Either;
import net.minecraft.registry.tag.TagEntry;
import net.minecraft.registry.tag.TagGroupLoader;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.*;
import java.util.stream.Collectors;

@Mixin(value = TagGroupLoader.class, priority = 0)
public abstract class TagGroupLoaderMixin<T> {

    @Unique private static final Logger LOGGER = LoggerFactory.getLogger("OneItem-TagFixer");
    @Unique private static final ThreadLocal<Identifier> oneitem$currentTagId = ThreadLocal.withInitial(() -> new Identifier("", ""));
    @Inject(method = "method_51476", at = @At("HEAD"))
    private void oneitem$captureTagId(TagEntry.ValueGetter<?> valueGetter, Map<?, ?> map, Identifier id, TagGroupLoader.TagDependencies dependencies, CallbackInfo ci) {
        oneitem$currentTagId.set(id);
    }

    @Inject(
            method = "resolveAll(Lnet/minecraft/registry/tag/TagEntry$ValueGetter;Ljava/util/List;)Lcom/mojang/datafixers/util/Either;",
            at = @At(value = "INVOKE", target = "Ljava/util/List;isEmpty()Z")
    )
    private void oneitem$preventTagsFromFailing(
            TagEntry.ValueGetter<T> valueGetter,
            List<TagGroupLoader.TrackedEntry> list,
            CallbackInfoReturnable<Either<Collection<TagGroupLoader.TrackedEntry>, Collection<T>>> cir,
            @Local(ordinal = 1) List<TagGroupLoader.TrackedEntry> missingEntries // 这里抓取到了缺失的条目列表
    ) {
        if (!missingEntries.isEmpty()) {
            LOGGER.error("[OneItem] 标签 {} 中存在无效条目，已自动跳过: {}",
                    oneitem$currentTagId.get(),
                    missingEntries.stream().map(Objects::toString).collect(Collectors.joining(", "))
            );
            missingEntries.clear();
        }
    }

    @Inject(method = "loadTags", at = @At("RETURN"))
    private void oneitem$replaceTagItems(ResourceManager resourceManager,
                                         CallbackInfoReturnable<Map<Identifier, List<TagGroupLoader.TrackedEntry>>> cir) {
        Map<Identifier, List<TagGroupLoader.TrackedEntry>> tags = cir.getReturnValue();

        for (Map.Entry<Identifier, List<TagGroupLoader.TrackedEntry>> tagEntry : tags.entrySet()) {
            Identifier tagKey = tagEntry.getKey();
            List<TagGroupLoader.TrackedEntry> entries = tagEntry.getValue();

            List<TagGroupLoader.TrackedEntry> toAdd = new ArrayList<>();
            Set<Identifier> existingIds = new HashSet<>();

            // 预填充已存在的 ID
            for (TagGroupLoader.TrackedEntry tracked : entries) {
                if (!tracked.entry().tag) existingIds.add(tracked.entry().id);
            }

            Iterator<TagGroupLoader.TrackedEntry> iterator = entries.iterator();
            while (iterator.hasNext()) {
                TagGroupLoader.TrackedEntry tracked = iterator.next();
                Identifier originalId = tracked.entry().id;
                Identifier targetId = null;

                // 检查映射
                if (tracked.entry().tag) {
                    if (Oneitem.TAG_ID_MAP.containsKey(originalId)) {
                        targetId = Oneitem.TAG_ID_MAP.get(originalId);
                    }
                } else {
                    if (Oneitem.ITEM_ID_MAP.containsKey(originalId)) {
                        targetId = Oneitem.ITEM_ID_MAP.get(originalId);
                    }
                }

                // 执行替换逻辑
                if (targetId != null) {
                    iterator.remove();
                    if (!existingIds.contains(targetId)) {
                        TagEntry newEntry = tracked.entry().required ? TagEntry.create(targetId) : TagEntry.createOptional(targetId);
                        toAdd.add(new TagGroupLoader.TrackedEntry(newEntry, tracked.source()));
                        existingIds.add(targetId);
                    }
                }
            }
            entries.addAll(toAdd);
        }
    }
}