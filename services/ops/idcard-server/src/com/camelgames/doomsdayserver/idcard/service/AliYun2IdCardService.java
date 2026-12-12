package com.camelgames.doomsdayserver.idcard.service;

import com.camelgames.doomsdayserver.utils.JsonUtil;
import com.squareup.okhttp.FormEncodingBuilder;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.RequestBody;

import java.util.Map;
import java.util.concurrent.TimeUnit;

public class AliYun2IdCardService {
    /**
     * https://market.aliyun.com/products/57126001/cmapi00037894.html?spm=5176.730005.result.1.2efc35243RiwcC&innerSource=search_%E8%BA%AB%E4%BB%BD%E8%AF%81%E4%BA%8C%E8%A6%81%E7%B4%A0#sku=yuncode31894000011
     */
    private static final String URL = "https://zidv2.market.alicloudapi.com/idcheck/Post";

    private static final String APP_CODE = "8958b2bbc1fd4a18bbebb15401b12223";

    private static final String APP_KEY = "204174653";

    private static final String APP_SECRET = "56lm7MKoD4qU56HYgtA9b8s73db70WVY";
    private static OkHttpClient client = null;

    static {
        client = new OkHttpClient();
        client.setConnectTimeout(5000L, TimeUnit.MILLISECONDS);
        client.setReadTimeout(5000L, TimeUnit.MILLISECONDS);
        client.setWriteTimeout(5000L, TimeUnit.MILLISECONDS);
        client.setRetryOnConnectionFailure(false);
    }

    public static void main(String[] args) {
        String codeStr = "";
        String respStr = "";

        // boolean valid = checkIdCardFromServiceByAPPCode(1L, "44444444",
        // "412723198802038139");
        // System.out.println(valid);
        boolean valid = checkIdCardFromServiceByAPPCode(1L, "李国平", "510181198507101936");
        System.out.println(valid);
    }

    public static boolean checkIdCardFromServiceByAPPCode(long userId, String name, String cardNo) {
        boolean succ = false;
        if (name.trim().equals("") || name.trim().length() == 1 || name.trim().length() > 10) {
            return succ;
        }

        String codeStr = "";
        String respStr = "";
        try {
            /**
             * 重要提示如下: HttpUtils请从
             * https://github.com/aliyun/api-gateway-demo-sign-java/blob/master/src/main/java/com/aliyun/api/gateway/demo/util/HttpUtils.java
             * 改为直接http请求
             *
             * 相应的依赖请参照
             * https://github.com/aliyun/api-gateway-demo-sign-java/blob/master/pom.xml
             */
            RequestBody formBody = new FormEncodingBuilder().add("cardNo", cardNo).add("realName", name).build();
            Request request = new Request.Builder()//
                    .url(URL)//
                    .addHeader("Authorization", "APPCODE " + APP_CODE) //
                    .addHeader("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8").post(formBody).build();

            respStr = client.newCall(request).execute().body().string();
            // System.out.println("" + respStr);

            /**
             * 注意： 1.解析：先判断error_code为0仅代表端口通讯成功再看业务逻辑码isok值当isok为true为匹配 false为不匹配。
             * 2.出现'库无'时 "error_code":206501，有以下几种原因 (1)现役军人、武警官兵、特殊部门人员及特殊级别官员；
             * (2)退役不到2年的军人和士兵（根据军衔、兵种不同，时间会有所不同，一般为2年）； (3)户口迁出，且没有在新的迁入地迁入
             * eg：刚上大学或刚毕业的大学生； (4)户口迁入新迁入地，当地公安系统未将迁移信息上报到公安部（上报时间地域不同而有所差异）；
             * (5)更改姓名，当地公安系统未将更改信息上报到公安部（上报时间因地域不同而有所差异）； (6)移民； (7)未更换二代身份证； (8)死亡。
             * (9)身份证号确实不存在
             */
            Map<String, String> respMap = JsonUtil.jsonStrToMap(respStr);
            codeStr = respMap.getOrDefault("error_code", "-1");
            String resultStr = JsonUtil.jsonStrToMap(respMap.getOrDefault("result", "")).getOrDefault("isok", "false");
            succ = codeStr.equalsIgnoreCase("0") && resultStr.equalsIgnoreCase("true");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            IdCardService.idcardOnline.checkResultForAliYun2(userId, name, cardNo, codeStr, succ);
        }

        LoggerService.debug("aliyun2-idcard userId={}, name={}, idcard={}, succ={}, resp={}", userId, name, cardNo, succ, respStr);
        return succ;
    }
}
