package com.camelgames.slg.gmtools.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.Notice;
import com.camelgames.slg.gmtools.bean.configs.workingservers.Channel;
import com.camelgames.slg.gmtools.service.NoticeService;

@RPCAnnotation
public class NoticeHandler {
    @RPCMethodAnnotation(name = "get_notice_list", params = "group_id", auth = true)
    public List<Map> getNoticeList(int groupId) throws Exception {
        List<Notice> list = NoticeService.instance.getNoticelist(groupId);

        List<Map> ret = new ArrayList<Map>();
        for (Notice item : list) {
            Map itemData = new HashMap();
            itemData.put("id", item.getId());
            itemData.put("status", item.getStatus());
            itemData.put("title", item.getTitle());
            itemData.put("content", item.getContent());
            itemData.put("order", item.getOrderId());
            itemData.put("label", item.getLabel());
            itemData.put("channel_name", item.getChannelName());
            Channel channel = WorkingGroupManager.instance.getChannel(groupId, item.getChannelName());
            itemData.put("channel_display_name", channel == null ? "" : channel.getChannelDisplayName());
            itemData.put("zones", WorkingGroupManager.instance.getZoneData(groupId, item.getZoneIdString()));
            itemData.put("minVersion", item.getMinVersion() == null ? "" : item.getMinVersion());
            itemData.put("maxVersion", item.getMaxVersion() == null ? "" : item.getMaxVersion());
            ret.add(itemData);
        }
        return ret;
    }

    @RPCMethodAnnotation(name = "add_notice", params = "group_id;status;title;content;order;label;channel;zones;min_version;max_version", auth = true)
    public void addNotice(int groupId, int status, String title, String content, int order, String label, String channel, String zoneIdString, String minVersion, String maxVersion) throws Exception {
        NoticeService.instance.addNotice(groupId, status, title, content, order, channel, label, zoneIdString, minVersion, maxVersion);

    }

    @RPCMethodAnnotation(name = "modify_notice", params = "group_id;id;status;title;content;order;label;channel;zones;min_version;max_version", auth = true)
    public void addNotice(int groupId, int id, int status, String title, String content, int order, String label, String channel, String zoneIdString, String minVersion, String maxVersion)
            throws Exception {
        NoticeService.instance.updateNotice(groupId, id, status, title, content, order, channel, label, zoneIdString, minVersion, maxVersion);
    }

    @RPCMethodAnnotation(name = "delete_notice", params = "group_id;id", auth = true)
    public void deleteNotice(int groupId, int id) throws Exception {
        NoticeService.instance.deleteNotice(groupId, id);
    }
}
