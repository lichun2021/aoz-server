package com.camelgames.doomsdayserver.platformbind.channel;

import java.util.Map;

import com.camelgames.tools.JsonUtils;
import com.google.common.base.Strings;
import com.squareup.okhttp.Request;

/**
 * https://dev.vk.com/method/account.getProfileInfo
 * https://api.vk.com/method/account.getProfileInfo?access_token=51eff86578a3bbbcb5c7043a122a69fd04dca057ac821dd7afd7c2d8e35b60172d45a26599c08034cc40a&v=5.131
 */
public class PlatformBindVK {
    
    public static String vk(long userId, String accessToken, StringBuilder log) {
        String channelUserId = "";
        if (Strings.isNullOrEmpty(accessToken)) {
            return channelUserId;
        }
        String resp = "";
        try {
            String url = "https://api.vk.com/method/account.getProfileInfo?access_token=" + accessToken + "&v=5.131";
            Request req = new Request.Builder().get().url(url).build();
            resp = PlatformBindChannel.httpClient.newCall(req).execute().body().string();
            Map m1 = JsonUtils.fromStringToMap(resp);
            Map m2 = (Map) m1.get("response");
            channelUserId = "" + m2.get("id");

            log.append("PlatformBind vk succ userId=" + userId + ", token=" + accessToken + ", channelUserId=" + channelUserId + ", resp=" + resp + "\r\n");
        } catch (Exception e) {
            log.append("PlatformBind vk fail userId=" + userId + ", token=" + accessToken + ", resp=" + resp + ", error=" + e.getMessage() + "\r\n");
        }
        return channelUserId;
    }

}
