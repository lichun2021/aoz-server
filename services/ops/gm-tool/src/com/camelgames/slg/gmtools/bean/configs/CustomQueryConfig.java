package com.camelgames.slg.gmtools.bean.configs;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.tools.JsonUtils;

public class CustomQueryConfig {
    public int id;
    public String name;
    public String type;// 用户sql分类
    public String sql;
    public String column;
    public String gid_convert;
    public List<ConditionSeter> conditions;
    public QueryServerType serverType;
    public String desc;//查询功能描述
    public String createName;
    public long createTime;
    
    public static class ConditionSeter {
        public static final String condition_type_date_str = "日期";
        public static final String condition_type_time_stamp = "时间戳";
        public static final String condition_type_server_ids = "服务器";
        public static final String condition_type_channel_names = "渠道";
        public static final String condition_type_normal_input = "普通输入";
        public static final String condition_type_Platform_names = "平台";
        public static final String condition_type_servers_ids = "多服务器";

        public String type;
        public String name;
        public String key;

        public ConditionSeter() {

        }

        public ConditionSeter(String type, String name, String key) {
            this.type = type;
            this.name = name;
            this.key = key;
        }

        public ConditionSeter(Map<String, String> conditionMap) {
            type = (String) conditionMap.get(GMToolServerProtocol.type);
            name = (String) conditionMap.get(GMToolServerProtocol.name);
            key = (String) conditionMap.get(GMToolServerProtocol.key);
        }

        public Map getData() {
            Map data = new HashMap<String, String>();
            data.put(GMToolServerProtocol.type, type);
            data.put(GMToolServerProtocol.name, name);
            data.put(GMToolServerProtocol.key, key);
            return data;
        }

        public String getReplaceString(Object obj) {
            String resultStr = "";
            if (type.equals(condition_type_date_str)) {
                long timeStamp = (Long) Long.parseLong(obj.toString());
                SimpleDateFormat dataFormat = new SimpleDateFormat("yyMMdd");
                resultStr = dataFormat.format(new Date(timeStamp));
            } else if (type.equals(condition_type_time_stamp)) {
                long timeStamp = (Long) obj;
                resultStr = String.valueOf(timeStamp);
            } else if (type.equals(condition_type_server_ids)) {
                List<Integer> serverIds = (List<Integer>) obj;
                resultStr = StringUtils.join(serverIds.toArray(), ",");
            } else if (type.equals(condition_type_servers_ids)) {
                if (obj instanceof String) {
                    resultStr = (String) obj;
                } else {
                    List<Integer> serverIds = (List<Integer>) obj;
                    resultStr = StringUtils.join(serverIds.toArray(), ",");
                }
            } else if (type.equals(condition_type_normal_input)) {
                resultStr = (String) obj;
            } else if (type.equals(condition_type_channel_names)) {
                List<String> channelNames = (List<String>) obj;
                for (int i = 0; i < channelNames.size(); i++) {
                    if (i > 0) {
                        resultStr = resultStr + ", ";
                    }
                    resultStr = resultStr + "\"" + channelNames.get(i) + "\"";
                }
            } else if (type.equals(condition_type_Platform_names)) {
                List<String> platformNames = (List<String>) obj;
                for (int i = 0; i < platformNames.size(); i++) {
                    if (i > 0) {
                        resultStr = resultStr + ", ";
                    }
                    resultStr = resultStr + "\"" + platformNames.get(i) + "\"";
                }
            }

            return resultStr;
        }
    }

    public enum QueryServerType {
        report("report", false), gameserver("gs", true), allianceWar("alliancewar", true), allianceWarLog("alliancewarlog", true), log("log", true), payment("pay", false), activity("activity", false), sso(
                "sso", false), race("race", true), raceLog("racelog", true), kingdomwar("kingdomwar", true), kingdomwarLog("kingdomwarlog", true), legendwar("legendwar", true), legendwarLog(
                "legendwarlog", true);

        String name;
        boolean isAssignServer;

        private QueryServerType(String serverType, boolean needAssignServer) {
            name = serverType;
            isAssignServer = needAssignServer;
        }

        public String getName() {
            return name;
        }

        public boolean isAssignServer() {
            return isAssignServer;
        }

        public static QueryServerType getByName(String name) {
            for (QueryServerType type : QueryServerType.values()) {
                if (type.getName().equals(name)) {
                    return type;
                }
            }
            return null;
        }
    }

    public void setConditions(List<Map> conditionsData) {
        List<ConditionSeter> conditionSeters = new ArrayList<ConditionSeter>();
        for (Map<String, String> conditionData : conditionsData) {
            ConditionSeter seter = new ConditionSeter(conditionData);
            conditionSeters.add(seter);
        }
        this.conditions = conditionSeters;
    }

    public String getConditionsString() {
        List<Map> conditionsData = new ArrayList<Map>();
        for (ConditionSeter seter : conditions) {
            conditionsData.add(seter.getData());
        }
        return JsonUtils.toString(conditionsData);
    }

    // convert
    public Map getData() {
        Map data = new HashMap<String, String>();
        data.put(GMToolServerProtocol.id, id);
        data.put(GMToolServerProtocol.name, name);
        data.put(GMToolServerProtocol.type, type);
        data.put(GMToolServerProtocol.column, column);
        data.put(GMToolServerProtocol.sql, sql);
        data.put(GMToolServerProtocol.gid_convert, gid_convert);
        data.put(GMToolServerProtocol.server_type, serverType.getName());
        data.put("desc", desc);
        data.put("createName", createName);
        if (conditions != null) {
            List<Map<String, String>> conditionsData = new ArrayList<Map<String, String>>();
            for (ConditionSeter condition : conditions) {
                conditionsData.add(condition.getData());
            }
            data.put(GMToolServerProtocol.sql_condition, conditionsData);
        }

        return data;
    }

    public Map getSimpleView() {
        Map viewData = getData();
        viewData.remove(GMToolServerProtocol.sql);
        return viewData;
    }

}
