package com.camelgames.doomsdayserver.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class StringUtil {

    public static boolean isNullOrTrimEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    public static String firstLetterToLower(String str) {
        if (StringUtil.isNullOrTrimEmpty(str))
            return str;
        return str.substring(0, 1).toLowerCase() + str.substring(1);
    }

    public static String firstLetterToUpper(String str) {
        if (StringUtil.isNullOrTrimEmpty(str))
            return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
    
    /**
     * 填充文本
     * @param str "$0..$1"
     * @param args ["str1", "str2"]
     * @return "str1..str2"
     */
    public static String replaceString(String str, String... args) {
        if (StringUtil.isNullOrTrimEmpty(str))
            return str;
        for (int i = 0; i < args.length; i++) {
            str = str.replace("$" + i, args[i]);
        }
        return str;
    }

    public static List<String> split(String stringToSplit, String delimiter, boolean trim) {
        if (stringToSplit == null) {
            return new ArrayList<String>();
        }

        if (delimiter == null) {
            throw new IllegalArgumentException();
        }

        StringTokenizer tokenizer = new StringTokenizer(stringToSplit, delimiter, false);

        List<String> splitTokens = new ArrayList<String>(tokenizer.countTokens());

        while (tokenizer.hasMoreTokens()) {
            String token = tokenizer.nextToken();

            if (trim) {
                token = token.trim();
            }

            splitTokens.add(token);
        }

        return splitTokens;
    }

}