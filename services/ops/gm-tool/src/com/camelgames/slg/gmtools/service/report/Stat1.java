package com.camelgames.slg.gmtools.service.report;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.ActivityService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.service.query.QueryData;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.TextTemplateWrapper;
import commontools.UcloudMailSender;

public class Stat1 {
    public static String html3=null;
    
    private JdbcTemplate reportJdbc;
    public static final int working_root_id = 1;
    private static final int report_total_query_id = 1029;// 总数统计

    /**
     * 【全服每日统计】付费单位：美元
     * */
    private static final int report_allserver_summary_id = 570;//全服每日统计 付费单位：美元
    private static final int report_allserver_summary_id_taiqi = 571;//
    private static final int report_table3_server_history_query_id = 361;//表3 历史回收数据
    private static final int report_table3_server_today_query_id = 333;//表3 服务器当日数据
    private static final int report_table4_payuserchange_query_id = 347;//表四 付费率汇总
    private static final int report_table4_payuserchange_total_query_id = 381;//表四 付费率汇总2
    private static final int report_table4_daily_payuserretention_query_id = 348;//表四 付费留存率汇总
    private static final int report_table4_daily_payuserretention_total_query_id = 382;//表四 付费留存率汇总2
    private static final int report_table4_daily_retention_query_id = 349;//表四 新增留存率汇总
    private static final int report_table4_daily_retention_total_query_id = 383;//表四 新增留存率汇总2
    private static final int report_table4_daily_ltv_query_id = 350;// 表四 用户价值
    private static final int report_table4_daily_ltv_total_query_id = 384;//表四 用户价值2
    private static final int report_table5_os_dau_query_id = 335;//表5 dau 和 payment
    private static final int report_table6_os_retained_query_id = 336;//表6 留存
    private static final int report_table7_stat_query_id = 337;//表7 生命周期平均值
    public Stat1(JdbcTemplate reportJdbc) {
        this.reportJdbc = reportJdbc;
    }
    /***
     * 累计新增 3745458
     * 累计付费    $10,891,704.97
     * 近7日日均付费 $15,669.69
     * 近30日日均付费    $15,656.02
     * 本月累计    $310,696.03
     * 本月日均
     * */
    public  Map<String,List<Map<String, String>>> getTotalStatDate(Date currentDate) throws Exception {
        QueryData data = CustomQueryService.instance.queryData(report_total_query_id, "", new HashMap());
        Map<String,List<Map<String, String>>> result = new HashMap<String,List<Map<String, String>>>();
        if (data != null) {
            for (int i=0;i<data.size();i++) {
                List<Map<String, String>> list =new ArrayList<Map<String, String>>();
                Map<String, String> totalMap =new HashMap<String,String>();
                totalMap.put("type", "累计新增");
                totalMap.put("total", data.getvalue(i, "total_user"));
                totalMap.put("internat", data.getvalue(i, "internat_total_user"));
                totalMap.put("cn", data.getvalue(i, "cn_total_user"));
                totalMap.put("taiqi", data.getvalue(i, "taiqi_total_user"));
                list.add(totalMap);
                totalMap =new HashMap<String,String>();
                totalMap.put("type", "累计付费");
                totalMap.put("total", parseDoubleValue(new BigDecimal(data.getvalue(i, "total_amount")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("internat", parseDoubleValue(new BigDecimal(data.getvalue(i, "internat_total_amount")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("cn", parseDoubleValue(new BigDecimal(data.getvalue(i, "cn_total_amount")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("taiqi", parseDoubleValue(new BigDecimal(data.getvalue(i, "taiqi_total_amount")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                list.add(totalMap);
                
                totalMap =new HashMap<String,String>();
                totalMap.put("type", "近7日日均付费");
                totalMap.put("total", parseDoubleValue(new BigDecimal(data.getvalue(i, "7days_avg_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("internat", parseDoubleValue(new BigDecimal(data.getvalue(i, "internat_7days_avg_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("cn", parseDoubleValue(new BigDecimal(data.getvalue(i, "cn_7days_avg_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("taiqi", parseDoubleValue(new BigDecimal(data.getvalue(i, "taiqi_7days_avg_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                list.add(totalMap);
                
                totalMap =new HashMap<String,String>();
                totalMap.put("type", "近30日日均付费");
                totalMap.put("total", parseDoubleValue(new BigDecimal(data.getvalue(i, "30days_avg_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("internat", parseDoubleValue(new BigDecimal(data.getvalue(i, "internat_30days_avg_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("cn", parseDoubleValue(new BigDecimal(data.getvalue(i, "cn_30days_avg_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("taiqi", parseDoubleValue(new BigDecimal(data.getvalue(i, "taiqi_30days_avg_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                list.add(totalMap);
                
                totalMap =new HashMap<String,String>();
                totalMap.put("type", "本月累计");
                totalMap.put("total", parseDoubleValue(new BigDecimal(data.getvalue(i, "monthly_total_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("internat", parseDoubleValue(new BigDecimal(data.getvalue(i, "internat_monthly_total_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("cn", parseDoubleValue(new BigDecimal(data.getvalue(i, "cn_monthly_total_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("taiqi", parseDoubleValue(new BigDecimal(data.getvalue(i, "taiqi_monthly_total_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
              
                list.add(totalMap);
              
                totalMap =new HashMap<String,String>();
                totalMap.put("type", "本月日均");
                totalMap.put("total", parseDoubleValue(new BigDecimal(data.getvalue(i, "monthly_avg_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("internat", parseDoubleValue(new BigDecimal(data.getvalue(i, "internat_monthly_avg_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("cn", parseDoubleValue(new BigDecimal(data.getvalue(i, "cn_monthly_avg_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                totalMap.put("taiqi", parseDoubleValue(new BigDecimal(data.getvalue(i, "taiqi_monthly_avg_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
             
                list.add(totalMap);
             
                totalMap =new HashMap<String,String>();
                totalMap.put("type", "dau");
                totalMap.put("total", data.getvalue(i, "total_dau"));
                totalMap.put("internat", data.getvalue(i, "internat_last_dau"));
                totalMap.put("cn", data.getvalue(i, "cn_last_dau"));
                totalMap.put("taiqi", data.getvalue(i, "taiqi_last_dau"));
             
                list.add(totalMap);
                String typeString = data.getvalue(i, "type");
                if(StringUtils.equals("camel", typeString)){
                    result.put("camel_total_table", list);
                }else if(StringUtils.equals("taiqi", typeString)){
                    result.put("taiqi_total_table", list);
                }
            }
        }
        return result;
    }
    /**
     * 表2【全服每日统计】付费单位：美元
     * */
    public List<Map<String, String>> getAllServerSummary(Date currentDate, boolean isCamel) throws Exception {
        Map conditions = new HashMap();
        String endDate = new SimpleDateFormat("yyMMdd").format(currentDate);
        String startDate = new SimpleDateFormat("yyMMdd").format(new Date(currentDate.getTime() - (8 * 24 * 3600 * 1000)));
        conditions.put("@@start", startDate);
        conditions.put("@@end", endDate);
        QueryData data = CustomQueryService.instance.queryData(isCamel ? report_allserver_summary_id : report_allserver_summary_id_taiqi, "", conditions);
        // 计算百分比*100
        if (data != null) {
            List<Map<String, String>> dataList = data.getMapList();
            for (Map<String, String> dataMap : dataList) {
                String value = dataMap.get("Retention");
                if (!StringUtils.isEmpty(value)) {
                    double v = new BigDecimal(value).multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue();
                    dataMap.put("Retention", String.valueOf(v));
                }
                String payRate = dataMap.get("Pay_rate");
                if (!StringUtils.isEmpty(payRate)) {
                    double v = new BigDecimal(payRate).multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue();
                    dataMap.put("Pay_rate", String.valueOf(v));
                }
            }
            return dataList;
        } else {
            return new ArrayList<Map<String, String>>();
        }
    }

    /**
     * 表3【全服每日统计】付费单位：美元
     * */
    public Map getHistoryTableData(Date currentDate) throws Exception {
        List<Map> serverList = ActivityService.instance.getServerOpenTimeList(working_root_id);
        String serverIds = "";
        List<Map> tableData = new ArrayList<Map>();
        Map<Integer, Map> tableDataMap = new HashMap<Integer, Map>();

        int totalUsers = 0,totalPayUsers = 0;
        double totalPayAmount = 0,totalArpu = 0,totalArrpu = 0;
        int totalDayUsers = 0,totalDayDau = 0,totalDayPayUsers = 0;
        double totalDayAmount = 0,totalDayArpu = 0,totalPayRate = 0;
        for (Map serverMap : serverList) {
            int serverId = (Integer) serverMap.get("server_id");
            Map map = new HashMap();
            map.put("server_id", String.valueOf(serverId));
            map.put("server_name", String.valueOf(serverId));
            GameServer server = WorkingGroupManager.instance.getGameServer(working_root_id, serverId);
            String serverType = "";
            if (server != null && server.getGameServerType() == 1) {
                serverType = "CN";
            } else if (server != null && server.getGameServerType() == 2) {
                serverType = "T";
            } else if (server != null && server.getGameServerType() == 3) {
                serverType = "TS";
            }else if (server != null && server.getGameServerType() == 4) {
                serverType = "TG";
            }
            if(!StringUtils.isEmpty(server.getTag())){
                serverType =serverType+"["+server.getTag()+"]";
            }
            map.put("server_type", serverType);
            map.put("open_date", new SimpleDateFormat("yy/MM/dd").format(new Date((Long) serverMap.get("time_stamp"))));
            map.put("days", String.valueOf((currentDate.getTime() - (Long) serverMap.get("time_stamp")) / (24 * 3600 * 1000) + 1));
            tableData.add(map);
            tableDataMap.put(serverId, map);
        }

        Map conditions = new HashMap();
        conditions.put("@@cdate;", new SimpleDateFormat("yyyy-MM-dd").format(currentDate.getTime() - (24 * 3600 * 1000)));
        QueryData data = CustomQueryService.instance.queryData(report_table3_server_history_query_id, "", conditions);
        for (int i = 0; i < data.dataSet.size(); i++) {
            int serverId = Integer.parseInt((String) data.getvalue(i, "server_id"));
            if (tableDataMap.containsKey(serverId)) {
                tableDataMap.get(serverId).put("users", (String) data.getvalue(i, "users"));
                tableDataMap.get(serverId).put("pay_user", (String) data.getvalue(i, "pay_user"));
                tableDataMap.get(serverId).put("pay_amount", parseDoubleValue((String) data.getvalue(i, "pay_amount")));
                tableDataMap.get(serverId).put("arpu", new BigDecimal((String) data.getvalue(i, "arpu", "0.00")).setScale(2, BigDecimal.ROUND_HALF_EVEN).toString());
                try {
                    tableDataMap.get(serverId).put("arppu", new BigDecimal((String) data.getvalue(i, "arppu", "0.00")).setScale(2, BigDecimal.ROUND_HALF_EVEN).toString());
                } catch (Exception e) {
                    LoggerService.logError("parse number value error, value={}", new Object[] { data.getvalue(i, "arppu", "0.00") });
                    tableDataMap.get(serverId).put("arppu", "0.00");

                }
                totalUsers = totalUsers + Integer.parseInt((String) data.getvalue(i, "users"));
                totalPayUsers += Integer.parseInt((String) data.getvalue(i, "pay_user"));
                totalPayAmount += Double.parseDouble((String) data.getvalue(i, "pay_amount"));
                totalArpu += Double.parseDouble((String) data.getvalue(i, "arpu", "0.0"));
                totalArrpu += Double.parseDouble((String) data.getvalue(i, "arppu", "0.0"));
            }
        }

        conditions = new HashMap();
        conditions.put("@@cdate;", new SimpleDateFormat("yyyy-MM-dd").format(currentDate.getTime() - (24 * 3600 * 1000)));
        data = CustomQueryService.instance.queryData(report_table3_server_today_query_id, serverIds, conditions);
        for (int i = 0; i < data.dataSet.size(); i++) {
            int serverId = Integer.parseInt((String) data.getvalue(i, "server_id"));
            if (tableDataMap.containsKey(serverId)) {
                tableDataMap.get(serverId).put("dau", (String) data.getvalue(i, "dau"));
                tableDataMap.get(serverId).put("amount", parseDoubleValue((String) data.getvalue(i, "amount")));

                tableDataMap.get(serverId).put("day_arpu", getBigDecimal((String) data.getvalue(i, "arpu", "0.00")).setScale(2, BigDecimal.ROUND_HALF_EVEN).toString());
                tableDataMap.get(serverId).put("pay_rate", getBigDecimal((String) data.getvalue(i, "pay_rate", "0.00")).setScale(2, BigDecimal.ROUND_HALF_EVEN).toString());
                totalDayUsers = totalDayUsers + Integer.parseInt((String) data.getvalue(i, "users"));

                totalDayDau += Integer.parseInt((String) data.getvalue(i, "dau"));
                totalDayPayUsers += Integer.parseInt((String) data.getvalue(i, "pay_user"));
                totalDayAmount += Double.parseDouble((String) data.getvalue(i, "amount"));
                totalDayArpu += getBigDecimal(data.getvalue(i, "arpu")).doubleValue();
                totalPayRate += getBigDecimal(data.getvalue(i, "pay_rate")).doubleValue();
            }
        }
        Map totalMap = new HashMap();
        totalMap.put("users", String.valueOf(totalUsers));
        totalMap.put("pay_user", String.valueOf(totalPayUsers));
        totalMap.put("pay_amount", parseDoubleValue(new BigDecimal(String.valueOf(totalPayAmount)).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
        totalMap.put("arpu", totalUsers == 0 ? "0.00" : new BigDecimal(totalPayAmount).divide(new BigDecimal(totalUsers), 2, BigDecimal.ROUND_HALF_EVEN).toString());
        totalMap.put("arppu", totalPayUsers == 0 ? "0.00" : new BigDecimal(totalPayAmount).divide(new BigDecimal(totalPayUsers), 2, BigDecimal.ROUND_HALF_EVEN).toString());
        totalMap.put("dau", String.valueOf(totalDayDau));
        totalMap.put("day_pay_user", String.valueOf(totalDayPayUsers));
        totalMap.put("day_new_user", String.valueOf(totalDayUsers));
        totalMap.put("amount", parseDoubleValue(new BigDecimal(totalDayAmount).setScale(2, BigDecimal.ROUND_HALF_EVEN).toString()));
        totalMap.put("day_arpu", totalDayDau == 0 ? "0.00" : new BigDecimal(totalDayAmount).divide(new BigDecimal(totalDayDau), 2, BigDecimal.ROUND_HALF_EVEN).toString());
        totalMap.put("pay_rate",totalDayDau==0|| tableData.size() == 0 ? "0.00" : new BigDecimal(totalDayPayUsers).divide(new BigDecimal(totalDayDau), 4, BigDecimal.ROUND_HALF_EVEN).multiply(new BigDecimal(100))
                .setScale(2, BigDecimal.ROUND_HALF_EVEN).toString());

        Map result = new HashMap();
        result.put("serverList", tableData);
        result.put("total", totalMap);
        return result;

    }

    private BigDecimal getBigDecimal(Object obj) {
        if (obj == null) {
            return new BigDecimal(0);
        } else if (obj instanceof String && StringUtils.isEmpty((String) obj)) {
            return new BigDecimal("0");
        }
        return new BigDecimal(obj.toString());
    }

    /**
     * table4 汇总
     * **/

    public Map getTable4Summary(Date currentDate) throws Exception {
        Calendar calendar = Calendar.getInstance();
        Map<String, Map> resultMap = new HashMap<String, Map>();

        Map conditions = new HashMap();
        int[] days = new int[] { 0, 2, 3, 7, 15, 30, 60, 90, 120, 180, 360 };
        for (int i = 0; i < days.length; i++) {
            conditions.clear();
            calendar.setTime(currentDate);
            int day = days[i];
            calendar.add(Calendar.DATE, -day);
            SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
            conditions.put("@@cdate;", format1.format(calendar.getTime()));
            QueryData data = CustomQueryService.instance.queryData(report_table4_payuserchange_query_id, "", conditions);
            if (day == 0) day = 1;
            if (data != null && data.size() > 0) {
                for (int row = 0; row < data.size(); row++) {
                    String os = data.getvalue(row, "os", "");
                    setSubMapValue(resultMap, os, "dpc_d" + day, data.getvalue(row, "d" + day));
                }
            }
            data = CustomQueryService.instance.queryData(report_table4_payuserchange_total_query_id, "", conditions);
            if (data != null && data.size() > 0) {
                setSubMapValue(resultMap, "total", "dpc_d" + day, data.getvalue(0, "d" + day));
            }
        }

        days = new int[] { 2, 3, 7, 15, 30, 60, 90, 120, 180, 360 };
        for (int i = 0; i < days.length; i++) {
            conditions.clear();
            calendar.setTime(currentDate);
            int day = days[i];
            calendar.add(Calendar.DATE, -day);
            SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
            conditions.put("@@cdate;", format1.format(calendar.getTime()));
            QueryData data = CustomQueryService.instance.queryData(report_table4_daily_payuserretention_query_id, "", conditions);

            if (data != null && data.size() > 0) {
                for (int row = 0; row < data.size(); row++) {
                    String os = data.getvalue(row, "os", "");
                    setSubMapValue(resultMap, os, "dpt_d" + day, data.getvalue(row, "d" + day));
                }

            }

            data = CustomQueryService.instance.queryData(report_table4_daily_payuserretention_total_query_id, "", conditions);

            if (data != null && data.size() > 0) {
                setSubMapValue(resultMap, "total", "dpt_d" + day, data.getvalue(0, "d" + day));
            }
        }

        days = new int[] { 2, 3, 7, 15, 30, 60, 90, 120, 180, 360 };
        for (int i = 0; i < days.length; i++) {
            conditions.clear();
            calendar.setTime(currentDate);
            int day = days[i];
            calendar.add(Calendar.DATE, -day);
            SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
            conditions.put("@@cdate;", format1.format(calendar.getTime()));
            QueryData data = CustomQueryService.instance.queryData(report_table4_daily_retention_query_id, "", conditions);

            if (data != null && data.size() > 0) {
                for (int row = 0; row < data.size(); row++) {
                    String os = data.getvalue(row, "os", "");
                    setSubMapValue(resultMap, os, "dr_d" + day, data.getvalue(row, "d" + day));
                }

            }

            data = CustomQueryService.instance.queryData(report_table4_daily_retention_total_query_id, "", conditions);

            if (data != null && data.size() > 0) {
                setSubMapValue(resultMap, "total", "dr_d" + day, data.getvalue(0, "d" + day));
            }
        }

        days = new int[] { 2, 3, 7, 15, 30, 60, 90, 120, 180, 360 };
        for (int i = 0; i < days.length; i++) {
            conditions.clear();
            calendar.setTime(currentDate);
            int day = days[i];
            calendar.add(Calendar.DATE, -day);
            SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
            conditions.put("@@cdate;", format1.format(calendar.getTime()));
            QueryData data = CustomQueryService.instance.queryData(report_table4_daily_ltv_query_id, "", conditions);

            if (data != null && data.size() > 0) {
                for (int row = 0; row < data.size(); row++) {
                    String os = data.getvalue(row, "os", "");
                    setSubMapValue(resultMap, os, "dl_d" + day, data.getvalue(row, "d" + day));
                }

            }

            data = CustomQueryService.instance.queryData(report_table4_daily_ltv_total_query_id, "", conditions);

            if (data != null && data.size() > 0) {
                setSubMapValue(resultMap, "total", "dl_d" + day, data.getvalue(0, "d" + day));

            }
        }
        System.out.println(JsonUtils.toString(resultMap));
        return resultMap;
    }

    private void setSubMapValue(Map<String, Map> map, String parentKey, String key, String value) {
        if (map.containsKey(parentKey)) {
            map.get(parentKey).put(key, value);
        } else {
            Map subMap = new HashMap();
            subMap.put(key, value);
            map.put(parentKey, subMap);

        }
    }

    // / table5
    public Map getDauPayment(Date currentDate) throws Exception {
        List<Map> serverList = ActivityService.instance.getServerOpenTimeList(working_root_id);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentDate);
        Map conditions = new HashMap();
        String dateParam = "";
        for (int i = 0; i < 7; i++) {
            calendar.add(Calendar.DATE, -1);
            if (dateParam.length() > 0) {
                dateParam = dateParam + ",";
            }
            dateParam = dateParam + "'" + new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime()) + "'";
        }
        int minServerId = 0;
        int maxServerId = 0;
        int lastServerId = 0;
        for (Map server : serverList) {
            int serverId = (Integer) server.get("server_id");
            if (minServerId == 0 || minServerId > serverId) {
                minServerId = serverId;
            }
            if (maxServerId == 0 || maxServerId < serverId) {
                lastServerId = maxServerId;
                maxServerId = serverId;
            }

        }
        // 全部 次新服S128 最新服S129 全部 次新服S128 最新服S129
        List<Map> tableData = new ArrayList<Map>();
        Map<String, Map> tableDataMap = new HashMap<String, Map>();

        conditions.put("@@date_list;", dateParam);
        conditions.put("@@startId;", String.valueOf(minServerId));
        conditions.put("@@endId;", String.valueOf(maxServerId));

        QueryData data = CustomQueryService.instance.queryData(report_table5_os_dau_query_id, "", conditions);
        for (int i = 0; i < data.dataSet.size(); i++) {
            String key = (String) data.getvalue(i, "os") + (String) data.getvalue(i, "stat_date");
            Map map = new HashMap();
            map.put("os", (String) data.getvalue(i, "os"));
            map.put("stat_date", (String) data.getvalue(i, "stat_date"));
            map.put("dau", (String) data.getvalue(i, "dau"));
            map.put("amount", parseDoubleValue((String) data.getvalue(i, "amount")));
            tableData.add(map);
            tableDataMap.put(key, map);
        }

        conditions.clear();
        conditions.put("@@date_list;", dateParam);
        conditions.put("@@startId;", String.valueOf(lastServerId));
        conditions.put("@@endId;", String.valueOf(lastServerId));
        data = CustomQueryService.instance.queryData(report_table5_os_dau_query_id, "", conditions);
        for (int i = 0; i < data.dataSet.size(); i++) {
            String key = (String) data.getvalue(i, "os") + (String) data.getvalue(i, "stat_date");
            if (tableDataMap.containsKey(key)) {
                tableDataMap.get(key).put("last2_dau", (String) data.getvalue(i, "dau"));
                tableDataMap.get(key).put("last2_amount", parseDoubleValue((String) data.getvalue(i, "amount")));
            }
        }

        conditions.clear();
        conditions.put("@@date_list;", dateParam);
        conditions.put("@@startId;", String.valueOf(maxServerId));
        conditions.put("@@endId;", String.valueOf(maxServerId));
        data = CustomQueryService.instance.queryData(report_table5_os_dau_query_id, "", conditions);
        for (int i = 0; i < data.dataSet.size(); i++) {
            String key = (String) data.getvalue(i, "os") + (String) data.getvalue(i, "stat_date");
            if (tableDataMap.containsKey(key)) {
                tableDataMap.get(key).put("last1_dau", (String) data.getvalue(i, "dau"));
                tableDataMap.get(key).put("last1_amount", parseDoubleValue((String) data.getvalue(i, "amount")));
            }
        }

        Map resultData = new HashMap();
        resultData.put("tableData", tableData);
        resultData.put("lastServer", maxServerId);
        resultData.put("last2Server", lastServerId);
        return resultData;
    }

    /**
     * 留存率 table6 总留存
     * **/
    private List<Map> getUserbackTotalData(Date currentDate) throws Exception {
        List<Map> serverList = ActivityService.instance.getServerOpenTimeList(working_root_id);
        List<Map> newServerList = ActivityService.instance.getServerOpenTimeList(working_root_id);
        //SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat format2 = new SimpleDateFormat("yyyyMMdd");
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentDate);

        calendar.add(Calendar.DATE, -2);
        int lastDay = Integer.parseInt(format2.format(calendar.getTime()));
        for (int i = 0; i < serverList.size(); i++) {
            long openTime = (Long) serverList.get(i).get("time_stamp");
            if (Integer.parseInt(format2.format(new Date(openTime))) <= lastDay) {
                newServerList.add(serverList.get(i));
            }

        }

        int minServerId = 0;
        int maxServerId = 0;
        long minServerOpenTime = 0;
        for (int i = 0; i < newServerList.size(); i++) {
            int serverId = (Integer) newServerList.get(i).get("server_id");
            if (minServerId == 0 || minServerId > serverId) {
                minServerId = serverId;
                minServerOpenTime = (Long) newServerList.get(i).get("time_stamp");
            }
            if (maxServerId == 0 || maxServerId < serverId) {
                maxServerId = serverId;
            }
        }
        return getUserbackData(currentDate, minServerId, maxServerId, new Date(minServerOpenTime));

    }

    /**
     * 留存率 table6 次新服
     * **/
    private List<Map> getUserbackLast2Data(Date currentDate) throws Exception {
        List<Map> serverList = ActivityService.instance.getServerOpenTimeList(working_root_id);
        List<Map> newServerList = new ArrayList();
        SimpleDateFormat format2 = new SimpleDateFormat("yyyyMMdd");
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentDate);

        calendar.add(Calendar.DATE, -2);
        int lastDay = Integer.parseInt(format2.format(calendar.getTime()));
        for (int i = 0; i < serverList.size(); i++) {
            long openTime = (Long) serverList.get(i).get("time_stamp");
            if (Integer.parseInt(format2.format(new Date(openTime))) <= lastDay) {
                newServerList.add(serverList.get(i));
            }

        }

        Map last2Server = null;
        Map lastServer = null;

        for (int i = 0; i < newServerList.size(); i++) {
            long openTime = (Long) newServerList.get(i).get("time_stamp");
            if (lastServer == null || (Long) lastServer.get("time_stamp") < openTime) {
                last2Server = lastServer;
                lastServer = newServerList.get(i);
            }
        }

        if (last2Server == null) {
            return new ArrayList<Map>();
        }
        Date lastTime = new Date((Long) last2Server.get("time_stamp"));
        int last2ServerId = (Integer) last2Server.get("server_id");

        return getUserbackData(currentDate, last2ServerId, last2ServerId, lastTime);

    }

    /**
     * 留存率 table6 最信服
     * **/
    private List<Map> getUserbackLast1Data(Date currentDate) throws Exception {
        List<Map> serverList = ActivityService.instance.getServerOpenTimeList(working_root_id);
        List<Map> newServerList = new ArrayList();
        //SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat format2 = new SimpleDateFormat("yyyyMMdd");
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentDate);

        calendar.add(Calendar.DATE, -2);
        int lastDay = Integer.parseInt(format2.format(calendar.getTime()));
        for (int i = 0; i < serverList.size(); i++) {
            long openTime = (Long) serverList.get(i).get("time_stamp");
            if (Integer.parseInt(format2.format(new Date(openTime))) <= lastDay) {
                newServerList.add(serverList.get(i));
            }

        }

        int minServerId = 0;
        int maxServerId = 0;
        long maxServerOpenTime = 0;
        for (int i = 0; i < newServerList.size(); i++) {
            int serverId = (Integer) newServerList.get(i).get("server_id");
            if (minServerId == 0 || minServerId > serverId) {
                minServerId = serverId;

            }
            if (maxServerId == 0 || maxServerId < serverId) {
                maxServerId = serverId;
                maxServerOpenTime = (Long) newServerList.get(i).get("time_stamp");
            }
        }
        return getUserbackData(currentDate, maxServerId, maxServerId, new Date(maxServerOpenTime));

    }

    /**
     * 留存率 table6 数据查询
     * **/
    private List<Map> getUserbackData(Date currentDate, int minServerId, int maxServerId, Date lastTime) throws Exception {
        SimpleDateFormat format2 = new SimpleDateFormat("yyyyMMdd");
        SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentDate);
        List<String> dates = new ArrayList<String>();
        calendar.add(Calendar.DATE, -360);
        if (Integer.parseInt(format2.format(lastTime)) <= Integer.parseInt(format2.format(calendar.getTime()))) {
            dates.add(format1.format(calendar.getTime()));
        }

        calendar.setTime(currentDate);
        calendar.add(Calendar.DATE, -180);
        if (Integer.parseInt(format2.format(lastTime)) <= Integer.parseInt(format2.format(calendar.getTime()))) {
            dates.add(format1.format(calendar.getTime()));
        }

        calendar.setTime(currentDate);
        calendar.add(Calendar.DATE, -120);
        if (Integer.parseInt(format2.format(lastTime)) <= Integer.parseInt(format2.format(calendar.getTime()))) {
            dates.add(format1.format(calendar.getTime()));
        }

        calendar.setTime(currentDate);
        calendar.add(Calendar.DATE, -60);
        if (Integer.parseInt(format2.format(lastTime)) <= Integer.parseInt(format2.format(calendar.getTime()))) {
            dates.add(format1.format(calendar.getTime()));
        }

        calendar.setTime(currentDate);
        calendar.add(Calendar.DATE, -30);
        if (Integer.parseInt(format2.format(lastTime)) <= Integer.parseInt(format2.format(calendar.getTime()))) {
            dates.add(format1.format(calendar.getTime()));
        }

        calendar.setTime(currentDate);
        calendar.add(Calendar.DATE, -15);
        if (Integer.parseInt(format2.format(lastTime)) <= Integer.parseInt(format2.format(calendar.getTime()))) {
            dates.add(format1.format(calendar.getTime()));
        }

        calendar.setTime(currentDate);
        calendar.add(Calendar.DATE, -7);
        if (Integer.parseInt(format2.format(lastTime)) <= Integer.parseInt(format2.format(calendar.getTime()))) {
            dates.add(format1.format(calendar.getTime()));
        }

        calendar.setTime(currentDate);
        calendar.add(Calendar.DATE, -3);
        if (Integer.parseInt(format2.format(lastTime)) <= Integer.parseInt(format2.format(calendar.getTime()))) {
            dates.add(format1.format(calendar.getTime()));
        }

        calendar.setTime(currentDate);
        calendar.add(Calendar.DATE, -2);
        if (Integer.parseInt(format2.format(lastTime)) <= Integer.parseInt(format2.format(calendar.getTime()))) {
            dates.add(format1.format(calendar.getTime()));
        }

        String dateStr = "";
        for (String dateC : dates) {
            if (dateStr.length() > 0) {
                dateStr = dateStr + ",";

            }
            dateStr = dateStr + "'" + dateC + "'";

        }

        List<Map> tableData = new ArrayList<Map>();

        Map conditions = new HashMap();
        conditions.put("@@date_list;", dateStr);
        conditions.put("@@startId;", String.valueOf(minServerId));
        conditions.put("@@endId;", String.valueOf(maxServerId));

        QueryData data = CustomQueryService.instance.queryData(report_table6_os_retained_query_id, "", conditions);
        for (int i = 0; i < data.dataSet.size(); i++) {
            String os = (String) data.getvalue(i, "os");
            if (StringUtils.equals(os, "0")) {
                continue;
            }
            //String key = os + (String) data.getvalue(i, "stat_date");
            Map map = new HashMap();

            map.put("os", os);
            map.put("stat_date", (String) data.getvalue(i, "stat_date"));
            int dnu = Integer.parseInt((String) data.getvalue(i, "dnu", "0"));
            double d2 = dnu == 0 ? 0 : new BigDecimal((String) data.getvalue(i, "d2", "0")).multiply(new BigDecimal(100)).divide(new BigDecimal(dnu), 2, BigDecimal.ROUND_HALF_EVEN).doubleValue();
            double d3 = dnu == 0 ? 0 : new BigDecimal((String) data.getvalue(i, "d3", "0")).multiply(new BigDecimal(100)).divide(new BigDecimal(dnu), 2, BigDecimal.ROUND_HALF_EVEN).doubleValue();
            double d7 = dnu == 0 ? 0 : new BigDecimal((String) data.getvalue(i, "d7", "0")).multiply(new BigDecimal(100)).divide(new BigDecimal(dnu), 2, BigDecimal.ROUND_HALF_EVEN).doubleValue();
            double d15 = dnu == 0 ? 0 : new BigDecimal((String) data.getvalue(i, "d15", "0")).multiply(new BigDecimal(100)).divide(new BigDecimal(dnu), 2, BigDecimal.ROUND_HALF_EVEN).doubleValue();
            double d30 = dnu == 0 ? 0 : new BigDecimal((String) data.getvalue(i, "d30", "0")).multiply(new BigDecimal(100)).divide(new BigDecimal(dnu), 2, BigDecimal.ROUND_HALF_EVEN).doubleValue();
            double d60 = dnu == 0 ? 0 : new BigDecimal((String) data.getvalue(i, "d60", "0")).multiply(new BigDecimal(100)).divide(new BigDecimal(dnu), 2, BigDecimal.ROUND_HALF_EVEN).doubleValue();
            double d90 = dnu == 0 ? 0 : new BigDecimal((String) data.getvalue(i, "d90", "0")).multiply(new BigDecimal(100)).divide(new BigDecimal(dnu), 2, BigDecimal.ROUND_HALF_EVEN).doubleValue();
            double d120 = dnu == 0 ? 0 : new BigDecimal((String) data.getvalue(i, "d120", "0")).multiply(new BigDecimal(100)).divide(new BigDecimal(dnu), 2, BigDecimal.ROUND_HALF_EVEN).doubleValue();
            double d180 = dnu == 0 ? 0 : new BigDecimal((String) data.getvalue(i, "d180", "0")).multiply(new BigDecimal(100)).divide(new BigDecimal(dnu), 2, BigDecimal.ROUND_HALF_EVEN).doubleValue();
            double d360 = dnu == 0 ? 0 : new BigDecimal((String) data.getvalue(i, "d360", "0")).multiply(new BigDecimal(100)).divide(new BigDecimal(dnu), 2, BigDecimal.ROUND_HALF_EVEN).doubleValue();

            map.put("dnu", (String) data.getvalue(i, "dnu"));
            map.put("d2", d2 == 0 ? "" : String.valueOf(d2));
            map.put("d3", d3 == 0 ? "" : String.valueOf(d3));
            map.put("d7", d7 == 0 ? "" : String.valueOf(d7));
            map.put("d15", d15 == 0 ? "" : String.valueOf(d15));
            map.put("d30", d30 == 0 ? "" : String.valueOf(d30));
            map.put("d60", d60 == 0 ? "" : String.valueOf(d60));
            map.put("d90", d90 == 0 ? "" : String.valueOf(d90));
            map.put("d120", d120 == 0 ? "" : String.valueOf(d120));
            map.put("d180", d180 == 0 ? "" : String.valueOf(d180));
            map.put("d360", d360 == 0 ? "" : String.valueOf(d360));
            tableData.add(map);
        }
        return tableData;
    }

    /**
     * 留存率 table6 总数据
     * **/
    public Map getUserbackTable(Date currentDate) throws Exception {
        List<Map> serverList = ActivityService.instance.getServerOpenTimeList(working_root_id);
        List<Map> newServerList = new ArrayList();
        SimpleDateFormat format2 = new SimpleDateFormat("yyyyMMdd");
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentDate);

        calendar.add(Calendar.DATE, -2);
        int lastDay = Integer.parseInt(format2.format(calendar.getTime()));
        for (int i = 0; i < serverList.size(); i++) {
            long openTime = (Long) serverList.get(i).get("time_stamp");
            if (Integer.parseInt(format2.format(new Date(openTime))) <= lastDay) {
                newServerList.add(serverList.get(i));
            }

        }

        Map last2Server = null;
        Map lastServer = null;

        for (int i = 0; i < newServerList.size(); i++) {
            long openTime = (Long) newServerList.get(i).get("time_stamp");
            if (lastServer == null || (Long) lastServer.get("time_stamp") < openTime) {
                last2Server = lastServer;
                lastServer = newServerList.get(i);
            }
        }

        Map<String, Map> tableDataMap = new HashMap<String, Map>();
        List<Map> tableData = getUserbackTotalData(currentDate);
        for (Map map : tableData) {
            tableDataMap.put((String) map.get("os") + (String) map.get("stat_date"), map);
        }

        List<Map> tableData2 = getUserbackLast2Data(currentDate);
        for (Map map : tableData2) {
            String key = (String) map.get("os") + (String) map.get("stat_date");
            if (tableDataMap.containsKey(key)) {
                Map subMap = tableDataMap.get(key);
                subMap.put("s2dnu", map.get("dnu"));
                subMap.put("s2d2", map.get("d2"));
                subMap.put("s2d3", map.get("d3"));
                subMap.put("s2d7", map.get("d7"));
                subMap.put("s2d15", map.get("d15"));
                subMap.put("s2d30", map.get("d30"));
                subMap.put("s2d60", map.get("d60"));
                subMap.put("s2d90", map.get("d90"));
                subMap.put("s2d120", map.get("d120"));
                subMap.put("s2d180", map.get("d180"));
                subMap.put("s2d360", map.get("d360"));
            }
        }
        List<Map> tableData3 = getUserbackLast1Data(currentDate);
        for (Map map : tableData3) {
            String key = (String) map.get("os") + (String) map.get("stat_date");
            if (tableDataMap.containsKey(key)) {
                Map subMap = tableDataMap.get(key);
                subMap.put("s1dnu", map.get("dnu"));
                subMap.put("s1d2", map.get("d2"));
                subMap.put("s1d3", map.get("d3"));
                subMap.put("s1d7", map.get("d7"));
                subMap.put("s1d15", map.get("d15"));
                subMap.put("s1d30", map.get("d30"));
                subMap.put("s1d60", map.get("d60"));
                subMap.put("s1d90", map.get("d90"));
                subMap.put("s1d120", map.get("d120"));
                subMap.put("s1d180", map.get("d180"));
                subMap.put("s1d360", map.get("d360"));
            }
        }

        Map result = new HashMap();
        result.put("tableData", tableData);
        result.put("last1Server", lastServer != null ? lastServer.get("server_id") : "");
        result.put("last2Server", last2Server != null ? last2Server.get("server_id") : "");
        return result;

    }

    /**
     * 【生命周期平均价值】 table7 子项
     * **/
    private QueryData getTable7LifeCycleAverageData(Date currentDate, int day) throws Exception {
        List<Map> serverList = ActivityService.instance.getServerOpenTimeList(working_root_id);
        int minServerId = 0;
        int maxServerId = 0;
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat format1 = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat format2 = new SimpleDateFormat("yyyyMMdd");

        calendar.setTime(currentDate);
        calendar.add(Calendar.DATE, -day);

        for (int i = 0; i < serverList.size(); i++) {
            long openTime = (Long) serverList.get(i).get("time_stamp");
            int serverId = (Integer) serverList.get(i).get("server_id");
            if (Integer.parseInt(format2.format(new Date(openTime))) <= Integer.parseInt(format2.format(calendar.getTime()))) {
                if (minServerId == 0 || serverId < minServerId) {
                    minServerId = serverId;
                }
                if (maxServerId == 0 || serverId > maxServerId) {
                    maxServerId = serverId;
                }
            }

        }

        Map conditions = new HashMap();
        conditions.put("@@datec;", format1.format(calendar.getTime()));
        conditions.put("@@endId;", String.valueOf(maxServerId));
        conditions.put("@@startId;", String.valueOf(0));
        conditions.put("@@day;", String.valueOf(day));

        QueryData data = CustomQueryService.instance.queryData(report_table7_stat_query_id, "", conditions);
        return data;
    }

    /**
     * 【生命周期平均价值】 table7
     * **/
    public Map getTable7LifeCycleAverageData(Date currentDate) throws Exception {
        Map tableData = new HashMap();
        int[] days = new int[] { 7, 15, 30, 60, 90, 120 };
        for (int day : days) {
            QueryData data = getTable7LifeCycleAverageData(currentDate, day);
            if (data.getDataSet() != null && data.getDataSet().size() > 0) {
                tableData.put("dnu" + day, (String) data.getvalue(0, "dnu"));
                tableData.put("pay" + day, parseDoubleValue((String) data.getvalue(0, "pay")));
                tableData.put("rate" + day, new BigDecimal((String) data.getvalue(0, "rate")).setScale(2, BigDecimal.ROUND_HALF_EVEN).toString());
            }
        }
        return tableData;
    }

    public void createReport(Date currentDate) throws Exception {
        LoggerService.debug("create report start report1...");
        TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
        LoggerService.debug("create report  report1 start");
        Map pageData = new HashMap();
        Map totalValues = this.getTotalStatDate(currentDate);
        pageData.putAll( totalValues);
        LoggerService.debug("create report  report1 table1 finished=总汇");
        // 【全服每日统计】付费单位：美元
        List<Map<String, String>> allserverSummary = this.getAllServerSummary(currentDate, true);
        pageData.put("allserverSummary", allserverSummary);
        LoggerService.debug("create report  report1 table2 finished=全服每日统计");
        // 【全服每日统计】付费单位：美元
        List<Map<String, String>> allserverSummaryTaiqi = this.getAllServerSummary(currentDate, false);
        pageData.put("allserverSummary_taiqi", allserverSummaryTaiqi);
        LoggerService.debug("create report  report1 table2 finished=全服每日统计泰奇");
        // ----------------------------------------------------------------
        // 历史回收数据/当日数据
        Map historyTableData = this.getHistoryTableData(currentDate);
        pageData.put("historyData", historyTableData);
        LoggerService.debug("create report  report1 table3 finished=历史回收数据/当日数据");
        // 汇总表
        Map table4SummaryData = this.getTable4Summary(currentDate);
        pageData.put("t4", table4SummaryData);
        LoggerService.debug("create report  report1 table4 finished=汇总表");
        // DAU\付费,table5
        Map table5Data = getDauPayment(currentDate);
        pageData.put("dauAndPayData", table5Data);
        LoggerService.debug("create report  report1 table5 finished=DAU/付费");
        // 留存率,table6
        Map userbackDate = getUserbackTable(currentDate);
        pageData.put("userback", userbackDate);
        LoggerService.debug("create report  report1 table6 finished=留存率");
        // 【生命周期平均价值】,table7
        Map lifeCycle = getTable7LifeCycleAverageData(currentDate);
        pageData.put("lifeCycle", lifeCycle);
        LoggerService.debug("create report  report1 table7 finished=生命周期平均价值");
        String html = templateWrapper.transform("report_stat.html", pageData);
        if (html == null) {
            throw new Exception("report stat error,trans html is null");
        }
        sentReportMail(new String[] { "liuhaiming@camel4u.com", "lijingjing@camel4u.com", "sunbeibei@camel4u.com", "wangshiyuan@camel4u.com", "jiahao@camel4u.com","yangjing@camel4u.com","shangjiashuo@camel4u.com"}, html);
    }

    /*********************************************************************************************************************
     *** 
     *** 报表2
     *** 
     *** 
     ************************************************************************************************************************/
    /**
     * 不带抄送
     * */
    public void sentReportMail(String[] targetMail, String content) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "【War and Order】：" + week + " 数据汇总";
        LoggerService.debug(" send report title"+ "        "+content);
        for (String email : targetMail) {
            LoggerService.debug("report  report1 send mail to " + email);
            UcloudMailSender.getInstance().send(email, title, content);
        }

    }
    /**
     * 带抄送
     * */
    public void sentReportMail(List<String> recipients,List<String> cc, String content) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "【AGE of Z】：" + week + " 数据汇总";
        sentReportMail(recipients,cc,content,title);
    }
    /**
     * @param recipients    收件人
     * @param cc            抄送人
     * @param content       邮件内容
     * @param title         邮件标题
     * */
    public void sentReportMail(String[] recipients,String[] cc, String content,String title){
        sentReportMail(new ArrayList<String>(Arrays.asList(recipients)),new ArrayList<String>(Arrays.asList(cc)),content,title);
    }
    
    public void sentReportMail(List<String> recipients,List<String> cc, String content,String title) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        LoggerService.debug(" send report title"+ "\t"+content);
        UcloudMailSender.getInstance().send(recipients,cc,title+"\t"+week,content);
    }
    
    
    public static String parseDoubleValue(Object doubleValue) {
        if (doubleValue == null) {
            return null;
        }
        if (StringUtils.isEmpty(doubleValue.toString())) {
            return null;
        }
        try {
            Double.valueOf(doubleValue.toString());
        } catch (Exception e) {
            LoggerService.logError("report parse double value error", e);
            return "0.00";
        }
        DecimalFormat df = new DecimalFormat("#,###.##");
        return df.format(Double.valueOf(doubleValue.toString()));
    }
    
    public String createReportHtml(Date currentDate) throws Exception {
        LoggerService.debug("create report start report1...");
        if(html3!=null){return html3;}
        TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
        Map pageData =createReportData(currentDate);
        String html = templateWrapper.transform("report_stat.html", pageData);
        html3=html;
        if (html == null) {
            throw new Exception("report stat error,trans html is null");
        }
        return html;
    }
    public String createReportHtml_new(Date currentDate) throws Exception {
        LoggerService.debug("start report=5 。。。。。。。。。。");
        String html =null;
        if(html3==null){
            html =createReportHtml(currentDate);
        }else{
            html = html3;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        UcloudMailSender.getInstance().sendMail(
                new ArrayList<String>(Arrays.asList(new String[]{"yilv@camel4u.com","yezhen@camel4u.com"})), 
                new ArrayList<String>(Arrays.asList(new String[]{"sunbeibei@camel4u.com","kai@camel4u.com","jason@camel4u.com","haibow@camel4u.com","shaxue@camel4u.com","wangfengjuan@camel4u.com","wangwenkai@camel4u.com","zhaoxingsheng@camel4u.com","wenquan@camel4u.com","lijingjing@camel4u.com","jiahao@camel4u.com","baochaofan@camel4u.com","shangjiashuo@camel4u.com"})), 
                "【AGE of Z】"+week+"数据汇总", html, "http");
        return html;
    }
    
    public void sentReportMail(String[] targetMail, String content,String title) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        if(title==null){
            title = "【War and Order】：" + week + " 数据汇总";
        }else{
            title=week+"   "+title;
        }
        LoggerService.debug(" send report title"+ "        "+content);
        for (String email : targetMail) {
            LoggerService.debug("report  report1 send mail to " + email);
            UcloudMailSender.getInstance().send(email, title, content);
        }
    }
    /**
     * 获取服务器信息
     * */
    public List<Map> getServerList(){
        List<Map> serverList=null;
        try {
            serverList= ActivityService.instance.getServerOpenTimeList(working_root_id);
        } catch (Exception e) {
            LoggerService.logError("get server list failed", e);
        }
        return serverList;
    }
    
    public Map createReportData(Date currentDate) throws Exception {
        LoggerService.info("query history,retain, summary were starting.....");
        Map pageData = new HashMap();
        Map totalValues = this.getTotalStatDate(currentDate);
        pageData.putAll( totalValues);
        LoggerService.debug("create report  report1 table1 finished=总汇");
        // 【全服每日统计】付费单位：美元
        List<Map<String, String>> allserverSummary = this.getAllServerSummary(currentDate, true);
        pageData.put("allserverSummary", allserverSummary);
        LoggerService.debug("create report  report1 table2 finished=全服每日统计");
       // ------------------taiqi-------------------------------
        // 【全服每日统计】付费单位：美元
        List<Map<String, String>> allserverSummaryTaiqi = this.getAllServerSummary(currentDate, false);
        pageData.put("allserverSummary_taiqi", allserverSummaryTaiqi);
        LoggerService.debug("create report  report1 table2 finished=全服每日统计泰奇");
        // ----------------------------------------------------------------
        // 历史回收数据/当日数据
        Map historyTableData = this.getHistoryTableData(currentDate);
        pageData.put("historyData", historyTableData);
        LoggerService.debug("create report  report1 table3 finished=历史回收数据/当日数据");
        // 汇总表
        Map table4SummaryData = this.getTable4Summary(currentDate);
        pageData.put("t4", table4SummaryData);
        LoggerService.debug("create report  report1 table4 finished=汇总表");
        // DAU\付费,table5
        Map table5Data = getDauPayment(currentDate);
        pageData.put("dauAndPayData", table5Data);
        LoggerService.debug("create report  report1 table5 finished=DAU/付费");
        // 留存率,table6
        Map userbackDate = getUserbackTable(currentDate);
        pageData.put("userback", userbackDate);
        LoggerService.debug("create report  report1 table6 finished=留存率");
        // 【生命周期平均价值】,table7
        Map lifeCycle = getTable7LifeCycleAverageData(currentDate);
        pageData.put("lifeCycle", lifeCycle);
        LoggerService.debug("create report  report1 table7 finished=生命周期平均价值");
        return pageData;
    }
    
    
    public static void main(String[] args) {
        
    }

}
