package com.camelgames.slg.gmtools.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.AccountWhitelist;
import com.camelgames.slg.gmtools.bean.configs.ChannelAccountWhitelist;
import com.camelgames.slg.gmtools.bean.configs.ChannelWhitelist;
import com.camelgames.slg.gmtools.bean.configs.workingservers.Channel;
import com.camelgames.slg.gmtools.service.WhitelistService;

@RPCAnnotation
public class WhitelistHandler {
    @RPCMethodAnnotation(name = "get_account_whitelist", params = "group_id", auth = true)
    public List<Map> getChannelAccountWhitelist(int groupId) throws Exception {
        List<ChannelAccountWhitelist> list = WhitelistService.instance.getChannelAccountWhitelist(groupId);

        List<Map> ret = new ArrayList<Map>();
        for (ChannelAccountWhitelist item : list) {
            Map itemData = new HashMap();
            itemData.put("id", item.getId());
            itemData.put("email", item.getEmail());
            itemData.put("channel_name", item.getChannelName());
            itemData.put("channel_user_id", item.getChannelUserId());
            Channel channel = WorkingGroupManager.instance.getChannel(groupId, item.getChannelName());
            itemData.put("channel_display_name", channel == null ? "" : channel.getChannelDisplayName());

            ret.add(itemData);
        }
        return ret;
    }

    @RPCMethodAnnotation(name = "get_account2_whitelist", params = "group_id", auth = true)
    public List<Map> getAccountWhitelist(int groupId) throws Exception {
        List<AccountWhitelist> list = WhitelistService.instance.getAccountWhitelist(groupId);

        List<Map> ret = new ArrayList<Map>();
        for (AccountWhitelist item : list) {
            Map itemData = new HashMap();
            itemData.put("id", item.getId());
            itemData.put("server_id", item.getServerId());
            itemData.put("server_name", item.getServerName());
            itemData.put("nickname", item.getNickName());
            ret.add(itemData);
        }
        return ret;
    }

    @RPCMethodAnnotation(name = "get_channel_whitelist", params = "group_id", auth = true)
    public List<Map> getChannelWhitelist(int groupId) throws Exception {
        List<ChannelWhitelist> list = WhitelistService.instance.getChannelWhitelist(groupId);
        List<Map> ret = new ArrayList<Map>();
        for (ChannelWhitelist item : list) {
            Map itemData = new HashMap();
            itemData.put("id", item.getId());
            Channel channel = WorkingGroupManager.instance.getChannel(groupId, item.getChannelName());
            itemData.put("channel_display_name", channel == null ? "" : channel.getChannelDisplayName());
            itemData.put("channel_name", item.getChannelName());
            ret.add(itemData);
        }
        return ret;
    }

    @RPCMethodAnnotation(name = "add_channel_whitelist", params = "group_id;channel_name", auth = true)
    public void addChannelWhitelist(int groupId, String channelName) throws Exception {
        WhitelistService.instance.addChannelWhitelist(groupId, channelName);
    }

    @RPCMethodAnnotation(name = "delete_channel_whitelist", params = "group_id;id", auth = true)
    public void deleteChannelWhitelist(int groupId, int id) throws Exception {
        WhitelistService.instance.deleteChannelWhitelist(groupId, id);
    }

    @RPCMethodAnnotation(name = "get_ip_whitelist", params = "group_id", auth = true)
    public List<Map> getIpWhitelist(int groupId) throws Exception {
        return WhitelistService.instance.getIpWhitelist(groupId);
    }

    @RPCMethodAnnotation(name = "add_ip_whitelist", params = "group_id;ip", auth = true)
    public void addIpWhitelist(int groupId, String ip) throws Exception {
        WhitelistService.instance.addIpWhitelist(groupId, ip);
    }

    @RPCMethodAnnotation(name = "delete_ip_whitelist", params = "group_id;ip", auth = true)
    public void deleteIpWhitelist(int groupId, String ip) throws Exception {
        WhitelistService.instance.deleteIpWhitelist(groupId, ip);
    }

    @RPCMethodAnnotation(name = "add_account_whitelist", params = "group_id;email?;channel_name?;channel_user_id?", auth = true)
    public void addChannelAccountWhitelist(int groupId, String email, String channelName, String channelUserId) throws Exception {
        WhitelistService.instance.addChannelAccountWhitelist(groupId, email, channelUserId, channelName);
    }

    @RPCMethodAnnotation(name = "delete_account_whitelist", params = "group_id;id", auth = true)
    public void deleteChannelAccountWhitelist(int groupId, int id) throws Exception {
        WhitelistService.instance.deleteChannelAccountWhitelist(groupId, id);
    }

    @RPCMethodAnnotation(name = "add_account2_whitelist", params = "group_id;server_id;nickname", auth = true)
    public void addAccountWhitelist(int groupId, int serverId, String nickName) throws Exception {
        WhitelistService.instance.addAccountWhitelist(groupId, serverId, nickName);
    }

    @RPCMethodAnnotation(name = "delete_account2_whitelist", params = "group_id;id", auth = true)
    public void deleteAccountWhitelist(int groupId, int id) throws Exception {
        WhitelistService.instance.deleteAccountWhitelist(groupId, id);
    }
    
    
    @RPCMethodAnnotation(name = "add_slg_whitelist", params = "group_id;user_id;name;device_id;ip;status", auth = true)
    public void addSLGWhitelist(int groupId, long userId,String userName, String deviceId, String ip, int status) throws Exception {
        WhitelistService.instance.addSLGWhitelist(groupId, userId, userName,deviceId,ip,status);
    }

    @RPCMethodAnnotation(name = "delete_slg_whitelist", params = "group_id;id", auth = true)
    public void deleteSLGWhitelist(int groupId, int id) throws Exception {
        WhitelistService.instance.deleteSLGWhitelist(groupId, id);
    }
    
    @RPCMethodAnnotation(name = "update_slg_whitelist", params = "group_id;user_id;name;device_id;ip;status;id", auth = true)
    public void updateSLGWhitelist(int groupId, long userId,String userName,String deviceId,String ip,int status,int id) throws Exception {
        WhitelistService.instance.updateSLGWhitelist(groupId, id, userId, userName, deviceId, ip, status);
    }
    
    @RPCMethodAnnotation(name = "get_slg_whitelist", params = "group_id", auth = true)
    public List<Map> getSLGWhitelist(int groupId) throws Exception {
        List<Map> list = WhitelistService.instance.getSLGWhitelist(groupId);
        return list;
    }
    
    
    @RPCMethodAnnotation(name = "add_gm_whitelist", params = "group_id;user_id;name;device_id;status", auth = true)
    public void addGMWhitelist(int groupId, long userId,String userName, String deviceId, int status) throws Exception {
        WhitelistService.instance.addGMWhitelist(groupId, userId, userName,deviceId,status);
    }

    @RPCMethodAnnotation(name = "delete_gm_whitelist", params = "group_id;id", auth = true)
    public void deleteGMWhitelist(int groupId, int id) throws Exception {
        WhitelistService.instance.deleteGMWhitelist(groupId, id);
    }
    
    @RPCMethodAnnotation(name = "update_gm_whitelist", params = "group_id;user_id;name;device_id;status;id", auth = true)
    public void updateGMWhitelist(int groupId, long userId,String userName,String deviceId,int status,int id) throws Exception {
        WhitelistService.instance.updateGMWhitelist(groupId, id, userId, userName, deviceId,  status);
    }
    
    @RPCMethodAnnotation(name = "get_gm_whitelist", params = "group_id", auth = true)
    public List<Map> getGMWhitelist(int groupId) throws Exception {
        List<Map> list = WhitelistService.instance.getGMWhitelist(groupId);
        return list;
    }
    @RPCMethodAnnotation(name = "get_Zone", auth = false)
    public List<Map> getZonelist() throws Exception {
        List<Map> list = WhitelistService.instance.getZonelist();
        for(Map map:list){
            String version = (String) map.get("baseVersion");
            if(StringUtils.equals(version, "999.99.99")){
                map.put("result", "已经切到正式服");
            }else if (StringUtils.equals(version, "0.0.1")){
                map.put("result", "正式服的版本号");
            }else{
                map.put("result", "已经切到审核服");
            }
        }
        return list;
    }
}
