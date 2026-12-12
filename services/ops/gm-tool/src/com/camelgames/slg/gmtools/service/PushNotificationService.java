package com.camelgames.slg.gmtools.service;

import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.ConstantsSql;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.notication.PushNotification;
import com.camelgames.superkingserver.GameUtility;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.LoggerService;
import com.camelgames.tools.ServerUtility;

public class PushNotificationService {

    public static PushNotificationService instance = new PushNotificationService();

    /*
     * public List<PushNotification> getNoticelist(int groupId) throws Exception
     * { JdbcTemplate jdbc =
     * WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
     * 
     * List<PushNotification> ret = (List<PushNotification>)
     * jdbc.query("select * from push_notify ", new ResultSetExtractor() {
     * 
     * @Override public Object extractData(ResultSet rs) throws SQLException,
     * DataAccessException { List<PushNotification> list = new
     * ArrayList<PushNotification>(); while (rs.next()) { PushNotification item
     * = new PushNotification(); item.processRow(rs); list.add(item); } return
     * list; } }); return ret; }
     * 
     * 
     * public void addNotice(int groupId, String name, long beginTime ,long
     * endTime, String content, int lossDay,int sendCount,int interval) throws
     * Exception { JdbcTemplate jdbc =
     * WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
     * jdbc.update(
     * "insert push_notify(`name`, `begin_time`, `end_time`, `content`, `loss_day`, `send_count`, `interval`, `is_send`) value (?,?,?,?,?,?,?,?)"
     * , new Object[] {name, beginTime , endTime, content, lossDay, sendCount,
     * interval, false }); }
     * 
     * public void updateNotice(int groupId, long id, String name, long
     * beginTime ,long endTime, String content, int lossDay,int sendCount,int
     * interval) throws Exception { JdbcTemplate jdbc =
     * WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
     * jdbc.update(
     * "update push_notify set `name`=?, `begin_time`=?, `end_time`=?, `content`=?, `loss_day`=?, `send_count`=?, `interval`=?  where `id`=?"
     * , new Object[] { name, beginTime , endTime, content, lossDay, sendCount,
     * interval, id }); }
     * 
     * public void sendNotice(int groupId, long id,boolean isSend) throws
     * Exception { JdbcTemplate jdbc =
     * WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
     * jdbc.update("update push_notify set  `is_send`=? where `id`=?", new
     * Object[] { isSend , id }); }
     * 
     * public void deleteNotice(int groupId, int id) throws Exception {
     * JdbcTemplate jdbc =
     * WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
     * jdbc.update("delete from push_notify where id=?", new Object[] { id }); }
     */

    public boolean addNotice(int workingGroupId, String name, int type, long beginTime, long endTime, String server, String channel, String subChannels, String country, int regist_day,
            String titleStr, String contentStr) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
            String sql = "insert into push_notify(name,type,begin_time,end_time, target_channel,target_country,regist_day,sub_channel,is_send) values (?,?,?,?,?,?,?,?,?)";
            jdbcTemplate.update(sql, new Object[] { name, type, beginTime, endTime, channel, country, regist_day, subChannels, false });
            int mailId = jdbcTemplate.queryForInt(ConstantsSql.get_last_insert_id);
            String[] servers = server.split(",");
            for (String s : servers) {
                if (!StringUtils.isEmpty(s)) {
                    jdbcTemplate.update("insert into push_notify_server (push_id,server_id) values(?,?)", new Object[] { mailId, Integer.parseInt(s) });
                }
            }
            Map<String, String> titleMap = JsonUtils.fromStringToMap(titleStr);
            Map<String, String> contentMap = JsonUtils.fromStringToMap(contentStr);
            String lnSql = "insert into push_notify_l10n (push_id,language_code,title,content) values (?,?,?,?)";
            for (Entry<String, String> entry : titleMap.entrySet()) {
                String languageCode = entry.getKey();
                String titleL10n = entry.getValue();
                String contentL10n = ServerUtility.getString(contentMap, languageCode, "");
                jdbcTemplate.update(lnSql, new Object[] { mailId, languageCode, titleL10n, contentL10n });
            }
            System.out.println("==================================》成功插入");
        } catch (Exception e) {
            LoggerService.error("add push notification fail", e);
            return false;
        }
        return true;
    }

    public boolean updateNotice(int workingGroupId, int id, String name, int type, long beginTime, long endTime, String server, String channel, String subChannels, String country, int regist_day,
            String titleStr, String contentStr) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
            String sql = "update push_notify set name=?,type=?,begin_time=?, end_time=?,target_channel=?,target_country=?, regist_day=?,sub_channel=? where id=?";
            jdbcTemplate.update(sql, new Object[] { name, type, beginTime, endTime, channel, country, regist_day, subChannels, id });
            jdbcTemplate.update("delete from push_notify_server where push_id=?", new Object[] { id });
            String[] servers = server.split(",");
            for (String s : servers) {
                if (!StringUtils.isEmpty(s)) {
                    jdbcTemplate.update("insert into push_notify_server (push_id,server_id) values (?,?)", new Object[] { id, Integer.parseInt(s) });
                }
            }
            jdbcTemplate.update("delete from push_notify_l10n where push_id=?", new Object[] { id });
            Map<String, String> titleMap = JsonUtils.fromStringToMap(titleStr);
            Map<String, String> contentMap = JsonUtils.fromStringToMap(contentStr);
            String lnSql = "insert into push_notify_l10n (push_id,language_code,title,content) values (?,?,?,?)";
            for (Entry<String, String> entry : titleMap.entrySet()) {
                String languageCode = entry.getKey();
                String titleL10n = entry.getValue();
                String contentL10n = ServerUtility.getString(contentMap, languageCode, "");
                jdbcTemplate.update(lnSql, new Object[] { id, languageCode, titleL10n, contentL10n });
            }
        } catch (Exception e) {
            LoggerService.error("update push notification  fail", e);
            return false;
        }
        return true;
    }

    public void delNotification(int workingGroupId, int id) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        String sql = "delete from  push_notify where id = ?";
        jdbcTemplate.update(sql, new Object[] { id });
        jdbcTemplate.update("delete from push_notify_l10n where push_id=?", new Object[] { id });
    }

    public boolean sendPushNotification(int workingGroupId, int id) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
            jdbcTemplate.update("update push_notify set  is_send=? where id=?", new Object[] { true, id });
        } catch (Exception e) {
            LoggerService.error("send push_notify fail", e);
            return false;
        }
        return true;
    }

    private Map fromResultToBroadcast(ResultSet rs) throws SQLException {
        Map info = new HashMap();
        info.put(GMToolServerProtocol.id, rs.getInt("id"));
        // info.put("server_id", rs.getString("server_id"));
        info.put("name", rs.getString("name"));
        info.put("type", rs.getInt("type"));
        info.put("begin_time", rs.getLong("begin_time"));
        info.put("end_time", rs.getLong("end_time"));
        info.put("channel", rs.getString("target_channel"));

        info.put("country", rs.getString("target_country"));
        info.put("is_send", rs.getBoolean("is_send"));
        info.put("regist_day", rs.getInt("regist_day"));
        info.put("sub_channel", rs.getString("sub_channel"));
        return info;
    }

    public List<Map> getPushNotificationList(int workingGroupId) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        List<Map> Infos = (List) jdbcTemplate.query("select * from push_notify order by id ", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> mails = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = fromResultToBroadcast(rs);
                    mails.add(info);
                }
                return mails;
            }
        });
        for (Map map : Infos) {
            int id = (Integer) map.get("id");
            List<Integer> serverIds = getNotificationServers(workingGroupId, id);
            String idStr = "";
            for (Integer i : serverIds) {
                if (idStr.length() > 0) {
                    idStr = idStr + ",";
                }
                idStr = idStr + i;
            }
            map.put("server_id", idStr);
        }

        return Infos;
    }

    public List<Integer> getNotificationServers(int workingGroupId, int pushId) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);

        List<Integer> serverIds = (List) jdbcTemplate.query("select server_id from push_notify_server where push_id=? order by id ", new Object[] { pushId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Integer> servers = new ArrayList<Integer>();
                while (rs.next()) {
                    servers.add(rs.getInt("server_id"));
                }
                return servers;
            }
        });

        return serverIds;
    }

    public Map getNotification(int workingGroupId, long mailId) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        Map Infos = (Map) jdbcTemplate.query("select * from push_notify where id=? ", new Object[] { mailId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map info = null;
                while (rs.next()) {
                    info = fromResultToBroadcast(rs);

                }
                return info;
            }
        });

        if (Infos != null) {
            int id = (Integer) Infos.get("id");
            List<Integer> serverIds = getNotificationServers(workingGroupId, id);
            String idStr = "";
            for (Integer i : serverIds) {
                if (idStr.length() > 0) {
                    idStr = idStr + ",";
                }
                idStr = idStr + i;
            }
            Infos.put("server_id", idStr);

            List<Map> dataList = (List) jdbcTemplate.query("select * from push_notify_l10n where push_id=?", new Object[] { mailId }, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<Map> mails = new ArrayList<Map>();
                    while (rs.next()) {
                        Map info = new HashMap();
                        info.put(GMToolServerProtocol.id, rs.getInt("id"));
                        info.put("title", rs.getString("title"));
                        info.put("language", rs.getString("language_code"));
                        info.put("description", rs.getString("content"));
                        mails.add(info);
                    }
                    return mails;
                }
            });
            Infos.put("mail_data", JsonUtils.toString(dataList));
        }
        return Infos;
    }

}
