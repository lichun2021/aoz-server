package com.camelgames.doomsdayserver.platformbind.channel;

import java.util.concurrent.TimeUnit;

import com.camelgames.doomsdayserver.platformbind.channel.PlatformBindAppGallery;
import com.squareup.okhttp.OkHttpClient;

public class PlatformBindChannel {

    public static OkHttpClient httpClient = new OkHttpClient();

    static {
        httpClient.setConnectTimeout(5000l, TimeUnit.MILLISECONDS);
        httpClient.setReadTimeout(5000l, TimeUnit.MILLISECONDS);
        httpClient.setWriteTimeout(5000l, TimeUnit.MILLISECONDS);
        httpClient.setRetryOnConnectionFailure(false);
    }

    public static String getChannelUId(long userId, String loginChannel, String channel, String idToken, StringBuilder log) {
        String channelUId = "";
        if (channel.equalsIgnoreCase("appgc")) {
            channelUId = PlatformBindGameCenter.appgc(userId, idToken, loginChannel, log);
        } else if (channel.equalsIgnoreCase("appsi")) {
            channelUId = PlatformBindAPPSI.appsi(userId, idToken, log);
        } else if (channel.equalsIgnoreCase("fb")) {
            channelUId = PlatformBindFB.fb(userId, idToken, log);
        } else if (channel.equalsIgnoreCase("ggplus")) {
            channelUId = PlatformBindGPGames.gpgames(userId, idToken, log, loginChannel);
        } else if (channel.equalsIgnoreCase("vk")) {
            channelUId = PlatformBindVK.vk(userId, idToken, log);
        } else if ( channel.equalsIgnoreCase("hms")) {
            channelUId = PlatformBindAppGallery.hms(userId, idToken, log);
        } else if (channel.equalsIgnoreCase("cell")) {
            channel = idToken;
        }
        return channelUId;
    }

}
