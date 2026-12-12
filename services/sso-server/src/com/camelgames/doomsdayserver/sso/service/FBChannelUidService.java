package com.camelgames.doomsdayserver.sso.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.sso.ConstantConfig;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.facebook.ads.sdk.APIContext;
import com.facebook.ads.sdk.APIException;
import com.facebook.ads.sdk.APINodeList;
import com.facebook.ads.sdk.User;
import com.facebook.ads.sdk.UserIDForApp;

public class FBChannelUidService {
    public static FBChannelUidService instance;
    Map<String, String> auth = new HashMap<String, String>();
    Map<String, APIContext> apiContext = new HashMap<String, APIContext>();

    public FBChannelUidService() {
        instance = this;
        init();
    }

    private void init() {
        auth.put("1680601592115048", "GG|REDACTED_FACEBOOK_ACCESS_TOKEN");
        auth.put("626385785096420", "GG|REDACTED_FACEBOOK_ACCESS_TOKEN");
        auth = Collections.unmodifiableMap(auth);
    }

    public static void main(String[] args) {
        String url = "graph.facebook.com/oauth/access_token?client_id=2363047163785471&client_secret=4d423c0ab967e3fdb8682ac42fc75706&grant_type=client_credentials";
        String rsp = ServerUtility.callApiWithProtocol("https", url, null, 3000);
        ;

        if (StringUtils.isNotEmpty(rsp)) {
            Map map = JsonUtils.fromStringToMap(rsp);
            if (map.containsKey("access_token")) {
                String at = (String) map.get("access_token");
                System.out.print(at);
            }
        }

    }

    public List<String> getConnectChannelUids(String fbAppId, String fbUid, List<String> oldFbAppIds) {
        List<String> connectChannelUids = new ArrayList<>();
        try {
            APIContext context = null;
            if (apiContext.containsKey(fbAppId)) {
                context = apiContext.get(fbAppId);
            } else {
                if (auth.containsKey(fbAppId)) {
                    String skey = SystemConfigService.instance.getString("fb" + fbAppId);
                    context = new APIContext(auth.get(fbAppId), skey).enableDebug(true);
                }
            }
            if (context != null) {
                User user = new User(fbUid, context);
                APINodeList<UserIDForApp> idsForApps = user.getIdsForApps().execute();
                for (UserIDForApp idForApp : idsForApps) {
                    if (idForApp.getId().equals(fbAppId)) {
                        continue;
                    }
                    if (oldFbAppIds.contains(idForApp.getFieldApp().getId())) {
                        connectChannelUids.add(idForApp.getId());
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("fb getConnectChannelUids error", e);
        }
        return connectChannelUids;
    }
}
