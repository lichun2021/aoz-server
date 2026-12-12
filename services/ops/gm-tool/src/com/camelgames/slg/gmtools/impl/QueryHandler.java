package com.camelgames.slg.gmtools.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.QueryService;
import com.camelgames.slg.gmtools.service.ReportService;
import com.camelgames.slg.gmtools.service.RewardService;
import com.camelgames.slg.gmtools.service.SLGService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;

@RPCAnnotation
public class QueryHandler {
    @RPCMethodAnnotation(name = "query_request_log", params = "group_id;server_id;uid;date_str")
    public List<Map> queryUserRequestLog(int groupId, int serverId, long userId, String dateStr) throws Exception {
        return QueryService.instance.getUserRequestLog(groupId, serverId, userId, dateStr);
    }

    @RPCMethodAnnotation(name = "query_reward_log", params = "group_id;server_id;uid;date_str")
    public List<Map> queryUserRewardLog(int groupId, int serverId, long userId, String dateStr) throws Exception {
        return QueryService.instance.getUserRewardLog(groupId, serverId, userId, dateStr);
    }

    @RPCMethodAnnotation(name = "query_activity_log", params = "group_id;server_id;uid")
    public List<Map> queryUserActivityLog(int groupId, int serverId, long userId) throws Exception {
        return QueryService.instance.getActivityLog(groupId, serverId, userId);
    }

    @RPCMethodAnnotation(name = "query_user_info", params = "group_id;server_id;uid?;name?;")
    public Map queryUserInfo(int groupId, int serverId, String userIdsStr, String namesStr) {
        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
        Map paramMap = new HashMap();
        if (!StringUtils.isEmpty(userIdsStr)) {
            String[] userIdStrArray = StringUtils.split(userIdsStr, GMToolServerProtocol.joinSpliter);
            List<Long> userIds = new ArrayList();
            for (int i = 0; i < userIdStrArray.length; i++) {
                userIds.add(Long.parseLong(userIdStrArray[i]));
            }
            paramMap.put("id", userIds);
        }

        if (!StringUtils.isEmpty(namesStr)) {
            String[] nameStrArray = StringUtils.split(namesStr, GMToolServerProtocol.joinSpliter);
            paramMap.put("name", nameStrArray);
        }
        paramMap.put("token", GMToolServerProtocol.gmtool_token);
        String result = ServerUtility.call(url, "/api2/gmQueryUser", JsonUtils.toString(paramMap).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmQueryUser"), JsonUtils.toString(paramMap), result);
        Map map = JsonUtils.fromStringToMap(result);
        Object obj = map.get("users");
        map.put("users", JsonUtils.toString(obj));
        return map;
    }

    @RPCMethodAnnotation(name = "query_alliance_info", params = "group_id;server_id;uid?;name?;")
    public Map queryAllianceInfo(int groupId, int serverId, String userIdsStr, String namesStr) {
        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
        Map paramMap = new HashMap();
        if (!StringUtils.isEmpty(userIdsStr)) {
            String[] userIdStrArray = StringUtils.split(userIdsStr, GMToolServerProtocol.joinSpliter);
            List<Long> userIds = new ArrayList();
            for (int i = 0; i < userIdStrArray.length; i++) {
                userIds.add(Long.parseLong(userIdStrArray[i]));
            }
            paramMap.put("id", userIds);
        }

        if (!StringUtils.isEmpty(namesStr)) {
            String[] nameStrArray = StringUtils.split(namesStr, GMToolServerProtocol.joinSpliter);
            paramMap.put("name", nameStrArray);
        }
        paramMap.put("token", GMToolServerProtocol.gmtool_token);
        String result = ServerUtility.call(url, "/api2/gmQueryAlliance", JsonUtils.toString(paramMap).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmQueryAlliance"), JsonUtils.toString(paramMap), result);
        Map map = JsonUtils.fromStringToMap(result);
        Object obj = map.get("alliances");
        map.put("alliances", JsonUtils.toString(obj));
        return map;
    }

    @RPCMethodAnnotation(name = "save_filter_user", params = "users;")
    public Map saveFilterUsers(String userIdsStr) {
        String[] strArr = userIdsStr.split(",");
        List<Long> userIdList = new ArrayList<Long>();
        for (String idStr : strArr) {
            if (!StringUtils.isEmpty(idStr)) {
                Long id = Long.parseLong(idStr);
                if (!userIdList.contains(id)) {
                    userIdList.add(id);
                }
            }

        }
        StringBuilder builder = new StringBuilder();
        for (Long userId : userIdList) {
            if (builder.length() > 0) {
                builder.append(",");
            }
            builder.append(userId);
        }
        ReportService.instance.updateFilterUsers(builder.toString());
        SLGService.instance.updateFilterUsers(builder.toString());
        SLGService.instance.updateFilterUserToActivityDB(builder.toString());
        return getFilterUsers();
    }

    @RPCMethodAnnotation(name = "get_filter_user", params = "")
    public Map getFilterUsers() {
        Map map = new HashMap();
        String userStr = SLGService.instance.getFilterUsersStr();
        map.put("users", userStr == null ? "" : userStr);
        return map;
    }

    @RPCMethodAnnotation(name = "get_cus_reward", params = "")
    public Map getCustomRewards() throws Exception {
        Map map = new HashMap();
        List<Map> result = RewardService.instance.getCustomRewards();
        map.put("data", result);
        return map;
    }

    @RPCMethodAnnotation(name = "create_cus_reward", params = "name;rewards")
    public Map createCustomRewards(String name, String rewards) throws Exception {
        RewardService.instance.createCustomRewards(name, rewards);
        return getCustomRewards();
    }

    @RPCMethodAnnotation(name = "update_cus_reward", params = "id;name;rewards")
    public Map updateCustomRewards(int id, String name, String rewards) throws Exception {
        RewardService.instance.updateCustomRewards(id, name, rewards);
        return getCustomRewards();
    }

    @RPCMethodAnnotation(name = "del_cus_reward", params = "id;")
    public Map updateCustomRewards(int id) throws Exception {
        RewardService.instance.deleteCustomReward(id);
        return getCustomRewards();
    }
    
    @RPCMethodAnnotation(name = "query_logs", params = "method?;users?;limit")
    public Map getCustomRewardlogs(String method,String users,int limit) throws Exception {
        Map map = new HashMap();
        List<Map> result = QueryService.instance.getGmtoolRequestLog(method, users, limit);
        map.put("data", result);
        return map;
    }
    //战报查询
    @RPCMethodAnnotation(name = "query_fightReport", params = "fightId;serverId;dateStr")
    public Map getFightReport(long fightId,int serverId,String dateStr) throws Exception {
        Map map = new HashMap();
        List<Map> result = QueryService.instance.getFightReportLog(fightId, serverId,dateStr);
        map.put("data", result);
        return map;
    }
    
    //查询战斗录像
    @RPCMethodAnnotation(name = "query_fight_vedio_string", params = "fightId;serverId;dateStr")
    public Map getFightReportString(long fightId,int serverId,String dateStr) throws Exception{
        Map map = new HashMap();
        List<Map> result = QueryService.instance.getFightReportString(fightId, serverId,dateStr);
        map.put("data", result.size()>0?result.get(0).get("data"):"");
        return map;
    }
    
    public static void main(String[] args) {
        String url = "42.62.79.61:9721";
        // url ="42.62.79.61:9731";
        Map paramMap = new HashMap();
        // List<Long> userIds = new ArrayList();
        // int[] userIds=new
        // int[]{90086,90098,90105,90071,90106,90101,90116,90095,90066,90082,90491,90093,90089,90104,90493,90111,90492,90108,90091,90103,90496,90473,90482,90107,90096,90484,90115,90603,90994,90064,90123};
        int[] userIds = new int[] {};

        // paramMap.put("zh_CN", userIds);

        // String[] nameStrArray = new String[]{"Jaehaerys"};

        Map<String, String> aaa = new HashMap<String, String>();
        // aaa.put("zh_CN", ""+i);
        // paramMap.put("cm", aaa);
        paramMap.put("t", 123);
        paramMap.put("uids", new int[] { 91116 });
        paramMap.put("token", GMToolServerProtocol.gmtool_token);
        String result = ServerUtility.call(url, "/api2/gmSendNotification", JsonUtils.toString(paramMap).getBytes());
        System.out.print("-----------------------" + result);

    }

    // @RPCMethodAnnotation(name = "draw_bug", params = "ids", auth = false)
    // public void drawBug(String ids) throws Exception {
    // DrawBugResolver resolver = new DrawBugResolver();
    // resolver.loadConf();
    // List<Long> userIds = new ArrayList<Long>();
    // String[] idStrs = ids.split(",");
    // for (String idStr : idStrs) {
    // userIds.add(Long.parseLong(idStr));
    // }
    // resolver.process(userIds);
    // }
    //
    // @RPCMethodAnnotation(name = "draw_recover", params = "ids", auth = false)
    // public void drawBugRecover(String ids) throws Exception {
    // String[] idStrs = ids.split(",");
    // DrawBugResolver resolver = new DrawBugResolver();
    // resolver.loadConf();
    // for (String idStr : idStrs) {
    // resolver.restore(Long.parseLong(idStr));
    // }
    // }
}
