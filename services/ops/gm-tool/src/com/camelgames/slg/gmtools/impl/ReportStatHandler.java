package com.camelgames.slg.gmtools.impl;

import java.nio.charset.Charset;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.apache.commons.lang.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.service.ReportStatService;
import com.camelgames.slg.gmtools.service.query.CustomDataQuery;
import com.camelgames.superkingserver.service.LoggerService;
import com.camelgames.tools.FileUtils;

@RPCAnnotation
public class ReportStatHandler {
    static ConcurrentHashMap<Integer, Long> currentReportMap = new ConcurrentHashMap<Integer, Long>();
    static{
        try {clear();} catch (ParseException e) {e.printStackTrace();}
    }
    
    @RPCMethodAnnotation(name = "start_report", params = "report?;date?", auth = false)
    public void startStatReport(String report, String date) throws Exception {
     //   LoggerService.debug("----------------------------------------------start report type="+report);
        Date cdate = new Date();
        if (!StringUtils.isEmpty(date)) {
            cdate = new SimpleDateFormat("yyyy-MM-dd").parse(date);
        }
        int reportCode = StringUtils.isEmpty(report) ? 1 : Integer.parseInt(report);
        if (currentReportMap.containsKey(reportCode)) {
            throw new Exception("The report is running, start by " + new SimpleDateFormat("yyyy-MM-dd 00:00:00").format(new Date(currentReportMap.get(reportCode))));
        }
        try {
            currentReportMap.put(reportCode, System.currentTimeMillis());
            if (reportCode == 2) {
                ReportStatService.instance.createReportTwo(cdate);

            } else {
                ReportStatService.instance.createReportOne(cdate);

            }
        } finally {
            currentReportMap.remove(reportCode);
        }
    }
    
    @RPCMethodAnnotation(name = "start_report_html", params = "report?;date?;id?;is_Robot?", auth = false)
    public String getStatHtmlReport(final String report, final String date,final String id,String isRobot)throws Exception{
        if(isRobot!=null){
            new Thread(new Runnable(){
                @Override
                public void run() {
                    try {
                        getStatHtmlReportData(report,date,id);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }).start();
            return null;
        }
        return getStatHtmlReportData(report,date,id);
    }
    
    private String getStatHtmlReportData(String report, String date,String resourceId)throws Exception{
        String html="";
        Date cdate = new Date();
        if (!StringUtils.isEmpty(date)) {
            cdate = new SimpleDateFormat("yyyy-MM-dd").parse(date);
        }
        int reportCode = StringUtils.isEmpty(report) ? 3 : Integer.parseInt(report);
        if (currentReportMap.containsKey(reportCode)) {
            throw new Exception("The report is running, start by " + new SimpleDateFormat("yyyy-MM-dd 00:00:00").format(new Date(currentReportMap.get(reportCode))));
        }
        try {
            currentReportMap.put(reportCode, System.currentTimeMillis());
            if (reportCode == 4) {
                html=ReportStatService.instance.createReportFour(cdate,resourceId);
            } else if(reportCode==3){
                html=ReportStatService.instance.createReportThree(cdate,resourceId);
            }
        } finally {
            currentReportMap.remove(reportCode);
        }
        return html;
    }
    
    @RPCMethodAnnotation(name = "start_report_html_new", params = "report?;date?;id?;is_Robot?", auth = false)
    public String getStatHtmlReport_new(final String report, final String date,final String id,String isRobot)throws Exception{
        LoggerService.debug("report="+report+"\t"+"isRobot="+isRobot+"\t"+"id="+id);
        if(isRobot!=null){
            new Thread(new Runnable(){
                @Override
                public void run() {
                    LoggerService.debug("auto query start......");
                    try {
                        getStatHtmlReportData_new(report,date,id);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }).start();
            
            return null;
        }
        return getStatHtmlReportData_new(report,date,id);
    }
    
    
    private String getStatHtmlReportData_new(String report, String date,String resourceId)throws Exception{
        String html="";
        Date cdate = new Date();
        if (!StringUtils.isEmpty(date)) {
            cdate = new SimpleDateFormat("yyyy-MM-dd").parse(date);
        }
        int reportCode = StringUtils.isEmpty(report) ? 5 : Integer.parseInt(report);
        if (currentReportMap.containsKey(reportCode)) {
            throw new Exception("The report is running, start by " + new SimpleDateFormat("yyyy-MM-dd 00:00:00").format(new Date(currentReportMap.get(reportCode))));
        }
        try {
            currentReportMap.put(reportCode, System.currentTimeMillis());
            if (reportCode == 6) {
                html=ReportStatService.instance.createReportSix(cdate,resourceId);
            } else if(reportCode==5){
                html=ReportStatService.instance.createReportFive(cdate,resourceId);
            }
        } finally {
            currentReportMap.remove(reportCode);
        }
        return html;
    }
    
    
    @RPCMethodAnnotation(name = "start_tmp_query", params = "", auth = false)
    public String statTmpHtmlReport()throws Exception{
       new CustomDataQuery().start();
       return "true";
    }
    @RPCMethodAnnotation(name = "AozOverseasReport", params = "report?;date?", auth = false)
    public void aozOverseasReport(String report, String date) throws Exception {
        //LoggerService.debug("----------------------------------------------start report type="+report);
        Date cdate = new Date();
        if (!StringUtils.isEmpty(date)) {
            cdate = new SimpleDateFormat("yyyy-MM-dd").parse(date);
        }
        int reportCode = StringUtils.isEmpty(report) ? 1 : Integer.parseInt(report);
        if (currentReportMap.containsKey(reportCode)) {
            throw new Exception("The report is running, start by " + new SimpleDateFormat("yyyy-MM-dd 00:00:00").format(new Date(currentReportMap.get(reportCode))));
        }
        try {
            currentReportMap.put(reportCode, System.currentTimeMillis());
            ReportStatService.instance.createReportAozOverseasReport(cdate);

            
        } finally {            
            currentReportMap.remove(reportCode);
        }
    }
    
  
    @RPCMethodAnnotation(name = "aozAutoReport_new", params = "report?;date?;is_Robot?", auth = false)
    public void aozAutoReport_new(String report, String date) throws Exception {
        aozAutoReport(report, date);
    }
    
    @RPCMethodAnnotation(name = "aozAutoReport", params = "report?;date?", auth = false)
    public void aozAutoReport(String report, String date) throws Exception {
     //   LoggerService.debug("----------------------------------------------start report type="+report);
        Date cdate = new Date();
        if (!StringUtils.isEmpty(date)) {
            cdate = new SimpleDateFormat("yyyy-MM-dd").parse(date);
        }
        int reportCode = StringUtils.isEmpty(report) ? 8 : Integer.parseInt(report);
        if (currentReportMap.containsKey(reportCode)) {
            throw new Exception("The report is running, start by " + new SimpleDateFormat("yyyy-MM-dd 00:00:00").format(new Date(currentReportMap.get(reportCode))));
        }
        try {
            currentReportMap.put(reportCode, System.currentTimeMillis());
            ReportStatService.instance.createReportAozAuto(cdate);
        } finally {
            currentReportMap.remove(reportCode);
        }
    }
    
    @RPCMethodAnnotation(name = "aoz_Server_Fight_Resource_Monitor_Report_Detail", params = "report?;date?", auth = false)
    public void aozServerFightResourceMonitorDetailReport(String report, String date) throws Exception {
     //   LoggerService.debug("----------------------------------------------start report type="+report);
        Date cdate = new Date();
        if (!StringUtils.isEmpty(date)) {
            cdate = new SimpleDateFormat("yyyy-MM-dd").parse(date);
        }
        int reportCode = StringUtils.isEmpty(report) ? 9 : Integer.parseInt(report);
        if (currentReportMap.containsKey(reportCode)) {
            throw new Exception("The report is running, start by " + new SimpleDateFormat("yyyy-MM-dd 00:00:00").format(new Date(currentReportMap.get(reportCode))));
        }
        try {
            currentReportMap.put(reportCode, System.currentTimeMillis());
            ReportStatService.instance.createReportaozServerFightResourceMonitorReportDetail(cdate);
        } finally {
            currentReportMap.remove(reportCode);
        }
    }
    
    @RPCMethodAnnotation(name = "aoz_Server_Fight_Resource_Monitor_Report", params = "report?;date?", auth = false)
    public void aozServerFightResourceMonitorReport(String report, String date) throws Exception {
     //   LoggerService.debug("----------------------------------------------start report type="+report);
        Date cdate = new Date();
        if (!StringUtils.isEmpty(date)) {
            cdate = new SimpleDateFormat("yyyy-MM-dd").parse(date);
        }
        int reportCode = StringUtils.isEmpty(report) ? 10 : Integer.parseInt(report);
        if (currentReportMap.containsKey(reportCode)) {
            throw new Exception("The report is running, start by " + new SimpleDateFormat("yyyy-MM-dd 00:00:00").format(new Date(currentReportMap.get(reportCode))));
        }
        try {
            currentReportMap.put(reportCode, System.currentTimeMillis());
            ReportStatService.instance.createReportaozServerFightResourceMonitorReport(cdate);
        } finally {
            currentReportMap.remove(reportCode);
        }
    }
    //定时清理缓存的日报
    public static void clear() throws ParseException{
        String time="09:30:00";
        SimpleDateFormat format1=new SimpleDateFormat("yyyy-MM-dd");format1.setTimeZone(TimeZone.getTimeZone("GMT+8:00"));
        final SimpleDateFormat format2=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");format2.setTimeZone(TimeZone.getTimeZone("GMT+8:00"));
        Date now=new Date();
        String x=format1.format(now);
        long damp=format2.parse(x+" "+time).getTime();
        long nowDamp=now.getTime();
        long oneDay=24*60*60*1000;
        long initialDelay=damp-nowDamp>0?damp-nowDamp:damp+oneDay-nowDamp;
        
        Runnable run=new Runnable(){
            @Override
            public void run() {
                String date=format2.format(new Date());
                ReportStatService.clear();
                LoggerService.debug("------------"+date+"   clear html3/html4 success------------------------------");
            }
        };
        ScheduledExecutorService service = Executors.newSingleThreadScheduledExecutor();  
        service.scheduleAtFixedRate(run, initialDelay,oneDay, TimeUnit.MILLISECONDS);
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    /**
     * 对已有的两个报表进行进一步的处理
     * */
    @RPCMethodAnnotation(name = "query_merge_filter_report", params = "", auth = false)
    public String mergeAndFilterReport() throws Exception{
        String html="<!DOCTYPE html><html><head><meta charset='utf-8'></head><body></body></html>";
//        String html1=getStatHtmlReport("4",null,null,null);
//        String html2=getStatHtmlReport("3",null,null,null);
        String html1=FileUtils.readAllText("E:\\test\\report\\test4.html", Charset.forName("utf-8"));
        String html2=FileUtils.readAllText("E:\\test\\report\\test3.html", Charset.forName("utf-8"));
        Document doc1 = Jsoup.parse(html1);
        Document doc2 = Jsoup.parse(html2);
        Document doc = Jsoup.parse(html);
        Elements table1s = doc1.getElementsByClass("hovertable");
        Elements table2s = doc2.getElementsByClass("hovertable");
        Element body = doc.getElementsByTag("body").get(0);
        //
        
        
        
        
        return doc.toString();
    }
    
    public static void main(String[]args) throws Exception{
        ReportStatHandler.clear();
    }
    
    @RPCMethodAnnotation(name = "getAozAutoReportData", params = "report?;date?", auth = false)
    public Map getAozAutoReport(String report, String date) throws Exception {
        Date cdate = new Date();
        return ReportStatService.instance.getAozAutoReportData(cdate);
    }
    
}
