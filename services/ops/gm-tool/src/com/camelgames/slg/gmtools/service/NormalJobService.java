package com.camelgames.slg.gmtools.service;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.api.RPCError;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.ConstantsSql;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.workingservers.SsoServer;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.LoggerService;
public class NormalJobService {

    public static NormalJobService instance;

    public NormalJobService() {
        instance = this;
    }

    public boolean addBroadcast(int workingGroupId, String server, long expireTime, String sender, String reward, String titleStr, String contentStr, boolean isPopup, String clientUpdateUrl,
            String clientVersion, String iosUrl, String iosVersion, String webUrl, String webVersion, String linkUrl, String levelReward) {
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(workingGroupId);
            jdbcTemplate.update(ConstantsSql.insert_broadcast, new Object[] { server, expireTime, reward.trim(), isPopup, System.currentTimeMillis(), clientUpdateUrl, clientVersion, iosUrl,
                    iosVersion, webUrl, webVersion, linkUrl, levelReward });
            int mailId = jdbcTemplate.queryForInt(ConstantsSql.get_last_insert_id);
            Map<String, String> titleMap = JsonUtils.fromStringToMap(titleStr);
            Map<String, String> contentMap = JsonUtils.fromStringToMap(contentStr);
            for (Entry<String, String> entry : titleMap.entrySet()) {
                String languageCode = entry.getKey();
                String titleL10n = entry.getValue();
                String contentL10n = ServerUtility.getString(contentMap, languageCode, "");
                jdbcTemplate.update(ConstantsSql.intsert_broadcast_l10n, new Object[] { mailId, languageCode, titleL10n, contentL10n, sender });
            }
        } catch (Exception e) {
            LoggerService.error("add broadCast fail", e);
            return false;
        }
        return true;
    }

    public List<Map> getGiftCodeSerise(int groupId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        List<Map> Infos = (List) jdbcTemplate.query(ConstantsSql.get_gift_code_serise, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> giftCodeSeriseInfos = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = new HashMap();
                    info.put(GMToolServerProtocol.serise, rs.getString("serise"));
                    info.put(GMToolServerProtocol.count, rs.getInt("c"));
                    info.put(GMToolServerProtocol.total, rs.getInt("total"));
                    info.put(GMToolServerProtocol.used, rs.getInt("used"));
                    giftCodeSeriseInfos.add(info);
                }
                return giftCodeSeriseInfos;
            }
        });
        return Infos;
    }

    public boolean addGiftCodeConfig(int groupId, String serverIdsStrInGMTool, int singleUserMaxCount, int userMinLevel, int userMaxLevel, int userEarlistCreateTime, int userLatestCreateTime,
            String channel, long beginTime, long endTime, String rewards, String serise, boolean isExistSerise, int max_use_count, String subChannel,String name) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);

        int seriseCount = jdbcTemplate.queryForInt(ConstantsSql.get_gift_code_type_count_by_serise, new Object[] { serise });
        if (isExistSerise == false && seriseCount > 0) {
            throw new Exception("gift code serise already exists");
        }

        if (isExistSerise == true && seriseCount == 0) {
            throw new Exception("gift code serise not exists");
        }

        jdbcTemplate.update(ConstantsSql.insert_gift_code_config, new Object[] { singleUserMaxCount, serverIdsStrInGMTool, userMinLevel, userMaxLevel, userEarlistCreateTime, userLatestCreateTime,
                channel, beginTime, endTime, rewards, serise, max_use_count, StringUtils.isEmpty(subChannel) ? "" : subChannel,name });
        return true;
    }

    public boolean addGiftCode(int groupId, int configId, final List<String> codes) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        Map giftType = getGiftCodeInfo(groupId, configId);
        if (giftType == null) {
            throw new Exception("the config:" + configId + " is not exist.");
        }
        final int maxUseCount = (Integer) giftType.get("max_use_count");
        final int id = configId;
        jdbcTemplate.batchUpdate(ConstantsSql.insert_gift_code, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                String lineStr = codes.get(i);
                String[] lineInfos = lineStr.split(",");
                if (lineInfos.length == 1) {
                    ps.setString(1, codes.get(i));
                    ps.setInt(2, id);
                    ps.setInt(3, maxUseCount);
                } else if (lineInfos.length == 2) {
                    ps.setString(1, lineInfos[0]);
                    ps.setInt(2, id);
                    ps.setInt(3, Integer.parseInt(lineInfos[1]));
                }
            }

            @Override
            public int getBatchSize() {
                return codes.size();
            }
        });
        return true;
    }

    public Map getGiftCodeInfo(int groupId, int configId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        Map Infos = (Map) jdbcTemplate.query("select  * from code_type where code_type=?", new Object[] { configId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                while (rs.next()) {
                    Map info = new HashMap();
                    info.put(GMToolServerProtocol.id, rs.getInt("code_type"));
                    info.put(GMToolServerProtocol.serise, rs.getString("serise"));
                    info.put(GMToolServerProtocol.exchange_count, rs.getInt("exchange_count"));
                    info.put(GMToolServerProtocol.effect_server, rs.getString("servers"));
                    info.put(GMToolServerProtocol.min_level, rs.getInt("min_level"));
                    info.put(GMToolServerProtocol.max_level, rs.getInt("max_level"));
                    info.put(GMToolServerProtocol.user_create_earlist_time, rs.getInt("earlist_create_time"));
                    info.put(GMToolServerProtocol.user_create_latest_time, rs.getInt("latest_create_time"));
                    info.put(GMToolServerProtocol.channel, rs.getString("channel"));
                    info.put(GMToolServerProtocol.begin_time, rs.getLong("begin_time"));
                    info.put(GMToolServerProtocol.end_time, rs.getLong("end_time"));
                    info.put(GMToolServerProtocol.rewards_str, rs.getString("rewards"));
                    info.put("max_use_count", rs.getInt("max_use_count"));
                    info.put("sub_channel", rs.getString("sub_channel"));
                    info.put("name", rs.getString("name"));
                    return info;
                }
                return null;
            }
        });
        return Infos;
    }

    public List<Map> getGiftCodeInfo(int groupId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        List<Map> Infos = (List) jdbcTemplate.query(ConstantsSql.get_gift_code_info, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> giftCodeInfos = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = new HashMap();
                    info.put(GMToolServerProtocol.id, rs.getInt("code_type"));
                    info.put(GMToolServerProtocol.serise, rs.getString("serise"));
                    info.put(GMToolServerProtocol.exchange_count, rs.getInt("exchange_count"));
                    info.put(GMToolServerProtocol.effect_server, rs.getString("servers"));
                    info.put(GMToolServerProtocol.min_level, rs.getInt("min_level"));
                    info.put(GMToolServerProtocol.max_level, rs.getInt("max_level"));
                    info.put(GMToolServerProtocol.user_create_earlist_time, rs.getInt("earlist_create_time"));
                    info.put(GMToolServerProtocol.user_create_latest_time, rs.getInt("latest_create_time"));
                    info.put(GMToolServerProtocol.channel, rs.getString("channel"));
                    info.put(GMToolServerProtocol.begin_time, rs.getLong("begin_time"));
                    info.put(GMToolServerProtocol.end_time, rs.getLong("end_time"));
                    info.put(GMToolServerProtocol.rewards_str, rs.getString("rewards"));
                    info.put("max_use_count", rs.getInt("max_use_count"));
                    info.put(GMToolServerProtocol.count, rs.getInt("count"));
                    info.put(GMToolServerProtocol.total, rs.getInt("total"));
                    info.put(GMToolServerProtocol.used, rs.getInt("used"));
                    info.put("sub_channel", rs.getString("sub_channel"));
                    info.put("name", rs.getString("name"));
                    giftCodeInfos.add(info);
                }
                return giftCodeInfos;
            }
        });
        return Infos;
    }

    public boolean ssoResetPassword(int groupId, long accountId, String newPassword) {
        SsoServer ssoConf = WorkingGroupManager.instance.getSsoServer(groupId);
        String url = ssoConf.getUrl();

        Map paramMap = new HashMap();
        paramMap.put("accountId", accountId);
        paramMap.put("password", newPassword);
        paramMap.put("fm", "json");
        // String result = ServerUtility.call(url, "/api2/sSOResetPassword",
        // JsonUtils.toString(paramMap).getBytes());
        String result = ServerUtility.call(url, "/api2/sSOResetPassword" + "?fm=json&accountId=" + accountId + "&password=" + newPassword, null);
        LoggerService.error(url + "/api2/sSOResetPassword" + "?fm=json&accountId=" + accountId + "&password=" + newPassword + ",result:" + result);
        try {
            // Map resultMap = JsonUtils.fromStringToMap(result);
            // resultMap.get("com.camelgames.highlordserver.proto.rpc.PBSSOResetPasswordMessage.sSOResetPassword");
            if (result.indexOf("error") > -1) {
                return false;
            } else if (result.indexOf("success") > -1 && result.indexOf("true") > -1) {
                return true;
            } else {
                throw new RPCError(Constants.error_unknown_error);
            }
        } catch (Exception e) {
            LoggerService.error("save banuser record Error", e);
            throw new RPCError(Constants.error_unknown_error, e.getMessage());
        }
    }

    public void clearUserIdfaFromsso(int groupId, long user_id, String userName, String idfa, String deviceId) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        List<Long> userIds = new ArrayList<Long>();
        if (!StringUtils.isEmpty(idfa)) {
            List<Long> list = (List<Long>) jdbcTemplate.query("select user_id from user_idfa where idfa=?", new Object[] { idfa }, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<Long> list = new ArrayList<Long>();
                    while (rs.next()) {
                        list.add(rs.getLong("user_id"));
                    }
                    return list;
                }
            });
            userIds.addAll(list);
        }
        String sql = "select id from user_account where id=? or name=? ";
        Object[] param = new Object[] { user_id, userName };
        if (!StringUtils.isEmpty(deviceId)) {
            sql = "select id from user_account where id=? or name=? or device_id=?";
            param = new Object[] { user_id, userName, deviceId };
        }
        List<Long> list = (List<Long>) jdbcTemplate.query(sql, param, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Long> list = new ArrayList<Long>();
                while (rs.next()) {
                    list.add(rs.getLong("id"));
                }
                return list;
            }
        });
        userIds.addAll(list);
        for (Long uid : userIds) {
            jdbcTemplate.update("delete from user_idfa where user_id=?", new Object[] { uid });
            jdbcTemplate.update("update user_account set device_id=CONCAT(device_id,'_d') where id=?", new Object[] { uid });

        }
    }

    public String sendMailToUser(int groupId, int serverId, String mail, List<Long> userIds, List<Long> allianceId, boolean isPay, boolean isBackBuilding, List<Integer> reward, boolean welfare) throws Exception {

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
        if (reward == null || reward.size() == 0) {
            reward = (List) mailMap.get("rewards");
        }
        if (reward != null && reward.size() > 0) {
            for (int i = 0; i < reward.size(); i++) {
                if (reward.get(i) == 67174411) {
                    reward.set(i, 67174413);
                }
            }
        }
        param.put("rws", reward);

        param.put("is_pay", isPay);
        param.put("mt", 100);
        param.put("token", GMToolServerProtocol.gmtool_token);
        param.put("back_building", isBackBuilding);
        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
        String uri= "/api2/gmSendMail";
        if(welfare && userIds.size() >0 && reward !=null && reward.size()>0 && !isPay){
            uri = "/api2/gmSendWelfareMail";
            
            
        }
        System.out.println("****************::::"+url+uri);
        String result = ServerUtility.call(url, uri, JsonUtils.toString(param).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmSendMail"), JsonUtils.toString(param), result);
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                if(map.containsKey("result")){
                return (String) map.get("result");
                }else{
                    return "success";
                }
            } else {
                LoggerService.error("send mail error, serverid=" + serverId + " userIds=" + JsonUtils.toString(userIds) + " allianceId=" + JsonUtils.toString(allianceId) + " result:" + result);
                throw new Exception("send mail error, serverid=" + serverId + " userIds=" + JsonUtils.toString(userIds) + " allianceId=" + JsonUtils.toString(allianceId) + " result:" + result);
            }
        } else {
            LoggerService.error("send mail error, serverid=" + serverId + " userIds=" + JsonUtils.toString(userIds) + " allianceId=" + JsonUtils.toString(allianceId) + " result is null");

            throw new Exception("send mail error, serverid=" + serverId + " userIds=" + JsonUtils.toString(userIds) + " allianceId=" + JsonUtils.toString(allianceId) + " result is null");
        }
    }

    public String gmDeleteItem(int groupId, int serverId, long userIds, List<Long> allianceId, boolean isBackBuilding, List<Integer> reward) throws Exception {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("uid", userIds);
        if (allianceId != null) {
            param.put("aids", allianceId);

        }
        param.put("rws", reward);
        if (reward != null && reward.size() > 0) {
            for (int i = 0; i < reward.size(); i++) {
                if (reward.get(i) == 67174411) {
                    reward.set(i, 67174413);
                }
            }
        }
        param.put("token", GMToolServerProtocol.gmtool_token);
        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);
        String uri= "/api2/gmDeleteItem";
        System.out.println("请求URL" +url+uri+JsonUtils.toString(param).getBytes());
        String result = ServerUtility.call(url, uri, JsonUtils.toString(param).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmDeleteItem"), JsonUtils.toString(param), result);
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                if(map.containsKey("result")){
                return (String) map.get("result");
                }else{
                    return "success";
                }
            } else {
                LoggerService.error("send mail error, serverid=" + serverId + " userIds=" + JsonUtils.toString(userIds) + " allianceId=" + JsonUtils.toString(allianceId) + " result:" + result);
                throw new Exception("send mail error, serverid=" + serverId + " userIds=" + JsonUtils.toString(userIds) + " allianceId=" + JsonUtils.toString(allianceId) + " result:" + result);
            }
        } else {
            LoggerService.error("send mail error, serverid=" + serverId + " userIds=" + JsonUtils.toString(userIds) + " allianceId=" + JsonUtils.toString(allianceId) + " result is null");

            throw new Exception("send mail error, serverid=" + serverId + " userIds=" + JsonUtils.toString(userIds) + " allianceId=" + JsonUtils.toString(allianceId) + " result is null");
        }
    }


    public boolean payToUser(int groupId, int serverId, String mail, List<Long> userIds, List<Long> allianceId, boolean isPay, boolean isBackBuilding) {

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
        param.put("is_pay", isPay);
        param.put("mt", 100);
        param.put("token", GMToolServerProtocol.gmtool_token);
        param.put("back_building", isBackBuilding);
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

    public String checkPayReward(int groupId, int serverId, long userId, List<Integer> reward) throws Exception {
        long score = 0;
        for (int i = 0; i < reward.size() / 3; i++) {
            int gid = reward.get(i * 3);
            long count = (long) reward.get(i * 3 + 2);

            if (gid == 67174409) {
                score += count;
            } else if (gid == 67174403) {
                score += count;
            } else if (gid == 67174407) {
                score += count * 10;
            } else if (gid == 67174405) {
                score += count * 5;

            }
        }
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("uid", userId);
        param.put("buy", score);

        param.put("token", GMToolServerProtocol.gmtool_token);
        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, serverId);

        String result = ServerUtility.call(url, "/api2/gmDeleteBuyResourcePreview?uid=" + userId + "&buy=" + score, null);
        LoggerService.debug("checkPayReward query from {} param={} result:{}", (url + "/api2/gmDeleteBuyResourcePreview"), JsonUtils.toString(param), result);
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                return (String) map.get("result");
            } else {
                LoggerService.error("checkPayReward error, serverid=" + serverId + " userId=" + userId + " result:" + result);
                throw new Exception("checkPayReward error, serverid=" + serverId + " userId=" + userId + " result:" + result);
            }
        } else {
            LoggerService.error("checkPayReward error, serverid=" + serverId + " userId=" + userId + " result is null");

            throw new Exception("checkPayReward error, serverid=" + serverId + " userId=" + userId + " result is null");
        }
    }

    public static void main(String[] args) {
        Map paramMap = new HashMap();
        paramMap.put("act_id", "1544");
        paramMap.put("sub_id", "4");
        paramMap.put("token", GMToolServerProtocol.gmtool_token);
        // String result = ServerUtility.call(url, "/api2/sSOResetPassword",
        // JsonUtils.toString(paramMap).getBytes());
        String result = ServerUtility.call("106.75.53.116:9721", "/api2/getCrossCycleUserInfo", JsonUtils.toString(paramMap).getBytes());
        System.out.println(result);
    }
}
