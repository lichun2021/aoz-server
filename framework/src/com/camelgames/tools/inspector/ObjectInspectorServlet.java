package com.camelgames.tools.inspector;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.eclipse.jetty.http.HttpMethods;

import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.CastUtils;
import com.camelgames.tools.StringObject;
import com.camelgames.tools.TextTemplateWrapper;

public class ObjectInspectorServlet extends HttpServlet {
    private static final long serialVersionUID = -6952234411916145598L;

    public static class PathNode {
        public int index = -1;

        private String name = "";

        private String type = "";

        private String fullPath = "";

        @Override
        public String toString() {
            if (index == -1)
                return name;
            return name + "[" + index + "]";
        }

        public void setFullPath(String fullPath) {
            this.fullPath = fullPath;
        }

        public String getFullPath() {
            return fullPath;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public static PathNode parse(String path) {
            PathNode ret = new PathNode();
            if (StringUtils.isEmpty(path))
                return ret;
            if (path.charAt(0) == '(') {
                int p = path.indexOf(')');
                String type = path.substring(1, p);
                path = path.substring(p + 1);
                ret.setType(type);
            }
            int p1 = path.indexOf('[');
            int p2 = path.indexOf(']');
            String name;
            if (p1 != -1 && p2 > p1) {
                name = path.substring(0, p1);
                String idx = path.substring(p1 + 1, p2);
                ret.index = Integer.parseInt(idx);
            } else {
                name = path;
            }
            if (name.length() > 0 && name.charAt(0) == '\"' && name.charAt(name.length() - 1) == '\"') {
                name = name.substring(1, name.length() - 1);
            }
            ret.setName(name);
            return ret;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getType() {
            return type;
        }
    }

    enum Test {
        A, B, C
    }

    public static class ObjectField {
        private String field;

        private Object value;

        private String type;

        private String key;

        private Class<?> fieldType;

        private boolean simpleType = false;

        private boolean modifiable = false;

        private List<String> values;

        public ObjectField(String key, Object field, Object value) {
            Class<?> clazz = null;
            if (value != null)
                clazz = value.getClass();
            init(key, field, value, clazz);
        }

        public ObjectField(String key, Object field, Object value, Class<?> clazz) {
            init(key, field, value, clazz);
        }

        private void init(String key, Object field, Object value, Class<?> clazz) {
            String sfield = field.toString();
            fieldType = field.getClass();

            if (sfield.indexOf('.') != -1) {
                sfield = "\"" + sfield + "\"";
            }
            this.key = key.toString();
            this.field = sfield;
            this.value = value;
            if (clazz == null) {
                type = "null";
            } else {
                type = clazz.getCanonicalName();
                if (type == null)
                    type = clazz.getName();
            }
            if (clazz != null) {
                if (clazz == Boolean.class || Number.class.isAssignableFrom(clazz) || clazz == String.class || clazz.isEnum() || clazz.isPrimitive()) {
                    simpleType = true;
                    modifiable = true;

                    if (clazz == Boolean.class || clazz == boolean.class) {
                        values = Arrays.asList("true", "false");
                    } else if (clazz.isEnum()) {
                        try {
                            Method m = clazz.getDeclaredMethod("values");
                            m.setAccessible(true);
                            Object values = m.invoke(clazz);
                            this.values = new ArrayList<String>();
                            int len = Array.getLength(values);
                            for (int i = 0; i < len; i++) {
                                Object e = Array.get(values, i);
                                this.values.add(e.toString());
                            }
                        } catch (Exception e) {
                        }
                    }
                }

            }
        }

        public String toString() {
            return ObjectInspectorServlet.toString(value);
        }

        public void setField(String field) {
            this.field = field;
        }

        public String getField() {
            return field;
        }

        public void setValue(Object value) {
            this.value = value;
        }

        public Object getValue() {
            return value;
        }

        public String getExpression() {
            if (fieldType == String.class)
                return field;
            return String.format("(%s)%s", fieldType.getCanonicalName(), field);
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getType() {
            return type;
        }

        public void setModifiable(boolean modifiable) {
            this.modifiable = modifiable;
        }

        public boolean isModifiable() {
            return modifiable;
        }

        public void setSimpleType(boolean simpleType) {
            this.simpleType = simpleType;
        }

        public boolean isSimpleType() {
            return simpleType;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getKey() {
            return key;
        }

        public void setValues(List<String> values) {
            this.values = values;
        }

        public List<String> getValues() {
            return values;
        }
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String spath = request.getParameter("path");
        List<PathNode> path = extractObjectPath(spath);
        PrintWriter out = response.getWriter();
        Object obj = selectObject(path);
        if (obj != null && request.getMethod().equals(HttpMethods.POST)) {
            String newValue = request.getParameter("value");
            String field = request.getParameter("field");
            if (!StringUtils.isEmpty(newValue) && field != null) {
                updateField(obj, newValue, field);
            }
        }
        String code = request.getParameter("code");
        String output = executeJavaScript(code, obj);

        String typeName = "";
        if (obj != null && obj.getClass() != null)
            typeName = obj.getClass().getCanonicalName();
        TextTemplateWrapper templateWrapper = (TextTemplateWrapper) ApplicationBeanFactory.getBean("templateWrapper");

        List<ObjectField> props = inspect(obj);

        Map<String, Object> data = new HashMap<String, Object>();
        data.put("path", path);
        data.put("spath", spath);
        data.put("props", props);
        data.put("obj", obj + "");
        data.put("typeName", typeName);
        data.put("code", code);
        data.put("jsoutput", output);

        String content = templateWrapper.transform("inspector.htm", data);

        response.setContentType("text/html; charset=utf-8");
        out.print(content);
        out.flush();
    }

    private String executeJavaScript(String code, Object res) {
        if (StringUtils.isEmpty(code))
            return null;
        ScriptEngineManager manager = new ScriptEngineManager();
        ScriptEngine engine = manager.getEngineByName("js");
        StringWriter out = new StringWriter();
        engine.put("res", res);
        engine.put("out", out);

        try {
            engine.eval(code);
        } catch (ScriptException e) {
            return String.format("Error:line %s column %s: %s", e.getLineNumber(), e.getColumnNumber(), e.getMessage());
        }
        return out.toString();
    }

    @SuppressWarnings({ "unchecked" })
    private void updateField(Object obj, String newValue, String field) {
        if (obj instanceof List) {
            int idx = Integer.parseInt(field);
            List list = (List) obj;
            Object old = list.get(idx);
            if (old != null) {
                Object val = CastUtils.anyCast(old.getClass(), newValue);
                list.set(idx, val);
            }
        } else if (obj.getClass().isArray()) {
            int idx = Integer.parseInt(field);
            Object old = Array.get(obj, idx);
            if (old != null) {
                Object val = CastUtils.anyCast(old.getClass(), newValue);
                Array.set(obj, idx, val);
            }
        } else if (obj instanceof Map) {
            Map map = (Map) obj;
            Object old = map.get(field);
            if (old != null) {
                Object val = CastUtils.anyCast(old.getClass(), newValue);
                map.put(field, val);
            }
        } else {
            Class<?> clazz = obj.getClass();
            Field f = findField(clazz, field);
            if (f != null) {
                try {
                    f.setAccessible(true);
                    Object old = f.get(obj);
                    if (old != null) {
                        Object val = CastUtils.anyCast(old.getClass(), newValue);
                        f.set(obj, val);
                    }
                } catch (Exception e) {

                }
            }
        }
    }

    private Field findField(Class<?> clazz, String fieldName) {
        try {
            Field ret = clazz.getDeclaredField(fieldName);
            if (ret != null)
                return ret;
        } catch (Exception e) {

        }
        Class<?> superClass = clazz.getSuperclass();
        if (superClass == null)
            return null;
        return findField(superClass, fieldName);
    }

    @SuppressWarnings("unchecked")
    private List<ObjectField> inspect(Object obj) {
        if (obj == null) {
            return null;
        }
        List<ObjectField> ret = new ArrayList<ObjectField>();
        Class<?> clazz = obj.getClass();
        if (clazz.isArray()) {
            int len = Array.getLength(obj);
            for (int i = 0; i < len; i++) {
                Object element = Array.get(obj, i);
                ObjectField of = new ObjectField(Integer.toString(i), "[" + i + "]", element);
                ret.add(of);
            }
        } else if (obj instanceof List) {
            List<Object> d = (List<Object>) obj;
            int len = d.size();
            for (int i = 0; i < len; i++) {
                Object element = d.get(i);
                ObjectField of = new ObjectField(Integer.toString(i), "[" + i + "]", element);
                ret.add(of);
            }
        } else if (obj instanceof Map) {
            Map<String, Object> m = (Map<String, Object>) obj;
            int i = 0;
            for (Map.Entry<String, Object> entry : m.entrySet()) {
                Object field = entry.getKey();
                ObjectField of = new ObjectField(Integer.toString(i++), field, entry.getValue());
                ret.add(of);
            }
        } else {
            collectFields(clazz, obj, ret);
        }
        return ret;
    }

    private void collectFields(Class<?> clazz, Object obj, List<ObjectField> ret) {
        Class<?> superClass = clazz.getSuperclass();
        if (superClass != null) {
            collectFields(superClass, obj, ret);
        }

        for (Field field : clazz.getDeclaredFields()) {
            // if (Modifier.isStatic(field.getModifiers()))
            // continue;
            if (field.getAnnotation(InspectorTransientAnnotation.class) != null) {
                continue;
            }
            Object value;
            try {
                field.setAccessible(true);
                value = field.get(obj);
            } catch (Exception e) {
                value = "Unable to access field " + field.getName();
            }
            ObjectField of = new ObjectField(field.getName(), field.getName(), value, field.getType());
            ret.add(of);
        }
    }

    public static String toString(Object obj) {
        if (obj == null)
            return "null";
        if (obj instanceof Number || obj instanceof Boolean)
            return obj.toString();
        if (obj instanceof CharSequence || obj instanceof Character)
            return "\"" + obj + "\"";
        if (obj instanceof Collection)
            return obj.toString();
        if (obj instanceof Enum)
            return obj.toString();
        if (obj instanceof Date)
            return obj.toString();

        return "[object]";
    }

    private Object selectObject(List<PathNode> path) {
        if (path.isEmpty())
            return null;
        PathNode node = path.get(0);
        Object ret = getRootObject(node.getName());
        for (int i = 1; i < path.size(); i++) {
            node = path.get(i);
            ret = selectObject(ret, node);
        }
        return ret;
    }

    private Object getRootObject(String name) {
        if (name.equals("app")) {
            return ApplicationBeanFactory.getBean("meetingManager");
        }
        try {
            Object ret = ApplicationBeanFactory.getBean(name);
            return ret;
        } catch (Exception e) {
            return null;
        }

    }

    @SuppressWarnings("unchecked")
    private Object selectObject(Object obj, PathNode node) {
        if (obj == null || node == null)
            return null;
        Class<?> clazz = obj.getClass();
        if (clazz.isArray() && node.index >= 0) {
            Object ret = Array.get(obj, node.index);
            return ret;
        } else if (obj instanceof List && node.index >= 0) {
            List<Object> l = (List<Object>) obj;
            Object ret = l.get(node.index);
            return ret;
        } else if (obj instanceof Map) {
            Map<String, Object> m = (Map<String, Object>) obj;
            Object key = node.getName();
            if (!StringUtils.isEmpty(node.getType())) {
                try {
                    Class<?> keyType = Class.forName(node.getType());
                    if (StringObject.class.isAssignableFrom(keyType)) {
                        Constructor<?> construct = keyType.getConstructor(String.class);
                        key = construct.newInstance(key);
                    } else {
                        key = CastUtils.anyCast(keyType, key);
                    }
                } catch (Exception e) {
                    return null;
                }
            }
            Object ret = m.get(key);
            return ret;
        }
        Object ret = getObject(obj, clazz, node.name);
        return ret;
    }

    private Object getObject(Object obj, Class<?> clazz, String fieldName) {
        try {
            Field f = clazz.getDeclaredField(fieldName);
            f.setAccessible(true);
            Object ret = f.get(obj);
            return ret;
        } catch (NoSuchFieldException e) {
            Object ret = getObject(obj, clazz.getSuperclass(), fieldName);
            return ret;
        } catch (Exception e) {
            return null;
        }

    }

    private List<PathNode> extractObjectPath(String path) {
        List<PathNode> ret = new ArrayList<PathNode>();
        if (StringUtils.isEmpty(path))
            return ret;
        path = path.trim();
        int lastPos = 0;
        boolean inQuote = false;
        for (int i = 0; i < path.length(); i++) {
            char ch = path.charAt(i);
            if (ch == '\"' || ch == '(' || ch == ')') {
                if (inQuote) {
                    inQuote = false;
                } else {
                    inQuote = true;
                }
            }
            if (inQuote)
                continue;
            if (ch == '.') {
                String p = path.substring(lastPos, i);
                lastPos = i + 1;
                String fullPath = path.substring(0, i);
                PathNode node = PathNode.parse(p);
                node.setFullPath(fullPath);
                ret.add(node);
            }
        }

        PathNode node = PathNode.parse(path.substring(lastPos));
        node.setFullPath(path);
        ret.add(node);
        return ret;
    }

}
