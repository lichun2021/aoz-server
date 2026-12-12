package com.camelgames.slg.gmtools.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.bean.EamilText;
import com.camelgames.slg.gmtools.service.MailService;


@RPCAnnotation
public class MailHandler {

    @RPCMethodAnnotation(name = "add_mail_template", params = "name;channel_url;params;level_reward;mail_data;")
    public List<Map> addBroadcastTemplate(String name, String updateUrl, String params, String levelReward, String mailData) throws Exception {
        MailService.instance.addTemplate(name, updateUrl, levelReward, params, mailData);
        return MailService.instance.getTemplateList();

    }

    @RPCMethodAnnotation(name = "update_mail_template", params = "id;name;channel_url;params;level_reward;mail_data;")
    public List<Map> updateBroadcastTemplate(int id, String name, String updateUrl, String params, String levelReward, String mailData) throws Exception {
        MailService.instance.updateTemplate(id, name, updateUrl, levelReward, params, mailData);
        return MailService.instance.getTemplateList();

    }

    @RPCMethodAnnotation(name = "del_mail_template", params = "id", auth = true)
    public List<Map> dellMailTemplate(int id) throws Exception {
        MailService.instance.delTemplate(id);
        return MailService.instance.getTemplateList();

    }

    @RPCMethodAnnotation(name = "get_mail_tmp", params = "", auth = true)
    public List<Map> getMailTemplate() throws Exception {
        return MailService.instance.getTemplateList();

    }

    /**
     * 系统全服邮件-----新建
     * */
    @RPCMethodAnnotation(name = "create_broadcast", params = "group_id;server_id;expire_time;sender;title;content;urls;is_popup;client_url;level_reward?;channel;sub_channel?;country;regist_day?;isValid;schedule_time?;name?;type;target_version;user_type;interval_hour")
    public List<Map> addBroadcast(int groupId, String serverIdsStr, long expireTime, String sender, String titleStr, String contentStr, String linkurlStr, boolean isPopup, String clientUpdateUrl,
            String levelReward, String channels, String subChannels, String country, int regist_day, boolean isValid, long schedule_time, String name, int type, String targetVersion, int userType,
            int intervalHour) throws Exception {
        if (levelReward != null && levelReward.contains("67174411")) {
            throw new Exception("reward error,contain mojo:67174411");
        }
        int isValid1 = 0;
        if (isValid) {
            isValid1 = 1;
        }
        if (name == null) {
            name = "";
        }
        // 向数据库插入表单内容
        MailService.instance.addBroadcast(groupId, serverIdsStr, expireTime, sender, titleStr, contentStr, linkurlStr, isPopup, clientUpdateUrl, levelReward, channels, subChannels, country,
                regist_day, isValid1, schedule_time, name, type, targetVersion, userType, intervalHour);
        // 从数据库读取数据并返回
        return MailService.instance.getBroadcastList(groupId);
    }
    @RPCMethodAnnotation(name = "create_broadcast_languagebyExcell", params = "group_id;server_id;expire_time;sender;title;content;urls;is_popup;client_url;level_reward?;channel;sub_channel?;country;regist_day?;isValid;schedule_time?;name?;type;target_version;user_type;interval_hour")
    public List<Map> addBroadcastByExcell(int groupId, String serverIdsStr, long expireTime, String sender, String titleStr, String contentStr, String linkurlStr, boolean isPopup, String clientUpdateUrl,
            String levelReward, String channels, String subChannels, String country, int regist_day, boolean isValid, long schedule_time, String name, int type, String targetVersion, int userType,
            int intervalHour) throws Exception {
        if (levelReward != null && levelReward.contains("67174411")) {
            throw new Exception("reward error,contain mojo:67174411");
        }
        int isValid1 = 0;
        if (isValid) {
            isValid1 = 1;
        }
        if (name == null) {
            name = "";
        }
        EamilText eamilText = SendEamilAllLanguare.eamilText;
        contentStr = (String) eamilText.getResult().get("content");
        titleStr = (String) eamilText.getResult().get("title");
        linkurlStr = (String) eamilText.getResult().get("urls");
   
        System.out.println("contentStr:::" + contentStr);
        System.out.println("titleStr:::" + titleStr);
        System.out.println("linkurlStr:::" + linkurlStr);
        // 向数据库插入表单内容
        MailService.instance.addBroadcast(groupId, serverIdsStr, expireTime, sender, titleStr, contentStr, linkurlStr, isPopup, clientUpdateUrl, levelReward, channels, subChannels, country,
                regist_day, isValid1, schedule_time, name, type, targetVersion, userType, intervalHour);
        // 从数据库读取数据并返回
        return MailService.instance.getBroadcastList(groupId);
    }
    @RPCMethodAnnotation(name = "update_broadcast", params = "group_id;server_id;id;expire_time;sender;title;content;urls;is_popup;client_url;level_reward?;channel;country;regist_day?;isValid;schedule_time?;name?;target_version;user_type;interval_hour")
    public List<Map> updateBroadcast(int groupId, String serverIdsStr, int mailId, long expireTime, String sender, String titleStr, String contentStr, String linkurlStr, boolean isPopup,
            String clientUpdateUrl, String levelReward, String channels, String country, int regist_day, boolean isValid, long schedule_time, String name, String targetVersion, int userType,
            int intervalHour) throws Exception {
        if (levelReward != null && levelReward.contains("67174411")) {
            throw new Exception("reward error,contain mojo:67174411");
        }
        if (name == null) {
            name = "";
        }
        MailService.instance.updateBroadcast(groupId, serverIdsStr, mailId, expireTime, sender, titleStr, contentStr, linkurlStr, isPopup, clientUpdateUrl, levelReward, channels, country, regist_day,
                isValid, schedule_time, name, targetVersion, userType, intervalHour);
        return MailService.instance.getBroadcastList(groupId);
    }

    @RPCMethodAnnotation(name = "get_broadcast", params = "group_id", auth = true)
    public List<Map> getBroadcast(int groupId) throws Exception {
        return MailService.instance.getBroadcastList(groupId);

    }

    /**
     * 系统全服邮件修改时获取邮件内容
     * */
    @RPCMethodAnnotation(name = "get_broadcastInfo", params = "group_id;mail_id", auth = true)
    public Map getBroadcastInfo(int groupId, long mailId) throws Exception {
        return MailService.instance.getBroadcast(groupId, mailId);

    }

    @RPCMethodAnnotation(name = "del_broadcast", params = "group_id;id", auth = true)
    public List<Map> delBroadcast(int groupId, int id) throws Exception {
       Map broadcast = MailService.instance.getBroadcast(groupId, id);
       if(broadcast == null){
           throw new Exception("the bradcast not exist");
       }
       if((Boolean)broadcast.get("is_send")){
           MailService.instance.removeSendBroadcast(groupId, id);
       }else{
           MailService.instance.delBroadcast(groupId, id);
       }
        return MailService.instance.getBroadcastList(groupId);

    }

    @RPCMethodAnnotation(name = "send_broadcast", params = "group_id;id", auth = true)
    public List<Map> sendBroadcast(int groupId, int id) throws Exception {
        MailService.instance.sendBroadcast(groupId, id);
        return MailService.instance.getBroadcastList(groupId);

    }

    @RPCMethodAnnotation(name = "remove_broadcast", params = "group_id;id;")
    public Boolean updateBroadcast(int groupId, int mailId) throws Exception {

        return MailService.instance.removeSendBroadcast(groupId, mailId);
    }
}
