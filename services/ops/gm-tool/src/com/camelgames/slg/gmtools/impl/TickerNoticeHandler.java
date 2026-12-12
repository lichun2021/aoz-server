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
import com.camelgames.slg.gmtools.bean.notication.TickerNotice;
import com.camelgames.slg.gmtools.service.NoticeService;
import com.camelgames.slg.gmtools.service.TickerNoticeService;

@RPCAnnotation
public class TickerNoticeHandler {
    @RPCMethodAnnotation(name = "get_ticker_list", params = "group_id", auth = true)
    public List<Map> getNoticeList(int groupId) throws Exception {
        List<TickerNotice> list = TickerNoticeService.instance.getNoticelist(groupId);

        List<Map> ret = new ArrayList<Map>();
        for (TickerNotice item : list) {
            Map itemData = new HashMap();
            itemData.put("id", item.getId());
            itemData.put("type", item.getType());
            itemData.put("content", item.getContent());
            itemData.put("count", item.getCount());
            itemData.put("startTime", item.getStartTime());
            itemData.put("targetTime", item.getTargetTime());
            itemData.put("serverId", item.getServerList());
            itemData.put("interval", item.getInterval());
            itemData.put("channel", item.getInterval());
             ret.add(itemData);
        }
        return ret;
    }

    @RPCMethodAnnotation(name = "add_ticker", params = "group_id;type;content;count;interval;start_time;target_time;server_id;channel?", auth = true)
    public void addNotice(int groupId, int type, String content, int count, int interval, long startTime, long targetTime, String serverId,String channel) throws Exception {
        TickerNoticeService.instance.addNotice(groupId, type, content, count, interval, startTime, targetTime, serverId, channel);

    }

    @RPCMethodAnnotation(name = "modify_ticker", params = "group_id;id;type;content;count;interval;start_time;target_time;server_id;channel?", auth = true)
    public void addNotice(int groupId, int id, int type, String content, int count,int interval, long startTime, long targetTime, String serverId,String channel) throws Exception {
        TickerNoticeService.instance.updateNotice(groupId, id, type, content, count,interval, startTime, targetTime, serverId,channel);
    }

    @RPCMethodAnnotation(name = "delete_ticker", params = "group_id;id", auth = true)
    public void deleteNotice(int groupId, int id) throws Exception {
        TickerNoticeService.instance.deleteNotice(groupId, id);
    }

}
