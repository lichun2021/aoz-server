package com.camelgames.slg.gmtools.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.bean.notication.PushNotification;
import com.camelgames.slg.gmtools.service.MailService;
import com.camelgames.slg.gmtools.service.PushNotificationService;

@RPCAnnotation
public class PushNotificationHandler {

     
    
    
    
    
    /**
     * 系统全服邮件-----新建
     * */
    @RPCMethodAnnotation(name = "add_noti", params = "group_id;name;type;server_id;begin_time;end_time;title;content;channel;sub_channel?;country;regist_day?;")
    public List<Map> addNotice(int groupId, String name,int type,String serverIdsStr, long beginTime, long endTime, String titleStr, String contentStr, String channels, String subChannels, String country, int regist_day) throws Exception {
       
        // 向数据库插入表单内容
       PushNotificationService.instance.addNotice(groupId, name, type, beginTime, endTime, serverIdsStr, channels, subChannels, country, regist_day, titleStr, contentStr);
        // 从数据库读取数据并返回
        return PushNotificationService.instance.getPushNotificationList(groupId);
    }

    @RPCMethodAnnotation(name = "update_noti", params = "group_id;id;name;type;server_id;begin_time;end_time;title;content;channel;sub_channel?;country;regist_day?;")
    public List<Map> updateNotice(int groupId,int id, String name,int type,String serverIdsStr, long beginTime, long endTime, String titleStr, String contentStr, String channels, String subChannels, String country, int regist_day) throws Exception {
        PushNotificationService.instance.updateNotice(groupId, id, name, type, beginTime, endTime, serverIdsStr, channels, subChannels, country, regist_day, titleStr, contentStr);
                return PushNotificationService.instance.getPushNotificationList(groupId);
    }

    @RPCMethodAnnotation(name = "get_push_noti_list", params = "group_id", auth = true)
    public List<Map> getNoticeList(int groupId) throws Exception {
        return PushNotificationService.instance.getPushNotificationList(groupId);

    }

    @RPCMethodAnnotation(name = "get_notiInfo", params = "group_id;id", auth = true)
    public Map getNotificationInfo(int groupId, long mailId) throws Exception {
        return PushNotificationService.instance.getNotification(groupId, mailId);

    }

    @RPCMethodAnnotation(name = "del_noti", params = "group_id;id", auth = true)
    public List<Map> delNotification(int groupId, int id) throws Exception {
        PushNotificationService.instance.delNotification(groupId, id);
        return PushNotificationService.instance.getPushNotificationList(groupId);

    }

    @RPCMethodAnnotation(name = "send_noti", params = "group_id;id", auth = true)
    public List<Map> sendNotification(int groupId, int id) throws Exception {
        PushNotificationService.instance.sendPushNotification(groupId, id);
        return PushNotificationService.instance.getPushNotificationList(groupId);

    }

}
