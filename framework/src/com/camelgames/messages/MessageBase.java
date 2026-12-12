package com.camelgames.messages;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import org.apache.commons.lang.StringUtils;
import org.msgpack.MessagePack;
import org.msgpack.MessagePackable;
import org.msgpack.packer.Packer;
import org.msgpack.type.Value;
import org.msgpack.type.ValueType;
import org.msgpack.unpacker.AbstractUnpacker;
import org.msgpack.unpacker.Unpacker;
import org.msgpack.util.json.JSON;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.UnknownException;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;

public class MessageBase implements MessagePackable {

    static HashMap<Class, LinkedHashMap<String, Field>> fieldCache = new LinkedHashMap<Class, LinkedHashMap<String, Field>>();
    static HashMap<Class, HashMap<String, Method>> readMethodCache = new HashMap<Class, HashMap<String, Method>>();
    static HashMap<Class, HashMap<String, Method>> writeMethodCache = new HashMap<Class, HashMap<String, Method>>();
    static HashMap<Class, List<String>> readRequiredFieldsCache = new HashMap<Class, List<String>>();
    static HashMap<Class, List<String>> writeRequiredFieldsCache = new HashMap<Class, List<String>>();
    byte[] bytes = null;
    boolean byteZipped = false;

    private void initCache() {
        synchronized (fieldCache) {
            LinkedHashMap<String, Field> messageFields = new LinkedHashMap<String, Field>();
            List<String> readRequriedFields = new ArrayList<String>();
            List<String> writeRequriedFields = new ArrayList<String>();
            for (Field field : getClass().getFields()) {
                MessageField fieldAnnotation = field.getAnnotation(MessageField.class);

                if (fieldAnnotation != null) {
                    String fieldName = fieldAnnotation.name();
                    if (StringUtils.isEmpty(fieldName)) {
                        fieldName = field.getName();
                    }
                    // message对象的字段如果用元类型，就无法判定是否赋值，所以可选字段要用包装类型或object，值为null时代表没有赋值
                    if (fieldAnnotation.required()) {
                        writeRequriedFields.add(fieldName);
                        readRequriedFields.add(fieldName);
                    }
                    if (messageFields.containsKey(fieldName)) {
                        throw new UnknownException("duplication message field" + fieldName);
                    }
                    messageFields.put(fieldName, field);
                }
            }
            fieldCache.put(getClass(), messageFields);

            HashMap<String, Method> messageReadMethods = new HashMap<String, Method>();
            HashMap<String, Method> messageWriteMethods = new HashMap<String, Method>();

            for (Method method : getClass().getMethods()) {
                MessageField fieldAnnotation = method.getAnnotation(MessageField.class);
                if (fieldAnnotation != null) {

                    boolean isSetter = method.getName().startsWith("set");
                    boolean isGetter = method.getName().startsWith("get") || method.getName().startsWith("is") || method.getName().startsWith("can") || method.getName().startsWith("has");
                    String fieldName = fieldAnnotation.name();
                    if (StringUtils.isEmpty(fieldName)) {
                        if (isSetter || isGetter) {
                            int startIndex = 3;
                            if (method.getName().startsWith("is")) {
                                startIndex = 2;
                            }
                            fieldName = method.getName().substring(startIndex, startIndex + 1).toLowerCase() + method.getName().substring(startIndex + 1);
                        }
                    }
                    if (isGetter) {
                        // message对象的字段不能使用元类型，否则无法判定是否赋值，只能用包装对象，值为null时代表没有赋值
                        if (method.getParameterTypes().length != 0) {
                            throw new UnknownException("message getter method should have no param");
                        }
                        if (fieldAnnotation.required()) {
                            readRequriedFields.add(fieldName);
                        }
                        if (messageReadMethods.containsKey(fieldName) || messageFields.containsKey(fieldName)) {
                            throw new UnknownException("duplication message field :" + fieldName);
                        }
                        messageReadMethods.put(fieldName, method);
                    } else if (isSetter) {
                        if (method.getParameterTypes().length != 1) {
                            throw new UnknownException("message setter method should have 1 unprimitive param");
                        }
                        if (fieldAnnotation.required()) {
                            writeRequriedFields.add(fieldName);
                        }
                        if (messageWriteMethods.containsKey(fieldName) || messageFields.containsKey(fieldName)) {
                            throw new UnknownException("duplication message field");
                        }
                        messageWriteMethods.put(fieldName, method);
                    } else {
                        throw new UnknownException("message method name need setXxxx or getXxxx");
                    }
                }

            }
            readMethodCache.put(getClass(), messageReadMethods);
            writeMethodCache.put(getClass(), messageWriteMethods);
            readRequiredFieldsCache.put(getClass(), readRequriedFields);
            writeRequiredFieldsCache.put(getClass(), writeRequriedFields);
        }
    }

    public HashMap<String, Field> getMessageFields() {
        HashMap<String, Field> messageFields = fieldCache.get(getClass());
        if (messageFields == null) {
            initCache();
        }
        messageFields = fieldCache.get(getClass());
        return messageFields;
    }

    public Field getMessageFieldByName(String fieldName) {
        return getMessageFields().get(fieldName);
    }

    private HashMap<String, Method> getMessageMethods(boolean read) {
        HashMap<Class, HashMap<String, Method>> cache = read ? readMethodCache : writeMethodCache;
        HashMap<String, Method> methods = cache.get(getClass());
        if (methods == null) {
            initCache();
        }
        methods = cache.get(getClass());
        return methods;
    }

    private List<String> getRequiredFields(boolean read) {
        HashMap<Class, List<String>> cache = read ? readRequiredFieldsCache : writeRequiredFieldsCache;
        List<String> requiredFields = cache.get(getClass());
        if (requiredFields == null) {
            initCache();
        }
        requiredFields = cache.get(getClass());
        return requiredFields;
    }

    @Override
    public void writeTo(Packer pk) throws IOException {
        try {
            HashMap<String, Field> messageFields = getMessageFields();
            HashMap<String, Object> data = new HashMap<String, Object>();
            for (String key : messageFields.keySet()) {
                Field field = messageFields.get(key);
                Object value = field.get(this);
                if (value == null) {
                    if (this.getRequiredFields(true).contains(key)) {
                        throw new RuntimeException("miss required field " + key);
                    }
                } else if (value.getClass().isEnum()) {
                    if (value instanceof GameEnum) {
                        data.put(key, ((GameEnum) value).id());
                    } else {
                        data.put(key, ((Enum) value).ordinal());
                    }
                } else {
                    data.put(key, field.get(this));
                }
            }
            HashMap<String, Method> messageReadMethods = getMessageMethods(true);
            for (String key : messageReadMethods.keySet()) {
                Method method = messageReadMethods.get(key);
                Object value = method.invoke(this);
                if (value == null) {
                    if (this.getRequiredFields(true).contains(key)) {
                        throw new RuntimeException("miss required field " + key);
                    }
                } else if (value.getClass().isEnum()) {
                    if (value instanceof GameEnum) {
                        data.put(key, ((GameEnum) value).id());
                    } else {
                        data.put(key, ((Enum) value).ordinal());
                    }
                } else {
                    data.put(key, value);
                }
            }

            MessageAction actionAnno = this.getClass().getAnnotation(MessageAction.class);
            if (actionAnno != null) {
                data.put("action", getAction());
            }

            pk.writeMapBegin(data.size());
            for (Entry<String, Object> entry : data.entrySet()) {
                pk.write(entry.getKey());
                pk.write(entry.getValue());
            }
            pk.writeMapEnd();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    @Override
    public void readFrom(Unpacker upk) throws IOException {
        try {
            HashMap<String, Field> messageFields = getMessageFields();
            HashMap<String, Method> messageWriteMethods = getMessageMethods(false);
            List<String> requiredFields = new ArrayList<String>(getRequiredFields(false));
            int size = 0;
            if (upk.getNextType() == ValueType.MAP) {
                size = upk.readMapBegin();
            } else {
                // lua生成的messagepack在map size为0情况下，会认为是array 类型，
                // 因为lua只有table，没有map和array之分
                upk.readValue();
                return;
            }
            for (int i = 0; i < size; i++) {
                String key = upk.readString();
                Field field = messageFields.get(key);
                try {
                    if (field != null) {
                        requiredFields.remove(key);
                        if (field.getType().isEnum()) {
                            if (field.getType().isAssignableFrom(GameEnum.class)) {
                                field.set(this, IdEnum.tryGet(field.getType(), upk.readInt()));
                            } else {
                                field.set(this, field.getType().getEnumConstants()[upk.readInt()]);
                            }
                        } else if (field.getType().isAssignableFrom(Map.class) && upk.getNextType() == ValueType.ARRAY) {
                            if (upk.readArrayBegin() != 0) {
                                throw new RuntimeException();
                            }
                            upk.readArrayEnd();
                            field.set(this, new HashMap());
                        } else {

                            field.set(this, upk.read(((AbstractUnpacker) upk).getMsgpack().lookup(field.getGenericType())));
                        }
                    } else {
                        Method method = messageWriteMethods.get(key);
                        if (method != null) {
                            requiredFields.remove(key);
                            Type type = method.getGenericParameterTypes()[0];
                            if (type instanceof Class && ((Class) type).isEnum()) {
                                Class clazz = (Class) type;
                                if (clazz.isAssignableFrom(GameEnum.class)) {
                                    method.invoke(this, IdEnum.tryGet(clazz, upk.readInt()));
                                } else {
                                    method.invoke(this, clazz.getEnumConstants()[upk.readInt()]);
                                }
                            } else {
                                method.invoke(this, upk.read(((AbstractUnpacker) upk).getMsgpack().lookup(type)));
                            }
                        } else {
                            upk.readValue();
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    throw new RuntimeException(e);
                }
            }

            if (requiredFields.size() > 0) {
                throw new RuntimeException("miss required fields " + JsonUtils.toString(requiredFields));
            }
            upk.readMapEnd();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    public static int parseAction(MessagePack msgpack, byte[] data) throws IOException {
        Map map = msgpack.read(data).asMapValue();
        for (Object key : map.keySet()) {
            String keyStr = ((Value) key).asRawValue().getString();
            if (StringUtils.equals(keyStr, "action")) {
                int action = ((Value) map.get(key)).asIntegerValue().getInt();
                return action;
            }
        }
        return 0;
    }

    public int getAction() {
        MessageAction actionAnno = this.getClass().getAnnotation(MessageAction.class);
        if (actionAnno == null) {
            throw new RuntimeException(this.getClass().getName() + " not found MessageAction");
        }
        return actionAnno.action().id();
    }

    public boolean isEmpty() {
        try {
            HashMap<String, Field> messageFields = getMessageFields();
            for (Field field : messageFields.values()) {
                if (field.get(this) != null) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    public Map<String, String> toParamMap() {
        Map<String, String> result = new TreeMap<String, String>();
        try {
            HashMap<String, Field> messageFields = getMessageFields();
            for (String key : messageFields.keySet()) {
                Field field = messageFields.get(key);
                Object value = field.get(this);
                if (value != null) {
                    result.put(key, value.toString());
                }
            }
            HashMap<String, Method> messageReadMethods = getMessageMethods(true);
            for (String key : messageReadMethods.keySet()) {
                Method method = messageReadMethods.get(key);
                Object value = method.invoke(this);
                if (value != null) {
                    result.put(key, value.toString());
                }
            }

            MessageAction actionAnno = this.getClass().getAnnotation(MessageAction.class);
            if (actionAnno != null) {
                result.put("action", new Integer(getAction()).toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            return result;
        }
    }

    @Override
    public String toString() {
        try {
            JSON json = new JSON();
            return json.unconvert(this).toString();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private static String[] getRpcActionName(Class clazz) {
        StringBuilder name = new StringBuilder();
        if (clazz.getPackage() == null) {
            name.append(clazz.getCanonicalName());
        } else {
            String packageName = clazz.getPackage().getName();
            name.append(clazz.getCanonicalName().replace(packageName + ".", "").replace(".Request", "").replace("RPC", ""));
        }
        MessageAction messageAction = (MessageAction) clazz.getAnnotation(MessageAction.class);
        if (messageAction != null) {
            name.append(",").append(messageAction.action().id());
        }
        return name.toString().split(",");
    }

    private static String getClassName(Class clazz) {
        if (clazz.isEnum()) {
            return "int";
        } else {
            StringBuilder name = new StringBuilder();
            if (clazz.getPackage() == null) {
                name.append(clazz.getCanonicalName());
            } else {
                String packageName = clazz.getPackage().getName();
                name.append(clazz.getCanonicalName().replaceAll(packageName + ".", ""));
            }
            return name.toString();
        }
    }

    private static String getGenericTypeName(Type genericType) {
        StringBuilder name = new StringBuilder();
        if (genericType != null && genericType instanceof ParameterizedType) {
            name.append("<");
            Type[] types = ((ParameterizedType) genericType).getActualTypeArguments();
            for (int i = 0; i < types.length; i++) {
                Type type = types[i];
                try {
                    if (type instanceof Class) {
                        name.append(getClassName((Class) type));
                    } else {
                        name.append(getGenericTypeName((ParameterizedType) type));
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (i < types.length - 1) {
                    name.append(",");
                }
            }
            name.append(">");
        }
        return name.toString();
    }

    private static String getClassName(Class clazz, Type genericType) {
        StringBuilder name = new StringBuilder(getClassName(clazz) + getGenericTypeName(genericType));

        MessageAction messageAction = (MessageAction) clazz.getAnnotation(MessageAction.class);
        if (messageAction != null) {
            name.append("<action=").append(messageAction.action().id()).append(">");
        }
        return name.toString().replaceAll("Integer", "int").replaceAll("Boolean", "boolean").replaceAll("Long", "long").replaceAll("String", "string").replaceAll("Float", "float").replaceAll(
                "Double", "double").replaceAll("Byte", "byte");

    }

    public String getScheme() {
        StringBuilder sb = new StringBuilder();
        MessageAlias alias = (MessageAlias) this.getClass().getAnnotation(MessageAlias.class);
        String fileName = null;
        if (alias == null) {
            fileName = getClassName(this.getClass(), null);
        } else {
            fileName = alias.name();
        }

        sb.append("Message ").append(fileName).append('\r').append('\n');
        sb.append("{").append('\r').append('\n');
        HashMap<String, Field> fields = getMessageFields();

        List<String> keyList = new ArrayList<String>(fields.keySet());
        Collections.sort(keyList);
        for (String key : keyList) {
            Field field = fields.get(key);
            MessageField anno = field.getAnnotation(MessageField.class);
            if (anno != null && anno.client()) {
                sb.append("    ").append(getClassName(field.getType(), field.getGenericType())).append(" ").append(key).append("(").append(field.getName()).append(")").append(";");
                sb.append('\r').append('\n');
            }
        }

        HashMap<String, Method> methods = new HashMap<String, Method>(getMessageMethods(true));
        keyList = new ArrayList<String>(methods.keySet());
        Collections.sort(keyList);
        for (String key : keyList) {
            Method method = methods.get(key);
            MessageField anno = method.getAnnotation(MessageField.class);
            if (anno != null && anno.client()) {
                int startIndex = 3;
                if (method.getName().startsWith("is")) {
                    startIndex = 2;
                }
                String fieldName = method.getName().substring(startIndex, startIndex + 1).toLowerCase() + method.getName().substring(startIndex + 1);
                sb.append("    ").append(getClassName(method.getReturnType(), method.getGenericReturnType())).append(" ").append(key).append("(").append(fieldName).append(")").append(";");
                sb.append('\r').append('\n');
            }
        }

        sb.append("}").append('\r').append('\n');
        return sb.toString();
    }

    public String getStructureForDataDept(boolean isAddDelimater) {
        StringBuilder sb = new StringBuilder();
        MessageAlias alias = (MessageAlias) this.getClass().getAnnotation(MessageAlias.class);
        String fileName = null;
        if (alias == null) {
            fileName = getClassName(this.getClass(), null);
        } else {
            fileName = alias.name();
        }

        sb.append("\"").append(fileName).append("\":[").append('\r').append('\n');


        HashMap<String, Field> fields = getMessageFields();

        List<String> keyList = new ArrayList<String>(fields.keySet());
        Collections.sort(keyList);
        List<String> newKeyList = Lists.newArrayList();
        int keySize = 0;
        for (String key : keyList) {
            Field field = fields.get(key);
            MessageField anno = field.getAnnotation(MessageField.class);
            if (anno != null && anno.client()) {
                newKeyList.add(key);
                keySize += 1;
            }
        }

        for (int i = 0; i < keySize; i++) {
            Field field = fields.get(newKeyList.get(i));
            MessageField anno = field.getAnnotation(MessageField.class);
            if (anno != null && anno.client()) {
                sb.append("    {").append('\r').append('\n').append("        \"name\":\"").append(newKeyList.get(i)).append("\" ,").append('\r').append('\n')
                        .append("        ").append("\"type\":").append("\"").append(getClassName(field.getType(), field.getGenericType())).append("\",").append('\r').append('\n')
                        .append("        ").append("\"rawName\":\"").append(field.getName()).append("\",").append('\r').append('\n')
                        .append("        ").append("\"comment\":").append("\"").append(anno.comments()).append("\"").append('\r').append('\n');
                if (i == keySize - 1) {
                    sb.append("    }");
                } else {
                    sb.append("    },");
                }
                sb.append('\r').append('\n');
            }
        }

        HashMap<String, Method> methods = new HashMap<String, Method>(getMessageMethods(true));
        keyList = new ArrayList<String>(methods.keySet());
        Collections.sort(keyList);
        newKeyList.clear();
        keySize = 0;
        for (String key : keyList) {
            Method method = methods.get(key);
            MessageField anno = method.getAnnotation(MessageField.class);
            if (anno != null && anno.client()) {
                newKeyList.add(key);
                keySize += 1;
            }
        }

        for (int i = 0; i < keySize; i++) {
            Method method = methods.get(newKeyList.get(i));
            MessageField anno = method.getAnnotation(MessageField.class);
            if (anno != null && anno.client()) {

                int startIndex = 3;
                if (method.getName().startsWith("is")) {
                    startIndex = 2;
                }
                String fieldName = method.getName().substring(startIndex, startIndex + 1).toLowerCase() + method.getName().substring(startIndex + 1);
                sb.append("    {").append('\r').append('\n').append("        \"name\":\"").append(newKeyList.get(i)).append("\" ,").append('\r').append('\n')
                        .append("        ").append("\"type\":").append("\"").append(getClassName(method.getReturnType(), method.getGenericReturnType())).append(
                        "\",").append('\r').append('\n')
                        .append("        ").append("\"rawName\":").append(fieldName).append("\",").append(";").append('\r').append('\n')
                        .append("        ").append("\"comment\":").append("\"").append(anno.comments()).append("\"").append('\r').append('\n');
                if (i == keySize - 1) {
                    sb.append("    }");
                } else {
                    sb.append("    },");
                }

                sb.append('\r').append('\n');
            }
        }

        if (isAddDelimater) {
            sb.append("],").append('\r').append('\n');
        } else {
            sb.append("]").append('\r').append('\n');
        }
        return sb.toString();
    }

    public String getField() {
        StringBuilder sb = new StringBuilder();
        sb.append("require \"Global\"").append('\r').append('\n');
        sb.append("local class = class()").append('\r').append('\n').append('\r').append('\n');
        sb.append("function class:FromMp(mp)").append('\r').append('\n');

        HashMap<String, Field> fields = getMessageFields();
        List<String> keyList = new ArrayList<String>(fields.keySet());
        Collections.sort(keyList);

        for (String key : keyList) {
            Field field = fields.get(key);
            sb.append("    ").append("self." + field.getName()).append(" = ").append("mp." + key).append('\r').append('\n');
        }

        HashMap<String, Method> methods = new LinkedHashMap<String, Method>(getMessageMethods(true));
        keyList = new ArrayList<String>(methods.keySet());
        Collections.sort(keyList);

        for (String key : keyList) {
            Method method = methods.get(key);
            int startIndex = 3;
            if (method.getName().startsWith("is")) {
                startIndex = 2;
            }
            String fieldName = method.getName().substring(startIndex, startIndex + 1).toLowerCase() + method.getName().substring(startIndex + 1);
            sb.append("    ").append("self." + fieldName).append(" = ").append("mp." + key).append('\r').append('\n');
        }

        sb.append("end").append('\r').append('\n').append('\r').append('\n');
        sb.append("return class");
        return sb.toString();
    }

    public Map<String, String> getRpcActionRequest() {
        StringBuilder sb = new StringBuilder();
        String[] fileName = getRpcActionName(getClass());
        sb.append("function ServerAPI:" + fileName[0] + "(");
        HashMap<String, Field> fields = getMessageFields();
        String name = "";
        String data = "";
        List<Entry<String, Field>> messageFields = new ArrayList<Entry<String, Field>>();

        for (Entry<String, Field> entry : fields.entrySet()) {
            if (!entry.getValue().getName().equals("commonRequest")) {
                MessageField anno = entry.getValue().getAnnotation(MessageField.class);
                if (anno != null && anno.client()) {
                    messageFields.add(entry);
                }
            }
        }
        Collections.sort(messageFields, new Comparator<Entry<String, Field>>() {
            @Override
            public int compare(Entry<String, Field> o1, Entry<String, Field> o2) {
                MessageField anno1 = o1.getValue().getAnnotation(MessageField.class);
                MessageField anno2 = o2.getValue().getAnnotation(MessageField.class);
                return anno1.order() == anno2.order() ? 0 : anno1.order() - anno2.order();
            }
        });
        for (Entry<String, Field> entry : messageFields) {
            name += entry.getValue().getName() + " , ";
            data += entry.getKey() + " = " + entry.getValue().getName() + " , ";
        }
        sb.append(name + "onSuccess, onFail, blockUI)").append('\r').append('\n');
        sb.append("    ").append("local data = {" + data + " action=" + fileName[1] + "}").append('\r').append('\n');
        sb.append("    ").append("NetworkManager:Send(data, blockUI, onSuccess, onFail)").append('\r').append('\n');
        sb.append("end").append('\r').append('\n').append('\r').append('\n').append("------------").append('\r').append('\n').append('\r').append('\n');
        Map<String, String> ret = new HashMap<String, String>();
        ret.put(fileName[0], sb.toString());
        return ret;
    }

    public String[] getRpcActionProtocol() {
        return getRpcActionName(getClass());
    }

    final public static int gzipLimit = 1024 * 30;

    public synchronized byte[] toEncodedByteArray() throws IOException {
        if (bytes == null) {
            bytes = toByteArray();
            byteZipped = bytes.length > gzipLimit;
            ServerUtility.dataEncrypt(bytes);
            if (byteZipped) {
                bytes = ServerUtility.gzip(bytes);
            }
        }
        return bytes;
    }

    protected byte[] toByteArray() throws IOException {
        return MyMessagePack.getInstance().write(this);
    }

    public byte[] getBytes() {
        return bytes;
    }

    public boolean isByteZipped() {
        return byteZipped;
    }
    
    public void updateFromJson(JsonNode jsonNode) throws Exception {
        HashMap<String, Field> fieldMap = getMessageFields();
        Iterator<Map.Entry<String, JsonNode>> fields = jsonNode.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();
            String fieldName = field.getKey();
            JsonNode fieldValue = field.getValue();

            Field classField = fieldMap.get(fieldName);
            if (classField != null) {
                if (MessageBase.class.isAssignableFrom(classField.getType())) {
                    MessageBase nestedObject = (MessageBase) classField.getType().newInstance();
                    nestedObject.updateFromJson(fieldValue);
                    classField.set(this, nestedObject);
                } else if (List.class.isAssignableFrom(classField.getType())) {
                    Type genericType = classField.getGenericType();
                    if (genericType instanceof ParameterizedType) {
                        ParameterizedType parameterizedType = (ParameterizedType) genericType;
                        Type[] typeArguments = parameterizedType.getActualTypeArguments();
                        if (typeArguments.length > 0 && typeArguments[0] instanceof Class) {
                            Class<?> elementType = (Class<?>) typeArguments[0];
                            List<Object> list = new ArrayList<>();
                            for (JsonNode node : fieldValue) {
                                Object element = convertJsonValue(node, elementType);
                                list.add(element);
                            }
                            classField.set(this, list);
                        }
                    }
                } else if (Map.class.isAssignableFrom(classField.getType())) {
                    Type genericType = classField.getGenericType();
                    if (genericType instanceof ParameterizedType) {
                        ParameterizedType parameterizedType = (ParameterizedType) genericType;
                        Type[] typeArguments = parameterizedType.getActualTypeArguments();
                        if (typeArguments.length >= 2 && typeArguments[0] instanceof Class && typeArguments[1] instanceof Class) {
                            Class<?> keyType = (Class<?>) typeArguments[0];
                            Class<?> valueType = (Class<?>) typeArguments[1];
                            Map<Object, Object> map = new HashMap<>();
                            Iterator<Map.Entry<String, JsonNode>> fieldsIterator = fieldValue.fields();
                            while (fieldsIterator.hasNext()) {
                                Map.Entry<String, JsonNode> entry = fieldsIterator.next();
                                Object key = convertJsonValue(entry.getKey(), keyType);
                                JsonNode valueNode = entry.getValue();
                                Object value = convertJsonValue(valueNode, valueType);
                                map.put(key, value);
                            }
                            classField.set(this, map);
                        }
                    }
                } else {
                    Object value = convertJsonValue(fieldValue, classField.getType());
                    classField.set(this, value);
                }
            }
        }
    }
    
    private Object convertJsonValue(JsonNode fieldValue, Class<?> targetType) {
        if (targetType == String.class) {
            return fieldValue.asText();
        } else if (targetType == int.class || targetType == Integer.class) {
            return fieldValue.asInt();
        } else if (targetType == long.class || targetType == Long.class) {
            return fieldValue.asLong();
        } else if (targetType == double.class || targetType == Double.class) {
            return fieldValue.asDouble();
        } else if (targetType == float.class || targetType == Float.class) {
            return fieldValue.floatValue();
        } else if (targetType == boolean.class || targetType == Boolean.class) {
            return fieldValue.asBoolean();
        } else if (targetType == Map.class || targetType == HashMap.class) {
            // 处理 Map 类型
            Map<Object, Object> map = new HashMap<>();
            Iterator<Map.Entry<String, JsonNode>> fieldsIterator = fieldValue.fields();
            while (fieldsIterator.hasNext()) {
                Map.Entry<String, JsonNode> entry = fieldsIterator.next();
                Object key = convertJsonValue(entry.getKey(), Object.class);
                JsonNode valueNode = entry.getValue();
                Object value = convertJsonValue(valueNode, Object.class);
                map.put(key, value);
            }
            return map;
        } else if (targetType == List.class || targetType == ArrayList.class) {
            // 处理 List 类型
            List<Object> list = new ArrayList<>();
            for (JsonNode node : fieldValue) {
                Object element = convertJsonValue(node, Object.class);
                list.add(element);
            }
            return list;
        } else if (MessageBase.class.isAssignableFrom(targetType)) {
            // 处理继承自 MessageBase 的类型
            try {
                MessageBase nestedObject = (MessageBase) targetType.newInstance();
                nestedObject.updateFromJson(fieldValue);
                return nestedObject;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 如果无法匹配上述类型，则返回空值
        return null;
    }

    private Object convertJsonValue(String fieldValue, Class<?> targetType) {
        if (targetType == String.class) {
            return fieldValue;
        } else if (targetType == int.class || targetType == Integer.class) {
            return Integer.parseInt(fieldValue);
        } else if (targetType == long.class || targetType == Long.class) {
            return Long.parseLong(fieldValue);
        } else if (targetType == double.class || targetType == Double.class) {
            return Double.parseDouble(fieldValue);
        } else if (targetType == float.class || targetType == Float.class) {
            return Float.parseFloat(fieldValue);
        } else if (targetType == boolean.class || targetType == Boolean.class) {
            return Boolean.parseBoolean(fieldValue);
        }

        return null;
    }
}
