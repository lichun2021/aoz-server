package com.camelgames.doomsdayserver.utils;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MathUtils;

public class LocaleUtil {

    /**
     * TODO 注意此方法，默认先加载ENGLISH, 再加载CHINESE, 在locale不存在的情况下，不同国家可能需要调整顺序
     */
    public static String getStringByLocale(Locale locale, Map<String, String> map) {
        String str = null;
        if (map.size() == 0) {
            LoggerService.error("no content!", new RuntimeException());
        } else {
            str = map.get(locale.getLanguage().toString());
            if (str == null)
                str = map.get(Locale.ENGLISH.toString());

            if (str == null)
                str = map.get("");

            if (str == null)
                str = map.get(Locale.CHINESE.toString());

            // if (str == null)
            // str = map.get(ActivitySystemConf.serverLocale);

            if (str == null) {
                LoggerService.debug("can not find locale! return first result! locale=" + locale.toString() + ",keyset=" + JsonUtils.toString(map.keySet()));
                str = map.values().toArray()[0].toString();
            }
        }

        return str;
    }

    public static String getL10nString(Locale locale, Map<String, String> nameMap) {
        if (nameMap.size() == 0) {
            return "";
        }

        String str = nameMap.get(locale.toString());
        if (str != null) {
            return str;
        }
        // 找到最近的locale
        // 优先找到countryCode匹配的

        for (String key : nameMap.keySet()) {
            String[] arr = key.split("_");
            if (arr.length > 1) {
                if (arr[1].equalsIgnoreCase(locale.getCountry())) {
                    return nameMap.get(key);
                }
            }
        }

        for (String key : nameMap.keySet()) {
            String[] arr = key.split("_");
            if (arr[0].equalsIgnoreCase(locale.getLanguage())) {
                return nameMap.get(key);
            }
        }

        for (String key : nameMap.keySet()) {
            String[] arr = key.split("_");
            if (arr[0].equalsIgnoreCase(Locale.ENGLISH.getLanguage())) {
                return nameMap.get(key);
            }

        }
        for (String key : nameMap.keySet()) {
            str = nameMap.get(key);
            break;
        }
        return str;
    }

    public static String getNameByMap(Locale locale, String languageStr, Map<String, List<String>> nameMap) {
        List<String> nameList = nameMap.get(languageStr);
        if (nameList != null) {
            int index = MathUtils.randomInt(nameList.size());
            return nameList.get(index);
        }

        // 找到最近的locale
        // 优先找到countryCode匹配的

        for (String key : nameMap.keySet()) {
            String[] arr = key.split("_");
            if (arr[0].equalsIgnoreCase(locale.getCountry())) {
                nameList = nameMap.get(key);
            }
        }
        if (nameList != null) {
            int index = MathUtils.randomInt(nameList.size());
            return nameList.get(index);
        }

        for (String key : nameMap.keySet()) {
            String[] arr = key.split("_");
            if (arr.length > 1) {
                if (arr[1].equalsIgnoreCase(locale.getLanguage())) {
                    nameList = nameMap.get(key);
                }
            } else {
                if (arr[0].equalsIgnoreCase(locale.getLanguage())) {
                    nameList = nameMap.get(key);
                }
            }
        }
        if (nameList != null && nameList.size() > 0) {
            int index = MathUtils.randomInt(nameList.size());
            return nameList.get(index);
        } else {
            for (String key : nameMap.keySet()) {
                nameList = nameMap.get(key);
                break;
            }
            if (nameList != null && nameList.size() > 0) {
                int index = MathUtils.randomInt(nameList.size());
                return nameList.get(index);
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "no locale:" + locale.toString() + " key:" + languageStr);
            }
        }
    }

    public static String[] getNameByNameMap(Locale locale, Map<String, String> map) {
        String languageStr = locale.getCountry() + "_" + locale.getLanguage();
        String name = map.get(languageStr);
        String selectedLanguage = "";
        if (name == null) {
            // 找到最近的locale
            // 优先找到countryCode匹配的
            for (String key : map.keySet()) {
                String[] arr = key.split("_");
                if (arr[0].equalsIgnoreCase(locale.getCountry())) {
                    selectedLanguage = key;
                    name = map.get(key);
                    break;
                }
            }
        }

        if (name == null) {
            for (String key : map.keySet()) {
                String[] arr = key.split("_");
                if (arr.length > 1) {
                    if (arr[1].equalsIgnoreCase(locale.getLanguage())) {
                        selectedLanguage = key;
                        name = map.get(key);
                        break;
                    }
                } else {
                    if (arr[0].equalsIgnoreCase(locale.getLanguage())) {
                        selectedLanguage = key;
                        name = map.get(key);
                        break;
                    }
                }
            }
        }

        if (name == null) {
            for (String key : map.keySet()) {
                String[] arr = key.split("_");
                if (arr.length > 1) {
                    if (arr[1].equalsIgnoreCase("en")) {
                        selectedLanguage = key;
                        name = map.get(key);
                        break;
                    }
                } else {
                    if (arr[0].equalsIgnoreCase("en")) {
                        selectedLanguage = key;
                        name = map.get(key);
                        break;
                    }
                }
            }
        }

        if (name == null) {
            for (String key : map.keySet()) {
                selectedLanguage = key;
                name = map.get(key);
                break;
            }
        }
        return new String[] { name, selectedLanguage };
    }

}
