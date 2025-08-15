package com.kltyton.oneitem;

import com.kltyton.oneitem.config.OneItemConfig;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class Oneitem implements ModInitializer {
    public static final Logger LOGGER = LogManager.getLogger("OnlyOneItem");
    public static OneItemConfig CONFIG;
    public static final Map<Identifier, Identifier> ITEM_ID_MAP = new HashMap<>();
    @Override
    public void onInitialize() {
        AutoConfig.register(OneItemConfig.class, GsonConfigSerializer::new);
        CONFIG = AutoConfig.getConfigHolder(OneItemConfig.class).getConfig();

        // 把配置转成 Map<Identifier, Identifier>
        CONFIG.itemIdMap.forEach((targetIdStr, sources) -> {
            Identifier targetId = new Identifier(targetIdStr);
            for (String sourceIdStr : sources) {
                Identifier sourceId = new Identifier(sourceIdStr);
                ITEM_ID_MAP.put(sourceId, targetId);
            }
        });

        LOGGER.info("[OnlyOneItem] Loaded {} item mappings", ITEM_ID_MAP.size());
    }
}
