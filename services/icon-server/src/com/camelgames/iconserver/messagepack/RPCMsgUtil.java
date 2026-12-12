package com.camelgames.iconserver.messagepack;

import java.util.Map;

import com.alibaba.fastjson.JSONObject;
import com.camelgames.iconserver.HttpUtility;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Maps;

public class RPCMsgUtil {

    public static JSONObject postRPCGmSyncIcon(String baseUrl, String iconList) {
        String url = baseUrl + "/" + RPCAction.gmSyncIcon.name();

        Map<String, Object> map = Maps.newHashMap();
        map.put("iconList", iconList);

        return HttpUtility.httpPost(url, new JSONObject(map));
    }

}
