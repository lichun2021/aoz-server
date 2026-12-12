package com.camelgames.doomsdayserver.nppa.util;

import java.util.List;
import java.util.concurrent.TimeUnit;

import com.camelgames.config.NppaConf;
import com.camelgames.doomsdayserver.nppa.bean.NppaLog;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.squareup.okhttp.MediaType;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.RequestBody;

public class NppaHttp {

    public static void main(String[] args) throws Exception {
        long userId = 349622l;
        String ai = NppaUtil.genAccountId(userId); // 32位
        String checkRsp = sendCheckIdCard(ai, "解文杰", "342201199203167213");
        System.out.println("sendCheckIdCard-" + checkRsp);

        List<NppaLog> nppas = Lists.newArrayList();

        int now = Time.nowInt();

        String piUuid = NppaUtil.genUUID();// 32位
        nppas.add(NppaLog.pi(userId, 1, piUuid, 1, now - 120, "1hf9o0rbih429dxo4v42zxkyvp5p24yjog3z0n"));
        nppas.add(NppaLog.pi(userId, 2, piUuid, 0, now - 60, "1hf9o0rbih429dxo4v42zxkyvp5p24yjog3z0n"));

        String diUuid = NppaUtil.genUUID(); // 32位
        String diDevice = NppaUtil.genUUID(); // 32位
        nppas.add(NppaLog.di(userId, 3, diUuid, 1, now - 120, diDevice));
        nppas.add(NppaLog.di(userId, 4, diUuid, 0, now - 60, diDevice));

        String content = NppaLog.toNppaStr(nppas);
        System.out.println(content);
        String loginRsp = sendLoginOut(content);
        System.out.println("loginRsp-" + loginRsp);
    }

    /**
     * 实名认证接口
     * 认证成功{"errcode":0,"errmsg":"OK","data":{"result":{"status":0,"pi":"1fffbjzos82bs9cnyj1dna7d6d29zg4esnh99u"}}}
     * 认证中{"errcode":0,"errmsg":"OK","data":{"result":{"status":1,"pi":null}}}
     * 认证失败{"errcode":0,"errmsg":"OK","data":{"result":{"status":2,"pi":null}}}
     */
    public static String sendCheckIdCard(String ai, String name, String idNum) throws Exception {
        String url = "https://api.wlc.nppa.gov.cn/idcard/authentication/check";

        long now = Time.nowLong();

        String content = "{\"ai\":\"" + ai + "\",\"name\":\"" + name + "\",\"idNum\":\"" + idNum + "\"}";
        byte[] keyBytes = NppaUtil.hexStringToByte(NppaConf.SECRET_KEY);
        String encryptStr = NppaUtil.aesGcmEncrypt(content, keyBytes);

        StringBuilder sb = new StringBuilder();
        sb.append(NppaConf.SECRET_KEY);
        sb.append("appId" + NppaConf.APP_ID + "bizId" + NppaConf.BIZ_ID + "timestamps" + now);
        sb.append("{\"data\":\"" + encryptStr + "\"}");
        String sign = NppaUtil.sign(sb.toString());

        OkHttpClient client = new OkHttpClient();
        client.setConnectTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setReadTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setWriteTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setRetryOnConnectionFailure(false);
        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(mediaType, "{\"data\":\"" + encryptStr + "\"}");
        Request request = new Request.Builder().url(url).post(body).addHeader("Content-Type", "application/json;charset=utf-8").addHeader("appId", NppaConf.APP_ID).addHeader("bizId", NppaConf.BIZ_ID).addHeader(
                "timestamps", "" + now).addHeader("sign", sign).build();
        return client.newCall(request).execute().body().string();
    }

    /**
     * 实名认证结果查询接口
     * 认证成功{"errcode":0,"errmsg":"OK","data":{"result":{"status":0,"pi":"1fffbjzos82bs9cnyj1dna7d6d29zg4esnh99u"}}}
     * 认证中{"errcode":0,"errmsg":"OK","data":{"result":{"status":1,"pi":null}}}
     * 认证失败{"errcode":0,"errmsg":"OK","data":{"result":{"status":2,"pi":null}}}
     */
    public static String sendQueryIdCard(String ai) throws Exception {
        String url = "http://api2.wlc.nppa.gov.cn/idcard/authentication/query?ai=" + ai;

        long now = Time.nowLong();

        StringBuilder sb = new StringBuilder();
        sb.append(NppaConf.SECRET_KEY);
        sb.append("ai" + ai + "appId" + NppaConf.APP_ID + "bizId" + NppaConf.BIZ_ID + "timestamps" + now);
        String sign = NppaUtil.sign(sb.toString());

        OkHttpClient client = new OkHttpClient();
        client.setConnectTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setReadTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setWriteTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setRetryOnConnectionFailure(false);
        Request request = new Request.Builder().get().url(url).addHeader("appId", NppaConf.APP_ID).addHeader("bizId", NppaConf.BIZ_ID).addHeader("timestamps", "" + now).addHeader("sign", sign).build();
        return client.newCall(request).execute().body().string();
    }

    /**
     * 游戏用户行为数据上报接口 {"errcode":0,"errmsg":"ok"}
     */
    public static String sendLoginOut(String content) throws Exception {
        String url = "http://api2.wlc.nppa.gov.cn/behavior/collection/loginout";

        long now = Time.nowLong();

        byte[] keyBytes = NppaUtil.hexStringToByte(NppaConf.SECRET_KEY);
        String encryptStr = NppaUtil.aesGcmEncrypt(content, keyBytes);

        StringBuilder sb = new StringBuilder();
        sb.append(NppaConf.SECRET_KEY);
        sb.append("appId" + NppaConf.APP_ID + "bizId" + NppaConf.BIZ_ID + "timestamps" + now);
        sb.append("{\"data\":\"" + encryptStr + "\"}");
        String sign = NppaUtil.sign(sb.toString());

        OkHttpClient client = new OkHttpClient();
        client.setConnectTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setReadTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setWriteTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setRetryOnConnectionFailure(false);
        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(mediaType, "{\"data\":\"" + encryptStr + "\"}");
        Request request = new Request.Builder().url(url).post(body).addHeader("Content-Type", "application/json;charset=utf-8").addHeader("appId", NppaConf.APP_ID).addHeader("bizId", NppaConf.BIZ_ID).addHeader(
                "timestamps", "" + now).addHeader("sign", sign).build();
        return client.newCall(request).execute().body().string();
    }

}
