package com.camelgames.slg.gmtools.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.AllianceInfo;
import com.camelgames.slg.gmtools.bean.Reward;
import com.camelgames.slg.gmtools.bean.UserAccount;
import com.camelgames.slg.gmtools.bean.configs.ConstantsSql;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.configs.RewardUtils;
import com.camelgames.slg.gmtools.thread.BusinessAlarmDataEvent;
import com.camelgames.slg.gmtools.thread.CheckScheduleTimeMailEvent;
import com.camelgames.slg.gmtools.thread.OperateRepeatChatLogEvent;
import com.camelgames.slg.gmtools.thread.SameIpContainsUsersEvent;
import com.camelgames.slg.gmtools.thread.ScheduleEventManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.LoggerService;
import com.camelgames.tools.ServerUtility;

public class MailService {
    public static MailService instance;
    JdbcTemplate jdbcTemplate;

    public MailService() {
        instance = this;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void init() {
        LoggerService.debug("MailService init start "+Constants.isMainManager());
        
    
        if(!Constants.isChat()){
            ScheduleEventManager.instance.submitatFixedRate(new OperateRepeatChatLogEvent(), 0, 30000);
            ScheduleEventManager.instance.submitatFixedRate(new SameIpContainsUsersEvent(), 0, 30000);
        }
        if (Constants.isMainManager()) {
            ScheduleEventManager.instance.submitatFixedRate(new CheckScheduleTimeMailEvent(), 30000, 60000);
           
        }
        LoggerService.debug("BusinessAlram  next start "+Constants.businessAlarm());
        if(Constants.businessAlarm()){
            LoggerService.debug("BusinessAlram start "+Constants.businessAlarm());
            ScheduleEventManager.instance.submitatFixedRate(new BusinessAlarmDataEvent(), 0, 1000 * 60 * 10);     
        }
    }

    public boolean addTemplate(String name, String clientUpdateUrl, String levelReward, String params, String mailData) {
        try {
            String sql = "insert into system_mail_tmp(name,upgrade_url,level_reward,params,mail_data) values (?,?,?,?,?)";
            jdbcTemplate.update(sql, new Object[] { name, clientUpdateUrl, levelReward, params, mailData });
        } catch (Exception e) {
            LoggerService.error("add system mail template fail", e);
            return false;
        }
        return true;
    }

    public boolean updateTemplate(int id, String name, String clientUpdateUrl, String levelReward, String params, String mailData) {
        try {
            String sql = "update system_mail_tmp set name=?,upgrade_url=?,level_reward=?,params=?,mail_data=? where id=?";
            jdbcTemplate.update(sql, new Object[] { name, clientUpdateUrl, levelReward, params, mailData, id });
        } catch (Exception e) {
            LoggerService.error("update system mail template fail", e);
            return false;
        }
        return true;
    }

    public List<Map> getTemplateList() throws Exception {
        String sql = "select * from system_mail_tmp  order by id desc";
        List<Map> Infos = (List) jdbcTemplate.query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> mails = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = new HashMap();
                    info.put(GMToolServerProtocol.id, rs.getInt("id"));
                    info.put(GMToolServerProtocol.name, rs.getString("name"));
                    info.put("client_urls", rs.getString("upgrade_url"));
                    info.put("level_reward", rs.getString("level_reward"));
                    info.put("params", rs.getString("params"));
                    info.put("mail_data", rs.getString("mail_data"));
                    mails.add(info);
                }
                return mails;
            }
        });
        return Infos;
    }

    public Map getTemplate(long id) throws Exception {
        String sql = "select * from system_mail_tmp where id=?";
        Map Infos = (Map) jdbcTemplate.query(sql, new Object[] { id }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    Map info = new HashMap();
                    info.put(GMToolServerProtocol.id, rs.getInt("id"));
                    info.put(GMToolServerProtocol.name, rs.getString("name"));
                    info.put("client_urls", rs.getString("upgrade_url"));
                    info.put("level_reward", rs.getString("level_reward"));
                    info.put("params", rs.getString("params"));
                    info.put("mail_data", rs.getString("mail_data"));
                    return info;
                }
                return null;
            }
        });
        return Infos;
    }

    public boolean delTemplate(int id) {
        try {
            jdbcTemplate.update("delete from system_mail_tmp  where id=?", new Object[] { id });
        } catch (Exception e) {
            LoggerService.error("add broadCast fail", e);
            return false;
        }
        return true;
    }

    public boolean addBroadcast(int workingGroupId, String server, long expireTime, String sender, String titleStr, String contentStr, String linkUrl, boolean isPopup, String clientUpdateUrl,
            String levelReward, String channel, String subChannels, String country, int regist_day, int isValid, long schedule_time, String name, int type, String targetVersion, int userType,
            int intervalHour) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
            String sql = "insert into broadcast_mail(server_id,end_time,is_popup,begin_time,upgrade_url,level_reward, target_channel,target_country,regist_day,is_send,is_valid,sub_channel,schedule_time, name,type, target_version,user_type,interval_hour) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            jdbcTemplate.update(sql, new Object[] { server, expireTime, isPopup, System.currentTimeMillis(), clientUpdateUrl, levelReward, channel, country, regist_day, false, isValid, subChannels,
                    schedule_time, name, type, targetVersion, userType, intervalHour });
            int mailId = jdbcTemplate.queryForInt(ConstantsSql.get_last_insert_id);
            Map<String, String> titleMap = JsonUtils.fromStringToMap(titleStr);
            Map<String, String> contentMap = JsonUtils.fromStringToMap(contentStr);
            Map<String, String> urlMap = JsonUtils.fromStringToMap(linkUrl);
            String lnSql = "insert into system_mail_l10n (mail_id,language_code,title,content,sender_name,url) values (?,?,?,?,?,?)";
            for (Entry<String, String> entry : titleMap.entrySet()) {
                String languageCode = entry.getKey();
                String titleL10n = entry.getValue();
                String url = urlMap.get(languageCode);
                String contentL10n = ServerUtility.getString(contentMap, languageCode, "");
                jdbcTemplate.update(lnSql, new Object[] { mailId, languageCode, titleL10n, contentL10n, sender, url });
            }
            System.out.println("==================================》成功插入");
        } catch (Exception e) {
            LoggerService.error("add broadCast fail", e);
            return false;
        }
        return true;
    }

    public boolean updateBroadcast(int workingGroupId, String server, int mailId, long expireTime, String sender, String titleStr, String contentStr, String linkUrl, boolean isPopup,
            String clientUpdateUrl, String levelReward, String channel, String country, int regist_day, boolean isValid, long schedule_time, String name, String targetVersion, int userType,
            int intervalHour) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
            String sql = "update broadcast_mail set server_id=?,end_time=?,is_popup=?,begin_time=?,upgrade_url=?,level_reward=?, target_channel=?,target_country=?, regist_day=?,is_valid=?,schedule_time=?, name=?, target_version=?,user_type=?,interval_hour=? where id=?";
            jdbcTemplate.update(sql, new Object[] { server, expireTime, isPopup, System.currentTimeMillis(), clientUpdateUrl, levelReward, channel, country, regist_day, isValid, schedule_time, name,
                    targetVersion, userType, intervalHour, mailId });
            jdbcTemplate.update("delete from system_mail_l10n where mail_id=?", new Object[] { mailId });
            Map<String, String> titleMap = JsonUtils.fromStringToMap(titleStr);
            Map<String, String> contentMap = JsonUtils.fromStringToMap(contentStr);
            Map<String, String> urlMap = JsonUtils.fromStringToMap(linkUrl);
            String lnSql = "insert into system_mail_l10n (mail_id,language_code,title,content,sender_name,url) values (?,?,?,?,?,?)";
            for (Entry<String, String> entry : titleMap.entrySet()) {
                String languageCode = entry.getKey();
                String titleL10n = entry.getValue();
                String url = urlMap.get(languageCode);
                String contentL10n = ServerUtility.getString(contentMap, languageCode, "");
                jdbcTemplate.update(lnSql, new Object[] { mailId, languageCode, titleL10n, contentL10n, sender, url });
            }
        } catch (Exception e) {
            LoggerService.error("add broadCast fail", e);
            return false;
        }
        return true;
    }

    public void delBroadcast(int workingGroupId, int id) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        String sql = "delete from  broadcast_mail where id = ?";
        jdbcTemplate.update(sql, new Object[] { id });
        jdbcTemplate.update("delete from system_mail_l10n where mail_id=?", new Object[] { id });
    }

    public boolean sendBroadcast(int workingGroupId, int id) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
            jdbcTemplate
                    .update("update broadcast_mail set begin_time=?, is_send=?, last_interval_time=? where id=?", new Object[] { System.currentTimeMillis(), true, System.currentTimeMillis(), id });
        } catch (Exception e) {
            LoggerService.error("add broadCast fail", e);
            return false;
        }
        return true;
    }

    private Map fromResultToBroadcast(ResultSet rs) throws SQLException {
        Map info = new HashMap();
        info.put(GMToolServerProtocol.id, rs.getInt("id"));
        info.put("server_id", rs.getString("server_id"));
        info.put("end_time", rs.getLong("end_time"));
        info.put("begin_time", rs.getLong("begin_time"));
        info.put("is_popup", rs.getBoolean("is_popup"));
        info.put("client_urls", rs.getString("upgrade_url"));
        info.put("level_reward", rs.getString("level_reward"));
        info.put("channel", rs.getString("target_channel"));
        info.put("country", rs.getString("target_country"));
        info.put("is_send", rs.getBoolean("is_send"));
        info.put("regist_day", rs.getInt("regist_day"));
        info.put("isvalid", rs.getInt("is_valid"));
        info.put("subChannels", rs.getString("sub_channel"));
        info.put("schedule_time", rs.getLong("schedule_time"));
        info.put("name", rs.getString("name"));
        info.put("type", rs.getInt("type"));
        info.put("target_version", rs.getString("target_version"));
        info.put("user_type", rs.getInt("user_type"));
        info.put("interval_hour", rs.getInt("interval_hour"));
        info.put("last_interval_time", rs.getLong("last_interval_time"));
        info.put("is_remove", rs.getBoolean("is_remove"));
        return info;
    }

    public List<Map> getBroadcastList(int workingGroupId) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        List<Map> Infos = (List) jdbcTemplate.query("select * from broadcast_mail order by id ", new Object[] {}, new ResultSetExtractor() {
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

        // for (Map map : Infos) {
        // long mailId = (Integer) map.get("id");
        //
        // List<Map> dataList = (List)
        // jdbcTemplate.query("select * from system_mail_l10n where mail_id=?",
        // new Object[] { mailId }, new ResultSetExtractor() {
        // @Override
        // public Object extractData(ResultSet rs) throws SQLException,
        // DataAccessException {
        // List<Map> mails = new ArrayList<Map>();
        // while (rs.next()) {
        // Map info = new HashMap();
        // info.put(GMToolServerProtocol.id, rs.getInt("id"));
        // info.put("title", rs.getString("title"));
        // info.put("description", rs.getString("content"));
        // info.put("url", rs.getString("url"));
        // info.put("language", rs.getString("language_code"));
        // mails.add(info);
        // }
        // return mails;
        // }
        // });
        // map.put("mail_data", JsonUtils.toString(dataList));
        // }
        return Infos;
    }

    public Map getBroadcast(int workingGroupId, long mailId) throws Exception {

        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
        Map Infos = (Map) jdbcTemplate.query("select * from broadcast_mail where id=? ", new Object[] { mailId }, new ResultSetExtractor() {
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

            List<Map> dataList = (List) jdbcTemplate.query("select * from system_mail_l10n where mail_id=?", new Object[] { mailId }, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<Map> mails = new ArrayList<Map>();
                    while (rs.next()) {
                        Map info = new HashMap();
                        info.put(GMToolServerProtocol.id, rs.getInt("id"));
                        info.put("title", rs.getString("title"));
                        info.put("description", rs.getString("content"));
                        info.put("url", rs.getString("url"));
                        info.put("language", rs.getString("language_code"));
                        mails.add(info);
                    }
                    return mails;
                }
            });
            Infos.put("mail_data", JsonUtils.toString(dataList));
        }
        return Infos;
    }

    public boolean sendMailToUser(int groupId, int serverId, String mail, List<Long> userIds, List<Long> allianceId) {

        Map<String, Object> param = new HashMap<String, Object>();
        if (userIds != null) {
            param.put("uids", userIds);
        }
        if (allianceId != null) {
            param.put("aids", allianceId);

        }

        param.put("et", 0);
        param.put("s", 0);
        param.put("lp", false);

        Map mailMap = JsonUtils.fromStringToMap(mail);
        param.put("tm", JsonUtils.fromStringToMap((String) mailMap.get("title")));
        param.put("cm", JsonUtils.fromStringToMap((String) mailMap.get("content")));
        param.put("rws", mailMap.get("rewards"));
        param.put("mt", 100);
        param.put("token", GMToolServerProtocol.gmtool_token);

        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);

        String result = ServerUtility.call(url, "/api2/gmSendMail", JsonUtils.toString(param).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmSendMail"), JsonUtils.toString(param), result);
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                return true;
            } else {
                LoggerService.error("send mail error, serverid=" + serverId + " userIds=" + JsonUtils.toString(userIds) + " allianceId=" + JsonUtils.toString(allianceId) + " result:result");
            }
        } else {
            LoggerService.error("send mail error, serverid=" + serverId + " userIds=" + JsonUtils.toString(userIds) + " allianceId=" + JsonUtils.toString(allianceId) + " result is null");

        }
        return false;
    }

    public void checkAndSendScheduleTimeMail() throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(Constants.getDefaultWorkingGroup());
        List<Map> Infos = (List) jdbcTemplate.query("select * from broadcast_mail where schedule_time>0 and is_send = 0 and is_valid=0 order by id ", new Object[] {}, new ResultSetExtractor() {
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
        LoggerService.debug("CheckScheduleTimeMail send mail list =" + Infos.size());
        for (Map map : Infos) {
            long scheduleTime = (Long) map.get("schedule_time");
            int id = (Integer) map.get("id");
            // 超出5分钟认为是有问题邮件
            if (scheduleTime >= System.currentTimeMillis() && scheduleTime < (System.currentTimeMillis() + 5L * 60 * 1000)) {
                sendBroadcast(Constants.getDefaultWorkingGroup(), id);
                LoggerService.debug("CheckScheduleTimeMail send mail id=" + id);
            } else {
                LoggerService.debug("CheckScheduleTimeMail check failed");

            }

        }

    }

    public void checkAndSendIntervalMail() throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(Constants.getDefaultWorkingGroup());
        List<Object[][]> Infos = (List<Object[][]>) jdbcTemplate.query(
                "select * from broadcast_mail mail,system_mail_l10n cont where mail.id=cont.mail_id and is_send = 1 and is_valid=0 and interval_hour>0 and end_time>? order by mail.id ",
                new Object[] { System.currentTimeMillis() }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<Object[][]> mails = new ArrayList<Object[][]>();
                        while (rs.next()) {
                            long last_interval_time = rs.getLong("last_interval_time");
                            int intervalHour = rs.getInt("interval_hour");
                            if (System.currentTimeMillis() - last_interval_time > intervalHour * 3600 * 1000) {
                                Object[][] values = new Object[][] {
                                        { rs.getString("server_id"), rs.getLong("end_time"), System.currentTimeMillis(), rs.getBoolean("is_popup"), rs.getString("upgrade_url"),
                                                rs.getString("level_reward"), rs.getString("target_channel"), rs.getString("target_country"), rs.getBoolean("is_send"), rs.getInt("regist_day"),
                                                rs.getInt("is_valid"), rs.getString("sub_channel"), rs.getLong("schedule_time"), rs.getString("name"), rs.getInt("type"),
                                                rs.getString("target_version"), rs.getInt("user_type"), 0 },
                                        { rs.getString("language_code"), rs.getString("title"), rs.getString("content"), rs.getString("sender_name"), rs.getString("url"),

                                        }

                                };
                                mails.add(values);
                            }
                        }
                        return mails;
                    }
                });
        String sql = "insert into broadcast_mail(server_id,end_time,is_popup,begin_time,upgrade_url,level_reward, target_channel,target_country,regist_day,is_send,is_valid,sub_channel,schedule_time, name,type, target_version,user_type,interval_hour) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        String lnSql = "insert into system_mail_l10n (mail_id,language_code,title,content,sender_name,url) values (?,?,?,?,?,?)";

        for (Object[][] values : Infos) {
            jdbcTemplate.update(sql, values[0]);
            int mailId = jdbcTemplate.queryForInt(ConstantsSql.get_last_insert_id);
            jdbcTemplate.update(lnSql, values[1]);
            LoggerService.debug("checkAndSendIntervalMail send mail name=" + values[0][14] + " new MailId=" + mailId);
        }

    }

    public boolean addUserMail(String name, String mail, int groupId, int receive_type, String ids, String rewards, long startTime, long endTime, int interval_hour) {
        try {
            String sql = "insert into interval_user_mail(name,group_id,reveive_type,ids,reward,start_time,end_time,interval_hour,last_interval_time,mail_data) values (?,?,?,?,?,?,?,?,?,?)";
            jdbcTemplate.update(sql, new Object[] { name, groupId, receive_type, ids, rewards, startTime, endTime, interval_hour, 0, mail });
        } catch (Exception e) {
            LoggerService.error("add user mail template fail", e);
            return false;
        }
        return true;
    }

    public boolean updateUserMail(long id, String name, String mail, int groupId, int receive_type, String ids, String rewards, long startTime, long endTime, int interval_hour) {
        try {
            String sql = "update interval_user_mail set name=?,group_id=?,reveive_type=?,ids=?,reward=?,start_time=?,end_time=?, interval_hour=?,mail_data=? where id=?";
            jdbcTemplate.update(sql, new Object[] { name, groupId, receive_type, ids, rewards, startTime, endTime, interval_hour, mail, id });
        } catch (Exception e) {
            LoggerService.error("update user mail template fail", e);
            return false;
        }
        return true;
    }

    public boolean updateUserMailLastTime(int id, long lastTime, String success_ids, String error_ids) {
        try {
            String sql = "update interval_user_mail set last_interval_time=?,success_ids=?,error_ids=? where id=?";
            jdbcTemplate.update(sql, new Object[] { lastTime, success_ids, error_ids, id });
        } catch (Exception e) {
            LoggerService.error("update system mail template fail", e);
            return false;
        }
        return true;
    }

    public List<Map> getUserMailList() throws Exception {
        String sql = "select * from interval_user_mail  order by id desc";
        List<Map> Infos = (List) jdbcTemplate.query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> mails = new ArrayList<Map>();
                while (rs.next()) {
                    Map info =processIntervalUserMailMap(rs);                  
                    mails.add(info);
                }
                return mails;
            }
        });
        return Infos;
    }

    private Map processIntervalUserMailMap(ResultSet rs) throws SQLException{
        Map info = new HashMap();
        info.put(GMToolServerProtocol.id, rs.getInt("id"));
        info.put(GMToolServerProtocol.name, rs.getString("name"));
        info.put("reward", rs.getString("reward"));
        info.put("mail_data", rs.getString("mail_data"));
        info.put("start_time", rs.getLong("start_time"));
        info.put("end_time", rs.getLong("end_time"));
        info.put("interval_hour", rs.getInt("interval_hour"));
        info.put("last_interval_time", rs.getLong("last_interval_time"));
        info.put("ids", rs.getString("ids"));
        info.put("reveive_type", rs.getInt("reveive_type"));
        info.put("group_id", rs.getInt("group_id"));
        info.put("success_ids", rs.getString("success_ids"));
        info.put("error_ids", rs.getString("error_ids"));
        return info;
    }
    public void delUserMail(long id) {
        String sql = "delete from interval_user_mail where id=?";
        jdbcTemplate.update(sql, new Object[] { id });

    }

    public List<Map> getValidUserMailList() throws Exception {
        String sql = "select * from interval_user_mail  where start_time<=? and end_time>=? order by id desc";
        List<Map> Infos = (List) jdbcTemplate.query(sql, new Object[] { System.currentTimeMillis(), System.currentTimeMillis() }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> mails = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = processIntervalUserMailMap(rs);    
                    mails.add(info);
                }
                return mails;
            }
        });
        return Infos;
    }

    public boolean resetUserMail(long id) {
        try {
            String sql = "update interval_user_mail set success_ids=?,error_ids=? where id=?";
            jdbcTemplate.update(sql, new Object[] { "", "", id });
        } catch (Exception e) {
            LoggerService.error("update user mail template fail", e);
            return false;
        }
        return true;
    }

    public void checkAndSendUserScheduleTimeMail() throws Exception {
        List<Map> userMailList = getValidUserMailList();
        LoggerService.debug("Check send user schedule mail list =" + userMailList.size());
        for (Map map : userMailList) {
            long startTime = (Long) map.get("start_time");
            long lastTime = (Long) map.get("last_interval_time");
            int interval = (Integer) map.get("interval_hour");
            if (interval <= 0) {
                LoggerService.debug("Check send user schedule mail error the interval =0, id =" + map.get("id"));
                continue;

            }
            long currentTime = System.currentTimeMillis();
            if ((lastTime - startTime) / (interval * 3600 * 1000) < (currentTime - startTime) / (interval * 3600 * 1000)) {
                LoggerService
                        .debug("Check send user schedule mail start send id=" + map.get("id") + " startTime =" + new Date(startTime) + " lastTime=" + new Date(lastTime) + " interval=" + interval);
                long newlastTime = currentTime - (currentTime - startTime) % (interval * 3600 * 1000);
               // updateUserMailLastTime((Integer) map.get("id"), newlastTime, "", "");
                sendMail(map,newlastTime);
            } else {
                LoggerService.debug("Check send user schedule mail continue id=" + map.get("id") + " startTime =" + new Date(startTime) + " lastTime=" + new Date(lastTime) + " interval=" + interval);

            }
        }
        LoggerService.debug("Check send user schedule mail list =" + userMailList.size());

    }

    public void sendMail(Map userMailMap, long lastTime) {
        LoggerService.debug("Check send user schedule mail start send id=" + userMailMap.get("id"));
        int mailId = (Integer) userMailMap.get("id");
        String uidStr = (String) userMailMap.get("ids");
        try {
            int userType = (Integer) userMailMap.get("user_type");
            int groupId = (Integer) userMailMap.get("group_id");
            String rewardStr = (String) userMailMap.get("reward");
            List<Reward> rewardList = RewardUtils.from(rewardStr);
            String mailData = (String) userMailMap.get("mail_data");
            List<Long> successUids = new ArrayList<Long>();
            List<Long> errorUids = new ArrayList<Long>();
            Map<Integer, List<Long>> idMap = null;

            if (userType == 1) {
                String[] names = StringUtils.split(uidStr, GMToolServerProtocol.joinSpliter);
                List<String> nameList = new ArrayList<String>();
                for (String nameStr : names) {
                    if (!StringUtils.isEmpty(nameStr.trim())) {
                        nameList.add(nameStr.trim());
                    }
                }
                List<UserAccount> userList = GameUserService.instance.getUserAccountByName(groupId, nameList);
                idMap = GameUserService.instance.getUserServers(userList);

            } else if (userType == 2) {
                List<Long> allianceIds = new ArrayList<Long>();
                String[] names = StringUtils.split(uidStr, GMToolServerProtocol.joinSpliter);
                for (String id : names) {
                    if (!StringUtils.isEmpty(id.trim())) {
                        allianceIds.add(Long.parseLong(id.trim()));
                    }
                }

                List<AllianceInfo> allianceList = GameUserService.instance.getAllianceInfo(groupId, allianceIds);

                idMap.putAll(GameUserService.instance.getAllianceServers(allianceList));

            }
            Set<Entry<Integer, List<Long>>> set = idMap.entrySet();
            for (Entry<Integer, List<Long>> entry : set) {
                if (userType == 1) {
                    try {
                        String resultStr = NormalJobService.instance.sendMailToUser(groupId, entry.getKey(), mailData, entry.getValue(), null, false, false, Reward.toIntegerList(rewardList),true);
                        successUids.addAll(entry.getValue());
                        LoggerService.debug("Check send user schedule mail success,id=" + userMailMap.get("id") + " server=" + entry.getKey() + " users=" + JsonUtils.toString(entry.getValue()));
                    } catch (Exception e) {
                        LoggerService.error("Check send user schedule mail error,id=" + userMailMap.get("id") + " server=" + entry.getKey() + " users=" + JsonUtils.toString(entry.getValue()), e);
                        errorUids.addAll(entry.getValue());
                    }

                } else if (userType == 2) {
                    try {
                        String resultStr = NormalJobService.instance.sendMailToUser(groupId, entry.getKey(), mailData, entry.getValue(), null, false, false, Reward.toIntegerList(rewardList),true);
                        successUids.addAll(entry.getValue());
                        LoggerService.debug("Check send user schedule mail success id=" + userMailMap.get("id") + " server=" + entry.getKey() + " users=" + JsonUtils.toString(entry.getValue()));
                    } catch (Exception e) {
                        LoggerService.error("Check send user schedule mail error,id=" + userMailMap.get("id") + " server=" + entry.getKey() + " users=" + JsonUtils.toString(entry.getValue()), e);
                        errorUids.addAll(entry.getValue());
                    }

                }

            }
            updateUserMailLastTime(mailId, lastTime, fromListToString(successUids), fromListToString(errorUids));

        } catch (Exception e) {
            LoggerService.error("Check send user schedule mail error,id=" + userMailMap.get("id"), e);
            updateUserMailLastTime(mailId, lastTime, "", uidStr);
        } finally {
            LoggerService.debug("Check send user schedule mail finished id=" + userMailMap.get("id"));

        }

    }

    private String fromListToString(List<Long> list) {
        String str = "";
        for (Long value : list) {
            if (str.length() > 0) {
                str = str + ",";
            }
            str = str + value.longValue();
        }
        return str;
    }
    
    public boolean removeSendBroadcast(int workingGroupId, int mailId) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
            String sql = "update broadcast_mail set is_remove=true where id=?";
            jdbcTemplate.update(sql, new Object[] { mailId });
           
        } catch (Exception e) {
            LoggerService.error("remove broadCast fail", e);
            return false;
        }
        return true;
    }

}
