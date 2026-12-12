package com.camelgames.doomsdayserver.antibot;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import org.apache.commons.io.IOUtil;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.type.filter.AssignableTypeFilter;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import com.camelgames.Assertion;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.TypeCount;
import com.camelgames.tools.BouncyCastleAES;
import com.camelgames.tools.JdkAES;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.ServerUtility;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@SuppressWarnings("restriction")
public class GameUtility extends ServerUtility {

    static BouncyCastleAES bouncyCastleAES = new BouncyCastleAES();
    static JdkAES jdkAES = new JdkAES();

    public static Integer[] layoutToTypeCount(Integer[] soldierLayout) {
        if (soldierLayout != null) {
            int count = soldierLayout.length / 3;
            if (count > 0) {
                HashMap<Integer, Integer> map = new HashMap<Integer, Integer>();
                for (int i = 0; i < count; i++) {
                    Integer type = soldierLayout[i * 3 + 2];
                    if (map.containsKey(type)) {
                        map.put(type, map.get(type) + 1);
                    } else {
                        map.put(type, 1);
                    }
                }

                Integer[] soldiers = new Integer[map.size() * 2];
                int index = 0;
                for (Entry<Integer, Integer> entry : map.entrySet()) {
                    soldiers[index * 2] = entry.getKey();
                    soldiers[index * 2 + 1] = entry.getValue();
                    index++;
                }
                return soldiers;
            }
        }

        return new Integer[0];
    }

    public static Locale getLocale(String languageCode, String countryCode) {
        if (StringUtils.isEmpty(languageCode) && StringUtils.isEmpty(countryCode)) {
            return Locale.US;
        } else if (!StringUtils.isEmpty(languageCode)) {
            return new Locale(languageCode);
        } else if (!StringUtils.isEmpty(countryCode)) {
            return Locale.US;
        } else {
            return new Locale(languageCode, countryCode);
        }
    }

    public static <T extends Number> List<T> convertStringToList(String ids, Class<T> type) {
        List<T> ret = Lists.newArrayList();
        if (ids != null && !StringUtils.isEmpty(ids)) {
            String[] array = ids.split(",");
            for (String str : array) {
                ret.add(GameUtility.convert(type, str));
            }
        }
        return ret;
    }

    public static <T extends Number> String convertListToString(Collection<T> list) {
        return StringUtils.join(list, ",");
    }

    public static List<Integer> convertStringArrayToIntegerList(String[] ids) {
        List<Integer> ret = new ArrayList<Integer>();
        for (String id : ids) {
            ret.add(MathUtils.parseInt(id));
        }
        return ret;
    }

    public static HashMap<Integer, Integer> convertListStringToMap(String idStr) {
        List<Integer> intList = ServerUtility.splitAsIntegerList(idStr, ",");
        HashMap<Integer, Integer> retMap = new HashMap<Integer, Integer>();
        for (int i = 0; i < intList.size(); i = i + 2) {
            if (retMap.containsKey(intList.get(i))) {
                continue;
            } else {
                retMap.put(intList.get(i), intList.get(i + 1));
            }
        }
        return retMap;
    }

    public static File getFileFromClassPath(String filename) throws IOException {
        File file = new File(filename);
        if (file.exists()) {
            return file;
        }
        Resource resource = new ClassPathResource(filename);
        if (resource.exists()) {
            return resource.getFile();
        }
        return null;
    }

    public static HashMap<Integer, Integer> parseTypeCountStringToMap(String str) {
        HashMap<Integer, Integer> ret = new HashMap<Integer, Integer>();
        if (str != null) {
            String[] items = str.split(",");
            for (int i = 0; i < items.length / 2; i++) {
                Integer type = Integer.parseInt(items[i * 2]);
                Integer count = Integer.parseInt(items[i * 2 + 1]);
                Integer currentCount = ret.get(type);
                if (currentCount != null) {
                    count += currentCount;
                }
                ret.put(type, count);
            }
        }
        return ret;
    }

    public static String parseTypeCountMapToString(Map<Integer, Integer> data) {
        int count = data.size();
        StringBuilder sb = new StringBuilder();
        for (Integer type : data.keySet()) {
            sb.append(type).append(",").append(data.get(type));
            count--;
            if (count > 0) {
                sb.append(",");
            }
        }
        return sb.toString();
    }

    public static Map<Integer, Integer> convertIntListToMap(List<Integer> list) {
        Map<Integer, Integer> result = new HashMap<Integer, Integer>();
        if (list != null) {
            int size = list.size();
            for (int i = 0; i < size; i = i + 2) {
                result.put(list.get(i), list.get(i + 1));
            }
        }
        return result;
    }

    public static List<Integer> convertMapToIntList(Map<Integer, Integer> list) {
        List<Integer> result = new ArrayList<Integer>();
        if (list != null) {
            for (Entry<Integer, Integer> entry : list.entrySet()) {
                result.add(entry.getKey());
                result.add(entry.getValue());
            }
        }
        return result;
    }

    private static Class getClass(Type type, int i) {
        if (type instanceof ParameterizedType) { // 处理泛型类型
            return getGenericClass((ParameterizedType) type, i);
        } else if (type instanceof TypeVariable) {
            return (Class) getClass(((TypeVariable) type).getBounds()[0], 0); // 处理泛型擦拭对象
        } else {// class本身也是type，强制转型
            return (Class) type;
        }
    }

    private static Class getGenericClass(ParameterizedType parameterizedType, int i) {
        Object genericClass = parameterizedType.getActualTypeArguments()[i];
        if (genericClass instanceof ParameterizedType) { // 处理多级泛型
            return (Class) ((ParameterizedType) genericClass).getRawType();
        } else if (genericClass instanceof GenericArrayType) { // 处理数组泛型
            return (Class) ((GenericArrayType) genericClass).getGenericComponentType();
        } else if (genericClass instanceof TypeVariable) { // 处理泛型擦拭对象
            return (Class) getClass(((TypeVariable) genericClass).getBounds()[0], 0);
        } else {
            return (Class) genericClass;
        }
    }

    public static <T> T convert(Class<T> type, String value) {
        Object ret = null;
        if (type == String.class) {
            ret = value;
        } else if (type == byte.class || type == Byte.class) {
            ret = Byte.parseByte(value);
        } else if (type == int.class || type == Integer.class) {
            ret = Integer.parseInt(value);
        } else if (type == long.class || type == Long.class) {
            ret = Long.parseLong(value);
        } else if (type == boolean.class || type == Boolean.class) {
            ret = Boolean.parseBoolean(value);
        } else if (type == boolean.class || type == Boolean.class) {
            ret = Boolean.parseBoolean(value);
        } else if (type == double.class || type == Double.class) {
            ret = Double.parseDouble(value);
        } else if (type == float.class || type == Float.class) {
            ret = Float.parseFloat(value);
        } else if (type.isEnum()) {
            Class t = type;
            ret = Enum.valueOf(t, value);
        } else if (type == Byte.class) {
            ret = Byte.parseByte(value);
        } else if (type.isArray()) {
            String[] tokens = value.split(";");
            ret = Array.newInstance(type.getComponentType(), tokens.length);
            for (int i = 0; i < tokens.length; i++) {
                Array.set(ret, i, convert(type.getComponentType(), tokens[i]));
            }
        }
        return (T) ret;
    }

    public static List<TypeCount> convertStringToTypeCount(String data) {
        List<TypeCount> result = new ArrayList<TypeCount>();
        String[] all = data.split(";");
        for (String sg : all) {
            String[] s = sg.split(",");
            TypeCount tc = new TypeCount();
            tc.type = Integer.parseInt(s[0]);
            tc.count = Integer.parseInt(s[1]);
            result.add(tc);
        }
        return result;
    }

    public static void saveMessageBase(MessageBase message, String filePath) {
        try {
            FileOutputStream fos = new FileOutputStream(filePath);
            byte[] bytes = MyMessagePack.getInstance().write(message);
            BASE64Encoder encoder = new BASE64Encoder();
            fos.write(encoder.encode(bytes).getBytes());
            fos.flush();
            fos.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T getMessageBase(String filePath, Class<? extends MessageBase> clazz) {
        try {
            FileInputStream fos = new FileInputStream(filePath);
            String str = IOUtil.toString(fos);
            BASE64Decoder decoder = new BASE64Decoder();
            byte[] bytes = decoder.decodeBuffer(str);
            T message = (T) MyMessagePack.getInstance().read(bytes, clazz);
            fos.close();
            return message;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static byte[] gzip(byte[] data) throws IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        GZIPOutputStream gos = new GZIPOutputStream(baos);

        int count;
        byte buf[] = new byte[512];
        while ((count = bais.read(buf, 0, 512)) != -1) {
            gos.write(buf, 0, count);
        }
        gos.finish();
        gos.flush();
        gos.close();
        byte[] ret = baos.toByteArray();
        baos.close();
        bais.close();
        return ret;
    }

    public static byte[] ungzip(byte[] data) throws IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        GZIPInputStream gis = new GZIPInputStream(bais);

        int count;
        byte buf[] = new byte[512];
        while ((count = gis.read(buf, 0, 512)) != -1) {
            baos.write(buf, 0, count);
        }

        gis.close();
        data = baos.toByteArray();
        baos.flush();
        baos.close();
        bais.close();
        return data;
    }

    public static ArrayList<Class> getClasses(String pckgname, boolean includeInternal) throws Exception {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(true);
        ArrayList<Class> classes = new ArrayList<Class>();
        scanner.addIncludeFilter(new AssignableTypeFilter(MessageBase.class));
        Set<BeanDefinition> beans = scanner.findCandidateComponents(pckgname);
        for (BeanDefinition beanDef : beans) {
            String className = beanDef.getBeanClassName();
            Class clazz = Class.forName(className, true, Thread.currentThread().getContextClassLoader());
            MessageAction methodAction = (MessageAction) clazz.getAnnotation(MessageAction.class);
            if (MessageBase.class.isAssignableFrom(clazz) && (methodAction == null || !methodAction.internal())) {
                classes.add(clazz);
            }
        }

        return classes;
    }

    public static Map<Integer, Integer> add(Map<Integer, Integer> map1, Map<Integer, Integer> map2) {
        Map<Integer, Integer> ret = new HashMap<Integer, Integer>();
        if (map1 != null) {
            ret.putAll(map1);
        }
        if (map2 != null) {
            for (Integer key : map2.keySet()) {
                Integer value = map2.get(key);
                if (ret.containsKey(key)) {
                    value += ret.get(key);
                }
                ret.put(key, value);
            }
        }
        return ret;
    }

    public static <T> void randomSort(List<T> list) {
        for (int i = 0; i < list.size(); i++) {
            T item1 = list.get(i);
            int index = (int) (list.size() * Math.random());
            T item2 = list.get(index);
            list.set(i, item2);
            list.set(index, item1);
        }
    }

    public static <C, R, V> String tableToStr(Map<C, Map<R, V>> map) {
        StringBuilder sb = new StringBuilder();
        for (Entry<C, Map<R, V>> ent : map.entrySet()) {
            for (Entry<R, V> ent1 : ent.getValue().entrySet()) {
                sb.append(ent.getKey() + "," + ent1.getKey() + "," + ent1.getValue() + ";");
            }
        }
        return sb.toString();
    }

    public static Map<Integer, Map<Integer, Integer>> strToTable(String str) {
        Map<Integer, Map<Integer, Integer>> map = Maps.newHashMap();
        if (Strings.isNullOrEmpty(str))
            return map;
        List<String> segs = Splitter.on(';').splitToList(str);
        for (String seg : segs) {
            if (Strings.isNullOrEmpty(seg))
                continue;
            List<String> lists = Splitter.on(',').splitToList(seg);
            Assertion.isTrue(lists.size() % 3 == 0, "Map data fromat error");
            int k1 = Integer.parseInt(lists.get(0));
            int k2 = Integer.parseInt(lists.get(1));
            int v = Integer.parseInt(lists.get(2));

            Map<Integer, Integer> m = map.get(k1);
            if (m == null) {
                m = Maps.newHashMap();
                map.put(k1, m);
            }

            if (m.containsKey(k2)) {
                m.put(k2, m.get(k2) + v);
            } else {
                m.put(k2, v);
            }
        }

        return map;
    }

    public static String setFirstCharToUpperCase(String str) {
        return str.replaceFirst(str.substring(0, 1), str.substring(0, 1).toUpperCase());
    }
}
