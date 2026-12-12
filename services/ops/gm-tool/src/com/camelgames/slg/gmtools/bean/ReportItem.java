package com.camelgames.slg.gmtools.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig.ConditionSeter;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.tools.JsonUtils;

public class ReportItem {
    public enum ReportDataSourceType {
        gamedb, paymentdb, logdb, reportdb, ssodb
    }

    public enum ReportType {
        sql, appflyer
    }

    public int id;
    public String name;
    public String group;
    public ReportType statType;
    public long statTime;
    // public long nextStatTime;
    public int interval;
    public int nextReport;
    public String dataSql;
    public String preSql;
    public String tableName;
    public String columnName;
    public int intervalType;
    public ReportDataSourceType serverType;
    public List<ConditionSeter> conditions;

    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getInt("id");
        this.name = rs.getString("name");
        this.group = rs.getString("group_name");
        int typeId = rs.getInt("type");
        statType = ReportType.values()[typeId];
        this.statTime = rs.getLong("next_stat_time");
        this.statTime = this.statTime * 1000;
        // this.nextStatTime = rs.getLong("next_stat_time");
        // this.nextStatTime = this.statTime*1000;
        this.interval = rs.getInt("interval");
        this.dataSql = rs.getString("data_sql");
        this.preSql = rs.getString("pre_sql");
        this.tableName = rs.getString("table_name");
        this.columnName = rs.getString("column_name");
        this.nextReport = rs.getInt("next_report_id");
        this.intervalType = rs.getInt("interval_type");
        serverType = ReportDataSourceType.values()[rs.getInt("data_source_type")];
    }

    public void setConditions(List<Map> conditionsData) {
        List<ConditionSeter> conditionSeters = new ArrayList<ConditionSeter>();
        for (Map<String, String> conditionData : conditionsData) {
            ConditionSeter seter = new CustomQueryConfig.ConditionSeter(conditionData);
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

    public Map toMap() {
        Map data = new HashMap<String, String>();
        data.put(GMToolServerProtocol.id, id);
        data.put(GMToolServerProtocol.name, name);
        data.put("group", group);
        data.put(GMToolServerProtocol.column, columnName);
        data.put(GMToolServerProtocol.sql, dataSql);
        data.put("pre_sql", preSql);
        data.put("table_name", tableName);
        data.put("stat_time", this.statTime);
        // data.put("next_start_time", this.nextStatTime);
        data.put("stat_type", this.statType.ordinal());
        data.put("next_report", this.nextReport);
        data.put("interval_type", this.intervalType);
        data.put("interval", this.interval);
        data.put(GMToolServerProtocol.server_type, serverType.ordinal());
        if (conditions != null) {
            List<Map<String, String>> conditionsData = new ArrayList<Map<String, String>>();
            for (ConditionSeter condition : conditions) {
                conditionsData.add(condition.getData());
            }
            data.put(GMToolServerProtocol.sql_condition, conditionsData);
        }
        
        return data;
    }
    
    public List<ReportItem> toList(List<Map> data) {
        List<ReportItem> result = new ArrayList<ReportItem>();
        ReportItem reportItem = new ReportItem();
        for (Map map : data) {
            reportItem.id = (Integer) map.get("id");
            reportItem.name = (String) map.get("name");
            reportItem.group = (String) map.get("group_name");
            reportItem.statTime = (Long)map.get("stat_time");
            reportItem.interval = (Integer) map.get("interval");
            reportItem.preSql = (String) map.get("pre_sql");
            reportItem.tableName = (String) map.get("table_name");
            reportItem.intervalType = (Integer) map.get("interval_type");
            result.add(reportItem);
        }
        return result;
        
    }
    
}
