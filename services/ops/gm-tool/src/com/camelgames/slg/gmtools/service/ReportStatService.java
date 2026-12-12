package com.camelgames.slg.gmtools.service;

import java.util.Date;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.slg.gmtools.service.report.AozAutoReport;
import com.camelgames.slg.gmtools.service.report.AozServerFightResourceMonitorReport;
import com.camelgames.slg.gmtools.service.report.ReportDataBase;
import com.camelgames.slg.gmtools.service.report.Stat1;
import com.camelgames.slg.gmtools.service.report.Stat2;
import com.camelgames.slg.gmtools.service.report.AozOverseasReport;
import com.camelgames.slg.gmtools.service.report.AozAutoReport;;

public class ReportStatService {
    private JdbcTemplate reportJdbc;
    public static ReportStatService instance = null;
    private JdbcTemplate reportSystemJdbcTemplate;
  
    public ReportStatService() {
        instance = this;
    }

    public JdbcTemplate getReportJdbc() {
        return reportJdbc;
    }

    public void setReportJdbc(JdbcTemplate reportJdbc) {
        this.reportJdbc = reportJdbc;
    }
    public void setReportSystemJdbcTemplate(JdbcTemplate reportJdbcTemplate) {
        this.reportSystemJdbcTemplate = reportJdbcTemplate;
    }
   
    public void createReportAozOverseasReport(Date currentDate) throws Exception {
        new AozOverseasReport(reportJdbc).createReport(currentDate);
    }
    public String createReportThree(Date currentDate) throws Exception {
        return new Stat1(reportJdbc).createReportHtml(currentDate);
     }
    public void createReportOne(Date currentDate) throws Exception {
           new Stat1(reportJdbc).createReport(currentDate);
    }
    public void createReportTwo(Date currentDate) throws Exception {
        new Stat2(reportJdbc).createReport(currentDate);
    }
    public String createReportThree(Date currentDate,String resourceId) throws Exception {
        String html = new Stat1(reportJdbc).createReportHtml(currentDate);
        if(resourceId!=null){new Thread(ReportDataBase.getInstance(Integer.valueOf(resourceId),html,new Date().getTime(),reportSystemJdbcTemplate)).start();}
        return html;
    }
    public String createReportFour(Date currentDate,String resourceId) throws Exception {
        String html=new Stat2(reportJdbc).createReportHtml(currentDate);
        if(resourceId!=null){new Thread(ReportDataBase.getInstance(Integer.valueOf(resourceId),html,new Date().getTime(),reportSystemJdbcTemplate)).start();}
        return html;
    }
    
    public String createReportFive(Date currentDate,String resourceId) throws Exception {
        String html = new Stat1(reportJdbc).createReportHtml_new(currentDate);
        if(resourceId!=null){new Thread(ReportDataBase.getInstance(Integer.valueOf(resourceId),html,new Date().getTime(),reportSystemJdbcTemplate)).start();}
        return html;
    }
    
    public String createReportSix(Date currentDate,String resourceId) throws Exception {
        String html=new Stat2(reportJdbc).createReportHtml_new(currentDate);
        if(resourceId!=null){new Thread(ReportDataBase.getInstance(Integer.valueOf(resourceId),html,new Date().getTime(),reportSystemJdbcTemplate)).start();}
        return html;
    }
    
    public String createReportAozAuto(Date currentDate) throws Exception {
        return new AozAutoReport().createReport(currentDate);
    }
    
    //aoz
    public String createReportaozServerFightResourceMonitorReportDetail(Date currentDate) throws Exception {
        return new AozServerFightResourceMonitorReport().createReport(currentDate);
    }
    public String createReportaozServerFightResourceMonitorReport(Date currentDate) throws Exception {
        return new AozServerFightResourceMonitorReport().createReportFightResource(currentDate);
    }
    
    public JdbcTemplate getReportSystemJdbcTemplate(){
        return this.reportSystemJdbcTemplate;
    }
    
    //每日清理查询结果
    public static void clear(){
        Stat2.html4=null;
        Stat1.html3=null;
        String htmlAozAuto = AozAutoReport.getAutohtml();
        htmlAozAuto = null;
    }

    public Map getAozAutoReportData(Date cdate) {
        // TODO Auto-generated method stub
        return null;
    }
}
