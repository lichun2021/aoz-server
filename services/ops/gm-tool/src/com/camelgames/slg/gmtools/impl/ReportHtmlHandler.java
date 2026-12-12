package com.camelgames.slg.gmtools.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.GiftReport;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.service.report.ActiveAndFightAutomatedMonitorService;
import com.camelgames.slg.gmtools.service.report.AozAutoReport;
import com.camelgames.slg.gmtools.service.report.AozAutoReportCn;
import com.camelgames.slg.gmtools.service.report.CostReport;
import com.camelgames.slg.gmtools.service.report.GiftReportService;
import com.camelgames.slg.gmtools.service.report.MonitorServerQualityService;
import com.camelgames.slg.gmtools.service.report.NewDAUOfDeviceStatiscsReport;
import com.camelgames.slg.gmtools.service.report.NewRetainAndSummaryService;
import com.camelgames.slg.gmtools.service.report.NewRetainAndSummaryServiceCN;
import com.camelgames.slg.gmtools.service.report.PayAutomatedMonitorService;
import com.camelgames.tools.ServerUtility;
@RPCAnnotation
public class ReportHtmlHandler {
    private static Map visitRecord=new HashMap();
    
    @RPCMethodAnnotation(name="monitorServerQuality",auth=false)
    public  Map<String, Object> monitorServerQuality() throws Exception{
        Map<String, Object>result1=new HashMap<String, Object>();
        if(visitRecord.size()>0){
            if(visitRecord.containsKey("err")){
                Exception err = (Exception)visitRecord.get("err");
                System.out.println(err.getMessage());
                visitRecord.clear();
                result1.put("status", false);
                result1.put("desc", "查询出错");
                result1.put("message", visitRecord.get("message"));
                return result1;
            }
            if(!visitRecord.containsKey("data")){
                result1.put("status", false);
                result1.put("desc", "正在查询，请等待");
                return result1;
            }
            result1.put("status", true);
            result1.put("data", visitRecord.get("data"));
            return result1;
        }
        visitRecord.put("1099", null);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try{
                    visitRecord.put("data", MonitorServerQualityService.instance.getMonitorServerQualityData());
                }catch (Exception e) {
                    visitRecord.put("err", e);
                    visitRecord.put("message", e.getMessage());
                    e.printStackTrace();
                }
           }
        }).start();
        result1.put("desc", "查询已经开始");
        return result1;
    }
    
    //服务器质量监控自动化
    @RPCMethodAnnotation(name="monitorServerQuality_new",params="id?;is_Robot?",auth=false)
    public String getMonitorServerQuality(String resourceId,String isRobot) throws Exception{
        if(isRobot!=null){
            MonitorServerQualityService.instance.getResult_auto(resourceId);return null;
        }
        return MonitorServerQualityService.instance.getResult(resourceId);
    }
    
    //清理查询结果
    @RPCMethodAnnotation(name="clearSelectResult",auth=false)
    public void clearResult(){
        visitRecord.clear();
    }
    
    //开服参考-服务器国家监控(即时)
    @RPCMethodAnnotation(name="monitorServerByCountrys",params="server_id",auth=false)
    public List<Map<String,String>> monitorServerByCountrys(int server_id) throws Exception{
        return CustomQueryService.instance.queryList(574,String.valueOf(server_id),new HashMap());
    }
    
    //获取推荐服
    @RPCMethodAnnotation(name="suggestServerByType",params="is_cn_group",auth=false)
    public Map<String, String> getSuggestServer(int is_cn_group) throws Exception{
        Map<String, String> serverMap = CustomQueryService.instance.getSuggestServerId(is_cn_group);
        return MonitorServerQualityService.instance.getServerRange(is_cn_group, Integer.valueOf(serverMap.get(Integer.toString(0))).intValue());
    }
    //获取国家分级
    @RPCMethodAnnotation(name="countryLevel",params="server_id",auth=false)
    public Map<String, Map>getCLevel(int server_id) throws Exception{
        List<Map<String,String>> data1 = CustomQueryService.instance.queryList(107,String.valueOf(server_id),new HashMap());
        return MonitorServerQualityService.instance.getCountryLevelData(data1);
    }
    
    //gs库最大连接数与当前连接数
    @RPCMethodAnnotation(name="getGap",params="type;server_id",auth=false)
    public String getServerGap(int type,int server_id) throws Exception{
        JdbcTemplate jdbcTemplate=getJdbcTemplate(type,server_id);
        Integer Max_used_connections=(Integer)jdbcTemplate.query("show global status like 'Max_used_connections'", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if(rs.next()){ return rs.getInt("Value");}
                return null;
            }
        });
        Integer max_connections=(Integer)jdbcTemplate.query("show variables like 'max_connections'", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if(rs.next()){
                    return rs.getInt("Value");
                }
                return null;
            }
        });
        String flag=null;
        if(-1==server_id){
            flag=0==type?"sso":2==type?"activity":3==type?"icon":4==type?"payment":
                 5==type?"alliance":6==type?"race":7==type?"kingdomwar":null;
        }else{
            flag=""+server_id;
        }
        
        return "<table><tr><td>服务器id</td><td>当前连接数</td><td>最大连接数</td><td>差</td></tr><tr><td>"+flag+"</td><td>"+Max_used_connections+"</td><td>"+max_connections+"</td><td>"+(max_connections-Max_used_connections)+"</td></tr></table>";
    }
    /**
     * 礼包收入分析报告
     * @throws Exception
     * */
    @RPCMethodAnnotation(name="giftReport",auth=false)
    public List<Map> giftIncomeAnalysisReport() throws Exception{
        return GiftReportService.instance.getResult(); 
    }
    
    //is_Robot标志是否是由机器发起的请求
    @RPCMethodAnnotation(name="giftReport_new",params="id?;is_Robot?",auth=false)
    public String giftIncomeAnalysisReport_new(String resourceId,String isRobot) throws Exception{
        if(isRobot!=null){
            GiftReportService.instance.sendResult(resourceId);
            return null;
        }
        return GiftReportService.instance.getResult_new(resourceId);
    }
    
    //清除礼包分析报告的结果
    @RPCMethodAnnotation(name="cleargiftReport",auth=false)
    public void clearIncomeAnalysisReport() throws Exception{
        GiftReportService.instance.clear();
    }
    
    //测试用
    @RPCMethodAnnotation(name="gig_activity_relateion",auth=false)
    public Map<Integer, GiftReport> getGidAndActivityRelation() throws Exception{
        return GiftReportService.instance.getGidActivityMap();
    }
    
//    //dau报告
//    @RPCMethodAnnotation(name="dauReport",auth=false)
//    public void getDAUReport() throws Exception{
//        DAUOfdeviceStatisticsService.instance.getDAUOfdeviceStatistics(null);
//    }
    
    //dau报告
    @RPCMethodAnnotation(name="dauReport_new_new",params="id?;is_Robot?",auth=false)
    public void getDAUReport_new(String resourceId,String isRobot) throws Exception{
        NewDAUOfDeviceStatiscsReport.getInstance().handleAuto(resourceId, null);
    }
    
    //付费用户监控报告
    @RPCMethodAnnotation(name="payAutoMonitorReport",params="start;end",auth=false)
    public List<Map> getPayAutoMonitorReport(String start,String end) throws Exception{
        return PayAutomatedMonitorService.instance.getResult(start,end);
    }
    
    //付费用户监控报告
    @RPCMethodAnnotation(name="payAutoMonitorReport_new",params="start;end;id",auth=false)
    public void getPayAutoMonitorReport_new(String start,String end,int id) throws Exception{
        PayAutomatedMonitorService.instance.getResult1(start,end,id);
    }
    
    //用户战斗监控报告
    @RPCMethodAnnotation(name="active_fight_automated_monitor",params="start;end",auth=false)
    public List<Map> getActiveAndFightAutomatedMonitorReport(String start,String end) throws Exception{
        return ActiveAndFightAutomatedMonitorService.instance.getResult(start,end);
    }
    
    //用户战斗监控报告
    @RPCMethodAnnotation(name="active_fight_automated_monitor_new",params="start;end",auth=false)
    public List<Map> getActiveAndFightAutomatedMonitorReport_new(String start,String end) throws Exception{
        ActiveAndFightAutomatedMonitorService.instance.sendResult(start,end);
        return null;
    }
    
    //服务器列表
    @RPCMethodAnnotation(name="get_server_list",auth=false)
    public String getServerList() throws Exception{
        return ServerUtility.call("35.163.57.140:8100", "/api/get_server_group_config");
    }

    public JdbcTemplate getJdbcTemplate(int type,int server_id) throws Exception{
        switch (type) {
            case 0://sso
                return WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(1);
            case 1://gs
                return WorkingGroupManager.instance.getGameServerDataDbTemplate(1, server_id);
            case 2://activity
                return WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(1);
            case 3://icon
                return WorkingGroupManager.instance.getWorkingGroupIconDbTemplate(1);
            case 4://payment
                return WorkingGroupManager.instance.getWorkingGroupPaymentDbTemplate(1);
            case 5://alliance
                return WorkingGroupManager.instance.getAllianceWarDBTemplate(1);
            case 6://race
                return WorkingGroupManager.instance.getRaceDBTemplate(1);
            case 7://kingdomwar
                return WorkingGroupManager.instance.getKingdomwarDBTemplate(1);
        }
        return null;
    }
    
    //ltv及留存报表                                      retain_ltv_summary_report
    @RPCMethodAnnotation(name="retain_ltv_summary_report",params="id?;is_Robot?",auth=false)
    public void getRetainAndLTV(String resourceId,String isRobot) throws Exception{
        if(isRobot!=null){ 
            NewRetainAndSummaryService.instance.getResult_auto(resourceId);
            return;
        }
        NewRetainAndSummaryService.instance.getResult(resourceId);
    }
    
    //aoz 花费报表
    @RPCMethodAnnotation(name="cost_report_cn",params="id?;is_Robot?",auth=false)
    public void excuteCostReport(String resourceId,String isRobot){
        CostReport.getInstance().handle(resourceId);
    }
    
    
    //测试用
    @RPCMethodAnnotation(name="gmtool_test",auth=false)
    public void test() throws Exception{
        NewRetainAndSummaryService.instance.getResult(null);
    }
    
    @RPCMethodAnnotation(name="aozAutoReport_doubleNew",params="id?;is_Robot?",auth=false)
    public void aozAutoReport(String resourceId,String isRobot) throws Exception{
        AozAutoReport.getInstance().handleAuto(resourceId, null);
    }
    
    @RPCMethodAnnotation(name="aozAutoReportCN",params="id?;is_Robot?;channel",auth=false)
    public void aozAutoReportCN(String resourceId,String isRobot,String channelGroup) throws Exception{
        
        new AozAutoReportCn(channelGroup).handleAuto(resourceId, null);
    }
    
  //ltv及留存报表                                      retain_ltv_summary_report
    @RPCMethodAnnotation(name="retain_ltv_summary_reportCN",params="id?;is_Robot?;channel",auth=false)
    public void getRetainAndLTVCN(String resourceId,String isRobot,String channelGroup) throws Exception{
       
        if(isRobot!=null){ 
           new NewRetainAndSummaryServiceCN(channelGroup).getResult_auto(resourceId);
            return;
        }
        new NewRetainAndSummaryServiceCN(channelGroup).getResult(resourceId);
    }
    
    
    @RPCMethodAnnotation(name="testGloabAccelerato",auth=false)
    public Map testGloabAccelerato() throws Exception{
        Map map = new HashMap();
        for(int i = 0;i<1000;i++){
            map.put("我是第"+i+"个", "拯救世界的奥特曼");
        }
        return map;
    }
    public static void main(String[] args) throws ParseException {
        
    }
}
