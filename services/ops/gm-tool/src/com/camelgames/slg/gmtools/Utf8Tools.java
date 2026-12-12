package com.camelgames.slg.gmtools;

public class Utf8Tools {
    /**
     * 解决iphone的emoji表情符号无法保存数据库的问题
     * 去掉所有mysql数据库3字节utf-8数据格式无法保存的字符
     * 临时解决方案，在以后升级数据库引擎支持4字节utf-8格式以后可能会被去掉
     * @param s
     * @return
     */
	public static String getUTF8SafeString(String s) {
		if (s == null)
			return null;
		char [] chars = s.toCharArray();
		int k = 0;
		while ((k < chars.length) && (Character.getType(chars[k]) != Character.SURROGATE))
			++k;
		if (k == chars.length) {
			return s;
		}
		StringBuilder sb = new StringBuilder();
		if (k > 0)
			sb.append(chars, 0, k);
		for (int i = k + 1; i < chars.length; ++i) {
			if (Character.getType(chars[i]) != Character.SURROGATE) {
				sb.append(chars[i]);
			}
		}
		return sb.toString();
	}    
}
