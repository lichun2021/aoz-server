package com.camelgames.doomsdayserver.idcard.service;

import com.camelgames.doomsdayserver.utils.JsonUtil;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;

import java.util.Map;
import java.util.concurrent.TimeUnit;

public class AliYunIdCardService {
    /**
     * https://market.aliyun.com/products/57000002/cmapi00048657.html?spm=5176.2020520132.101.2.1a8672183yucGq#sku=yuncode4265700002
     */
    private static final String HOST_URL = "https://id2meta.market.alicloudapi.com/id2meta";
    private static final String APP_CODE = "6e72d4de718e4d1f8862d18f441f50ec";

    private static OkHttpClient client = null;

    static {
        client = new OkHttpClient();
        client.setConnectTimeout(5000L, TimeUnit.MILLISECONDS);
        client.setReadTimeout(5000L, TimeUnit.MILLISECONDS);
        client.setWriteTimeout(5000L, TimeUnit.MILLISECONDS);
        client.setRetryOnConnectionFailure(false);
    }

    public static void main(String[] args) {
        boolean valid = checkIdCardFromService(1L, "潘中伟", "432502199001010052");

        System.out.println(valid);
        valid = checkIdCardFromService(1L, "潘中", "432502199001010052");
        System.out.println(valid);

    }

    public static boolean checkIdCardFromService(long userId, String name, String idcard) {
        boolean succ = false;
        if (name.trim().equals("") || name.trim().length() == 1 || name.trim().length() > 10) {
            return succ;
        }
        String codeStr = "";
        String respStr = "";
        try {
            Request request = new Request.Builder()//
                    .url(HOST_URL +"?identifyNum=" + idcard +"&userName="  + name)//
                    .addHeader("Authorization", "APPCODE " + APP_CODE) //
                    .build();

            respStr = client.newCall(request).execute().body().string();

            Map<String, String> respMap = JsonUtil.jsonStrToMap(respStr);

            codeStr = respMap.getOrDefault("code", "0");
            String resultStr = JsonUtil.jsonStrToMap(respMap.getOrDefault("data", "")).getOrDefault("bizCode", "-1");
            succ = codeStr.equalsIgnoreCase("200") && resultStr.equalsIgnoreCase("1");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            IdCardService.idcardOnline.checkResultForAliYun(userId, name, idcard, codeStr, succ);
        }
        LoggerService.debug("aliyun-idcard userId={}, name={}, idcard={}, succ={}, resp={}", userId, name, idcard, succ, respStr);
        return succ;
    }
}
