package com.camelgames.doomsdayserver.utils;

import java.util.Map;

import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Maps;

public class JsonUtil {

    @SuppressWarnings("rawtypes")
    public static Map<String, String> jsonStrToMap(String jsonMapStr) {
        Map<String, String> map = Maps.newHashMap();
        Map jsonMap = JsonUtils.fromStringToMap(jsonMapStr);
        if (jsonMap != null) {
            for (Object keyObj : jsonMap.keySet()) {
                String key = String.valueOf(keyObj);
                String value = String.valueOf(jsonMap.get(keyObj));
                map.put(key, value);
            }
        }
        return map;
    }

}
