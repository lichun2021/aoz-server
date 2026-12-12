package com.camelgames.slg.gmtools.impl;

import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.Future;

import org.apache.commons.lang.StringUtils;
import org.json.simple.JSONObject;
import org.springframework.dao.DataAccessException;

import sun.misc.BASE64Decoder;

import com.camelgames.api.DefaultRequestContext;
import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.api.RPCToken;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.StorageService;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.Enums.BanEnum;
import com.camelgames.slg.gmtools.bean.UserAccount;
import com.camelgames.slg.gmtools.bean.UserIconInfoBean;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfigManager;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.authorize.User;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.AuthorizeService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.service.GameUserService;
import com.camelgames.slg.gmtools.service.SLGService;
import com.camelgames.slg.gmtools.service.query.QueryData;
import com.camelgames.slg.gmtools.thread.ImportDataEvent;
import com.camelgames.slg.gmtools.thread.ScheduleEventManager;
import com.camelgames.superkingserver.bean.UserData;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.Dom4JDriver;
import commontools.StringTool;

@RPCAnnotation
public class GameUserHandler {

    @RPCMethodAnnotation(name = "ban_user", params = "group_id;ban_user_type;par_name;par_value;ban_chat_type;forever;ban_time;reason;server_id?;is_send_mail;title?;content?", auth = true)
    public void globalBanUser(int groupId, int type, String parName, String parValue, int banChatType, boolean forever, long banTime, String reason, int serverId, boolean isSendMail, String title,
            String content) throws Exception {
        DefaultRequestContext context = DefaultRequestContext.getCurrent();
        RPCToken token = context.getToken();
        User user = AuthorizeService.instance.getTokenUser(token);
        LoggerService.debug("开始进入插入封号表");
        GameUserService.instance.banUser(groupId, type, parName, parValue, banChatType, forever ? 0 : banTime, serverId, reason);
        LoggerService.debug("封号表插入完成");
        if (StringUtils.equals(parName, "user_id")) {
            String[] values = parValue.split(",");
            List<Long> idList = new ArrayList<Long>();
            for (String value : values) {
                if (StringUtils.isEmpty(value.trim())) {
                    continue;
                }
                long userId = Long.parseLong(value);
                idList.add(userId);
            }

            List<UserAccount> userList = GameUserService.instance.getUserAccount(groupId, idList);
            Map<Integer, List<Long>> serverMap = GameUserService.instance.getUserServers(userList);
            for (Entry<Integer, List<Long>> entry : serverMap.entrySet()) {
                // 发邮件，清聊天数据
                Map paramMap = new HashMap();
                paramMap.put("b_l", entry.getValue());
                paramMap.put("type", type);
                paramMap.put("forever", forever);
                paramMap.put("et", banTime);
                if (isSendMail) {
                    paramMap.put("tm", JsonUtils.fromStringToMap(title));
                    paramMap.put("cm", JsonUtils.fromStringToMap(content));
                }
                paramMap.put("token", GMToolServerProtocol.gmtool_token);
                String url = WorkingGroupManager.instance.getGameServerUrl(groupId, entry.getKey());
                String result = null;
                try {
                    result = ServerUtility.call(url, "/api2/gmBanUser", JsonUtils.toString(paramMap).getBytes());
                    // Map resultMap = JsonUtils.fromStringToMap(   );
//                    LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmBanUser"), JsonUtils.toString(paramMap), result);
                } catch (Exception e) {
                    LoggerService.logError("ban user from server " + entry.getKey() + " error url=" + (url + "/api2/gmBanUser") + " param=" + JsonUtils.toString(paramMap) + " result:" + result, e);

                }
                try {
                    result = ServerUtility.call(url, "/api2/gmReloadBanUser", JsonUtils.toString(new HashMap()).getBytes());
                    // Map resultMap = JsonUtils.fromStringToMap(result);
                    LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmReloadBanUser"), JsonUtils.toString(paramMap), result);
                } catch (Exception e) {
                    LoggerService.logError("ban user from server " + entry.getKey() + " error url=" + (url + "/api2/gmReloadBanUser") + " result:" + result, e);

                }
            }
        }

    }

    @RPCMethodAnnotation(name = "unban_user", params = "group_id;ban_user_type;par_name;par_value;reason;server_id?;is_send_mail;title?;content?", auth = true)
    public void globalUnbanUser(int groupId, int type, String parName, String parValue, String reason, int serverId, boolean isSendMail, String title, String content) throws Exception {

        GameUserService.instance.unBanUser(groupId, type, parName, parValue, serverId, reason);
        if (type == BanEnum.banChat.id() && StringUtils.equals(parName, "user_id") && serverId > 0) {

            GameServer gs = WorkingGroupManager.instance.getGameServer(groupId, serverId);
            Map paramMap = new HashMap();
            ArrayList<Long> ids = new ArrayList<Long>();
            String[] banValues = parValue.split(",");
            for (String value : banValues) {
                if (StringUtils.isEmpty(value)) {
                    continue;
                }
                ids.add(Long.parseLong(value));
            }

            paramMap.put("b_l", ids);
            paramMap.put("type", -1);// 解禁
            paramMap.put("et", 0);// 解禁
            if (isSendMail) {
                paramMap.put("tm", JsonUtils.fromStringToMap(title));
                paramMap.put("cm", JsonUtils.fromStringToMap(content));
            }
            paramMap.put("token", GMToolServerProtocol.gmtool_token);
            String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
            String result = ServerUtility.call(url, "/api2/gmBanUser", JsonUtils.toString(paramMap).getBytes());
            Map resultMap = JsonUtils.fromStringToMap(result);
            LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmBanUser"), JsonUtils.toString(paramMap), result);

        }

    }

    @RPCMethodAnnotation(name = "query_ban_list", params = "group_id;par_name?;par_value?;", auth = true)
    public List<Map> queryBanList(int groupId, String parName, String searchValue) throws Exception {
        if (StringUtils.isEmpty(parName)) {
            parName = "user_id";
        }
        return GameUserService.instance.getAllBanUser(groupId, parName, searchValue);
    }

    @RPCMethodAnnotation(name = "query_server_ban_list", params = "group_id;server_id;", auth = true)
    public List<Map> queryBanList(int groupId, int serverId) throws Exception {

        return GameUserService.instance.getServerBanList(groupId, serverId);
    }

    @RPCMethodAnnotation(name = "query_ban_log", params = "group_id;ban_type;operator?;par_name?;par_value?;start_time;end_time", auth = true)
    public List<Map> queryBanUserOperateLog(int groupId, int banType, String operator, String parName, String searchValue, long startTime, long endTime) {
        if (StringUtils.isEmpty(parName)) {
            parName = "user_id";
        }
        return StorageService.instance.getBanAndUnBanUserOperateLog(operator, banType, parName, searchValue, startTime, endTime);
    }

    @RPCMethodAnnotation(name = "set_mod", params = "group_id;server_id;user_id;is_mod", auth = true)
    public List<Map> setMod(int groupId, int serverId, long userId, boolean isMod) throws Exception {
        DefaultRequestContext context = DefaultRequestContext.getCurrent();
        RPCToken token = context.getToken();
        User user = AuthorizeService.instance.getTokenUser(token);
        GameUserService.instance.setMod(groupId, serverId, userId, user.getName(), isMod);
        return GameUserService.instance.getMods(groupId);
    }

    @RPCMethodAnnotation(name = "query_mod_log", params = "", auth = true)
    public List<Map> queryModLog() {

        return GameUserService.instance.getModlog();
    }

    @RPCMethodAnnotation(name = "query_server_mod_list", params = "group_id;server_id", auth = true)
    public List<Map> queryServerModLog(int groupId, int serverId) throws Exception {

        return GameUserService.instance.getServerMod(groupId, serverId);
    }

    @RPCMethodAnnotation(name = "query_mod_list", params = "group_id", auth = true)
    public List<Map> queryModList(int groupId) throws Exception {

        return GameUserService.instance.getMods(groupId);
    }

    @RPCMethodAnnotation(name = "get_Welfares", params = "group_id", auth = true)
    public List<Map> getWelfares(int groupId) throws Exception {
        List<Map> ret = GameUserService.instance.getWelfares(groupId);
        return ret;
    }

    @RPCMethodAnnotation(name = "del_Welfares", params = "group_id;id", auth = true)
    public List<Map> delWelfares(int groupId, long id) throws Exception {
        GameUserService.instance.delWelfares(groupId, id);
        List<Map> ret = GameUserService.instance.getWelfares(groupId);
        return ret;
    }

    @RPCMethodAnnotation(name = "add_Welfares", params = "group_id;name;user_ids;rewards", auth = true)
    public List<Map> addWelfares(int groupId, String name, String users, String rewards) throws Exception {
        GameUserService.instance.createWelfares(groupId, name, users, rewards);
        List<Map> ret = GameUserService.instance.getWelfares(groupId);
        return ret;
    }

    @RPCMethodAnnotation(name = "update_Welfares", params = "group_id;id;name;user_ids;rewards", auth = true)
    public List<Map> updateWelfares(int groupId, int id, String name, String users, String rewards) throws Exception {
        GameUserService.instance.updateWelfares(groupId, id, name, users, rewards);
        List<Map> ret = GameUserService.instance.getWelfares(groupId);
        return ret;
    }

    @RPCMethodAnnotation(name = "add_soldiers", params = "group_id;server_id;soldiers", auth = true)
    public String addSoldiers(int groupId, int serverId, String soldierStr) throws Exception {
      if(soldierStr.trim().contains("\r")){
         String[] lines = soldierStr.split("\r");
         for(String line:lines){
            if(!StringUtils.isEmpty(line)){
                Map<String,Map> map= JsonUtils.fromStringToMap(line); 
                String fuserId="";
                for(Entry<String,Map> entry:map.entrySet()){
                    fuserId = entry.getKey();
                    break;
                }
                if(StringUtils.isEmpty(fuserId)){
                    LoggerService.debug("add soldiers error user is null form str:"+line);
                }else{
                    try{
                    UserAccount user  = GameUserService.instance.getUserAccount(groupId, Long.parseLong(fuserId));
                    String url = WorkingGroupManager.instance.getGameServerUrl(groupId, user.getServerId());
                    Map params = new HashMap();
                    params.put("soldiers", line);
                    params.put("token", GMToolServerProtocol.gmtool_token);
                    String result = ServerUtility.call(url, "/api2/gmAddSoldiers", JsonUtils.toString(params).getBytes());
                    LoggerService.debug("add soldiers query from {} param={} result:{}", (url + "/api2/gmAddSoldiers"), JsonUtils.toString(params), result);
                    if (result != null) {
                        Map resultmap = JsonUtils.fromStringToMap(result);
                        if (resultmap.containsKey("succ") && (Boolean) resultmap.get("succ") == true) {
                            LoggerService.debug("add soldiers success str:"+line);
                        } else {
                            LoggerService.debug("add soldiers error str:"+line+"   result:"+result);
                        }
                    } else {
                        LoggerService.debug("add soldiers error str:"+line+"   result is null");
                    }
                    
                    }catch(Exception e){
                        LoggerService.debug("add soldiers error str:"+line+"   error:"+e.getMessage());
                        LoggerService.logError("add soldiers error str:"+line, e);
                    }
                    
                }
                
            
            }            
            }
           
            return "true";
         }else{
        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
        Map params = new HashMap();
        params.put("soldiers", soldierStr);
        params.put("token", GMToolServerProtocol.gmtool_token);
        String result = ServerUtility.call(url, "/api2/gmAddSoldiers", JsonUtils.toString(params).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmAddSoldiers"), JsonUtils.toString(params), result);
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                return "true";
            } else {
                throw new Exception("send solider query  to server error:" + result);
            }
        } else {
            throw new Exception("send add solider error, result is null");
        }
        
         }
  
    }

    @RPCMethodAnnotation(name = "delete_by_id", params = "group_id;server_id;ids;type;is_send_mail;title?;content?", auth = true)
    public String deleteById(int groupId, int serverId, String ids, int type, boolean isSendMail, String title, String content) throws Exception {
        // Map<Integer,List<Long>> serverUserMap =
        // SLGService.instance.getUserServers(groupId,
        // ServerUtility.splitAsLongList(uids,","));

        Map params = new HashMap();
        params.put("token", GMToolServerProtocol.gmtool_token);
        params.put("id", ids);
        params.put("type", type);
        if (isSendMail) {
            params.put("tm", JsonUtils.fromStringToMap(title));
            params.put("cm", JsonUtils.fromStringToMap(content));
        }
        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
        String result = ServerUtility.call(url, "/api2/gmDeleteById", JsonUtils.toString(params).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmDeleteById"), JsonUtils.toString(params), result);
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                return "true";
            } else {
                throw new Exception("delete data from server error:" + result);
            }
        } else {
            throw new Exception("delete data from server error, result is null");
        }
    }
    
    
    @RPCMethodAnnotation(name = "delete_by_Iconid", params = "group_id;ids", auth = false)
    public String deleteByIconId( int groupId,String ids) throws Exception {
        List<Long> userId = new ArrayList<Long>();
        Map<Long,Integer> userFlagMap = new HashMap<Long, Integer>();
        int type = 0;
        List<UserIconInfoBean> userIconInfos = GameUserService.instance.getUserIconInfoBean(groupId, ids);
        for (UserIconInfoBean userIconInfoBean : userIconInfos) {
            long user = userIconInfoBean.getUserId();
            int flage = userIconInfoBean.getFlage();
            userFlagMap.put(user, flage);
            userId.add(user); 
        }
        List<UserAccount> userAccounts = GameUserService.instance.getUserAccount(groupId, userId);
        for (UserAccount userAccount : userAccounts) {
            int serverId = userAccount.getServerId();
            long usrerId = userAccount.getId();
            int flag = userFlagMap.get(usrerId);
            Map params = new HashMap();
            params.put("token", GMToolServerProtocol.gmtool_token);
            params.put("id", String.valueOf(usrerId));
            if(flag == 0){
               type = 5; 
            }else{
               type = 6;
            }
            params.put("type", type);
            String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
            String result = ServerUtility.call(url, "/api2/gmDeleteById", JsonUtils.toString(params).getBytes());
            LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmDeleteById"), JsonUtils.toString(params), result);
            if (result != null) {
                Map map = JsonUtils.fromStringToMap(result);
                if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                    return "true";
                } else {
                    throw new Exception("delete data from server error:" + result);
                }
            } else {
                throw new Exception("delete data from server error, result is null");
            }
        }
        return "false";
    }
    
    
    
    @RPCMethodAnnotation(name = "exchange_user", params = "group_id;uid;targetUid;isCheck")
    public Map exchangeUser(int workGroup, String userId, String targetUserId, boolean isCheck) throws Exception {
        Map map = new HashMap();
        String result = GameUserService.instance.exchangeUser(workGroup, Long.parseLong(userId), Long.parseLong(targetUserId), isCheck);
        map.put("rdesc:", result);
        return map;
    }

    @RPCMethodAnnotation(name = "add_new_server_user", params = "group_id;max_count;server_type", auth = true)
    public List<Map> addNewUserMaxCount(int groupId, int maxCount, int serverType) throws Exception {
        GameUserService.instance.addNewServerUserLimit(groupId, serverType, maxCount);
        List<Map> list = GameUserService.instance.getNewServerUserLimit(groupId);
        return list;
    }

    @RPCMethodAnnotation(name = "update_new_server_user", params = "group_id;id;max_count;server_type", auth = true)
    public List<Map> updateNewUserMaxCount(int groupId, int id, int maxCount, int serverType) throws Exception {
        GameUserService.instance.updateNewServerUserLimit(groupId, id, serverType, maxCount);
        List<Map> list = GameUserService.instance.getNewServerUserLimit(groupId);
        return list;
    }

    @RPCMethodAnnotation(name = "delete_new_server_user", params = "group_id;id", auth = true)
    public List<Map> deleteNewUserMaxCount(int groupId, int id) throws Exception {
        GameUserService.instance.deleteNewServerUserLimit(groupId, id);
        List<Map> list = GameUserService.instance.getNewServerUserLimit(groupId);
        return list;
    }

    @RPCMethodAnnotation(name = "get_new_server_user", params = "group_id;", auth = true)
    public List<Map> getNewUserMaxCount(int groupId) throws Exception {
        List<Map> list = GameUserService.instance.getNewServerUserLimit(groupId);
        return list;
    }

    @RPCMethodAnnotation(name = "clear_ios_apn", params = "group_id;user_id;", auth = true)
    public void clearIOSApn(int groupId, String userIds) throws Exception {
        GameUserService.instance.clearIosApn(groupId, userIds);
    }
    
    /**
     * 清理清除联盟描述
     * @param groupId
     * @param userIds
     * @throws Exception
     */
    @RPCMethodAnnotation(name = "clear_alliance_des", params = "group_id;a_id;", auth = true)
    public void clearAllianceDes(int groupId, String aids) throws Exception {
        GameUserService.instance.clearAllianceDes(groupId, aids);
    }
    @RPCMethodAnnotation(name = "delete_user_message", params = "group_id;user_id;", auth = true)
    public Map deleteUserMessage(int groupId, String ids) throws Exception {
        Map resultMap = new HashMap();
        Map<String, List<Long>> errorMap = new HashMap<String, List<Long>>();
        List<Long> userIds = new ArrayList<Long>();
        String[] alids = StringUtils.split(ids, GMToolServerProtocol.joinSpliter);
        for (String id : alids) {
            if (!StringUtils.isEmpty(id)) {
                userIds.add(Long.parseLong(id));
            }
        }
        List<UserAccount> userList = GameUserService.instance.getUserAccount(groupId, userIds);
        Map<Integer, List<Long>> idMap = GameUserService.instance.getUserServers(userList);
        for (Entry<Integer, List<Long>> entry : idMap.entrySet()) {
            try {
                Map params = new HashMap();
                params.put("users", entry.getValue());
                params.put("token", GMToolServerProtocol.gmtool_token);
                String url = WorkingGroupManager.instance.getGameServerUrl(groupId, entry.getKey());
                String result = ServerUtility.call(url, "/api2/gmDeleteUserChatMsg", JsonUtils.toString(params).getBytes());
                Map rMap = JsonUtils.fromStringToMap(result);
                if (!rMap.containsKey("succ") || !(Boolean) rMap.get("succ")) {
                    throw new Exception("delete data from server error:" + result);
                } else {
                    LoggerService.debug("delete user message success,server=" + entry.getKey() + " users=" + JsonUtils.toString(entry.getValue()));
                }
            } catch (Exception e) {
                LoggerService.logError("delete user message error,server=" + entry.getKey() + " users=" + JsonUtils.toString(entry.getValue()), e);
                errorMap.put("s" + entry.getKey(), entry.getValue());
            }

        }

        if (!errorMap.isEmpty()) {
            resultMap.put("status", false);
            resultMap.put("failed", JsonUtils.toString(errorMap));
        } else {
            resultMap.put("status", true);
        }
        return resultMap;
    }

    @RPCMethodAnnotation(name = "get_snapshot", params = "group_id;server_id;uid;time", auth = true)
    public Map getSnapshot(int groupId, int serverId, long userId, long time) throws Exception {
        Map resultMap = new HashMap();
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("id", userId);
        param.put("time", time);
        param.put("token", GMToolServerProtocol.gmtool_token);
        // resultMap.put("data", this.getTestData());
        // if (resultMap != null) {
        // return resultMap;
        // }
        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);

        String result = ServerUtility.call(url, "/api2/gmGetSnapshot", JsonUtils.toString(param).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmGetSnapshot"), JsonUtils.toString(param), result);

        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                List<Map> resultList = new ArrayList<Map>();
                List<Map> list = (List<Map>) map.get("data");
                for (Map cmap : list) {
                    String userDataStr = (String) cmap.get("name");
                    if (userDataStr != null) {
                        String xmlStr = getObjectXML(userDataStr);
                        if (xmlStr != null) {
                            cmap.put("user", xmlStr);
                            resultList.add(cmap);
                        }
                    }

                }
                resultMap.put("data", resultList);

            } else {
                throw new Exception("get snapshot error:" + result);
            }
        } else {
            throw new Exception("get snapshot error, result is null");
        }
        return resultMap;
    }

    @RPCMethodAnnotation(name = "rollback", params = "group_id;server_id;uid;time;", auth = true)
    public void rollback(int groupId, int serverId, long userId, long time) throws Exception {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("ids", userId);
        param.put("time", time);
        param.put("token", GMToolServerProtocol.gmtool_token);
        Map resultMap = new HashMap();
        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);

        String result = ServerUtility.call(url, "/api2/gmRollBack", JsonUtils.toString(param).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmRollBack"), JsonUtils.toString(param), result);

        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                resultMap.put("data", map.get("data"));
            } else {
                throw new Exception("roll back error:" + result);
            }
        } else {
            throw new Exception("roll back, result is null");
        }

    }

    @RPCMethodAnnotation(name = "bind_invite", params = "group_id;server_id;user_id;invitor", auth = true)
    public String bindInvie(int groupId, int serverId, long userId, long invitor) throws Exception {

        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
        Map params = new HashMap();
        params.put("invitor", invitor);
        params.put("target_usre", userId);
        params.put("token", GMToolServerProtocol.gmtool_token);
        String result = ServerUtility.call(url, "/api2/gmBindInvite", JsonUtils.toString(params).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmBindInvite"), JsonUtils.toString(params), result);
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                return "true";
            } else {
                throw new Exception("bind_invite error:" + result);
            }
        } else {
            throw new Exception("bind_invite error, result is null");
        }
    }

    private String getObjectXML(String data) {
        try {
            BASE64Decoder decoder = new BASE64Decoder();
            byte[] userDataBytes = decoder.decodeBuffer(data);
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(userDataBytes);
            ObjectInputStream out = new ObjectInputStream(byteArrayInputStream);
            UserData userData = (UserData) out.readObject();
            XStream xstream = new XStream(new Dom4JDriver());
            String string = xstream.toXML(userData);
            return string;
        } catch (Exception e) {
            LoggerService.logError("from string to XML error. string:" + data, e);
            return null;
        }

    }

    @RPCMethodAnnotation(name = "query_taiqi_user", params = "group_id;user_id;user_name?;taiqi_user_id?", auth = true)
    public List<Map> queryTaiqiUser(int groupId, long userId, String userName, String channelUserId) throws Exception {

        return GameUserService.instance.queryTaiqiChannelUser(groupId, channelUserId, userId, userName);
    }

    @RPCMethodAnnotation(name = "change_taiqi_channel_user", params = "group_id;user_id;taiqi_user_id", auth = true)
    public void setTaiqiChannelUser(int groupId, long userId, String channelUserId) throws Exception {

        GameUserService.instance.bindTaiqiChannelUser(groupId, channelUserId, userId);
    }
    
    
    /**
     * 作用：账号由当前服务器转到目标服务器上，gmtool上使用
     * userId：用户账号id
     * serverId：目标服务器的id
     * groupId：区号
     * */
    @RPCMethodAnnotation(name ="gmChangeServer", params = "userId;serverId;groupId", auth = true)
    public Map gmChangeServer(long userId, int serverId,int groupId) throws Exception {
        Map mapResult=new HashMap();
        UserAccount user = GameUserService.instance.getUserAccount(groupId, userId);
        if(user==null){
            mapResult.put("status", false);
            mapResult.put("desc", "跳服失败！原因：该用户不存在");
            return mapResult;
        }
        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, user.getServerId());
        Map params = new HashMap();
        params.put("user", userId);
        params.put("server", serverId);
        params.put("token", GMToolServerProtocol.gmtool_token);
        String result = ServerUtility.call(url, "/api2/gmChangeServer", JsonUtils.toString(params).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmChangeServer"), JsonUtils.toString(params), result);  
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                mapResult.put("status", true);
                mapResult.put("desc", "跳服成功");
                return mapResult;
            } else {
                throw new Exception("bind_invite error:" + result);
            }
        } else {
            throw new Exception("bind_invite error, result is null");
        }
    }
    
    /**
     * 福利账号绑定月卡
     * */
    @RPCMethodAnnotation(name="bindMonthCard",params="group_id;accountIds")
    public Map bindMonthCard(int groupId,String accountId) throws Exception {
        List<Long> userIds = new ArrayList<Long>();
        
        Map<String,List<String>> mapResult=new HashMap<String,List<String>>();
        List<String>list=new ArrayList<String>();
        mapResult.put("desc", list);
        
        for (String v : accountId.split(",")){
            userIds.add(Long.parseLong(v));
        }
        List<UserAccount>  userList = GameUserService.instance.getUserAccount(groupId, userIds);
        Map<Integer, List<Long>> listMap=null;
        try {      
            listMap = GameUserService.instance.getUserServers(userList);
            list.add("按服务器分组结果："+JsonUtils.toString(listMap));
            for(Entry<Integer, List<Long>> entry:listMap.entrySet()){
                String url = WorkingGroupManager.instance.getGameServerUrl(groupId, entry.getKey());
                Map params = new HashMap();
                params.put("uid", entry.getValue());
                params.put("token", GMToolServerProtocol.gmtool_token);
                String result= ServerUtility.call(url, "/api2/gmAddMonthCard", JsonUtils.toString(params).getBytes());
                LoggerService.info("bindMonthCard response is {}",result);
                list.add(result);
            }
        } catch (Exception e) {
            LoggerService.logError("bindmonthCard",e);
            list.add("异常信息："+e.getMessage());
            return mapResult;
        }
        return mapResult;
    }
    
    
    /**
     * 福利账号绑定月卡
     * */
    @RPCMethodAnnotation(name="bindMonthCardbattlepass",params="group_id;accountIds;activitid")
    public Map bindMonthCardBattlepass(int groupId,String accountId,String activitid) throws Exception {
        List<Long> userIds = new ArrayList<Long>();
        
        Map<String,List<String>> mapResult=new HashMap<String,List<String>>();
        List<String>list=new ArrayList<String>();
        mapResult.put("desc", list);
        
        for (String v : accountId.split(",")){
            userIds.add(Long.parseLong(v));
        }
        List<UserAccount>  userList = GameUserService.instance.getUserAccount(groupId, userIds);
        Map<Integer, List<Long>> listMap=null;
        try {      
            listMap = GameUserService.instance.getUserServers(userList);
            for(Entry<Integer, List<Long>> entry:listMap.entrySet()){
                String url = WorkingGroupManager.instance.getGameServerUrl(groupId, entry.getKey());
                Map params = new HashMap();
                params.put("uid", entry.getValue());
                params.put("a_id", Long.valueOf(activitid));
                params.put("token", GMToolServerProtocol.gmtool_token);
                String result= ServerUtility.call(url, "/api2/gmAddBattlePass", JsonUtils.toString(params).getBytes());
                LoggerService.debug("bindMonthCardlepass response is {}",result);
                list.add(result);
            }
        } catch (Exception e) {
            LoggerService.logError("bindmonthCard",e);
            list.add("异常信息："+e.getMessage());
            return mapResult;
        }
        return mapResult;
    }
    
    @RPCMethodAnnotation(name = "get_user_devices", params = "group_id;user_id", auth = true)
    public List<Map> getUserDevices(int groupId, long userId) throws Exception {
       return GameUserService.instance.getThreeDayLoginDeviceAndTrustDevice(groupId,userId);
    }
    
    @RPCMethodAnnotation(name = "add_user_trust_device", params = "group_id;user_id;device_id;trust_type", auth = true)
    public void addUserTrustDevice(int groupId, long userId, String deviceId, int trustType) throws Exception {
        GameUserService.instance.addUserTrustDevice(groupId, userId, deviceId, trustType);
    }
    @RPCMethodAnnotation(name = "remove_user_trust_device", params = "group_id;user_id;device_id;trust_type", auth = true)
    public void removeUserTrustDevice(int groupId, long userId, String deviceId,int trustType) throws Exception {
        GameUserService.instance.deleteUserTrustDevice(groupId, userId, deviceId, trustType);
    }
    
    @RPCMethodAnnotation(name = "query_doubted_list", params = "group_id", auth = true)
    public List<Map<String,String>> queryDoubtedList(int groupId) throws Exception {
        List<GameServer> gameServers = CustomQueryGroupManager.instance.getDefaultWorkingGroup().getGameServers();
        String serverIds = "";
        for(GameServer server:gameServers){
            if(server.getGameServerId()<=0){
                continue;
            }
            if(serverIds.length()>0){
                serverIds = serverIds+",";
            }
            serverIds = serverIds +server.getGameServerId();            
        }
       
        Map conditions = new HashMap();      
      
        QueryData data = CustomQueryService.instance.queryData(CustomQueryConfigManager.query_doubted_list, serverIds, conditions);
        return data.getMapList();
    }
   
    @RPCMethodAnnotation(name = "doubted_ban_user", params = "group_id;user_id;reason;", auth = true)
    public void globalBanDoubtedUser(int groupId,  String userIds,  String reason) throws Exception {
        globalBanUser(groupId, 0, "user_id", userIds, -1, true, 0, reason, -1, false, "{}", "{}");
        //  GameUserService.instance.banUser(groupId, 0, "user_id", userIds, -1, 0, -1, reason);
       
    }
    
    /**
     * @throws Exception */
    @RPCMethodAnnotation(name="openServer",params="group_id;server_id;server_type;trust_device;filter_chat")
    public void openServer(int workingGroupId,int serverId,int serverType, boolean trustDevice, boolean filter_chat) throws Exception{
       GameUserService.instance.openNewServer(workingGroupId, serverId, serverType,trustDevice,filter_chat);
        
    }
    static boolean isRunning = false;
    @RPCMethodAnnotation(name = "import_payment_merge_record", params = "", auth = false)
    public void importMergeRecord() throws Exception {
       String[][] merges = new String[][]{
               //{"280","233,298"},
//               {"235","253,318"},
//               {"260","237"},
//               {"263","240,220"},
//               {"252","239,256"},
//               {"245","362,225"},
//               {"221","284,304"},
//               {"228","279,374"},
//               {"315","367,328,243"},
//               {"307","226,289,313"},
//               {"273","343,232,259"},
//               {"395","319,339,380"},
//               {"308","269,290,412"},
//               {"352","223,247,349"},
//               {"292","230,272,296"},
//               {"301","277,303,357"},
//               {"293","275,322,325"},
//               {"486","418,423,450"},
//               {"436","435,466,407"},
//               {"483","454,451,496,469"},
//               {"446","286,310,427"},
//               {"249","267,335,389"},
//               {"330","265,442,492"},
//               {"488","456,465,477"},
//               {"425","474,479,431"},
//               {"460","401,458,439"},
//               {"501","481,509"},
//               {"546","559,552"},
//               {"513","527,539,525"},
//               {"618","609,595"},
//               {"641","521,581,538"},
//               {"207","588,217,443"},
//               {"208","575,218,283"},
//               {"567","516,503,533"},
//               {"650","626,602,634"},
//               {"154","140,222"},
//               {"93","54,48"},
//               {"75","59,11"},
//               {"1","8,7"},
//               {"64","13,20"},
//               {"94","182,101"},
//               {"108","142,258"},
//               {"261","185,227"},
//               {"4","2,34"},
//               {"27","10,25"},
//               {"35","33,50"}
               };
       if(!isRunning){
           isRunning = true;
           try{
           for(String[] arg:merges){
               int targetId = Integer.parseInt(arg[0]);
              String sourceStr = arg[1];
              String[] sourceArr = sourceStr.split(",");
              for(String s:sourceArr){
                  int sourceId = Integer.parseInt(s);
                  Future future =  ScheduleEventManager.instance.exeuteCallEvent(new ImportDataEvent(sourceId,targetId));
                  future.get();
              }
               
               
           }
           }catch(Exception e){
               LoggerService.logError("insert record  error:", e);
           }
       }
       
    }
    
    @RPCMethodAnnotation(name ="gmChangeServer2", params = "userIds;serverId;groupId", auth = true)
    public Map gmChangeServer2(String userIds, int serverId,int groupId) throws Exception {
        Map mapResult=new HashMap();
        List<Long> uidList = new ArrayList<Long>();
        String[] idArray = userIds.split(",");
        for(String idStr:idArray){
            if(!StringUtils.isEmpty(idStr)){
                uidList.add(new Long(idStr));  
            }
            
        }
        List<String> resultMapList = new ArrayList<String>();
        List<UserAccount> userList = GameUserService.instance.getUserAccount(groupId, uidList);
        for(UserAccount user:userList){
            String url = WorkingGroupManager.instance.getGameServerUrl(groupId, user.getServerId());
            url ="";
            Map params = new HashMap();
            params.put("user", user.getId());
            params.put("server", serverId);
            params.put("token", GMToolServerProtocol.gmtool_token);
            String result = ServerUtility.call(url, "/api2/gmChangeServer", JsonUtils.toString(params).getBytes());
            LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmChangeServer"), JsonUtils.toString(params), result);  
            resultMapList.add(result);
           /* if (result != null) {
                Map map = JsonUtils.fromStringToMap(result);
                if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                    mapResult.put("status", true);
                    mapResult.put("desc", "跳服成功");
                    return mapResult;
                } else {
                    throw new Exception("bind_invite error:" + result);
                }
            } else {
                throw new Exception("bind_invite error, result is null");
            }*/
            
            
        }
        mapResult.put("res",resultMapList);
        LoggerService.debug("changer server:"+JsonUtils.toString(resultMapList));
        return mapResult;
        
    }
    
    @RPCMethodAnnotation(name ="gmChangeServerTmp", params = "userIds;serverId", auth = false)
    public Map gmChangeServerTmp(String userIds, int serverId) throws Exception {
        Map mapResult=new HashMap();
        List<Long> uidList = new ArrayList<Long>();
        String userIds2="26495462,26495490,26495740,26495842,26496041,26496063,26496065,26496115,26496150,26496178,26496211,26496276,26496279,26496318,26496323,26496390,26496400,26496434,26496447,26496453,26496487,26496510,26496540,26496550,26496583,26496587,26496601,26496607,26496614,26496659,26496660,26496754,26496756,26496769,26496806,26496818,26496830,26496879,26496890,26496923,26496963,26497003,26497037,26497046,26497047,26497120,26497130,26497135,26497148,26497153,26497155,26497161,26497169,26497180,26497199,26497237,26497252,26497253,26497255,26497272,26497284,26497289,26497302,26497315,26497318,26497326,26497361,26497381,26497392,26497433,26497450,26497452,26497468,26497472,26497474,26497476,26497485,26497489,26497497,26497503,26497515,26497523,26497536,26497548,26497552,26497560,26497616,26497651,26497653,26497661,26497667,26497701,26497743,26497753,26497768,26497782,26497786,26497788,26497803,26497804,26497814,26497833,26497838,26497843,26497851,26497885,26497894,26497910,26497915,26497919,26497925,26497932,26497965,26497970,26497973,26498019,26498031,26498078,26498085,26498091,26498099,26498101,26498105,26498107,26498113,26498123,26498127,26498152,26498155,26498168,26498171,26498176,26498179,26498215,26498217,26498226,26498238,26498240,26498262,26498264,26498271,26498275,26498281,26498285,26498290,26498292,26498293,26498300,26498309,26498321,26498345,26498355,26498369,26498381,26498384,26498387,26498388,26498407,26498408,26498435,26498454,26498473,26498494,26498495,26498507,26498518,26498520,26498554,26498565,26498588,26498589,26498609,26498625,26498659,26498671,26498672,26498678,26498681,26498713,26498722,26498725,26498733,26498756,26498757,26498784,26498791,26498802,26498813,26498822,26498823,26498827,26498829,26498854,26498860,26498864,26498865,26498878,26498881,26498884,26498893,26498896,26498908,26498918,26498930,26498953,26498969,26498980,26498982,26498992,26499036,26499037,26499040,26499046,26499133,26499184,26499197,26499198,26499226,26499229,26499230,26499240,26499242,26499254,26499264,26499276,26499295,26499326,26499336,26499356,26499407,26499414,26499435,26499451,26499452,26499473,26499492,26499537,26499545,26499551,26499554,26499563,26499576,26499596,26499615,26499616,26499638,26499643,26499663,26499671,26499680,26499684,26499698,26499719,26499726,26499731,26499733,26499746,26499764,26499770,26499785,26499799,26499800,26499804,26499808,26499810,26499820,26499824,26499837,26499844,26499846,26499855,26499882,26499948,26499959,26499969,26499982,26499993,26500032,26500049,26500055,26500079,26500123,26500130,26500145,26500155,26500157,26500175,26500189,26500202,26500216,26500220,26500222,26500225,26500226,26500240,26500245,26500249,26500251,26500272,26500274,26500277,26500282,26500295,26500300,26500302,26500314,26500317,26500348,26500349,26500351,26500365,26500368,26500387,26500392,26500394,26500403,26500431,26500435,26500442,26500443,26500444,26500451,26500456,26500461,26500472,26500483,26500524,26500529,26500560,26500606,26500609,26500621,26500625,26500630,26500643,26500647,26500655,26500658,26500674,26500680,26500682,26500698,26500701,26500733,26500755,26500761,26500766,26500770,26500791,26500804,26500837,26500841,26500859,26500872,26500894,26500897,26500902,26500909,26500910,26500918,26500921,26500927,26500931,26500965,26500976,26500994,26501003,26501041,26501047,26501049,26501067,26501106,26501115,26501116,26501124,26501133,26501147,26501171,26501185,26501209,26501217,26501257,26501266,26501276,26501280,26501294,26501315,26501324,26501339,26501341,26501346,26501397,26501398,26501429,26501439,26501444,26501479,26501491,26501499,26501508,26501540,26501542,26501545,26501547,26501553,26501564,26501588,26501589,26501596,26501602,26501605,26501619,26501620,26501631,26501635,26501640,26501659,26501668,26501676,26501679,26501687,26501693,26501699,26501702,26501707,26501709,26501716,26501717,26501727,26501731,26501732,26501739,26501749,26501760,26501784,26501787,26501788,26501791,26501796,26501804,26501805,26501807,26501818,26501820,26501826,26501839,26501852,26501855,26501861,26501863,26501869,26501873,26501876,26501886,26501889,26501895,26501914,26501917,26501921,26501923,26501933,26501936,26501940,26501959,26501964,26501970,26502015,26502030,26502035,26502042,26502043,26502062,26502067,26502075,26502090,26502091,26502100,26502113,26502129,26502137,26502172,26502184,26502195,26502197,26502199,26502201,26502213,26502233,26502251,26502270,26502276,26502299,26502326,26502365,26502383,26502384,26502406,26502412,26502415,26502422,26502425,26502429,26502432,26502438,26502441,26502456,26502468,26502488,26502489,26502496,26502507,26502512,26502522,26502550,26502558,26502564,26502583,26502589,26502590,26502592,26502613,26502614,26502620,26502622,26502627,26502661,26502664,26502671,26502675,26502699,26502735,26502745,26502751,26502767,26502775,26502807,26502827,26502829,26502833,26502834,26502853,26502854,26502858,26502861,26502901,26502907,26502908,26502919,26502924,26502944,26502949,26502962,26502968,26502969,26502998,26503001,26503002,26503053,26503070,26503071,26503077,26503078,26503081,26503107,26503115,26503116,26503129,26503135,26503145,26503147,26503169,26503174,26503176,26503195,26503214,26503215,26503222,26503232,26503234,26503245,26503276,26503296,26503310,26503312,26503333,26503357,26503361,26503408,26503417,26503432,26503444,26503459,26503467,26503471,26503473,26503475,26503477,26503498,26503509,26503535,26503541,26503543,26503553,26503559,26503579,26503581,26503585,26503593,26503624,26503656,26503669,26503670,26503679,26503696,26503713,26503723,26503727,26503732,26503738,26503741,26503742,26503747,26503755,26503757,26503758,26503766,26503778,26503784,26503813,26503818,26503831,26503833,26503854,26503914,26503928,26503957,26503961,26503980,26503987,26503996,26504001,26504002,26504024,26504025,26504074,26504077,26504085,26504087,26504109,26504110,26504120,26504123,26504129,26504150,26504245,26504247,26504273,26504278,26504279,26504284,26504299,26504322,26504328,26504329,26504342,26504359,26504360,26504374,26504382,26504423,26504433,26504443,26504465,26504476,26504481,26504490,26504493,26504526,26504540,26504544,26504560,26504563,26504568,26504573,26504584,26504590,26504601,26504606,26504625,26504648,26504687,26504704,26504717,26504726,26504741,26504748,26504757,26504762,26504763,26504786,26504788,26504814,26504877,26504878,26504884,26504906,26504908,26504929,26504933,26504941,26504958,26504999,26505002,26505012,26505023,26505036,26505047,26505062,26505069,26505079,26505096,26505140,26505148,26505171,26505174,26505177,26505181,26505184,26505196,26505216,26505223,26505225,26505230,26505233,26505254,26505257,26505280,26505298,26505314,26505318,26505326,26505328,26505335,26505340,26505347,26505357,26505362,26505382,26505392,26505415,26505426,26505429,26505435,26505442,26505449,26505460,26505476,26505490,26505504,26505514,26505515,26505519,26505520,26505537,26505545,26505553,26505568,26505579,26505587,26505599,26505600,26505604,26505605,26505615,26505630,26505675,26505683,26505696,26505706,26505711,26505721,26505725,26505783,26505784,26505818,26505839,26505847,26505875,26505877,26505909,26505911,26505912,26505918,26505925,26505931,26505935,26505940,26505953,26505959,26505962,26505989,26505996,26505997,26506003,26506032,26506035,26506053,26506071,26506076,26506089,26506104,26506105,26506126,26506133,26506141,26506152,26506156,26506159,26506160,26506165,26506174,26506191,26506198,26506214,26506221,26506231,26506245,26506253,26506258,26506290,26506305,26506326,26506330,26506334,26506338,26506343,26506359,26506363,26506377,26506380,26506394,26506412,26506416,26506427,26506438,26506457,26506478,26506482,26506483,26506488,26506503,26506508,26506519,26506522,26506528,26506533,26506536,26506546,26506552,26506569,26506572,26506578,26506585,26506603,26506633,26506638,26506641,26506657,26506667,26506673,26506684,26506688,26506691,26506729,26506730,26506732,26506738,26506751,26506756,26506760,26506765,26506774,26506787,26506794,26506803,26506822,26506851,26506855,26506861,26506863,26506885,26506892,26506895,26506938,26506943,26506953,26506970,26506971,26506972,26506989,26506994,26507007,26507010,26507018,26507034,26507035,26507055,26507057,26507060,26507063,26507072,26507086,26507087,26507106,26507114,26507118,26507125,26507127,26507135,26507138,26507148,26507153,26507157,26507159,26507162,26507166,26507169,26507185,26507203,26507209,26507214,26507221,26507234,26507245,26507247,26507260,26507263,26507264,26507268,26507279,26507295,26507310,26507312,26507313,26507324,26507348,26507353,26507354,26507365,26507366,26507378,26507390,26507391,26507398,26507401,26507402,26507411,26507420,26507422,26507435,26507440,26507449,26507455,26507508,26507515,26507529,26507568,26507614,26507652,26507663,26507664,26507675,26507690,26507692,26507708,26507763,26507767,26507778,26507781,26507784,26507785,26507786,26507795,26507806,26507817,26507822,26507838,26507851,26507867,26507882,26507885,26507890,26507904,26507905,26507911,26507937,26507938,26507947,26507951,26507956,26507969,26507982,26507995,26508001,26508002,26508012,26508019,26508020,26508022,26508025,26508026,26508038,26508047,26508065,26508071,26508077,26508082,26508092,26508116,26508118,26508144,26508148,26508169,26508174,26508200,26508211,26508212,26508224,26508228,26508236,26508245,26508247,26508250,26508260,26508272,26508285,26508287,26508290,26508298,26508306,26508312,26508313,26508363,26508386,26508398,26508403,26508413,26508418,26508426,26508439,26508449,26508466,26508472,26508477,26508478,26508483,26508491,26508501,26508506,26508514,26508517,26508520,26508538,26508547,26508550,26508564,26508578,26508622,26508631,26508642,26508643,26508662,26508666,26508676,26508685,26508688,26508700,26508713,26508720,26508734,26508740,26508752,26508781,26508790,26508794,26508802,26508804,26508826,26508838,26508868,26508870,26508918,26508952,26508976,26508991,26508998,26509013,26509015,26509027,26509030,26509035,26509060,26509062,26509065,26509078,26509088,26509093,26509110,26509115,26509130,26509139,26509144,26509147,26509162,26509186,26509196,26509200,26509210,26509248,26509259,26509270,26509282,26509285,26509294,26509307,26509309,26509322,26509324,26509353,26509360,26509365,26509381,26509394,26509405,26509413,26509415,26509425,26509429,26509441,26509443,26509456,26509466,26509489,26509493,26509497,26509498,26509501,26509515,26509530,26509552,26509560,26509561,26509566,26509567,26509569,26509570,26509591,26509604,26509610,26509612,26509618,26509621,26509644,26509649,26509661,26509672,26509719,26509734,26509744,26509763,26509773,26509776,26509791,26509793,26509795,26509810,26509828,26509837,26509840,26509845,26509855,26509876,26509883,26509889,26509897,26509904,26509914,26509920,26509970,26509975,26509976,26509988,26510064,26510074,26510101,26510102,26510104,26510107,26510138,26510180,26510201,26510207,26510208,26510209,26510213,26510233,26510239,26510257,26510258,26510274,26510277,26510279,26510307,26510308,26510316,26510335,26510352,26510361,26510407,26510431,26510454,26510457,26510476,26510553,26510558,26510560,26510580,26510603,26510606,26510607,26510636,26510675,26510683,26510684,26510692,26510732,26510759,26510802,26510809,26510818,26510829,26510830,26510845,26510856,26510875,26510883,26510894,26510896,26510901,26510928,26510931,26510953,26510955,26510956,26510966,26510967,26510971,26510992,26511001,26511026,26511031,26511035,26511041,26511043,26511046,26511061,26511070,26511077,26511083,26511095,26511116,26511120,26511123,26511124,26511130,26511138,26511139,26511141,26511142,26511150,26511164,26511169,26511192,26511198,26511205,26511211,26511229,26511248,26511249,26511260,26511268,26511288,26511341,26511343,26511363,26511392,26511398,26511407,26511434,26511445,26511473,26511484,26511510,26511511,26511513,26511543,26511551,26511593,26511606,26511624,26511635,26511638,26511641,26511686,26511701,26511702,26511721,26511734,26511753,26511754,26511772,26511789,26511843,26511863,26511889,26511890,26511929,26511983,26512014,26512017,26512026,26512134,26512138,26512140,26512148,26512149,26512159,26512166,26512171,26512185,26512192,26512196,26512218,26512219,26512224,26512227,26512232,26512241,26512249,26512250,26512256,26512273,26512275,26512276,26512280,26512281,26512282,26512293,26512307,26512333,26512335,26512345,26512361,26512364,26512373,26512383,26512393,26512412,26512422,26512425,26512446,26512456,26512459,26512466,26512471,26512477,26512483,26512484,26512493,26512498,26512516,26512541,26512563,26512565,26512569,26512573,26512579,26512614,26512617,26512620,26512621,26512625,26512632,26512651,26512663,26512669,26512678,26512692,26512700,26512704,26512724,26512730,26512750,26512751,26512756,26512771,26512782,26512793,26512794,26512798,26512799,26512800,26512808,26512815,26512820,26512828,26512837,26512859,26512862,26512869,26512879,26512880,26512885,26512896,26512910,26512922,26512929,26512931,26512949,26512951,26512953,26512960,26512966,26512977,26512981,26512989,26512994,26513001,26513002,26513012,26513028,26513037,26513038,26513042,26513049,26513051,26513061,26513073,26513088,26513095,26513111,26513116,26513118,26513130,26513148,26513152,26513155,26513163,26513170,26513200,26513267,26513269,26513282,26513283,26513291,26513298,26513306,26513330,26513357,26513392,26513402,26513436,26513462,26513508,26513513,26513530,26513531,26513535,26513543,26513552,26513561,26513563,26513582,26513595,26513603,26513614,26513622,26513639,26513653,26513656,26513666,26513667,26513673,26513694,26513737,26513751,26513765,26513773,26513784,26513788,26513811,26513830,26513833,26513849,26513856,26513857,26513865,26513878,26513900,26513912,26513918,26513934,26513940,26513944,26513953,26513959,26513972,26513991,26513996,26514014,26514033,26514064,26514067,26514073,26514077,26514080,26514090,26514094,26514114,26514123,26514146,26514148,26514161,26514167,26514171,26514188,26514193,26514195,26514217,26514224,26514233,26514238,26514244,26514274,26514279,26514280,26514287,26514298,26514307,26514321,26514327,26514328,26514336,26514338,26514341,26514349,26514350,26514370,26514375,26514376,26514381,26514384,26514388,26514408,26514426,26514431,26514448,26514453,26514461,26514464,26514467,26514468,26514517,26514530,26514546,26514553,26514556,26514566,26514567,26514584,26514598,26514600,26514601,26514602,26514609,26514613,26514614,26514619,26514622,26514627,26514638,26514645,26514651,26514653,26514699,26514716,26514739,26514752,26514757,26514768,26514773,26514789,26514793,26514797,26514810,26514812,26514813,26514822,26514831,26514858,26514861,26514866,26514867,26514875,26514880,26514888,26514889,26514897,26514908,26514922,26514932,26514943,26514945,26514955,26514959,26514964,26514965,26514968,26514973,26514979,26514988,26515006,26515010,26515017,26515019,26515020,26515024,26515028,26515032,26515038,26515039,26515050,26515059,26515064,26515081,26515084,26515100,26515104,26515136,26515137,26515138,26515144,26515145,26515166,26515188,26515193,26515208,26515215,26515217,26515222,26515236,26515238,26515249,26515251,26515255,26515256,26515258,26515259,26515260,26515265,26515269,26515276,26515280,26515296,26515297,26515302,26515311,26515320,26515332,26515340,26515343,26515352,26515367,26515369,26515377,26515381,26515386,26515388,26515403,26515419,26515438,26515448,26515460,26515467,26515472,26515476,26515484,26515491,26515495,26515533,26515538,26515554,26515559,26515563,26515566,26515572,26515584,26515587,26515588,26515589,26515591,26515598,26515607,26515618,26515620,26515633,26515646,26515656,26515659,26515673,26515676,26515688,26515690,26515704,26515706,26515710,26515711,26515720,26515721,26515724,26515732,26515739,26515747,26515748,26515752,26515753,26515762,26515778,26515780,26515784,26515787,26515788,26515792,26515802,26515808,26515831,26515835,26515839,26515845,26515849,26515850,26515863,26515870,26515876,26515878,26515879,26515889,26515893,26515905,26515908,26515912,26515918,26515928,26515946,26515948,26515955,26515958,26515959,26515960,26515964,26515967,26515969,26515973,26515976,26515985,26515986,26515995,26515996,26516001,26516006,26516023,26516024,26516026,26516030,26516043,26516052,26516057,26516076,26516080,26516082,26516085,26516089,26516092,26516105,26516116,26516125,26516131,26516132,26516153,26516162,26516173,26516175,26516176,26516182,26516194,26516195,26516202,26516203,26516208,26516213,26516225,26516244,26516251,26516257,26516270,26516272,26516278,26516287,26516297,26516308,26516317,26516332,26516339,26516348,26516355,26516366,26516372,26516377,26516392,26516396,26516411,26516419,26516421,26516426,26516436,26516444,26516445,26516450,26516451,26516465,26516475,26516496,26516499,26516502,26516513,26516522,26516525,26516531,26516562,26516564,26516576,26516579,26516583,26516592,26516615,26516617,26516624,26516628,26516639,26516640,26516641,26516642,26516647,26516649,26516651,26516652,26516654,26516660,26516662,26516689,26516691,26516694,26516742,26516745,26516746,26516759,26516764,26516765,26516783,26516787,26516788,26516803,26516818,26516827,26516833,26516838,26516847,26516848,26516854,26516858,26516872,26516887,26516893,26516902,26516904,26516915,26516918,26516924,26516925,26516928,26516931,26516941,26516944,26516951,26516954,26516972,26516977,26516978,26516981,26516982,26516983,26516984,26516989,26516991,26516996,26517011,26517023,26517033,26517038,26517040,26517053,26517054,26517066,26517070,26517071,26517081,26517083,26517093,26517096,26517100,26517104,26517105,26517114,26517117,26517122,26517153,26517157,26517171,26517173,26517178,26517179,26517184,26517188,26517189,26517195,26517201,26517206,26517216,26517218,26517224,26517228,26517238,26517246,26517263,26517266,26517284,26517288,26517302,26517310,26517328,26517336,26517339,26517342,26517378,26517382,26517385,26517389,26517393,26517403,26517413,26517415,26517423,26517432,26517434,26517436,26517437,26517440,26517442,26517443,26517446,26517453,26517454,26517463,26517466,26517476,26517480,26517502,26517509,26517513,26517517,26517519,26517520,26517529,26517533,26517537,26517548,26517549,26517552,26517554,26517562,26517566,26517570,26517571,26517575,26517585,26517592,26517609,26517611,26517619,26517623,26517626,26517634,26517659,26517663,26517669,26517674,26517677,26517681,26517704,26517710,26517730,26517732,26517739,26517749,26517762,26517774,26517775,26517776,26517787,26517791,26517793,26517794,26517797,26517811,26517815,26517822,26517823,26517830,26517842,26517851,26517858,26517861,26517866,26517870,26517874,26517880,26517885,26517887,26517898,26517900,26517904,26517909,26517911,26517914,26517919,26517930,26517938,26517939,26517946,26517975,26517984,26518004,26518016,26518017,26518021,26518026,26518033,26518039,26518040,26518043,26518064,26518069,26518074,26518076,26518084,26518087,26518089,26518097,26518101,26518113,26518116,26518118,26518119,26518120,26518125,26518131,26518137,26518149,26518161,26518173,26518175,26518178,26518179,26518182,26518186,26518188,26518189,26518191,26518195,26518200,26518204,26518208,26518221,26518245,26518252,26518259,26518270,26518282,26518283,26518292,26518294,26518303,26518304,26518308,26518327,26518334,26518341,26518344,26518353,26518368,26518387,26518391,26518394,26518403,26518404,26518410,26518435,26518449,26518462,26518491,26518496,26518505,26518506,26518529,26518531,26518537,26518539,26518548,26518551,26518557,26518558,26518570,26518583,26518586,26518589,26518593,26518601,26518603,26518607,26518612,26518627,26518628,26518630,26518636,26518646,26518652,26518661,26518671,26518680,26518692,26518694,26518701,26518702,26518706,26518710,26518713,26518714,26518716,26518729,26518730,26518742,26518744,26518750,26518754,26518761,26518762,26518763,26518764,26518779,26518786,26518793,26518797,26518805,26518822,26518823,26518824,26518833,26518835,26518848,26518871,26518885,26518886,26518899,26518915,26518925,26518944,26518949,26518965,26518967,26518985,26518987,26518990,26518997,26519004,26519005,26519007,26519031,26519051,26519052,26519057,26519066,26519069,26519072,26519080,26519082,26519090,26519094,26519099,26519129,26519141,26519167,26519203,26519204,26519212,26519221,26519225,26519227,26519237,26519242,26519259,26519266,26519272,26519274,26519278,26519281,26519315,26519320,26519345,26519350,26519373,26519376,26519378,26519379,26519389,26519392,26519408,26519411,26519436,26519438,26519440,26519448,26519450,26519457,26519466,26519478,26519489,26519500,26519504,26519505,26519509,26519521,26519531,26519532,26519533,26519534,26519535,26519537,26519546,26519547,26519559,26519560,26519564,26519577,26519580,26519596,26519600,26519601,26519602,26519606,26519610,26519619,26519620,26519632,26519661,26519663,26519664,26519665,26519671,26519680,26519691,26519705,26519722,26519727,26519728,26519731,26519736,26519738,26519739,26519743,26519748,26519757,26519772,26519775,26519778,26519785,26519787,26519791,26519793,26519798,26519801,26519809,26519811,26519815,26519818,26519825,26519826,26519828,26519844,26519853,26519855,26519873,26519874,26519884,26519886,26519887,26519910,26519915,26519916,26519918,26519927,26519931,26519934,26519945,26519966,26519970,26519973,26519975,26519983,26519987,26519989,26519997,26520016,26520026,26520028,26520031,26520044,26520056,26520058,26520061,26520070,26520071,26520072,26520074,26520075,26520080,26520081,26520086,26520087,26520088,26520092,26520093,26520095,26520101,26520105,26520109,26520115,26520118,26520122,26520123,26520130,26520165,26520168,26520177,26520207,26520216,26520222,26520235,26520238,26520240,26520249,26520253,26520266,26520268,26520269,26520272,26520276,26520282,26520285,26520313,26520320,26520324,26520328,26520339,26520344,26520361,26520362,26520363,26520364,26520365,26520380,26520388,26520390,26520403,26520418,26520419,26520424,26520436,26520439,26520441,26520444,26520448,26520452,26520461,26520464,26520471,26520473,26520488,26520499,26520505,26520513,26520519,26520525,26520526,26520532,26520563,26520572,26520573,26520583,26520595,26520597,26520619,26520621,26520623,26520626,26520633,26520640,26520641,26520644,26520656,26520662,26520666,26520669,26520670,26520674,26520678,26520680,26520681,26520695,26520697,26520698,26520706,26520711,26520713,26520715,26520720,26520730,26520731,26520748,26520753,26520761,26520770,26520776,26520807,26520810,26520815,26520836,26520845,26520860,26520861,26520864,26520874,26520883,26520933,26520936,26520942,26520989,26520997,26520999,26521020,26521062,26521071,26521074,26521088,26521098,26521102,26521104,26521107,26521112,26521117,26521120,26521124,26521136,26521139,26521141,26521144,26521147,26521149,26521150,26521151,26521152,26521156,26521157,26521158,26521170,26521179,26521186,26521192,26521197,26521202,26521215,26521228,26521244,26521245,26521247,26521250,26521253,26521254,26521261,26521276,26521283,26521297,26521298,26521300,26521309,26521316,26521326,26521332,26521333,26521342,26521349,26521375,26521377,26521380,26521381,26521387,26521398,26521403,26521406,26521409,26521416,26521430,26521448,26521458,26521459,26521463,26521478,26521497,26521499,26521513,26521522,26521527,26521540,26521545,26521548,26521564,26521567,26521584,26521592,26521600,26521607,26521612,26521624,26521627,26521635,26521636,26521641,26521643,26521659,26521685,26521707,26521714,26521723,26521725,26521736,26521742,26521747,26521753,26521760,26521766,26521778,26521783,26521785,26521791,26521798,26521802,26521804,26521809,26521811,26521812,26521814,26521825,26521833,26521837,26521846,26521849,26521856,26521860,26521863,26521869,26521891,26521893,26521895,26521906,26521907,26521947,26521948,26521950,26521957,26521964,26521975,26521977,26521978,26521984,26521985,26521986,26521989,26521993,26521994,26521996,26521997,26522008,26522009,26522012,26522022,26522030,26522038,26522043,26522047,26522049,26522051,26522055,26522076,26522080,26522086,26522091,26522133,26522138,26522140,26522173,26522205,26522217,26522221,26522233,26522234,26522272,26522281,26522289,26522291,26522295,26522336,26522338,26522358,26522361,26522372,26522399,26522485,26522490,26522506,26522538,26522567,26522579,26522649,26522654,26522661,26522688,26522743,26522760,26522792,26522794,26522797,26522811,26522821,26522851,26522861,26522881,26522896,26522899,26522915,26522954,26522967,26522981,26523011,26523025,26523032,26523039,26523083,26523164,26523194,26523209,26523220,26523236,26523291,26523310,26523324,26523353,26523355,26523378,26523401,26523404,26523440,26523461,26523464,26523482,26523526,26523593,26523606,26523625,26523650,26523669,26523679,26523709,26523762,26523785,26523802,26523807,26523814,26523822,26523845,26523855,26523865,26523870,26523888,26523899,26523915,26523918,26523920,26523945,26523958,26523970,26524032,26524054,26524064,26524067,26524071,26524102,26524105,26524112,26524113,26524120,26524145,26524164,26524193,26524196,26524221,26524233,26524249,26524258,26524261,26524297,26524302,26524306,26524315,26524327,26524333,26524336,26524337,26524342,26524343,26524349,26524372,26524378,26524401,26524428,26524447,26524453,26524463,26524477,26524486,26524505,26524531,26524554,26524567,26524570,26524571,26524573,26524577,26524607,26524611,26524632,26524654,26524667,26524674,26524681,26524685,26524690,26524708,26524721,26524730,26524731,26524733,26524745,26524752,26524760,26524780,26524813,26524838,26524848,26524877,26524882,26524888,26524905,26524938,26524939,26524953,26524958,26524967,26524972,26524978,26524981,26524989,26525016,26525058,26525066,26525092,26525111,26525155,26525157,26525219,26525247,26525248,26525253,26525260,26525263,26525274,26525282,26525301,26525302,26525306,26525315,26525326,26525331,26525334,26525349,26525364,26525373,26525376,26525383,26525388,26525393,26525417,26525422,26525456,26525469,26525481,26525513,26525516,26525524,26525527,26525531,26525532,26525536,26525538,26525541,26525562,26525573,26525580,26525590,26525608,26525610,26525624,26525632,26525640,26525645,26525666,26525670,26525676,26525685,26525700,26525706,26525714,26525727,26525728,26525746,26525760,26525765,26525766,26525794,26525798,26525836,26525843,26525847,26525859,26525863,26525872,26525877,26525884,26525901,26525903,26525906,26525912,26525916,26525921,26525949,26525958,26525962,26525971,26525982,26525995,26526001,26526004,26526011,26526014,26526016,26526022,26526031,26526042,26526050,26526057,26526077,26526086,26526122,26526131,26526145,26526160,26526175,26526177,26526186,26526197,26526199,26526203,26526214,26526227,26526231,26526242,26526246,26526249,26526252,26526253,26526254,26526266,26526276,26526282,26526296,26526305,26526307,26526321,26526325,26526332,26526355,26526384,26526430,26526435,26526450,26526469,26526470,26526486,26526505,26526506,26526508,26526526,26526528,26526535,26526536,26526537,26526542,26526552,26526558,26526563,26526567,26526607,26526608,26526609,26526611,26526612,26526630,26526638,26526640,26526650,26526654,26526660,26526701,26526703,26526705,26526750,26526765,26526767,26526771,26526774,26526778,26526797,26526801,26526815,26526818,26526822,26526833,26526834,26526841,26526860,26526868,26526930,26526945,26526955,26526965,26526970,26526981,26526998,26527004,26527015,26527022,26527034,26527035,26527036,26527037,26527038,26527045,26527048,26527056,26527073,26527081,26527087,26527088,26527090,26527095,26527105,26527118,26527128,26527143,26527166,26527175,26527180,26527182,26527189,26527190,26527196,26527199,26527204,26527207,26527220,26527251,26527265,26527273,26527296,26527314,26527330,26527344,26527363,26527370,26527372,26527379,26527386,26527394,26527398,26527399,26527419,26527430,26527436,26527445,26527450,26527466,26527468,26527476,26527482,26527488,26527499,26527510,26527515,26527559,26527564,26527585,26527586,26527604,26527611,26527637,26527639,26527675,26527678,26527705,26527715,26527726,26527727,26527742,26527811,26527825,26527840,26527863,26527869,26527881,26527882,26527892,26527908,26527934,26527937,26527944,26527970,26528002,26528003,26528016,26528050,26528102,26528119,26528124,26528141,26528145,26528155,26528186,26528195,26528210,26528243,26528262,26528273,26528319,26528322,26528340,26528346,26528357,26528374,26528389,26528393,26528402,26528414,26528423,26528427,26528436,26528437,26528447,26528460,26528461,26528463,26528467,26528477,26528479,26528493,26528509,26528521,26528527,26528530,26528538,26528547,26528575,26528576,26528577,26528584,26528614,26528619,26528626,26528627,26528641,26528664,26528682,26528687,26528689,26528715,26528727,26528746,26528754,26528769,26528776,26528777,26528780,26528794,26528796,26528802,26528809,26528820,26528832,26528838,26528857,26528861,26528864,26528870,26528873,26528880,26528881,26528898,26528899,26528904,26528921,26528927,26528969,26528993,26528995,26529000,26529020,26529024,26529034,26529045,26529054,26529057,26529061,26529083,26529113,26529125,26529141,26529168,26529172,26529176,26529183,26529191,26529213,26529224,26529229,26529238,26529240,26529244,26529247,26529253,26529254,26529256,26529260,26529262,26529293,26529311,26529316,26529325,26529334,26529367,26529376,26529377,26529409,26529412,26529417,26529421,26529422,26529455,26529476,26529492,26529506,26529509,26529516,26529540,26529546,26529558,26529571,26529585,26529586,26529591,26529596,26529608,26529615,26529636,26529641,26529644,26529659,26529673,26529678,26529696,26529700,26529715,26529716,26529722,26529735,26529744,26529746,26529767,26529785,26529788,26529794,26529802,26529810,26529811,26529822,26529830,26529853,26529857,26529873,26529875,26529876,26529887,26529902,26529925,26529928,26529933,26529944,26529958,26529971,26529986,26529989,26529993,26529997,26530020,26530038,26530042,26530045,26530053,26530058,26530063,26530065,26530069,26530071,26530074,26530084,26530085,26530119,26530120,26530122,26530144,26530174,26530180,26530194,26530212,26530246,26530256,26530258,26530300,26530345,26530346,26530364,26530390,26530443,26530445,26530455,26530493,26530497,26530498,26530503,26530504,26530507,26530511,26530529,26530533,26530544,26530571,26530575,26530596,26530597,26530618,26530623,26530637,26530670,26530683,26530736,26530821,26530822,26530834,26530866,26530880,26530884,26530900,26530905,26530933,26530935,26530949,26530959,26530968,26531003,26531017,26531019,26531020,26531022,26531030,26531034,26531042,26531079,26531085,26531104,26531107,26531125,26531140,26531146,26531172,26531176,26531197,26531205,26531211,26531224,26531225,26531247,26531257,26531264,26531271,26531273,26531280,26531294,26531297,26531334,26531337,26531340,26531358,26531375,26531379,26531384,26531390,26531394,26531410,26531422,26531428,26531438,26531453,26531454,26531458,26531469,26531482,26531483,26531489,26531515,26531524,26531537,26531539,26531545,26531551,26531574,26531579,26531613,26531618,26531622,26531639,26531651,26531655,26531673,26531687,26531690,26531711,26531714,26531715,26531721,26531730,26531742,26531749,26531763,26531768,26531770,26531781,26531783,26531791,26531819,26531836,26531837,26531844,26531860,26531861,26531865,26531866,26531868,26531878,26531897,26531901,26531905,26531912,26531920,26531932,26531942,26531974,26531980,26531982,26531987,26531988,26531989,26532008,26532015,26532016,26532022,26532029,26532040,26532042,26532063,26532064,26532073,26532079,26532113,26532142,26532153,26532160,26532164,26532172,26532185,26532188,26532189,26532192,26532193,26532213,26532225,26532229,26532236,26532237,26532253,26532257,26532260,26532261,26532269,26532283,26532286,26532289,26532298,26532305,26532307,26532337,26532340,26532352,26532361,26532394,26532400,26532401,26532405,26532454,26532456,26532469,26532499,26532506,26532523,26532531,26532548,26532565,26532574,26532591,26532596,26532603,26532617,26532629,26532652,26532671,26532674,26532684,26532699,26532701,26532714,26532716,26532722,26532751,26532755,26532762,26532764,26532766,26532777,26532789,26532795,26532829,26532869,26532883,26532898,26532908,26532918,26532993,26533003,26533023,26533078,26533080,26533088,26533094,26533103,26533109,26533124,26533145,26533147,26533154,26533163,26533171,26533205,26533208,26533225,26533227,26533230,26533241,26533247,26533263,26533264,26533265,26533267,26533269,26533274,26533276,26533303,26533327,26533343,26533348,26533358,26533376,26533411,26533418,26533429,26533434,26533436,26533450,26533460,26533462,26533478,26533483,26533499,26533523,26533524,26533547,26533552,26533555,26533580,26533593,26533643,26533672,26533680,26533687,26533689,26533696,26533709,26533713,26533727,26533729,26533745,26533755,26533759,26533760,26533768,26533770,26533772,26533778,26533813,26533814,26533827,26533832,26533846,26533847,26533857,26533879,26533889,26533894,26533908,26533928,26533936,26533939,26533974,26533977,26533990,26533992,26534010,26534023,26534025,26534068,26534124,26534134,26534137,26534149,26534165,26534202,26534293,26534306,26534323,26534327,26534343,26534359,26534361,26534366,26534371,26534398,26534421,26534424,26534430,26534503,26534511,26534513,26534544,26534545,26534562,26534568,26534645,26534672,26534682,26534701,26534721,26534743,26534751,26534756,26534796,26534827,26534847,26534855,26534887,26534932,26534938,26534944,26534975,26534989,26535000,26535018,26535043,26535047,26535048,26535052,26535056,26535068,26535069,26535107,26535114,26535120,26535122,26535129,26535131,26535136,26535153,26535158,26535199,26535200,26535202,26535209,26535211,26535223,26535225,26535235,26535249,26535258,26535268,26535275,26535291,26535299,26535306,26535308,26535311,26535317,26535324,26535333,26535339,26535348,26535370,26535384,26535385,26535397,26535409,26535431,26535466,26535468,26535469,26535475,26535476,26535480,26535486,26535488,26535498,26535499,26535503,26535543,26535544,26535564,26535579,26535583,26535597,26535613,26535646,26535663,26535670,26535683,26535717,26535726,26535756,26535760,26535776,26535788,26535791,26535798,26535799,26535807,26535810,26535822,26535826,26535843,26535847,26535865,26535873,26535915,26535917,26535918,26535963,26535966,26535980,26536000,26536007,26536017,26536021,26536035,26536049,26536079,26536096,26536104,26536110,26536143,26536145,26536157,26536178,26536188,26536204,26536206,26536211,26536214,26536259,26536276,26536281,26536285,26536299,26536311,26536316,26536318,26536334,26536335,26536339,26536346,26536364,26536375,26536379,26536380,26536399,26536418,26536427,26536429,26536445,26536473,26536479,26536489,26536490,26536495,26536521,26536530,26536544,26536551,26536552,26536555,26536558,26536620,26536621,26536628,26536641,26536661,26536662,26536674,26536679,26536701,26536727,26536742,26536743,26536751,26536820,26536829,26536830,26536865,26536869,26536880,26536896,26536897,26536918,26536950,26536991,26537008,26537030,26537052,26537057,26537081,26537087,26537093,26537111,26537130,26537152,26537153,26537156,26537175,26537186,26537207,26537210,26537220,26537242,26537258,26537268,26537284,26537299,26537302,26537327,26537328,26537372,26537413,26537415,26537452,26537476,26537485,26537488,26537498,26537516,26537517,26537544,26537546,26537572,26537580,26537584,26537591,26537592,26537593,26537606,26537629,26537637,26537640,26537645,26537668,26537684,26537715,26537727,26537730,26537753,26537754,26537780,26537804,26537811,26537852,26537853,26537858,26537870,26537874,26537892,26537903,26537905,26537928,26537932,26537938,26537969,26538005,26538060,26538077,26538127,26538129,26538130,26538172,26538184,26538193,26538212,26538221,26538223,26538266,26538267,26538284,26538343,26538357,26538359,26538370,26538381,26538406,26538409,26538453,26538460,26538493,26538503,26538510,26538524,26538542,26538563,26538565,26538573,26538575,26538584,26538605,26538608,26538628,26538655,26538665,26538694,26538696,26538700,26538708,26538709,26538731,26538743,26538774,26538778,26538796,26538819,26538822,26538849,26538853,26538858,26538859,26538877,26538884,26538932,26538942,26538948,26538955,26538976,26539031,26539080,26539102,26539122,26539136,26539156,26539170,26539192,26539202,26539203,26539240,26539246,26539256,26539261,26539265,26539290,26539329,26539333,26539361,26539364,26539369,26539395,26539403,26539406,26539428,26539433,26539434,26539463,26539478,26539518,26539525,26539536,26539545,26539586,26539589,26539608,26539609,26539619,26539631,26539670,26539678,26539690,26539691,26539701,26539703,26539727,26539749,26539750,26539758,26539805,26539830,26539851,26539854,26539884,26539886,26539915,26539917,26539934,26539935,26539940,26539947,26539969,26539977,26539981,26539996,26540007,26540015,26540023,26540033,26540046,26540060,26540079,26540084,26540099,26540105,26540112,26540148,26540160,26540174,26540180,26540218,26540229,26540260,26540263,26540275,26540277,26540280,26540287,26540288,26540313,26540329,26540353,26540368,26540383,26540402,26540422,26540432,26540436,26540463,26540469,26540492,26540511,26540513,26540520,26540552,26540573,26540575,26540602,26540605,26540630,26540637,26540639,26540644,26540650,26540661,26540667,26540673,26540680,26540692,26540697,26540704,26540712,26540742,26540743,26540757,26540760,26540765,26540775,26540777,26540788,26540789,26540790,26540792,26540807,26540819,26540821,26540853,26540856,26540864,26540865,26540867,26540875,26540876,26540880,26540882,26540887,26540904,26540909,26540940,26540980,26540992,26540997,26541003,26541004,26541011,26541019,26541040,26541042,26541052,26541056,26541067,26541078,26541110,26541120,26541132,26541135,26541171,26541178,26541181,26541186,26541192,26541195,26541201,26541216,26541246,26541269,26541301,26541329,26541330,26541338,26541340,26541347,26541348,26541359,26541364,26541374,26541378,26541416,26541420,26541426,26541428,26541436,26541440,26541447,26541472,26541474,26541481,26541508,26541564,26541567,26541576,26541585,26541600,26541617,26541618,26541629,26541636,26541642,26541676,26541694,26541700,26541718,26541724,26541732,26541742,26541757,26541783,26541784,26541794,26541801,26541807,26541813,26541819,26541835,26541842,26541846,26541850,26541869,26541873,26541898,26541920,26541936,26541941,26541949,26541973,26541982,26541989,26541991,26541994,26542003,26542070,26542077,26542085,26542089,26542090,26542096,26542101,26542103,26542133,26542147,26542152,26542155,26542166,26542170,26542175,26542189,26542196,26542226,26542236,26542261,26542274,26542286,26542296,26542338,26542352,26542385,26542386,26542389,26542403,26542406,26542414,26542421,26542430,26542445,26542466,26542467,26542491,26542495,26542508,26542531,26542590,26542603,26542607,26542612,26542614,26542632,26542635,26542653,26542675,26542681,26542687,26542711,26542716,26542718,26542746,26542754,26542769,26542802,26542803,26542844,26542864,26542884,26542887,26542916,26542922,26542927,26542938,26542953,26542956,26542965,26542977,26542993,26543030,26543045,26543049,26543055,26543056,26543060,26543066,26543067,26543083,26543098,26543101,26543135,26543159,26543160,26543161,26543163,26543182,26543205,26543212,26543250,26543270,26543275,26543306,26543308,26543340,26543373,26543394,26543398,26543445,26543451,26543453,26543458,26543493,26543516,26543526,26543552,26543563,26543591,26543595,26543610,26543620,26543666,26543720,26543747,26543750,26543766,26543783,26543808,26543819,26543843,26543857,26543864,26543874,26543932,26543942,26543948,26543962,26543993,26543997,26543998,26544003,26544005,26544029,26544045,26544061,26544062,26544071,26544077,26544122,26544143,26544147,26544154,26544161,26544168,26544173,26544185,26544187,26544197,26544201,26544202,26544203,26544204,26544217,26544232,26544251,26544255,26544262,26544266,26544280,26544287,26544288,26544346,26544360,26544361,26544363,26544364,26544376,26544388,26544403,26544433,26544441,26544447,26544471,26544517,26544543,26544545,26544546,26544547,26544550,26544558,26544580,26544596,26544628,26544655,26544675,26544676,26544679,26544693,26544695,26544702,26544714,26544716,26544723,26544764,26544784,26544794,26544799,26544812,26544830,26544834,26544835,26544870,26544876,26544887,26544888,26544897,26544905,26544919,26544923,26544951,26544952,26544955,26544961,26544975,26544983,26545051,26545080,26545088,26545110,26545114,26545115,26545121,26545152,26545175,26545180,26545187,26545210,26545226,26545228,26545240,26545247,26545249,26545265,26545281,26545289,26545300,26545312,26545319,26545366,26545386,26545391,26545393,26545400,26545405,26545409,26545415,26545416,26545424,26545429,26545440,26545446,26545448,26545464,26545474,26545478,26545489,26545500,26545506,26545540,26545542,26545548,26545562,26545572,26545582,26545586,26545592,26545603,26545618,26545642,26545656,26545665,26545676,26545711,26545716,26545727,26545761,26545769,26545771,26545774,26545778,26545782,26545790,26545792,26545796,26545809,26545816,26545834,26545838,26545867,26545898,26545901,26545904,26545925,26545933,26545942,26545950,26545991,26546036,26546057,26546072,26546081,26546086,26546087,26546090,26546093,26546097,26546108,26546144,26546152,26546155,26546158,26546160,26546162,26546172,26546183,26546186,26546229,26546254,26546270,26546288,26546351,26546352,26546353,26546354,26546369,26546449,26546451,26546455,26546458,26546464,26546471,26546475,26546476,26546502,26546504,26546511,26546515,26546520,26546564,26546570,26546575,26546580,26546583,26546600,26546630,26546632,26546640,26546652,26546668,26546670,26546672,26546699,26546705,26546742,26546748,26546751,26546767,26546775,26546781,26546798,26546801,26546811,26546816,26546833,26546835,26546842,26546850,26546864,26546876,26546886,26546890,26546896,26546897,26546903,26546916,26546921,26546925,26546931,26546937,26546939,26546941,26546945,26546956,26546962,26546963,26546967,26546977,26546983,26546989,26547021,26547022,26547026,26547028,26547034,26547042,26547046,26547049,26547052,26547066,26547091,26547102,26547106,26547111,26547113,26547114,26547120,26547129,26547131,26547145,26547151,26547153,26547160,26547163,26547166,26547170,26547183,26547184,26547199,26547206,26547209,26547216,26547223,26547225,26547230,26547242,26547245,26547254,26547255,26547259,26547265,26547278,26547289,26547302,26547304,26547309,26547336,26547339,26547341,26547342,26547357,26547366,26547380,26547389,26547391,26547421,26547427,26547434,26547435,26547439,26547464,26547470,26547476,26547480,26547515,26547523,26547531,26547533,26547544,26547549,26547554,26547557,26547584,26547592,26547603,26547630,26547632,26547634,26547637,26547651,26547661,26547727,26547734,26547735,26547749,26547763,26547765,26547783,26547788,26547795,26547799,26547802,26547809,26547839,26547856,26547864,26547909,26547920,26547937,26547938,26547945,26547946,26547961,26547964,26547976,26547978,26547983,26548003,26548055,26548063,26548088,26548116,26548137,26548166,26548178,26548200,26548205,26548209,26548235,26548242,26548246,26548247,26548273,26548274,26548276,26548280,26548307,26548313,26548333,26548348,26548367,26548387,26548389,26548403,26548413,26548424,26548430,26548438,26548458,26548464,26548468,26548489,26548501,26548516,26548528,26548531,26548536,26548563,26548564,26548566,26548579,26548600,26548602,26548604,26548610,26548613,26548640,26548647,26548653,26548674,26548686,26548696,26548711,26548723,26548745,26548747,26548749,26548750,26548751,26548755,26548758,26548763,26548770,26548804,26548832,26548834,26548859,26548897,26548900,26548902,26548906,26548925,26548953,26548954,26548974,26548984,26549007,26549029,26549030,26549031,26549045,26549046,26549059,26549078,26549082,26549097,26549106,26549113,26549137,26549163,26549178,26549179,26549181,26549198,26549202,26549207,26549210,26549266,26549305,26549341,26549346,26549353,26549385,26549400,26549404,26549409,26549410,26549413,26549423,26549436,26549446,26549449,26549460,26549493,26549511,26549520,26549525,26549534,26549535,26549541,26549543,26549544,26549545,26549559,26549567,26549570,26549577,26549579,26549583,26549584,26549586,26549590,26549611,26549619,26549631,26549632,26549636,26549650,26549662,26549670,26549672,26549681,26549693,26549701,26549702,26549723,26549745,26549746,26549765,26549805,26549807,26549834,26549846,26549856,26549860,26549866,26549880,26549905,26549909,26549912,26549914,26549916,26549918,26549939,26549991,26550032,26550037,26550057,26550058,26550059,26550062,26550101,26550117,26550127,26550135,26550162,26550167,26550170,26550196,26550197,26550204,26550209,26550226,26550236,26550243,26550264,26550267,26550268,26550274,26550286,26550287,26550301,26550304,26550312,26550315,26550377,26550380,26550386,26550388,26550389,26550398,26550416,26550424,26550491,26550495,26550496,26550498,26550508,26550514,26550522,26550530,26550532,26550538,26550539,26550563,26550575,26550580,26550588,26550604,26550606,26550607,26550610,26550630,26550636,26550637,26550642,26550643,26550654,26550659,26550661,26550672,26550673,26550693,26550700,26550704,26550710,26550713,26550723,26550735,26550736,26550738,26550740,26550743,26550745,26550747,26550764,26550768,26550785,26550789,26550800,26550807,26550815,26550829,26550832,26550838,26550841,26550854,26550869,26550873,26550874,26550880,26550896,26550901,26550902,26550908,26550909,26550910,26550911,26550917,26550930,26550932,26550941,26550945,26550949,26550951,26550960,26550964,26550978,26550984,26550989,26551000,26551004,26551007,26551011,26551013,26551018,26551026,26551035,26551036,26551038,26551043,26551044,26551045,26551046,26551049,26551051,26551059,26551062,26551063,26551067,26551076,26551078,26551094,26551101,26551111,26551124,26551126,26551133,26551135,26551138,26551152,26551153,26551157,26551164,26551173,26551174,26551177,26551186,26551206,26551208,26551211,26551218,26551235,26551238,26551240,26551246,26551258,26551262,26551271,26551287,26551298,26551299,26551307,26551311,26551313,26551318,26551327,26551338,26551351,26551354,26551356,26551358,26551365,26551369,26551392,26551401,26551409,26551410,26551418,26551421,26551423,26551427,26551444,26551446,26551448,26551455,26551463,26551473,26551483,26551485,26551489,26551500,26551507,26551509,26551511,26551521,26551524,26551527,26551537,26551543,26551549,26551571,26551579,26551585,26551594,26551608,26551614,26551616,26551619,26551621,26551626,26551636,26551639,26551651,26551652,26551653,26551655,26551665,26551684,26551687,26551689,26551698,26551712,26551723,26551728,26551729,26551734,26551744,26551762,26551770,26551772,26551779,26551780,26551791,26551797,26551800,26551801,26551805,26551806,26551807,26551824,26551830,26551837,26551849,26551853,26551867,26551868,26551871,26551884,26551886,26551891,26551900,26551903,26551919,26551924,26551926,26551938,26551942,26551943,26551954,26551958,26551967,26551978,26551983,26551985,26551988,26551989,26551993,26551995,26551997,26552010,26552014,26552015,26552021,26552036,26552039,26552045,26552050,26552068,26552075,26552079,26552082,26552086,26552087,26552093,26552098,26552102,26552106,26552112,26552123,26552134,26552137,26552139,26552142,26552159,26552161,26552163,26552168,26552170,26552178,26552183,26552184,26552192,26552194,26552199,26552203,26552204,26552210,26552225,26552235,26552242,26552248,26552252,26552255,26552263,26552266,26552267,26552278,26552289,26552293,26552299,26552305,26552307,26552309,26552316,26552317,26552326,26552327,26552351,26552360,26552366,26552372,26552380,26552382,26552387,26552391,26552393,26552398,26552402,26552411,26552414,26552418,26552421,26552425,26552426,26552431,26552432,26552443,26552469,26552470,26552480,26552489,26552490,26552491,26552508,26552512,26552516,26552518,26552523,26552527,26552529,26552533,26552534,26552544,26552548,26552557,26552559,26552565,26552571,26552587,26552593,26552596,26552600,26552604,26552605,26552608,26552611,26552612,26552617,26552619,26552621,26552631,26552645,26552646,26552650,26552653,26552656,26552659,26552667,26552677,26552678,26552680,26552688,26552692,26552693,26552694,26552700,26552705,26552713,26552718,26552719,26552721,26552723,26552726,26552735,26552739,26552746,26552753,26552761,26552764,26552766,26552767,26552770,26552771,26552782,26552783,26552786,26552791,26552805,26552807,26552809,26552811,26552812,26552815,26552816,26552818,26552821,26552825,26552826,26552828,26552838,26552841,26552844,26552848,26552854,26552855,26552863,26552875,26552876,26552879,26552880,26552889,26552891,26552905,26552914,26552921,26552927,26552937,26552938,26552942,26552944,26552945,26552957,26552959,26552966,26552969,26552973,26552978,26552979,26552982,26552989,26552990,26552991,26553004,26553006,26553017,26553024,26553027,26553033,26553043,26553047,26553058,26553062,26553069,26553070,26553072,26553082,26553090,26553097,26553098,26553099,26553114,26553116,26553134,26553135,26553136,26553141,26553149,26553150,26553162,26553192,26553197,26553203,26553206,26553211,26553212,26553214,26553216,26553220,26553223,26553230,26553233,26553235,26553248,26553256,26553260,26553262,26553265,26553266,26553268,26553269,26553271,26553274,26553275,26553286,26553288,26553290,26553291,26553295,26553304,26553305,26553307,26553310,26553318,26553322,26553330,26553339,26553341,26553343,26553357,26553358,26553363,26553368,26553369,26553373,26553382,26553389,26553402,26553411,26553412,26553414,26553418,26553420,26553429,26553430,26553431,26553433,26553437,26553442,26553446,26553448,26553452,26553459,26553466,26553482,26553500,26553501,26553519,26553528,26553530,26553560,26553561,26553576,26553579,26553598,26553604,26553609,26553610,26553612,26553614,26553628,26553631,26553640,26553645,26553649,26553657,26553659,26553662,26553663,26553675,26553684,26553691,26553697,26553698,26553699,26553700,26553703,26553710,26553711,26553712,26553713,26553717,26553722,26553723,26553728,26553729,26553730,26553733,26553735,26553747,26553751,26553767,26553775,26553776,26553779,26553783,26553786,26553792,26553810,26553829,26553838,26553839,26553859,26553860,26553863,26553871,26553881,26553884,26553887,26553891,26553893,26553913,26553915,26553916,26553922,26553932,26553936,26553937,26553943,26553949,26553953,26553954,26553963,26553966,26553971,26553980,26553981,26553985,26553987,26553991,26554017,26554021,26554030,26554031,26554032,26554035,26554043,26554055,26554057,26554061,26554069,26554070,26554072,26554076,26554091,26554096,26554111,26554123,26554133,26554141,26554147,26554158,26554170,26554176,26554181,26554183,26554187,26554196,26554208,26554215,26554217,26554228,26554231,26554234,26554236,26554242,26554248,26554250,26554256,26554261,26554266,26554270,26554276,26554282,26554286,26554287,26554295,26554298,26554312,26554314,26554323,26554342,26554351,26554353,26554387,26554391,26554411,26554419,26554425,26554440,26554445,26554449,26554463,26554468,26554476,26554479,26554480,26554481,26554482,26554495,26554497,26554505,26554521,26554523,26554525,26554535,26554537,26554541,26554547,26554551,26554553,26554555,26554562,26554566,26554569,26554575,26554578,26554580,26554595,26554598,26554612,26554615,26554644,26554651,26554652,26554658,26554673,26554675,26554677,26554700,26554701,26554708,26554715,26554717,26554718,26554722,26554736,26554738,26554739,26554743,26554745,26554757,26554758,26554765,26554769,26554770,26554774,26554777,26554816,26554820,26554832,26554833,26554839,26554840,26554849,26554853,26554859,26554871,26554877,26554882,26554883,26554885,26554901,26554902,26554903,26554908,26554910,26554916,26554922,26554923,26554926,26554934,26554938,26554945,26554961,26554965,26554968,26554971,26554982,26554988,26554994,26554999,26555000,26555003,26555009,26555014,26555023,26555033,26555035,26555040,26555048,26555053,26555056,26555058,26555068,26555073,26555076,26555078,26555080,26555084,26555087,26555090,26555096,26555104,26555108,26555115,26555123,26555131,26555143,26555153,26555156,26555160,26555171,26555172,26555182,26555183,26555195,26555197,26555206,26555224,26555232,26555234,26555249,26555256,26555257,26555259,26555261,26555263,26555274,26555277,26555283,26555291,26555295,26555298,26555304,26555307,26555308,26555312,26555320,26555321,26555327,26555330,26555336,26555337,26555342,26555348,26555350,26555356,26555358,26555365,26555369,26555371,26555374,26555375,26555377,26555378,26555379,26555381,26555382,26555390,26555405,26555408,26555414,26555427,26555454,26555457,26555462,26555463,26555467,26555480,26555482,26555489,26555490,26555499,26555502,26555508,26555520,26555524,26555529,26555533,26555537,26555542,26555557,26555567,26555578,26555579,26555581,26555582,26555589,26555601,26555602,26555603,26555609,26555610,26555612,26555616,26555622,26555631,26555632,26555637,26555640,26555649,26555650,26555653,26555659,26555661,26555663,26555667,26555673,26555678,26555680,26555681,26555682,26555691,26555696,26555704,26555711,26555721,26555723,26555738,26555750,26555757,26555759,26555770,26555779,26555790,26555798,26555807,26555815,26555823,26555824,26555825,26555831,26555838,26555843,26555867,26555877,26555880,26555881,26555888,26555894,26555896,26555903,26555907,26555910,26555927,26555931,26555933,26555947,26555949,26555960,26555971,26555972,26555973,26555976,26555980,26555981,26555984,26555999,26556008,26556011,26556021,26556025,26556027,26556029,26556032,26556033,26556047,26556049,26556052,26556055,26556061,26556063,26556069,26556071,26556073,26556080,26556081,26556086,26556099,26556113,26556123,26556125,26556126,26556138,26556141,26556147,26556175,26556186,26556202,26556203,26556206,26556208,26556212,26556223,26556227,26556232,26556234,26556241,26556245,26556247,26556258,26556259,26556261,26556263,26556267,26556281,26556282,26556289,26556300,26556303,26556305,26556312,26556313,26556331,26556333,26556334,26556335,26556339,26556342,26556348,26556352,26556361,26556365,26556366,26556370,26556377,26556383,26556385,26556386,26556394,26556401,26556402,26556410,26556416,26556418,26556424,26556425,26556426,26556432,26556466,26556470,26556488,26556490,26556491,26556493,26556496,26556498,26556505,26556508,26556516,26556518,26556521,26556528,26556530,26556536,26556539,26556542,26556545,26556556,26556559,26556563,26556577,26556579,26556581,26556585,26556602,26556620,26556622,26556628,26556630,26556671,26556684,26556702,26556705,26556725,26556734,26556736,26556737,26556740,26556749,26556754,26556760,26556763,26556769,26556771,26556772,26556773,26556783,26556789,26556797,26556800,26556819,26556832,26556834,26556840,26556851,26556857,26556860,26556862,26556869,26556878,26556879,26556881,26556888,26556894,26556899,26556900,26556914,26556919,26556920,26556928,26556929,26556935,26556951,26556954,26556958,26556968,26556976,26556978,26556981,26556982,26556988,26556996,26557013,26557014,26557015,26557025,26557026,26557034,26557035,26557037,26557049,26557050,26557051,26557058,26557061,26557066,26557067,26557076,26557088,26557089,26557104,26557116,26557120,26557124,26557129,26557132,26557135,26557138,26557139,26557151,26557157,26557168,26557171,26557174,26557179,26557199,26557207,26557218,26557222,26557228,26557230,26557232,26557235,26557236,26557240,26557242,26557244,26557246,26557251,26557253,26557254,26557264,26557269,26557273,26557279,26557283,26557303,26557308,26557316,26557323,26557327,26557330,26557331,26557348,26557354,26557363,26557366,26557371,26557384,26557392,26557395,26557409,26557422,26557445,26557447,26557458,26557465,26557472,26557478,26557479,26557484,26557494,26557495,26557506,26557513,26557517,26557525,26557539,26557543,26557547,26557552,26557571,26557574,26557579,26557583,26557590,26557598,26557599,26557612,26557623,26557638,26557647,26557649,26557650,26557655,26557672,26557685,26557695,26557696,26557698,26557714,26557724,26557730,26557732,26557763,26557769,26557781,26557786,26557790,26557806,26557807,26557827,26557849,26557863,26557867,26557874,26557876,26557888,26557890,26557894,26557901,26557905,26557907,26557910,26557911,26557913,26557914,26557920,26557924,26557930,26557934,26557939,26557951,26557954,26557965,26557977,26557992,26557995,26558002,26558005,26558015,26558017,26558019,26558021,26558045,26558050,26558051,26558053,26558056,26558058,26558060,26558061,26558062,26558064,26558066,26558079,26558082,26558085,26558092,26558093,26558102,26558121,26558137,26558146,26558152,26558157,26558171,26558173,26558176,26558177,26558180,26558188,26558203,26558212,26558213,26558221,26558223,26558225,26558233,26558235,26558239,26558245,26558249,26558265,26558266,26558274,26558281,26558282,26558300,26558303,";
        String[] idArray = userIds2.split(",");
        for(String idStr:idArray){
            if(!StringUtils.isEmpty(idStr)){
                uidList.add(new Long(idStr));  
            }
            
        }
        List<String> resultMapList = new ArrayList<String>();
        int i=0;
        for(Long userId:uidList){
            i++;
            String url ="10.1.4.204:9721";
            Map params = new HashMap();
            params.put("user", userId);
            params.put("server", serverId);
            params.put("token", GMToolServerProtocol.gmtool_token);
            String result = ServerUtility.call(url, "/api2/gmChangeServer", JsonUtils.toString(params).getBytes());
            LoggerService.debug(i+"  uid="+userId+"query from {} param={} result:{}", (url + "/api2/gmChangeServer"), JsonUtils.toString(params), result);  
            resultMapList.add(result);
           try{
            Thread.sleep(300);
           }catch(Exception e){
               e.printStackTrace();
           }
           /* if (result != null) {
                Map map = JsonUtils.fromStringToMap(result);
                if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                    mapResult.put("status", true);
                    mapResult.put("desc", "跳服成功");
                    return mapResult;
                } else {
                    throw new Exception("bind_invite error:" + result);
                }
            } else {
                throw new Exception("bind_invite error, result is null");
            }*/
            
            
        }
        mapResult.put("res",resultMapList);
        LoggerService.debug("changer server:"+JsonUtils.toString(resultMapList));
        return mapResult;
        
    }
    
    //重置王国名称
    @RPCMethodAnnotation(name ="reset_kingdom_name", params = "group_id;server_id", auth = true)
    public Map resetKingDomName(int groupId,int serverId) throws Exception{
        return SLGService.instance.resetKingDomName(groupId, serverId);
    }
    
    //修改联盟更换旗帜的CD
    @RPCMethodAnnotation(name="update_alliance_flag_interval",params = "group_id;server_id;alliance_id;interval", auth = true)
    public Map updateAllianceFlagInterval(int groupId,int serverId,long aId,long interval) throws Exception{
        return SLGService.instance.updateAllianceFlagInterval(groupId,serverId,aId,interval);
    }
    
    @RPCMethodAnnotation(name="query_new_account_lock_password",params = "group_id;s_id;u_id;date", auth = true)
    public Map queryNewAccountLockPassword(int groupId,int serverId,long uid,String date) throws Exception{
        return GameUserService.instance.queryNewAccountLockPassword(groupId,serverId,uid,date);
    }
    
    @RPCMethodAnnotation(name="query_history_account_lock_password",params = "group_id;s_id;u_id;date", auth = true)
    public Map queryHistoryAccountLockPassword(int groupId,int serverId,long uid,String date) throws Exception{
        Map map=new HashMap();
        map.put("data", GameUserService.instance.queryHistoryAccountLockPassword(groupId,serverId,uid,date));
        return map;
    }
    
    @RPCMethodAnnotation(name="query_now_account_lock_password",params = "group_id;s_id;u_id", auth = true)
    public Map queryNowAccountLockPassword(int groupId,int serverId,long uid ) throws Exception{
        Map map=new HashMap();
        map.put("data", GameUserService.instance.queryNowAccountLockPassword(groupId,serverId,uid));
        return map;
    }
    @RPCMethodAnnotation(name="update__account_lock_status",params = "group_id;s_id;u_id;lock_status", auth = true)
    public void updateAccountLockStatus(int groupId,int serverId,long uid,boolean status ) throws Exception{
        GameUserService.instance.updateLockStatus(groupId,serverId,uid,status);
    }
    
    @RPCMethodAnnotation(name="clear_account_lock_info",params = "group_id;s_id;u_id", auth = true)
    public void clearAccountLockInfo(int groupId,int serverId,long uid) throws Exception{
        GameUserService.instance.clearLockInfo(groupId, serverId, uid);
    }
    @RPCMethodAnnotation(name="query_account_lock_open_close_operation_history",params = "group_id;s_id;u_id;date", auth = true)
    public Map queryAccountLockOpen_CloseRecords(int groupId,int serverId,long uid,String date) throws Exception{
        Map map=new HashMap();
        map.put("data", GameUserService.instance.queryAccountLockOpen_CloseRecords(groupId,serverId,uid,date));
        return map;
    }
    
    //GMTOOL账号标记功能
    
    //查询带有特定标记的用户
    @RPCMethodAnnotation(name="query_accounts_with_flag",params = "group_id;server_ids;flag", auth = true)
    public Map query_accounts_with_flag(int groupId,String serverIds,int flag) throws Exception{
        Map result=new HashMap();
        List<Map> data = GameUserService.instance.query_accounts_with_flag(groupId, serverIds,flag);
        result.put("data", data);
        return result;
    }
    //给账号打上标记
    @RPCMethodAnnotation(name="flag_accounts",params = "group_id;server_id?;user_ids;flag", auth = true)
    public Map flag_accounts(int groupId,String serverId,String uids,int flag) throws Exception{
        return GameUserService.instance.flag_accounts(groupId, serverId, uids.trim(), flag);
    }
    //清除标记
    @RPCMethodAnnotation(name="clear_flag_of_accounts",params = "group_id;users", auth = true)
    public Map clear_accounts_flag(int groupId,String selectedItems) throws Exception{
        List items = JsonUtils.fromStringToList(selectedItems);
        Map<Integer,List<Integer>> map=new HashMap();
        for(Object obj:items){
            JSONObject item=(JSONObject)obj;
            Integer serverId=Integer.valueOf(item.get("serverId").toString());
            if(!map.containsKey(serverId)){  map.put(serverId, new ArrayList<Integer>());}
            map.get(serverId).add(Integer.valueOf(item.get("uid").toString()));
        }
        Set<Entry<Integer, List<Integer>>> entrys = map.entrySet();
        Iterator<Entry<Integer, List<Integer>>> its = entrys.iterator();
        while(its.hasNext()){
            Entry<Integer, List<Integer>> entry = its.next();
            String uids=StringUtils.join(entry.getValue(),",");
            GameUserService.instance.clear_flag_of_accounts(groupId, ""+entry.getKey(), uids);
        }
        return null;
    }
    
    /**查询一个用户的所有评论*/
    @RPCMethodAnnotation(name="query_all_comments_of_user",params="group_id;user_id",auth=true)
    public Map queryAllCommentsOfUser(int groupId,long uid) throws Exception{
        if(!Constants.isMainManager())throw new Exception("此功能正式gmtool暂未开放");
        List<Map<String, Object>> list = GameUserService.instance.queryCommentOfUser(uid);
        Map result=new HashMap();
        result.put("data", list);
        result.put("status", true);
        return result;
    }
    
    /**删除用户评论*/
    @RPCMethodAnnotation(name="delete_comment_of_user",params="group_id;server_id;comment_id;topic_id",auth=true)
    public Map deleteCommentOfUser(int groupId,int serverId,long commentId,long topicId) throws Exception{
        if(!Constants.isMainManager())throw new Exception("此功能正式gmtool暂未开放");
        boolean status = GameUserService.instance.deleteCommentOfUser(groupId, serverId, commentId,topicId);
        Map result=new HashMap();
        result.put("data", status?"删除成功":"删除失败");
        result.put("status", true);
        return result;
    }
    
    /**批量删除用户评论*/
    @RPCMethodAnnotation(name="delete_comments_of_user",params="group_id;conditions",auth=true)
    public Map deleteCommensOfUser(int groupId,String conditions) throws Exception{
        if(!Constants.isMainManager())throw new Exception("此功能正式gmtool暂未开放");
        Map<String,Object> result=new HashMap<String,Object>();
        List<Map<String,Long>> items=new ArrayList<Map<String,Long>>();
        String[] selectitemStrs = conditions.split(";");
        for(String selelctItemStr:selectitemStrs){
            if(selelctItemStr==null||selelctItemStr.trim().length()<1)continue;
            String[] nums = selelctItemStr.split(",");
            if(nums.length!=3)continue;
            Map<String,Long> item=new HashMap<String,Long>();
            item.put("serverId", Long.valueOf(nums[0]));
            item.put("commentId", Long.valueOf(nums[1]));
            item.put("topicId", Long.valueOf(nums[2]));
            items.add(item);
        }
        for(Map<String,Long> item:items){
            try {
                boolean status=GameUserService.instance.deleteCommentOfUser(groupId, item.get("serverId").intValue(), item.get("commentId"),item.get("topicId"));
                if(!status){result.put("data", "部分删除失败，建议再次查询找出删除失败的项");}
                LoggerService.debug( "deleted {}   item is {}", status?"success":"failed",JsonUtils.toString(item));
            } catch (Exception e) {
                result.put("data", "部分或者全部失败，建议再次查询找出删除失败的项");
                LoggerService.logError("deleted ", e);
            }
        }
        if(result.size()<1)result.put("data", "删除成功");
        return result;
    }
    /**删除
     * @throws Exception */
    @RPCMethodAnnotation(name = "query_user_effect", params = "group_id;user_id;type", auth = false)
    public Map deleteActivityWeight(int groupId,int userId,int type) throws Exception {
        UserAccount user = GameUserService.instance.getUserAccount(groupId, userId);
        Map<String,Object> params = new HashMap<String,Object>();
        params.put("token", GMToolServerProtocol.gmtool_token);
        params.put("uid", userId);
        params.put("t", type);
        if(user== null){
            throw new Exception("user is not exist");
            
        }
            String url = WorkingGroupManager.instance.getGameServerUrl(groupId, user.getServerId());
            String uri= "/api2/gmQueryUserEffect";           
            String result = ServerUtility.call(url, uri, JsonUtils.toString(params).getBytes());
            LoggerService.debug("query from {} param={} result:{}", (url + uri), JsonUtils.toString(params), result);    
            Map resultMap = JsonUtils.fromStringToMap(result);
            List<String> dataList= (List<String>)resultMap.get("resultList");
            List<Map> resultData = new ArrayList<Map>();
            for(String v:dataList){
                Map<String,String> data = new HashMap<String,String>();
                data.put("data_text", v);
                resultData.add(data);
            }
            Map ret = new HashMap();
            ret.put("result", resultData);
            return ret;
    }
    
    /**
     * 自动下载图片，图片审核时违规图片返钻逻辑
     * */
    @RPCMethodAnnotation(name = "return_mojos_by_icon_ids", params = "group_id;iconIds1;iconIds2",auth=true)
    public Map returnMojosByIconIds(int groupId,String iconIds1,String iconIds2) throws DataAccessException, Exception{
        Map<String,Object> rs=new HashMap<String,Object>();
        GameUserService.instance.returnMojosByIconIds(groupId, iconIds1, iconIds2);
        rs.put("status",true);
        return rs;
    }
    /**转移盟主*/
    @RPCMethodAnnotation(name = "transfer_chief", params = "group_id;server_id;uids",auth=true)
    public Map transferChief(int groupId,int serverId,String uids){
        Map<String,Object> rs=new HashMap<String,Object>();
        rs.put("status", GameUserService.instance.transferChief(groupId, serverId, uids));
        return rs;
    }
    /**关键字屏蔽*/
    @RPCMethodAnnotation(name = "wordBan", params = "words",auth=false)
    public Map wordBan(String words) throws Exception{
        LoggerService.debug("封禁word{}",words);
        Map<String,Object> rs = GameUserService.instance.banWord(words);
        return rs;
    }
}
