package com.camelgames.activityserver.tool;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang.StringUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import sun.misc.BASE64Decoder;

import com.camelgames.SharedParam;
import com.camelgames.activityserver.service.LoggerService;
import com.camelgames.tools.BouncyCastleAES;
import com.camelgames.tools.JdkAES;
import com.camelgames.tools.ServerUtility;

public class GameUtility extends ServerUtility {

    static BouncyCastleAES bouncyCastleAES = new BouncyCastleAES();
    static JdkAES jdkAES = new JdkAES();

    private static char random_chars[] = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U',
            'V', 'W', 'X', 'Y', 'Z', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', '0', '1' };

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

    public static Integer[] layoutListToTypeCount(List<List<Integer>> layoutList) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        for (List<Integer> layout : layoutList) {
            Integer[] soldiers = layoutToTypeCount(layout.toArray(new Integer[0]));
            for (int i = 0; i < soldiers.length / 2; i++) {
                int type = soldiers[i * 2];
                int count = soldiers[i * 2 + 1];
                if (map.containsKey(type)) {
                    count = count + map.get(type);
                }
                map.put(type, count);
            }
        }
        Integer[] ret = new Integer[map.size() * 2];
        int i = 0;
        for (Entry<Integer, Integer> entry : map.entrySet()) {
            ret[i * 2] = entry.getKey();
            ret[i * 2 + 1] = entry.getValue();
            i++;
        }
        return ret;
    }

    public static Integer[] layoutToTypeCount(Map<String, List<Integer>> castleLayout) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();

        for (Entry<String, List<Integer>> entry : castleLayout.entrySet()) {
            Integer[] soldiers = layoutToTypeCount(entry.getValue().toArray(new Integer[0]));
            for (int i = 0; i < soldiers.length / 2; i++) {
                int type = soldiers[i * 2];
                int count = soldiers[i * 2 + 1];
                if (map.containsKey(type)) {
                    count = count + map.get(type);
                }
                map.put(type, count);
            }
        }
        Integer[] ret = new Integer[map.size() * 2];
        int i = 0;
        for (Entry<Integer, Integer> entry : map.entrySet()) {
            ret[i * 2] = entry.getKey();
            ret[i * 2 + 1] = entry.getValue();
            i++;
        }
        return ret;
    }

    public static List<Integer> loadListIntFromMap(Map input, String key) {
        List list = (List) input.get(key);
        if (list == null) {
            return new ArrayList<Integer>();
        }

        List<Integer> ret = new ArrayList<Integer>();
        for (Object obj : list) {
            ret.add(MathUtils.parseInt(obj));
        }
        return ret;
    }

    public static List<Long> loadListLongFromMap(Map input, String key) {
        List list = (List) input.get(key);
        if (list == null) {
            return new ArrayList<Long>();
        }

        List<Long> ret = new ArrayList<Long>();
        for (Object obj : list) {
            ret.add(MathUtils.parseLong(obj));
        }
        return ret;
    }

    public static List<String> loadListStringFromMap(Map input, String key) {
        List list = (List) input.get(key);
        if (list == null) {
            return new ArrayList<String>();
        }

        List<String> ret = new ArrayList<String>();
        for (Object obj : list) {
            ret.add(String.valueOf(obj));
        }
        return ret;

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

    public static String base64Decode(String str) {
        if (str != null) {
            BASE64Decoder decoder = new BASE64Decoder();
            try {
                return new String(decoder.decodeBuffer(str), "utf8");
            } catch (IOException e) {
                LoggerService.logError("decode password error", e);
                return null;
            }
        } else {
            return null;
        }
    }


    public static boolean verifyPassword(String password) {
        if (password == null || password.length() < SharedParam.min_password_length) {
            return false;
        } else if (!ServerUtility.checkPasswordValidChar(password)) {
            return false;
        }
        return true;
    }

    public static String toDate(long time) {
        SimpleDateFormat sd = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar cl = Calendar.getInstance();
        cl.setTimeInMillis(time);
        return sd.format(cl.getTime());
    }

    /**
     * 支持两种格式 YYYY-MM-dd HH:mm:ss 和 YYYY/MM/dd HH:mm:ss
     * 
     * @param str
     * @return
     */
    public static long transStrTimeToStamp(String str) {
        if (str == null) {
            return -1;
        }
        String pStr = "\\d{4}[-/]\\d{2}[-/]\\d{2}(\\s+\\d{2}:\\d{2}:\\d{2}){0,1}";
        Pattern p = Pattern.compile(pStr);
        Matcher m = p.matcher(str);
        if (!m.find()) {
            return -1;
        }

        String[] arr = str.split("\\s+");
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(0);
        String dateStr = arr[0];
        String[] dateArr = dateStr.split("-");
        c.set(Calendar.YEAR, Integer.parseInt(dateArr[0]));
        c.set(Calendar.MONTH, Integer.parseInt(dateArr[1]) - 1);
        c.set(Calendar.DATE, Integer.parseInt(dateArr[2]));
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        if (arr.length > 1) {
            String[] timeStr = arr[1].split(":");
            c.set(Calendar.HOUR_OF_DAY, Integer.parseInt(timeStr[0]));
            c.set(Calendar.MINUTE, Integer.parseInt(timeStr[1]));
            c.set(Calendar.SECOND, Integer.parseInt(timeStr[2]));
        }
        return c.getTimeInMillis();
    }

    // 返回一个yyyymmdd 时间格式
    public static String getDateFormat(int time) {
        Calendar cl = Calendar.getInstance();
        cl.setTimeInMillis(time * 1000L);
        int index = cl.get(Calendar.YEAR) * 10000 + (cl.get(Calendar.MONTH) + 1) * 100 + cl.get(Calendar.DATE);
        return index + "";
    }

    public static byte[] encodeData(String content, String token, long time, String clientCategory) {
        UUID uuid = UUID.fromString(token);
        long secretKey = (uuid.getLeastSignificantBits() + 1) ^ (uuid.getMostSignificantBits() - 2) ^ (time + 1983);
        try {
            if (StringUtils.equals(clientCategory, SharedParam.android_client)) {
                return jdkAES.encrypt(content, secretKey);
            } else {
                return bouncyCastleAES.encrypt(content, secretKey);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String escapeRegStr(String reg) {
        reg = reg.replace("\\", "\\\\");
        reg = reg.replace(".", "\\.");
        reg = reg.replace("$", "\\$");
        reg = reg.replace("^", "\\^");
        reg = reg.replace("{", "\\{");
        reg = reg.replace("+", "\\+");
        reg = reg.replace("*", "\\*");
        reg = reg.replace("?", "\\?");
        reg = reg.replace("[", "\\[");
        reg = reg.replace("{", "\\{");
        reg = reg.replace("}", "\\}");
        reg = reg.replace("|", "\\|");
        return reg;
    }

    public static List<Long> convertUserIds(List<Long> userIds) {
        for (int i = 0; i < userIds.size(); i++) {
            Long userId = userIds.get(i);
            userIds.set(i, userId);
        }
        return userIds;
    }

    public static List<Long> convertObjToUserIds(List<Object> userIds) {
        List<Long> ret = new ArrayList<Long>();
        for (int i = 0; i < userIds.size(); i++) {
            if (userIds.get(i) == null) {
                continue;
            }
            Long userId = MathUtils.parseLong(userIds.get(i));
            ret.add(userId);
        }
        return ret;
    }

    public static Long[] convertStringArrayToLongArray(String[] strArray) {
        if (strArray == null) {
            return new Long[0];
        }
        Long[] ret = new Long[strArray.length];
        for (int i = 0; i < strArray.length; i++) {
            ret[i] = Long.parseLong(strArray[i]);
        }
        return ret;
    }

    public static List<Long> convertStringArrayToLongList(String[] ids) {
        List<Long> ret = new ArrayList<Long>();
        for (String id : ids) {
            ret.add(MathUtils.parseLong(id));
        }
        return ret;
    }

    public static List<Integer> convertStringArrayToIntegerList(String[] ids) {
        List<Integer> ret = new ArrayList<Integer>();
        for (String id : ids) {
            ret.add(MathUtils.parseInt(id));
        }
        return ret;
    }

    public static <T> List<T> getRandomList(List<T> list, int count) {
        if (list == null) {
            return null;
        }
        if (list.size() <= count) {
            return list;
        }
        List<Integer> randomIndex = MathUtils.getRandomIndexList(count, list.size());
        List<T> ret = new ArrayList<T>();
        for (Integer index : randomIndex) {
            ret.add(list.get(index));
        }
        return ret;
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

    /**
     * 以行为单位读取文件，常用于读面向行的格式化文件
     * 
     * @param fileName
     *            文件名
     * @throws IOException
     */
    public static List<String> readFileByLines(String fileName) {
        File file = null;
        ArrayList<String> list = new ArrayList<String>();
        try {
            file = GameUtility.getFileFromClassPath(fileName);
        } catch (IOException e2) {
            e2.printStackTrace();
            return list;
        }
        BufferedReader reader = null;
        StringBuilder sb = new StringBuilder();
        try {
            // LoggerService.debug("以行为单位读取文件内容，一次读一整行：");
            reader = new BufferedReader(new FileReader(file));
            String tempString = null;
            int line = 1;
            // 一次读入一行，直到读入null为文件结束
            while ((tempString = reader.readLine()) != null) {
                // 显示行号
                sb.append(tempString);
                list.add(tempString);
                line++;
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e1) {
                }
                return list;
            }
        }
        return list;
    }

    public static boolean isSigValid(String sig) {
        // TODO 验证非法字符串
        return true;
    }

    public static <T> boolean isListEmpty(List<T> list) {
        if (list == null || list.size() == 0) {
            return true;
        }
        return false;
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

    public static String convertMapToListString(Map<Integer, Integer> map) {
        ArrayList<Integer> list = new ArrayList<Integer>();
        for (Integer key : map.keySet()) {
            list.add(key);
            list.add(map.get(key));
        }
        return StringUtils.join(list, ",");
    }

    public static int getTime(int hour, int min, int second) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, min);
        cal.set(Calendar.SECOND, 0);
        return (int) (cal.getTimeInMillis() / 1000);
    }

    public static String randString(int len) {
        StringBuilder sb = new StringBuilder();
        int charsLen = random_chars.length;
        for (int i = 0; i < len; i++) {
            sb.append(random_chars[MathUtils.randomInt(charsLen)]);
        }
        return sb.toString();
    }

    public static int getUTCTime(int hour, int min, int second) {
        return hour * 3600 + min * 60 + second;
    }

    public int getUTCTimeHour(int time) {
        return time / 3600;
    }

    public int getUTCTimeMin(int time) {
        return (time % 3600) / 60;
    }

    public int getUTCTimeSeconde(int time) {
        return time % 60;
    }

    public static int getTimeDiff(int startHour, int startMin, int endHour, int endMin) {
        if (startHour < endHour) {
            return endHour * 3600 + endMin * 60 - (startHour * 3600 + startMin * 60);
        } else {
            endHour += 24;
            return endHour * 3600 + endMin * 60 - (startHour * 3600 + startMin * 60);
        }
    }

    public static int getLeftTimeToNextDay() {
        long now = System.currentTimeMillis();
        long nextDay = now + 86400 * 1000L;
        return (int) ((GameUtility.getStartTime(nextDay) - now) / 1000L);
    }
}
