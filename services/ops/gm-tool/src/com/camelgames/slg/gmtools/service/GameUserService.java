package com.camelgames.slg.gmtools.service;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TimeZone;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.transaction.TransactionStatus;

import com.alibaba.fastjson.JSON;
import com.camelgames.api.DefaultRequestContext;
import com.camelgames.api.RPCToken;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.StorageService;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.AllianceInfo;
import com.camelgames.slg.gmtools.bean.UserAccount;
import com.camelgames.slg.gmtools.bean.UserIconInfoBean;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.authorize.User;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.WorkingGroup;
import com.camelgames.slg.gmtools.service.query.QueryData;
import com.camelgames.slg.gmtools.thread.AutoOpenNewServer;
import com.camelgames.slg.gmtools.thread.ScheduleEventManager;
import com.camelgames.superkingserver.bean.UserIcon;
import com.camelgames.tools.JsonUtils;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.tools.ServerUtility;
import com.google.common.collect.Maps;

public class GameUserService {
    public static GameUserService instance;
    JdbcTemplate jdbcTemplate;
    final static Map<Integer,String> languageMap=new HashMap<Integer,String>();
    static{
        languageMap.put(1, "zh_CN");
        languageMap.put(2, "zh_TW");
        languageMap.put(3, "en_US");
        languageMap.put(4, "zh_HK");
        languageMap.put(5, "jp_JP");
        languageMap.put(6, "ko_KR");
        languageMap.put(7, "ar");
        languageMap.put(8, "de");
        languageMap.put(9, "nl");
        languageMap.put(10, "fr");
        languageMap.put(11, "es");
        languageMap.put(12, "pt");
        languageMap.put(13, "ru");
        languageMap.put(14, "indo");
        languageMap.put(15, "th");
        languageMap.put(16, "vn");
        languageMap.put(17, "it");
        languageMap.put(18, "tr");
        languageMap.put(19, "se");
        languageMap.put(20, "heb");
        languageMap.put(21, "my");
        languageMap.put(22, "po");
        languageMap.put(23, "fi");
    }
    
    
    public GameUserService() {
        instance = this;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    public void init() {
        if (Constants.isMainManager()) {
            ScheduleEventManager.instance.submitatFixedRate(new AutoOpenNewServer(), 30000, 30*60*1000);
        }
    }
    public List<Long> getBanUserIdsByIp(int workingGroupId, String ip) {
        final List<Long> ret = new ArrayList<Long>();
        try {
            WorkingGroupManager.instance
                    .getWorkingGroupSsoDbTemplate(workingGroupId)
                    .query("select distinct user_id from ip_count a where ip=? and not exists(select 1 from payment.success_record where user_id = a.user_id) and not exists(select 1 from user_account where id=a.user_id and city_level>8)",
                            new Object[] { ip }, new ResultSetExtractor() {
                                @Override
                                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                                    while (rs.next()) {
                                        ret.add(rs.getLong("user_id"));
                                    }
                                    return null;
                                }
                            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return ret;
    }

    public void banUser(int workingGroupId, int ban_type, String banName, String banValue, int chahtType, long banTime, int serverId, String reason) throws Exception {
        DefaultRequestContext context = DefaultRequestContext.getCurrent();
        RPCToken token = context.getToken();
        User user = AuthorizeService.instance.getTokenUser(token);
        long operateTime = System.currentTimeMillis();

        boolean isIpUserBan = ban_type == 0 && StringUtils.equals(banName, "ip");
        boolean isUserBan = ban_type == 0 && StringUtils.equals(banName, "user_id");
        LoggerService.debug("开始封禁的userid0"+banValue);
        
        
        
        String[] values = banValue.split(",");
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        //List<String> banUseridsList = Arrays.asList(values);
        StringBuilder stringBuilder = new StringBuilder();
        for(String value : values){
            if (StringUtils.isEmpty(value.trim())) {
                continue;
            }
            if(stringBuilder.length()>0){
                stringBuilder.append("," ); 
            }
            stringBuilder.append("\'"+value +"\'"); 
            
        }
        long time = System.currentTimeMillis();
        jdbcTemplate.update("delete from ban_user where ban_type =? and " + banName + " in ("+stringBuilder.toString()+") and ban_chat_type=? and id>0", new Object[] { ban_type, chahtType });
        LoggerService.debug("清理 ban_user 中的user is {},花费的时间 is {}",stringBuilder.toString(),System.currentTimeMillis()-time);
        for (String value : values) {
            LoggerService.debug("开始封禁的userid1"+value);
            if (StringUtils.isEmpty(value.trim())) {
                LoggerService.debug("开始封禁的userid1continue"+value.trim());
                continue;
            }
            if (isUserBan) {
                long userId = Integer.parseInt(value);
                LoggerService.debug("workingGroupId:" +workingGroupId);
                serverId = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(workingGroupId).queryForInt("select server_id from user_account where id = ?", new Object[] { userId });
                LoggerService.debug("开始封禁的serverId"+serverId);
                if (serverId == 0) {
                    continue;
                }

            }
//            if (!StringUtils.isEmpty(value)) {
//                 jdbcTemplate.update("delete from ban_user where ban_type =? and " + banName + "=? and ban_chat_type=? and id>0", new Object[] { ban_type, value, chahtType });
//                
//            }
            LoggerService.debug("开始封禁的userid"+value);
            String sql = "insert into ban_user (`ban_type`,`" + banName + "`,`ban_chat_type`, `end_time`, `server_id`, `time` ) " + "value (?,?,?,?,?,?)";
            LoggerService.debug("执行的封禁sql" + sql);
            jdbcTemplate.update(sql, new Object[] { ban_type, value, chahtType, banTime / 1000, serverId, System.currentTimeMillis() / 1000 });
            LoggerService.debug("执行的封禁sql的各项值::{},{},{},{},{},{}" , ban_type, value, chahtType, banTime / 1000, serverId, System.currentTimeMillis() / 1000);
            StorageService.instance.addBanAndUnBanUserOperateLog(user == null ? "" : user.getName(), "ban", ban_type, StringUtils.isEmpty(reason) ? "" : reason, operateTime, banName, value, serverId,
                    chahtType, banTime == 0, banTime);

            if (isIpUserBan) {
                String ip = value;
                List<Long> ids = getBanUserIdsByIp(workingGroupId, ip);
                for (long id : ids) {
                    serverId = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(workingGroupId).queryForInt("select server_id from user_account where id = ?", new Object[] { id });
                    jdbcTemplate.update("insert into ban_user (`ban_type`,`user_id`,`ip`, `end_time`, `server_id` ,`time`) value (?,?,?,?,?,?)", new Object[] { ban_type, id, ip, banTime / 1000,
                            serverId, System.currentTimeMillis() / 1000 });
                    StorageService.instance.addBanAndUnBanUserOperateLog(user == null ? "" : user.getName(), "ban", ban_type, StringUtils.isEmpty(reason) ? "" : reason, operateTime, "user_id",
                            String.valueOf(id), serverId, chahtType, banTime == 0, banTime);

                }
            }
        }
    }
   
    public boolean unBanUser(int workingGroupId, int ban_type, String banName, String banValue, int serverId, String reason) throws Exception {
        if (StringUtils.isEmpty(banValue)) {
            return false;
        }
        DefaultRequestContext context = DefaultRequestContext.getCurrent();
        RPCToken token = context.getToken();
        User user = AuthorizeService.instance.getTokenUser(token);
        long operateTime = System.currentTimeMillis();

        String[] banValues = banValue.split(",");
        for (String value : banValues) {
            if (StringUtils.isEmpty(value)) {
                continue;
            }
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
            String sql = "delete from ban_user where ban_type=? and " + banName + "=? ";
            List<Object> parList = new ArrayList<Object>();
            parList.add(ban_type);
            parList.add(value);
            // if (chatType != -1) {
            // sql = sql + "  and ban_chat_type=?";
            // parList.add(chatType);
            // }

            if (serverId != -1) {
                parList.add(serverId);
                sql = sql + "   and server_id=?";
            }
            jdbcTemplate.update(sql, parList.toArray());

            StorageService.instance.addBanAndUnBanUserOperateLog(user == null ? "" : user.getName(), "unban", ban_type, reason, operateTime, banName, value, serverId, -1, false, 0);
        }
        return true;

    }

    public List<Map> getServerBanList(int groupId, int serverId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, serverId);
        List<Map> orders = (List<Map>) jdbcTemplate.query("select u.id,u.name,ban_type,ban_chat,end_time from system_ban_user sbu,user_info u where sbu.user_id=u.id", new Object[] {},
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<Map> orders = new ArrayList();
                        while (rs.next()) {
                            Map order = new HashMap();
                            order.put(GMToolServerProtocol.user_id, rs.getLong("id"));
                            order.put(GMToolServerProtocol.name, rs.getString("name"));
                            order.put("ban_type", rs.getInt("ban_type"));
                            order.put("ban_chat_type", rs.getLong("ban_chat"));
                            order.put("end_time", rs.getLong("end_time"));
                            orders.add(order);
                        }
                        return orders;
                    }
                });
        return orders;

    }

    public void setModLog(int groupId, int serverId, long userId, boolean state, String operator) {
        jdbcTemplate.update("insert into user_mod_log (`group`, `server_id`, `user_id`, `mod`, `operator`, `time`) " + "value (?,?,?,?,?,?)", new Object[] { groupId, serverId, userId, state ? 1 : 0,
                operator, System.currentTimeMillis() });
    }

    public List<Map> getModLogs(int groupId) {
        List<Map> orders = (List<Map>) jdbcTemplate.query("select * from user_mod_log where group=" + groupId, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> orders = new ArrayList();
                while (rs.next()) {
                    Map order = new HashMap();
                    order.put(GMToolServerProtocol.user_id, rs.getLong("user_id"));
                    order.put(GMToolServerProtocol.server_id, rs.getLong("server_id"));
                    order.put(GMToolServerProtocol.name, rs.getString("operator"));
                    order.put("mod", rs.getInt("mod"));
                    order.put(GMToolServerProtocol.time, rs.getLong("time"));
                    orders.add(order);
                }
                return orders;
            }
        });
        return orders;

    }

    public void setMod(int groupId, int serverId, long userId, String operator, boolean isMod) throws Exception {
        GameServer gameServer = WorkingGroupManager.instance.getGameServer(groupId, serverId);
        String host = gameServer.getUrl();
        String result = ServerUtility.call(host, "/api2/gmSetMod?u=" + userId + "&mod=" + isMod + "&token="+GMToolServerProtocol.gmtool_token, null);
        LoggerService.debug("url::::::::"+ host+"/api2/gmSetMod?u=" + userId + "&mod=" + isMod  + "&token="+GMToolServerProtocol.gmtool_token);
        if (result != null) {
            Map resultMap = JsonUtils.fromStringToMap(result);
            LoggerService.debug("result:::::::::", resultMap.toString());
            if (resultMap.containsKey("succ") && (Boolean) resultMap.get("succ")) {
                setModLog(groupId, serverId, userId, isMod, operator);
            } else {
                throw new Exception(" set mod error. call server result==" + result);
            }
        } else {
            throw new Exception(" set mod error. call server result== null");
        }

    }

    public List<Map> getServerMod(int groupId, int serverId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, serverId);
        List<Map> orders = (List<Map>) jdbcTemplate.query("select id,name from user_info u where mod_user =1", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> orders = new ArrayList();
                while (rs.next()) {
                    Map order = new HashMap();
                    order.put(GMToolServerProtocol.id, rs.getLong("id"));
                    order.put(GMToolServerProtocol.name, rs.getString("name"));
                    orders.add(order);
                }
                return orders;
            }
        });
        return orders;

    }

    public List<Map> getMods(int groupId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        List<Map> orders = (List<Map>) jdbcTemplate.query("select * from mod_user_online", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> orders = new ArrayList();
                while (rs.next()) {
                    Map order = new HashMap();
                    order.put(GMToolServerProtocol.id, rs.getLong("user_id"));
                    order.put(GMToolServerProtocol.server_id, rs.getString("server_id"));
                    order.put("online", rs.getString("online"));
                    try {
                        String str = rs.getString("simple");
                        Map map = JsonUtils.fromStringToMap(str);
                        order.put(GMToolServerProtocol.name, map.get("nick"));
                    } catch (Exception e) {
                    }
                    orders.add(order);
                }
                return orders;
            }
        });
        return orders;

    }

    public List<Map> getModlog() {
        String sql = "select * from user_mod_log";

        List<Map> rewardLogs = (List<Map>) jdbcTemplate.query(sql, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> logs = new ArrayList();
                while (rs.next()) {
                    Map log = new HashMap();
                    log.put(GMToolServerProtocol.id, rs.getLong("id"));
                    log.put(GMToolServerProtocol.group_id, rs.getLong("group"));
                    log.put(GMToolServerProtocol.server_id, rs.getInt("server_id"));
                    log.put(GMToolServerProtocol.user_id, rs.getLong("user_id"));
                    log.put(GMToolServerProtocol.operator_name, rs.getString("operator"));
                    log.put("mod", rs.getInt("mod"));
                    log.put(GMToolServerProtocol.time, rs.getLong("time"));
                    logs.add(log);
                }
                return logs;
            }
        });
        return rewardLogs;
    }

    public List<Map> getWelfares(int workingGroupId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        List<Map> orders = (List<Map>) jdbcTemplate.query("select * from welfares", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> orders = new ArrayList();
                while (rs.next()) {
                    Map order = new HashMap();
                    order.put(GMToolServerProtocol.id, rs.getLong("id"));
                    order.put(GMToolServerProtocol.name, rs.getString("name"));
                    order.put("user_ids", rs.getString("user_ids"));
                    order.put("rewards", rs.getString("rewards"));
                    orders.add(order);
                }
                return orders;
            }
        });
        return orders;
    }

    public void delWelfares(int workingGroupId, long id) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        jdbcTemplate.update("delete  from welfares where id=" + id);
    }

    public void createWelfares(int workingGroupId, String name, String userIds, String rewards) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        jdbcTemplate.update("insert welfares (name,user_ids,rewards) values (?,?,?)", new Object[] { name, userIds, rewards });
    }

    public void updateWelfares(int workingGroupId, int id, String name, String userIds, String rewards) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        jdbcTemplate.update("update welfares set name=?,user_ids=?,rewards=? where id=?", new Object[] { name, userIds, rewards, id });
    }

    // http://52.34.224.237:9620/api2/ssoExchangeAuth?id= &id2=
    public String exchangeUser(int workingGroupId, long userId, long targetUserId, boolean isCheck) throws Exception {
        WorkingGroup workingGroup = WorkingGroupManager.instance.getWorkingGroup(workingGroupId);
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(workingGroupId);
        List<Map> userList = (List) jdbcTemplate
                .query("select id,auth_key,name,last_login_time from user_account where device_id =(select device_id from user_account where id=?) and device_id is not null and device_id <>'' order by last_login_time",
                        new Object[] { userId }, new ResultSetExtractor() {
                            @Override
                            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                                List<Map> userList = new ArrayList<Map>();
                                while (rs.next()) {
                                    Map map = new HashMap();
                                    map.put("id", rs.getLong("id"));
                                    map.put("auth_key", rs.getString("auth_key"));
                                    map.put("name", rs.getString("name"));
                                    map.put("last_login_time", rs.getLong("last_login_time"));

                                    userList.add(map);
                                }
                                return userList;
                            }
                        });
        if (userList.size() == 0) {
            throw new Exception("user device id is null");
        }
        if (isCheck) {
            String host = workingGroup.getSsoServer().getUrl();
            return ServerUtility.call(host, "/api2/ssoExchangeAuth?id=" + userId + "&id2=" + targetUserId, null);

        } else {
            boolean isExist = false;
            for (Map map : userList) {
                if (((Long) map.get("id")).longValue() == targetUserId) {
                    isExist = true;
                }
            }
            if (isExist) {
                long deadId = (Long) userList.get(userList.size() - 1).get("id");
                if (deadId != userId) {
                    String host = workingGroup.getSsoServer().getUrl();
                    return ServerUtility.call(host, "/api2/ssoExchangeAuth?id=" + userId + "&id2=" + deadId, null);
                } else {
                    throw new Exception("auth key is already chenge!");
                }
            } else {
                throw new Exception(targetUserId + " deviceId is not match  device:" + userList.get(0).get("device_id"));

            }

        }

    }

    public List<Map> getAllBanUser(int workingGroupId, String parName, String chars) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        while (chars.startsWith(",")) {
            chars.substring(1, chars.length());
        }
        while (chars.endsWith(",")) {
            chars.substring(0, chars.length() - 1);
        }
        String sql = "select * from ban_user order by id desc limit 2000";
        String[] paramValue = new String[] {};
        if (!StringUtils.isEmpty(chars)) {
            String param = "";
            paramValue = chars.split(",");
            for (int i = 0; i < paramValue.length; i++) {
                if (param.length() > 0) {
                    param = param + ",";
                }
                param = param + "?";
            }
            sql = "select * from ban_user where " + parName + " in (" + param + ")  order by id desc";

        }
        List<Map> banUserList = (List) jdbcTemplate.query(sql, paramValue, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> banUserList = new ArrayList<Map>();
                while (rs.next()) {
                    Map map = new HashMap();
                    map.put("id", rs.getLong("id"));
                    map.put("user_id", rs.getLong("user_id"));
                    map.put("name", rs.getString("name"));
                    map.put("authKey", rs.getString("authKey"));
                    map.put("device_id", rs.getString("device_id"));
                    map.put("ip", rs.getString("ip"));
                    map.put("ban_type", rs.getInt("ban_type"));
                    map.put("chat_type", rs.getString("ban_chat_type"));
                    map.put("end_time", rs.getInt("end_time"));
                    map.put("server_id", rs.getInt("server_id"));
                    banUserList.add(map);
                }
                return banUserList;
            }
        });

        return banUserList;
    }

    public void banIcon(int workingGroupId, long id) throws Exception {
        /**
         * 待审核, 上传成功 WaittingApprove(1), 审核成功 ApproveSuccess(2), 审核失败
         * ApproveFailed(3),
         */

        String sql = "update user_icon_info set status=? where id =?";

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getIconDbTemplate(workingGroupId);

        jdbcTemplate.update(sql, new Object[] { 3, id });

    }

    public void addNewServerUserLimit(int workingGroupId, int serverType, int count) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);

        jdbcTemplate.update("insert into new_server_user_limit (server_type,max_limit) values (?,?)", new Object[] { serverType, count });
    }

    public void updateNewServerUserLimit(int workingGroupId, int id, int server_type, int count) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);

        jdbcTemplate.update("update new_server_user_limit set server_type=?,max_limit=? where id =?", new Object[] { server_type, count, id });

    }

    public void deleteNewServerUserLimit(int workingGroupId, int id) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);

        jdbcTemplate.update("delete from new_server_user_limit  where id =?", new Object[] { id });

    }

    public List<Map> getNewServerUserLimit(int groupId) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        List<Map> ret = (List<Map>) jdbc.query("select * from new_server_user_limit", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> list = new ArrayList<Map>();
                while (rs.next()) {
                    Map item = new HashMap();
                    item.put("id", rs.getInt("id"));
                    item.put("country", rs.getString("country"));
                    item.put("max_count", rs.getLong("max_limit"));
                    item.put("server_type", rs.getLong("server_type"));

                    list.add(item);
                }
                return list;
            }
        });

        return ret;
    }

    public void clearIosApn(int groupId, String userIds) throws Exception {
        Map<Integer, List<Long>> idServerMap = new HashMap<Integer, List<Long>>();
        List<Long> idList = new ArrayList<Long>();
        for (String idStr : userIds.split(",")) {
            if (StringUtils.isEmpty(idStr)) {
                continue;
            }
            long id = Long.parseLong(idStr);
            idList.add(id);
        }
        List<UserAccount> list = getUserAccount(groupId, idList);
        for (UserAccount account : list) {
            List<Long> serverUserList = idServerMap.get(account.getServerId());
            if (serverUserList == null) {
                serverUserList = new ArrayList<Long>();
                idServerMap.put(account.getServerId(), serverUserList);
            }
            serverUserList.add(account.getId());
        }
        Map paramMap = new HashMap();
        for (int serverId : idServerMap.keySet()) {

            paramMap.put("id", idServerMap.get(serverId));
            paramMap.put("token", GMToolServerProtocol.gmtool_token);
            String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
            String result = ServerUtility.call(url, "/api2/gmClearUserApn", JsonUtils.toString(paramMap).getBytes());
            LoggerService.debug("delete iocs apn  from {} param={} result:{}", (url + "/api2/gmClearUserApn"), JsonUtils.toString(paramMap), result);
            Map resultMap = JsonUtils.fromStringToMap(result);

            if (resultMap == null || !resultMap.containsKey("succ") || !(Boolean) resultMap.get("succ")) {
                throw new Exception("delete iocs apn  error, call server serverId=" + serverId + " result:" + result);
            }
        }

    }
    
    /**
     * 清理清除联盟描述 
     * @param groupId
     * @param userIds
     * @throws Exception
     */
    public void clearAllianceDes(int groupId, String userIds) throws Exception {
        Map<Integer, List<Long>> idServerMap = new HashMap<Integer, List<Long>>();
        List<Long> idList = new ArrayList<Long>();
        for (String idStr : userIds.split(",")) {
            if (StringUtils.isEmpty(idStr)) {
                continue;
            }
            long id = Long.parseLong(idStr);
            idList.add(id);
        }
        List<AllianceInfo> list = getAllianceInfo(groupId, idList);
        for (AllianceInfo account : list) {
            List<Long> allianList = idServerMap.get(account.getServerId());
            if (allianList == null) {
                allianList = new ArrayList<Long>();
                idServerMap.put(account.getServerId(), allianList);
            }
            allianList.add(account.getId());
        }
        Map paramMap = new HashMap();
        for (int serverId : idServerMap.keySet()) {

            paramMap.put("aid", idServerMap.get(serverId));
            paramMap.put("token", GMToolServerProtocol.gmtool_token);
            String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
            String result = ServerUtility.call(url, "/api_test/gmClearAllianceDesc", JsonUtils.toString(paramMap).getBytes());
            LoggerService.debug("delete iocs apn  from {} param={} result:{}", (url + "/api2/gmClearAllianceDesc"), JsonUtils.toString(paramMap), result);
            Map resultMap = JsonUtils.fromStringToMap(result);

            if (resultMap == null || !resultMap.containsKey("succ") || !(Boolean) resultMap.get("succ")) {
                throw new Exception("delete ClearAllianceDesc apn  error, call server aid=" + serverId + " result:" + result);
            }
        }

    }
    public Map<Integer, List<Long>> getUserServers(List<UserAccount> users) throws Exception {
        Map<Integer, List<Long>> idMap = new HashMap<Integer, List<Long>>();
        for (UserAccount account : users) {
            List list = idMap.get(account.getServerId());
            if (list == null) {
                list = new ArrayList<Long>();
                idMap.put(account.getServerId(), list);
            }
            list.add(account.getId());
        }
        return idMap;
    }

    public Map<Integer, List<Long>> getAllianceServers(List<AllianceInfo> alliances) throws Exception {
        Map<Integer, List<Long>> idMap = new HashMap<Integer, List<Long>>();
        for (AllianceInfo alliance : alliances) {
            List list = idMap.get(alliance.getServerId());
            if (list == null) {
                list = new ArrayList<Long>();
                idMap.put(alliance.getServerId(), list);
            }
            list.add(alliance.getId());
        }
        return idMap;
    }

    public UserAccount getUserAccount(int workingGroupId, long userId) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(workingGroupId);
        UserAccount user = (UserAccount) jdbcTemplate.query("select * from user_account where id=?", new Object[] { userId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    UserAccount account = new UserAccount();
                    account.processRow(rs);
                    return account;
                }
                return null;
            }
        });
        return user;
    }

    public List<UserAccount> getUserAccount(int workingGroupId, List<Long> userIds) throws Exception {
        String idStr = "";
        for (Long id : userIds) {
            if (idStr != "") {
                idStr = idStr + ",";
            }
            idStr = idStr + id;
        }
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(workingGroupId);
        List<UserAccount> userList = (List<UserAccount>) jdbcTemplate.query("select * from user_account where id in (" + idStr + ")", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<UserAccount> list = new ArrayList<UserAccount>();
                while (rs.next()) {
                    UserAccount account = new UserAccount();
                    account.processRow(rs);
                    list.add(account);
                }
                return list;
            }
        });
        return userList;
    }

    public List<UserAccount> getUserAccountByName(int workingGroupId, List<String> userNames) throws Exception {
        String nameStr = "";
        for (String name : userNames) {
            if (nameStr != "") {
                nameStr = nameStr + ",";
            }
            nameStr = nameStr + "'" + name + "'";
        }
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(workingGroupId);
        List<UserAccount> userList = (List<UserAccount>) jdbcTemplate.query("select * from user_account where name in (" + nameStr + ")", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<UserAccount> list = new ArrayList<UserAccount>();
                while (rs.next()) {
                    UserAccount account = new UserAccount();
                    account.processRow(rs);
                    list.add(account);
                }
                return list;
            }
        });
        return userList;
    }

    public List<AllianceInfo> getAllianceInfo(int workingGroupId, List<Long> ids) throws Exception {
        String idStr = "";
        for (Long id : ids) {
            if (idStr != "") {
                idStr = idStr + ",";
            }
            idStr = idStr + id;
        }
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(workingGroupId);
        List<AllianceInfo> allianceList = (List<AllianceInfo>) jdbcTemplate.query("select * from alliance_info where id in (" + idStr + ")", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<AllianceInfo> list = new ArrayList<AllianceInfo>();
                while (rs.next()) {
                    AllianceInfo alliance = new AllianceInfo();
                    alliance.processRow(rs);
                    list.add(alliance);
                }
                return list;
            }
        });
        return allianceList;
    }

    public UserAccount getUserAccountByName(int workingGroupId, String userName) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(workingGroupId);
        UserAccount user = (UserAccount) jdbcTemplate.query("select * from user_account where name =?", new Object[] { userName }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    UserAccount account = new UserAccount();
                    account.processRow(rs);
                    return account;
                }
                return null;
            }
        });
        return user;
    }

    public UserAccount getUserAccountById(int workingGroupId, long userId) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(workingGroupId);
        UserAccount user = (UserAccount) jdbcTemplate.query("select * from user_account where id =?", new Object[] { userId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    UserAccount account = new UserAccount();
                    account.processRow(rs);
                    return account;
                }
                return null;
            }
        });
        return user;
    }

    public AllianceInfo getAllianceInfo(int workingGroupId, long allianceId) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(workingGroupId);
        AllianceInfo alliance = (AllianceInfo) jdbcTemplate.query("select * from alliance_info where id =?", new Object[] { allianceId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                while (rs.next()) {
                    AllianceInfo alliance = new AllianceInfo();
                    alliance.processRow(rs);
                    return alliance;
                }
                return null;
            }
        });
        return alliance;
    }

    public List<Map> queryTaiqiChannelUser(int workingGroupId, String channelUserId, long userId, String userName) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(workingGroupId);
        String sql = "select * from user_account where 1<>1 ";
        if (userId > 0) {
            sql = sql + " or id=" + userId;
        }
        if (!StringUtils.isEmpty(userName)) {

            sql = sql + " or name='" + userName + "'";
        }
        List<Map> userList = (List<Map>) jdbcTemplate.query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public List<Map> extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> userList = new ArrayList<Map>();
                while (rs.next()) {
                    Map map = new HashMap();
                    map.put("id", rs.getLong("id"));
                    map.put("name", rs.getString("name"));
                    map.put("server_id", rs.getInt("server_id"));
                    userList.add(map);
                }
                return userList;
            }
        });

        if (!StringUtils.isEmpty(channelUserId) || userId > 0) {
            List<Map> re2 = (List<Map>) jdbcTemplate.query("select * from user_account account, taiqi_user taiqi where account.id=taiqi.user_id and (taiqi_user_id=? or taiqi.user_id=?)",
                    new Object[] { channelUserId, userId }, new ResultSetExtractor() {
                        @Override
                        public List<Map> extractData(ResultSet rs) throws SQLException, DataAccessException {
                            List<Map> userList = new ArrayList<Map>();
                            while (rs.next()) {
                                Map map = new HashMap();
                                map.put("id", rs.getLong("id"));
                                map.put("name", rs.getString("name"));
                                map.put("server_id", rs.getInt("server_id"));
                                map.put("taiqi_user_id", rs.getString("taiqi_user_id"));
                                userList.add(map);
                            }
                            return userList;
                        }
                    });
            for (Map userM : re2) {
                boolean isExist = false;
                for (Map user : userList) {
                    if (user.get("id") == userM.get("id")) {
                        isExist = true;
                        user.put("taiqi_user_id", userM.get("taiqi_user_id"));
                    }

                }
                if (!isExist) {
                    userList.add(userM);
                }

            }
        }

        return userList;

    }

    public void bindTaiqiChannelUser(int workingGroupId, String channelUserId, long targetUserId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(workingGroupId);
        jdbcTemplate.update("delete from taiqi_user where taiqi_user_id=?", new Object[] { channelUserId });
        jdbcTemplate.update("delete from taiqi_user where user_id=?", new Object[] { targetUserId });
        jdbcTemplate.update("insert into taiqi_user (taiqi_user_id, user_id) values (?,?)", new Object[] { channelUserId, targetUserId });

    }

    // select date_id,device_id,device_model,sum(login_count) from
    // operate_device_log where date_id in (20180418,20180417,20180416) and
    // user_id = 12406375 group by date_id,device_id,device_model;

    private List<Map> getThreeDayLoginDevice(JdbcTemplate jdbcTemplate, final long userId, String dateStr) {

        String sql = "select user_id,date_id,device_id,device_model,sum(login_count) login_count from operate_device_log where date_id in (" + dateStr
                + ") and user_id =? group by user_id,date_id,device_id,device_model;";
        List<Map> re2 = (List<Map>) jdbcTemplate.query(sql, new Object[] { userId }, new ResultSetExtractor() {
            @Override
            public List<Map> extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> userList = new ArrayList<Map>();
                while (rs.next()) {
                    Map map = new HashMap();
                    map.put("user_id", rs.getLong("user_id"));
                    map.put("date_id", rs.getString("date_id"));
                    map.put("device_id", rs.getString("device_id"));
                    map.put("device_model", rs.getString("device_model"));
                    map.put("login_count", rs.getString("login_count"));
                    map.put("trust_type", 0);
                    userList.add(map);
                }
                return userList;
            }
        });
        return re2;

    }

    private List<Map> getUserTrustDevice(JdbcTemplate jdbcTemplate, final long userId) {
        String sql = "SELECT user_id,register_device as trust_device, 1 as trust_type FROM user_device where user_id=? and register_device<>''" + "union all "
                + "SELECT user_id,trust_device, 2 as trust_type FROM user_device where user_id=? and trust_device <>''" + " union all "
                + " select user_id,trust_device,3 as trust_type from user_device_pool where user_id=? and trust_device<>'';";
        List<Map> re2 = (List<Map>) jdbcTemplate.query(sql, new Object[] { userId, userId, userId }, new ResultSetExtractor() {
            @Override
            public List<Map> extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> deviceList = new ArrayList<Map>();
                Map<String, Map> deviceMap = new HashMap<String, Map>();
                while (rs.next()) {
                    Map map = new HashMap();
                    map.put("user_id", rs.getLong("user_id"));
                    map.put("device_id", rs.getString("trust_device"));
                    map.put("trust_type", rs.getString("trust_type"));
                    if (!deviceMap.containsKey(rs.getString("trust_device"))) {
                        deviceList.add(map);
                        deviceMap.put(rs.getString("trust_device"), map);
                    }

                }
                return deviceList;
            }
        });
        return re2;

    }

    public List<Map> getThreeDayLoginDeviceAndTrustDevice(int groupId, final long userId) throws Exception {
        Date currentDate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentDate);

        String date1 = new SimpleDateFormat("yyyyMMdd").format(currentDate);
        calendar.add(Calendar.DATE, -1);
        String date2 = new SimpleDateFormat("yyyyMMdd").format(calendar.getTime());
        calendar.add(Calendar.DATE, -1);
        String date3 = new SimpleDateFormat("yyyyMMdd").format(calendar.getTime());
        String dateStr = date1 + "," + date2 + "," + date3;

        UserAccount account = GameUserService.instance.getUserAccount(groupId, userId);
        if (account == null) {
            throw new Exception("account is not exist");
        }
        JdbcTemplate userjdbcTemplate = WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, account.getServerId());
        List<Map> loginDevices = getThreeDayLoginDevice(userjdbcTemplate, userId, dateStr);
        List<Map> trustDevices = getUserTrustDevice(userjdbcTemplate, userId);
        for (Map map : trustDevices) {
            String deviceId = (String) map.get("device_id");
            boolean isExist = false;
            for (Map loginMap : loginDevices) {
                String login_device = (String) loginMap.get("device_id");
                if (StringUtils.equals(deviceId, login_device)) {
                    isExist = true;
                    loginMap.put("trust_type", map.get("trust_type"));
                    continue;
                }

            }
            if (!isExist) {
                map.put("date_id", 0);
                map.put("device_model", "");
                map.put("login_count", 0);
                loginDevices.add(map);
            }

        }
        if (loginDevices.size() == 0) {
            return loginDevices;
        }
        String deviceIDs = "";
        for (Map map : loginDevices) {
            if (deviceIDs.length() > 0) {
                deviceIDs = deviceIDs + ",";
            }
            deviceIDs = deviceIDs + "'" + (String) map.get("device_id") + "'";

        }
        List<GameServer> gameServers = CustomQueryGroupManager.instance.getDefaultWorkingGroup().getGameServers();
        String serverIds = "";
        for (GameServer server : gameServers) {
            if (server.getGameServerId() <= 0) {
                continue;
            }
            if (serverIds.length() > 0) {
                serverIds = serverIds + ",";
            }
            serverIds = serverIds + server.getGameServerId();

        }
        int queryId = 1256;
        Map conditions = new HashMap();
        conditions.put("@@date_id", dateStr);
        conditions.put("@@device_id", deviceIDs);
        QueryData data = CustomQueryService.instance.queryData(queryId, serverIds, conditions);
        if (data != null) {
            List<Map<String, String>> dataList = data.getMapList();
            for (Map<String, String> countMap : dataList) {
                for (Map map : loginDevices) {
                    if (StringUtils.equals((String) map.get("device_id"), (String) countMap.get("device_id"))) {
                        int count = map.containsKey("user_count") ? (Integer) map.get("user_count") : 0;
                        map.put("user_count", count + Integer.parseInt((String) countMap.get("user_count")));
                    }

                }

            }

        }

        return loginDevices;

    }

    public void addUserTrustDevice(int groupId, final long userId, String deviceId, int trustType) throws Exception {
        UserAccount account = GameUserService.instance.getUserAccount(groupId, userId);
        if (account == null) {
            throw new Exception("account is not exist");
        }
        JdbcTemplate userjdbcTemplate = WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, account.getServerId());
        switch (trustType) {
        // 不是信任设备
        case 0:
            userjdbcTemplate.update("insert into user_device_pool (user_id,trust_device) values (?,?)", new Object[] { userId, deviceId });
            break;
        // 注册设备
        case 1:
            // 信任设备表1
        case 2:
            // 信任设备表2
        case 3:

        }
    }

    public void deleteUserTrustDevice(int groupId, final long userId, String deviceId, int trustType) throws Exception {
        UserAccount account = GameUserService.instance.getUserAccount(groupId, userId);
        if (account == null) {
            throw new Exception("account is not exist");
        }
        JdbcTemplate userjdbcTemplate = WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, account.getServerId());
        switch (trustType) {
        // 不是信任设备
        case 0:
            // 注册设备
        case 1:
            break;
        // 信任设备表1
        case 2:
            userjdbcTemplate.update("update user_device set trust_device=? ,last_time=0 where user_id=? ", new Object[] { "", userId });
            break;
        // 信任设备表2
        case 3:
            userjdbcTemplate.update("delete from  user_device_pool where user_id=? and trust_device=?  ", new Object[] { userId, deviceId });
            break;
        }
    }

   /**
     * @param   filter_amazon_recharge 是否封亚马逊代充
     * */
    public void openNewServer(int groupId, int serverId, int type,boolean trustDevice,boolean filterChat) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        Map server = (Map) jdbcTemplate.query("select * from server_info where id=?", new Object[] { serverId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    Map server = new HashMap();
                    server.put("status", rs.getInt("status"));
                    server.put("id", rs.getInt("id"));
                    server.put("is_open", rs.getBoolean("is_open"));
                    return server;
                }
                return null;
            }
        });
        if (server == null) throw new Exception("open the new Server error server :"+serverId+" is null");
        
        if ((Integer)server.get("status")!= 2) throw new Exception("open the new Server error server: "+serverId+" status ="+ server.get("status"));
        int open_zone_id = 1;
        //STATUS_MAINTAIN(-1), //STATUS_HOT(0),        STATUS_NEW(1), STATUS_HIDDEN(2), STATUS_AUDIT(3), STATUS_FULL(4);
        jdbcTemplate.update("update server_info set status=?, is_cn_group=?, is_open=?, zone_id=? where id=?", new Object[] { 1 , type,1,open_zone_id, serverId});
        ActivityService.instance.updateServerLoopOpenTime(groupId, serverId, System.currentTimeMillis());
   ///     if(filterChat){
   //         ActivityService.instance.insertCNAndTaiQi(groupId,serverId);//国服和泰奇
   //         ActivityService.instance.insertCN(groupId, serverId);//只适用国服     
   //     }
   //     if(trustDevice){
   //         ActivityService.instance.serverTrustDevice(groupId,serverId);
   //     }
        
        String result = ServerUtility.call(WorkingGroupManager.instance.getDeployServerUrl(), "/api/update_server_local_status?group_id="+groupId+"&server_id="+serverId+"&type="+type);
        if (result == null || !result.contains("\"success\":true"))  throw new Exception("open the new Server error last step update deploy serror server: "+serverId+" status ="+ server.get("status"));
    }
    
    //获取最新密码
    public Map queryNewAccountLockPassword(int groupId,int serverId,long uid,String date) throws Exception{
        String sql="select * from request_log_"+date+" where user_id=? and `name`='doSafeCodeOp' and value5=830015 and value2=4";
        JdbcTemplate jdbc = WorkingGroupManager.instance.getGameServerLogDbTemplate(groupId, serverId);
        return (Map)jdbc.query(sql,new Object[]{uid}, new ResultSetExtractor(){
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map<String,String> map=new HashMap<String,String>();
                if(rs.next()){
                    String value3=rs.getString("value3");
                    map.put("password", value3);
                }
                return map;
            }
        });
    }
    
    //查看密保问题历史
    public List queryHistoryAccountLockPassword(int groupId,int serverId,long uid,String date) throws Exception{
        String sqlTemplate="select * from request_log_{{date}} where user_id=? and `name`='doSafeCodeOp' and value6=830015";
        
        List<String> dateList = wrapDate(date);
        if(dateList.size()>7){throw new Exception("日期范围不能超过7天");}
        
        StringBuilder sb=new StringBuilder();
        for(String date1:dateList){
            String sql1 = sqlTemplate.replace("{{date}}", date1);
            sb.append(sql1);
            sb.append(" union all ");
        }
        String sql=sb.toString().substring(0, sb.toString().lastIndexOf(" union all "));
        Object[] params=new Object[dateList.size()];
        Arrays.fill(params, uid);
        JdbcTemplate jdbc = WorkingGroupManager.instance.getGameServerLogDbTemplate(groupId, serverId);
        return jdbc.query(sql, params, new RowMapper(){
            @Override
            public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
               //value2=问题答案 value4=登陆密码 value7=问题ID
               Map<String,Object> map=new HashMap<String,Object>();
               map.put("answer", decode(rs.getString("value2")));
               map.put("pwd", rs.getString("value4"));
               map.put("questionId", rs.getString("value7"));
               return map;
            }
        });
    }
    //玩家关开锁记录查询
    public List queryAccountLockOpen_CloseRecords(int groupId,int serverId,long uid,String date) throws Exception{
        String sqlTemplate="select *,from_unixtime(`timestamp`/1000) as date from request_log_{{date}} where user_id=? and `name`='doSafeCodeOp' and value2=4 and (value4=830015 or value5=830015)";
        
        List<String> dateList = wrapDate(date);
        if(dateList.size()>7){throw new Exception("日期范围不能超过7天");}
        StringBuilder sb=new StringBuilder();
        for(String date1:dateList){
            String sql1 = sqlTemplate.replace("{{date}}", date1);
            sb.append(sql1);
            sb.append(" union all ");
        }
        String sql=sb.toString().substring(0, sb.toString().lastIndexOf(" union all "));
        Object[] params=new Object[dateList.size()];
        Arrays.fill(params, uid);
        
        JdbcTemplate jdbc = WorkingGroupManager.instance.getGameServerLogDbTemplate(groupId, serverId);
        return jdbc.query(sql, params, new RowMapper(){
            @Override
            public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
               //value2=问题答案 value4=登陆密码 value7=问题ID
               Map<String,Object> map=new HashMap<String,Object>();
               String value4=rs.getString("value4");
               String value5=rs.getString("value5");
               if("830015".equals(value4)&&!"830015".equals(value5)){
                   map.put("lockOperate", "关锁");
               }else if("".equals(value5)&&!"".equals(value4)){
                   map.put("lockOperate", "开锁");
               }else{
                   map.put("lockOperate", "未知");
               }
               map.put("date", rs.getString("date"));
               return map;
            }
        });
    }
    
    
    private List<String> wrapDate(String date){
        List<String> result=new ArrayList<String>();
        if(!date.contains("-")){result.add(date);return result;}
        
        final SimpleDateFormat format=new SimpleDateFormat("yyMMdd");
        format.setTimeZone(TimeZone.getTimeZone("GMT+8:00"));
        
        String[] tem=date.split("-");
        List<String> list = Arrays.asList(tem);
        
        Collections.sort(list, new Comparator<String>(){
            @Override
            public int compare(String o1, String o2) {
                 long o11=parse(o1,format);
                 long o21=parse(o2,format);
                 return o11-o21>0?1:(o11-o21==0?0:-1);
            }
         });
        Calendar o1 = Calendar.getInstance(TimeZone.getTimeZone("GMT+8:00"));
        o1.setTimeInMillis(parse(list.get(0),format));
        Calendar o2 = Calendar.getInstance(TimeZone.getTimeZone("GMT+8:00"));
        o2.setTimeInMillis(parse(list.get(1),format));
        result.add(list.get(0));
        while(o1.before(o2)){
            o1.add(Calendar.DAY_OF_MONTH,1);
            result.add(format.format(o1.getTime()));
        }
        return result;
    }
    public long parse(String str,SimpleDateFormat format){
        long result=-1;
        try {
            result=format.parse(str).getTime();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return result;
    }
    
    
    public List queryNowAccountLockPassword(int groupId,int serverId,long uid) throws Exception{
        String sql="select * from user_safe_code where user_id=?";
        JdbcTemplate jdbc = WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, serverId);
        return jdbc.query(sql, new Object[]{uid}, new RowMapper(){
            @Override
            public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
                    // safe_code_id:密保问题ID, safe_code:密保答案 login_code:登陆密码 safe_device:登陆设备 use_safe_code=0关闭设置账号所 use_safe_code=1开启账号锁
                    Map<String,Object> map=new HashMap<String,Object>();
                    map.put("securityId", rs.getString("safe_code_id"));
                    map.put("securityAnswer", rs.getString("safe_code"));
                    map.put("loginPwd", rs.getString("login_code"));
                    map.put("deviceId", rs.getString("safe_device"));
                    map.put("status", rs.getBoolean("use_safe_code"));
                    map.put("uid", rs.getLong("user_id"));
                    return map;
            }
        });
    }
    //修改账号锁的状态
    public void updateLockStatus(int groupId,int serverId,long uid,boolean use_safe_code) throws Exception{
        String sql="update user_safe_code set use_safe_code=? where user_id=?";
        JdbcTemplate jdbc = WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, serverId);
        LoggerService.debug("update account lock status use_safe_code={} uid={},serverId={}", use_safe_code, uid, serverId);
        jdbc.update(sql, new Object[]{use_safe_code,uid});
    }
    //清除锁信息
    public void clearLockInfo(int groupId,int serverId,long uid) throws Exception{
        String sql="update user_safe_code set safe_code_id=0, safe_code='' , login_code='', safe_device='', use_safe_code=0 where user_id=?";
        JdbcTemplate jdbc = WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, serverId);
        LoggerService.debug("clear account lock uid={},serverId={}",uid, serverId);
        jdbc.update(sql, new Object[]{uid});
    }
    //解码
    private String decode(String str){
        String result=str;
        try {
            result=URLDecoder.decode(str,"UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return result;
        }
        return result;
    }
    
    //查询带有特定标记的账号
    public List<Map>query_accounts_with_flag(int groupId,String serverIds,int flag) throws Exception{
        List<Map> result=new ArrayList<Map>();
        if(flag==0){throw new Exception("不能查看标记为0的用户信息");}
        String sqlTemplate="select {{server_id}} as serverid,u.id as uid,u.name,u.last_sync_time,u.gmtag as flag,b.level from user_info u,user_building b where u.id=b.user_id and b.gid=16842755 and u.gmtag=?";
        JdbcTemplate gsJdbc =null;
        String[] ids=serverIds.split(",");
        for(String idstr:ids){
            gsJdbc = WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, Integer.valueOf(idstr));
            List<Map> data=gsJdbc.query(sqlTemplate.replace("{{server_id}}", idstr),new Object[]{flag}, new RowMapper(){
                @Override
                public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
                    Map<String,Object> map=new HashMap();
                    map.put("serverId", rs.getInt("serverid"));
                    map.put("uid", rs.getLong("uid"));
                    map.put("name", rs.getString("name"));
                    map.put("last_sync_time", getDateOfUTC(rs.getInt("last_sync_time")*1000l));
                    map.put("flag", rs.getInt("flag"));
                    map.put("cityLevel", (rs.getInt("level")+1));
                    return map;
            }});
            result.addAll(data);
        }
        return result;
    }
    
    //标记账号
    public Map flag_accounts(int groupId,String serverId,String uids,int flag) throws Exception{
        JdbcTemplate ssoJdbc = CustomQueryGroupManager.instance.getSsoDbTemplate();
        List<Map<String,Long>> list = (List<Map<String,Long>>)ssoJdbc.query("select id uid,server_id from user_account where id in ("+uids+")",new RowMapper(){
            @Override
            public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
                Map<String,Long> map=new HashMap<String,Long>();
                map.put("uid", rs.getLong("uid"));
                map.put("serverId", Long.valueOf(rs.getInt("server_id")));
                return map;
            }
        });
        Map<Long,List<Long>> clazz=new HashMap<Long,List<Long>>();
        for(Map<String,Long> item:list){
            if(!clazz.containsKey(item.get("serverId"))){clazz.put(item.get("serverId"), new ArrayList<Long>());}
            clazz.get(item.get("serverId")).add(item.get("uid"));
        }
        Set<Entry<Long, List<Long>>> entrys = clazz.entrySet();
        Iterator<Entry<Long, List<Long>>> its = entrys.iterator();
        String sql="update user_info set gmtag=? where id in ({{uid}})";
        while(its.hasNext()){
            Entry<Long, List<Long>> entry = its.next();
            JdbcTemplate gsJdbc =WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId,Integer.valueOf(entry.getKey().toString()));
            gsJdbc.update(sql.replace("{{uid}}", StringUtils.join(entry.getValue(),",")),new Object[]{flag});
        }
        return null;
    }
    //清除账号标记
    public Map clear_flag_of_accounts(int groupId,String serverId,String uids) throws Exception{
        String sql="update user_info set gmtag=0 where id in ("+uids+")";
        JdbcTemplate gsJdbc =WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, Integer.valueOf(serverId));
        gsJdbc.update(sql);
        return null;
    }
    
    private static String getDateOfUTC(long timestamp){
        System.out.println(timestamp);
        SimpleDateFormat format=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        format.setTimeZone(TimeZone.getTimeZone("GMT+00:00"));
        return format.format(new Date(timestamp));
    }
    
    /**查找玩家所有评论*/
    public List<Map<String, Object>> queryCommentOfUser(long uid) throws Exception{
        final SimpleDateFormat format=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        final Object obj = CustomQueryGroupManager.instance.getSsoDbTemplate().query("select server_id from user_account where id=?",new Object[]{uid},new ResultSetExtractor(){
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if(rs.next())return Integer.valueOf(rs.getInt("server_id"));
                return null;
            }
        });
        if(obj==null)throw new Exception("not find a server contained the uid");
        final List<Map<String,Object>> list=new ArrayList<Map<String,Object>>();
        CustomQueryGroupManager.instance.getGameServerDataDbTemplate(Integer.valueOf(obj.toString())).query("select * from topic_comment_text where user_id=?",new Object[]{uid},new ResultSetExtractor(){
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map<String,Object> map=new HashMap<String,Object>();
                    map.put("serverId", obj.toString());
                    map.put("commentId", Long.toString(rs.getLong("id")));
                    map.put("userId", Long.toString(rs.getLong("user_id")));
                    map.put("topicId", Long.toString(rs.getLong("topic_id")));
                    String columnName=languageMap.get(rs.getInt("default_lan"));
                    String comments=StringUtils.isEmpty(columnName)?"not found a mapping language":rs.getString(columnName);
                    try {
                        map.put("comments",(StringUtils.isEmpty(comments)||"not found a mapping language".equals(comments))?"not found a mapping language":URLDecoder.decode(comments, "utf8"));
                    } catch (UnsupportedEncodingException e) {
                        //if exception,not decode
                        map.put("comments",StringUtils.isEmpty(comments)?"":comments);
                        e.printStackTrace();
                    }
                    map.put("sendTime", format.format(new Date(Long.valueOf(rs.getInt("send_time"))*Long.valueOf(1000))));
                    list.add(map);
                }
                return null;
            }
        });
        return list;
    }
    
    /**删除用户评论*/
    public boolean deleteCommentOfUser(int groupId,int serverId,long commentId,long topicId) throws Exception{
        boolean status=false;
        GameServer gameServer = WorkingGroupManager.instance.getGameServer(groupId, serverId);
        String host = gameServer.getUrl();
       // String result = ServerUtility.call(host, "/api_test/gmDeleteTopicComment?tid=" + topicId + "&cid=" + commentId, null);
        String result = ServerUtility.call(host, "/api2/gmDeleteTopicComment?tid=" + topicId + "&cid=" + commentId, null);
        LoggerService.debug("gmDeleteTopicComment result is {}", result);
        if (result != null) {
            Map resultMap = JsonUtils.fromStringToMap(result);
            if (resultMap.containsKey("succ") && (Boolean) resultMap.get("succ")) {
                status=true;
            }
        }
        return status;
    }
    
    /**
     * 通过iconId,获取用户相关信息
     * @param workingGroupId
     * @param iconId
     * @return
     * @throws Exception
     */
    public List<UserIconInfoBean> getUserIconInfoBean(int workingGroupId,  String iconIds) throws Exception {
//        String idStr = "";
//        for (Long id : iconId) {
//            if (idStr != "") {
//                idStr = idStr + ",";
//            }
//            idStr = idStr + id;
//        }
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getIconDbTemplate();
        List<UserIconInfoBean> userList = (List<UserIconInfoBean>) jdbcTemplate.query("select * from user_icon_info where id in (" + iconIds + ")", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<UserIconInfoBean> list = new ArrayList<UserIconInfoBean>();
                while (rs.next()) {
                    UserIconInfoBean account = new UserIconInfoBean();
                    account.process(rs);
                    list.add(account);
                }
                return list;
            }
        });
        return userList;
    }

    /**
     * 自动下载图片，图片审核时违规图片返钻逻辑
     * @param   iconIds1    撤销图片之后会返还钻石的iconId
     * @param   iconIds2    撤销图片之后不会返还钻石iconId
     * */
    public void returnMojosByIconIds(int groupId,String iconIds1,String iconIds2) throws DataAccessException, Exception{
        LoggerService.debug("return mojo iconIds1 is {} ,iconIds2 is {}",iconIds1,iconIds2);
        if(!StringUtils.isEmpty(iconIds1)){
            String[] idStrs=iconIds1.trim().split(",");
            final long[] ids=new long[idStrs.length];
            for(int i=0;i<idStrs.length;i++){
                ids[i]=Long.valueOf(idStrs[i]).longValue();
            }
            int[] result = WorkingGroupManager.instance.getActivityDBTemplate(groupId).batchUpdate("INSERT INTO `illegal_icon` (`icon_id`, `ret_mojo`) VALUES (?, '1')", new BatchPreparedStatementSetter(){
                @Override
                public void setValues(PreparedStatement ps, int i) throws SQLException {
                    ps.setLong(1, ids[i]); 
                }
                
                @Override
                public int getBatchSize() {
                    return ids.length;
                }
            });
            LoggerService.debug("iconIds1 result is {}", JSON.toJSONString(result));
        }
        
        if(!StringUtils.isEmpty(iconIds2)){
            String[] idStrs=iconIds2.trim().split(",");
            final long[] ids=new long[idStrs.length];
            for(int i=0;i<idStrs.length;i++){
                ids[i]=Long.valueOf(idStrs[i]).longValue();
            }
            int[] result = WorkingGroupManager.instance.getActivityDBTemplate(1).batchUpdate("INSERT INTO `illegal_icon` (`icon_id`, `ret_mojo`) VALUES (?, '0')", new BatchPreparedStatementSetter(){
                @Override
                public void setValues(PreparedStatement ps, int i) throws SQLException {
                    ps.setLong(1, ids[i]); 
                }
                
                @Override
                public int getBatchSize() {
                    return ids.length;
                }
            });
            LoggerService.debug("iconIds2 result is {}", JSON.toJSONString(result));
        }
    }
    /**
     * 转移盟主
     * */
    public boolean transferChief(int groupId,int serverId,String uids){
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("token", GMToolServerProtocol.gmtool_token);
        param.put("uids", uids);
        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
        LoggerService.debug("query from {} param={}", (url + "/api2/gmTransferChief"), JsonUtils.toString(param));
        String result = ServerUtility.call(url, "/api2/gmTransferChief", JsonUtils.toString(param).getBytes());
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                LoggerService.debug("transfer chief successfully; api is {} ,param={},result is {}", (url + "/api2/gmTransferChief"), JsonUtils.toString(param), result);
                return true;
            }
        }
        return false;
    }
    /**
     * 关键字屏蔽
     * @throws Exception 
     * */
    public Map banWord(String words) throws Exception{
        Map result = Maps.newHashMap();
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getActivityDBTemplate(1);
        String [] s= words.split(",");
        for(String s1:s){
            String sqlBanShuString = ("INSERT INTO `activity`.`ban_shu` (`word`) VALUES (\'"+s1+"\');");
            String sqlBaDWordName = ("INSERT INTO `activity`.`bad_word_name` (`word`) VALUES (\'"+s1+"\');");
            String sqlBadWord = ("INSERT INTO `activity`.`bad_word` (`word`) VALUES (\'"+s1+"\');");
            LoggerService.debug("开始执行:{}",sqlBanShuString);
            int sqlBanShuStringResult = jdbcTemplate.update(sqlBanShuString);
            LoggerService.debug("开始执行:{}",sqlBaDWordName);
            int sqlBaDWordNameResult = jdbcTemplate.update(sqlBaDWordName);
            LoggerService.debug("开始执行:{}",sqlBadWord);
            int sqlBadWordResult = jdbcTemplate.update(sqlBadWord);
            if(sqlBanShuStringResult ==1 && sqlBaDWordNameResult == 1 && sqlBadWordResult ==1){
                LoggerService.debug("{}封禁成功",s1);
                result.put(s1, "封禁成功");
            }else{
                if(sqlBanShuStringResult == 0){
                    LoggerService.debug("{}在ban_shu,插入失败",s1);
                    result.put(s1, "在ban_shu,插入失败");
                }else if (sqlBaDWordNameResult ==0) {
                    LoggerService.debug("{}在bad_word_name,插入失败",s1);
                    result.put(s1, "在bad_word_name,插入失败");
                }else if(sqlBadWordResult == 0){
                    LoggerService.debug("{}在bad_word,插入失败",s1);
                    result.put(s1, "在bad_word,插入失败");
                }
            }
        }
        return result;
    }

}
