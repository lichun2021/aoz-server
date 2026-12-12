package com.camelgames.doomsdayserver.idcard.service;

import java.util.concurrent.TimeUnit;

import com.camelgames.config.VNBindConf;
import com.squareup.okhttp.MediaType;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.RequestBody;

public class VNBindHttp {

    public static String send(String bodyStr) throws Exception {
        String url = "http://" + VNBindConf.BIND_URL + "/data/process"; 
        OkHttpClient client = new OkHttpClient();
        client.setConnectTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setReadTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setWriteTimeout(5000l, TimeUnit.MILLISECONDS);
        client.setRetryOnConnectionFailure(false);
        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(mediaType, bodyStr);
        Request request = new Request.Builder().url(url).post(body).addHeader("Content-Type", "application/json;charset=utf-8").build();
        return client.newCall(request).execute().body().string();
    }
}
