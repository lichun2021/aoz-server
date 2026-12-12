package com.camelgames.slg.gmtools.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.api.DefaultRequestContext;
import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCError;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.api.RPCToken;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.ViewService;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.ReportItem;
import com.camelgames.slg.gmtools.bean.ReportItem.ReportDataSourceType;
import com.camelgames.slg.gmtools.bean.ReportItem.ReportType;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig.QueryServerType;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfigManager;
import com.camelgames.slg.gmtools.bean.configs.authorize.User;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.AuthorizeService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.service.ReportService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;

@RPCAnnotation
public class ReportConfigHandler {
   
    @RPCMethodAnnotation(name = "load_all_report_query_config")
    public Map getAllReportQueryConfig() {
        Map ret = new HashMap();
        ret.put("report", ReportService.instance.getAllReportSqls());
        return ret;
    }

    /*
     * data[GMToolServerProtocol.name]=nameEditor.text;
     * data[GMToolServerProtocol.sql]=sqlTextArea.text;
     * data[GMToolServerProtocol.type]=categoryEditor.text;
     * data[GMToolServerProtocol.column]=titleEditor.text;
     * data[GMToolServerProtocol.serverType] = serverTypeEditor.selectedItem;
     * var timeM:Number = new Number(timeDateM.text); if(timeM>60){ timeM=60; }
     * data[GMToolServerProtocol.start_time]=timeDateHour.getUnixTime()+
     * timeM*60000; data["interval"]=intervalTimes.selectedItem.value * new
     * Number(intervalCount.text)*1000; if(nextstatBox.selectedItem == null){
     * data["next"]=0; }else{ data["next"] = nextstatBox.selectedItem.id; }
     * data["stat_type"]=statTypeBox.selectedItem.type;
     * 
     * data["pre_sql"]=preSqlTextArea.text;
     */

    @RPCMethodAnnotation(name = "add_report_query_config", params = "stat_type;name;sql;pre_sql;group;interval;next_stat;stat_time;column;sql_condition;server_type;table_name;interval_type")
    public Map addReportQueryConfig(int stat_type, String name, String sql, String pre_sql, String group, int interval, int next_stat, long stat_time, String columns, String sqlCondition,
            int serverType, String tableName,int intervalType) {
        try {
            if (ReportService.instance.isExistName(name)) {

                throw new RPCError(Constants.error_report_query_already_exists);
            }
            if (!CustomQueryConfigManager.instance.checkSqlOnlySelect(sql)) {
                throw new RPCError(Constants.error_report_query_have_update);
            }

//            if (!CustomQueryConfigManager.instance.checkSqlOnlySelect(pre_sql)) {
//                throw new RPCError(Constants.error_report_query_have_update);
//            }
            ReportItem config = new ReportItem();
            config.name = name;
            config.dataSql = sql;
            config.statType = ReportType.values()[stat_type];
            config.columnName = columns;
            config.preSql = pre_sql;
            config.group = group;
            config.serverType = ReportDataSourceType.values()[serverType];
            config.tableName = tableName;
            config.interval = interval;
            config.nextReport = next_stat;
            config.statTime = stat_time;
            config.intervalType = intervalType;
            if (!StringUtils.isEmpty(sqlCondition)) {
                List<Map> conditionsData = JsonUtils.fromStringToList(sqlCondition);
                config.setConditions(conditionsData);
            } else {
                config.conditions = new ArrayList();
            }
            ReportService.instance.createReport(config);
            Map ret = new HashMap();
            ret.put("report", ReportService.instance.getAllReportSqls());
            return ret;
        } catch (Exception e) {
            LoggerService.logError("addCustomQueryConfig", e);
            throw new RPCError(Constants.error_report_query_already_exists);

        }
    }

    @RPCMethodAnnotation(name = "modify_report_query_config", params = "id;stat_type;name;sql;pre_sql;group;interval;next_stat;stat_time;column;sql_condition;server_type;table_name;interval_type")
    public Map modifyReportQueryConfig(int configId, int stat_type, String name, String sql, String pre_sql, String group, int interval, int next_stat, long stat_time, String columns,
            String sqlCondition, int serverType, String tableName,int intervalType) {

        if (!CustomQueryConfigManager.instance.checkSqlOnlySelect(sql)) {
            throw new RPCError(Constants.error_report_query_have_update);
        }
        ReportItem config = new ReportItem();
        config.id = configId;
        config.name = name;
        config.dataSql = sql;
        config.statType = ReportType.values()[stat_type];
        config.columnName = columns;
        config.preSql = pre_sql;
        config.group = group;
        config.serverType = ReportDataSourceType.values()[serverType];
        config.tableName = tableName;
        config.interval = interval;
        config.nextReport = next_stat;
        config.statTime = stat_time;
        config.intervalType = intervalType;
        if (!StringUtils.isEmpty(sqlCondition)) {
            List<Map> conditionsData = JsonUtils.fromStringToList(sqlCondition);
            config.setConditions(conditionsData);
        } else {
            config.conditions = new ArrayList();
        }
        ReportService.instance.updateReport(config);
        DefaultRequestContext context = DefaultRequestContext.getCurrent();
        RPCToken token = context.getToken();
        User user = AuthorizeService.instance.getTokenUser(token);
        Map ret = new HashMap();
 //       ret.put("user", ViewService.instance.createUserView(user));
        ret.put("report", ReportService.instance.getAllReportSqls());
        return ret;
    }

    @RPCMethodAnnotation(name = "remove_report_query_config", params = "id")
    public Map removeCustomQueryConfig(int configId) {

        ReportService.instance.deleteReportItem(configId);
        DefaultRequestContext context = DefaultRequestContext.getCurrent();
        RPCToken token = context.getToken();
        User user = AuthorizeService.instance.getTokenUser(token);
        Map ret = new HashMap();
  //      ret.put("user", ViewService.instance.createUserView(user));
        ret.put("report", ReportService.instance.getAllReportSqls());
        return ret;
    }
    //http://54.201.236.119:8000/listlog
    @RPCMethodAnnotation(name = "stat_one", params = "id;cstartDate;cendDate")
    public String startOneReport(int reportId, long startTime, long endTime) {
        SimpleDateFormat f1 = new SimpleDateFormat("yyyyMMdd");
        String url = "127.0.0.1:8000";
        Map paramMap = new HashMap();
        paramMap.put("id", reportId);
        paramMap.put("cstartDate", f1.format(new Date(startTime)));
        paramMap.put("cendDate", f1.format(new Date(endTime)));
        String result = ServerUtility.call(url, "/statreport", JsonUtils.toString(paramMap).getBytes());
        return result;
    }
    //http://54.201.236.119:8000/listlog
    @RPCMethodAnnotation(name = "get_report_log", params = "count")
    public String getReportLog(int count) {
        String url = "127.0.0.1:8000";
        Map paramMap = new HashMap();
        paramMap.put("count", count);
        String result = ServerUtility.call(url, "/listlog", JsonUtils.toString(paramMap).getBytes());
        return result;
    }
}
