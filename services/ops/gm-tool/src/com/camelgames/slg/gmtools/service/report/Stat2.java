package com.camelgames.slg.gmtools.service.report;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.httpclient.util.DateUtil;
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

public class Stat2 {
    public static String html4=null;
    private JdbcTemplate reportJdbc;
    public int working_root_id = 1;
    private int report_server_new_users = 400;//总新用户数
    private int report_daily_ltv_query_id = 404;//表1，2，3 ltv数据查询
    private int report_retained_query_id2 = 412;//表4，5，6次留

    public Stat2(JdbcTemplate reportJdbc) {
        this.reportJdbc = reportJdbc;
    }
    private static String join(String[] arr){
        return arr.length<1?"":"'"+StringUtils.join(arr, "','")+"'";
    }
    public List<Map> getLTVTableData(Date currentDate, String[] channelArray) throws Exception {
        String channels = join(channelArray);
        List<Map> serverList = ActivityService.instance.getServerOpenTimeList(working_root_id);
        List<Map> tableData = new ArrayList<Map>();
        Map<String, Map> tableDataMap = new HashMap<String, Map>();
        
        for (Map serverMap : serverList) {
            int serverId = (Integer) serverMap.get("server_id");
            Map map = new HashMap();
            map.put("server_id", String.valueOf(serverId));
            map.put("name", new DecimalFormat("S0000").format(serverId));
            GameServer server = WorkingGroupManager.instance.getGameServer(working_root_id, serverId);
            String serverType = "";
            if(server != null && server.getGameServerType() ==1) {
                serverType = "CN";
            }else if(server != null && server.getGameServerType() ==2) {
                serverType = "T";
            }else if(server != null && server.getGameServerType() ==3) {
                serverType = "TS";
            }else if(server != null && server.getGameServerType() ==4) {
                serverType = "TG";
            }
            if(!StringUtils.isEmpty(server.getTag())){
                serverType =serverType+"["+server.getTag()+"]";
            }
            map.put("type", serverType);
            map.put("open_date", new SimpleDateFormat("yy-MM-dd HH:mm:ss").format(new Date((Long) serverMap.get("time_stamp"))));
            map.put("days", String.valueOf((currentDate.getTime() - (Long) serverMap.get("time_stamp")) / (24 * 3600 * 1000) + 1));
            tableData.add(map);
            tableDataMap.put(String.valueOf(serverId), map);
        }

        Map conditions = new HashMap();
        conditions.put("@@cdate;", new SimpleDateFormat("yyyy-MM-dd").format(currentDate.getTime() - (24 * 3600 * 1000)));
        conditions.put("@@channels;", channels);
        QueryData data = CustomQueryService.instance.queryData(report_server_new_users, "", conditions);
        for (int i = 0; i < data.dataSet.size(); i++) {
            String serverId = (String) data.getvalue(i, "server_id");
            if (tableDataMap.containsKey(serverId)) {
                tableDataMap.get(serverId).put("new_user", (String) data.getvalue(i, "users"));
            }
        }

        int[] days = new int[] { 1, 2, 3, 4, 5, 6, 7, 15, 30, 60, 90, 120, 180, 360 };
        for (int day : days) {
            data = getTable7LifeCycleAverageData(currentDate, day, channels);
            if (data.getDataSet() != null && data.getDataSet().size() > 0) {
                for (int i = 0; i < data.size(); i++) {
                    String serverId = data.getvalue(i, "server_id");
                    if (!StringUtils.isEmpty(serverId) && tableDataMap.containsKey(serverId)) {
                        String value =(String) data.getvalue(i, "rate");
                        if(StringUtils.isEmpty(value)){
                            value="0.0";
                        }
                        try{
                        tableDataMap.get(serverId).put("ltv" + day, new BigDecimal(value).setScale(3, BigDecimal.ROUND_HALF_EVEN).toString());
                        }catch(Exception e){
                            LoggerService.debug("----trans report2 ltv rate value error value="+data.getvalue(i, "rate"));
                            tableDataMap.get(serverId).put("ltv" + day, "0.0");
                        }
                    }
                }
            }
        }

        return tableData;
    }

    /**
     * 【生命周期平均价值】
     * **/
    private QueryData getTable7LifeCycleAverageData(Date currentDate, int day, String channels) throws Exception {
       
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
        conditions.put("@@channels;", channels);
        QueryData data = CustomQueryService.instance.queryData(report_daily_ltv_query_id, "", conditions);
        return data;
    }

   //////////////////////////////////留存2////////////////////////////////////////////////////
   
    /**
     * 留存率 table6 总数据
     * **/
    public List<Map> getUserbackTable2(Date currentDate, String[] channelArray) throws Exception {
        String channels = join(channelArray);
        List<Map> serverList = ActivityService.instance.getServerOpenTimeList(working_root_id);
        List<Map> tableData = new ArrayList<Map>();
        Map<String, Map> tableDataMap = new HashMap<String, Map>();

        for (Map serverMap : serverList) {
            int serverId = (Integer) serverMap.get("server_id");
            Map map = new HashMap();
            map.put("server_id", String.valueOf(serverId));
            map.put("name", new DecimalFormat("S0000").format(serverId));
            GameServer server = WorkingGroupManager.instance.getGameServer(working_root_id, serverId);
            String serverType = "";
            if(server != null && server.getGameServerType() ==1) {
                serverType = "CN";
            }else if(server != null && server.getGameServerType() ==2) {
                serverType = "T";
            }else if(server != null && server.getGameServerType() ==3) {
                serverType = "TS";
            }else if(server != null && server.getGameServerType() ==4) {
                serverType = "TG";
            }
            if(!StringUtils.isEmpty(server.getTag())){
                serverType =serverType+"["+server.getTag()+"]";
            }
            map.put("type", serverType);
            map.put("open_date", new SimpleDateFormat("yy-MM-dd").format(new Date((Long) serverMap.get("time_stamp"))));
            map.put("days", String.valueOf((currentDate.getTime() - (Long) serverMap.get("time_stamp")) / (24 * 3600 * 1000) + 1));
            tableData.add(map);
            tableDataMap.put(String.valueOf(serverId), map);
        }

        Map conditions = new HashMap();
        conditions.put("@@cdate;", new SimpleDateFormat("yyyy-MM-dd").format(currentDate.getTime() - (24 * 3600 * 1000)));
        conditions.put("@@channels;", channels);
        QueryData data = CustomQueryService.instance.queryData(report_server_new_users, "", conditions);
        for (int i = 0; i < data.dataSet.size(); i++) {
            String serverId = (String) data.getvalue(i, "server_id");
            if (tableDataMap.containsKey(serverId)) {
                tableDataMap.get(serverId).put("new_user", (String) data.getvalue(i, "users"));
            }
        }
    
        int[] days = new int[] {  2, 3, 4, 5, 6, 7, 15, 30, 60, 90, 120, 180, 360 };
        for (int day : days) {
            data = getUserbackData2(currentDate, day, channels);
            if (data.getDataSet() != null && data.getDataSet().size() > 0) {
                for (int i = 0; i < data.size(); i++) {
                    String serverId = data.getvalue(i, "server_id");
                    if (!StringUtils.isEmpty(serverId) && tableDataMap.containsKey(serverId)) {
                        String value =(String) data.getvalue(i, "data");
                        if(StringUtils.isEmpty(value)){
                            value="0.0";
                        }
                        try{
                        tableDataMap.get(serverId).put("d" + day, new BigDecimal(value).multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_EVEN).toString());
                        }catch(Exception e){
                            LoggerService.debug("----trans report2 ltv rate value error value="+data.getvalue(i, "data"));
                            tableDataMap.get(serverId).put("ltv" + day, "0.00");
                        }
                    }
                }
            }
        }

        return tableData;
    }

   
    private QueryData getUserbackData2(Date currentDate, int day, String channels) throws Exception {
       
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
        conditions.put("@@channels;", channels);
        QueryData data = CustomQueryService.instance.queryData(report_retained_query_id2, "", conditions);
        return data;
    }
    


    /*********************************************************************************************************************
     *** 
     *** 报表2
     *** 
     *** 
     ************************************************************************************************************************/
    
    public void createReport(Date currentDate) throws Exception {
        TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();

        Map pageData = new HashMap();
        // 【全服每日统计】付费单位：美元(总)
        List<Map> ltvTable1 = this.getLTVTableData(currentDate, new String[] { "google", "ios", "cn_ios", "cn2_ios", "jk_ios", "zh_ios","zh2_ios", "amazon","cn_google","taiqi","cn_taptap" });
        pageData.put("LTVTable1", ltvTable1);
        //【全服每日统计】 海外
        List<Map> ltvTable2 = this.getLTVTableData(currentDate, new String[] { "google", "ios", "jk_ios", "amazon" });
        pageData.put("LTVTable2", ltvTable2);
        //【全服每日统计】 国内
        List<Map> ltvTable3 = this.getLTVTableData(currentDate, new String[] { "cn_ios", "cn2_ios", "zh_ios","zh2_ios","cn_google","cn_taptap" });
        pageData.put("LTVTable3", ltvTable3);
        
        //【全服每日统计】 太奇
        List<Map> ltvTable4 = this.getLTVTableData(currentDate, new String[] { "taiqi" });
        pageData.put("LTVTable4", ltvTable4);
        
        // 【全服每日统计】付费单位：美元
        List<Map> retainedTable1 = this. getUserbackTable2(currentDate, new String[] { "google", "ios", "cn_ios", "cn2_ios", "jk_ios", "zh_ios","zh2_ios", "amazon","cn_google","taiqi","cn_taptap" });
        pageData.put("retainedTable1", retainedTable1);

        List<Map> retainedTable2 = this.getUserbackTable2(currentDate, new String[] { "google", "ios", "jk_ios", "amazon" });
        pageData.put("retainedTable2", retainedTable2);

        List<Map> retainedTable3 = this.getUserbackTable2(currentDate, new String[] { "cn_ios", "cn2_ios", "zh_ios","zh2_ios","cn_google","cn_taptap" });
        pageData.put("retainedTable3", retainedTable3);
        
        List<Map> retainedTable4 = this.getUserbackTable2(currentDate, new String[] { "taiqi" });
        pageData.put("retainedTable4", retainedTable4);
LoggerService.debug(JsonUtils.toString(pageData));
        String html = templateWrapper.transform("report_stat2.html", pageData);
        if (html == null) {
            throw new Exception("report stat error,trans html is null");

        }
        //html4=html;
        // , "lijingjing@camel4u.com"
        sentReportMail(new String[] { "liuhaiming@camel4u.com", "lijingjing@camel4u.com","sunbeibei@camel4u.com","wangshiyuan@camel4u.com", "jiahao@camel4u.com","yangjing@camel4u.com","shangjiashuo@camel4u.com"}, html);

    }
    public void sentReportMail(String[] targetMail, String content) {
        String title = "WAO运营报表：" + DateUtil.formatDate(new Date());

        /*
         * MailSender mail = new MailSender(); mail.init();
         * mail.setFrom("<liuhaiming@camel4u.com>");
         * mail.setUser("liuhaiming@camel4u.com");
         * mail.setPassword("lhm123456"); mail.setTls(true); mail.setPort(465);
         * mail.setSmtpHost("smtp.exmail.qq.com"); mail.send(targetMail, null,
         * title, content);
         */
        for (String email : targetMail) {
            UcloudMailSender.getInstance().send(email, title, content);
        }

    }
    
    public String createReportHtml(Date currentDate) throws Exception {
        if(html4!=null){return html4;}
        TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
        LoggerService.debug("create report  start.......");
        Map pageData = new HashMap();
        // 【全服每日统计】付费单位：美元(总)
        List<Map> ltvTable1 = this.getLTVTableData(currentDate, new String[] { "google", "ios", "cn_ios", "cn2_ios", "jk_ios", "zh_ios","zh2_ios", "amazon","cn_google","taiqi","cn_taptap" });
        pageData.put("LTVTable1", ltvTable1);
        LoggerService.debug("create report  report1 table1 finished=全服每日统计");
        //【全服每日统计】 海外
        List<Map> ltvTable2 = this.getLTVTableData(currentDate, new String[] { "google", "ios", "jk_ios", "amazon" });
        pageData.put("LTVTable2", ltvTable2);
        LoggerService.debug("create report  report1 table1 finished=全服每日统计-海外");
        //【全服每日统计】 国内
        List<Map> ltvTable3 = this.getLTVTableData(currentDate, new String[] { "cn_ios", "cn2_ios", "zh_ios","zh2_ios","cn_google","cn_taptap" });
        pageData.put("LTVTable3", ltvTable3);
        LoggerService.debug("create report  report1 table1 finished=全服每日统计-国内");
        //【全服每日统计】 太奇
        List<Map> ltvTable4 = this.getLTVTableData(currentDate, new String[] { "taiqi" });
        pageData.put("LTVTable4", ltvTable4);
        LoggerService.debug("create report  report1 table1 finished=全服每日统计-泰奇");
        // 【全服每日统计】付费单位：美元
        List<Map> retainedTable1 = this. getUserbackTable2(currentDate, new String[] { "google", "ios", "cn_ios", "cn2_ios", "jk_ios", "zh_ios","zh2_ios", "amazon","cn_google","taiqi","cn_taptap" });
        pageData.put("retainedTable1", retainedTable1);
        LoggerService.debug("create report  report1 table1 finished=回收1");
        
        List<Map> retainedTable2 = this.getUserbackTable2(currentDate, new String[] { "google", "ios", "jk_ios", "amazon" });
        pageData.put("retainedTable2", retainedTable2);
        LoggerService.debug("create report  report1 table1 finished=回收2");
        List<Map> retainedTable3 = this.getUserbackTable2(currentDate, new String[] { "cn_ios", "cn2_ios", "zh_ios","zh2_ios","cn_google","cn_taptap" });
        pageData.put("retainedTable3", retainedTable3);
        LoggerService.debug("create report  report1 table1 finished=回收3");
        List<Map> retainedTable4 = this.getUserbackTable2(currentDate, new String[] { "taiqi" });
        pageData.put("retainedTable4", retainedTable4);
        LoggerService.debug("create report  report1 table1 finished=回收4");
        LoggerService.debug(JsonUtils.toString(pageData));
        String html = templateWrapper.transform("report_stat2.html", pageData);
        html4=html;
        if (html == null) { throw new Exception("report stat error,trans html is null");}
        return html;
    }
    
    public String createReportHtml_new(Date currentDate) throws Exception {
        LoggerService.debug("start report=6 。。。。。。。。。。");
        String html =null;
        if(html4==null){
            html=createReportHtml(currentDate);
        }else{
            html= html4;
        }
        sentReportMail(new String[] { "baochaofan@camel4u.com","liuhaiming@camel4u.com", "lijingjing@camel4u.com","sunbeibei@camel4u.com","wangshiyuan@camel4u.com", "jiahao@camel4u.com" }, html);
        return html;
    }
    
    //仅提供数据
    public Map createReport_new(Date currentDate) throws Exception {
        Map pageData = new HashMap();
        // 【全服每日统计】付费单位：美元(总)
        LoggerService.debug("start ltv .........");
        List<Map> ltvTable1 = this.getLTVTableData(currentDate, new String[] { "google", "ios", "cn_ios", "cn2_ios", "jk_ios", "zh_ios","zh2_ios", "amazon","cn_google","taiqi","cn_taptap" });
        pageData.put("LTVTable1", ltvTable1);
        LoggerService.debug("start ltv LTVTable1 end ...");
        //【全服每日统计】 海外
        List<Map> ltvTable2 = this.getLTVTableData(currentDate, new String[] { "google", "ios", "jk_ios", "amazon" });
        pageData.put("LTVTable2", ltvTable2);
        LoggerService.debug("start ltv LTVTable2 end ...");
        //【全服每日统计】 国内
        List<Map> ltvTable3 = this.getLTVTableData(currentDate, new String[] { "cn_ios", "cn2_ios", "zh_ios","zh2_ios","cn_google","cn_taptap" });
        pageData.put("LTVTable3", ltvTable3);
        LoggerService.debug("start ltv LTVTable3 end ...");
        //【全服每日统计】 太奇
        List<Map> ltvTable4 = this.getLTVTableData(currentDate, new String[] { "taiqi" });
        pageData.put("LTVTable4", ltvTable4);
        LoggerService.debug("start ltv LTVTable4 end ...");
        // 【全服每日统计】付费单位：美元
        List<Map> retainedTable1 = this. getUserbackTable2(currentDate, new String[] { "google", "ios", "cn_ios", "cn2_ios", "jk_ios", "zh_ios","zh2_ios", "amazon","cn_google","taiqi","cn_taptap" });
        pageData.put("retainedTable1", retainedTable1);
        LoggerService.debug("start ltv retainedTable1 end ...");
        
        List<Map> retainedTable2 = this.getUserbackTable2(currentDate, new String[] { "google", "ios", "jk_ios", "amazon" });
        pageData.put("retainedTable2", retainedTable2);
        LoggerService.debug("start ltv retainedTable2 end ...");
        
        List<Map> retainedTable3 = this.getUserbackTable2(currentDate, new String[] { "cn_ios", "cn2_ios", "zh_ios","zh2_ios","cn_google","cn_taptap" });
        pageData.put("retainedTable3", retainedTable3);
        LoggerService.debug("start ltv retainedTable3 end ...");
        
        List<Map> retainedTable4 = this.getUserbackTable2(currentDate, new String[] { "taiqi" });
        pageData.put("retainedTable4", retainedTable4);
        LoggerService.debug("start ltv retainedTable4 end ...");
        return pageData;
    }
    
    
    
    public static void main(String[] args) {
        System.out.println("adsfsd(T)".contains("(C)"));
    }

}
