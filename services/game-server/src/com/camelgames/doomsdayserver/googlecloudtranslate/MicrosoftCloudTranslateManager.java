package com.camelgames.doomsdayserver.googlecloudtranslate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.squareup.okhttp.MediaType;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.RequestBody;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class MicrosoftCloudTranslateManager {

    private static String subscriptionKey = "078b0b0e67e3410390e4156c115b884c";
    private static String subscriptionUrl = "https://api.cognitive.microsofttranslator.com/translate?api-version=3.0&to=";
    private static OkHttpClient client = null;

    public static String doTranslate(long userId, String defText, GameLanguage tranLan) {
        String tranText = "";
        try {
            synchronized (MicrosoftCloudTranslateManager.class) {
                if (client == null) {
                    client = new OkHttpClient();
                    client.setConnectTimeout(3000l, TimeUnit.MILLISECONDS);
                    client.setReadTimeout(3000l, TimeUnit.MILLISECONDS);
                    client.setWriteTimeout(3000l, TimeUnit.MILLISECONDS);
                    client.setRetryOnConnectionFailure(false);
                }
            }
            MediaType mediaType = MediaType.parse("application/json");
            RequestBody body = RequestBody.create(mediaType, "[{\n\t\"Text\": \"" + defText + "\"\n}]");
            String url = subscriptionUrl + tranLan.getMicrosoftCloudCode();
            Request request = new Request.Builder().url(url).post(body).addHeader("Ocp-Apim-Subscription-Key", subscriptionKey).addHeader("Content-type", "application/json").build();
            String respStr = client.newCall(request).execute().body().string();
            List<MicrosoftCloudResp> list = JSON.parseObject(respStr, new TypeReference<List<MicrosoftCloudResp>>() {
            });
            if (list.size() == 1) {
                MicrosoftCloudResp mc = list.get(0);
                if (mc.getTranslations().size() >= 1) {
                    tranText = mc.getTranslations().get(0).getText();
                }
            }
        } catch (Exception e) {
            LoggerService.debug("user {} Microsoft translate error {}, tranLan = {}, defText = {}", userId, e.getMessage(), tranLan, defText);
            client = null;
        }
        return tranText;
    }

}
