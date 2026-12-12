package com.camelgames.doomsdayserver.platformbind.channel;

import java.util.Map;

import com.camelgames.tools.JsonUtils;
import com.google.common.base.Strings;
import com.squareup.okhttp.Request;

/**
 * https://developers.google.com/identity/sign-in/android/backend-auth
 */
public class PlatformBindGGPlus {

    public static String ggplus(long userId, String idToken, StringBuilder log) {
        String channelUserId = "";
        if (Strings.isNullOrEmpty(idToken)) {
            return channelUserId;
        }
        String resp = "";
        try {
            String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken;
            Request req = new Request.Builder().get().url(url).build();
            resp = PlatformBindChannel.httpClient.newCall(req).execute().body().string();

            Map map = JsonUtils.fromStringToMap(resp);

            channelUserId = (String) (map.getOrDefault("sub", ""));
            log.append("PlatformBind ggplus succ userId=" + userId + ", token=" + idToken + ", channelUserId=" + channelUserId + ", resp=" + map + "\r\n");
        } catch (Exception e) {
            log.append("PlatformBind ggplus fail userId=" + userId + ", token=" + idToken + ", error=" + e.getMessage() + "\r\n");
        }
        return channelUserId;
    }
}
