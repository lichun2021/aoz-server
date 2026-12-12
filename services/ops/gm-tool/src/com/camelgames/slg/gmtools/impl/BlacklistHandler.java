package com.camelgames.slg.gmtools.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.lang.model.element.VariableElement;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.bean.UserBlacklist;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.BlacklistService;

@RPCAnnotation
public class BlacklistHandler {
    @RPCMethodAnnotation(name = "get_user_blacklist", params = "group_id", auth = true)
    public List<Map> getUserBlacklist(int groupId) throws Exception {
        List<UserBlacklist> blacklist = BlacklistService.instance.getBlacklist(groupId);
        List<Map> ret = new ArrayList<Map>();
        for (UserBlacklist item : blacklist) {
            ret.add(item.toMap());
        }
        return ret;
    }

    @RPCMethodAnnotation(name = "delete_user_blacklist", params = "group_id;user_id", auth = true)
    public void deleteUserBlacklist(int groupId, long userId) {
        BlacklistService.instance.deleteBlacklist(groupId, userId);
    }

    @RPCMethodAnnotation(name = "get_gray_currency_list", params = "group_id", auth = true)
    public List<Map> getGrayCurrencyList(int groupId) {
        List<String> currencyList = BlacklistService.instance.getGrayCurrencyList(groupId);
        List<Map> ret = new ArrayList<Map>();
        for (String currency : currencyList) {
            Map item = new HashMap();
            item.put("currency", currency);
            ret.add(item);
        }
        return ret;
    }

    @RPCMethodAnnotation(name = "add_gray_currency", params = "group_id;currency", auth = true)
    public void addGrayCurrency(int groupId, String currency) {
        BlacklistService.instance.addGrayCurrency(groupId, currency);
    }

    @RPCMethodAnnotation(name = "delete_gray_currency", params = "group_id;currency", auth = true)
    public void deleteGrayCurrency(int groupId, String currency) {
        BlacklistService.instance.deleteGrayCurrency(groupId, currency);
    }
    
    /**********************************代充黑名单维护 ***/
    //查看代充黑名单列表
    @RPCMethodAnnotation(name = "charge_blackList", params = "group_id;server_id;uids", auth = true)
    public List<Map> getChargeUsersStatus(int groupId,int serverId,String uids) throws Exception{
        LoggerService.debug("query   groupId:"+groupId+" serverId:"+serverId+"    uids:"+uids);
        List<Map>result=new ArrayList<Map>();
        String[] arr = uids.split(",");
        for (String idStr : arr) {
            if(idStr==null||"".equals(idStr.trim())){continue;}
            long uid=Long.parseLong(idStr.trim());
            Map map = BlacklistService.instance.getChargeUserStatusList(groupId, serverId, uid);
            if(null==map.get("uid")){continue;}
            result.add(map);
        }
        return result;
    }
    
    //移出黑名单
    @RPCMethodAnnotation(name = "deleteFromBlackList", params = "group_id;idfa", auth = true)
    public void shiftOutBlackList(int groupId,String idfa) throws Exception{
        BlacklistService.instance.shiftOutBlackList(groupId, idfa.trim());
        LoggerService.debug("delete   groupId:"+groupId+" idfa:"+idfa);
    }
    //加入黑名单
    @RPCMethodAnnotation(name = "addToBlackList", params = "group_id;server_id;uids", auth = true)
    public void shiftInBlackList(int groupId,int serverId,String uids) throws Exception{
        LoggerService.debug("add   groupId:"+groupId+" serverId:"+serverId+"    uids:"+uids);
        String[] arr = uids.split(",");
        for (String idStr : arr) {
            if(idStr==null||"".equals(idStr.trim())){continue;}
            long uid=Long.parseLong(idStr.trim());
            BlacklistService.instance.shiftInBlackList(groupId, serverId, uid);
        } 
    }
    //加入黑名单
    @RPCMethodAnnotation(name = "addToBlackListByIdfa", params = "group_id;idfa", auth = true)
    public void shiftInBlackListByIdfa(int groupId,String idfa) throws Exception{
        BlacklistService.instance.shiftInBlackList(groupId,idfa.trim());
        LoggerService.debug("add   groupId:"+groupId+" idfa:"+idfa);
    }
    //查看当前idfa是否在黑名单
    @RPCMethodAnnotation(name = "query_blackStatus", params = "group_id;idfa", auth = true)
    public List<Map> queryBlackStatus(int groupId,String idfa) throws Exception{
        LoggerService.debug("query   groupId:"+groupId+" idfa:"+idfa);
        List<Map>result=new ArrayList<Map>();
        Map map=new HashMap();
        int count=BlacklistService.instance.queryBlackStatus(groupId, idfa.trim());
        map.put("currentIdfa", idfa);
        if(count>0){
            map.put("inBlackList", true);
        }else{
            map.put("inBlackList", false);
        }
        
        result.add(map);
        return result;
    }
    
    
}
