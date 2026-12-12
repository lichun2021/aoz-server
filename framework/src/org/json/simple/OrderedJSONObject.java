package org.json.simple;

import java.io.IOException;
import java.io.Writer;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ordered jsonobject implemented by linkedhashmap
 * 
 * @author yilv
 * 
 */
public class OrderedJSONObject extends LinkedHashMap implements Map, JSONAware, JSONStreamAware {
    private static final long serialVersionUID = -503443796854799292L;

    public void writeJSONString(Writer out) throws IOException {
        JSONObject.writeJSONString(this, out);
    }

    public String toJSONString() {
        StringBuilder sb = new StringBuilder();
        JSONObject.toJSONString(sb, this);
        return sb.toString();
    }

    public String toString() {
        return toJSONString();
    }

    public static String toString(String key, Object value) {
        StringBuilder sb = new StringBuilder();
        JSONObject.toJSONString(sb, key, value);
        return sb.toString();
    }

    @Override
    public void toJSONString(StringBuilder sb) {
        JSONObject.toJSONString(sb, this);
    }
}
