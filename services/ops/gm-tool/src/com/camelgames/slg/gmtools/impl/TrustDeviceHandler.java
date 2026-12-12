package com.camelgames.slg.gmtools.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.api.DefaultRequestContext;
import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.api.RPCToken;
import com.camelgames.slg.gmtools.bean.configs.TrustDevice;
import com.camelgames.slg.gmtools.bean.configs.authorize.User;
import com.camelgames.slg.gmtools.service.AuthorizeService;
import com.camelgames.slg.gmtools.service.TrustDeviceService;

@RPCAnnotation
public class TrustDeviceHandler {
    @RPCMethodAnnotation(name = "get_trust_device_list", params = "group_id", auth = true)
    public List<Map> getTrustDeviceList(int groupId) throws Exception {
        List<TrustDevice> list = TrustDeviceService.instance.getTrustDeviceList(groupId);
        List<Map> ret = new ArrayList<Map>();
        for (TrustDevice item : list) {
            Map itemData = new HashMap();
            itemData.put("device_id", item.getDeviceId());
            itemData.put("md5", item.getMd5());
            ret.add(itemData);
        }
        return ret;
    }

    @RPCMethodAnnotation(name = "add_trust_device", params = "group_id;device_id;password;device_owner", auth = true)
    public void addTrustDevice(int groupId, String deviceId, String password, String deviceOwner) throws Exception {
        User user = AuthorizeService.instance.getCurrencyUser();
        TrustDeviceService.instance.addTrustDevice(groupId, deviceId, password,user.getName(), deviceOwner);
    }

    @RPCMethodAnnotation(name = "delete_trust_device", params = "group_id;device_id", auth = true)
    public void deleteTrustDevice(int groupId, String deviceId) throws Exception {
        TrustDeviceService.instance.deleteTrustDevice(groupId, deviceId);
    }
    
    //获取用户信任列表
    @RPCMethodAnnotation(name="get_user_trust_device_list",params="group_id;server_id;userId", auth = true)
    public List<Map<String,String>> getUserTrustDeviceList(int groupId,int serverId,long uid) throws Exception{
        //return TrustDeviceService.instance.getUserTrustDeviceList(groupId, serverId,uid);
        return null;
    }
    
    
}
