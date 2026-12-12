package com.camelgames.doomsdayserver.trans;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.List;

import org.apache.commons.io.IOUtil;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;

public class GoogleUrlTranslator {
    public static String translate(String text, GameLanguage from, GameLanguage to) throws Exception {
        String ret = null;
        HttpURLConnection conn = null;
        String request = "http://translate.google.com/translate_a/single?client=gtx&sl=auto&tl=" + to.google() + "&dt=t&tk=" + (int) (Math.random() * 100000) + "&q=" + URLEncoder.encode(text, "utf8");
        try {
            int maxTimeout = 5000;
            conn = (HttpURLConnection) (new URL(request)).openConnection();
            conn.setConnectTimeout(maxTimeout);
            conn.setReadTimeout(maxTimeout);
            conn.setDoInput(true);
            conn.setDoOutput(true);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:45.0) Gecko/20100101 Firefox/45.0");

            conn.setRequestMethod("GET");
            conn.connect();
            OutputStream outputStream = conn.getOutputStream();

            outputStream.flush();
            outputStream.close();

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                String responseStr = IOUtil.toString(conn.getInputStream(), "utf-8");
                LoggerService.trace("http call successed, url {}, response {}", request, responseStr);
                List result = JsonUtils.fromStringToList(responseStr);
                StringBuilder sb = new StringBuilder();
                try {
                    List<List<String>> list2 = (List<List<String>>) result.get(0);
                    for (List<String> list3 : list2) {
                        sb.append(list3.get(0));
                    }
                } catch (Exception e) {

                }
                ret = sb.toString();
            }
        } catch (Exception e) {
            LoggerService.error("google translate failed " + request, e.getMessage());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        return ret;
    }
}
