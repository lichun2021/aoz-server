package com.camelgames.doomsdayserver.idcard.service;

import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.camelgames.config.NppaConf;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.squareup.okhttp.MediaType;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.RequestBody;

public class NppaHttp {

    public static String getPi(String game, long userId, String name, String idNum, int serverId) {
        String piStr = "";
        try {
            String ai = NppaUtil.genAccountId(userId);
            String bizId = NppaConf.BIZ_ID;
            if (Strings.isNullOrEmpty(bizId)) {
                LoggerService.error("NppaConf error empty bizID!");
                return piStr;
            }
            String resp = NppaHttp.sendCheckIdCard(ai, name, idNum, bizId);
            Matcher m = Pattern.compile("pi\":\".*?}").matcher(resp);
            if (m.find()) {
                piStr = m.group().replace("pi\":\"", "").replace("\"}", "");
            } else {
                LoggerService.error("NppaHttp getPi not match pi userId {} name {} bizId {}", userId, name, bizId);
            }
        } catch (Exception e) {

        }
        return piStr;
    }

    /**
     * 实名认证接口
     * 认证成功{"errcode":0,"errmsg":"OK","data":{"result":{"status":0,"pi":"1fffbjzos82bs9cnyj1dna7d6d29zg4esnh99u"}}}
     * 认证中{"errcode":0,"errmsg":"OK","data":{"result":{"status":1,"pi":null}}}
     * 认证失败{"errcode":0,"errmsg":"OK","data":{"result":{"status":2,"pi":null}}}
     */
    public static String sendCheckIdCard(String ai, String name, String idNum, String bizId) throws Exception {
        String url = "https://api.wlc.nppa.gov.cn/idcard/authentication/check";

        long now = Time.nowLong();

        String content = "{\"ai\":\"" + ai + "\",\"name\":\"" + name + "\",\"idNum\":\"" + idNum + "\"}";
        byte[] keyBytes = NppaUtil.hexStringToByte(NppaConf.SECRET_KEY);
        String encryptStr = NppaUtil.aesGcmEncrypt(content, keyBytes);

        StringBuilder sb = new StringBuilder();
        sb.append(NppaConf.SECRET_KEY);
        sb.append("appId" + NppaConf.APP_ID + "bizId" + bizId + "timestamps" + now);
        sb.append("{\"data\":\"" + encryptStr + "\"}");
        String sign = NppaUtil.sign(sb.toString());

        OkHttpClient client = new OkHttpClient();
        client.setConnectTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setReadTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setWriteTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setRetryOnConnectionFailure(false);
        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(mediaType, "{\"data\":\"" + encryptStr + "\"}");
        Request request = new Request.Builder().url(url).post(body).addHeader("Content-Type", "application/json;charset=utf-8").addHeader("appId", NppaConf.APP_ID).addHeader("bizId", bizId).addHeader(
                "timestamps", "" + now).addHeader("sign", sign).build();
        return client.newCall(request).execute().body().string();
    }

}
