package com.kltyton.oneitem.mixin;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.kltyton.oneitem.Oneitem;
import net.minecraft.resource.JsonDataLoader;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Mixin(JsonDataLoader.class)
public abstract class JsonDataLoaderMixin {

    // 支持处理的 JSON 数据类型
    @Unique
    private static final Set<String> ONEITEM_SUPPORTED_TYPES = Set.of(
            "recipes",
            "loot_tables",
            "advancements",
            "villager_trades",
            "trades",
            "predicates",
            "item_modifiers"
    );


    @Inject(
            method = "load(Lnet/minecraft/resource/ResourceManager;Ljava/lang/String;Lcom/google/gson/Gson;Ljava/util/Map;)V",
            at = @At("TAIL")
    )
    private static void oneitem$replaceItemIdsInJson(
            ResourceManager manager,
            String dataType,
            Gson gson,
            Map<Identifier, JsonElement> results,
            CallbackInfo ci
    ) {
        if (!ONEITEM_SUPPORTED_TYPES.contains(dataType)) return;

        for (Map.Entry<Identifier, JsonElement> entry : new HashMap<>(results).entrySet()) {
            Identifier id = entry.getKey();
            JsonElement json = entry.getValue();
            if (json.isJsonObject()) {
                replaceItemIds(json.getAsJsonObject(), id, dataType);
            }
        }
    }

    @Unique
    private static void replaceItemIds(JsonObject json, Identifier fileId, String dataType) {
        for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();

            if ("item".equals(key) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                Identifier fromId = Identifier.tryParse(value.getAsString());
                if (fromId != null && Oneitem.ITEM_ID_MAP.containsKey(fromId)) {
                    Identifier toId = Oneitem.ITEM_ID_MAP.get(fromId);
                    json.addProperty("item", toId.toString());
                }
            } else if (value.isJsonObject()) {
                replaceItemIds(value.getAsJsonObject(), fileId, dataType);
            } else if (value.isJsonArray()) {
                replaceItemIds(value.getAsJsonArray(), fileId, dataType);
            }
        }
    }

    @Unique
    private static void replaceItemIds(JsonArray array, Identifier fileId, String dataType) {
        for (JsonElement element : array) {
            if (element.isJsonObject()) {
                replaceItemIds(element.getAsJsonObject(), fileId, dataType);
            } else if (element.isJsonArray()) {
                replaceItemIds(element.getAsJsonArray(), fileId, dataType);
            }
        }
    }
}
