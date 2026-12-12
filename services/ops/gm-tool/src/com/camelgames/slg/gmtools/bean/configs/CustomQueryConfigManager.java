package com.camelgames.slg.gmtools.bean.configs;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig.ConditionSeter;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig.QueryServerType;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.service.SLGService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;

public class CustomQueryConfigManager {
    public static final List<Integer> queryIdLock=new ArrayList<Integer>();//存放被日报使用的查询id，目的是锁定这些查询不让修改
    static final String now_date_param_name = "@@nowdate;";
    static final String last_date_param_name = "@@lastdate;";
    static final String last_date2_param_name = "@@lastdate2;";
    static final String next_date_param_name = "@@nextdate;";
    static final String log_date_param_name = "@@logdate;";
    static final String last_log_date_param_name = "@@lastLogdate;";
    static final String next_log_date_param_name = "@@nextLogdate;";
    static final String filter_user_param_name = "@@filterUsers;";
    static final String filter_ip_param_name = "@@filterIps;";
    static final String ban_time_user_param_name = "@@ban_time_user;";
    static final String filter_server_name = "@@taiqiServerIds;";

    static final String server_open_time_param_name = "@@loopdate;";
    static final String log_start_time_param_name = "@@log_start;";
    static final String log_end_time_param_name = "@@log_end;";
    static final String last_sql_param_name = "@@last_sql;";
    //serverTypeServerIds
    static final String server_ids_cn = "@@cn;";
    static final String server_ids_us = "@@international;";
    static final String server_ids_taiqi = "@@taiqi;";
    public static final String channel_group_param_name = "@@channel_group;";
    public static final String os_group_param_name = "@@os_group;";
    public static CustomQueryConfigManager instance;

    protected JdbcTemplate jdbcTemplate;

    static Map<Integer, CustomQueryConfig> allQueryConfigs = new ConcurrentHashMap<Integer, CustomQueryConfig>();

    static Map<Integer, CustomQueryConfig> sqlQueryConfigs = new ConcurrentHashMap<Integer, CustomQueryConfig>();
    public static final int user_icon_audit_sql_id = -1;
    public static final int alliance_flag_audit_sql_id = -2;
    
    public static final int online_user_icon_sql_id = -3;
    public static final int online_alliance_flag_sql_id = -4;
    
    public static final int query_doubted_list = 1262;
    static {
        CustomQueryConfig config = new CustomQueryConfig();
        config.id = -1;
        config.name = "user icon audit";
        config.sql = "select '@@server_id;' as server_id,uinfo.id,name,approve_icon,next_upload_time as upload_time from user_icon uicon,user_info uinfo where uicon.need_approve=1 and uicon.user_id=uinfo.id";

        config.type = "custom";
        config.column = "";
        config.serverType = QueryServerType.gameserver;
        config.conditions = new ArrayList();
        sqlQueryConfigs.put(config.id, config);

        config = new CustomQueryConfig();
        config.id = -2;
        config.name = "alliance flag audit";
        config.sql = "select '@@server_id;' as server_id, id,name,approve_flag from alliance where need_approve=1";
        config.type = "custom";
        config.column = "";
        config.serverType = QueryServerType.gameserver;
        config.conditions = new ArrayList();
        sqlQueryConfigs.put(config.id, config);
        
         config = new CustomQueryConfig();
        config.id = -3;
        config.name = "user icon list";
        config.sql = "select '@@server_id;' as server_id,uinfo.id,name,cus_icon as approve_icon,next_upload_time as upload_time from user_icon uicon,user_info uinfo where uicon.need_approve=0 and cus_icon>1 and uicon.user_id=uinfo.id and next_upload_time>=@@date1 and next_upload_time<= @@date2";

        config.type = "custom";
        config.column = "";
        config.serverType = QueryServerType.gameserver;
        config.conditions = new ArrayList();
        config.conditions.add(new ConditionSeter("普通输入", "开始时间>=", "@@date1"));
        config.conditions.add(new ConditionSeter("普通输入", "开始时间<=", "@@date2"));
        sqlQueryConfigs.put(config.id, config);
        
        
        config = new CustomQueryConfig();
        config.id = -4;
        config.name = "alliance flag list";
        config.sql = "select '@@server_id;' as server_id, id,name,custom_flag as approve_flag from alliance where need_approve=1 and custom_flag > 0 ";
        config.type = "custom";
        config.column = "";
        config.serverType = QueryServerType.gameserver;
        config.conditions = new ArrayList();
        sqlQueryConfigs.put(config.id, config);

    }

    public CustomQueryConfigManager() {
        instance = this;
    }

    public void init() {
        loadConfig();
    }

    public void loadConfig() {
        allQueryConfigs = new ConcurrentHashMap<Integer, CustomQueryConfig>();
        jdbcTemplate.query("select id,server_type, name, category, sql_str, column_str, condition_str,gid_convert,`desc` ,create_name,create_time from custom_query_sql", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    CustomQueryConfig customQueryConfig = new CustomQueryConfig();
                    customQueryConfig.id = id;
                    customQueryConfig.serverType = QueryServerType.getByName(rs.getString("server_type"));
                    customQueryConfig.name = rs.getString("name");
                    customQueryConfig.type = rs.getString("category");
                    customQueryConfig.sql = rs.getString("sql_str");
                    customQueryConfig.column = rs.getString("column_str");
                    customQueryConfig.gid_convert= rs.getString("gid_convert");
                    customQueryConfig.desc=rs.getString("desc");
                    customQueryConfig.createName=rs.getString("create_name");
                    customQueryConfig.createTime=rs.getLong("create_time");
                    List<Map> conditionsData = JsonUtils.fromStringToList(rs.getString("condition_str"));
                    customQueryConfig.setConditions(conditionsData);
                    allQueryConfigs.put(id, customQueryConfig);
                }
                return allQueryConfigs;
            }
        });
    }

    public boolean checkSqlOnlySelect(String sql) {
        String sqlLower = sql.toLowerCase();
        return !sqlLower.contains("update ") && !sqlLower.contains("delete ") && !sqlLower.contains("drop ");
    }

    /**添加查询*/
    public void addCustomQueryConfig(CustomQueryConfig config) {
        String sql="insert into custom_query_sql (server_type,name, category, sql_str, column_str, condition_str,gid_convert,`desc`,create_name,create_time) values (?,?,?,?,?,?,?,?,?,?)";
        Object[]params=new Object[] {config.serverType.getName(),config.name,config.type,config.sql,config.column,config.getConditionsString(),config.gid_convert,config.desc,config.createName,config.createTime};
        jdbcTemplate.update(sql,params);
        loadConfig();
    }
    
    /**修改查询*/
    public void modifyCustomQueryConfig(int configId, CustomQueryConfig config) throws Exception {
        if(queryIdLock.contains(Integer.valueOf(configId)))throw new Exception("日报专用查询，不允许修改");
        String sql="update custom_query_sql set server_type=?, name = ?, category = ?, sql_str = ?, column_str = ? , condition_str = ? ,gid_convert=?,`desc`=? where id = ?";
        Object[]params=new Object[] {config.serverType.getName(),config.name,config.type,config.sql,config.column,config.getConditionsString(),config.gid_convert,config.desc,configId};
        jdbcTemplate.update(sql,params);
        loadConfig();
    }
    
    /**删除查询*/
    public void deleteReportQueryConfig(int configId) {
        jdbcTemplate.update("delete from  custom_query_sql  where id = ?", new Object[] { configId });
        loadConfig();
    }

    private long getTimeByObject(Object object) {
        try {
            if (object instanceof String) {
                String str = (String) object;
                if (str.length() == 4) {
                    return new SimpleDateFormat("MMdd").parse(str).getTime();
                } else {
                    return new SimpleDateFormat("yyMMdd").parse(str).getTime();
                }
            }
            if (object instanceof Long) {
                return (Long) object;
            }
            return 0;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public String getQuerySql(int serverId, JdbcTemplate template, int sqlId, Map conditionsInput) throws Exception {
        CustomQueryConfig reportQueryConfig = getConfigById(sqlId);
        String ret = null;
        for (String sqlItem : reportQueryConfig.sql.split("\\$\\$")) {
            if (StringUtils.isBlank(sqlItem)) {
                continue;
            }
            String querySql = sqlItem;
            List<ConditionSeter> seters = reportQueryConfig.conditions;
            for (ConditionSeter seter : seters) {
                if (conditionsInput.containsKey(seter.key)) {
                    Object obj = conditionsInput.get(seter.key);
                    querySql = querySql.replaceAll(seter.key, seter.getReplaceString(obj));
                }
            }
            List<String> strArray = new ArrayList<String>();
            if (serverId != -1
                    && ((sqlItem.contains(log_date_param_name) && conditionsInput.containsKey(log_start_time_param_name) && conditionsInput.containsKey(log_end_time_param_name)) || sqlItem
                            .contains(server_open_time_param_name))) {
                long startTime = 0;
                long endTime = 0;
                if (sqlItem.contains(server_open_time_param_name)) {
                    startTime = CustomQueryGroupManager.instance.getServerOpenTime(serverId);
                    endTime = System.currentTimeMillis();
                } else {
                    startTime = getTimeByObject(conditionsInput.get(log_start_time_param_name));
                    endTime = getTimeByObject(conditionsInput.get(log_end_time_param_name));
                }

                Calendar startCal = Calendar.getInstance();
                startCal.setTimeInMillis(startTime);
                while (ServerUtility.getDateDiff(startCal.getTimeInMillis(), endTime) >= 0) {
                    String sql = getSql(querySql, startCal.getTimeInMillis());
                    startCal.add(Calendar.DATE, 1);
                    boolean tableExist = true;

                    Pattern pattern = Pattern.compile("request_log_[0-9][0-9][0-9][0-9][0-9][0-9]", Pattern.CASE_INSENSITIVE);
                    Matcher matcher = pattern.matcher(sql);
                    while (matcher.find()) {
                        if (!isTableExist(template, matcher.group())) {
                            tableExist = false;
                            break;
                        }
                    }
                    pattern = Pattern.compile("reward_log_[0-9][0-9][0-9][0-9][0-9][0-9]", Pattern.CASE_INSENSITIVE);
                    matcher = pattern.matcher(sql);
                    while (matcher.find()) {
                        if (!isTableExist(template, matcher.group())) {
                            tableExist = false;
                            break;
                        }
                    }
                    pattern = Pattern.compile("battle_log_[0-9][0-9][0-9][0-9][0-9][0-9]", Pattern.CASE_INSENSITIVE);
                    matcher = pattern.matcher(sql);
                    while (matcher.find()) {
                        if (!isTableExist(template, matcher.group())) {
                            tableExist = false;
                            break;
                        }
                    }
                    if (!tableExist) {
                        continue;
                    }
                    strArray.add(sql);
                }

            } else {
                strArray.add(getSql(querySql, System.currentTimeMillis()));
            }
            if (ret == null) {
                ret = StringUtils.join(strArray, " union all ");
            } else {
                ret = StringUtils.join(strArray, " union all ").replace(last_sql_param_name, ret);
            }
        }
        return ret;
    }

    private boolean isTableExist(JdbcTemplate template, String tableName) {
        try {
            template.execute("select 1 from " + tableName + " limit 1");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private String getSql(String sql, long currentTime) {

        SimpleDateFormat f1 = new SimpleDateFormat("yyMMdd");
        sql = sql.replaceAll(now_date_param_name, f1.format(new Date(currentTime)));
        sql = sql.replaceAll(last_date_param_name, f1.format(new Date(currentTime - 24 * 3600 * 1000)));
        sql = sql.replaceAll(last_date2_param_name, f1.format(new Date(currentTime - 48 * 3600 * 1000)));
        sql = sql.replaceAll(next_date_param_name, f1.format(new Date(currentTime + 24 * 3600 * 1000)));

        sql = sql.replaceAll(log_date_param_name, f1.format(new Date(currentTime)));
        sql = sql.replaceAll(server_open_time_param_name, f1.format(new Date(currentTime)));
        sql = sql.replaceAll(last_log_date_param_name, f1.format(new Date(currentTime - 24 * 3600 * 1000)));
        sql = sql.replaceAll(next_log_date_param_name, f1.format(new Date(currentTime + 24 * 3600 * 1000)));
        sql = sql.replaceAll(server_ids_cn,joinList(WorkingGroupManager.instance.getCNGameServerId(WorkingGroupManager.working_root_id),","));
        sql = sql.replaceAll(server_ids_us,joinList(WorkingGroupManager.instance.getUSGameServerId(WorkingGroupManager.working_root_id),","));
        sql = sql.replaceAll(server_ids_taiqi,joinList(WorkingGroupManager.instance.getTaiqiGameServerId(WorkingGroupManager.working_root_id),","));
        return replaceConfigValue(sql);
    }
    private String joinList(List<Integer> list,String split){
        String str ="";
        for(int i=0;i<list.size();i++){
            if(i>0){
                str =str +split;
            }
            str =str + list.get(i).toString();
        }
        return str;
    }
    private String replaceConfigValue(String sql) {
        if (sql.contains(filter_user_param_name)) {
            String filterUsers = SLGService.instance.getFilterUsersStr();
            if (!StringUtils.isEmpty(filterUsers.trim())) {
                sql = sql.replaceAll(filter_user_param_name, filterUsers);
            }
        }
        if (sql.contains(filter_ip_param_name)) {
            String filterIps = SLGService.instance.getFilterIpStr();
            if (!StringUtils.isEmpty(filterIps.trim())) {
                sql = sql.replaceAll(filter_ip_param_name, filterIps);
            }
        }

        if (sql.contains(ban_time_user_param_name)) {
            String banUsers = SLGService.instance.getBanTimeUserStr();
            if (!StringUtils.isEmpty(banUsers.trim())) {
                sql = sql.replaceAll(ban_time_user_param_name, banUsers);
            }
        }
        if (sql.contains(filter_server_name)) {
            List<GameServer> list = WorkingGroupManager.instance.getGameServers(1);
            String serverIds = "";

            for (GameServer server : list) {
                int serverId = (Integer) server.getGameServerId();
                String name = server.getName();
                if (name.endsWith("(T)")) {
                    if (serverIds.length() > 0) {
                        serverIds = serverIds + ",";
                    }
                    serverIds = serverIds + serverId;
                }
            }
            sql = sql.replaceAll(filter_server_name, serverIds);

        }

        return sql;
    }

    public QueryServerType getQueryServerTypeById(int queryId) throws Exception {
        CustomQueryConfig reportQueryConfig = getConfigById(queryId);
        return reportQueryConfig.serverType;
    }

    public CustomQueryConfig getConfigById(int queryId) throws Exception {
        CustomQueryConfig queryConfig = null;
        if (queryId < 0) {
            if (!sqlQueryConfigs.containsKey(queryId)) {
                throw new Exception("The query " + queryId + " not found");
            } else {
                return sqlQueryConfigs.get(queryId);
            }
        }

        if (!allQueryConfigs.containsKey(queryId)) {
            throw new Exception("The query " + queryId + " not found");
        } else {
            queryConfig = allQueryConfigs.get(queryId);
        }
        return queryConfig;
    }

    public List<Map> getAllQueryConfigsView() {
        List<Map> queryConfigsView = new ArrayList<Map>();
        for (Entry<Integer, CustomQueryConfig> entry : allQueryConfigs.entrySet()) {
            queryConfigsView.add(entry.getValue().getData());
        }
        return queryConfigsView;
    }

    public List<Map> getAllQueryConfigsSimpleView() {
        List<Map> queryConfigsView = new ArrayList<Map>();
        for (Entry<Integer, CustomQueryConfig> entry : allQueryConfigs.entrySet()) {
            queryConfigsView.add(entry.getValue().getSimpleView());
        }
        return queryConfigsView;
    }

    public CustomQueryConfig getReportQueryConfigById(int sqlId) {
        return allQueryConfigs.get(sqlId);
    }

    public CustomQueryConfig getConfigByName(String name) {
        for (Entry<Integer, CustomQueryConfig> entry : allQueryConfigs.entrySet()) {
            CustomQueryConfig config = entry.getValue();
            if (name.equals(config.name)) {
                return config;
            }
        }
        return null;
    }

    public List<Map> getQueryConfigsSimpleViewByIds(List<Integer> ids) {
        List<Map> queryConfigsView = new ArrayList<Map>();
        for (Entry<Integer, CustomQueryConfig> entry : allQueryConfigs.entrySet()) {
            for (int id : ids) {
                if (entry.getValue().id == id) {
                    queryConfigsView.add(entry.getValue().getSimpleView());
                }
            }
        }
        return queryConfigsView;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    

}
