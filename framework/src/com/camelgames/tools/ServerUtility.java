package com.camelgames.tools;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Array;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import org.apache.commons.io.IOUtil;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.msgpack.util.json.JSONUnpacker;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AssignableTypeFilter;

import com.camelgames.Constants;
import com.camelgames.IdEnum;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

import net.sf.json.JSONArray;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

@SuppressWarnings("restriction")
public class ServerUtility {

    public static final int DailyTime = 24 * 60 * 60; // After 24 hours, refresh
                                                      // daily tasks
    public static Random random = new Random(System.currentTimeMillis());

    // safe parsers from JSON
    public static String getString(Map jo, String key, String defualtValue) {
        return jo.containsKey(key) ? (String) jo.get(key) : defualtValue;
    }

    public static int getInt(Map jo, String key, int defaultValue) {
        try {
            return jo.containsKey(key) ? Integer.parseInt(String.valueOf(jo.get(key))) : defaultValue;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static int getInt(Map jo, String key) {
        return getInt(jo, key, 0);
    }

    public static float getFloat(Map jo, String key, float defaultValue) {
        try {
            return jo.containsKey(key) ? Float.parseFloat(String.valueOf(jo.get(key))) : defaultValue;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static float getFloat(Map jo, String key) {
        return getFloat(jo, key, 0f);
    }

    public static long getLong(Map jo, String key, long defaultValue) {
        try {
            return jo.containsKey(key) ? Long.parseLong(String.valueOf(jo.get(key))) : defaultValue;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static long getLong(Map jo, String key) {
        return getLong(jo, key, 0L);
    }

    public static double getDouble(Map jo, String key, double defaultValue) {
        try {
            return jo.containsKey(key) ? Double.parseDouble(String.valueOf(jo.get(key))) : defaultValue;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(Map jo, String key, boolean defaultValue) {
        try {
            return jo.containsKey(key) ? Boolean.parseBoolean(String.valueOf(jo.get(key))) : defaultValue;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(Map jo, String key) {
        return getBoolean(jo, key, false);
    }

    public static int nextRandomInt() {
        return random.nextInt();
    }

    public static float nextRandomFloat() {
        return random.nextFloat();
    }

    public static int randomInt(final int min, final int max) {
        return (int) (random.nextFloat() * (max - min)) + min;
    }

    public static int randomInt(int max) {
        return randomInt(0, max);
    }

    public static String convertStreamToString(InputStream is) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();
        String line = null;
        while ((line = reader.readLine()) != null) {
            sb.append(line + "\n");
        }

        return sb.toString();
    }

    public static byte[] convertStreamToByteArray(InputStream is) throws IOException {
        byte[] byteArray = new byte[1024];
        int pos = 0;
        int i = 0;
        byte[] buf = new byte[16];
        while ((i = is.read(buf)) != -1) {
            for (int j = 0; j < i; j++) {
                byteArray[pos++] = buf[j];
                if (pos == byteArray.length) {
                    byteArray = Arrays.copyOf(byteArray, byteArray.length + 1024);
                }
            }
        }
        return ArrayUtils.subarray(byteArray, 0, pos);
    }

    public static boolean isSuccess(Map result) {
        return (Boolean) (result.containsKey(Constants.success) ? result.get(Constants.success) : false);
    }

    public static <T> void saveArray(T[] items, String name, Map jo) {

        if (items != null) {
            List ja = new ArrayList();
            int i = 0;
            for (T item : items) {
                ja.add(i++, item);
            }
            jo.put(name, ja);
        }

    }

    public static <T> void saveCollection(Collection<T> items, String name, Map jo) {

        if (items != null && items.size() > 0) {
            List ja = collectionToJA(items);
            jo.put(name, ja);
        }

    }

    public static <T> JSONArray collectionToJA(Collection<T> items) {
        try {
            JSONArray ja = new JSONArray();
            int i = 0;
            for (T item : items) {
                ja.add(i++, item);
            }

            return ja;
        } catch (JSONException e) {
            return null;
        }
    }

    public static void loadIntCollection(Collection<Integer> items, String name, Map jo) {
        items.clear();
        if (jo.containsKey(name)) {
            try {
                List ja = (List) jo.get(name);
                int count = ja.size();
                for (int i = 0; i < count; i++) {
                    items.add(Integer.parseInt(String.valueOf(ja.get(i))));
                }
            } catch (JSONException e) {
            }
        }
    }

    public static Integer[] loadIntArray(String name, Map jo) {
        return loadIntArray((List) jo.get(name));
    }

    public static Integer[] loadIntArray(Map jo, String name) {
        try {
            return loadIntArray((List) jo.get(name));
        } catch (Exception e) {
            return new Integer[0];
        }
    }

    public static int[] loadInts(List ja) {
        return ArrayUtils.toPrimitive(loadIntArray(ja));
    }

    public static Integer[] loadIntArray(List ja) {
        if (ja == null) {
            return new Integer[0];
        }
        int count = ja.size();
        Integer[] items = new Integer[count];
        for (int i = 0; i < count; i++) {
            items[i] = Integer.parseInt(String.valueOf(ja.get(i)));
        }
        return items;
    }

    public static float[] loadFloatArray(Map jo, String name) {
        return loadFloatArray((List) jo.get(name));
    }

    public static float[] loadFloatArray(List ja) {
        if (ja == null) {
            return new float[0];
        }
        int count = ja.size();
        float[] items = new float[count];
        for (int i = 0; i < count; i++) {
            items[i] = Float.parseFloat(String.valueOf(ja.get(i)));
        }
        return items;
    }

    public static Long[] loadLongArray(String name, Map jo) {
        return loadLongArray((List) jo.get(name));
    }

    public static Long[] loadLongArray(List ja) {
        if (ja == null) {
            return new Long[0];
        }
        int count = ja.size();
        Long[] items = new Long[count];
        for (int i = 0; i < count; i++) {
            items[i] = Long.parseLong(String.valueOf(ja.get(i)));
        }
        return items;
    }

    public static void loadLongCollection(Collection<Long> items, String name, Map jo) throws JSONException {
        items.clear();
        if (jo.containsKey(name)) {
            List ja = (List) jo.get(name);
            int count = ja.size();
            for (int i = 0; i < count; i++) {
                items.add(Long.parseLong(String.valueOf(ja.get(i))));
            }
        }
    }

    public static void loadStringCollection(Collection<String> items, String name, Map jo) throws JSONException {
        items.clear();
        if (jo.containsKey(name)) {
            List ja = (List) jo.get(name);
            int count = ja.size();
            for (int i = 0; i < count; i++) {
                items.add((String) ja.get(i));
            }
        }
    }

    // return start time of miltime
    public static long getStartTime(long time) {
        Calendar endCal = Calendar.getInstance();
        endCal.setTimeInMillis(time);
        endCal.set(Calendar.HOUR_OF_DAY, 0);
        endCal.set(Calendar.MINUTE, 0);
        endCal.set(Calendar.SECOND, 0);
        return endCal.getTimeInMillis() / 1000L * 1000L;
    }

    public static int getDateDiff(long from, long to) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(from);
        int fromYear = cal.get(Calendar.YEAR);
        int fromDate = cal.get(Calendar.DAY_OF_YEAR);
        cal.set(Calendar.MONTH, 11);
        cal.set(Calendar.DAY_OF_MONTH, 31);
        int fromMaxDayOfYear = cal.get(Calendar.DAY_OF_YEAR);

        cal.setTimeInMillis(to);
        int toYear = cal.get(Calendar.YEAR);
        int toDate = cal.get(Calendar.DAY_OF_YEAR);
        cal.set(Calendar.MONTH, 11);
        cal.set(Calendar.DAY_OF_MONTH, 31);
        int toMaxDayOfYear = cal.get(Calendar.DAY_OF_YEAR);
        if (toYear == fromYear) {
            return toDate - fromDate;
        } else if (toYear > fromYear) {
            return (fromMaxDayOfYear + toDate) - fromDate;
        } else {
            return toDate - toMaxDayOfYear - fromDate;
        }
    }

    public static long getNowTime(long sampleTime) {
        Calendar sample = Calendar.getInstance();
        sample.setTimeInMillis(sampleTime);
        Calendar now = Calendar.getInstance();
        now.set(Calendar.HOUR_OF_DAY, sample.get(Calendar.HOUR_OF_DAY));
        now.set(Calendar.MINUTE, sample.get(Calendar.MINUTE));
        now.set(Calendar.SECOND, sample.get(Calendar.SECOND));
        return now.getTimeInMillis();
    }

    // Date helper methods
    public static int getHourDiff(Date from, Date to) {
        Calendar fromC = Calendar.getInstance();
        fromC.setTime(from);
        Calendar toC = Calendar.getInstance();
        toC.setTime(to);
        int diff = (int) Math.abs(from.getTime() / (60 * 60 * 1000) - to.getTime() / (60 * 60 * 1000));
        return diff;
    }

    public static boolean isSameDate(long from, long to) {
        if (Math.abs(from - to) > 24L * 1000 * 3600) {
            return false;
        }
        // long millInDay = 24 * 1000 * 60 * 60;
        // return from / millInDay == to / millInDay;
        return getDateDiff(from, to) == 0;
    }

    public static boolean isIntTimeSameDate(int from, int to) {
        return getDateDiff(from * 1000L, to * 1000L) == 0;
    }

    public static int getHoursToTime(long previousTime, long toTime) {
        return (int) ((toTime - previousTime) / (1000 * 60 * 60));
    }

    public static Integer[] removeAll(Integer[] items, int remove) {
        LinkedList<Integer> list = new LinkedList<Integer>();
        for (Integer item : items) {
            if (item != remove) {
                list.add(item);
            }
        }

        if (list.isEmpty()) {
            return null;
        } else {
            Integer[] result = new Integer[list.size()];
            list.toArray(result);
            return result;
        }
    }

    public static boolean allDifferent(Integer[] items) {
        HashSet<Integer> set = new HashSet<Integer>();
        for (Integer item : items) {
            set.add(item);
        }

        return set.size() == items.length;
    }

    public static Integer[] intersection(Integer[] itemsA, Integer[] itemsB) {
        if (itemsA == null || itemsB == null) {
            return null;
        }

        LinkedList<Integer> listA = new LinkedList<Integer>();
        for (Integer item : itemsA) {
            listA.add(item);
        }

        ArrayList<Integer> intersects = new ArrayList<Integer>();
        for (Integer item : itemsB) {
            if (listA.contains(item)) {
                intersects.add(item);
                listA.remove(item);
            }
        }

        if (intersects.isEmpty()) {
            return null;
        } else {
            Integer[] result = new Integer[intersects.size()];
            intersects.toArray(result);
            return result;
        }
    }

    public static boolean itemsEqual(Integer[] itemsA, Integer[] itemsB) {
        HashMap<Integer, Integer> mapA = buildMap(itemsA);
        HashMap<Integer, Integer> mapB = buildMap(itemsB);
        if (mapB.size() != mapA.size()) {
            return false;
        }
        for (Entry<Integer, Integer> entry : mapB.entrySet()) {
            if (!entry.getValue().equals(mapA.get(entry.getKey()))) {
                return false;
            }
        }

        return true;
    }

    public static boolean itemsEqual(Long[] itemsA, Long[] itemsB) {
        HashMap<Long, Long> mapA = buildMap(itemsA);
        HashMap<Long, Long> mapB = buildMap(itemsB);
        if (mapB.size() != mapA.size()) {
            return false;
        }
        for (Entry<Long, Long> entry : mapB.entrySet()) {
            if (!entry.getValue().equals(mapA.get(entry.getKey()))) {
                return false;
            }
        }

        return true;
    }

    private static HashMap<Integer, Integer> buildMap(Integer[] items) {
        HashMap<Integer, Integer> map = new HashMap<Integer, Integer>();
        for (Integer item : items) {
            if (item > 0) {
                int previousCount = 0;
                if (map.containsKey(item)) {
                    previousCount = map.get(item);
                }

                map.put(item, previousCount + 1);
            }
        }

        return map;
    }

    private static HashMap<Long, Long> buildMap(Long[] items) {
        HashMap<Long, Long> map = new HashMap<Long, Long>();
        for (Long item : items) {
            if (item > 0) {
                long previousCount = 0;
                if (map.containsKey(item)) {
                    previousCount = map.get(item);
                }

                map.put(item, previousCount + 1);
            }
        }

        return map;
    }

    public static String compress(String str) {
        if (str == null || str.length() == 0) {
            return str;
        }
        try {
            BASE64Encoder encoder = new BASE64Encoder();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            GZIPOutputStream gzip = new GZIPOutputStream(out);
            byte[] bytes = str.getBytes();
            gzip.write(bytes);
            gzip.close();
            bytes = out.toByteArray();

            return encoder.encode(bytes);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String decompress(String str) throws IOException {

        BASE64Decoder decoder = new BASE64Decoder();
        byte[] bytes = decoder.decodeBuffer(str);
        ByteArrayInputStream in = new ByteArrayInputStream(bytes);
        GZIPInputStream gunzip = new GZIPInputStream(in);

        byte[] buffer = new byte[10240];
        int n;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        while ((n = gunzip.read(buffer)) >= 0) {
            out.write(buffer, 0, n);
        }

        return out.toString();
    }

    public static boolean checkPasswordValidChar(String str) {
        String regex = "^[a-zA-Z0-9]+$";
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(str);
        return m.find();
    }

    public static boolean hasInvalidChar(String str) {
        String regex = "[&\\(\\)\\+%\\-/\\\\ <>\"]";
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(str);
        return m.find();
    }

    public static String call(String host, String url) {
        return call(host, url, null);
    }

    public static String call(String host) {
        return call(host, "", null);
    }

    public static byte[] binaryCall(String host, String url, byte[] data) {
        HttpURLConnection conn = null;
        String request = "http://" + host + url;
        try {
            conn = (HttpURLConnection) (new URL(request)).openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);
            conn.setDoInput(true);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-type", "text/plain;charset=UTF-8");
            conn.setRequestMethod("POST");
            conn.connect();
            OutputStream outputStream = conn.getOutputStream();
            if (data != null) {
                outputStream.write(data);
            }
            outputStream.flush();
            outputStream.close();

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                byte[] response = IOUtil.toByteArray(conn.getInputStream());
                return response;
            } else {
                LoggerService.debug("http call failed, url {}, code {}", request, responseCode);
            }

        } catch (Exception e) {
            e.printStackTrace();
            LoggerService.debug("http call failed, url {}, message  {}", request, e.getMessage());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        return null;

    }

    public static String callApiWithProtocol(String protocol, String url, byte[] data, int timeout) {
        HttpURLConnection conn = null;
        String request = protocol + "://" + url;
        int maxTimeout = 15000;
        if (maxTimeout < timeout || timeout == 0) {
            timeout = maxTimeout;
        }
        try {
            conn = (HttpURLConnection) (new URL(request)).openConnection();
            conn.setConnectTimeout(timeout);
            conn.setReadTimeout(timeout);
            conn.setDoInput(true);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-type", "application/json");
            conn.setRequestMethod("POST");
            conn.connect();
            OutputStream outputStream = conn.getOutputStream();
            if (data != null) {
                outputStream.write(data);
            }
            outputStream.flush();
            outputStream.close();

            int responseCode = conn.getResponseCode();
            System.out.println("responseCode:" + responseCode);
            if (responseCode == 200) {
                String responseStr = IOUtil.toString(conn.getInputStream(), "utf-8");
                LoggerService.trace("http call successed, url {}, response {}", request, responseStr);
                return responseStr;
            } else {
                LoggerService.error("http call failed, url {}, code {}", request, responseCode);
            }

        } catch (Exception e) {
            LoggerService.error("http call failed, url {}, message  {}", request, e.getMessage());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        return null;
    }

    public static String callWithTimeout(String host, String url, byte[] data, int timeout) {
        HttpURLConnection conn = null;
        String request = "";
        if (host.startsWith("https://") || host.startsWith("http://")) {
            request = host + (StringUtils.isEmpty(url) ? "" : url);
        } else {
            request = "http://" + host + (StringUtils.isEmpty(url) ? "" : url);
        }
        int maxTimeout = 15000;
        if (maxTimeout < timeout || timeout == 0) {
            timeout = maxTimeout;
        }
        try {
            conn = (HttpURLConnection) (new URL(request)).openConnection();
            conn.setConnectTimeout(timeout);
            conn.setReadTimeout(timeout);
            conn.setDoInput(true);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-type", "text/plain;charset=UTF-8");
            conn.setRequestMethod("POST");
            conn.connect();
            OutputStream outputStream = conn.getOutputStream();
            if (data != null) {
                outputStream.write(data);
            }
            outputStream.flush();
            outputStream.close();

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                String responseStr = IOUtil.toString(conn.getInputStream(), "utf-8");
                LoggerService.trace("http call successed, url {}, response {}", request, responseStr);
                return responseStr;
            } else {
                LoggerService.error("http call failed, url {}, code {}", request, responseCode);
            }

        } catch (Exception e) {
            LoggerService.error("http call failed, url {}, message  {}", request, e.getMessage());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        return null;
    }

    public static String call(String host, String url, byte[] data) {
        return callWithTimeout(host, url, data, 15000);
    }

    public static String call(String host, String action, Map<Object, Object> uriParamMap, Map<Object, Object> paramMap) {
        StringBuilder uriBuilder = new StringBuilder();
        uriBuilder.append(action);
        uriBuilder.append("?");
        for (Entry entry : uriParamMap.entrySet()) {
            uriBuilder.append(String.valueOf(entry.getKey()));
            uriBuilder.append("=");
            uriBuilder.append(String.valueOf(entry.getValue()));
            uriBuilder.append("&");
        }
        return call(host, uriBuilder.toString(), JsonUtils.toString(paramMap).getBytes());
    }

    public static <T> JSONArray createArray(T[] items) {
        try {
            if (items != null && items.length > 0) {
                JSONArray ja = new JSONArray();
                int i = 0;
                for (T item : items) {
                    ja.add(i++, item);
                }
                return ja;
            }
        } catch (JSONException e) {
        }

        return null;
    }

    public static Integer[] splitAsIntegerArray(String str, String splitChar) {
        if (str == null || str.trim().length() == 0) {
            return new Integer[0];
        }
        String[] tokens = str.split(splitChar);
        Integer[] ret = new Integer[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            ret[i] = Integer.parseInt(tokens[i].trim());
        }
        return ret;
    }

    public static List<Integer> splitAsIntegerList(String str, String splitChar) {
        if (str == null || str.trim().length() == 0) {
            return new ArrayList<Integer>();
        }
        String[] tokens = str.split(splitChar);
        List<Integer> ret = new ArrayList<Integer>();
        for (int i = 0; i < tokens.length; i++) {
            ret.add(Integer.parseInt(tokens[i]));
        }
        return ret;
    }

    public static Long[] splitAsLongArray(String str, String splitChar) {
        if (str == null || str.trim().length() == 0) {
            return new Long[0];
        }
        String[] tokens = str.split(splitChar);
        Long[] ret = new Long[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            ret[i] = Long.parseLong(tokens[i]);
        }
        return ret;
    }

    public static List<Long> splitAsLongList(String str, String splitChar) {
        if (str == null || str.trim().length() == 0) {
            return new ArrayList<Long>();
        }
        String[] tokens = str.split(splitChar);
        List<Long> ret = new ArrayList<Long>();
        for (int i = 0; i < tokens.length; i++) {
            ret.add(Long.parseLong(tokens[i].trim()));
        }
        return ret;
    }

    public static List<String> convertLongListToStringList(List<Long> longList) {
        List<String> ret = new ArrayList<String>();
        for (Long id : longList) {
            ret.add(id == null ? null : String.valueOf(id));
        }
        return ret;
    }

    public static JSONObject getObject(JSONObject jo, String key) {
        try {
            return jo.getJSONObject(key);
        } catch (JSONException e) {
            return null;
        }
    }

    public static Integer[][] getIntegerIntegers(JSONArray ja) {
        try {
            Integer[][] data = new Integer[ja.size()][];
            for (int i = 0; i < data.length; i++) {
                JSONArray itemJa = ja.getJSONArray(i);
                Integer[] array = new Integer[itemJa.size()];
                for (int j = 0; j < array.length; j++) {
                    array[j] = itemJa.getInt(j);
                }

                data[i] = array;
            }

            return data;
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static int[][] loadIntInts(JSONObject jo, String name) {
        try {
            if (jo.has(name)) {
                JSONArray ja = jo.getJSONArray(name);
                int count = ja.size();
                int[][] data = new int[count][];
                for (int i = 0; i < count; i++) {
                    data[i] = ArrayUtils.toPrimitive(loadIntArray(ja.getJSONArray(i)));
                }

                return data;
            } else {
                return null;
            }
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static <T> void saveArrayArray(T[][] items, String name, JSONObject jo) {
        try {
            if (items != null) {
                JSONArray ja = new JSONArray();
                for (int i = 0; i < items.length; i++) {
                    ja.add(i, createArray(items[i]));
                }

                jo.put(name, ja);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] argv) {

        System.out.println(ServerUtility.checkPasswordValidChar("asd中"));
    }

    static public String getUrlParams(Map<Object, Object> uriParamMap) {
        StringBuilder uriBuilder = new StringBuilder();
        for (Entry entry : uriParamMap.entrySet()) {
            uriBuilder.append(String.valueOf(entry.getKey()));
            uriBuilder.append("=");
            try {
                uriBuilder.append(URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8"));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
                continue;
            }
            uriBuilder.append("&");
        }
        return uriBuilder.toString();
    }

    public static String sendGet(String url, Map<Object, Object> uriParamMap) {

        String result = "";
        BufferedReader in = null;
        try {
            StringBuilder uriBuilder = new StringBuilder();
            for (Entry entry : uriParamMap.entrySet()) {
                uriBuilder.append(String.valueOf(entry.getKey()));
                uriBuilder.append("=");
                uriBuilder.append(URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8"));
                uriBuilder.append("&");
            }

            String urlNameString = url + "?" + uriBuilder.toString();
            URL realUrl = new URL(urlNameString);
            // 打开和URL之间的连接
            URLConnection connection = realUrl.openConnection();
            // 设置通用的请求属性
            // connection.setRequestProperty("accept", "*/*");
            // connection.setRequestProperty("connection", "Keep-Alive");
            // connection.setRequestProperty("user-agent",
            // "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
            // 建立实际的连接
            int timeout = 1500;
            connection.setConnectTimeout(timeout);
            connection.setReadTimeout(timeout);
            connection.connect();
            // 获取所有响应头字段
            // 定义 BufferedReader输入流来读取URL的响应
            in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            while ((line = in.readLine()) != null) {
                result += line;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 使用finally块来关闭输入流
        finally {
            try {
                if (in != null) {
                    in.close();
                }
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
        return result;
    }

    public static String httpPost(String urlStr, String postData, String charSet) throws Exception {
        PrintWriter writer = null;
        HttpURLConnection httpConn = null;
        String res = null;
        try {
            byte[] data = postData.getBytes(charSet);
            URL url = new URL(urlStr);
            httpConn = (HttpURLConnection) url.openConnection();
            httpConn.setRequestMethod("POST");
            httpConn.setRequestProperty("ContentType", "application/x-www-form-urlencoded");
            httpConn.setRequestProperty("Content-Length", String.valueOf(data.length));
            httpConn.setDoInput(true);
            httpConn.setDoOutput(true);
            // System.setProperty("sun.net.client.defaultConnectTimeout",
            // "30000");//jdk1.4换成这个,连接超时
            // System.setProperty("sun.net.client.defaultReadTimeout", "30000");
            // //jdk1.4换成这个,读操作超时
            httpConn.setConnectTimeout(30000);// jdk 1.5换成这个,连接超时
            httpConn.setReadTimeout(30000);// jdk 1.5换成这个,读操作超时
            httpConn.connect();
            OutputStream os = httpConn.getOutputStream();
            os.write(data);
            os.flush();
            os.close();

            // 获得响应状态
            int responseCode = httpConn.getResponseCode();
            if (HttpURLConnection.HTTP_OK == responseCode) {
                byte[] buffer = new byte[1024];
                int len = -1;
                InputStream is = httpConn.getInputStream();
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                while ((len = is.read(buffer)) != -1) {
                    bos.write(buffer, 0, len);
                }
                res = bos.toString(charSet);
                is.close();
            } else {
                System.err.println(urlStr + " Response Code:" + responseCode);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            System.err.println(urlStr);
        } finally {
            if (null != writer) {
                writer.close();
            }
            if (null != httpConn) {
                httpConn.disconnect();
            }
        }
        return res;
    }

    public static int[] convertStringArrayToIntArray(String[] strArray) {
        if (strArray == null) {
            return new int[0];
        }
        int[] ret = new int[strArray.length];
        for (int i = 0; i < strArray.length; i++) {
            ret[i] = Integer.parseInt(strArray[i]);
        }
        return ret;
    }

    public static String[] loadStringArray(String name, JSONObject jo) {
        try {
            if (jo.has(name)) {
                JSONArray ja = jo.getJSONArray(name);
                int count = ja.size();
                String[] items = new String[count];
                for (int i = 0; i < count; i++) {
                    items[i] = ja.getString(i);
                }
                return items;
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static <T> List<List<T>> getCombination(List<T> list, int count) {
        if (list.size() < count || count == 0) {
            return null;
        }
        List<List<T>> ret = new ArrayList<List<T>>();
        if (count == 1) {
            for (T item : list) {
                List<T> list2 = new ArrayList<T>();
                list2.add(item);
                ret.add(list2);
            }
            return ret;
        } else {
            List<T> subList = list.subList(1, list.size());
            List<List<T>> result1 = getCombination(subList, count - 1);
            if (result1 != null) {
                for (List<T> item : result1) {
                    item.add(list.get(0));
                }
                ret.addAll(result1);
            }
            List<List<T>> result2 = getCombination(subList, count);
            if (result2 != null) {
                ret.addAll(result2);
            }
        }
        return ret;
    }

    // 根据当前的条件，至空一个条件得到的条件集合，如当前为{null,channel,versiontype,null}
    // 拆分后为{null,channel,null,null},{null,null,versiontype,null}
    public static String[][] getAllConfigCombinations(String[] conditions) {
        List<String[]> result = new ArrayList();
        result.add(conditions);
        result = getConfigCombinationsAfterRemoveOneCondition(conditions, result);
        Collections.sort(result, new Comparator() {
            @Override
            public int compare(Object arg0, Object arg1) {
                String[] conditions1 = (String[]) arg0;
                String[] conditions2 = (String[]) arg1;
                if (getStringArrayNotNullCount(conditions1) < getStringArrayNotNullCount(conditions2)) {
                    return 1;
                } else {
                    return -1;
                }
            }
        });
        return result.toArray(new String[0][0]);
    }

    public static int getStringArrayNotNullCount(String[] arr) {
        int count = 0;
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == null) {
                continue;
            } else {
                count++;
            }
        }
        return count;
    }

    public static List<String[]> getConfigCombinationsAfterRemoveOneCondition(String[] conditions, List<String[]> currentCombinations) {
        if (currentCombinations == null) {
            currentCombinations = new ArrayList();
        }
        for (int i = 0; i < conditions.length; i++) {
            String condition = conditions[i];
            if (condition != null) {
                String[] newConditions = conditions.clone();
                newConditions[i] = null;
                boolean isContain = false;
                for (int j = 0; j < currentCombinations.size(); j++) {
                    if (compareStringArray(currentCombinations.get(j), newConditions)) {
                        isContain = true;
                        break;
                    }
                }
                if (!isContain) {
                    currentCombinations.add(newConditions);
                    currentCombinations = getConfigCombinationsAfterRemoveOneCondition(newConditions, currentCombinations);
                }
            } else {
                continue;
            }
        }
        return currentCombinations;
    }

    public static boolean compareStringArray(String[] array1, String[] array2) {
        if (array1.length != array2.length) {
            return false;
        }
        boolean result = true;
        for (int i = 0; i < array1.length; i++) {
            if (array1[i] == null && array2[i] == null) {
                result = result && true;
            } else if (array1[i] == null || array2[i] == null) {
                return false;
            } else {
                if (!array1[i].equals(array2[i])) {
                    return false;
                }
            }
        }
        return true;
    }

    public static <T> T getFieldValue(Object obj, String field) {
        try {
            return (T) obj.getClass().getField(field).get(obj);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean checkEmail(String mail) {
        String regex = "\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*";
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(mail);
        return m.find();
    }

    public static byte[] longToBytes(long x) {
        ByteBuffer buffer = ByteBuffer.allocate(8);
        buffer.putLong(x);
        return buffer.array();
    }

    public static long bytesToLong(byte[] bytes) {
        ByteBuffer buffer = ByteBuffer.allocate(8);
        buffer.put(bytes);
        buffer.flip();// need flip
        return buffer.getLong();
    }

    public static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4) + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }

    public static byte[] callByte(String host, String url, byte[] data) throws Exception {
        HttpURLConnection conn = null;
        String request = "http://" + host + url;
        try {
            conn = (HttpURLConnection) (new URL(request)).openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setDoInput(true);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-type", "text/plain;charset=UTF-8");
            // conn.setRequestProperty("Accept-Encoding", "gzip");
            conn.setRequestMethod("POST");
            conn.connect();
            OutputStream outputStream = conn.getOutputStream();
            if (data != null) {
                outputStream.write(data);
            }
            outputStream.flush();
            outputStream.close();

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                byte[] retBytes = IOUtil.toByteArray(conn.getInputStream());
                LoggerService.trace("http call successed, url {}, response_len {}", request, retBytes.length);
                return retBytes;
            } else {
                LoggerService.error("http call failed, url {}, code {}", request, responseCode);
                Exception e = new Exception("http call failed, url " + request + ", code " + responseCode);
                throw e;
            }

        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    public static int compare(String v1, String v2) {
        boolean empty1 = StringUtils.isEmpty(v1);
        boolean empty2 = StringUtils.isEmpty(v2);
        if (empty1 || empty2) { // 空字符串的版本号低于有内容的版本号，在针对zone的baseVersion排序的时候有用
            if (empty1 && empty2) {
                return 0;
            } else if (empty1) {
                return -1;
            } else {
                return 1;
            }
        }
        String[] parts1 = v1.split("\\.");
        String[] parts2 = v2.split("\\.");
        for (int i = 0; i < Math.min(parts1.length, parts2.length); ++i) {
            int value1 = Integer.parseInt(parts1[i]);
            int value2 = Integer.parseInt(parts2[i]);
            if (value1 < value2) {
                return -1;
            } else if (value1 > value2) {
                return 1;
            }
        }
        if (parts1.length < parts2.length) {
            return -1;
        } else if (parts1.length > parts2.length) {
            return 1;
        }
        return 0;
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

    public static final int CONNECTION_TIMEOUT = 5000;
    public static final int READ_TIMEOUT = 5000;

    public static URLConnection createConnection(String urlStr) throws IOException {
        URL url = new URL(urlStr);
        URLConnection conn = url.openConnection();
        conn.setDoOutput(true);
        conn.setConnectTimeout(CONNECTION_TIMEOUT);
        conn.setReadTimeout(READ_TIMEOUT);
        conn.setRequestProperty("Connection", "close");
        return conn;
    }

    public static byte[] getUrlContent(String url) {
        try {
            URLConnection conn = createConnection(url);
            if (conn instanceof HttpURLConnection) {
                ((HttpURLConnection) conn).setRequestMethod("GET");
            }
            InputStream is = conn.getInputStream();
            byte buff[] = IOUtil.toByteArray(is);
            is.close();
            if (conn instanceof HttpURLConnection) {
                ((HttpURLConnection) conn).disconnect();
            } else if (conn instanceof sun.net.www.protocol.ftp.FtpURLConnection) {
                ((sun.net.www.protocol.ftp.FtpURLConnection) conn).close();
            }
            return buff;
        } catch (Exception e) {
            LoggerService.error("get url " + url + " error! exception={}", e.getMessage());
            return null;
        }
    }

    public static <T extends BaseResponseMessage> T call(String ip, BaseRequestMessage request, Class<T> responseClass) {
        String url = "/api2/" + RPCAction.get(request.getAction()).toString();
        String resultStr = ServerUtility.call(ip, url, request.toString().getBytes());
        if (resultStr == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorHttpConnectionError);
        } else {
            Map result = JsonUtils.fromStringToMap(resultStr);
            if ((Boolean) result.get("succ")) {
                try {
                    if (responseClass != null) {
                        JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(resultStr.toString().getBytes()));
                        T response = unpacker.read(responseClass);
                        return response;
                    } else {
                        return null;
                    }
                } catch (Exception e) {
                    LoggerService.error("auth failed", e);
                    throw RPCExceptions.error(RPCErrorType.ErrorHttpDataParseError);
                }
            } else if (result.get("err") != null) {
                int errorCode = (Integer) result.get("err");
                throw RPCExceptions.error(IdEnum.get(RPCErrorType.class, errorCode));
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorHttpReturnError);
            }
        }
    }

    public static boolean checkInvalidChar(String str) {
        String regex = "[&\\(\\)\\+%\\-/\\\\ <>\"\\[\\]]";
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(str);
        return !m.find();
    }

    public static void dataEncrypt(byte[] bytes) {
        byte xor = (byte) (bytes.length % 256);
        if (xor == 0) {
            xor = 1;
        }
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) (bytes[i] ^ (xor));
        }
    }
    public static String callWithHttpsTimeout(String host, String url, byte[] data, int timeout) {
        HttpURLConnection conn = null;
        String request = "https://" + host + (StringUtils.isEmpty(url) ? "" : url);
        int maxTimeout = 15000;
        if (maxTimeout < timeout || timeout == 0) {
            timeout = maxTimeout;
        }
        try {
            conn = (HttpURLConnection) (new URL(request)).openConnection();
            conn.setConnectTimeout(timeout);
            conn.setReadTimeout(timeout);
            conn.setDoInput(true);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-type", "text/plain;charset=UTF-8");
            conn.setRequestMethod("POST");
            conn.connect();
            OutputStream outputStream = conn.getOutputStream();
            if (data != null) {
                outputStream.write(data);
            }
            outputStream.flush();
            outputStream.close();

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                String responseStr = IOUtil.toString(conn.getInputStream(), "utf-8");
                LoggerService.trace("http call successed, url {}, response {}", request, responseStr);
                return responseStr;
            } else {
                LoggerService.trace("http call failed, url {}, code {}", request, responseCode);
            }

        } catch (Exception e) {
            LoggerService.debug("http call failed, url {}, message  {}", request, e.getMessage());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        return null;
    }

    public static String createDefaultUserName(long id) {
        return "Commander" + id;
    }

}
