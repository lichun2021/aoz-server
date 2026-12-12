package com.camelgames.slg.gmtools.impl;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.DatatypeConverter;

import org.apache.commons.lang.StringUtils;
import org.junit.experimental.theories.FromDataPoints;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.amazonaws.services.dynamodbv2.model.Select;
import com.amazonaws.services.identitymanagement.model.UpdateAccessKeyRequest;
import com.camelgames.api.DefaultRequestContext;
import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.api.RPCToken;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.AllianceInfo;
import com.camelgames.slg.gmtools.bean.UserAccount;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfigManager;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.authorize.User;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.AuthorizeService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.service.GameUserService;
import com.camelgames.slg.gmtools.service.SLGService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;

@RPCAnnotation
public class IconHandler {
    // @RPCMethodAnnotation(name = "delete_icon", params =
    // "group_id;server_id;type;userId?;names?;iconIds")
    // public Map shieldIcon(int groupId, int serverId, int type, String
    // ids,String names, String iconId) {
    // String url = WorkingGroupManager.instance.getGameServerUrl(groupId,
    // serverId);
    // Map paramMap = new HashMap();
    // List<Long> userIds = new ArrayList();
    // if (!StringUtils.isEmpty(ids)) {
    // String[] userIdStrArray = StringUtils.split(ids,
    // GMToolServerProtocol.joinSpliter);
    //
    // for (int i = 0; i < userIdStrArray.length; i++) {
    // userIds.add(Long.parseLong(userIdStrArray[i]));
    // }
    // paramMap.put("id", userIds);
    // paramMap.put("type", type);
    // }
    //
    //
    // paramMap.put("token", GMToolServerProtocol.gmtool_token);
    // String result = ServerUtility.call(url, "/api2/gmDeleteIcon",
    // JsonUtils.toString(paramMap).getBytes());
    // LoggerService.debug("delete usricon from {} param={} result:{}", (url +
    // "/api2/gmDeleteIcon"), JsonUtils.toString(paramMap), result);
    // Map map = JsonUtils.fromStringToMap(result);
    //
    // if (map.containsKey("succ") && (Boolean) map.get("succ")) {
    // String[] iconIdStrArray = StringUtils.split(iconId,
    // GMToolServerProtocol.joinSpliter);
    // String[] nameStrArray = StringUtils.split(names,
    // GMToolServerProtocol.joinSpliter);
    // for (int i = 0; i < userIds.size(); i++) {
    // SLGService.instance.addAuditUserIcon(1,
    // userIds.get(i),nameStrArray[i].trim(), groupId, serverId, type,
    // Integer.parseInt(iconIdStrArray[i]));
    // }
    // }
    // return map;
    // }

    /*
     * @RPCMethodAnnotation(name = "get_shield_icon", params =
     * "uid?;startTime?;endTime?;") public List<Map> getShieldIcon(String ids,
     * long startTime, long endTime) { return
     * SLGService.instance.queryAuditUserIcon(startTime, endTime, ids); }
     * 
     * @RPCMethodAnnotation(name = "get_icon_list", params =
     * "group_id;uid?;startTime?;endTime?;") public Map getIconList(int groupId,
     * String ids, int startTime, int endTime) throws Exception { Map result =
     * new HashMap(); result.put("data",
     * SLGService.instance.queryIconList(groupId, ids, startTime, endTime));
     * return result; }
     * 
     * @RPCMethodAnnotation(name = "delete_icons", params = "group_id;iconIds")
     * public Map shieldIcons(int groupId, String iconId) throws Exception { Map
     * returnMap = new HashMap(); List successList = new ArrayList(); String
     * operator = ""; try { RPCToken token =
     * DefaultRequestContext.getCurrent().getToken(); User user =
     * AuthorizeService.instance.getTokenUser(token); operator = user.getName();
     * } catch (Exception e) {
     * 
     * } List<Long> ids = new ArrayList<Long>(); String[] idArray =
     * iconId.split(","); for (String idS : idArray) {
     * ids.add(Long.parseLong(idS)); } List<Map> iconList =
     * SLGService.instance.queryIconList(groupId, ids); List<Long> userIds = new
     * ArrayList<Long>();
     * 
     * for (Map map : iconList) { int isFlag = (Integer) map.get("flag"); long
     * uid = (Long) map.get("user_id"); long id = (Long) map.get("id"); int
     * serverId = 0; String name = ""; if (isFlag == 0) { UserAccount account =
     * GameUserService.instance.getUserAccountById(groupId, uid); if (account ==
     * null) { throw new Exception("user " + id + " is not exist"); } serverId =
     * account.getServerId(); name = account.getName(); } else { AllianceInfo
     * alliance = GameUserService.instance.getAllianceInfo(groupId, uid); if
     * (alliance == null) { throw new Exception("alliance " + id +
     * " is not exist"); } name = alliance.getShortName(); serverId =
     * alliance.getServerId(); } String url =
     * WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
     * 
     * Map paramMap = new HashMap(); List<Long> paramIds = new ArrayList();
     * paramMap.put("id", uid); paramMap.put("type", isFlag);
     * 
     * paramMap.put("token", GMToolServerProtocol.gmtool_token); String result =
     * ServerUtility.call(url, "/api2/gmDeleteIcon",
     * JsonUtils.toString(paramMap).getBytes());
     * LoggerService.debug("delete usricon from {} param={} result:{}", (url +
     * "/api2/gmDeleteIcon"), JsonUtils.toString(paramMap), result); Map
     * resultMap = JsonUtils.fromStringToMap(result);
     * 
     * if (resultMap.containsKey("succ") && (Boolean) map.get("succ")) {
     * SLGService.instance.addAuditUserIcon(operator, uid, name, groupId,
     * serverId, isFlag, (int) id); } else { successList.add(uid); }
     * 
     * } returnMap.put("successUser", successList);
     * 
     * return returnMap; }
     * 
     * @RPCMethodAnnotation(name = "delete_icon", params = "group_id;iconId")
     * public void shieldIcon(int groupId, int iconId) throws Exception { Map
     * returnMap = new HashMap(); String operator = ""; try { RPCToken token =
     * DefaultRequestContext.getCurrent().getToken(); User user =
     * AuthorizeService.instance.getTokenUser(token); operator = user.getName();
     * } catch (Exception e) {
     * 
     * }
     * 
     * Map map = SLGService.instance.getUserIcon(groupId, iconId);
     * 
     * int isFlag = (Integer) map.get("flag"); long uid = (Long) map.get("uid");
     * long id = (Long) map.get("id"); int serverId = -1; String name = ""; if
     * (isFlag == 0) { UserAccount account =
     * GameUserService.instance.getUserAccountById(groupId, uid); if (account ==
     * null) { throw new Exception("user " + id + " is not exist"); } serverId =
     * account.getServerId(); name = account.getName(); } else { AllianceInfo
     * alliance = GameUserService.instance.getAllianceInfo(groupId, uid); if
     * (alliance == null) { throw new Exception("alliance " + id +
     * " is not exist"); } name = alliance.getShortName(); serverId =
     * alliance.getServerId(); } String url =
     * WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
     * List<Long> userIdList = new ArrayList<Long>(); userIdList.add(uid); Map
     * paramMap = new HashMap(); paramMap.put("id", userIdList);
     * paramMap.put("type", isFlag);
     * 
     * paramMap.put("token", GMToolServerProtocol.gmtool_token); String result =
     * ServerUtility.call(url, "/api2/gmDeleteIcon",
     * JsonUtils.toString(paramMap).getBytes());
     * LoggerService.debug("delete usricon from {} param={} result:{}", (url +
     * "/api2/gmDeleteIcon"), JsonUtils.toString(paramMap), result); Map
     * resultMap = JsonUtils.fromStringToMap(result);
     * 
     * if (resultMap != null && resultMap.containsKey("succ") && (Boolean)
     * resultMap.get("succ")) { SLGService.instance.addAuditUserIcon(operator,
     * uid, name, groupId, serverId, isFlag, (int) id);
     * SLGService.instance.updateUserIcon(groupId, id, 3); } else { throw new
     * Exception("shield icon error, call server result:" + result); }
     * 
     * }
     */
    /**********************************************
     * 审核头像
     * 
     * 二次审核列表获取
     * 
     * */
    @RPCMethodAnnotation(name = "get_audit_icon_list", params = "group_id;query_id;server_ids?;start_time?;end_time?")
    public Map getAuditIconList(int groupId, int queryId,String serverIds,String startTime,String endTime) throws Exception {
        List<GameServer> gameServers = WorkingGroupManager.instance.getGameServers(groupId);
        if(serverIds==null){
            serverIds="";
            for (GameServer server : gameServers) {
                if (serverIds.length() > 0) {
                    serverIds = serverIds + ",";
                }
                serverIds = serverIds + server.getGameServerId();
            }
        }
        Map conditions =new HashMap();
        if(queryId==-3 && !StringUtils.isEmpty(startTime) && !StringUtils.isEmpty(endTime)){
            conditions.put("@@date1", startTime);
            conditions.put("@@date2", endTime);
        }
        Map result = CustomQueryService.instance.query(queryId, serverIds, conditions,false);
        List<String> colNames = (List<String>) result.get(GMToolServerProtocol.column);
        List<List<String>> values = (List<List<String>>) result.get(GMToolServerProtocol.data);
        List<Map> resultList = new ArrayList<Map>();
        Map<String, String> map = null;
        for (List<String> colValues : values) {
            map = new HashMap<String, String>();
            for (int i = 0; i < colNames.size(); i++) {
                String value = null;
                if (colValues.size() > i) {
                    value = colValues.get(i);
                }
                map.put(colNames.get(i), value);

            }
            resultList.add(map);
        }
        Map re = new HashMap();
        re.put("data", resultList);
        return re;
    }
    @RPCMethodAnnotation(name = "get_manual_audit_list", params = "group_id;query_id;server_ids?;start_time?;end_time?")
    public Map getManualIconList(int groupId, int queryId,String serverIds,String startTime,String endTime) throws Exception {
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();
        StringBuilder sql = new StringBuilder();
        sql.append(" select id,user_id,alliance_id,content_str from manual_audit ");
        switch (queryId) {
        case -6:
            sql.append("where audit_type = 1 and processed =0");
            break;
        case -7:
            sql.append("where audit_type = 2 and processed =0");
            break;
        case -8:
            sql.append("where audit_type = 3 and processed =0");
            break;
        default:
            break;
        }
        LoggerService.debug("执行的sql is {}",sql.toString());
        List<Map> resultList = (List<Map>) jdbcTemplate.query(sql.toString(), new Object[] {},
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<Map> orders = new ArrayList();
                        while (rs.next()) {
                            try {
                            Map order = new HashMap();
                            order.put("id", rs.getLong("id"));
                            order.put("user_id", rs.getLong("user_id"));
                            order.put("alliance_id", rs.getInt("alliance_id"));
                            order.put("content_str", new String(DatatypeConverter.parseBase64Binary(rs.getString("content_str")), "UTF-8"));
                            orders.add(order);
                            } catch (UnsupportedEncodingException e) {
                                // TODO Auto-generated catch block
                                 e.printStackTrace();
                            }
                           
                        }
                     
                        return orders;
                    }
                });
        Map re = new HashMap();
        re.put("data", resultList);
        return re;
    }
    @RPCMethodAnnotation(name = "audit_icon", params = "group_id;user_id;status;query_id")
    public void auditIcon(int groupId, String userIds, boolean status, int queryId) throws Exception {
        List<Long> idList = new ArrayList<Long>();
        for (String idStr : userIds.split(",")) {
            if (StringUtils.isEmpty(idStr)) {
                continue;
            }
            long id = Long.parseLong(idStr);
            idList.add(id);
        }
        Map<Integer, List<Long>> idServerMap = new HashMap<Integer, List<Long>>();
        Map paramMap = new HashMap();

        if (queryId == CustomQueryConfigManager.user_icon_audit_sql_id) {
            paramMap.put("ty", 0);
            List<UserAccount> list = GameUserService.instance.getUserAccount(groupId, idList);
            for (UserAccount account : list) {
                List<Long> serverUserList = idServerMap.get(account.getServerId());
                if (serverUserList == null) {
                    serverUserList = new ArrayList<Long>();
                    idServerMap.put(account.getServerId(), serverUserList);
                }
                serverUserList.add(account.getId());
            }
        } else {
            paramMap.put("ty", 1);
            List<AllianceInfo> list = GameUserService.instance.getAllianceInfo(groupId, idList);
            for (AllianceInfo alliance : list) {
                List<Long> serverAllianceList = idServerMap.get(alliance.getServerId());
                if (serverAllianceList == null) {
                    serverAllianceList = new ArrayList<Long>();
                    idServerMap.put(alliance.getServerId(), serverAllianceList);
                }
                serverAllianceList.add(alliance.getId());
            }
        }

        for (int serverId : idServerMap.keySet()) {
            if (status) {
                paramMap.put("success_list", idServerMap.get(serverId));
            } else {
                paramMap.put("fail_list", idServerMap.get(serverId));
            }
            String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
            String result = ServerUtility.call(url, "/api2/gmApproveIcon", JsonUtils.toString(paramMap).getBytes());
            LoggerService.debug("approve usricon from {} param={} result:{}", (url + "/api2/gmApproveIcon"), JsonUtils.toString(paramMap), result);
            Map resultMap = JsonUtils.fromStringToMap(result);

            if (resultMap == null || !resultMap.containsKey("succ") || !(Boolean) resultMap.get("succ")) {
                throw new Exception("approve icon error, call server serverId=" + serverId + " result:" + result);
            } else {
                if (!status) {
                    SLGService.instance.deleteUserIconFromIconServerByUserId(groupId, idServerMap.get(serverId));
                }

            }
        }
    } 
    
    @RPCMethodAnnotation(name = "audit_manual", params = "group_id;user_id;status;query_id;idAuto")
    public void auditMnanual(int groupId, String userIds, boolean status, int queryId,String ids) throws Exception {
        LoggerService.debug("userIds is {}",userIds);
        LoggerService.debug("id is {}",ids);
        String sqlType = "";
        List<Long> idList = new ArrayList<Long>();
        for (String idStr : userIds.split(",")) {
            if (StringUtils.isEmpty(idStr)) {
                continue;
            }
            long id = Long.parseLong(idStr);
            idList.add(id);
        }
        
        Map<Integer, List<Long>> idServerMap = new HashMap<Integer, List<Long>>();
        Map paramMap = new HashMap();
       
        List<UserAccount> list = GameUserService.instance.getUserAccount(groupId, idList);
        for (UserAccount account : list) {
            List<Long> serverUserList = idServerMap.get(account.getServerId());
            if (serverUserList == null) {
                serverUserList = new ArrayList<Long>();
                idServerMap.put(account.getServerId(), serverUserList);
            }
            serverUserList.add(account.getId());
        }
        switch (queryId) {
        case -6:
            paramMap.put("ty", 1);
            sqlType = "and audit_type = 1";
            break;
        case -7:
            paramMap.put("ty", 2);
            sqlType = "and audit_type = 2";
            break;

        default:
            sqlType = "and audit_type = 3";
            paramMap.put("ty", 3);
            break;
        }    
        for (int serverId : idServerMap.keySet()) {
            if (status) {
                paramMap.put("success_list", idServerMap.get(serverId));
            } else {
                paramMap.put("fail_list", idServerMap.get(serverId));
            }
            String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
            String result = ServerUtility.call(url, "/api2/gmApproveMessage", JsonUtils.toString(paramMap).getBytes());
            LoggerService.debug("gmApproveMessage {} param={} result:{}", (url + "/api2/gmApproveIcon"), JsonUtils.toString(paramMap), result);
            Map resultMap = JsonUtils.fromStringToMap(result);

            if (resultMap == null || !resultMap.containsKey("succ") || !(Boolean) resultMap.get("succ")) {
                throw new Exception("gmApproveMessage, call server serverId=" + serverId + " result:" + result);
            } else {
                JdbcTemplate activiy  = WorkingGroupManager.instance.getActivityDBTemplate(1);
                for(long userId : idServerMap.get(serverId)){
                    String sql = "update manual_audit set processed = 1 where processed =0 and  user_id =" +userId + " " + sqlType + ";";
                    int resultUpdate = activiy.update(sql);
                    LoggerService.debug("resultUpdate is {},执行的sql is{}",resultUpdate,sql);
                    if(resultUpdate > 0){
                        LoggerService.debug("{},运营人员已经操作过审核通过不通过",userId);
                    }else{
                        LoggerService.debug("{},审核操作有出现",userId);
                    }
                }
              
            }
        }
    } 
    
    
    
    
    
    @RPCMethodAnnotation(name = "delete_icon", params = "group_id;uid;query_id")
    public void deleteOnlineIcon(int groupId, String uId, int queryId) throws Exception {
        String operator = "";
        try {
            RPCToken token = DefaultRequestContext.getCurrent().getToken();
            User user = AuthorizeService.instance.getTokenUser(token);
            operator = user.getName();
        } catch (Exception e) {

        }
        try {
            List<Long> ids = new ArrayList<Long>();
            String[] idArray = uId.split(",");
            for (String idStr : idArray) {
                if (!StringUtils.isEmpty(idStr)) {
                    ids.add(Long.parseLong(idStr));
                }
            }
            if (queryId == CustomQueryConfigManager.online_user_icon_sql_id) {//头像
                List<UserAccount> accounts = GameUserService.instance.getUserAccount(groupId, ids);
                for (UserAccount account : accounts) {
                    WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, account.getServerId()).update("update user_icon set approve_icon =?,cus_icon =? where user_id=?  ",
                            new Object[] { -1, -1, account.getId() });
                    SLGService.instance.addAuditUserIcon(operator, account.getId(), account.getName(), groupId, account.getServerId(), 0, 0);
                }
            } else {//旗帜
                List<AllianceInfo> alliances = GameUserService.instance.getAllianceInfo(groupId, ids);
                for (AllianceInfo alliance : alliances) {
                    WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, alliance.getServerId()).update("update alliance set approve_flag =?,custom_flag =? where id=?  ",
                            new Object[] { -1, 0, alliance.getId() });
                    SLGService.instance.addAuditUserIcon(operator, alliance.getId(), alliance.getShortName(), groupId, alliance.getServerId(), 0, 0);
                }
            }

        } catch (Exception e) {
            throw new Exception("shield icon error, call server result:" + e.getMessage());
        }
    }
    
    /**屏蔽一段时间以外的用户图标 */
    @RPCMethodAnnotation(name = "delete_icon_period", params = "group_id;period;server_id")
    public void deleteOnlineIconByPeriod(int groupId,int period,int serverId) throws Exception{
        //记录操作用户信息
        String operator = "";
        try {
            RPCToken token = DefaultRequestContext.getCurrent().getToken();
            User user = AuthorizeService.instance.getTokenUser(token);
            operator = user.getName();
        } catch (Exception e) {
            
        }
        if(period<15){throw new Exception("不能清除15天以内未登录用户的图标");}
        final List<Long>uList=new ArrayList<Long>();
        String sql0="select info.id uid  from user_icon ui,user_info info where ui.need_approve=0 and ui.cus_icon>1 and ui.user_id=info.id and info.last_sync_time<unix_timestamp(now())-"+period+"*24*3600";
        WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, serverId).query(sql0, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    long uid=rs.getLong("uid");
                    uList.add(uid);
                }
                return null;
            }
        });
        StringBuffer sb=new StringBuffer();
        int len=uList.size();
        for (int i = 0; i < len; i++) {
            if(i<len-1){sb.append(uList.get(i)+",");continue;}
            sb.append(uList.get(i)+"");
        }
        
        //屏蔽一段时间内未登录用户的图标
        String sql="update user_icon set approve_icon =?,cus_icon =? where user_id in ("+sb.toString()+")";
        WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, serverId).update(sql, new Object[] { -1, -1});
        
        SLGService.instance.addAuditUserIcon(operator, -1, "批量删除操作", groupId, serverId, 0, 0); 
        LoggerService.debug("batchShield success,operator="+operator+"  uids="+sb.toString());
    }
    
    /**
     * 获取星球列表
     * */
    @RPCMethodAnnotation(name = "get_star_name_list", params = "group_id")
    public Map getStarList(int groupId) throws Exception{
        Map map=new HashMap();
        List<Map> resultList =(List<Map>)WorkingGroupManager.instance.getKingdomwarDBTemplate(groupId).query("select id,win_server,star_name,vertify_name,vertify_user from expedition_star", new ResultSetExtractor(){
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map>resultList = new ArrayList<Map>();
                while(rs.next()){
                    Map map=new HashMap();
                    map.put("id", rs.getInt("id"));
                    map.put("win_server", rs.getInt("win_server"));
                    String star_name=rs.getString("star_name");
                    map.put("star_name", star_name==null?"":decode(star_name));
                    String vertify_name=rs.getString("vertify_name");
                    map.put("vertify_name", vertify_name==null?"":decode(vertify_name));
                    map.put("vertify_user", rs.getString("vertify_user"));
                    resultList.add(map);
                }
                return resultList;
            }
        });
        map.put("data", resultList);
        return map;
    }
    //字符串解码
    private String decode(String str){
        String result=str;
        try {
            result=URLDecoder.decode(str, "utf-8");
        }catch(UnsupportedEncodingException e){
            e.printStackTrace();
            return result;
        }
        return result;
    }
    
    /**
     * 星球名称审核通过
     * */
    @RPCMethodAnnotation(name = "pass_star_name", params = "group_id;server_id;user_id;star_name;id")
    public void passStarName(int groupId,int serverId,long uid,String starName,int id) throws Exception{
        WorkingGroupManager.instance.getKingdomwarDBTemplate(groupId).update("update expedition_star set star_name=vertify_name, vertify_name='' where id=?", new Object[]{id});
        String server_url=WorkingGroupManager.instance.getGameServer(groupId, serverId).getUrl();
        
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("token", GMToolServerProtocol.gmtool_token);
        param.put("v_s", 1);
        param.put("v_u", uid);
        String result = ServerUtility.call(server_url, "/api_test/gmVertifyStar", JsonUtils.toString(param).getBytes());
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {} else {
                throw new Exception("失败，result="+result);
            }
        } else {
            throw new Exception("失败，result=null");
        }
    }
    /**
     * 星球名称审核不通过
     * */
    @RPCMethodAnnotation(name = "not_pass_star_name", params = "group_id;server_id;user_id;id")
    public void notPassStarName(int groupId,int serverId,long uid,int id) throws Exception{
        WorkingGroupManager.instance.getKingdomwarDBTemplate(groupId).update("update expedition_star set vertify_name='' where id=?", new Object[]{id});
        String server_url=WorkingGroupManager.instance.getGameServer(groupId, serverId).getUrl();
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("token", GMToolServerProtocol.gmtool_token);
        param.put("v_s", 2);
        param.put("v_u", uid);
        String result = ServerUtility.call(server_url, "/api_test/gmVertifyStar", JsonUtils.toString(param).getBytes());
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {} else {
                throw new Exception("失败，result="+result);
            }
        } else {
            throw new Exception("失败，result=null");
        }
    }
    
    
    
    public static void main(String[] args) {
        Map paramMap = new HashMap();
        List<Long> rList = new ArrayList<Long>();
        rList.add(1022259l);
        paramMap.put("success_list", rList);
        paramMap.put("ty", 0); // http://42.62.79.61:9721/api2/gmApproveIcon?token=1234abcd&ty=0
        paramMap.put("token", GMToolServerProtocol.gmtool_token);
        //String result = ServerUtility.call("42.62.79.61:9721", "/api2/gmApproveIcon", JsonUtils.toString(paramMap).getBytes());
        //System.out.println(result);
    }

}
