package com.camelgames.slg.gmtools.service.report;

import java.util.Date;

import org.springframework.jdbc.core.JdbcTemplate;
import com.camelgames.slg.gmtools.log.LoggerService;

public class ReportDataBase implements Runnable {
    private String html;
    private JdbcTemplate jdbcTemplate;
    private int resourceId;
    private long time;
    private ReportDataBase(int resourceId,String html,long time,JdbcTemplate jdbcTemplate){
        this.resourceId=resourceId;this.html=html;this.time=time;this.jdbcTemplate=jdbcTemplate;
    }
    public static ReportDataBase getInstance(int resourceId,String html,long time,JdbcTemplate jdbcTemplate){
        return new ReportDataBase(resourceId,html,time,jdbcTemplate);
    }
    @Override
    public void run() {
        LoggerService.debug("start insert history resourceId="+resourceId+"   time="+new Date());
        int i=jdbcTemplate.update("insert into history_report(resourceid,content,createtime) values(?,?,?)", new Object[]{resourceId,html,time});
        LoggerService.debug("end insert history resourceId={}  time={} effected={}",resourceId,new Date(),i);
    }

}
