package com.camelgames.slg.gmtools.bean.Activity;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;

public class ActivityBase {
    public int id = -1;
    public int type;
    public String servers;
    public String title;
    public String description;
    public long beginTime;
    public long endTime;
    public long previewTime;
    public long endviewTime;
    public int status;
    public String filter;
    public String data;
    public boolean visible;
    public int index;
    public String icon;
    public int isOpenActivity;
    public ActivityBase() {

    }

    public ActivityBase(Map activityMap) {
        id = (Integer) activityMap.get(GMToolServerProtocol.id);
        type = (Integer) activityMap.get(GMToolServerProtocol.type);
        title = (String) activityMap.get(GMToolServerProtocol.title);
        description = (String) activityMap.get(GMToolServerProtocol.description);
        beginTime = ((Number) activityMap.get(GMToolServerProtocol.begin_time)).longValue();
        endTime = ((Number) activityMap.get(GMToolServerProtocol.end_time)).longValue();
        previewTime = ((Number) activityMap.get(GMToolServerProtocol.preview_time)).longValue();
        endviewTime = ((Number) activityMap.get(GMToolServerProtocol.endview_time)).longValue();
        status = (Integer) activityMap.get(GMToolServerProtocol.status);
        filter = (String) activityMap.get(GMToolServerProtocol.filter);
        data = (String) activityMap.get(GMToolServerProtocol.activity_data);
        servers = (String) activityMap.get(GMToolServerProtocol.effect_server);
        visible = (Boolean) activityMap.get(GMToolServerProtocol.visible);
        index = (Integer) activityMap.get(GMToolServerProtocol.index);
        icon=(String)activityMap.get(GMToolServerProtocol.icon);
        isOpenActivity=(Integer)activityMap.get(GMToolServerProtocol.is_open_activity);
    }

    public Map toMap() {
        Map activityMap = new HashMap();
        activityMap.put(GMToolServerProtocol.id, id);
        activityMap.put(GMToolServerProtocol.type, type);
        activityMap.put(GMToolServerProtocol.title, title);
        activityMap.put(GMToolServerProtocol.description, description);
        activityMap.put(GMToolServerProtocol.begin_time, beginTime);
        activityMap.put(GMToolServerProtocol.end_time, endTime);
        activityMap.put(GMToolServerProtocol.preview_time, previewTime);
        activityMap.put(GMToolServerProtocol.endview_time, endviewTime);
        activityMap.put(GMToolServerProtocol.status, status);
        activityMap.put(GMToolServerProtocol.filter, filter);
        activityMap.put(GMToolServerProtocol.activity_data, data);
        activityMap.put(GMToolServerProtocol.effect_server, servers);
        activityMap.put(GMToolServerProtocol.visible, visible);
        activityMap.put(GMToolServerProtocol.index, index);
        activityMap.put(GMToolServerProtocol.icon, icon);
        activityMap.put(GMToolServerProtocol.is_open_activity, isOpenActivity);
        return activityMap;
    }

}
