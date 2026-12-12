package com.camelgames.slg.gmtools.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;

import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.WorkingGroupDbManager;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.ConstantsSql;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.superkingserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;

public class QueryService {
    public static QueryService instance;
    public static JdbcTemplate logJdbcTemplate = null;
    public static JdbcTemplate gameServerTemplate = null;
    public static JdbcTemplate ssoServerTemplate = null;

    protected JdbcTemplate jdbcTemplate;

    public QueryService() {
        instance = this;
    }

    public static long lastLoadMethodDictionaryTime = 0;
    public static Map<String, String> gameServerMethodDictionary = new ConcurrentHashMap<String, String>();
    public static Map<String, String> gmtoolMethodDictionary = new ConcurrentHashMap<String, String>();

    public Map getUserInfo(String name) {
        // gameServerTemplate.query(, rse);
        return new HashMap();
    }

    public List<Map> getUserRequestLog(int groupId, int serverId, long userId, String dateStr) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getGameServerLogDbTemplate(groupId, serverId);
        String querySql = new String(ConstantsSql.get_user_request_log);

        String checkTableSql = "select count(reward_detail) from request_@@dateStr4 limit 1";
        checkTableSql = checkTableSql.replace(ConstantsSql.date_replace_string_4, StringUtils.substring(dateStr, 2));

        try {
            jdbc.queryForInt(checkTableSql);
        } catch (Exception e) {
            querySql = querySql.replace(",reward_detail", "");
        }

        querySql = querySql.replace(ConstantsSql.date_replace_string_4, StringUtils.substring(dateStr, 2));

        List<Map> requestLogs = (List<Map>) jdbc.query(querySql, new Object[] { userId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> logs = new ArrayList();
                while (rs.next()) {
                    Map log = new HashMap();
                    log.put(GMToolServerProtocol.id, rs.getLong("id"));
                    log.put(GMToolServerProtocol.time_stamp, rs.getLong("time_stamp"));
                    // log.put(GMToolServerProtocol.time, rs.getInt("time"));
                    log.put(GMToolServerProtocol.time, rs.getString("time_str"));
                    log.put(GMToolServerProtocol.user_id, rs.getLong("user_id"));
                    log.put(GMToolServerProtocol.method, getGameServerLogMethodName(rs.getString("method")));
                    log.put(GMToolServerProtocol.token, rs.getString("token"));
                    log.put(GMToolServerProtocol.level, rs.getInt("level"));
                    log.put(GMToolServerProtocol.ip, rs.getString("ip"));
                    log.put(GMToolServerProtocol.input, removeKeysFromJson(rs.getString("input")));
                    log.put(GMToolServerProtocol.gold, rs.getInt("gold"));

                    try {
                        log.put(GMToolServerProtocol.rewards_str, rs.getString("reward_detail"));
                    } catch (Exception e) {
                        log.put(GMToolServerProtocol.rewards_str, "");
                    }

                    log.put(GMToolServerProtocol.mojo, rs.getInt("mojo"));
                    log.put(GMToolServerProtocol.xp, rs.getInt("xp"));
                    log.put(GMToolServerProtocol.data, rs.getString("data"));
                    logs.add(log);
                }
                return logs;
            }
        });
        return requestLogs;
    }

    public List<Map> getUserRewardLog(int groupId, int serverId, long userId, String dateStr) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getGameServerLogDbTemplate(groupId, serverId);
        String querySql = new String(ConstantsSql.get_user_reward_log);

        querySql = querySql.replace(ConstantsSql.date_replace_string_4, StringUtils.substring(dateStr, 2));
        List<Map> rewardLogs = (List<Map>) jdbc.query(querySql, new Object[] { userId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> logs = new ArrayList();
                while (rs.next()) {
                    Map log = new HashMap();
                    log.put(GMToolServerProtocol.id, rs.getLong(1));
                    log.put(GMToolServerProtocol.user_id, rs.getLong(2));
                    log.put(GMToolServerProtocol.method, getGameServerLogMethodName(rs.getString(3)));
                    log.put(GMToolServerProtocol.xp, rs.getInt(4));
                    log.put(GMToolServerProtocol.level, rs.getInt(5));
                    log.put(GMToolServerProtocol.mojo, rs.getInt(6));
                    log.put(GMToolServerProtocol.free_mojo, rs.getInt(7));
                    log.put(GMToolServerProtocol.gold, rs.getInt(8));
                    log.put(GMToolServerProtocol.time, rs.getString("time_str"));
                    log.put(GMToolServerProtocol.rewards_str, rs.getString("reward"));
                    logs.add(log);
                }
                return logs;
            }
        });
        return rewardLogs;
    }

    public List<Map> getActivityLog(int groupId, int serverId, long userId) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getGameServerLogDbTemplate(groupId, serverId);
        List<Map> activityLogs = (List<Map>) jdbc.query(ConstantsSql.get_user_activity_log, new Object[] { userId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> logs = new ArrayList();
                while (rs.next()) {
                    Map log = new HashMap();
                    log.put(GMToolServerProtocol.id, rs.getLong(1));
                    log.put(GMToolServerProtocol.time_stamp, rs.getLong(2));
                    log.put(GMToolServerProtocol.user_id, rs.getLong(3));
                    log.put(GMToolServerProtocol.method, getGameServerLogMethodName(rs.getString(4)));
                    log.put(GMToolServerProtocol.action, rs.getString(5));
                    log.put(GMToolServerProtocol.input, removeKeysFromJson(rs.getString(6)));
                    log.put(GMToolServerProtocol.activity_id, rs.getInt(7));
                    log.put(GMToolServerProtocol.rule_id, rs.getInt(8));
                    log.put(GMToolServerProtocol.type, rs.getInt(9));
                    log.put(GMToolServerProtocol.gift_package_id, rs.getInt(10));
                    log.put(GMToolServerProtocol.data, rs.getString(11));
                    log.put(GMToolServerProtocol.time, rs.getString("time_str"));
                    logs.add(log);
                }
                return logs;
            }
        });
        return activityLogs;
    }

    protected void refreshMethodDictionary() {
        if (lastLoadMethodDictionaryTime < System.currentTimeMillis() - 3600 * 1000) {
            jdbcTemplate.query(ConstantsSql.load_method_dictionary, new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    gameServerMethodDictionary = new ConcurrentHashMap<String, String>();
                    gmtoolMethodDictionary = new ConcurrentHashMap<String, String>();
                    while (rs.next()) {
                        String methodType = rs.getString(1);
                        String method = rs.getString(2);
                        String name = rs.getString(3);
                        if (methodType.equals("gmtool")) {
                            gmtoolMethodDictionary.put(StringUtils.lowerCase(method), name);
                        } else if (methodType.equals("gameserver")) {
                            gameServerMethodDictionary.put(StringUtils.lowerCase(method), name);
                        }
                    }
                    return null;
                }
            });
            lastLoadMethodDictionaryTime = System.currentTimeMillis();
        }
    }

    private String removeKeysFromJson(String jsonStr) {
        jsonStr = jsonStr.replace("{}", "");
        jsonStr = jsonStr.replaceAll("\"md5\": \".+\",", "");
        jsonStr = jsonStr.replaceAll(",\"md5\": \".+\"", "");
        jsonStr = jsonStr.replaceAll("\"instanceMd5\": \".+\",", "");
        jsonStr = jsonStr.replaceAll(",\"instanceMd5\": \".+\"", "");
        return jsonStr.length() > 1000 ? jsonStr.substring(0, 1000) : jsonStr;
        // if(keys == null || keys.length ==0 ){
        // return jsonStr;
        // }else{
        // jsonStr = jsonStr.replace("{}", "");
        // try{
        // Map dataMap = JsonUtils.fromStringToMap(jsonStr);
        // for(String key:keys){
        // dataMap.remove(key);
        // }
        // return JsonUtils.toString(dataMap);
        // }catch(Exception e){
        // return jsonStr;
        // }
        //
        // }

    }

    public String getGameServerLogMethodName(String method) {
        refreshMethodDictionary();
        if (gameServerMethodDictionary.containsKey(StringUtils.lowerCase(method))) {
            return gameServerMethodDictionary.get(StringUtils.lowerCase(method));
        } else {
            return method;
        }
    }

    public String getGMToolLogMethodName(String method) {
        refreshMethodDictionary();
        if (gmtoolMethodDictionary.containsKey(method)) {
            return gmtoolMethodDictionary.get(method);
        } else {
            return method;
        }
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map> getGmtoolRequestLog(String methods, String users, int limit) {

        String sql = "select * from request_log where 1=1 ";
        if (!StringUtils.isEmpty(methods)) {
            String methodNameStr = "";
            String[] names = StringUtils.split(methods, GMToolServerProtocol.joinSpliter);
            for (String name : names) {
                if (!StringUtils.isEmpty(name.trim())) {
                    if (methodNameStr.length() > 0) {
                        methodNameStr = methodNameStr + ",";
                    }
                    methodNameStr = methodNameStr + "'" + name + "'";
                }
            }
            sql = sql + "and  method in(" + methodNameStr + ") ";

        }
        if (!StringUtils.isEmpty(users)) {
            String userNameStr = "";
            String[] names = StringUtils.split(users, GMToolServerProtocol.joinSpliter);
            for (String name : names) {
                if (!StringUtils.isEmpty(name.trim())) {
                    if (userNameStr.length() > 0) {
                        userNameStr = userNameStr + ",";
                    }
                    userNameStr = userNameStr + "'" + name + "'";
                }
            }
            sql = sql + "and  user_name in(" + userNameStr + ") ";

        }
        sql = sql + " order by id desc limit " + limit;
        List<Map> result = (List<Map>) jdbcTemplate.query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> requests = new ArrayList<Map>();
                while (rs.next()) {
                    Map data = new HashMap();
                    data.put("id", rs.getLong("id"));
                    data.put("method", rs.getString("method"));
                    data.put("time_stamp", rs.getLong("time_stamp"));
                    data.put("user_name", rs.getString("user_name"));
                    data.put("ip", rs.getString("ip"));
                    String str = rs.getString("input");

                    Map inputMap = null;
                    try {
                        inputMap = JsonUtils.fromStringToMap(str);
                    } catch (Exception e) {

                    }
                    if (inputMap != null) {
                        data.putAll(inputMap);
                        data.put("users", inputMap.get("uid"));
                    }
                    requests.add(data);

                }
                return requests;
            }
        });

        return result;
    }
    //战斗日志查询
    public List<Map> getFightReportLog(long fightId, int serverId,final String dateStr) throws Exception {
        final List<Map> result=new ArrayList<Map>();
        JdbcTemplate logJ = CustomQueryGroupManager.instance.getGameServerLogDbTemplate(serverId);
        String sql="select *,round(node_id/1200) as Y,round(mod(node_id,1200)) as X from battle_log_"+dateStr+" where battle_id=?";
        logJ.query(sql, new Object[]{fightId},new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map map=null;
                while (rs.next()) {
                    map=new HashMap();
                    map.put("id", rs.getLong("id"));
                    map.put("battle_id", rs.getLong("battle_id"));
                    map.put("node_id", rs.getLong("node_id"));
                    map.put("report_id", rs.getLong("report_id"));
                    map.put("is_attack_win", rs.getShort("is_attack_win")==0?false:true);
                    map.put("start_time", rs.getLong("start_time"));
                    map.put("end_time", rs.getLong("end_time"));
                    map.put("defenders", rs.getString("defenders"));
                    map.put("attackers", rs.getString("attackers"));
                    map.put("quick_fight", rs.getLong("quick_fight"));
                    map.put("battle_type", rs.getShort("battle_type"));
                    map.put("troops", rs.getString("troops"));
                    map.put("power_lose", rs.getString("power_lose"));
                    map.put("survived_soldiers", rs.getString("survived_soldiers"));
                    map.put("wounded_soldiers", rs.getString("wounded_soldiers"));
                    map.put("death_soldiers", rs.getString("death_soldiers"));
                    map.put("kill_soldiers", rs.getString("kill_soldiers"));
                    map.put("total_attacker", rs.getLong("total_attacker"));
                    map.put("total_defender", rs.getLong("total_defender"));
                    map.put("attacker_powerlose", rs.getLong("attacker_powerlose"));
                    map.put("defender_powerlose", rs.getLong("defender_powerlose"));
                    map.put("kw_first", rs.getLong("kw_first"));
                    map.put("kw_second", rs.getLong("kw_second"));
                    //map.put("atk_troops", rs.getString("atk_troops"));
                    //map.put("def_troops", rs.getString("def_troops"));
//                    try {
//                        if(after(dateStr)){map.put("node_gid", rs.getLong("node_gid"));}
//                    } catch (ParseException e) {
//                        e.printStackTrace();
//                    }
                    map.put("Y", rs.getInt("Y"));
                    map.put("X", rs.getInt("X"));
                    result.add(map);
                }
                return null;
            }
        });
        return result;
    }
    
    private static boolean after(String dateStr) throws ParseException{
        SimpleDateFormat format=new SimpleDateFormat("yyMMdd");
        TimeZone zone = TimeZone.getTimeZone("GMT+8:00");
        format.setTimeZone(zone);
        Calendar cal1=Calendar.getInstance(zone);
        Calendar cal2=Calendar.getInstance(zone);
        cal1.setTime(format.parse("180425"));
        cal2.setTime(format.parse(dateStr));
        if(cal2.compareTo(cal1)>=0){return true;}
        return false;
    }
    
    //巅峰故障查询
    public List<Map> allianceFaultQuery(int groupId,String aids) throws Exception{
        final List<Map> result=new ArrayList<Map>();
        JdbcTemplate jdbcRead = CustomQueryGroupManager.instance.getAllianceWarDbTemplate(groupId);
        String sql="select *, from_unixtime(declare_time/1000) declareTime from alli_battle where attack_alliance_id in ("+aids+") or defend_alliance_id in ("+aids+")";
        jdbcRead.query(sql,new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map map=new HashMap();
                    map.put("id", rs.getLong("id"));
                    map.put("attack_alliance_id", rs.getLong("attack_alliance_id"));
                    map.put("attack_server_id", rs.getInt("attack_server_id"));
                    map.put("defend_alliance_id", rs.getLong("defend_alliance_id"));
                    map.put("defend_server_id", rs.getInt("defend_server_id"));
                    map.put("declare_time", rs.getLong("declare_time"));
                    map.put("declareTime", rs.getString("declareTime"));
                    map.put("week_start", rs.getLong("week_start"));
                    map.put("attack_times", rs.getInt("attack_times"));
                    map.put("defend_times", rs.getInt("defend_times"));
                    map.put("attack_unique_id", rs.getString("attack_unique_id"));
                    map.put("defend_unique_id", rs.getString("defend_unique_id"));
                    map.put("war_status", rs.getInt("war_status"));
                    map.put("battle_server_id", rs.getInt("battle_server_id"));
                    map.put("map_index", rs.getInt("map_index"));
                    map.put("finish_time", rs.getLong("finish_time"));
                    map.put("end_time", rs.getLong("end_time"));
                    map.put("win_alliance", rs.getLong("win_alliance"));
                    map.put("type", rs.getInt("type"));
                    map.put("old_attack_score", rs.getInt("old_attack_score"));
                    map.put("new_attack_score", rs.getInt("new_attack_score"));
                    map.put("old_defend_score", rs.getInt("old_defend_score"));
                    map.put("new_defend_score", rs.getInt("new_defend_score"));
                    map.put("is_replay_delete", rs.getInt("is_replay_delete"));
                    map.put("last_sync_snap_time", rs.getLong("last_sync_snap_time"));
                    map.put("replay_num", rs.getInt("replay_num"));
                    result.add(map);
                }
                return null;
            }
        });
        return result;
    }
    
    public List<Map> getFightReportString(long fightId, int serverId,final String dateStr) throws Exception {
        JdbcTemplate logJ = CustomQueryGroupManager.instance.getGameServerLogDbTemplate(serverId);
        String sql="select report_id from battle_log_"+dateStr+" where battle_id=?";
        LoggerService.trace("query report_id sql is {},params is {}", sql,fightId);
        Long play_back_id=(Long)logJ.query(sql, new Object[]{fightId},new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if(rs.next()){ return rs.getLong("report_id");}
                return null;
            }
        });
        if(play_back_id==null){throw new Exception("play_back_id查询失败");}
        serverId=(int)(play_back_id%10000);
        JdbcTemplate gs = CustomQueryGroupManager.instance.getGameServerDataDbTemplate(serverId);
        List<Map> result=gs.query("select data from battle_report where id=floor(?/10000)",new Object[]{play_back_id}, new RowMapper(){
            @Override
            public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
                Map<String,String> map=new HashMap<String,String>();
                map.put("data", rs.getString("data"));
                return map;
            }
        });
        return result;
    }
    
    public static void main(String[] args) throws ParseException {
       
    }
}
