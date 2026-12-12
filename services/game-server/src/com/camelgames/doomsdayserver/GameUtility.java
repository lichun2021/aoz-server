package com.camelgames.doomsdayserver;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.utils.Triple;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.BouncyCastleAES;
import com.camelgames.tools.JdkAES;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.ServerUtility;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.io.IOUtil;
import org.apache.commons.lang.StringUtils;
import org.msgpack.type.ArrayValue;
import org.msgpack.type.MapValue;
import org.msgpack.type.Value;
import org.reflections.Reflections;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class GameUtility extends ServerUtility {

    static BouncyCastleAES bouncyCastleAES = new BouncyCastleAES();
    static JdkAES jdkAES = new JdkAES();
    private static final Pattern PINT = Pattern.compile("-?\\d+");
    private static long serverOpenTime = 0;
    // null 和 null 不相等
    public static boolean equalsLong(Long l1, Long l2) {
        if (l1 != null) {
            return l1.equals(l2);
        } else if (l2 != null) {
            return l2.equals(l1);
        } else {
            return false;
        }
    }
    
    public static boolean equalsInteger(Integer i1, Integer i2) {
        if (i1 != null) {
            return i1.equals(i2);
        } else if (i2 != null) {
            return i2.equals(i1);
        } else {
            return false;
        }
    }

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
    
    public static Map<Integer, Integer> convertStringToIntTreeMap(String str) {
        return convertStringToIntTreeMap(str, ";", ",");
    }
    
    // k-v均为单值
    public static Map<Integer, Integer> convertStringToIntTreeMap(String str, String split1, String split2) {
        Map<Integer, Integer> map = Maps.newTreeMap();
        if (StringUtils.isBlank(str)) {
            return map;
        }
        String[] subStr = str.split(split1);
        for (String s : subStr) {
            if (StringUtils.isBlank(s)) {
                continue;
            }
            String[] n = s.split(split2);
            map.put(Integer.valueOf(n[0]), Integer.valueOf(n[1]));
        }
        return map;
    }
    
    public static Map<Integer, Integer> convertStringToIntMap(String str) {
        return convertStringToIntMap(str, ";", ",");
    }
    
    // k-v均为单值
    public static Map<Integer, Integer> convertStringToIntMap(String str, String split1, String split2) {
        Map<Integer, Integer> map = Maps.newHashMap();
        if (StringUtils.isBlank(str)) {
            return map;
        }
        String[] subStr = str.split(split1);
        for (String s : subStr) {
            if (StringUtils.isBlank(s)) {
                continue;
            }
            String[] n = s.split(split2);
            map.put(Integer.valueOf(n[0]), Integer.valueOf(n[1]));
        }
        return map;
    }

    /**
     * convert String to Set-String. Default split by ",".
     * 
     * @param str
     * @return
     */
    public static Set<String> convertStringToStringSet(String str) {
        return convertStringToStringSet(str, ",");
    }
    
    public static Set<String> convertStringToStringSet(String str, String regex) {
        Set<String> ret = Sets.newHashSet();
        if (StringUtils.isBlank(str)) {
            return ret;
        }
        Collections.addAll(ret, str.split(regex));
        return ret;
    }
    
    public static <T extends Number> Set<T> convertStringToSet(String ids, Class<T> type) {
        HashSet<T> set = Sets.newHashSet();
        if (StringUtils.isEmpty(ids)) {
            return set;
        }
        String[] arr = ids.split(",");
        for (String s : arr) {
            set.add(GameUtility.convert(type, s));
        }
        return set;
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

    public static List<String> convertStringToListString(String ids) {
        List<String> ret = Lists.newArrayList();
        if (ids != null && !StringUtils.isEmpty(ids)) {
            String[] array = ids.split(",");
            for (String str : array) {
                ret.add(str);
            }
        }
        return ret;
    }

    /**
     * 将字符串按照指定的分隔符分割为Number类型的List
     * @param ids
     * @param delimiter
     * @param type
     * @param <T>
     * @return
     */
    public static <T extends Number> List<T> convertStringToListByDelimiter(String ids, String delimiter, Class<T> type) {
        List<T> ret = Lists.newArrayList();
        if (ids != null && !StringUtils.isEmpty(ids)) {
            String[] array = ids.split(delimiter);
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

    public static String convertIntMapToStr(Map<Integer, Integer> map) {
        if (map == null) {
            return "";
        }
        List<Integer> list = new ArrayList<Integer>();
        for (Integer key : map.keySet()) {
            list.add(key);
            list.add(map.get(key));
        }
        return StringUtils.join(list, ",");

    }
    
    public static String convertLongMapToStr(Map<Long, Long> map) {
        if (map == null) {
            return "";
        }
        List<Long> list = new ArrayList<Long>();
        for (Long key : map.keySet()) {
            list.add(key);
            list.add(map.get(key));
        }
        return StringUtils.join(list, ",");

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
    
    public static HashMap<Long, Long> convertListStringToLongMap(String idStr) {
        List<Long> longList = ServerUtility.splitAsLongList(idStr, ",");
        HashMap<Long, Long> retMap = new HashMap<Long, Long>();
        for (int i = 0; i < longList.size(); i = i + 2) {
            if (retMap.containsKey(longList.get(i))) {
                continue;
            } else {
                retMap.put(longList.get(i), longList.get(i + 1));
            }
        }
        return retMap;
    }
    
    public static HashMap<Long, Long> convertListLongToLongMap(List<Long> longList) {
        HashMap<Long, Long> retMap = new HashMap<Long, Long>();
        for (int i = 0; i < longList.size(); i = i + 2) {
            if (retMap.containsKey(longList.get(i))) {
                continue;
            } else {
                retMap.put(longList.get(i), longList.get(i + 1));
            }
        }
        return retMap;
    }

    public static TreeMap<Integer, Integer> convertListStringToTreeMap(String idStr) {
        List<Integer> intList = ServerUtility.splitAsIntegerList(idStr, ",");
        TreeMap<Integer, Integer> retMap = new TreeMap<Integer, Integer>();
        for (int i = 0; i < intList.size(); i = i + 2) {
            if (retMap.containsKey(intList.get(i))) {
                continue;
            } else {
                retMap.put(intList.get(i), intList.get(i + 1));
            }
        }
        return retMap;
    }

    public static Map<Integer, Long> convertStringToIntLongMap(String str) {
        List<String> retList = convertStringToListString(str);
        Map<Integer, Long> retMap = new HashMap<>();
        for (int i = 0; i < retList.size(); i = i + 2) {
            Integer k = Integer.parseInt(retList.get(i));
            if (retMap.containsKey(k)) {
                continue;
            } else {
                retMap.put(k, Long.parseLong(retList.get(i + 1)));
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

    public static List<String> getSubDir(String patternLibRoot) {
        File file1 = new File(patternLibRoot);
        if (!file1.isDirectory()) {
            throw new RuntimeException("no root dir:" + patternLibRoot);
        }

        LinkedList<File> processDir = new LinkedList<File>();
        processDir.add(file1);

        List<String> retList = new ArrayList<String>();
        while (processDir.size() > 0) {
            File dirFile = processDir.pop();
            File[] allFiles = dirFile.listFiles();
            for (File subFile : allFiles) {
                if (subFile.isDirectory()) {
                    retList.add(subFile.getAbsolutePath());
                    processDir.add(subFile);
                }
            }
        }
        return retList;
    }

    public static List<File> getFilesByType(String rootPath, String includePattern) {
        File file1 = new File(rootPath);
        if (!file1.isDirectory()) {
            throw new RuntimeException("no root dir:" + rootPath);
        }
        LinkedList<File> processDir = new LinkedList<File>();
        processDir.add(file1);

        List<File> retList = new ArrayList<File>();
        final Pattern filePattern = Pattern.compile(includePattern);
        while (processDir.size() > 0) {
            File dirFile = processDir.pop();
            File[] allFiles = dirFile.listFiles(new FileFilter() {

                @Override
                public boolean accept(File pathname) {
                    if (pathname.isDirectory()) {
                        return true;
                    } else {
                        Matcher mat = filePattern.matcher(pathname.getAbsolutePath());
                        return mat.find();
                    }
                }
            });

            if (allFiles == null) {
                continue;
            }
            for (File subFile : allFiles) {
                if (subFile.isDirectory()) {
                    processDir.add(subFile);
                } else {
                    retList.add(subFile);
                }
            }
        }
        return retList;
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

    public static Map<Integer, Double> convertStringListToMap(List<String> list) {
        Map<Integer, Double> result = new HashMap<>();
        if (list != null) {
            int size = list.size();
            for (int i = 0; i < size; i = i + 2) {
                result.put(Integer.valueOf(list.get(i)), Double.valueOf(list.get(i + 1)));
            }
        }
        return result;
    }


    public static List<String> convertMapToStringList(Map<? extends Number, ? extends Number> list) {
        List<String> result = new ArrayList<>();
        if (list != null) {
            for (Entry<? extends Number, ? extends Number> entry : list.entrySet()) {
                result.add(entry.getKey().toString());
                result.add(entry.getValue().toString());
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
    
    public static List<Integer> convertIntLongMapToIntList(Map<Integer, Long> list) {
        List<Integer> result = new ArrayList<Integer>();
        if (list != null) {
            for (Entry<Integer, Long> entry : list.entrySet()) {
                result.add(entry.getKey());
                result.add((int) (Math.min(ConstantConfig.resourceLimit, entry.getValue())));
            }
        }
        return result;
    }
    
    public static List<Long> convertMapToLongList(Map<Long, Long> list) {
        List<Long> result = new ArrayList<Long>();
        if (list != null) {
            for (Entry<Long, Long> entry : list.entrySet()) {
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
            return getClass(((TypeVariable) type).getBounds()[0], 0); // 处理泛型擦拭对象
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
            return getClass(((TypeVariable) genericClass).getBounds()[0], 0);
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

    public static List<Integer> convertRewardTypeCountList(List<Reward> rewards) {
        List<Integer> ret = new ArrayList<Integer>();
        for (Reward reward : rewards) {
            ret.add(reward.getId());
            ret.add(reward.getCount());
        }
        return ret;
    }

    public static List<Integer> convertRewardTypeLevelList(List<Reward> rewards) {
        if (rewards == null) {
            return null;
        }
        List<Integer> ret = new ArrayList<Integer>();
        for (Reward reward : rewards) {
            ret.add(reward.getId());
            ret.add(reward.getLevel());
        }
        return ret;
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

    public static Map<Integer, Integer> getAndClearSoldiersByType(Map<Integer, Integer> soldiers, GlobalType type) {
        Map<Integer, Integer> ret = new HashMap<Integer, Integer>();
        for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
            int gid = entry.getKey();
            int count = entry.getValue();
            if (type.id() == gid) {
                ret.put(gid, count);
            }
        }
        for (Entry<Integer, Integer> entry : ret.entrySet()) {
            soldiers.remove(entry.getKey());
        }
        return ret;
    }

    public static byte[] gzip(byte[] data) throws IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        GZIPOutputStream gos = new GZIPOutputStream(baos);

        int count;
        byte[] buf = new byte[512];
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
        byte[] buf = new byte[512];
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

    @Deprecated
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

    public static List<Class> getMessageBaseClasses(String packageName) throws Exception {
        ArrayList<Class> classes = new ArrayList<Class>();
        Reflections reflections = new Reflections(packageName);

        for (Class<? extends MessageBase> messageClass : reflections.getSubTypesOf(MessageBase.class)) {
            if (GameUtility.isSpringComponent(messageClass) && GameUtility.isInPackage(messageClass.getName(), packageName)) {
                MessageAction methodAction = messageClass.getAnnotation(MessageAction.class);
                if ((methodAction == null || !methodAction.internal())) {
                    classes.add(messageClass);
                }
            }
        }
        return classes;
    }

    /**
     * 和Spring 2.5的
     * ClassPathScanningCandidateComponentProvider.findCandidateComponents对应的函数
     * 判断一个函数是否属于 candidateComponent
     * 
     * @param clazz
     * @return
     */
    public static boolean isSpringComponent(Class<?> clazz) {
        if (Modifier.isAbstract(clazz.getModifiers()) || Modifier.isInterface(clazz.getModifiers())) { //abstract和interface 不返回
            return false;
        }
        //关联并且非static 类不返回
        return clazz.getEnclosingClass() == null || Modifier.isStatic(clazz.getModifiers());
    }

    public static boolean isInPackage(String className, String packageName) {
        return className.startsWith(packageName + ".");
    }

    /**
     * 合并并返回一个新的map
     */
    public static Map<Integer, Integer> merge(Map<Integer, Integer> map1, Map<Integer, Integer> map2) {
        Map<Integer, Integer> total = Maps.newHashMap();
        if (map1 != null) {
            map1.forEach((k, v) -> {
                total.merge(k, v, Integer::sum);
            });
        }
        if (map2 != null) {
            map2.forEach((k, v) -> {
                total.merge(k, v, Integer::sum);
            });
        }
        return total;
    }

    /**
     * 合并Map<Integer, Integer>转成的List, 相应的value相加
     * @param list1
     * @param list2
     * @return
     */
    public static List<Integer> add(List<Integer> list1, List<Integer> list2) {
        return convertMapToIntList(merge(convertIntListToMap(list1), convertIntListToMap(list2)));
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

    public static Map<Integer, Integer> dec(Map<Integer, Integer> map1, Map<Integer, Integer> map2) {
        Map<Integer, Integer> map3 = new HashMap<Integer, Integer>();
        if (map2 != null) {
            for (Integer key : map2.keySet()) {
                Integer value = map2.get(key);
                map3.put(key, -value);
            }
        }
        return add(map1, map3);
    }

    public static Map<Integer, Integer> decAbs(Map<Integer, Integer> map1, Map<Integer, Integer> map2) {
        Map<Integer, Integer> map3 = new HashMap<Integer, Integer>();
        if (map1 != null) {
            for (Integer key : map1.keySet()) {
            	if(map2 != null && map2.containsKey(key)) {
            		Integer value = map1.get(key) - map2.get(key);
            		if(value > 0) {
            			map3.put(key, value);
            		}
            	}else {
					map3.put(key, map1.get(key));
				}
            }
        }
        return map3;
    }

    public static Map<Integer, Integer> multi(Map<Integer, Integer> map, float rate, boolean needCeil) {
        Map<Integer, Integer> ret = new HashMap<Integer, Integer>();
        if (map != null) {

            for (Integer key : map.keySet()) {
                Integer value = map.get(key);
                if (needCeil) {
                    value = (int) Math.ceil(value * rate);
                } else {
                    value = (int) (value * rate);
                }
                ret.put(key, value);
            }
        }
        return ret;
    }
    public static Map<Integer, Integer> multi(Map<Integer, Integer> map, float rate) {
        return multi(map, rate, false);
    }

    public static void add(Map<Integer, Integer> map, Integer key1, Integer value2) {
        Integer value1 = map.get(key1);
        if (value1 == null) {
            value1 = 0;
        }
        value1 += value2;
        if (value1 != 0) {
            map.put(key1, value1);
        }
    }

    public static void addAnyValue(Map<Integer, Integer> map, Integer key1, Integer value2) {
        Integer value1 = map.get(key1);
        if (value1 == null) {
            value1 = 0;
        }
        value1 += value2;
        if (value1 == 0) {
            map.remove(key1);
        } else {
            map.put(key1, value1);
        }
    }

    public static void addAnyValue(Map<Integer, Integer> map, List<Integer> list) {
        if (list != null) {
            for (int i = 0; i < list.size(); i += 2) {
                addAnyValue(map, list.get(i), list.get(i + 1));
            }
        }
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

    public static int max(Collection<Integer> list) {
        int max = Integer.MIN_VALUE;
        for (int temp : list)
            max = Math.max(temp, max);
        return max;
    }

    public static int min(Collection<Integer> list) {
        int min = Integer.MAX_VALUE;
        for (int temp : list)
            min = Math.min(temp, min);
        return min;
    }

    private static final String EMOJI_RANGE_REGEX = "[\uD83C\uDF00-\uD83D\uDDFF]|[\uD83D\uDE00-\uD83D\uDE4F]|[\uD83D\uDE80-\uD83D\uDEFF]|[\u2600-\u26FF]|[\u2700-\u27BF]";
    private static final Pattern PATTERN = Pattern.compile(EMOJI_RANGE_REGEX);

    /**
     * Finds and removes emojies from @param input
     * 
     * @param input
     *            the input string potentially containing emojis (comes as
     *            unicode stringfied)
     * @return input string with emojis replaced
     */
    public static String eraseEmojis(String input) {
        if (Strings.isNullOrEmpty(input)) {
            return input;
        }
        Matcher matcher = PATTERN.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(sb, "");
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    public static <T> void removeListElements(List<T> a, List<T> b) {
        for (T item : b) {
            a.remove(item);
        }
    }

    public static String decodeStr(String str) {
        String newStr = "";
        try {
            if (!StringUtil.isNullOrTrimEmpty(str))
                newStr = URLDecoder.decode(str, "utf8");
        } catch (Throwable e) {
            LoggerService.error("user decode signature error");
        }
        return newStr;
    }

    public static String encodeStr(String str) {
        String newStr = "";
        try {
            newStr = URLDecoder.decode(URLEncoder.encode(str.replaceAll("%EF%B8%8F", "").replace("%", ""), "utf8"), "utf8");
            newStr = URLEncoder.encode(str, "utf8");
        } catch (Exception e) {
            LoggerService.error("user encode signature error");
        }
        return newStr;
    }

    public static <T> List<T> getRandomListWithExcept(int count, List<T> baseList, List<T> exceptList) {
        if (baseList == null || baseList.size() == 0) {
            return null;
        }
        if (exceptList == null) {
            exceptList = new ArrayList<T>();
        }
        List<T> ret = new ArrayList<T>();
        int randomIndex = MathUtils.randomInt(baseList.size());
        int loopNum = 0;
        int cacheCount = baseList.size();
        while (ret.size() < count && loopNum++ < cacheCount) {
            if (randomIndex >= baseList.size()) {
                randomIndex = randomIndex % baseList.size();
            }
            T findObj = baseList.get(randomIndex);
            if (!exceptList.contains(findObj) && !ret.contains(findObj)) {
                ret.add(findObj);
            }
            randomIndex++;
        }
        return ret;
    }

    public static <K, V extends Comparable<? super V>> LinkedHashMap<K, V> sortByValue(Map<K, V> map) {
        List<Map.Entry<K, V>> list = new LinkedList<Map.Entry<K, V>>(map.entrySet());
        Collections.sort(list, new Comparator<Map.Entry<K, V>>() {
            public int compare(Map.Entry<K, V> o1, Map.Entry<K, V> o2) {
                return (o1.getValue()).compareTo(o2.getValue());
            }
        });

        LinkedHashMap<K, V> result = new LinkedHashMap<K, V>();
        for (Map.Entry<K, V> entry : list) {
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }

    static public String timeFormat(long time) {
        SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = new Date();
        date.setTime(time);
        return timeFormat.format(date);
    }

    public static String filterSql(String sql) {
        return Strings.isNullOrEmpty(sql) ? "" : sql.toLowerCase().replaceAll("'", "").replaceAll(" ", "").replaceAll("--", "").replaceAll("%", "").replaceAll("delete", "").replaceAll("truncate", "")
                .replaceAll("update", "").replaceAll("create", "").replaceAll("drop", "");
    }

    /**
     * 三种情况:# 和 -- 和 -#-
     */
    public static String filterSqlComment(String sql) {
        return Strings.isNullOrEmpty(sql) ? sql : sql.replace("#", "").replace("--", "");
    }

    public static String removeChar(String str) {
        return str.replace("%", "").trim();
    }

    public static String getTextResource(String key) {
        try {
            ResourceBundle resouceBundle = ResourceBundle.getBundle("messages");
            return resouceBundle.getString(key);
        } catch (Exception e) {
            return null;
        }
    }

    public static String transferToValidJson(MessageBase message) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        MyMessagePack.getInstance().write(baos, message);
        byte[] data = baos.toByteArray();
        baos.close();
        Value value = MyMessagePack.getInstance().read(data);
        Map m = (Map) transferToValidJsonValue("/", null, value);
        return JsonUtils.toString(m);
    }

    public static Map transferToValidMessageMap(MessageBase message) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        MyMessagePack.getInstance().write(baos, message);
        byte[] data = baos.toByteArray();
        baos.close();
        Value value = MyMessagePack.getInstance().read(data);
        Map m = (Map) transferToValidJsonValue("/", null, value);
        return m;
    }

    public static Object transferToValidJsonValue(String path, String forbiddenPath, Value value) {
        if (value.isArrayValue()) {
            ArrayValue values = value.asArrayValue();
            List list = new ArrayList();
            for (int i = 0; i < values.size(); ++i) {
                list.add(transferToValidJsonValue(path + "[" + i + "]", forbiddenPath, values.get(i)));
            }
            return list;
        } else if (value.isBooleanValue()) {
            return value.asBooleanValue().getBoolean();
        } else if (value.isFloatValue()) {
            return value.asFloatValue().getDouble();
        } else if (value.isIntegerValue()) {
            return value.asIntegerValue().getLong();
        } else if (value.isMapValue()) {
            Map m = new HashMap();
            MapValue valueMap = value.asMapValue();
            for (Entry<Value, Value> entry : valueMap.entrySet()) {
                String keyName = transferToValidJsonValue(path + "[key]", null, entry.getKey()).toString();
                String valuePath = path + keyName + "/";
                if (!StringUtils.equals(valuePath, forbiddenPath)) {
                    m.put(keyName, transferToValidJsonValue(path + keyName + "/", forbiddenPath, entry.getValue()));
                }
            }
            return m;
        } else if (value.isNilValue()) {
            return null;
        } else if (value.isRawValue()) {
            try {
                return value.asRawValue().getString();
            } catch (Exception e) {
                return value.asRawValue().getByteArray();
            }
        } else {
            throw new RuntimeException("unknown error!");
        }
    }

    static public String getRandomStr(int count) {
        char[] hexArr = new char[] { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '0', 'a', 'b', 'c', 'd', 'e', 'f' };
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(hexArr[randomInt(hexArr.length)]);
        }
        return sb.toString();

    }
    
    
    /**
     * 解析指定格式的配置内容.<br>
     * 字符串格式:intId|...|intId,intValue
     * 
     * @return [intId...]
     */
    public static Set<Integer> parseConfigIdsToIntArr(String str) {
        if (str == null || str.length() == 0) {
            return Sets.newHashSet();
        }
        Set<Integer> res = Sets.newHashSet();
        String[] line = str.split(",");
        if (line.length <= 1) {
            return res;
        }
        String[] tmp = line[0].split(Pattern.quote("|"));
        for (int i = 0; i < tmp.length; i++) {
            res.add(Integer.parseInt(tmp[i]));
        }
        return res;
    }

    /**
     * 解析指定格式的配置内容.<br>
     * 字符串格式:intId|...|intId,intValue
     * 
     * @return intValue
     */
    public static Integer parseConfigValueToIntArr(String str) {
        if (str == null || str.length() == 0) {
            return null;
        }
        String[] ids = str.split(",");
        if (ids.length > 1) {
            return Integer.parseInt(ids[1]);
        }
        return Integer.parseInt(ids[0]);
    }

    public static int getCNDayOfWeek() {
        int dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        if (dayOfWeek == 1) {
            dayOfWeek = 7;
        } else {
            dayOfWeek = dayOfWeek - 1;
        }
        return dayOfWeek;
    }

    public static String getBattleLogPath(long t) {
        return "battle_request/" + new SimpleDateFormat("yyyy-MM-dd").format(new Date(t));
    }

    public static int getKeyInRange(int num, Iterator<Integer> it) {
        int key = 0;
        if (it != null) {
            while (it.hasNext()) {
                key = it.next();
                if (num <= key) {
                    return key;
                }
            }
        }
        return key;
    }

    public static long maxLong(Collection<Long> list) {
        long max = Long.MIN_VALUE;
        for (long temp : list)
            max = Math.max(temp, max);
        return max;
    }

    public static long minLong(Collection<Long> list) {
        long min = Long.MAX_VALUE;
        for (long temp : list)
            min = Math.min(temp, min);
        return min;
    }
    
    public static List<Triple<Integer, Integer, Integer>> parseTriple(String str) {
        if (StringUtils.isEmpty(str)) {
            return Lists.newArrayList();
        }
        List<Triple<Integer, Integer, Integer>> retList = Lists.newArrayList();
        Matcher m = PINT.matcher(str);
        int i = 0;
        Triple<Integer, Integer, Integer> triple = null;
        while (m.find()) {
            if (i % 3 == 0) {
                triple = new Triple<Integer, Integer, Integer>();
                triple.setX(Integer.parseInt(m.group()));
            } else if (i % 3 == 1) {
                triple.setY(Integer.parseInt(m.group()));
            } else {
                triple.setZ(Integer.parseInt(m.group()));
                retList.add(triple);
            }
            i++;
        }
        return retList;
    }

    public static int getDateId(long time) {
        return Integer.parseInt(new SimpleDateFormat("yyyyMMdd").format(new Date(time)).replace("-", ""));
    }
    
    public static HashMap<Integer, Long> parseTypeCountStringToMapIntLong(String str) {
        HashMap<Integer, Long> ret = new HashMap<Integer, Long>();
        if (str != null) {
            String[] items = str.split(",");
            for (int i = 0; i < items.length / 2; i++) {
                Integer type = Integer.parseInt(items[i * 2]);
                Long count = Long.parseLong(items[i * 2 + 1]);
                Long currentCount = ret.get(type);
                if (currentCount != null) {
                    count += currentCount;
                }
                ret.put(type, count);
            }
        }
        return ret;
    }

    public static String parseTypeCountMapToStringIntLong(Map<Integer, Long> data) {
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
    
    public static Map<Integer, Long> addIntLongMap(Map<Integer, Long> map1, Map<Integer, Long> map2) {
        Map<Integer, Long> ret = new HashMap<Integer, Long>();
        if (map1 != null) {
            ret.putAll(map1);
        }
        if (map2 != null) {
            for (Integer key : map2.keySet()) {
                Long value = map2.get(key);
                if (ret.containsKey(key)) {
                    value += ret.get(key);
                }
                ret.put(key, value);
            }
        }
        return ret;
    }
    
    public static Map<Integer, Long> decIntLongMap(Map<Integer, Long> map1, Map<Integer, Long> map2) {
        Map<Integer, Long> map3 = new HashMap<Integer, Long>();
        if (map2 != null) {
            for (Integer key : map2.keySet()) {
                Long value = map2.get(key);
                map3.put(key, -value);
            }
        }
        return addIntLongMap(map1, map3);
    }
    
    public static Map<Integer, Long> multiIntLongMap(Map<Integer, Long> map, float rate) {
        Map<Integer, Long> ret = new HashMap<Integer, Long>();
        if (map != null) {
            for (Integer key : map.keySet()) {
                Long value = map.get(key);
                value = (long) (value * rate);
                ret.put(key, value);
            }
        }
        return ret;
    }

    public static List<Integer> convertTitanBattleInfoToList(Map<Integer, List<Integer>> titanBattleInfo) {
        List<Integer> list = new ArrayList<>();
        if (titanBattleInfo != null && titanBattleInfo.size() > 0) {
            for (Entry<Integer, List<Integer>> entry : titanBattleInfo.entrySet()) {
                list.add(entry.getKey());
                list.addAll(entry.getValue());
                list.add(-100);
            }
            list = list.subList(0, list.size() - 1);
        }
        return list;
    }

    public static String transferServerIdStrByDataServerId(int serverId) {
        return String.format("#%d", serverId);
    }

    public static int transferServerIdByDataServerId(int serverId) {
        return 0;
    }

    public static Map<Integer, List<Integer>> convertListToTitanBattleInfo(List<Integer> list) {
        Map<Integer, List<Integer>> result = new TreeMap<>();
        if (list.size() > 0) {
            List<Integer> spellInfo = null;
            for (int v : list) {
                if (v == -100) {
                    spellInfo = null;
                } else if (spellInfo == null) {
                    spellInfo = new ArrayList<>();
                    result.put(v, spellInfo);
                } else {
                    spellInfo.add(v);
                }
            }
        }
        return result;
    }
    
    public static long getServerOpenTime() {
    	JdbcDBTool activityDBTool = GameStorageManager.getInstance().getActivityDBTool();
    	String sql = "select open_time from server_loop_open_time where server_id=?";
        activityDBTool.getJdbcTemplate().query(sql, new Object[] { ConstantConfig.server_id }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    serverOpenTime = rs.getLong("open_time");
                }
                return null;
            }
        });
        
        return serverOpenTime;
    }

    public static Set<Integer> computeSetSubtraction(Set<Integer> a, Set<Integer> b) {
        Set<Integer> commonElements = new HashSet<>();
        for (Integer element : a) {
            if (!b.contains(element)) {
                commonElements.add(element);
            }
        }
        return commonElements;
    }

}
