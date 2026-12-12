/*
 * $Id: JSONArray.java,v 1.1 2006/04/15 14:10:48 platform Exp $
 * Created on 2006-4-10
 */
package org.json.simple;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * A JSON array. JSONObject supports java.util.List interface.
 * 
 * @author FangYidong<fangyidong@yahoo.com.cn>
 */
public class JSONArray extends ArrayList implements List, JSONAware, JSONStreamAware {
    private static final long serialVersionUID = 3957988303675231981L;

    /**
     * Encode a list into JSON text and write it to out. If this list is also a
     * JSONStreamAware or a JSONAware, JSONStreamAware and JSONAware specific
     * behaviours will be ignored at this top level.
     * 
     * @see org.json.simple.JSONValue#writeJSONString(Object, Writer)
     * 
     * @param list
     * @param out
     */
    public static void writeJSONString(List list, Writer out) throws IOException {
        if (list == null) {
            out.write("null");
            return;
        }

        boolean first = true;
        Iterator iter = list.iterator();

        out.write('[');
        while (iter.hasNext()) {
            if (first)
                first = false;
            else
                out.write(',');

            Object value = iter.next();
            if (value == null) {
                out.write("null");
                continue;
            }

            JSONValue.writeJSONString(value, out);
        }
        out.write(']');
    }

    public void writeJSONString(Writer out) throws IOException {
        writeJSONString(this, out);
    }

    /**
     * Convert a list to JSON text. The result is a JSON array. If this list is
     * also a JSONAware, JSONAware specific behaviours will be omitted at this
     * top level.
     * 
     * @see org.json.simple.JSONValue#toJSONString(Object)
     * 
     * @param list
     * @return JSON text, or "null" if list is null.
     */
    static void toJSONString(StringBuilder sb, Collection list) {
        if (list == null) {
            sb.append("null");
            return;
        }
        boolean first = true;

        Iterator iter = list.iterator();
        sb.append('[');
        while (iter.hasNext()) {
            if (first)
                first = false;
            else
                sb.append(',');

            Object value = iter.next();
            if (value == null) {
                sb.append("null");
                continue;
            }
            JSONValue.toJSONString(sb, value);
        }
        sb.append(']');
    }

    static void toJSONString(StringBuilder sb, Object list) {
        if (list == null) {
            sb.append("null");
            return;
        }
        boolean first = true;

        sb.append('[');
        int len = Array.getLength(list);
        for (int i = 0; i < len; i++) {
            if (first)
                first = false;
            else
                sb.append(',');
            JSONValue.toJSONString(sb, Array.get(list, i));
        }
        sb.append(']');
    }

    public String toJSONString() {
        StringBuilder sb = new StringBuilder();
        toJSONString(sb, this);
        return sb.toString();
    }

    public void toJSONString(StringBuilder sb) {
        toJSONString(sb, this);
        sb.toString();
    }

    public String toString() {
        return toJSONString();
    }

}
