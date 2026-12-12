package com.camelgames.slg.gmtools.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;

public class SLGService {
    public static SLGService instance;
    JdbcTemplate jdbcTemplate;

    public SLGService() {
        instance = this;
    }

    public void addAuditUserIcon(String applyUser, long userId, String name, int groupId, int serverId, int type, int iconId) {
        jdbcTemplate.update("insert into user_icon_audit (`apply_user`, `user_id`, `name`, `type`, `working_group_id`, `server_id`,  `icon_id`, `time` ) " + "value (?,?,?,?,?,?,?,?)", new Object[] {
                applyUser, userId, name, type, groupId, serverId, iconId, System.currentTimeMillis() });
    }

    public List<Map> queryAuditUserIcon(long startTime, long endTime, String ids) {
        String sql = "select * from user_icon_audit  where time>=? and time<?";

        if (!StringUtils.isEmpty(ids)) {
            sql = sql + "  and user_id in (" + ids + ")";

        }
        sql = sql + " order by time desc limit 2000";

        List<Map> rewardLogs = (List<Map>) jdbcTemplate.query(sql, new Object[] { startTime, endTime }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> logs = new ArrayList();
                while (rs.next()) {
                    Map log = new HashMap();
                    log.put(GMToolServerProtocol.id, rs.getLong("id"));
                    log.put(GMToolServerProtocol.user_id, rs.getLong("user_id"));
                    log.put(GMToolServerProtocol.apply_user, rs.getString("apply_user"));
                    log.put(GMToolServerProtocol.type, rs.getInt("type"));
                    log.put(GMToolServerProtocol.group_id, rs.getInt("working_group_id"));
                    log.put(GMToolServerProtocol.server_id, rs.getInt("server_id"));
                    log.put(GMToolServerProtocol.icon, rs.getInt("icon_id"));
                    log.put(GMToolServerProtocol.name, rs.getString("name"));
                    log.put(GMToolServerProtocol.time, rs.getLong("time"));
                    logs.add(log);
                }
                return logs;
            }
        });
        return rewardLogs;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String getFilterUsersStr() {
        Map map = getFilterUsers();
        if (map != null && map.containsKey("value")) {
            return (String) map.get("value");
        }
        return null;
    }

    public String getFilterIpStr() {
        List<String> ips = getFilterIps();
        List<String> quotoIps = new ArrayList<String>();
        for (String ip : ips) {
            quotoIps.add("'" + ip + "'");
        }
        return StringUtils.join(quotoIps, ",");
    }

    public Map getFilterUsers() {
        Map ret = (Map) jdbcTemplate.query("select *  from sys_conf where type=?", new Object[] { "filter_user" }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    Map ret = new HashMap();
                    ret.put("id", rs.getInt("id"));
                    ret.put("type", rs.getString("type"));

                    String filterUsers = rs.getString("value");
                    if (filterUsers == null) {
                        filterUsers = "";
                    }
                    filterUsers = filterUsers.trim();
                    if (filterUsers.startsWith(",")) {
                        filterUsers = filterUsers.substring(1, filterUsers.length());
                    }
                    if (filterUsers.endsWith(",")) {
                        filterUsers = filterUsers.substring(0, filterUsers.length() - 1);
                    }
                    ret.put("value", filterUsers);
                    return ret;
                }
                return null;
            }
        });
        return ret;
    }

    public List<String> getFilterIps() {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1);
            final List<String> ips = new ArrayList<String>();
            jdbcTemplate.query("select *  from ban_user ", new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    while (rs.next()) {
                        ips.add(rs.getString("ip"));
                    }
                    return null;
                }
            });
            return ips;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    public String getBanTimeUserStr() {
        List<String> idStringList = new ArrayList<String>();
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1);
            final List<Long> ids = new ArrayList<Long>();
            jdbcTemplate.query("select distinct user_id from ban_user where ban_type=0 and end_time is not null and end_time>?  ", new Object[] { System.currentTimeMillis() / 1000 },
                    new ResultSetExtractor() {
                        @Override
                        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                            while (rs.next()) {
                                ids.add(rs.getLong("user_id"));
                            }
                            return null;
                        }
                    });
            for (Long id : ids) {
                idStringList.add("'" + id + "'");
            }
        } catch (Exception e) {
            LoggerService.logError("get ban_user from ban_user error.", e);
            return null;
        }
        return StringUtils.join(idStringList, ",");
    }

    public void updateFilterUsers(String userIds) {

        Map ret = (Map) getFilterUsers();
        if (ret == null) {
            jdbcTemplate.update("insert sys_conf(`type`, `value`) value (?,?)", new Object[] { "filter_user", userIds });

        } else {
            jdbcTemplate.update("update sys_conf set  `type`=?, `value`=? where `id`=?", new Object[] { "filter_user", userIds, ret.get("id") });

        }

    }

    public static void main(String[] args) {
        Map request = new HashMap();
        request.put("t", 2);
        request.put("ch_uid", "1667022230250087");
        String url = "/api2/" + "ssoGetAuthKey";

        String resultStr = ServerUtility.call("42.62.79.61:9721", url, request.toString().getBytes());
        System.out.println(resultStr);

    }

    public List<Map> getBadWord(int workingGroupId, String keyword) throws Exception {

        String sql = "select  *  from rsssell_word";
        if (!StringUtils.isEmpty(keyword)) {
            sql = sql + " where word like '%" + keyword + "%'";

        }
        sql = sql + " order by id desc limit 500";
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        List<Map> list = (List<Map>) jdbcTemplate.query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> list = new ArrayList<Map>();
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("id", rs.getString("id"));
                    map.put("word", rs.getString("word"));
                    list.add(map);
                }
                return list;
            }
        });
        return list;
    }

    public void deleteBadWord(int workingGroupId, int id) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        jdbcTemplate.update("delete from rsssell_word where id=" + id);
        return;
    }

    public void addBadWord(int workingGroupId, String word) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        jdbcTemplate.update("insert into rsssell_word (word) values (?)", new Object[] { word });
        return;
    }

    public List<Map> queryIconList(int workingGroupId, String userIds, int startTime, int endTime) throws Exception {
        String sql = "select * from user_icon_info where id in(SELECT max(id) FROM user_icon_info where upload_time>=? and upload_time<?";
        if (!StringUtils.isEmpty(userIds)) {
            sql = sql + " and user_id in (" + userIds + ")";
        }
        sql = sql + " group by user_id ) order by id desc limit 5000";
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getIconDbTemplate(workingGroupId);

        List<Map> iconList = (List<Map>) jdbcTemplate.query(sql, new Object[] { startTime, endTime }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> logs = new ArrayList();
                while (rs.next()) {
                    Map log = new HashMap();
                    log.put(GMToolServerProtocol.id, rs.getLong("id"));
                    log.put("user_id", rs.getLong("user_id"));
                    log.put(GMToolServerProtocol.status, rs.getLong("status"));
                    log.put("flag", rs.getString("flag"));
                    log.put(GMToolServerProtocol.time, rs.getLong("upload_time"));
                    logs.add(log);
                }
                return logs;
            }
        });
        return iconList;
    }

    public List<Map> queryIconList(int workingGroupId, List<Long> ids) throws Exception {
        String idStr = "";
        for (Long id : ids) {
            if (!StringUtils.isEmpty(idStr)) {
                idStr = idStr + ",";
            }
            idStr = idStr + id;

        }
        String sql = "SELECT * FROM user_icon_info where id in (" + idStr + ")";

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getIconDbTemplate(workingGroupId);

        List<Map> iconList = (List<Map>) jdbcTemplate.query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> logs = new ArrayList();
                while (rs.next()) {
                    Map log = new HashMap();
                    log.put(GMToolServerProtocol.id, rs.getLong("id"));
                    log.put(GMToolServerProtocol.user_id, rs.getLong("user_id"));
                    log.put(GMToolServerProtocol.status, rs.getLong("status"));
                    log.put("flag", rs.getString("flag"));
                    log.put(GMToolServerProtocol.time, rs.getLong("upload_time"));
                    logs.add(log);
                }
                return logs;
            }
        });
        return iconList;
    }

    public Map getUserIcon(int workingGroupId, int id) throws Exception {

        String sql = "SELECT * FROM user_icon_info where id =" + id + " order by id desc";

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getIconDbTemplate(workingGroupId);

        Map icon = (Map) jdbcTemplate.query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                while (rs.next()) {
                    Map log = new HashMap();
                    log.put(GMToolServerProtocol.id, rs.getLong("id"));
                    log.put(GMToolServerProtocol.user_id, rs.getLong("user_id"));
                    log.put(GMToolServerProtocol.status, rs.getLong("status"));
                    log.put("flag", rs.getInt("flag"));
                    log.put(GMToolServerProtocol.time, rs.getLong("upload_time"));
                    return log;
                }
                return null;
            }
        });
        return icon;
    }

    public void updateUserIcon(int workingGroupId, long id, int status) throws Exception {

        String sql = "update user_icon_info set status=? where id =?";

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getIconDbTemplate(workingGroupId);

        jdbcTemplate.update(sql, new Object[] { status, id });
    }

    public void deleteUserIconFromIconServerByUserId(int workingGroupId, List<Long> userIds) throws Exception {
        try {
            if (userIds.size() > 0) {
                String userIdStr = "";
                for (Long iconId : userIds) {
                    if (userIdStr.length() > 0) {
                        userIdStr = userIdStr + ",";
                    }
                    userIdStr = userIdStr + iconId;
                }
                JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getIconDbTemplate(workingGroupId);

                List<Long> iconIds = (List<Long>) jdbcTemplate.query("SELECT max(id) as id FROM user_icon_info where user_id in (" + userIdStr + ") and status=2 group by user_id", new Object[] {},
                        new ResultSetExtractor() {
                            @Override
                            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                                List<Long> list = new ArrayList<Long>();
                                while (rs.next()) {
                                    list.add(rs.getLong("id"));
                                }
                                return list;
                            }
                        });
                if (iconIds.size() > 0) {
                    String idStr = "";
                    for (Long iconId : iconIds) {
                        if (idStr.length() > 0) {
                            idStr = idStr + ",";
                        }
                        idStr = idStr + iconId;
                    }
                    String sql = "update user_icon_info set status=3 where id in (" + idStr + ")";

                    jdbcTemplate = WorkingGroupManager.instance.getIconDbTemplate(workingGroupId);

                    jdbcTemplate.update(sql, new Object[] {});

                }
            }
        } catch (Exception e) {
            LoggerService.logError("delete icon from icon server db error", e);
        }
    }

   
    public void updateFilterUserToActivityDB(String userIds) {
        try{
        Map ret = (Map) WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1).query("select *  from sys_conf where type=?", new Object[] { "filter_user" }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    Map ret = new HashMap();
                    ret.put("id", rs.getInt("id"));
                    ret.put("type", rs.getString("type"));

                    String filterUsers = rs.getString("value");
                    if (filterUsers == null) {
                        filterUsers = "";
                    }
                    filterUsers = filterUsers.trim();
                    if (filterUsers.startsWith(",")) {
                        filterUsers = filterUsers.substring(1, filterUsers.length());
                    }
                    if (filterUsers.endsWith(",")) {
                        filterUsers = filterUsers.substring(0, filterUsers.length() - 1);
                    }
                    ret.put("value", filterUsers);
                    return ret;
                }
                return null;
            }
        });
       
       
        if (ret == null) {
            WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1).update("insert sys_conf(`type`, `value`) value (?,?)", new Object[] { "filter_user", userIds });

        } else {
            WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(1).update("update sys_conf set  `type`=?, `value`=? where `id`=?", new Object[] { "filter_user", userIds, ret.get("id") });
            
        }
        }catch(Exception e){
          LoggerService.logError("update filter user to activity", e);
        }
    }

    //重置王国名称
    public Map resetKingDomName(int groupId,int serverId) throws Exception{
        Map resultMap=new HashMap();
        String sqlString="update kingdom_info set kingdom_name='' where id in (select last_kingdom_info from kingdom_war where id=0) and id>=0";
        JdbcTemplate gsTemplate = WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, serverId);
        int i=gsTemplate.update(sqlString);
        LoggerService.debug("update i={}",i);
        //调用游戏服接口
        GameServer gs = WorkingGroupManager.instance.getGameServer(groupId, serverId);
        String url=gs.getUrl();
        Map param=new HashMap();
        param.put("token", GMToolServerProtocol.gmtool_token);
        String response = ServerUtility.call(url, "/api_test/gmReloadCurrentKingdomInfo");
        LoggerService.debug("call from {} result:{}", (url + "/api_test/gmReloadCurrentKingdomInfo"),response);
        if (response != null) {
            Map map = JsonUtils.fromStringToMap(response);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                resultMap.put("status", true);
            } else {
                throw new Exception("reset kindom name error:" + response);
            }
        } else {
            throw new Exception("reset kindom name error, result is null");
        }
        //更新单点数据
        JdbcTemplate ssoTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        String ssoSqlString="update server_info set kingdom_name='' where id=?";
        int ii = ssoTemplate.update(ssoSqlString, new Object[]{serverId});
        LoggerService.debug("update ii={}",ii);
        LoggerService.debug("return  resultMap={}",JsonUtils.toString(resultMap));
        return resultMap;
    }
    
    //更改联盟旗帜更新CD时长
    public Map updateAllianceFlagInterval(int groupId,int serverId,long aId,long hour) throws Exception{
        Map result=new HashMap();
        String sqlString="update alliance set next_upload_time=unix_timestamp(now()) + 3600*? where id=?";
        JdbcTemplate gsTemplate = WorkingGroupManager.instance.getGameServerDataDbTemplate(groupId, serverId);
        int i=gsTemplate.update(sqlString, new Object[]{hour,aId});
        result.put("status", false);
        if(i>0){result.put("status", true);}
        return result;
    }
}
