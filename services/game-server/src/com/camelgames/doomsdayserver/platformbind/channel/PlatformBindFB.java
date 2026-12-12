package com.camelgames.doomsdayserver.platformbind.channel;

import java.util.Map;

import com.camelgames.tools.JsonUtils;
import com.google.common.base.Strings;
import com.squareup.okhttp.Request;

/**
 * 图谱 API 探索工具 https://developers.facebook.com/tools/explorer/
 * 
 * 访问口令调试器 https://developers.facebook.com/tools/debug/accesstoken/
 * 
 * accesstoken有效时长是60天,客户端如果分享了fb账号,就可能会泄露这个东西
 */
public class PlatformBindFB {

    public static String fb(long userId, String accessToken, StringBuilder log) {
        String channelUserId = "";
        if (Strings.isNullOrEmpty(accessToken)) {
            return channelUserId;
        }
        String resp = "";
        try {
            String url = "https://graph.facebook.com/v14.0/me?fields=id,name&access_token=" + accessToken;
            Request req = new Request.Builder().get().url(url).build();
            resp = PlatformBindChannel.httpClient.newCall(req).execute().body().string();

            Map map = JsonUtils.fromStringToMap(resp);

            channelUserId = (String) (map.getOrDefault("id", ""));
            log.append("PlatformBind fb succ userId=" + userId + ", token=" + accessToken + ", channelUserId=" + channelUserId + ", resp=" + resp + "\r\n");
        } catch (Exception e) {
            log.append("PlatformBind fb fail userId=" + userId + ", token=" + accessToken + ", error=" + e.getMessage() + "\r\n");
        }
        return channelUserId;
    }
}
