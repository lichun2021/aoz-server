package com.camelgames.tools;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.simple.JSONValue;

public class JsonUtils {
    static public String toString(Object object) {
        try {
            return JSONValue.toJSONString(object);
        } catch (Exception e) {
            return null;
        }
    }

    static public Map fromStringToMap(String serializedText) {
        try {
            return (Map) JSONValue.parse(serializedText);
        } catch (Exception e) {
            LoggerService.error("parse text to map error. "+serializedText, e);
            return null;
        }
    }

    static public LinkedHashMap fromStringToOrderedMap(String serializedText) {
        try {
            return (LinkedHashMap) JSONValue.parse(serializedText, true);
        } catch (Exception e) {
            return null;
        }
    }

    static public List fromStringToList(String serializedText) {
        try {
            return (List) JSONValue.parse(serializedText);
        } catch (Exception e) {
            return null;
        }
    }
}
