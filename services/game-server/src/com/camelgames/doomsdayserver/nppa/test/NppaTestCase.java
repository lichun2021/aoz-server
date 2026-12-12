package com.camelgames.doomsdayserver.nppa.test;

import java.util.concurrent.TimeUnit;

import com.camelgames.doomsdayserver.nppa.util.NppaUtil;
import com.camelgames.tools.Time;
import com.squareup.okhttp.MediaType;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.RequestBody;

public class NppaTestCase {

    public static final String APP_ID = "fccec97847d34186b34befda8685455d";
    public static final String SECRET_KEY = "60d1876314309c7dc847686c5ce8d407";
    public static final String BIZ_ID = "1101999999";

    public static void main(String[] args) throws Exception {
        // testcase01-实名认证接口 ———— 认证成功
        // {"errcode":0,"errmsg":"OK","data":{"result":{"status":0,"pi":"1fffbjzos82bs9cnyj1dna7d6d29zg4esnh99u"}}}
        System.out.println(checkIdCard("ASNbU4", "100000000000000001", "某一一", "110000190101010001"));

        // testcase02-实名认证接口 ———— 认证中
        // {"errcode":0,"errmsg":"OK","data":{"result":{"status":1,"pi":null}}}
        System.out.println(checkIdCard("jzMYTJ", "200000000000000001", "某二一", "110000190201010009"));

        // testcase03-实名认证接口 ———— 认证失败
        // {"errcode":0,"errmsg":"OK","data":{"result":{"status":2,"pi":null}}}
        System.out.println(checkIdCard("BK5UQu", "300000000000000001", "某二一", "342201199203167213"));

        // testcase04-实名认证结果查询接口 ———— 认证成功
        // {"errcode":0,"errmsg":"OK","data":{"result":{"status":0,"pi":"1fffbjzos82bs9cnyj1dna7d6d29zg4esnh99u"}}}
        System.out.println(queryIdCard("5dNcut", "100000000000000001"));

        // testcase05-实名认证结果查询接口 ———— 认证中
        // {"errcode":0,"errmsg":"OK","data":{"result":{"status":1,"pi":null}}}
        System.out.println(queryIdCard("Uctsj6", "200000000000000001"));

        // testcase06-实名认证结果查询接口 ———— 认证失败
        // {"errcode":0,"errmsg":"OK","data":{"result":{"status":2,"pi":null}}}
        System.out.println(queryIdCard("W7yU2t", "300000000000000001"));

        // testcase07-游戏用户行为数据上报接口
        // {"errcode":0,"errmsg":"ok"}
        String touristModeStr = "{\"collections\":[{\"no\":1,\"si\":\"c3xy90s5vg25ix9y9xpx5fn8ctvxcmnt\",\"bt\":0,\"ot\":1608619311,\"ct\":2,\"di\":\"cdaxm96a5qy6cqo01zvak3wiwd8t6m7w\",\"pi\":\"1fffbjzos82bs9cnyj1dna7d6d29zg4esnh99u\"}]}";
        System.out.println(logInOut("cV3X8H", touristModeStr));

        // testcase08-游戏用户行为数据上报接口
        // {"errcode":0,"errmsg":"ok"}
        String playerModeStr = "{\"collections\":[{\"no\":1,\"si\":\"c3xy90s5vg25ix9y9xpx5fn8ctvxcmnt\",\"bt\":0,\"ot\":1608619311,\"ct\":0,\"pi\":\"1fffbjzos82bs9cnyj1dna7d6d29zg4esnh99u\"}]}";
        System.out.println(logInOut("dJKDq8", playerModeStr));
    }

    public static String checkIdCard(String testCaseCode, String ai, String name, String idNum) throws Exception {
        String url = "https://wlc.nppa.gov.cn/test/authentication/check/" + testCaseCode;
        long beiJingNow = Time.nowLong();

        String content = "{\"ai\":\"" + ai + "\",\"name\":\"" + name + "\",\"idNum\":\"" + idNum + "\"}";
        byte[] keyBytes = NppaUtil.hexStringToByte(SECRET_KEY);
        String encryptStr = NppaUtil.aesGcmEncrypt(content, keyBytes);

        StringBuilder sb = new StringBuilder();
        sb.append(SECRET_KEY);
        sb.append("appId" + APP_ID + "bizId" + BIZ_ID + "timestamps" + beiJingNow);
        sb.append("{\"data\":\"" + encryptStr + "\"}");
        String sign = NppaUtil.sign(sb.toString());

        OkHttpClient client = null;
        String result = "";
        try {
            client = new OkHttpClient();
            client.setConnectTimeout(5000l, TimeUnit.MILLISECONDS);
            client.setReadTimeout(5000l, TimeUnit.MILLISECONDS);
            client.setWriteTimeout(5000l, TimeUnit.MILLISECONDS);
            client.setRetryOnConnectionFailure(false);
            MediaType mediaType = MediaType.parse("application/json");
            RequestBody body = RequestBody.create(mediaType, "{\"data\":\"" + encryptStr + "\"}");
            Request request = new Request.Builder().url(url).post(body).addHeader("Content-Type", "application/json;charset=utf-8").addHeader("appId", APP_ID).addHeader("bizId", BIZ_ID).addHeader(
                    "timestamps", "" + beiJingNow).addHeader("sign", sign).build();
            result = client.newCall(request).execute().body().string();
        } catch (Exception e) {

        } finally {
            if (null != client) {
                client = null;
            }
        }
        return result;
    }

    public static String queryIdCard(String testCaseCode, String ai) throws Exception {
        String url = "https://wlc.nppa.gov.cn/test/authentication/query/" + testCaseCode + "?" + "ai=" + ai;

        long beiJingNow = Time.nowLong();

        StringBuilder sb = new StringBuilder();
        sb.append(SECRET_KEY);
        sb.append("ai" + ai + "appId" + APP_ID + "bizId" + BIZ_ID + "timestamps" + beiJingNow);
        String sign = NppaUtil.sign(sb.toString());

        OkHttpClient client = null;
        String result = "";
        try {
            client = new OkHttpClient();
            client.setConnectTimeout(5000l, TimeUnit.MILLISECONDS);
            client.setReadTimeout(5000l, TimeUnit.MILLISECONDS);
            client.setWriteTimeout(5000l, TimeUnit.MILLISECONDS);
            client.setRetryOnConnectionFailure(false);
            Request request = new Request.Builder().get().url(url).addHeader("appId", APP_ID).addHeader("bizId", BIZ_ID).addHeader("timestamps", "" + beiJingNow).addHeader("sign", sign).build();
            result = client.newCall(request).execute().body().string();
        } catch (Exception e) {

        } finally {
            if (null != client) {
                client = null;
            }
        }
        return result;
    }

    public static String logInOut(String testCaseCode, String content) throws Exception {
        String url = "https://wlc.nppa.gov.cn/test/collection/loginout/" + testCaseCode;

        long beiJingNow = Time.nowLong();

        byte[] keyBytes = NppaUtil.hexStringToByte(SECRET_KEY);
        String encryptStr = NppaUtil.aesGcmEncrypt(content, keyBytes);

        StringBuilder sb = new StringBuilder();
        sb.append(SECRET_KEY);
        sb.append("appId" + APP_ID + "bizId" + BIZ_ID + "timestamps" + beiJingNow);
        sb.append("{\"data\":\"" + encryptStr + "\"}");
        String sign = NppaUtil.sign(sb.toString());

        OkHttpClient client = null;
        String result = "";
        try {
            client = new OkHttpClient();
            client.setConnectTimeout(5000l, TimeUnit.MILLISECONDS);
            client.setReadTimeout(5000l, TimeUnit.MILLISECONDS);
            client.setWriteTimeout(5000l, TimeUnit.MILLISECONDS);
            client.setRetryOnConnectionFailure(false);
            MediaType mediaType = MediaType.parse("application/json");
            RequestBody body = RequestBody.create(mediaType, "{\"data\":\"" + encryptStr + "\"}");
            Request request = new Request.Builder().url(url).post(body).addHeader("Content-Type", "application/json;charset=utf-8").addHeader("appId", APP_ID).addHeader("bizId", BIZ_ID).addHeader(
                    "timestamps", "" + beiJingNow).addHeader("sign", sign).build();
            result = client.newCall(request).execute().body().string();
        } catch (Exception e) {

        } finally {
            if (null != client) {
                client = null;
            }
        }
        return result;
    }

}
