package com.camelgames.slg.gmtools.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.amazonaws.event.DeliveryMode.Check;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.bean.ReportItem;
import com.camelgames.slg.gmtools.bean.ReportItemRunFinshed;
import com.camelgames.slg.gmtools.log.LoggerService;

import commontools.DateUtil;
import commontools.ReportCommon;

public class ReportService {
    private JdbcTemplate reportJdbc;
    public static ReportService instance = null;
    String str= DateUtil.getInstance().getlastDate("yyyy-MM-dd", TimeZone.getTimeZone("GMT+0:00"), -1);
    int allServerids = ReportCommon.getServerIdNum();
    public ReportService() {
        instance = this;
    }

    public JdbcTemplate getReportJdbc() {
        return reportJdbc;
    }

    public void setReportJdbc(JdbcTemplate reportJdbc) {
        this.reportJdbc = reportJdbc;
    }

    public void createReport(ReportItem config) {
        reportJdbc
                .update("insert report_item(`group_name`,`type`, `name`, `next_stat_time`, `interval`, `next_report_id`, `data_sql`, `pre_sql`,`table_name`,`column_name`,`data_source_type`, `interval_type`) value (?,?,?,?,?,?,?,?,?,?,?,?)",
                        new Object[] { config.group, config.statType.ordinal(), config.name, config.statTime / 1000, config.interval, config.nextReport == 0 ? null : config.nextReport,
                                config.dataSql, config.preSql, config.tableName, config.columnName, config.serverType.ordinal(), config.intervalType });
    }

    public void updateReport(ReportItem config) {
        reportJdbc
                .update("update report_item set  `group_name`=?, `type`=?, `name`=?,`next_stat_time`=?, `interval`=?, `next_report_id`=?, `data_sql`=?, `pre_sql`=?, `table_name`=?, `column_name`=?,`data_source_type`=?, `interval_type`=?  where `id`=?",
                        new Object[] { config.group, config.statType.ordinal(), config.name, config.statTime / 1000, config.interval, config.nextReport == 0 ? null : config.nextReport,
                                config.dataSql, config.preSql, config.tableName, config.columnName, config.serverType.ordinal(), config.intervalType, config.id });
    }

    public void deleteReportItem(int id) {
        reportJdbc.update("delete from report_item where id=?", new Object[] { id });
    }

    public boolean isExistName(String name) {

        Boolean ret = (Boolean) reportJdbc.query("select *  from report_item where name=?", new Object[] { name }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    return true;
                }
                return false;
            }
        });
        return ret;
    }

    public Map getFilterUsers() {
        Map ret = (Map) reportJdbc.query("select *  from sys_conf where type=?", new Object[] { "filter_user" }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    Map ret = new HashMap();
                    ret.put("id", rs.getInt("id"));
                    ret.put("type", rs.getString("type"));
                    ret.put("value", rs.getString("value"));
                    return ret;
                }
                return null;
            }
        });
        return ret;
    }

    public void updateFilterUsers(String userIds) {
        Map ret = (Map) getFilterUsers();
        if (ret == null) {
            reportJdbc.update("insert sys_conf(`type`, `value`) value (?,?)", new Object[] { "filter_user", userIds });

        } else {
            reportJdbc.update("update sys_conf set  `type`=?, `value`=? where `id`=?", new Object[] { "filter_user", userIds, ret.get("id") });

        }

    }

    public List getAllReportSqls() {

        List<Map> ret = (List<Map>) reportJdbc.query("select * from report_item", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> list = new ArrayList<Map>();
                while (rs.next()) {
                    ReportItem item = new ReportItem();
                    item.processRow(rs);
                    list.add(item.toMap());
                }
                return list;
            }
        });
        return ret;
    }
    
    public List reportUrl(){
        List<Map> reultList = CustomQueryGroupManager.instance.getReprotInfo();
        List<String> urlList = new ArrayList<String>();
        for(Map map : reultList){
            String url  = (String) map.get("api");
            urlList.add(url);
        }
        return urlList;
     }
    /**
     *检查快照是否运行运行完毕
     */
    public boolean checkReportItemRunFinshed(String reportId){
        String[] reportIds = reportId.split(",");
        List<ReportItem> allReportItems = CustomQueryGroupManager.instance.getReprotItems();
        ReportItemRunFinshed reportItemRunFinshed = new ReportItemRunFinshed();
        for(String id : reportIds){
            Boolean runByTime = checkReportByTime(Integer.parseInt(id));
            reportItemRunFinshed.getRunByTime(Integer.parseInt(id), runByTime);
        }
        Map map = reportItemRunFinshed.getRunFishedbyTime();
        boolean reportRunByTime = reportItemRunFinshed.checkAllReportsRunFinshed(map);
        
        return reportRunByTime;
        
        
    }
    
    public boolean checkReportByTime(int id){
        List<ReportItem> allReportItems = CustomQueryGroupManager.instance.getReprotItems();
        for(ReportItem reportItem : allReportItems){
            if(id == reportItem.id){
                long time = reportItem.statTime;
                long nowTime = System.currentTimeMillis();
                if(time > nowTime){
                    return true;
                }
            }
        }
        return false;
    }
    
    /**
     * 检查daily_summar 表是否跑完
     * @return
     * @throws Exception 
     */
    public boolean checkDailySummar() throws Exception{
        int dailySummerServerId = ReportService.instance.getCheckServerIds("daily_summary");
        double sumdailySummerAmount1 = 0.0;
        double sumdailySummerAmount2 = 0.1;
        if(dailySummerServerId == allServerids){
            LoggerService.debug("daily_summar 所有服都已经有数据,但是不确定是否跑完");
            for(int i = 0 ;i<5;i++){
                if (i % 2 ==0){
                    sumdailySummerAmount1 =  ReportService.instance.getSumDailySummar();
                    Thread.sleep(2000);
                }else{
                    sumdailySummerAmount2 =  ReportService.instance.getSumDailySummar();
                    Thread.sleep(2000);
                }
            }
            
            if(sumdailySummerAmount1 == sumdailySummerAmount2){
                LoggerService.debug("daily_summar 已经跑完");
                return true;
            }else{
                LoggerService.debug("daily_summar 没有跑完");
                return false;
                
            }
        }else{
            LoggerService.debug("daily_summar 只跑了部分服得数据");
            return false;
        }
    }
    
    public double getSumDailySummar(){
        double sumdailySummerAmount =  (Double) reportJdbc.query("select sum(amount) from  daily_summary  ", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                double dailySummerServerIds = 0.0;
                while (rs.next()) {
                    dailySummerServerIds = rs.getDouble("sum(amount)");
                }
                return dailySummerServerIds;
            }
        });
        return sumdailySummerAmount;
    }
    /**
     *
     * @param tableName
     * @return
     */
    public int getCheckServerIds(String tableName){
        int dailySummerServerId = (Integer) reportJdbc.query("select count(DISTINCT (server_id)) as serverIdNum from  ?  where server_id !=0 and stat_date = '?' ", 
                new Object[] {tableName,str},new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                int dailySummerServerIds = 0;
                while (rs.next()) {
                    dailySummerServerIds = rs.getInt("serverIdNum");
                }
                return dailySummerServerIds;
            }
        });
        return dailySummerServerId;
    }
    public int getCheckServerIds(String tableName,String date){
        int dailySummerServerId = (Integer) reportJdbc.query("select count(DISTINCT (server_id)) as serverIdNum from  ?  where server_id !=0 and ? = '?' ", 
                new Object[] {tableName,date,str},new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                int dailySummerServerIds = 0;
                while (rs.next()) {
                    dailySummerServerIds = rs.getInt("serverIdNum");
                }
                return dailySummerServerIds;
            }
        });
        return dailySummerServerId;
    }
    public boolean getCheckResult(int  tableServerId,String tableName){
        if(tableServerId == allServerids){
            LoggerService.debug(tableName + "所有数据已经跑完");
            return true;
            
        }else{
            LoggerService.debug(tableName+"只跑了部分服得数据");
            return false;
        }
    }
    /**
     * 检查mojo_statistics表是否跑完
     * @return
     */
    public boolean checkMojoStatistics(){
        String tableName  = "mojo_statistics";
        int mojoStatisticsServerId = ReportService.instance.getCheckServerIds(tableName);
        boolean result = ReportService.instance.getCheckResult(mojoStatisticsServerId,tableName);
        return result;
    }
    /**
     * 检查daily_ltv:
     * @return
     */
    public boolean checkDailyLtv(){
        String tableName = "daily_ltv";
        int dailyLtvServerId = ReportService.instance.getCheckServerIds(tableName,"pay_date");
        boolean result = ReportService.instance.getCheckResult(dailyLtvServerId,tableName);
        return result;
    }
    
    
}
