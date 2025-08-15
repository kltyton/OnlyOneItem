package com.kltyton.oneitem.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Config(name = "oneitem")
public class OneItemConfig implements ConfigData {
    public Map<String, List<String>> itemIdMap = new HashMap<>();

    public OneItemConfig() {
        // 默认值
/*        itemIdMap.put("beachparty:coconut_open",
                List.of("ecologics:coconut_slice", "natures_spirit:coconut_half"));*/
    }
}
